package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.state.ClockStatus
import com.example.ui.state.ShotClockUiState
import com.example.ui.state.ShotMode
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BroadcastAmberContainer
import com.example.ui.theme.BroadcastCrimson
import com.example.ui.theme.BroadcastCrimsonContainer
import com.example.ui.theme.BroadcastTextMuted
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TournamentGold
import com.example.ui.theme.TournamentGoldContainer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ClockDisplayPanel(
    uiState: ShotClockUiState,
    onTimerTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFoul = uiState.clockStatus == ClockStatus.FOUL
    val isCritical = isFoul || uiState.remainingSeconds in 1..5
    val isAmber = !isCritical && uiState.remainingSeconds in 6..10

    val infiniteTransition = rememberInfiniteTransition(label = "criticalPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isFoul) 360 else 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val activeColor by animateColorAsState(
        targetValue = when {
            isCritical -> BroadcastCrimson
            isAmber -> BroadcastAmber
            else -> ElectricCyan
        },
        label = "clockColor"
    )

    val effectiveAlpha = if (isCritical && (uiState.clockStatus == ClockStatus.LIVE || isFoul)) {
        pulseAlpha
    } else {
        1f
    }

    val statusText = stringResource(
        when (uiState.clockStatus) {
            ClockStatus.READY -> R.string.status_ready
            ClockStatus.LIVE -> R.string.status_live
            ClockStatus.PAUSED -> R.string.status_paused
            ClockStatus.FOUL -> R.string.status_foul
        }
    )

    val modeText = stringResource(
        when (uiState.shotMode) {
            ShotMode.BREAK_PUSH -> R.string.mode_break_push
            ShotMode.SHOT -> R.string.mode_shot_clock
            ShotMode.EXTENSION -> R.string.mode_extension
        }
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = activeColor),
                onClick = onTimerTapped
            )
            .testTag("giant_timer_display"),
        color = CarbonSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isCritical) 2.dp else 1.dp,
            color = if (isCritical) BroadcastCrimson.copy(alpha = effectiveAlpha.coerceAtLeast(0.45f)) else SlateBorder
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            activeColor.copy(alpha = if (isFoul) 0.16f * effectiveAlpha else 0.10f),
                            CarbonSurface
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val availW = maxWidth
            val availH = maxHeight
            val ringSize = min(availW * 0.80f, availH * 0.68f).coerceIn(130.dp, 310.dp)
            val digitFontSize = (ringSize.value * 0.44f).coerceIn(48f, 128f).sp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top chips row: Shot Mode badge + Status chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = when (uiState.shotMode) {
                            ShotMode.EXTENSION -> TournamentGoldContainer
                            ShotMode.BREAK_PUSH -> ElectricCyanContainer
                            ShotMode.SHOT -> SlateCard
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            when (uiState.shotMode) {
                                ShotMode.EXTENSION -> TournamentGold.copy(alpha = 0.7f)
                                ShotMode.BREAK_PUSH -> ElectricCyan.copy(alpha = 0.55f)
                                ShotMode.SHOT -> SlateBorder
                            }
                        ),
                        modifier = Modifier.testTag("shot_mode_badge")
                    ) {
                        Text(
                            text = modeText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = when (uiState.shotMode) {
                                ShotMode.EXTENSION -> TournamentGold
                                ShotMode.BREAK_PUSH -> ElectricCyan
                                ShotMode.SHOT -> BroadcastTextPrimary
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        color = when (uiState.clockStatus) {
                            ClockStatus.LIVE -> activeColor.copy(alpha = 0.18f)
                            ClockStatus.PAUSED -> BroadcastAmberContainer
                            ClockStatus.FOUL -> BroadcastCrimsonContainer
                            ClockStatus.READY -> SlateCard
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            when (uiState.clockStatus) {
                                ClockStatus.LIVE -> activeColor.copy(alpha = 0.8f)
                                ClockStatus.PAUSED -> BroadcastAmber.copy(alpha = 0.8f)
                                ClockStatus.FOUL -> BroadcastCrimson
                                ClockStatus.READY -> SlateBorder
                            }
                        ),
                        modifier = Modifier.testTag("status_chip")
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = when (uiState.clockStatus) {
                                ClockStatus.LIVE -> activeColor
                                ClockStatus.PAUSED -> BroadcastAmber
                                ClockStatus.FOUL -> BroadcastCrimson
                                ClockStatus.READY -> BroadcastTextSecondary
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Center Circular Progress Ring + Massive Digital Countdown
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(ringSize)
                ) {
                    val progress = uiState.progressFraction
                    val ringStrokePx = (ringSize.value * 0.052f).coerceIn(7f, 16f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pad = ringStrokePx * 1.4f
                        val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                        val topLeft = Offset(pad, pad)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = size.minDimension / 2f - pad * 0.35f

                        // Subtle tick marks around perimeter
                        for (i in 0 until 24) {
                            val angleRad = (i * 15.0 - 90.0) * PI / 180.0
                            val innerR = outerRadius - (if (i % 6 == 0) 9f else 5f)
                            drawLine(
                                color = SlateBorder.copy(alpha = 0.55f),
                                start = Offset(
                                    center.x + (innerR * cos(angleRad)).toFloat(),
                                    center.y + (innerR * sin(angleRad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (outerRadius * cos(angleRad)).toFloat(),
                                    center.y + (outerRadius * sin(angleRad)).toFloat()
                                ),
                                strokeWidth = if (i % 6 == 0) 2.5f else 1.2f
                            )
                        }

                        // Background ring track
                        drawArc(
                            color = SlateCard,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = ringStrokePx, cap = StrokeCap.Round)
                        )

                        // Active progress arc
                        if (progress > 0f) {
                            drawArc(
                                color = activeColor.copy(alpha = effectiveAlpha),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = ringStrokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.remainingSeconds.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = digitFontSize,
                                lineHeight = digitFontSize,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isCritical) {
                                BroadcastCrimson.copy(alpha = effectiveAlpha.coerceAtLeast(0.55f))
                            } else {
                                activeColor
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = when (uiState.clockStatus) {
                                ClockStatus.READY, ClockStatus.PAUSED -> "TAP TO START"
                                ClockStatus.LIVE, ClockStatus.FOUL -> "TAP FOR NEXT SHOT"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            ),
                            color = BroadcastTextMuted
                        )
                    }
                }

                // Alert banners (Foul / No Extension Left)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedVisibility(
                        visible = isFoul,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = BroadcastCrimson.copy(alpha = (0.28f + 0.55f * effectiveAlpha).coerceIn(0f, 1f)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, BroadcastCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("foul_banner")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.time_foul_banner),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = BroadcastTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                val nextPlayer = uiState.foulNextPlayer ?: uiState.activePlayer
                                Text(
                                    text = stringResource(
                                        R.string.ball_in_hand_next_format,
                                        uiState.playerName(nextPlayer).uppercase()
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TournamentGold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = uiState.showNoExtensionFlash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = BroadcastCrimsonContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BroadcastCrimson),
                            modifier = Modifier.testTag("no_extension_flash")
                        ) {
                            Text(
                                text = stringResource(R.string.no_extension_left),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = BroadcastCrimson,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Linear LED Progress Bar
                    LedProgressBar(
                        progress = uiState.progressFraction,
                        activeColor = activeColor.copy(alpha = effectiveAlpha),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .testTag("led_progress_bar")
                    )
                }
            }
        }
    }
}

@Composable
private fun LedProgressBar(
    progress: Float,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val segments = 28
    val litCount = (progress * segments).roundToInt().coerceIn(0, segments)
    Canvas(modifier = modifier) {
        val gap = 4.dp.toPx()
        val totalGap = gap * (segments - 1)
        val segWidth = ((size.width - totalGap) / segments).coerceAtLeast(2f)
        val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        for (i in 0 until segments) {
            val isLit = i < litCount
            val x = i * (segWidth + gap)
            drawRoundRect(
                color = if (isLit) activeColor else SlateCard,
                topLeft = Offset(x, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = radius
            )
        }
    }
}
