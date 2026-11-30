package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AlertLanguageMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class TtsStatus(
    val ready: Boolean = false,
    val activeLocaleLabel: String = "Initializing TTS...",
    val isSpeaking: Boolean = false
)

class AlertAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _ttsStatus = MutableStateFlow(TtsStatus())
    val ttsStatus: StateFlow<TtsStatus> = _ttsStatus.asStateFlow()

    private var tts: TextToSpeech? = null
    private var bengaliAvailable = false
    private var bengaliLocale: Locale = Locale("bn", "BD")

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureVoices()
            } else {
                Log.w("AlertAudioManager", "TextToSpeech init failed with status: $status")
                _ttsStatus.value = TtsStatus(
                    ready = false,
                    activeLocaleLabel = "TTS Unavailable",
                    isSpeaking = false
                )
            }
        }
    }

    private fun configureVoices() {
        val engine = tts ?: return
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _ttsStatus.value = _ttsStatus.value.copy(isSpeaking = true)
            }

            override fun onDone(utteranceId: String?) {
                _ttsStatus.value = _ttsStatus.value.copy(isSpeaking = false)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _ttsStatus.value = _ttsStatus.value.copy(isSpeaking = false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _ttsStatus.value = _ttsStatus.value.copy(isSpeaking = false)
            }
        })

        val bnBd = Locale("bn", "BD")
        val bnIn = Locale("bn", "IN")
        val bdSupport = engine.isLanguageAvailable(bnBd)
        val inSupport = engine.isLanguageAvailable(bnIn)

        bengaliAvailable = when {
            bdSupport >= TextToSpeech.LANG_AVAILABLE -> {
                bengaliLocale = bnBd
                true
            }
            inSupport >= TextToSpeech.LANG_AVAILABLE -> {
                bengaliLocale = bnIn
                true
            }
            else -> false
        }

        val initialLabel = if (bengaliAvailable) {
            "bn-BD Voice Ready"
        } else {
            "en-US Fallback Ready"
        }

        _ttsStatus.value = TtsStatus(
            ready = true,
            activeLocaleLabel = initialLabel,
            isSpeaking = false
        )
    }

    fun triggerAlert(
        message: String,
        languageMode: AlertLanguageMode,
        playSound: Boolean,
        speakVoice: Boolean,
        fallbackEnglishMessage: String
    ) {
        triggerHapticPulse()
        scope.launch {
            if (playSound) {
                playHarmonicChime()
                if (speakVoice) {
                    delay(260L)
                }
            }
            if (speakVoice) {
                speakMessage(message, languageMode, fallbackEnglishMessage)
            }
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
        _ttsStatus.value = _ttsStatus.value.copy(isSpeaking = false)
    }

    private fun speakMessage(
        message: String,
        languageMode: AlertLanguageMode,
        fallbackEnglishMessage: String
    ) {
        val engine = tts ?: return
        if (!_ttsStatus.value.ready) return

        val containsBengaliChars = message.any { it in '\u0980'..'\u09FF' }
        val wantsBengali = languageMode == AlertLanguageMode.BENGALI ||
            (languageMode == AlertLanguageMode.CUSTOM && containsBengaliChars)

        val textToSpeak: String
        if (wantsBengali && bengaliAvailable) {
            engine.language = bengaliLocale
            textToSpeak = message.ifBlank { fallbackEnglishMessage }
            _ttsStatus.value = _ttsStatus.value.copy(activeLocaleLabel = "bn-BD Active")
        } else if (wantsBengali && !bengaliAvailable) {
            engine.language = Locale.US
            // Fallback to clear English if Bengali TTS voice pack is missing on device
            textToSpeak = fallbackEnglishMessage
            _ttsStatus.value = _ttsStatus.value.copy(activeLocaleLabel = "en-US Fallback")
        } else {
            engine.language = Locale.US
            textToSpeak = message.ifBlank { fallbackEnglishMessage }
            _ttsStatus.value = _ttsStatus.value.copy(activeLocaleLabel = "en-US Active")
        }

        engine.setSpeechRate(0.96f)
        engine.setPitch(1.03f)
        engine.speak(
            textToSpeak,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "charge_pulse_alert_${System.currentTimeMillis()}"
        )
    }

    private fun playHarmonicChime() {
        runCatching {
            val sampleRate = 44100
            // 4-note ascending futuristic chime: C5, E5, G5, C6
            val freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            val noteDurationSec = 0.16
            val tailSec = 0.35
            val totalSamples = ((freqs.size * noteDurationSec + tailSec) * sampleRate).toInt()
            val pcm = ShortArray(totalSamples)

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var sample = 0.0
                for (n in freqs.indices) {
                    val noteStart = n * noteDurationSec * 0.72
                    if (t >= noteStart) {
                        val localT = t - noteStart
                        val env = (1.0 - exp(-localT * 90.0)) * exp(-localT * 5.2)
                        val f = freqs[n]
                        val fundamental = sin(2.0 * PI * f * localT)
                        val harmonic = 0.28 * sin(2.0 * PI * f * 2.0 * localT)
                        sample += (fundamental + harmonic) * env * 0.28
                    }
                }
                val clamped = sample.coerceIn(-0.95, 0.95)
                pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((totalSamples.toDouble() / sampleRate) * 1000).toLong() + 40L)
            track.stop()
            track.release()
        }.onFailure { err ->
            Log.w("AlertAudioManager", "Unable to play harmonic chime", err)
        }
    }

    private fun triggerHapticPulse() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(
                            longArrayOf(0, 70, 80, 120),
                            intArrayOf(0, 180, 0, 255),
                            -1
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 70, 80, 120), -1)
                }
            }
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
