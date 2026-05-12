package com.banlang.petai.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.util.Locale

class AnswerFeedbackPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                val vi = Locale.forLanguageTag("vi-VN")
                tts?.language = vi
            }
        }
    }

    fun playCorrect(message: String) {
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 110)
        handler.postDelayed({ tone.startTone(ToneGenerator.TONE_PROP_ACK, 160) }, 120)
        handler.postDelayed({ tone.startTone(ToneGenerator.TONE_PROP_PROMPT, 90) }, 300)
        speak(message, pitch = 1.18f, rate = 1.03f)
    }

    fun playWrong(message: String) {
        tone.startTone(ToneGenerator.TONE_PROP_NACK, 170)
        speak(message, pitch = 0.96f, rate = 0.98f)
    }

    fun playCare(message: String) {
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
        handler.postDelayed({ tone.startTone(ToneGenerator.TONE_PROP_ACK, 130) }, 110)
        speak(message, pitch = 1.08f, rate = 1.0f)
    }

    fun release() {
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tone.release()
    }

    private fun speak(message: String, pitch: Float, rate: Float) {
        val speaker = tts ?: return
        if (!ready) return
        speaker.setPitch(pitch)
        speaker.setSpeechRate(rate)
        speaker.speak(message, TextToSpeech.QUEUE_FLUSH, null, "answer-feedback")
    }
}
