package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ActiveEmeraldContainer
import com.example.ui.theme.BroadcastTextMuted
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TournamentGold
import com.example.ui.theme.TournamentGoldContainer

@Composable
fun MatchInfoRow(
    rackNumber: Int,
    raceTo: Int?,
    keepScreenOn: Boolean,
    onRaceToClick: () -> Unit,
    onKeepScreenOnToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Left slot: Rack badge (equal weight with right slot keeps RACE TO centered without overlap)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Surface(
                modifier = Modifier.testTag("rack_badge"),
                color = SlateCard,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Text(
                    text = "RACK $rackNumber",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = BroadcastTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }
        }

        // Center slot: RACE TO badge
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onRaceToClick)
                .testTag("race_to_badge"),
            color = if (raceTo != null) TournamentGoldContainer else SlateCard,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                1.dp,
                if (raceTo != null) TournamentGold.copy(alpha = 0.7f) else SlateBorder
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (raceTo != null) "RACE TO $raceTo" else "RACE TO: OPEN",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (raceTo != null) TournamentGold else BroadcastTextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit Race To target",
                    tint = if (raceTo != null) TournamentGold else BroadcastTextMuted,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // Right slot: Screen Always On toggle/status badge
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onKeepScreenOnToggle)
                    .testTag("wake_lock_status_badge"),
                color = if (keepScreenOn) ActiveEmeraldContainer.copy(alpha = 0.75f) else SlateCard,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (keepScreenOn) ActiveEmerald.copy(alpha = 0.45f) else SlateBorder
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (keepScreenOn) ActiveEmerald else BroadcastTextMuted)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ScreenLockPortrait,
                        contentDescription = null,
                        tint = if (keepScreenOn) ActiveEmerald else BroadcastTextMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "Screen Always On:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                lineHeight = 9.5.sp
                            ),
                            color = if (keepScreenOn) ActiveEmerald else BroadcastTextMuted,
                            maxLines = 1
                        )
                        Text(
                            text = if (keepScreenOn) "Active" else "Off",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                lineHeight = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (keepScreenOn) ActiveEmerald else BroadcastTextMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
