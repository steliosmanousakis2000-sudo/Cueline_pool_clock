package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cueLineDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cueline_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SHOT_TIME = intPreferencesKey("shot_time_seconds")
        val BREAK_PUSH_TIME = intPreferencesKey("break_push_time_seconds")
        val EXTENSION_TIME = intPreferencesKey("extension_time_seconds")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ALTERNATE_BREAK = booleanPreferencesKey("alternate_break")
        val AUTO_START_NEW_RACK = booleanPreferencesKey("auto_start_new_rack")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val TEN_SEC_CHIME = booleanPreferencesKey("ten_second_chime")
        val WARNING_BEEPS = booleanPreferencesKey("warning_beeps")
        val FOUL_BUZZER = booleanPreferencesKey("foul_buzzer")
        val VOLUME = floatPreferencesKey("sound_volume")
        val ARENA_NOISE_SUPPRESSION = booleanPreferencesKey("arena_noise_suppression")
        val PLAYER1_NAME = stringPreferencesKey("player1_name")
        val PLAYER2_NAME = stringPreferencesKey("player2_name")
        val RACE_TO = intPreferencesKey("race_to")
    }

    val settingsFlow: Flow<ShotClockSettings> = context.cueLineDataStore.data.map { prefs ->
        val rawRaceTo = prefs[Keys.RACE_TO]
        ShotClockSettings(
            shotTimeSeconds = ShotClockSettings.clampDuration(
                prefs[Keys.SHOT_TIME] ?: ShotClockSettings.DEFAULT_SHOT_TIME
            ),
            breakPushTimeSeconds = ShotClockSettings.clampDuration(
                prefs[Keys.BREAK_PUSH_TIME] ?: ShotClockSettings.DEFAULT_BREAK_PUSH_TIME
            ),
            extensionTimeSeconds = ShotClockSettings.clampDuration(
                prefs[Keys.EXTENSION_TIME] ?: ShotClockSettings.DEFAULT_EXTENSION_TIME
            ),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            alternateBreak = prefs[Keys.ALTERNATE_BREAK] ?: false,
            autoStartOnNewRack = prefs[Keys.AUTO_START_NEW_RACK] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            tenSecondChimeEnabled = prefs[Keys.TEN_SEC_CHIME] ?: true,
            warningBeepsEnabled = prefs[Keys.WARNING_BEEPS] ?: true,
            foulBuzzerEnabled = prefs[Keys.FOUL_BUZZER] ?: true,
            volume = (prefs[Keys.VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            arenaNoiseSuppression = prefs[Keys.ARENA_NOISE_SUPPRESSION] ?: true,
            player1Name = prefs[Keys.PLAYER1_NAME]?.takeIf { it.isNotBlank() } ?: "PLAYER 1",
            player2Name = prefs[Keys.PLAYER2_NAME]?.takeIf { it.isNotBlank() } ?: "PLAYER 2",
            raceTo = rawRaceTo?.takeIf { it > 0 }
        )
    }

    suspend fun updateDurations(
        shotTimeSeconds: Int,
        breakPushTimeSeconds: Int,
        extensionTimeSeconds: Int
    ) {
        context.cueLineDataStore.edit { prefs ->
            prefs[Keys.SHOT_TIME] = ShotClockSettings.clampDuration(shotTimeSeconds)
            prefs[Keys.BREAK_PUSH_TIME] = ShotClockSettings.clampDuration(breakPushTimeSeconds)
            prefs[Keys.EXTENSION_TIME] = ShotClockSettings.clampDuration(extensionTimeSeconds)
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setAlternateBreak(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.ALTERNATE_BREAK] = enabled }
    }

    suspend fun setAutoStartOnNewRack(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.AUTO_START_NEW_RACK] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setTenSecondChimeEnabled(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.TEN_SEC_CHIME] = enabled }
    }

    suspend fun setWarningBeepsEnabled(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.WARNING_BEEPS] = enabled }
    }

    suspend fun setFoulBuzzerEnabled(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.FOUL_BUZZER] = enabled }
    }

    suspend fun setVolume(volume: Float) {
        context.cueLineDataStore.edit { it[Keys.VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setArenaNoiseSuppression(enabled: Boolean) {
        context.cueLineDataStore.edit { it[Keys.ARENA_NOISE_SUPPRESSION] = enabled }
    }

    suspend fun setPlayerNames(player1Name: String, player2Name: String) {
        context.cueLineDataStore.edit { prefs ->
            prefs[Keys.PLAYER1_NAME] = player1Name.trim().ifEmpty { "PLAYER 1" }
            prefs[Keys.PLAYER2_NAME] = player2Name.trim().ifEmpty { "PLAYER 2" }
        }
    }

    suspend fun setRaceTo(target: Int?) {
        context.cueLineDataStore.edit { prefs ->
            if (target == null || target <= 0) {
                prefs.remove(Keys.RACE_TO)
            } else {
                prefs[Keys.RACE_TO] = target
            }
        }
    }
}
