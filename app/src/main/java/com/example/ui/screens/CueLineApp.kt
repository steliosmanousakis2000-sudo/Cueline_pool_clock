package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AboutDialog
import com.example.ui.components.ClockDisplayPanel
import com.example.ui.components.ControlDeck
import com.example.ui.components.EditPlayerDialog
import com.example.ui.components.HeaderBar
import com.example.ui.components.MatchInfoRow
import com.example.ui.components.RaceToDialog
import com.example.ui.components.ScoreboardSection
import com.example.ui.components.SettingsDialog
import com.example.ui.state.MatchPhase
import com.example.ui.state.PlayerSide
import com.example.ui.state.ShotClockViewModel
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.voice.VoiceControlUiState
import kotlinx.coroutines.launch

@Composable
fun CueLineApp(
    viewModel: ShotClockViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSettings by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showRaceToDialog by remember { mutableStateOf(false) }
    var editingPlayer by remember { mutableStateOf<PlayerSide?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceControl()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission is needed for hands-free voice control.")
            }
        }
    }

    val onMicToggleClick: () -> Unit = {
        if (voiceState.isEnabled) {
            viewModel.stopVoiceControl()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                viewModel.startVoiceControl()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    when (uiState.matchPhase) {
        MatchPhase.PROMO_AD -> {
            PromoAdScreen(
                onFinishedOrSkipped = { viewModel.onPromoAdCompletedOrSkipped() }
            )
        }

        MatchPhase.CELEBRATION -> {
            MatchCelebrationScreen(
                uiState = uiState,
                onResetMatch = { viewModel.onResetMatchClicked() }
            )
        }

        MatchPhase.ACTIVE_CLOCK -> {
            Scaffold(
                containerColor = DeepCarbon,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepCarbon)
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1100.dp)
                    ) {
                        val isLandscape = maxWidth > maxHeight && maxWidth >= 540.dp

                        if (isLandscape) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HeaderBar(
                                    voiceState = voiceState,
                                    onAboutClick = { showAbout = true },
                                    onMicToggleClick = onMicToggleClick,
                                    onSettingsClick = { showSettings = true },
                                    compact = true
                                )

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ClockDisplayPanel(
                                        uiState = uiState,
                                        onTimerTapped = { viewModel.onTimerDisplayTapped() },
                                        modifier = Modifier
                                            .weight(1.08f)
                                            .fillMaxHeight()
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MatchInfoRow(
                                                rackNumber = uiState.rackNumber,
                                                raceTo = uiState.settings.raceTo,
                                                keepScreenOn = uiState.settings.keepScreenOn,
                                                onRaceToClick = { showRaceToDialog = true },
                                                onKeepScreenOnToggle = {
                                                    viewModel.setKeepScreenOn(!uiState.settings.keepScreenOn)
                                                }
                                            )
                                            ScoreboardSection(
                                                uiState = uiState,
                                                onAddRack = { viewModel.onAddRackForPlayer(it) },
                                                onEditPlayer = { editingPlayer = it },
                                                compact = true
                                            )
                                        }

                                        ControlDeck(
                                            uiState = uiState,
                                            onStartPauseResume = { viewModel.onStartPauseResumeClicked() },
                                            onNextShot = { viewModel.onNextShotClicked() },
                                            onBreakPush = { viewModel.onBreakPushClicked() },
                                            onExtension = { viewModel.onExtensionClicked() },
                                            onSwitchTurn = { viewModel.onSwitchTurnClicked() },
                                            onNewRack = { viewModel.onNewRackClicked() },
                                            onEndMatch = { viewModel.onEndMatchClicked() },
                                            compact = true,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            // Portrait Layout
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeaderBar(
                                    voiceState = voiceState,
                                    onAboutClick = { showAbout = true },
                                    onMicToggleClick = onMicToggleClick,
                                    onSettingsClick = { showSettings = true }
                                )

                                MatchInfoRow(
                                    rackNumber = uiState.rackNumber,
                                    raceTo = uiState.settings.raceTo,
                                    keepScreenOn = uiState.settings.keepScreenOn,
                                    onRaceToClick = { showRaceToDialog = true },
                                    onKeepScreenOnToggle = {
                                        viewModel.setKeepScreenOn(!uiState.settings.keepScreenOn)
                                    }
                                )

                                ScoreboardSection(
                                    uiState = uiState,
                                    onAddRack = { viewModel.onAddRackForPlayer(it) },
                                    onEditPlayer = { editingPlayer = it }
                                )

                                ClockDisplayPanel(
                                    uiState = uiState,
                                    onTimerTapped = { viewModel.onTimerDisplayTapped() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                )

                                ControlDeck(
                                    uiState = uiState,
                                    onStartPauseResume = { viewModel.onStartPauseResumeClicked() },
                                    onNextShot = { viewModel.onNextShotClicked() },
                                    onBreakPush = { viewModel.onBreakPushClicked() },
                                    onExtension = { viewModel.onExtensionClicked() },
                                    onSwitchTurn = { viewModel.onSwitchTurnClicked() },
                                    onNewRack = { viewModel.onNewRackClicked() },
                                    onEndMatch = { viewModel.onEndMatchClicked() },
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }

                        // Live Voice Transcript Toast Overlay
                        VoiceTranscriptToast(
                            voiceState = voiceState,
                            statusToast = uiState.statusToastMessage,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .windowInsetsPadding(WindowInsets(top = 56.dp))
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showRaceToDialog) {
        RaceToDialog(
            currentRaceTo = uiState.settings.raceTo,
            onDismiss = { showRaceToDialog = false },
            onSave = { target ->
                viewModel.updateRaceTo(target)
                showRaceToDialog = false
            }
        )
    }

    editingPlayer?.let { side ->
        EditPlayerDialog(
            side = side,
            currentName = uiState.playerName(side),
            currentScore = uiState.playerScore(side),
            onDismiss = { editingPlayer = null },
            onSave = { newName, newScore ->
                viewModel.updatePlayerDetails(side, newName, newScore)
                editingPlayer = null
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            settings = uiState.settings,
            onDismiss = { showSettings = false },
            onSaveDurations = { shot, breakPush, ext ->
                viewModel.updateDurations(shot, breakPush, ext)
            },
            onKeepScreenOnChange = { viewModel.setKeepScreenOn(it) },
            onAlternateBreakChange = { viewModel.setAlternateBreak(it) },
            onAutoStartNewRackChange = { viewModel.setAutoStartOnNewRack(it) },
            onSoundEnabledChange = { viewModel.setSoundEnabled(it) },
            onTenSecondChimeChange = { viewModel.setTenSecondChimeEnabled(it) },
            onWarningBeepsChange = { viewModel.setWarningBeepsEnabled(it) },
            onFoulBuzzerChange = { viewModel.setFoulBuzzerEnabled(it) },
            onVolumeChange = { viewModel.setVolume(it) },
            onArenaNoiseSuppressionChange = { viewModel.setArenaNoiseSuppression(it) },
            onOpenAbout = {
                showSettings = false
                showAbout = true
            }
        )
    }

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }
}

@Composable
private fun VoiceTranscriptToast(
    voiceState: VoiceControlUiState,
    statusToast: String?,
    modifier: Modifier = Modifier
) {
    val showVoice = voiceState.isEnabled && (
        voiceState.liveTranscript.isNotBlank() ||
            voiceState.lastCommandLabel != null ||
            voiceState.statusNote != null ||
            voiceState.isEchoGated
        )
    val visible = showVoice || statusToast != null

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val text = when {
            statusToast != null -> statusToast
            voiceState.statusNote != null -> voiceState.statusNote
            voiceState.isEchoGated -> "Audio Echo Gate Active"
            voiceState.lastCommandLabel != null ->
                "\"${voiceState.liveTranscript}\"  ->  ${voiceState.lastCommandLabel}"
            else -> "Heard: \"${voiceState.liveTranscript}\""
        }
        val accent = when {
            statusToast != null -> BroadcastAmber
            voiceState.isEchoGated -> BroadcastAmber
            voiceState.lastCommandLabel != null -> ActiveEmerald
            else -> ElectricCyan
        }

        Surface(
            color = SlateCardElevated.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
            shadowElevation = 6.dp,
            modifier = Modifier.testTag("voice_transcript_toast")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = if (voiceState.isEchoGated) Icons.Rounded.VolumeOff else Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (voiceState.lastCommandLabel != null) BroadcastTextPrimary else BroadcastTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
