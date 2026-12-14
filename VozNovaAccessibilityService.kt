package com.voznova.app

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale

class VozNovaAccessibilityService : AccessibilityService(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var lastSpoken = ""
    private var lastAt = 0L
    private var tone: ToneGenerator? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        tts = TextToSpeech(this, this)
        tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val now = SystemClock.elapsedRealtime()
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            val source = event.source
            if (source != null && source.isScrollable && !source.actionList.any { it.id == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id }) {
                tone?.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
            }
            source?.recycle()
        }
        if (event.eventType !in setOf(
                AccessibilityEvent.TYPE_VIEW_CLICKED,
                AccessibilityEvent.TYPE_VIEW_FOCUSED,
                AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED,
                AccessibilityEvent.TYPE_VIEW_SELECTED,
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            )) return
        if (now - lastAt < 220) return
        val node = event.source ?: rootInActiveWindow ?: return
        val text = describe(node).ifBlank { event.contentDescription?.toString().orEmpty() }
        node.recycle()
        if (text.isBlank() || text == lastSpoken) return
        lastSpoken = text
        lastAt = now
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voznova-${now}")
    }

    private fun describe(node: AccessibilityNodeInfo): String {
        val parts = ArrayList<String>()
        val label = node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
            ?: node.text?.toString()?.takeIf { it.isNotBlank() }
        if (label != null) parts.add(label)
        if (node.isClickable && node.className?.toString()?.contains("Button", true) == true) parts.add("botão")
        if (node.isCheckable) parts.add(if (node.isChecked) "marcado" else "desmarcado")
        if (node.isSelected) parts.add("selecionado")
        if (node.isScrollable && node.collectionInfo != null) {
            val info = node.collectionInfo
            parts.add("lista com ${info.rowCount} linhas e ${info.columnCount} colunas")
        }
        return parts.distinct().joinToString(", ").take(600)
    }

    override fun onInterrupt() { tts?.stop() }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown(); tone?.release(); super.onDestroy()
    }
}
