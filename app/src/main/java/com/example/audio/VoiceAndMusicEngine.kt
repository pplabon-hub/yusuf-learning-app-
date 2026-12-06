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
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

private const val TAG = "VoiceAndMusicEngine"
internal const val STUDIO_SAMPLE_RATE = 44100

/**
 * Pure 44.1 kHz studio-quality harmonic marimba/celesta PCM synthesizer with cosine ADSR
 * envelope and gentle soft-clipping (zero clicks/pops, warm overtones).
 */
internal fun synthesizeHarmonicNotePcm(
    frequencyHz: Double,
    durationMs: Long,
    volume: Float,
    sampleRate: Int = STUDIO_SAMPLE_RATE
): ShortArray {
    val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    val attackSamples = (sampleRate * 0.014).toInt().coerceIn(1, (numSamples / 3).coerceAtLeast(1))
    val releaseSamples = (sampleRate * 0.045).toInt().coerceIn(1, (numSamples / 2).coerceAtLeast(1))
    val releaseStart = (numSamples - releaseSamples).coerceAtLeast(attackSamples)

    for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val attackEnv = if (i < attackSamples) {
            0.5 * (1.0 - cos(PI * i / attackSamples))
        } else 1.0
        val releaseEnv = if (i >= releaseStart) {
            val frac = (i - releaseStart).toDouble() / releaseSamples.coerceAtLeast(1)
            0.5 * (1.0 + cos(PI * frac.coerceIn(0.0, 1.0)))
        } else 1.0
        val naturalDecay = exp(-t * 4.2)
        val env = (attackEnv * releaseEnv * (0.28 + 0.72 * naturalDecay)).coerceIn(0.0, 1.0)

        val phase = 2.0 * PI * frequencyHz * t
        val rawWave = sin(phase) * 0.68 +
            sin(phase * 2.0) * 0.20 * exp(-t * 6.0) +
            sin(phase * 3.0) * 0.08 * exp(-t * 9.5) +
            sin(phase * 1.003) * 0.04
        val warmSample = tanh(rawWave * 1.15) * env * volume
        pcm[i] = (warmSample * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
    return pcm
}

/**
 * Pure 44.1 kHz mellow acoustic harp / lullaby music-box synthesizer designed to sit softly
 * beneath a natural soft female storytelling voice without ever competing with speech clarity.
 */
internal fun synthesizeSoftHarpPcm(
    frequencyHz: Double,
    durationMs: Long,
    volume: Float = 0.11f,
    sampleRate: Int = STUDIO_SAMPLE_RATE
): ShortArray {
    val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    val attackSamples = (sampleRate * 0.028).toInt().coerceIn(1, (numSamples / 3).coerceAtLeast(1))
    val releaseSamples = (sampleRate * 0.095).toInt().coerceIn(1, (numSamples / 2).coerceAtLeast(1))
    val releaseStart = (numSamples - releaseSamples).coerceAtLeast(attackSamples)

    for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val attackEnv = if (i < attackSamples) {
            0.5 * (1.0 - cos(PI * i / attackSamples))
        } else 1.0
        val releaseEnv = if (i >= releaseStart) {
            val frac = (i - releaseStart).toDouble() / releaseSamples.coerceAtLeast(1)
            0.5 * (1.0 + cos(PI * frac.coerceIn(0.0, 1.0)))
        } else 1.0
        val dreamyDecay = exp(-t * 2.8)
        val env = (attackEnv * releaseEnv * (0.22 + 0.78 * dreamyDecay)).coerceIn(0.0, 1.0)

        val phase = 2.0 * PI * frequencyHz * t
        // Pure warm fundamental + soft sub-octave warmth + tiny music-box shimmer
        val wave = sin(phase) * 0.72 +
            sin(phase * 0.5) * 0.16 * exp(-t * 2.0) +
            sin(phase * 2.0) * 0.12 * exp(-t * 7.5)
        val sample = tanh(wave * 1.05) * env * volume
        pcm[i] = (sample * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
    return pcm
}

/**
 * Pure 44.1 kHz studio-quality fruit slice whoosh + sparkling juice splash PCM synthesizer.
 */
internal fun synthesizeFruitSlicePcm(
    durationMs: Long = 160L,
    volume: Float = 0.28f,
    sampleRate: Int = STUDIO_SAMPLE_RATE
): ShortArray {
    val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    var phase = 0.0
    for (i in 0 until numSamples) {
        val frac = i.toDouble() / numSamples
        val t = i.toDouble() / sampleRate
        val freq = 420.0 + 1160.0 * frac * frac
        phase += 2.0 * PI * freq / sampleRate
        val env = sin(PI * frac) * exp(-t * 5.0)
        val splashHarmonic = sin(2.0 * PI * 1318.5 * t) * exp(-t * 14.0) * 0.35
        val sample = tanh((sin(phase) * 0.65 + splashHarmonic) * 1.2) * env * volume
        pcm[i] = (sample * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
    return pcm
}

/**
 * Pure 44.1 kHz tactile magnetic wooden tile snap + sparkle chime for Phonics Word Builder.
 */
internal fun synthesizeMagneticSnapPcm(
    pitchMultiplier: Double = 1.0,
    durationMs: Long = 115L,
    volume: Float = 0.24f,
    sampleRate: Int = STUDIO_SAMPLE_RATE
): ShortArray {
    val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    val baseFreq = (660.0 * pitchMultiplier).coerceIn(360.0, 1450.0)
    for (i in 0 until numSamples) {
        val frac = i.toDouble() / numSamples
        val t = i.toDouble() / sampleRate
        val clickBurst = sin(2.0 * PI * (baseFreq * 1.8) * t) * exp(-t * 48.0) * 0.45
        val chimeBody = (sin(2.0 * PI * baseFreq * t) * 0.65 + sin(2.0 * PI * baseFreq * 1.5 * t) * 0.25) *
            exp(-t * 14.0)
        val env = sin(PI * frac).coerceIn(0.0, 1.0)
        val sample = tanh((clickBurst + chimeBody) * 1.15) * env * volume
        pcm[i] = (sample * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
    return pcm
}

/**
 * Pure 44.1 kHz joyful bubbly sticker pop sound for the Sticker & Reward Room.
 */
internal fun synthesizeStickerPopPcm(
    pitchMultiplier: Double = 1.0,
    durationMs: Long = 120L,
    volume: Float = 0.24f,
    sampleRate: Int = STUDIO_SAMPLE_RATE
): ShortArray {
    val numSamples = ((durationMs / 1000.0) * sampleRate).toInt().coerceAtLeast(1)
    val pcm = ShortArray(numSamples)
    var phase = 0.0
    val startHz = (340.0 * pitchMultiplier).coerceIn(240.0, 720.0)
    val endHz = (980.0 * pitchMultiplier).coerceIn(600.0, 1750.0)
    for (i in 0 until numSamples) {
        val frac = i.toDouble() / numSamples
        val t = i.toDouble() / sampleRate
        val freq = startHz + (endHz - startHz) * sin(frac * PI * 0.5)
        phase += 2.0 * PI * freq / sampleRate
        val env = sin(PI * frac) * exp(-t * 6.5)
        val sample = tanh(sin(phase) * 1.2) * env * volume
        pcm[i] = (sample * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
    return pcm
}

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
    private val pendingUtterances = ConcurrentHashMap<String, CompletableDeferred<Unit>>()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        if (utteranceId != null) {
                            pendingUtterances.remove(utteranceId)?.complete(Unit)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId != null) {
                            pendingUtterances.remove(utteranceId)?.complete(Unit)
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId != null) {
                            pendingUtterances.remove(utteranceId)?.complete(Unit)
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (utteranceId != null) {
                            pendingUtterances.remove(utteranceId)?.complete(Unit)
                        }
                    }
                })
                configureSoftFemaleVoice("bn-BD", softPoetryMode = false, gentleSpeed = false)
            } else {
                Log.w(TAG, "TextToSpeech initialization failed with status=$status")
            }
        }
    }

    private fun configureSoftFemaleVoice(
        localeTag: String,
        softPoetryMode: Boolean = false,
        gentleSpeed: Boolean = false
    ) {
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(localeTag)
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }
        // Natural, warm, soft female storytelling voice — never robotic or chipmunk-pitched
        val pitch = if (softPoetryMode) 1.04f else 1.06f
        val rate = when {
            softPoetryMode && gentleSpeed -> 0.78f
            softPoetryMode -> 0.83f
            gentleSpeed -> 0.82f
            else -> 0.88f
        }
        engine.setPitch(pitch)
        engine.setSpeechRate(rate)

        try {
            val matchingVoices = engine.voices
                ?.filter { voice ->
                    voice.locale.language.equals(locale.language, ignoreCase = true)
                }
                .orEmpty()

            // Score voices: strongly prioritize local neural high-quality female voices, penalize male/robotic engines
            val bestVoice: Voice? = matchingVoices.maxByOrNull { v ->
                var score = 0
                if (!v.isNetworkConnectionRequired) score += 45
                if (v.quality >= Voice.QUALITY_VERY_HIGH) score += 40
                else if (v.quality >= Voice.QUALITY_HIGH) score += 28
                else if (v.quality >= Voice.QUALITY_NORMAL) score += 10
                if (v.latency <= Voice.LATENCY_NORMAL) score += 12
                val n = v.name.lowercase(Locale.US)
                // Known warm female neural voice codes across Google TTS (bn-BD, en-US, ar-SA)
                if ("female" in n || "f00" in n || "sfb" in n || "sfg" in n || "tpf" in n ||
                    "tpd" in n || "iob" in n || "iol" in n || "bn-bd-x-ban" in n || "x-afh" in n ||
                    "neural" in n || "wavenet" in n || "natural" in n
                ) {
                    score += 36
                }
                if ("male" in n && "female" !in n) score -= 45
                if ("m00" in n || "sfd" in n || "tpc" in n || "iom" in n || "espeak" in n || "compact" in n) {
                    score -= 35
                }
                if (v.locale.country.equals(locale.country, ignoreCase = true)) score += 14
                score
            }

            if (bestVoice != null) {
                engine.voice = bestVoice
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to pick specific voice: ${e.message}")
        }
    }

    fun speak(
        text: String,
        localeTag: String = "bn-BD",
        flush: Boolean = true,
        softPoetryMode: Boolean = false,
        gentleSpeed: Boolean = false
    ) {
        if (!ttsReady || text.isBlank()) return
        try {
            configureSoftFemaleVoice(localeTag, softPoetryMode, gentleSpeed)
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, "yusuf_utt_${System.nanoTime()}")
        } catch (e: Exception) {
            Log.w(TAG, "TTS speak error: ${e.message}")
        }
    }

    /**
     * Speaks a line in a natural soft female voice and suspends cleanly until the voice finishes
     * reciting the entire line (no abrupt word cutoffs during poems & rhymes!).
     */
    suspend fun speakAndWait(
        text: String,
        localeTag: String = "bn-BD",
        softPoetryMode: Boolean = true,
        gentleSpeed: Boolean = false
    ) {
        if (text.isBlank()) return
        val estimatedMs = (text.length * 88L).coerceIn(1900L, 6500L)
        if (!ttsReady) {
            delay(estimatedMs)
            return
        }
        val uttId = "yusuf_poem_${System.nanoTime()}"
        val deferred = CompletableDeferred<Unit>()
        pendingUtterances[uttId] = deferred
        try {
            configureSoftFemaleVoice(localeTag, softPoetryMode, gentleSpeed)
            val rc = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, uttId)
            if (rc != TextToSpeech.SUCCESS) {
                pendingUtterances.remove(uttId)
                delay(estimatedMs)
                return
            }
            withTimeoutOrNull(estimatedMs + 3800L) {
                deferred.await()
            }
        } catch (e: CancellationException) {
            pendingUtterances.remove(uttId)
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "TTS speakAndWait error: ${e.message}")
            pendingUtterances.remove(uttId)
            delay(estimatedMs)
        } finally {
            pendingUtterances.remove(uttId)
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
            pendingUtterances.values.forEach { it.complete(Unit) }
            pendingUtterances.clear()
        } catch (_: Exception) {
        }
    }

    /** Crisp wooden marimba pop tailored for animated spring tab presses */
    fun playTabPop(pitchMultiplier: Double = 1.0) {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(
                synthesizeHarmonicNotePcm(
                    frequencyHz = (587.33 * pitchMultiplier).coerceIn(330.0, 1400.0),
                    durationMs = 85L,
                    volume = 0.20f
                ),
                durationMs = 85L
            )
        }
    }

    fun playTapChime(frequencyHz: Double = 659.25) {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(
                synthesizeHarmonicNotePcm(frequencyHz, 130L, volume = 0.23f),
                durationMs = 130L
            )
        }
    }

    /** Tactile wooden magnetic snap chime for Phonics Word Builder tiles */
    fun playMagneticSnapSound(pitchMultiplier: Double = 1.0) {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(
                synthesizeMagneticSnapPcm(pitchMultiplier = pitchMultiplier),
                durationMs = 115L
            )
        }
    }

    /** Cheerful bubbly pop sound for placing & tapping stickers in the Sticker Room */
    fun playStickerPopSound(pitchMultiplier: Double = 1.0) {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(
                synthesizeStickerPopPcm(pitchMultiplier = pitchMultiplier),
                durationMs = 120L
            )
        }
    }

    /** Juicy katana swipe + fruit splash chime for Fruit Slice & Learn */
    fun playFruitSliceSound() {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(synthesizeFruitSlicePcm(155L, volume = 0.28f), durationMs = 155L)
        }
    }

    /** Gentle harp breeze arpeggio for Animated Waving Flags */
    fun playFlagBreezeChime() {
        if (!musicEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 987.77)
            for (note in notes) {
                playPcmBuffer(synthesizeSoftHarpPcm(note, 115L, volume = 0.18f), durationMs = 115L)
                delay(12L)
            }
        }
    }

    fun playSuccessFanfare() {
        if (!musicEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
            for (note in notes) {
                playPcmBuffer(synthesizeHarmonicNotePcm(note, 115L, volume = 0.23f), durationMs = 115L)
                delay(12L)
            }
        }
    }

    fun playGentleTryAgain() {
        if (!musicEnabled) return
        scope.launch {
            playPcmBuffer(synthesizeSoftHarpPcm(440.0, 145L, volume = 0.17f), durationMs = 145L)
            delay(16L)
            playPcmBuffer(synthesizeSoftHarpPcm(392.0, 180L, volume = 0.15f), durationMs = 180L)
        }
    }

    /**
     * Loops a whisper-soft acoustic harp lullaby gently behind natural female poem recitation.
     */
    fun playGentleLullabyLoop(notesHz: List<Double>, tempoMs: Long) {
        stopMelody()
        if (!musicEnabled || notesHz.isEmpty()) return
        melodyJob = scope.launch {
            try {
                var idx = 0
                while (isActive) {
                    val note = notesHz[idx % notesHz.size]
                    val noteMs = (tempoMs * 0.92).toLong().coerceAtLeast(180L)
                    playPcmBuffer(synthesizeSoftHarpPcm(note, noteMs, volume = 0.11f), durationMs = noteMs)
                    delay((tempoMs * 0.18).toLong().coerceAtLeast(40L))
                    idx++
                }
            } catch (e: CancellationException) {
                throw e
            }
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
                    val noteMs = (tempoMs * 0.84).toLong().coerceAtLeast(125L)
                    playPcmBuffer(synthesizeSoftHarpPcm(note, noteMs, volume = 0.15f), durationMs = noteMs)
                    delay((tempoMs * 0.16).toLong().coerceAtLeast(25L))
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
                    val duration = if (strong) 36L else 16L
                    val amp = if (strong) 125 else 58
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, amp))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (strong) 36L else 16L)
                }
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun playPcmBuffer(pcm: ShortArray, durationMs: Long) {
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
                        .setSampleRate(STUDIO_SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(durationMs + 22L)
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
