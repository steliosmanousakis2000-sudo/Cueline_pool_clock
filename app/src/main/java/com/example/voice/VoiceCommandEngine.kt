package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class VoiceControlUiState(
    val isAvailable: Boolean = true,
    val isEnabled: Boolean = false,
    val isListening: Boolean = false,
    val isEchoGated: Boolean = false,
    val liveTranscript: String = "",
    val lastCommandLabel: String? = null,
    val statusNote: String? = null
)

class VoiceCommandEngine(
    context: Context,
    private val onCommandRecognized: (VoiceCommand) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(
        VoiceControlUiState(
            isAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<VoiceControlUiState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var shouldListen = false
    private var arenaNoiseSuppression = true
    private var gateUntilElapsedMs = 0L
    private var lastCommandTimeMs = 0L
    private var lastCommandFired: VoiceCommand? = null
    private var lastPartialText = ""

    private val restartRunnable = Runnable {
        if (shouldListen) {
            beginRecognitionSession()
        }
    }

    private val clearGateRunnable = Runnable {
        _state.update { it.copy(isEchoGated = false) }
    }

    fun setArenaNoiseSuppression(enabled: Boolean) {
        arenaNoiseSuppression = enabled
    }

    fun notifyAudioOutput(durationMs: Long) {
        val now = SystemClock.elapsedRealtime()
        val gateWindow = durationMs + 350L
        if (now + gateWindow > gateUntilElapsedMs) {
            gateUntilElapsedMs = now + gateWindow
        }
        mainHandler.post {
            _state.update { it.copy(isEchoGated = true) }
            mainHandler.removeCallbacks(clearGateRunnable)
            mainHandler.postDelayed(clearGateRunnable, gateWindow)
        }
    }

    fun start() {
        mainHandler.post {
            val available = SpeechRecognizer.isRecognitionAvailable(appContext)
            if (!available) {
                shouldListen = false
                _state.update {
                    it.copy(
                        isAvailable = false,
                        isEnabled = false,
                        isListening = false,
                        statusNote = "Speech recognition unavailable on this device"
                    )
                }
                return@post
            }
            shouldListen = true
            _state.update {
                it.copy(
                    isAvailable = true,
                    isEnabled = true,
                    statusNote = null
                )
            }
            beginRecognitionSession()
        }
    }

    fun stop() {
        mainHandler.post {
            shouldListen = false
            mainHandler.removeCallbacks(restartRunnable)
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
            speechRecognizer = null
            _state.update {
                it.copy(
                    isEnabled = false,
                    isListening = false,
                    liveTranscript = "",
                    statusNote = null
                )
            }
        }
    }

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        stop()
    }

    private fun beginRecognitionSession() {
        if (!shouldListen) return
        mainHandler.removeCallbacks(restartRunnable)
        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                    setRecognitionListener(createListener())
                }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 700L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 500L)
            }
            lastPartialText = ""
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isListening = false,
                    statusNote = "Voice control error: ${e.localizedMessage ?: "unavailable"}"
                )
            }
            scheduleRestart(1200L)
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (!shouldListen) return
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(restartRunnable, delayMs)
    }

    private fun isEchoGateActive(): Boolean {
        return SystemClock.elapsedRealtime() < gateUntilElapsedMs
    }

    private fun handleTranscriptCandidates(
        matches: List<String>,
        confidences: FloatArray?,
        isFinal: Boolean
    ) {
        if (matches.isEmpty()) return
        val topText = matches.first().trim()
        if (topText.isEmpty()) return

        if (isEchoGateActive()) {
            _state.update {
                it.copy(
                    isEchoGated = true,
                    liveTranscript = "Echo-gated: \"$topText\"",
                    lastCommandLabel = null
                )
            }
            return
        }

        // If arena noise suppression is active, check confidence on final results
        if (arenaNoiseSuppression && isFinal && confidences != null && confidences.isNotEmpty()) {
            val bestScore = confidences[0]
            if (bestScore in 0f..0.38f) {
                _state.update {
                    it.copy(liveTranscript = topText, lastCommandLabel = null)
                }
                return
            }
        }

        var matchedCommand: VoiceCommand? = null
        var matchedPhrase = topText
        for (idx in matches.indices) {
            val candidate = matches[idx]
            val confOk = !arenaNoiseSuppression || confidences == null ||
                idx >= confidences.size || confidences[idx] < 0f || confidences[idx] >= 0.38f
            if (!confOk) continue
            val parsed = VoiceCommandParser.parse(candidate, arenaNoiseSuppression)
            if (parsed != null) {
                matchedCommand = parsed
                matchedPhrase = candidate
                break
            }
        }

        if (matchedCommand != null) {
            val now = SystemClock.elapsedRealtime()
            val duplicateRecent = (matchedCommand == lastCommandFired && (now - lastCommandTimeMs) < 1100L)
            if (!duplicateRecent) {
                lastCommandFired = matchedCommand
                lastCommandTimeMs = now
                onCommandRecognized(matchedCommand)
                _state.update {
                    it.copy(
                        liveTranscript = matchedPhrase,
                        lastCommandLabel = matchedCommand.displayLabel,
                        isEchoGated = false
                    )
                }
            }
        } else {
            _state.update {
                it.copy(
                    liveTranscript = topText,
                    lastCommandLabel = null
                )
            }
        }
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.update { it.copy(isListening = true, statusNote = null) }
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {}

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _state.update { it.copy(isListening = false) }
        }

        override fun onError(error: Int) {
            _state.update { it.copy(isListening = false) }
            when (error) {
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    shouldListen = false
                    _state.update {
                        it.copy(
                            isEnabled = false,
                            statusNote = "Microphone permission required"
                        )
                    }
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                    try {
                        speechRecognizer?.cancel()
                    } catch (_: Exception) {
                    }
                    scheduleRestart(750L)
                }
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                    scheduleRestart(250L)
                }
                else -> {
                    scheduleRestart(900L)
                }
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
            val confidences = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
            handleTranscriptCandidates(matches, confidences, isFinal = true)
            scheduleRestart(250L)
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
            val top = matches.firstOrNull()?.trim().orEmpty()
            if (top.isNotEmpty() && top != lastPartialText) {
                lastPartialText = top
                handleTranscriptCandidates(matches, null, isFinal = false)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }
}
