package com.aac.playnow.presentation.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.material3.Player
import com.aac.playnow.domain.model.Trailer

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun TrailerPlayer(
    modifier: Modifier = Modifier,
    trailer: Trailer?,
    mediaUrl: String? = null,
    isLoading: Boolean = false,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        when {

            isLoading -> {
                Text(
                    text = "Loading trailer...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            !mediaUrl.isNullOrBlank() -> {

                val lifecycleOwner = LocalLifecycleOwner.current

                val player = remember(context) {
                    ExoPlayer.Builder(context).build()
                }

                LaunchedEffect(player, mediaUrl) {
                    player.setMediaItem(
                        MediaItem.fromUri(mediaUrl)
                    )

                    player.prepare()
                    player.playWhenReady = false
                }

                DisposableEffect(player, lifecycleOwner) {

                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE,
                            Lifecycle.Event.ON_STOP -> {
                                player.pause()
                            }

                            else -> Unit
                        }
                    }

                    lifecycleOwner.lifecycle.addObserver(observer)

                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        player.release()
                    }
                }

                Player(
                    player = player,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }

            trailer?.site.equals("YouTube", ignoreCase = true) &&
                    !trailer?.videoKey.isNullOrBlank() -> {

                Button(
                    colors = ButtonDefaults.buttonColors().copy(
                        containerColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    onClick = {
                        val youtubeUri =
                            "https://www.youtube.com/watch?v=${trailer.videoKey}".toUri()

                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, youtubeUri)
                        )
                    }
                ) {
                    Text(
                        text = "Watch on YouTube",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            else -> {
                Text(
                    text = "Trailer not available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}