package com.example.data

data class ShotClockSettings(
    val shotTimeSeconds: Int = DEFAULT_SHOT_TIME,
    val breakPushTimeSeconds: Int = DEFAULT_BREAK_PUSH_TIME,
    val extensionTimeSeconds: Int = DEFAULT_EXTENSION_TIME,
    val keepScreenOn: Boolean = true,
    val alternateBreak: Boolean = false,
    val autoStartOnNewRack: Boolean = false,
    val soundEnabled: Boolean = true,
    val tenSecondChimeEnabled: Boolean = true,
    val warningBeepsEnabled: Boolean = true,
    val foulBuzzerEnabled: Boolean = true,
    val volume: Float = 0.85f,
    val arenaNoiseSuppression: Boolean = true,
    val player1Name: String = "PLAYER 1",
    val player2Name: String = "PLAYER 2",
    val raceTo: Int? = null
) {
    companion object {
        const val MIN_DURATION_SECONDS = 5
        const val MAX_DURATION_SECONDS = 300
        const val DEFAULT_SHOT_TIME = 30
        const val DEFAULT_BREAK_PUSH_TIME = 60
        const val DEFAULT_EXTENSION_TIME = 30

        fun clampDuration(seconds: Int): Int =
            seconds.coerceIn(MIN_DURATION_SECONDS, MAX_DURATION_SECONDS)
    }
}
