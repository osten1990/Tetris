package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator
import java.util.concurrent.Executors

class SoundManager {
    private var toneGenerator: ToneGenerator? = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    private val executor = Executors.newSingleThreadExecutor()
    var isEnabled: Boolean = true

    fun playTone(type: Int, duration: Int) {
        if (!isEnabled) return
        executor.execute {
            try {
                toneGenerator?.startTone(type, duration)
            } catch (e: Exception) {
                // Silence
            }
        }
    }

    fun playRotate() = playTone(ToneGenerator.TONE_PROP_BEEP, 30)
    fun playMove() = playTone(ToneGenerator.TONE_PROP_BEEP, 30)
    fun playUp() = playTone(ToneGenerator.TONE_PROP_BEEP, 30)
    fun playDown() = playTone(ToneGenerator.TONE_PROP_BEEP, 30)
    fun playBounce() = playTone(ToneGenerator.TONE_PROP_BEEP, 30)
    fun playGameOver() = playTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 500)
    fun playLineClear() = playTone(ToneGenerator.TONE_DTMF_A, 100)

    fun release() {
        executor.shutdown()
        toneGenerator?.release()
        toneGenerator = null
    }
}
