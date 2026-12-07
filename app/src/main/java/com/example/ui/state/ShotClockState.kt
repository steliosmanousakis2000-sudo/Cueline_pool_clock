package com.example.ui.state

import com.example.data.ShotClockSettings

enum class ClockStatus {
    READY,
    LIVE,
    PAUSED,
    FOUL
}

enum class ShotMode {
    BREAK_PUSH,
    SHOT,
    EXTENSION
}

enum class PlayerSide {
    PLAYER_1,
    PLAYER_2;

    fun opponent(): PlayerSide = if (this == PLAYER_1) PLAYER_2 else PLAYER_1
}

enum class MatchPhase {
    ACTIVE_CLOCK,
    PROMO_AD,
    CELEBRATION
}

data class ShotClockUiState(
    val settings: ShotClockSettings = ShotClockSettings(),
    val clockStatus: ClockStatus = ClockStatus.READY,
    val shotMode: ShotMode = ShotMode.BREAK_PUSH,
    val remainingSeconds: Int = ShotClockSettings.DEFAULT_BREAK_PUSH_TIME,
    val remainingMillis: Long = ShotClockSettings.DEFAULT_BREAK_PUSH_TIME * 1000L,
    val totalSeconds: Int = ShotClockSettings.DEFAULT_BREAK_PUSH_TIME,
    val rackNumber: Int = 1,
    val activePlayer: PlayerSide = PlayerSide.PLAYER_1,
    val currentRackBreaker: PlayerSide = PlayerSide.PLAYER_1,
    val lastRackWinner: PlayerSide? = null,
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val player1ExtensionUsed: Boolean = false,
    val player2ExtensionUsed: Boolean = false,
    val showNoExtensionFlash: Boolean = false,
    val foulNextPlayer: PlayerSide? = null,
    val matchPhase: MatchPhase = MatchPhase.ACTIVE_CLOCK,
    val matchWinner: PlayerSide? = null,
    val statusToastMessage: String? = null
) {
    val progressFraction: Float
        get() {
            val totalMs = (totalSeconds.coerceAtLeast(1) * 1000L).toFloat()
            return (remainingMillis.toFloat() / totalMs).coerceIn(0f, 1f)
        }

    val isActivePlayerExtensionUsed: Boolean
        get() = when (activePlayer) {
            PlayerSide.PLAYER_1 -> player1ExtensionUsed
            PlayerSide.PLAYER_2 -> player2ExtensionUsed
        }

    fun playerName(side: PlayerSide): String = when (side) {
        PlayerSide.PLAYER_1 -> settings.player1Name
        PlayerSide.PLAYER_2 -> settings.player2Name
    }

    fun playerScore(side: PlayerSide): Int = when (side) {
        PlayerSide.PLAYER_1 -> player1Score
        PlayerSide.PLAYER_2 -> player2Score
    }
}
