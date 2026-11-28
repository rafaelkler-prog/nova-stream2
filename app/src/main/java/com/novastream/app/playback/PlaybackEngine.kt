package com.novastream.app.playback

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

/**
 * Playback entry point for streams the user is authorized to access.
 * Pass a validated HTTPS URL from a trusted provider.
 */
class PlaybackEngine(context: Context) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()

    fun playAuthorizedHttpsStream(url: String) {
        require(url.startsWith("https://", ignoreCase = true)) {
            "Only HTTPS provider URLs are accepted by this starter implementation."
        }
        player.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        player.prepare()
        player.playWhenReady = true
    }

    fun release() = player.release()
}
