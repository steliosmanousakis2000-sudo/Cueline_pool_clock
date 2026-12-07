package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ShotClockSettings
import com.example.ui.state.PlayerSide
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastTextMuted
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TournamentGold
import kotlin.math.roundToInt

@Composable
fun RaceToDialog(
    currentRaceTo: Int?,
    onDismiss: () -> Unit,
    onSave: (Int?) -> Unit
) {
    var input by remember { mutableStateOf(currentRaceTo?.toString() ?: "") }
    val parsed = input.trim().toIntOrNull()
    val isValid = input.isBlank() || (parsed != null && parsed in 1..999)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = BroadcastTextPrimary,
        textContentColor = BroadcastTextSecondary,
        title = {
            Text(
                text = stringResource(R.string.race_to_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.race_to_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BroadcastTextSecondary
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { next ->
                        if (next.length <= 3 && next.all { it.isDigit() }) {
                            input = next
                        }
                    },
                    label = { Text("Target Racks") },
                    placeholder = { Text("Blank = No limit") },
                    singleLine = true,
                    isError = !isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TournamentGold,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = BroadcastTextPrimary,
                        unfocusedTextColor = BroadcastTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("race_to_input")
                )
                if (!isValid) {
                    Text(
                        text = "Enter a number between 1 and 999, or leave blank.",
                        style = MaterialTheme.typography.labelSmall,
                        color = BroadcastCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = if (input.isBlank()) null else parsed
                    onSave(value)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TournamentGold,
                    contentColor = DeepCarbon
                ),
                modifier = Modifier.testTag("race_to_save_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = BroadcastTextSecondary)
            }
        }
    )
}

@Composable
fun EditPlayerDialog(
    side: PlayerSide,
    currentName: String,
    currentScore: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, score: Int) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var scoreText by remember { mutableStateOf(currentScore.toString()) }
    val scoreVal = scoreText.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = BroadcastTextPrimary,
        textContentColor = BroadcastTextSecondary,
        title = {
            Text(
                text = if (side == PlayerSide.PLAYER_1) "Edit Player 1" else "Edit Player 2",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = BroadcastTextPrimary,
                        unfocusedTextColor = BroadcastTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_player_name_input")
                )

                Text(
                    text = "Score",
                    style = MaterialTheme.typography.labelMedium,
                    color = BroadcastTextSecondary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { scoreText = (scoreVal - 1).coerceAtLeast(0).toString() },
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.testTag("edit_score_minus")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease score", tint = BroadcastTextPrimary)
                    }

                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { next ->
                            if (next.length <= 3 && next.all { it.isDigit() }) {
                                scoreText = next
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SlateBorder,
                            focusedTextColor = BroadcastTextPrimary,
                            unfocusedTextColor = BroadcastTextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_score_input")
                    )

                    OutlinedButton(
                        onClick = { scoreText = (scoreVal + 1).coerceAtMost(999).toString() },
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.testTag("edit_score_plus")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase score", tint = ElectricCyan)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, scoreVal) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = DeepCarbon
                ),
                modifier = Modifier.testTag("edit_player_save_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = BroadcastTextSecondary)
            }
        }
    )
}

@Composable
fun AboutDialog(
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val url = stringResource(R.string.about_url)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = BroadcastTextPrimary,
        textContentColor = BroadcastTextSecondary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_cueline_logo),
                    contentDescription = stringResource(R.string.cd_cueline_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.about_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = BroadcastTextPrimary
                )
                Surface(
                    color = ElectricCyanContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { uriHandler.openUri(url) }
                        .testTag("about_website_link")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = url,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = TextDecoration.Underline
                            ),
                            color = ElectricCyan
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open CueLine website",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = DeepCarbon
                ),
                modifier = Modifier.testTag("about_close_button")
            ) {
                Text(stringResource(R.string.close))
            }
        }
    )
}

@Composable
fun SettingsDialog(
    settings: ShotClockSettings,
    onDismiss: () -> Unit,
    onSaveDurations: (shotSec: Int, breakPushSec: Int, extSec: Int) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onAlternateBreakChange: (Boolean) -> Unit,
    onAutoStartNewRackChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onTenSecondChimeChange: (Boolean) -> Unit,
    onWarningBeepsChange: (Boolean) -> Unit,
    onFoulBuzzerChange: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onArenaNoiseSuppressionChange: (Boolean) -> Unit,
    onOpenAbout: () -> Unit
) {
    var shotText by remember(settings.shotTimeSeconds) {
        mutableStateOf(settings.shotTimeSeconds.toString())
    }
    var breakText by remember(settings.breakPushTimeSeconds) {
        mutableStateOf(settings.breakPushTimeSeconds.toString())
    }
    var extText by remember(settings.extensionTimeSeconds) {
        mutableStateOf(settings.extensionTimeSeconds.toString())
    }

    val shotParsed = shotText.toIntOrNull()
    val breakParsed = breakText.toIntOrNull()
    val extParsed = extText.toIntOrNull()

    val range = ShotClockSettings.MIN_DURATION_SECONDS..ShotClockSettings.MAX_DURATION_SECONDS
    val shotValid = shotParsed != null && shotParsed in range
    val breakValid = breakParsed != null && breakParsed in range
    val extValid = extParsed != null && extParsed in range
    val allDurationsValid = shotValid && breakValid && extValid

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 660.dp),
            shape = RoundedCornerShape(20.dp),
            color = CarbonSurface,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = BroadcastTextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenAbout,
                            modifier = Modifier.testTag("settings_about_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.cd_about_button),
                                tint = ElectricCyan
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = BroadcastTextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionHeader("CLOCK DURATIONS (5 – 300 SECONDS)")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DurationField(
                            label = "Shot (s)",
                            value = shotText,
                            isValid = shotValid,
                            onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) shotText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_shot_time_input")
                        )
                        DurationField(
                            label = "Break/Push (s)",
                            value = breakText,
                            isValid = breakValid,
                            onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) breakText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_break_time_input")
                        )
                        DurationField(
                            label = "Extension (s)",
                            value = extText,
                            isValid = extValid,
                            onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) extText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_ext_time_input")
                        )
                    }

                    Button(
                        onClick = {
                            if (allDurationsValid) {
                                onSaveDurations(shotParsed!!, breakParsed!!, extParsed!!)
                            }
                        },
                        enabled = allDurationsValid,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = DeepCarbon
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_save_durations_button")
                    ) {
                        Text("APPLY CLOCK DURATIONS", fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(color = SlateBorder)
                    SectionHeader("MATCH & DISPLAY")

                    SettingsToggleRow(
                        title = "Keep Screen Always On",
                        subtitle = "Prevent device sleep during match play",
                        checked = settings.keepScreenOn,
                        onCheckedChange = onKeepScreenOnChange,
                        testTag = "toggle_keep_screen_on"
                    )
                    SettingsToggleRow(
                        title = "Alternate Break",
                        subtitle = "Assign next rack break to opponent of previous rack winner",
                        checked = settings.alternateBreak,
                        onCheckedChange = onAlternateBreakChange,
                        testTag = "toggle_alternate_break"
                    )
                    SettingsToggleRow(
                        title = "Auto-Start Clock on New Rack",
                        subtitle = "Begin Break / Push countdown immediately on New Rack",
                        checked = settings.autoStartOnNewRack,
                        onCheckedChange = onAutoStartNewRackChange,
                        testTag = "toggle_auto_start_rack"
                    )

                    HorizontalDivider(color = SlateBorder)
                    SectionHeader("TOURNAMENT AUDIO")

                    SettingsToggleRow(
                        title = "Tournament Sound Effects",
                        subtitle = "Master audio toggle for chimes, beeps, and foul buzzer",
                        checked = settings.soundEnabled,
                        onCheckedChange = onSoundEnabledChange,
                        testTag = "toggle_sound_enabled"
                    )
                    SettingsToggleRow(
                        title = "Subtle 10-Second Chime",
                        subtitle = "Soft studio chime when clock hits 10 seconds",
                        checked = settings.tenSecondChimeEnabled,
                        enabled = settings.soundEnabled,
                        onCheckedChange = onTenSecondChimeChange,
                        testTag = "toggle_10s_chime"
                    )
                    SettingsToggleRow(
                        title = "5–1s Countdown Warning Beeps",
                        subtitle = "Sharp warning beep on every second from 5 down to 1",
                        checked = settings.warningBeepsEnabled,
                        enabled = settings.soundEnabled,
                        onCheckedChange = onWarningBeepsChange,
                        testTag = "toggle_warning_beeps"
                    )
                    SettingsToggleRow(
                        title = "Sustained Foul Buzzer",
                        subtitle = "Sound arena foul buzzer when clock reaches 0",
                        checked = settings.foulBuzzerEnabled,
                        enabled = settings.soundEnabled,
                        onCheckedChange = onFoulBuzzerChange,
                        testTag = "toggle_foul_buzzer"
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Audio Volume",
                                style = MaterialTheme.typography.titleMedium,
                                color = BroadcastTextPrimary
                            )
                            Text(
                                text = "${(settings.volume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricCyan
                            )
                        }
                        Slider(
                            value = settings.volume,
                            onValueChange = onVolumeChange,
                            enabled = settings.soundEnabled,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricCyan,
                                activeTrackColor = ElectricCyan,
                                inactiveTrackColor = SlateCardElevated
                            ),
                            modifier = Modifier.testTag("settings_volume_slider")
                        )
                    }

                    HorizontalDivider(color = SlateBorder)
                    SectionHeader("HANDS-FREE VOICE CONTROL")

                    SettingsToggleRow(
                        title = "Arena Noise Suppression",
                        subtitle = "Filter multi-word background chatter and low-confidence speech",
                        checked = settings.arenaNoiseSuppression,
                        onCheckedChange = onArenaNoiseSuppressionChange,
                        testTag = "toggle_arena_noise_suppression"
                    )

                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Voice Keywords (with acoustic beep gate):",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "• Start / Go / Play   • Pause / Stop / Hold\n" +
                                    "• Reset / Next / Shot   • Extension / Time\n" +
                                    "• Break / Push / Push out   • Switch / Turn\n" +
                                    "• New rack / Rack",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BroadcastTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onOpenAbout,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_about_row_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("About CueLine Pool Clock", color = ElectricCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        ),
        color = TournamentGold
    )
}

@Composable
private fun DurationField(
    label: String,
    value: String,
    isValid: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        isError = !isValid,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = SlateBorder,
            focusedTextColor = BroadcastTextPrimary,
            unfocusedTextColor = BroadcastTextPrimary
        ),
        modifier = modifier
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) BroadcastTextPrimary else BroadcastTextMuted
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = BroadcastTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepCarbon,
                checkedTrackColor = ElectricCyan,
                uncheckedThumbColor = BroadcastTextSecondary,
                uncheckedTrackColor = SlateCardElevated
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
