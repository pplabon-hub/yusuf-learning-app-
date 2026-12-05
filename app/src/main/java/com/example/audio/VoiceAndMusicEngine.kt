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
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private const val TAG = "VoiceAndMusicEngine"

class VoiceAndMusicEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    @Volatile
    var musicEnabled = true
    @Volatile
    var hapticsEnabled = true

    private var melodyJob: Job? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                configureSoftFemaleVoice("bn-BD")
            } else {
                Log.w(TAG, "TextToSpeech initialization failed with status=$status")
            }
        }
    }

    private fun configureSoftFemaleVoice(localeTag: String) {
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(localeTag)
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back cleanly to English if device lacks regional voice pack
            engine.setLanguage(Locale.US)
        }
        // Soft, warm, slightly higher-pitched gentle female teacher voice for a 5-year-old
        engine.setPitch(1.16f)
        engine.setSpeechRate(0.86f)

        try {
            val matchingVoices = engine.voices
                ?.filter { voice ->
                    !voice.isNetworkConnectionRequired &&
                        voice.locale.language.equals(locale.language, ignoreCase = true)
                }
                .orEmpty()
            val femaleCandidate: Voice? = matchingVoices.firstOrNull { v ->
                val n = v.name.lowercase(Locale.US)
                "female" in n || "f00" in n || "sfb" in n || "bn-bd-x-ban" in n || "sfg" in n || "tpf" in n
            } ?: matchingVoices.firstOrNull()

            if (femaleCandidate != null) {
                engine.voice = femaleCandidate
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to pick specific voice: ${e.message}")
        }
    }

    fun speak(text: String, localeTag: String = "bn-BD", flush: Boolean = true) {
        if (!ttsReady || text.isBlank()) return
        try {
            configureSoftFemaleVoice(localeTag)
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, "yusuf_utt_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w(TAG, "TTS speak error: ${e.message}")
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun playTapChime(frequencyHz: Double = 659.25) {
        if (!musicEnabled) return
        scope.launch {
            playSoftTone(frequencyHz, 120L, volume = 0.22f)
        }
    }

    fun playSuccessFanfare() {
        if (!musicEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            for (note in notes) {
                playSoftTone(note, 110L, volume = 0.25f)
                delay(15L)
            }
        }
    }

    fun playGentleTryAgain() {
        if (!musicEnabled) return
        scope.launch {
            playSoftTone(392.0, 140L, volume = 0.18f)
            delay(20L)
            playSoftTone(349.23, 180L, volume = 0.16f)
        }
    }

    fun playSongMelody(notesHz: List<Double>, tempoMs: Long, onFinished: () -> Unit = {}) {
        stopMelody()
        if (!musicEnabled || notesHz.isEmpty()) {
            onFinished()
            return
        }
        melodyJob = scope.launch {
            var completedNaturally = false
            try {
                for (note in notesHz) {
                    if (!isActive) break
                    playSoftTone(note, (tempoMs * 0.82).toLong().coerceAtLeast(120L), volume = 0.20f)
                    delay((tempoMs * 0.18).toLong().coerceAtLeast(30L))
                }
                completedNaturally = isActive
            } catch (e: CancellationException) {
                throw e
            } finally {
                if (completedNaturally) {
                    withContext(Dispatchers.Main) {
                        onFinished()
                    }
                }
            }
        }
    }

    fun stopMelody() {
        melodyJob?.cancel()
        melodyJob = null
    }

    fun vibrateGentle(strong: Boolean = false) {
        if (!hapticsEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val duration = if (strong) 45L else 22L
                    val amp = if (strong) 140 else 70
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (strong) 40L else 20L)
                }
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun playSoftTone(frequencyHz: Double, durationMs: Long, volume: Float) {
        val sampleRate = 22050
        val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
        val pcm = ShortArray(numSamples)
        val attackSamples = (numSamples * 0.12).toInt().coerceAtLeast(1)
        val releaseStart = (numSamples * 0.65).toInt().coerceAtLeast(attackSamples)

        for (i in 0 until numSamples) {
            val env = when {
                i < attackSamples -> i.toDouble() / attackSamples
                i > releaseStart -> 1.0 - ((i - releaseStart).toDouble() / (numSamples - releaseStart).coerceAtLeast(1))
                else -> 1.0
            }.coerceIn(0.0, 1.0)
            // Warm music-box timbre (fundamental + gentle 2nd harmonic)
            val phase = 2.0 * PI * i * frequencyHz / sampleRate
            val sample = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2) * env * volume
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(durationMs + 25L)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopMelody()
        stopSpeaking()
        tts?.shutdown()
        tts = null
        scope.cancel()
    }
}
