package com.voznova.app

import android.Manifest
import androidx.activity.ComponentActivity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.media.MediaPlayer
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var speechInput: EditText
    private lateinit var soundPrompt: EditText
    private var previewPlayer: MediaPlayer? = null
    private val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) runOcr(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        UpdateScheduler.schedule(this)
        requestNotificationPermission()
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 28)
            setBackgroundColor(0xFF101522.toInt())
        }
        val title = TextView(this).apply {
            text = "VOZNOVA  •  1.1"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Leitor de tela • voz • OCR • atualizações às 06:00"
            textSize = 15f
            setTextColor(0xFFB9C7DC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 22)
        }
        root.addView(title)
        root.addView(status)
        root.addView(button("Ativar leitor de tela") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(label("Laboratório de voz (usa os mecanismos TTS instalados no Android)"))
        speechInput = EditText(this).apply {
            hint = "Digite um texto para ouvir"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AAAC0.toInt())
            setBackgroundColor(0xFF26364D.toInt())
            setPadding(16, 12, 16, 12)
        }
        root.addView(speechInput)
        root.addView(button("Ouvir texto") {
            val value = speechInput.text.toString().trim()
            if (value.isNotEmpty()) tts?.speak(value, TextToSpeech.QUEUE_FLUSH, null, "voznova-demo")
        })
        root.addView(button("Abrir configurações de voz do Android") {
            startActivity(Intent("com.android.settings.TTS_SETTINGS"))
        })
        root.addView(label("Pacotes de som — criação por descrição (modo local experimental)"))
        soundPrompt = EditText(this).apply {
            hint = "Ex.: sons suaves, curtos e futuristas para navegação"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AAAC0.toInt())
            setBackgroundColor(0xFF26364D.toInt())
            setPadding(16, 12, 16, 12)
        }
        root.addView(soundPrompt)
        root.addView(button("Gerar pacote de sons") { generateSoundPack() })
        root.addView(label("OCR — reconhecer texto de uma imagem"))
        root.addView(button("Escolher imagem e reconhecer texto") { picker.launch("image/*") })
        root.addView(button("Permitir notificações") { requestNotificationPermission() })
        root.addView(button("Configurar permissões de alarme (se solicitado)") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            }
        })
        root.addView(TextView(this).apply {
            text = "Gratuito e sem anúncios. O leitor usa a permissão de Acessibilidade para ler o conteúdo que outros apps disponibilizam ao Android; isso é necessário para sua função. Não pede acesso a SMS, chamadas, contatos, arquivos gerais ou localização. O projeto não declara permissão de Internet. OCR usa apenas a imagem que você escolher. Sons são gerados localmente. Ative manualmente o serviço de acessibilidade nas configurações do Android."
            textSize = 13f
            setTextColor(0xFFB9C7DC.toInt())
            setPadding(0, 20, 0, 0)
        })
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun generateSoundPack() {
        val prompt = soundPrompt.text.toString().trim()
        try {
            val files = SoundPackGenerator.create(filesDir, prompt)
            status.text = "Pacote criado localmente: ${files.size} sons. Arquivos salvos em ${File(filesDir, "sound-packs").absolutePath}"
            previewPlayer?.release()
            previewPlayer = MediaPlayer().apply {
                setDataSource(files.first().absolutePath)
                prepare()
                start()
            }
        } catch (e: Exception) {
            status.text = "Não foi possível gerar o pacote: ${e.localizedMessage}"
        }
    }

    private fun label(value: String) = TextView(this).apply {
        text = value; textSize = 16f; setTextColor(0xFF80E2D0.toInt()); setPadding(0, 22, 0, 8)
    }

    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value; isAllCaps = false; setOnClickListener { action() }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun runOcr(uri: Uri) {
        try {
            val image = InputImage.fromFilePath(this, uri)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
                .addOnSuccessListener { result ->
                    val text = result.text.ifBlank { "Nenhum texto reconhecido." }
                    status.text = text
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voznova-ocr")
                }
                .addOnFailureListener { status.text = "Falha no OCR: ${it.localizedMessage}" }
        } catch (e: Exception) {
            status.text = "Não foi possível abrir a imagem: ${e.localizedMessage}"
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR")
    }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown(); previewPlayer?.release(); super.onDestroy()
    }
}
