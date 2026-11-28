package com.novastream.app.playback

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun NovaPlayerScreen(
    httpsStreamUrl: String,
    title: String,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    val player = remember(httpsStreamUrl) {
        ExoPlayer.Builder(context).build().apply {
            if (httpsStreamUrl.startsWith("https://", true)) {
                setMediaItem(MediaItem.fromUri(httpsStreamUrl))
                prepare()
                playWhenReady = true
            } else {
                error = "Only authorized HTTPS stream URLs are supported."
            }
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Start) {
            IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Close", tint = Color.White) }
            Text(title, Modifier.padding(top = 12.dp), color = Color.White)
        }
        AndroidView(
            factory = {
                PlayerView(it).apply {
                    this.player = player
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                    keepScreenOn = true
                }
            },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        error?.let { Text(it, Modifier.padding(16.dp), color = Color.Red) }
        Text(
            "Playback is limited to streams you are authorized to access.",
            Modifier.padding(12.dp),
            color = Color.LightGray,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
