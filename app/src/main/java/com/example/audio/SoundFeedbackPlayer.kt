package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.SoundEffectConstants

enum class FeedbackTone {
    CLICK,
    TOGGLE_ON,
    TOGGLE_OFF,
    SEND_CONFIRM,
    LONG_PRESS
}

class SoundFeedbackPlayer(context: Context) {

    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Volatile
    private var toneGenerator: ToneGenerator? = null

    private fun getOrCreateToneGenerator(): ToneGenerator? {
        toneGenerator?.let { return it }
        return try {
            ToneGenerator(AudioManager.STREAM_SYSTEM, 70).also { toneGenerator = it }
        } catch (_: RuntimeException) {
            null
        }
    }

    fun play(tone: FeedbackTone, enabled: Boolean) {
        if (!enabled) return
        try {
            val generator = getOrCreateToneGenerator()
            if (generator != null) {
                when (tone) {
                    FeedbackTone.CLICK ->
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
                    FeedbackTone.TOGGLE_ON ->
                        generator.startTone(ToneGenerator.TONE_PROP_ACK, 55)
                    FeedbackTone.TOGGLE_OFF ->
                        generator.startTone(ToneGenerator.TONE_PROP_NACK, 45)
                    FeedbackTone.SEND_CONFIRM ->
                        generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 70)
                    FeedbackTone.LONG_PRESS ->
                        generator.startTone(ToneGenerator.TONE_PROP_PROMPT, 60)
                }
            } else {
                audioManager?.playSoundEffect(SoundEffectConstants.CLICK)
            }
        } catch (_: Exception) {
            try {
                audioManager?.playSoundEffect(SoundEffectConstants.CLICK)
            } catch (_: Exception) {
                // Ignore audio errors on muted or unsupported hardware
            }
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            toneGenerator = null
        }
    }
}
