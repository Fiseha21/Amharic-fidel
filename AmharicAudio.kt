package com.fiseha.fidelstudio.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import com.fiseha.fidelstudio.data.FeedbackPhrase
import java.util.Locale

/**
 * 100% offline Android audio helper:
 * - Uses device TextToSpeech with Amharic (am-ET) locale if installed on phone
 * - Falls back smoothly to phonetic readout so spoken feedback always plays offline
 * - Pairs quiz feedback with distinct ToneGenerator audio cues
 */
class AmharicAudio(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var hasAmharicVoice = false
    private val toneGen = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 75) }.getOrNull()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                val amLocale = Locale("am", "ET")
                val result = tts?.setLanguage(amLocale) ?: TextToSpeech.LANG_MISSING_DATA
                hasAmharicVoice =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                if (!hasAmharicVoice) {
                    tts?.language = Locale.US
                }
            }
        }
    }

    fun speak(amharicText: String, phoneticFallback: String, enabled: Boolean, rate: Float = 0.92f) {
        if (!enabled || !isReady) return
        val engine = tts ?: return
        engine.setSpeechRate(rate.coerceIn(0.65f, 1.3f))
        val textToRead = if (hasAmharicVoice) amharicText else phoneticFallback
        engine.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "fidel_utterance")
    }

    fun playQuizFeedback(phrase: FeedbackPhrase, enabled: Boolean, rate: Float = 0.92f) {
        if (!enabled) return
        if (phrase.isCorrect) {
            toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } else {
            toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 260)
        }
        val phoneticFull = "${phrase.phonetic}. ${phrase.english}"
        speak(phrase.amharic, phoneticFull, enabled = true, rate = rate)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        toneGen?.release()
    }
}
