package com.tajmat.receiver.data.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        playWhenReady = true
    }

    fun playUri(uri: String, startPositionMs: Long = 0L) {
        val item = MediaItem.fromUri(uri)
        player.setMediaItem(item, startPositionMs)
        player.prepare()
        player.play()
    }

    fun stop() { player.stop() }
    fun pause() { player.pause() }
    fun release() { player.release() }

    val isPlaying: Boolean get() = player.isPlaying
    fun addListener(l: Player.Listener) = player.addListener(l)
}
