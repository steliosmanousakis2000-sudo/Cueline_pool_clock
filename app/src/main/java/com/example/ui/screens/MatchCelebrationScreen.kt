package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.state.PlayerSide
import com.example.ui.state.ShotClockUiState
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TournamentGold
import com.example.ui.theme.TournamentGoldContainer

@Composable
fun MatchCelebrationScreen(
    uiState: ShotClockUiState,
    onResetMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Stay on celebration screen until user explicitly taps RESET MATCH
    BackHandler { }

    val winnerSide = uiState.matchWinner
    val winnerLabel = when (winnerSide) {
        PlayerSide.PLAYER_1 -> uiState.settings.player1Name.uppercase()
        PlayerSide.PLAYER_2 -> uiState.settings.player2Name.uppercase()
        null -> "MATCH COMPLETE"
    }
    val subTitle = if (winnerSide != null) "MATCH CHAMPION" else "FINAL STANDINGS"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        TournamentGold.copy(alpha = 0.22f),
                        DeepCarbon
                    )
                )
            )
            .safeDrawingPadding()
            .padding(20.dp)
            .testTag("match_celebration_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_cueline_logo),
                contentDescription = stringResource(R.string.cd_cueline_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, TournamentGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            )

            Surface(
                color = TournamentGoldContainer,
                shape = CircleShape,
                border = BorderStroke(2.dp, TournamentGold)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Winner trophy",
                    tint = TournamentGold,
                    modifier = Modifier
                        .padding(18.dp)
                        .size(56.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TournamentGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = winnerLabel,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BroadcastTextPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, TournamentGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "FINAL SCORE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                        color = BroadcastTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FinalPlayerScoreColumn(
                            name = uiState.settings.player1Name.uppercase(),
                            score = uiState.player1Score,
                            isWinner = winnerSide == PlayerSide.PLAYER_1,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.displayMedium,
                            color = BroadcastTextSecondary
                        )
                        FinalPlayerScoreColumn(
                            name = uiState.settings.player2Name.uppercase(),
                            score = uiState.player2Score,
                            isWinner = winnerSide == PlayerSide.PLAYER_2,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    uiState.settings.raceTo?.let { raceTarget ->
                        Text(
                            text = "RACE TO $raceTarget • ${uiState.rackNumber} RACKS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    } ?: Text(
                        text = "${uiState.rackNumber} RACKS PLAYED",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onResetMatch,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TournamentGold,
                    contentColor = DeepCarbon
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("celebration_reset_match_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "  ${stringResource(R.string.celebration_reset_match)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun FinalPlayerScoreColumn(
    name: String,
    score: Int,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (isWinner) TournamentGold else BroadcastTextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isWinner) TournamentGold else ElectricCyan
        )
    }
}
