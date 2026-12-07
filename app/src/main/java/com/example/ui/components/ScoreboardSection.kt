package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.ClockStatus
import com.example.ui.state.PlayerSide
import com.example.ui.state.ShotClockUiState
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastTextMuted
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TournamentGold
import com.example.ui.theme.TournamentGoldContainer

@Composable
fun ScoreboardSection(
    uiState: ShotClockUiState,
    onAddRack: (PlayerSide) -> Unit,
    onEditPlayer: (PlayerSide) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerScoreCard(
            name = uiState.settings.player1Name,
            score = uiState.player1Score,
            isActive = uiState.activePlayer == PlayerSide.PLAYER_1,
            isBreaker = uiState.currentRackBreaker == PlayerSide.PLAYER_1,
            extensionUsed = uiState.player1ExtensionUsed,
            isFoulActive = uiState.clockStatus == ClockStatus.FOUL && uiState.activePlayer == PlayerSide.PLAYER_1,
            onAddRack = { onAddRack(PlayerSide.PLAYER_1) },
            onEditClick = { onEditPlayer(PlayerSide.PLAYER_1) },
            testTagPrefix = "player1",
            compact = compact,
            modifier = Modifier.weight(1f)
        )

        PlayerScoreCard(
            name = uiState.settings.player2Name,
            score = uiState.player2Score,
            isActive = uiState.activePlayer == PlayerSide.PLAYER_2,
            isBreaker = uiState.currentRackBreaker == PlayerSide.PLAYER_2,
            extensionUsed = uiState.player2ExtensionUsed,
            isFoulActive = uiState.clockStatus == ClockStatus.FOUL && uiState.activePlayer == PlayerSide.PLAYER_2,
            onAddRack = { onAddRack(PlayerSide.PLAYER_2) },
            onEditClick = { onEditPlayer(PlayerSide.PLAYER_2) },
            testTagPrefix = "player2",
            compact = compact,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlayerScoreCard(
    name: String,
    score: Int,
    isActive: Boolean,
    isBreaker: Boolean,
    extensionUsed: Boolean,
    isFoulActive: Boolean,
    onAddRack: () -> Unit,
    onEditClick: () -> Unit,
    testTagPrefix: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isFoulActive -> BroadcastCrimson
            isActive -> ElectricCyan
            else -> SlateBorder
        },
        label = "cardBorder"
    )
    val cardBackground by animateColorAsState(
        targetValue = if (isActive) SlateCardElevated else SlateCard,
        label = "cardBg"
    )

    Surface(
        modifier = modifier.testTag("${testTagPrefix}_card"),
        color = cardBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (isActive) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = if (compact) 7.dp else 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            // Top row: Player Name (editable) + Extension Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onEditClick)
                        .padding(vertical = 2.dp)
                        .testTag("${testTagPrefix}_edit_button")
                ) {
                    Text(
                        text = name.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (compact) 13.sp else 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) BroadcastTextPrimary else BroadcastTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit $name",
                        tint = BroadcastTextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Per-rack extension badge: EXT / USED
                Surface(
                    color = if (extensionUsed) SlateCard else TournamentGoldContainer,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(
                        1.dp,
                        if (extensionUsed) SlateBorder else TournamentGold.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_ext_badge")
                ) {
                    Text(
                        text = if (extensionUsed) "USED" else "EXT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = if (extensionUsed) BroadcastTextMuted else TournamentGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            // Bottom row: Score (clickable to edit) + SHOOTING badge + "+1" button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = if (compact) 28.sp else 34.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) ElectricCyan else BroadcastTextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onEditClick)
                            .padding(horizontal = 4.dp)
                            .testTag("${testTagPrefix}_score_text")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (isActive) {
                            Surface(
                                color = ElectricCyanContainer,
                                shape = RoundedCornerShape(5.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(ElectricCyan)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "SHOOTING",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = ElectricCyan
                                    )
                                }
                            }
                        } else if (isBreaker) {
                            Text(
                                text = "BREAKER",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = BroadcastTextMuted
                            )
                        }
                    }
                }

                Button(
                    onClick = onAddRack,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) ElectricCyan else SlateBorder,
                        contentColor = if (isActive) DeepCarbon else BroadcastTextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(if (compact) 38.dp else 44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_add_rack_button")
                ) {
                    Text(
                        text = "+1",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
