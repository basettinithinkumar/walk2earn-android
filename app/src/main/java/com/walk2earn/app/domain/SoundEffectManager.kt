package com.walk2earn.app.domain

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

object SoundEffectManager {

    fun playSuccessChime(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 90)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 150)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun vibrate(context: Context, enabled: Boolean = true) {
        if (!enabled) return
        try {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(40)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
