package com.walk2earn.app.domain

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceCoachManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isInitialized = true
            }
        }
    }

    fun speak(text: String, enabled: Boolean = true) {
        if (!enabled || !isInitialized) return
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "VoiceCoach_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun announceKm(km: Int, durationSec: Int, paceMinutes: Float, enabled: Boolean = true) {
        if (!enabled || !isInitialized) return
        val mins = durationSec / 60
        val paceStr = String.format(Locale.US, "%.1f", paceMinutes)
        val text = "$km kilometer completed. Time: $mins minutes. Average pace: $paceStr minutes per kilometer."
        speak(text, enabled)
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
