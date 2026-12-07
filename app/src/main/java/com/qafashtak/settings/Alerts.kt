package com.qafashtak.settings

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** light vibration + a beep when the discussion timer ends */
@Suppress("DEPRECATION")
object Alerts {
    private fun vib(ctx: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= 31)
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        else (ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)

    fun buzz(ctx: Context, ms: Long) {
        val v = vib(ctx) ?: return
        if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        else v.vibrate(ms)
    }

    fun timeUp(ctx: Context) {
        val v = vib(ctx)
        val pattern = longArrayOf(0, 300, 150, 300, 150, 500)
        if (v != null) {
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            else v.vibrate(pattern, -1)
        }
        try {
            ToneGenerator(AudioManager.STREAM_ALARM, 90).startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 900)
        } catch (e: Exception) { }
    }
}
