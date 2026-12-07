package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.state.ClockStatus
import com.example.ui.state.ShotClockUiState
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCrimsonContainer
import com.example.ui.theme.BroadcastTextMuted
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TournamentGold
import com.example.ui.theme.TournamentGoldContainer

@Composable
fun ControlDeck(
    uiState: ShotClockUiState,
    onStartPauseResume: () -> Unit,
    onNextShot: () -> Unit,
    onBreakPush: () -> Unit,
    onExtension: () -> Unit,
    onSwitchTurn: () -> Unit,
    onNewRack: () -> Unit,
    onEndMatch: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val btnHeight = if (compact) 46.dp else 52.dp
    val startLabel = when (uiState.clockStatus) {
        ClockStatus.READY -> stringResource(R.string.btn_start)
        ClockStatus.LIVE -> stringResource(R.string.btn_pause)
        ClockStatus.PAUSED -> stringResource(R.string.btn_resume)
        ClockStatus.FOUL -> stringResource(R.string.btn_start)
    }
    val startIcon = if (uiState.clockStatus == ClockStatus.LIVE) {
        Icons.Rounded.Pause
    } else {
        Icons.Rounded.PlayArrow
    }

    val extUsed = uiState.isActivePlayerExtensionUsed

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (compact) Modifier else Modifier.let { it }),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        // Row 1: Primary clock controls — START/PAUSE/RESUME & NEXT SHOT (<shot time>s)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeckButton(
                label = startLabel,
                icon = startIcon,
                containerColor = when (uiState.clockStatus) {
                    ClockStatus.LIVE -> BroadcastAmber
                    else -> ElectricCyan
                },
                contentColor = DeepCarbon,
                onClick = onStartPauseResume,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight)
                    .testTag("start_pause_button")
            )

            DeckButton(
                label = stringResource(R.string.btn_next_shot_format, uiState.settings.shotTimeSeconds),
                icon = Icons.Rounded.SkipNext,
                containerColor = ElectricCyanContainer,
                contentColor = ElectricCyan,
                borderColor = ElectricCyan.copy(alpha = 0.65f),
                onClick = onNextShot,
                modifier = Modifier
                    .weight(1.15f)
                    .height(btnHeight)
                    .testTag("next_shot_button")
            )
        }

        // Row 2: BREAK / PUSH (exact label without 60s) & EXTENSION (+<ext>s)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeckButton(
                label = stringResource(R.string.btn_break_push),
                icon = Icons.Rounded.Timer,
                containerColor = SlateCardElevated,
                contentColor = BroadcastTextPrimary,
                borderColor = SlateBorder,
                onClick = onBreakPush,
                modifier = Modifier
                    .weight(1f)
                    .height(btnHeight)
                    .testTag("break_push_button")
            )

            DeckButton(
                label = stringResource(R.string.btn_extension_format, uiState.settings.extensionTimeSeconds),
                icon = Icons.Rounded.AddAlarm,
                containerColor = if (extUsed) SlateCard else TournamentGoldContainer,
                contentColor = if (extUsed) BroadcastTextMuted else TournamentGold,
                borderColor = if (extUsed) SlateBorder else TournamentGold.copy(alpha = 0.7f),
                onClick = onExtension,
                modifier = Modifier
                    .weight(1.15f)
                    .height(btnHeight)
                    .testTag("extension_button")
            )
        }

        // Row 3: SWITCH TURN, NEW RACK, END MATCH
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeckOutlinedButton(
                label = stringResource(R.string.btn_switch_turn),
                icon = Icons.Rounded.SwapHoriz,
                contentColor = BroadcastTextPrimary,
                borderColor = SlateBorder,
                onClick = onSwitchTurn,
                modifier = Modifier
                    .weight(1f)
                    .height(if (compact) 44.dp else 48.dp)
                    .testTag("switch_turn_button")
            )

            DeckOutlinedButton(
                label = stringResource(R.string.btn_new_rack),
                icon = Icons.Rounded.Refresh,
                contentColor = ElectricCyan,
                borderColor = ElectricCyan.copy(alpha = 0.45f),
                onClick = onNewRack,
                modifier = Modifier
                    .weight(1f)
                    .height(if (compact) 44.dp else 48.dp)
                    .testTag("new_rack_button")
            )

            DeckOutlinedButton(
                label = stringResource(R.string.btn_end_match),
                icon = Icons.Rounded.Flag,
                contentColor = BroadcastCrimson,
                borderColor = BroadcastCrimson.copy(alpha = 0.55f),
                containerColor = BroadcastCrimsonContainer.copy(alpha = 0.45f),
                onClick = onEndMatch,
                modifier = Modifier
                    .weight(1f)
                    .height(if (compact) 44.dp else 48.dp)
                    .testTag("end_match_button")
            )
        }
    }
}

@Composable
private fun DeckButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.height(18.dp)
        )
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeckOutlinedButton(
    label: String,
    icon: ImageVector,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SlateCard
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.height(16.dp)
        )
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
