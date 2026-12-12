package com.example.game

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class VibrationManager(context: Context) {
    private val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    var isEnabled: Boolean = true
    var intensity: Int = 50 // 1-100

    fun vibrate() {
        if (!isEnabled || !vibrator.hasVibrator()) return

        // Calculate duration and amplitude based on intensity (1-100)
        // Duration: 15ms (very short) to 100ms (quite long)
        val duration = (15 + (intensity * 0.85f)).toLong().coerceIn(15, 100)
        
        // Amplitude: 1 to 255
        val amplitude = (intensity * 2.55f).toInt().coerceIn(1, 255)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (vibrator.hasAmplitudeControl()) {
                // High-end devices: vary both for maximum effect
                VibrationEffect.createOneShot(duration, amplitude)
            } else {
                // Budget devices: vary duration only (amplitude will be max)
                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            // Legacy devices
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }
}
