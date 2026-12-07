package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.BroadcastTextPrimary
import com.example.ui.theme.BroadcastTextSecondary
import com.example.ui.theme.DeepCarbon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import kotlinx.coroutines.delay

@Composable
fun PromoAdScreen(
    onFinishedOrSkipped: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var secondsUntilSkip by remember { mutableIntStateOf(3) }
    var playbackFailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (secondsUntilSkip > 0) {
            delay(1000L)
            secondsUntilSkip -= 1
        }
    }

    LaunchedEffect(isMuted, mediaPlayerRef) {
        val vol = if (isMuted) 0f else 1f
        try {
            mediaPlayerRef?.setVolume(vol, vol)
        } catch (_: IllegalStateException) {
        }
    }

    BackHandler {
        if (secondsUntilSkip == 0) {
            onFinishedOrSkipped()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("promo_ad_screen")
    ) {
        if (!playbackFailed) {
            val videoUri = remember(context.packageName) {
                Uri.parse("android.resource://${context.packageName}/${R.raw.cueline_promo}")
            }
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        val videoView = VideoView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                Gravity.CENTER
                            )
                            setVideoURI(videoUri)
                            setOnPreparedListener { mp ->
                                mediaPlayerRef = mp
                                val vol = if (isMuted) 0f else 1f
                                mp.setVolume(vol, vol)
                                start()
                            }
                            setOnCompletionListener {
                                onFinishedOrSkipped()
                            }
                            setOnErrorListener { _, _, _ ->
                                playbackFailed = true
                                true
                            }
                        }
                        addView(videoView)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Graceful fallback promo card if video decoder is unavailable
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepCarbon)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cueline_logo),
                    contentDescription = stringResource(R.string.cd_cueline_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "CUELINE POOL TRAINER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Scan tables, plan shots in 3D, and sharpen every rack.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BroadcastTextSecondary
                )
            }
        }

        // Top overlay controls: Sponsor tag + Sound toggle + Skip button (after 3s)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SlateCard.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Text(
                    text = "CUELINE PROMO",
                    style = MaterialTheme.typography.labelSmall,
                    color = BroadcastTextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(SlateCard.copy(alpha = 0.85f))
                        .testTag("promo_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (isMuted) "Unmute promo video" else "Mute promo video",
                        tint = BroadcastTextPrimary
                    )
                }

                Button(
                    onClick = onFinishedOrSkipped,
                    enabled = secondsUntilSkip == 0,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = DeepCarbon,
                        disabledContainerColor = SlateCard.copy(alpha = 0.85f),
                        disabledContentColor = BroadcastTextSecondary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("promo_skip_button")
                ) {
                    if (secondsUntilSkip > 0) {
                        Text(
                            text = stringResource(R.string.promo_skip_in, secondsUntilSkip),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = " ${stringResource(R.string.promo_skip_now)}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
