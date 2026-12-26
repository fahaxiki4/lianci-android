package com.lianword.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Plays a word directly through the device TTS engine.
 *
 * Direct playback is deliberate: several Android TTS implementations do not
 * reliably finish synthesizeToFile(), which previously left the pronunciation
 * button silent while the app waited for a callback that never arrived.
 */
class PronunciationEngine(context: Context) {
    private val appContext = context.applicationContext
    private lateinit var tts: TextToSpeech
    private var ready = false
    private var initializationFailed = false
    private var deferred: Pair<String, Boolean>? = null
    private var didShowAccentFallback = false

    init {
        tts = TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            initializationFailed = !ready

            if (ready) {
                tts.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                tts.setSpeechRate(0.9f)
                tts.setPitch(1.0f)
                deferred?.also { (word, british) -> pronounce(word, british) }
                deferred = null
            } else {
                deferred = null
                showMessage("系统语音引擎不可用，请在系统设置中启用文字转语音")
            }
        }
    }

    fun pronounce(word: String, british: Boolean) {
        if (word.isBlank()) return

        if (initializationFailed) {
            showMessage("系统语音引擎不可用，请安装或启用文字转语音服务")
            return
        }
        if (!ready) {
            deferred = word to british
            showMessage("发音引擎正在初始化，请稍候")
            return
        }

        val requestedLocale = if (british) Locale.UK else Locale.US
        val selectedLocale = when {
            supports(requestedLocale) -> requestedLocale
            supports(Locale.US) -> {
                if (british && !didShowAccentFallback) {
                    didShowAccentFallback = true
                    showMessage("未安装英式语音包，已使用美式发音")
                }
                Locale.US
            }
            supports(Locale.UK) -> Locale.UK
            supports(Locale.ENGLISH) -> Locale.ENGLISH
            else -> {
                showMessage("未安装英文语音包，请在系统文字转语音设置中下载英语语音")
                return
            }
        }

        selectVoice(selectedLocale)
        val result = tts.speak(
            word,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "word-${System.nanoTime()}",
        )
        if (result == TextToSpeech.ERROR) {
            showMessage("发音播放失败，请检查媒体音量和系统语音引擎")
        }
    }

    fun shutdown() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
    }

    private fun supports(locale: Locale): Boolean {
        return tts.isLanguageAvailable(locale) >= TextToSpeech.LANG_AVAILABLE
    }

    private fun selectVoice(locale: Locale) {
        val matchingVoice = tts.voices
            ?.filter { voice ->
                voice.locale.language == locale.language &&
                    (locale.country.isBlank() || voice.locale.country == locale.country)
            }
            ?.sortedBy { it.isNetworkConnectionRequired }
            ?.firstOrNull()

        if (matchingVoice != null) {
            tts.voice = matchingVoice
        } else {
            tts.language = locale
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
    }
}
