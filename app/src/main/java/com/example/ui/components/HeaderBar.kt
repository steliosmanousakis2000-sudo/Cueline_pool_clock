package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.voice.VoiceControlUiState

@Composable
fun HeaderBar(
    voiceState: VoiceControlUiState,
    onAboutClick: () -> Unit,
    onMicToggleClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CarbonSurface.copy(alpha = 0.94f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cueline_logo),
                    contentDescription = stringResource(R.string.cd_cueline_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (compact) 34.dp else 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.header_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (compact) 17.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    ),
                    color = BroadcastTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onAboutClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_about_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = stringResource(R.string.cd_about_button),
                        tint = BroadcastTextSecondary
                    )
                }

                val micContainerColor by animateColorAsState(
                    targetValue = if (voiceState.isEnabled) ElectricCyanContainer else SlateCard,
                    label = "micContainer"
                )
                val micTint by animateColorAsState(
                    targetValue = if (voiceState.isEnabled) ElectricCyan else BroadcastTextSecondary,
                    label = "micTint"
                )

                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = onMicToggleClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(micContainerColor)
                            .border(
                                width = 1.dp,
                                color = if (voiceState.isEnabled) ElectricCyan.copy(alpha = 0.7f) else SlateBorder,
                                shape = CircleShape
                            )
                            .testTag("header_mic_button")
                    ) {
                        Icon(
                            imageVector = if (voiceState.isEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                            contentDescription = stringResource(R.string.cd_mic_toggle),
                            tint = micTint
                        )
                    }
                    if (voiceState.isEnabled) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (voiceState.isListening) ActiveEmerald else ElectricCyan)
                        )
                    }
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings_button),
                        tint = BroadcastTextSecondary
                    )
                }
            }
        }
    }
}
