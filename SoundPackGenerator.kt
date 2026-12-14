package com.voznova.app

import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin

/** Offline, rule-based prompt-to-sound prototype. This is not a generative-AI model. */
object SoundPackGenerator {
    private const val SAMPLE_RATE = 44100

    fun create(contextDir: File, prompt: String): List<File> {
        require(prompt.isNotBlank()) { "Descreva como você quer os sons." }
        val seed = prompt.lowercase().hashCode().toLong()
        val base = 420 + (kotlin.math.abs(seed) % 260).toInt()
        val names = listOf("toque", "foco", "mudanca_item", "fim_lista")
        val offsets = listOf(0, 110, 220, -90)
        val dir = File(contextDir, "sound-packs").apply { mkdirs() }
        return names.mapIndexed { index, name ->
            val frequency = (base + offsets[index]).coerceIn(180, 1200)
            val file = File(dir, "${System.currentTimeMillis()}_${name}.wav")
            writeTone(file, frequency, if (index == 3) 260 else 140)
            file
        }
    }

    private fun writeTone(file: File, frequency: Int, durationMs: Int) {
        val count = SAMPLE_RATE * durationMs / 1000
        val dataBytes = count * 2
        FileOutputStream(file).use { out ->
            fun le(value: Int, bytes: Int) { repeat(bytes) { out.write((value shr (8 * it)) and 0xff) } }
            out.write("RIFF".toByteArray()); le(36 + dataBytes, 4); out.write("WAVE".toByteArray())
            out.write("fmt ".toByteArray()); le(16, 4); le(1, 2); le(1, 2); le(SAMPLE_RATE, 4)
            le(SAMPLE_RATE * 2, 4); le(2, 2); le(16, 2); out.write("data".toByteArray()); le(dataBytes, 4)
            for (i in 0 until count) {
                val fade = minOf(1.0, i / 500.0, (count - i) / 700.0).coerceAtLeast(0.0)
                val sample = (sin(2.0 * PI * frequency * i / SAMPLE_RATE) * 10000 * fade).toInt()
                le(sample and 0xffff, 2)
            }
        }
    }
}
