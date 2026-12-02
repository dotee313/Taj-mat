package com.tajmat.receiver.data.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        playWhenReady = true
    }

    private val _isLiveScreen = MutableStateFlow(false)
    val isLiveScreenFlow: StateFlow<Boolean> = _isLiveScreen.asStateFlow()

    private val _liveFrame = MutableStateFlow<ByteArray?>(null)
    val liveFrame: StateFlow<ByteArray?> = _liveFrame.asStateFlow()

    val isLiveScreen: Boolean get() = _isLiveScreen.value

    fun playUri(uri: String, startPositionMs: Long = 0L) {
        stopLiveScreen()
        val item = MediaItem.fromUri(uri)
        player.setMediaItem(item, startPositionMs)
        player.prepare()
        player.play()
    }

    fun startLiveScreen() {
        player.stop()
        _liveFrame.value = null
        _isLiveScreen.value = true
    }

    fun pushLiveFrame(bytes: ByteArray) {
        _isLiveScreen.value = true
        _liveFrame.value = bytes
    }

    fun stopLiveScreen() {
        _isLiveScreen.value = false
        _liveFrame.value = null
    }

    fun stop() {
        player.stop()
        stopLiveScreen()
    }

    fun pause() { player.pause() }
    fun release() { player.release() }

    val isPlaying: Boolean get() = player.isPlaying
    fun addListener(l: Player.Listener) = player.addListener(l)
}
