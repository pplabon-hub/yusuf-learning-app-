package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "SpeechTalkBackManager"

sealed interface TalkBackListenState {
    data object Idle : TalkBackListenState
    data class Listening(val rmsLevel: Float = 0f, val partialText: String = "") : TalkBackListenState
    data class Error(val message: String) : TalkBackListenState
}

class SpeechTalkBackManager(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _listenState = MutableStateFlow<TalkBackListenState>(TalkBackListenState.Idle)
    val listenState: StateFlow<TalkBackListenState> = _listenState.asStateFlow()

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(
        localeTag: String = "bn-BD",
        onFinalTranscript: (String) -> Unit
    ) {
        mainHandler.post {
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                _listenState.value = TalkBackListenState.Error(
                    "Voice recognition service is unavailable on this device. You can still type or tap prompts!"
                )
                return@post
            }

            try {
                recognizer?.destroy()
                val sr = SpeechRecognizer.createSpeechRecognizer(appContext)
                recognizer = sr

                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _listenState.value = TalkBackListenState.Listening(rmsLevel = 0.15f, partialText = "")
                    }

                    override fun onBeginningOfSpeech() {
                        _listenState.value = TalkBackListenState.Listening(rmsLevel = 0.35f, partialText = "")
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.08f, 1f)
                        val currentPartial = (_listenState.value as? TalkBackListenState.Listening)?.partialText.orEmpty()
                        _listenState.value = TalkBackListenState.Listening(
                            rmsLevel = normalized,
                            partialText = currentPartial
                        )
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        val currentPartial = (_listenState.value as? TalkBackListenState.Listening)?.partialText.orEmpty()
                        _listenState.value = TalkBackListenState.Listening(rmsLevel = 0.1f, partialText = currentPartial)
                    }

                    override fun onError(error: Int) {
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that clearly — tap the mic and try again!"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out — tap the mic to talk to Spidey!"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for talk-back."
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue. Please retry."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "Speech recognition needs network or offline language pack."
                            else -> "Voice listener paused (code $error). Try tapping again!"
                        }
                        Log.w(TAG, "SpeechRecognizer error=$error ($msg)")
                        _listenState.value = TalkBackListenState.Error(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val best = matches?.firstOrNull()?.trim().orEmpty()
                        _listenState.value = TalkBackListenState.Idle
                        if (best.isNotBlank()) {
                            onFinalTranscript(best)
                        } else {
                            _listenState.value = TalkBackListenState.Error("Tap the mic and say something to Spidey!")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            .orEmpty()
                        if (partial.isNotBlank()) {
                            val rms = (_listenState.value as? TalkBackListenState.Listening)?.rmsLevel ?: 0.4f
                            _listenState.value = TalkBackListenState.Listening(rmsLevel = rms, partialText = partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                _listenState.value = TalkBackListenState.Listening(rmsLevel = 0.2f, partialText = "")
                sr.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start SpeechRecognizer", e)
                _listenState.value = TalkBackListenState.Error(
                    e.localizedMessage ?: "Unable to start microphone."
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                recognizer?.stopListening()
            } catch (_: Exception) {
            }
            _listenState.value = TalkBackListenState.Idle
        }
    }

    fun clearError() {
        if (_listenState.value is TalkBackListenState.Error) {
            _listenState.value = TalkBackListenState.Idle
        }
    }

    fun release() {
        mainHandler.post {
            try {
                recognizer?.destroy()
            } catch (_: Exception) {
            }
            recognizer = null
        }
    }
}
