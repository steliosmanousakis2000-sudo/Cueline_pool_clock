package com.example.ui.state

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TournamentAudioEngine
import com.example.data.SettingsRepository
import com.example.data.ShotClockSettings
import com.example.voice.VoiceCommand
import com.example.voice.VoiceCommandEngine
import com.example.voice.VoiceControlUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

class ShotClockViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    private val _uiState = MutableStateFlow(ShotClockUiState())
    val uiState: StateFlow<ShotClockUiState> = _uiState.asStateFlow()

    private lateinit var voiceEngine: VoiceCommandEngine
    private lateinit var audioEngine: TournamentAudioEngine

    val voiceState: StateFlow<VoiceControlUiState>
        get() = voiceEngine.state

    private var timerJob: Job? = null
    private var noExtFlashJob: Job? = null
    private var toastJob: Job? = null
    private var initializedFromDataStore = false

    init {
        voiceEngine = VoiceCommandEngine(application) { command ->
            handleVoiceCommand(command)
        }
        audioEngine = TournamentAudioEngine(application) { durationMs ->
            voiceEngine.notifyAudioOutput(durationMs)
        }

        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { saved ->
                voiceEngine.setArenaNoiseSuppression(saved.arenaNoiseSuppression)
                _uiState.update { current ->
                    if (!initializedFromDataStore) {
                        initializedFromDataStore = true
                        current.copy(
                            settings = saved,
                            remainingSeconds = saved.breakPushTimeSeconds,
                            remainingMillis = saved.breakPushTimeSeconds * 1000L,
                            totalSeconds = saved.breakPushTimeSeconds,
                            shotMode = ShotMode.BREAK_PUSH,
                            clockStatus = ClockStatus.READY
                        )
                    } else {
                        // If clock is READY and hasn't started ticking in current mode, update duration immediately
                        val shouldUpdateIdleDuration = current.clockStatus == ClockStatus.READY &&
                            current.remainingMillis == current.totalSeconds * 1000L
                        val updatedTotal = when {
                            !shouldUpdateIdleDuration -> current.totalSeconds
                            current.shotMode == ShotMode.BREAK_PUSH -> saved.breakPushTimeSeconds
                            current.shotMode == ShotMode.SHOT -> saved.shotTimeSeconds
                            else -> current.totalSeconds
                        }
                        current.copy(
                            settings = saved,
                            remainingSeconds = if (shouldUpdateIdleDuration) updatedTotal else current.remainingSeconds,
                            remainingMillis = if (shouldUpdateIdleDuration) updatedTotal * 1000L else current.remainingMillis,
                            totalSeconds = updatedTotal
                        )
                    }
                }
            }
        }
    }

    fun onStartPauseResumeClicked() {
        val state = _uiState.value
        when (state.clockStatus) {
            ClockStatus.READY, ClockStatus.PAUSED -> startCountdown()
            ClockStatus.LIVE -> pauseCountdown()
            ClockStatus.FOUL -> nextShot(autoStart = true)
        }
    }

    fun onTimerDisplayTapped() {
        val state = _uiState.value
        when (state.clockStatus) {
            ClockStatus.READY, ClockStatus.PAUSED -> startCountdown()
            ClockStatus.LIVE, ClockStatus.FOUL -> nextShot(autoStart = true)
        }
    }

    fun onNextShotClicked() {
        nextShot(autoStart = true)
    }

    fun onBreakPushClicked() {
        stopTimer()
        val breakTime = _uiState.value.settings.breakPushTimeSeconds
        _uiState.update {
            it.copy(
                clockStatus = ClockStatus.READY,
                shotMode = ShotMode.BREAK_PUSH,
                remainingSeconds = breakTime,
                remainingMillis = breakTime * 1000L,
                totalSeconds = breakTime,
                foulNextPlayer = null,
                showNoExtensionFlash = false
            )
        }
    }

    fun onExtensionClicked() {
        val current = _uiState.value
        if (current.clockStatus == ClockStatus.FOUL) {
            showToast("Cannot extend after time foul")
            return
        }
        if (current.isActivePlayerExtensionUsed) {
            if (current.settings.soundEnabled) {
                audioEngine.playExtensionDenied(current.settings.volume)
            }
            triggerNoExtensionFlash()
            return
        }

        val addSec = current.settings.extensionTimeSeconds
        val newRemainingMillis = current.remainingMillis + addSec * 1000L
        val newRemainingSec = ceil(newRemainingMillis / 1000.0).toInt()
        val newTotal = maxOf(current.totalSeconds, newRemainingSec)

        if (current.settings.soundEnabled) {
            audioEngine.playExtensionChime(current.settings.volume)
        }

        _uiState.update { state ->
            state.copy(
                remainingSeconds = newRemainingSec,
                remainingMillis = newRemainingMillis,
                totalSeconds = newTotal,
                shotMode = ShotMode.EXTENSION,
                player1ExtensionUsed = if (state.activePlayer == PlayerSide.PLAYER_1) true else state.player1ExtensionUsed,
                player2ExtensionUsed = if (state.activePlayer == PlayerSide.PLAYER_2) true else state.player2ExtensionUsed,
                showNoExtensionFlash = false
            )
        }
    }

    fun onSwitchTurnClicked() {
        _uiState.update { state ->
            val switched = state.activePlayer.opponent()
            if (state.clockStatus == ClockStatus.FOUL) {
                val shotTime = state.settings.shotTimeSeconds
                state.copy(
                    activePlayer = switched,
                    clockStatus = ClockStatus.READY,
                    shotMode = ShotMode.SHOT,
                    remainingSeconds = shotTime,
                    remainingMillis = shotTime * 1000L,
                    totalSeconds = shotTime,
                    foulNextPlayer = null
                )
            } else {
                state.copy(
                    activePlayer = switched,
                    foulNextPlayer = null,
                    showNoExtensionFlash = false
                )
            }
        }
    }

    fun onNewRackClicked() {
        startNewRack()
    }

    fun onAddRackForPlayer(side: PlayerSide) {
        val current = _uiState.value
        val newP1 = if (side == PlayerSide.PLAYER_1) current.player1Score + 1 else current.player1Score
        val newP2 = if (side == PlayerSide.PLAYER_2) current.player2Score + 1 else current.player2Score
        val winnerScore = if (side == PlayerSide.PLAYER_1) newP1 else newP2
        val raceTarget = current.settings.raceTo

        _uiState.update {
            it.copy(
                player1Score = newP1,
                player2Score = newP2,
                lastRackWinner = side
            )
        }

        if (raceTarget != null && winnerScore >= raceTarget) {
            endMatch(explicitWinner = side)
        }
    }

    fun onEndMatchClicked() {
        endMatch(explicitWinner = null)
    }

    fun onPromoAdCompletedOrSkipped() {
        _uiState.update {
            it.copy(matchPhase = MatchPhase.CELEBRATION)
        }
    }

    fun onResetMatchClicked() {
        stopTimer()
        val breakTime = _uiState.value.settings.breakPushTimeSeconds
        _uiState.update {
            it.copy(
                clockStatus = ClockStatus.READY,
                shotMode = ShotMode.BREAK_PUSH,
                remainingSeconds = breakTime,
                remainingMillis = breakTime * 1000L,
                totalSeconds = breakTime,
                rackNumber = 1,
                activePlayer = PlayerSide.PLAYER_1,
                currentRackBreaker = PlayerSide.PLAYER_1,
                lastRackWinner = null,
                player1Score = 0,
                player2Score = 0,
                player1ExtensionUsed = false,
                player2ExtensionUsed = false,
                showNoExtensionFlash = false,
                foulNextPlayer = null,
                matchPhase = MatchPhase.ACTIVE_CLOCK,
                matchWinner = null
            )
        }
    }

    fun updatePlayerDetails(side: PlayerSide, name: String, score: Int) {
        val safeScore = score.coerceAtLeast(0)
        val current = _uiState.value
        val p1Name = if (side == PlayerSide.PLAYER_1) name.trim().ifEmpty { "PLAYER 1" } else current.settings.player1Name
        val p2Name = if (side == PlayerSide.PLAYER_2) name.trim().ifEmpty { "PLAYER 2" } else current.settings.player2Name

        viewModelScope.launch {
            settingsRepository.setPlayerNames(p1Name, p2Name)
        }

        val newP1Score = if (side == PlayerSide.PLAYER_1) safeScore else current.player1Score
        val newP2Score = if (side == PlayerSide.PLAYER_2) safeScore else current.player2Score

        _uiState.update {
            it.copy(
                player1Score = newP1Score,
                player2Score = newP2Score
            )
        }

        val raceTarget = current.settings.raceTo
        if (raceTarget != null && safeScore >= raceTarget) {
            endMatch(explicitWinner = side)
        }
    }

    fun updateRaceTo(target: Int?) {
        val sanitized = target?.takeIf { it > 0 }
        viewModelScope.launch {
            settingsRepository.setRaceTo(sanitized)
        }
        val state = _uiState.value
        if (sanitized != null) {
            when {
                state.player1Score >= sanitized -> endMatch(explicitWinner = PlayerSide.PLAYER_1)
                state.player2Score >= sanitized -> endMatch(explicitWinner = PlayerSide.PLAYER_2)
            }
        }
    }

    fun updateDurations(shotSec: Int, breakPushSec: Int, extSec: Int) {
        viewModelScope.launch {
            settingsRepository.updateDurations(shotSec, breakPushSec, extSec)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setKeepScreenOn(enabled) }
    }

    fun setAlternateBreak(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAlternateBreak(enabled) }
    }

    fun setAutoStartOnNewRack(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoStartOnNewRack(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setTenSecondChimeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setTenSecondChimeEnabled(enabled) }
    }

    fun setWarningBeepsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWarningBeepsEnabled(enabled) }
    }

    fun setFoulBuzzerEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFoulBuzzerEnabled(enabled) }
    }

    fun setVolume(volume: Float) {
        viewModelScope.launch { settingsRepository.setVolume(volume) }
    }

    fun setArenaNoiseSuppression(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setArenaNoiseSuppression(enabled) }
    }

    fun toggleVoiceControl() {
        if (voiceEngine.state.value.isEnabled) {
            voiceEngine.stop()
        } else {
            voiceEngine.start()
        }
    }

    fun startVoiceControl() {
        voiceEngine.start()
    }

    fun stopVoiceControl() {
        voiceEngine.stop()
    }

    private fun handleVoiceCommand(command: VoiceCommand) {
        if (_uiState.value.matchPhase != MatchPhase.ACTIVE_CLOCK) return
        when (command) {
            VoiceCommand.START -> {
                val status = _uiState.value.clockStatus
                if (status == ClockStatus.READY || status == ClockStatus.PAUSED) {
                    startCountdown()
                } else if (status == ClockStatus.FOUL) {
                    nextShot(autoStart = true)
                }
            }
            VoiceCommand.PAUSE -> {
                if (_uiState.value.clockStatus == ClockStatus.LIVE) {
                    pauseCountdown()
                }
            }
            VoiceCommand.NEXT_SHOT -> nextShot(autoStart = true)
            VoiceCommand.EXTENSION -> onExtensionClicked()
            VoiceCommand.BREAK_PUSH -> onBreakPushClicked()
            VoiceCommand.SWITCH_TURN -> onSwitchTurnClicked()
            VoiceCommand.NEW_RACK -> startNewRack()
        }
    }

    private fun nextShot(autoStart: Boolean) {
        stopTimer()
        val shotTime = _uiState.value.settings.shotTimeSeconds
        _uiState.update {
            it.copy(
                clockStatus = if (autoStart) ClockStatus.LIVE else ClockStatus.READY,
                shotMode = ShotMode.SHOT,
                remainingSeconds = shotTime,
                remainingMillis = shotTime * 1000L,
                totalSeconds = shotTime,
                foulNextPlayer = null,
                showNoExtensionFlash = false
            )
        }
        if (autoStart) {
            launchTicker()
        }
    }

    private fun startNewRack() {
        stopTimer()
        val state = _uiState.value
        val breakTime = state.settings.breakPushTimeSeconds
        val referencePlayer = state.lastRackWinner ?: state.currentRackBreaker
        val nextBreaker = if (state.settings.alternateBreak) {
            referencePlayer.opponent()
        } else {
            state.lastRackWinner ?: state.currentRackBreaker
        }
        val autoStart = state.settings.autoStartOnNewRack

        _uiState.update {
            it.copy(
                rackNumber = it.rackNumber + 1,
                activePlayer = nextBreaker,
                currentRackBreaker = nextBreaker,
                lastRackWinner = null,
                player1ExtensionUsed = false,
                player2ExtensionUsed = false,
                showNoExtensionFlash = false,
                foulNextPlayer = null,
                shotMode = ShotMode.BREAK_PUSH,
                remainingSeconds = breakTime,
                remainingMillis = breakTime * 1000L,
                totalSeconds = breakTime,
                clockStatus = if (autoStart) ClockStatus.LIVE else ClockStatus.READY
            )
        }
        if (autoStart) {
            launchTicker()
        }
    }

    private fun endMatch(explicitWinner: PlayerSide?) {
        stopTimer()
        val current = _uiState.value
        val resolvedWinner = explicitWinner ?: when {
            current.player1Score > current.player2Score -> PlayerSide.PLAYER_1
            current.player2Score > current.player1Score -> PlayerSide.PLAYER_2
            else -> null
        }
        _uiState.update {
            it.copy(
                clockStatus = if (it.clockStatus == ClockStatus.LIVE) ClockStatus.PAUSED else it.clockStatus,
                matchPhase = MatchPhase.PROMO_AD,
                matchWinner = resolvedWinner
            )
        }
    }

    private fun startCountdown() {
        if (_uiState.value.remainingMillis <= 0L) return
        _uiState.update {
            it.copy(
                clockStatus = ClockStatus.LIVE,
                foulNextPlayer = null
            )
        }
        launchTicker()
    }

    private fun pauseCountdown() {
        stopTimer()
        _uiState.update {
            if (it.clockStatus == ClockStatus.LIVE) {
                it.copy(clockStatus = ClockStatus.PAUSED)
            } else {
                it
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun launchTicker() {
        stopTimer()
        timerJob = viewModelScope.launch {
            var lastWallMs = SystemClock.elapsedRealtime()
            while (true) {
                delay(40L)
                val nowWallMs = SystemClock.elapsedRealtime()
                val deltaMs = (nowWallMs - lastWallMs).coerceAtLeast(0L)
                lastWallMs = nowWallMs

                val current = _uiState.value
                if (current.clockStatus != ClockStatus.LIVE) break

                val prevSec = current.remainingSeconds
                val nextMillis = (current.remainingMillis - deltaMs).coerceAtLeast(0L)
                val nextSec = ceil(nextMillis / 1000.0).toInt()

                if (nextSec < prevSec) {
                    onSecondBoundaryCrossed(nextSec, current.settings)
                }

                if (nextMillis <= 0L) {
                    handleTimeFoul()
                    break
                } else {
                    _uiState.update {
                        it.copy(
                            remainingMillis = nextMillis,
                            remainingSeconds = nextSec
                        )
                    }
                }
            }
        }
    }

    private fun onSecondBoundaryCrossed(newSecond: Int, settings: ShotClockSettings) {
        if (!settings.soundEnabled) return
        when {
            newSecond == 10 && settings.tenSecondChimeEnabled -> {
                audioEngine.playTenSecondChime(settings.volume)
            }
            newSecond in 1..5 && settings.warningBeepsEnabled -> {
                audioEngine.playWarningBeep(newSecond, settings.volume)
            }
        }
    }

    private fun handleTimeFoul() {
        val current = _uiState.value
        if (current.settings.soundEnabled && current.settings.foulBuzzerEnabled) {
            audioEngine.playFoulBuzzer(current.settings.volume)
        }
        val nextUp = current.activePlayer.opponent()
        _uiState.update {
            it.copy(
                clockStatus = ClockStatus.FOUL,
                remainingMillis = 0L,
                remainingSeconds = 0,
                activePlayer = nextUp,
                foulNextPlayer = nextUp
            )
        }
    }

    private fun triggerNoExtensionFlash() {
        noExtFlashJob?.cancel()
        _uiState.update { it.copy(showNoExtensionFlash = true) }
        noExtFlashJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(showNoExtensionFlash = false) }
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(statusToastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(statusToastMessage = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        voiceEngine.destroy()
        audioEngine.release()
    }
}
