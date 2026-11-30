package com.bugwa

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Controller untuk mengeksekusi Teks ke Suara (TTS) dan Pesan Teks Toast di Client.
 */
object TtsToastController {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Memunculkan notifikasi Toast di layar Client dengan teks kustom dari Admin.
     */
    fun showToast(context: Context, message: String, isLong: Boolean = true) {
        if (message.isBlank()) return
        mainHandler.post {
            try {
                val duration = if (isLong) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                Toast.makeText(context.applicationContext, message, duration).show()
            } catch (_: Exception) {}
        }
    }

    /**
     * Membaca teks menjadi suara (Text-to-Speech) melalui speaker Client.
     */
    fun speakText(context: Context, text: String, languageCode: String = "id") {
        if (text.isBlank()) return
        mainHandler.post {
            try {
                if (tts == null) {
                    tts = TextToSpeech(context.applicationContext) { status ->
                        if (status == TextToSpeech.SUCCESS) {
                            isTtsInitialized = true
                            applyLanguageAndSpeak(text, languageCode)
                        }
                    }
                } else if (isTtsInitialized) {
                    applyLanguageAndSpeak(text, languageCode)
                }
            } catch (_: Exception) {}
        }
    }

    private fun applyLanguageAndSpeak(text: String, languageCode: String) {
        tts?.let { engine ->
            val locale = when (languageCode.lowercase()) {
                "en" -> Locale.US
                "ja" -> Locale.JAPAN
                else -> Locale("id", "ID")
            }
            try {
                engine.language = locale
            } catch (_: Exception) {}
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "TTS_${System.currentTimeMillis()}")
        }
    }

    fun shutdown() {
        mainHandler.post {
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (_: Exception) {}
            tts = null
            isTtsInitialized = false
        }
    }
}

