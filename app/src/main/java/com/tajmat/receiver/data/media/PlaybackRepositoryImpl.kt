package com.tajmat.receiver.data.media

import com.tajmat.receiver.domain.repository.PlaybackRepository
import javax.inject.Inject

class PlaybackRepositoryImpl @Inject constructor(
    private val player: PlayerController,
) : PlaybackRepository {
    override fun play(uri: String, startPositionMs: Long) = player.playUri(uri, startPositionMs)
    override fun stop() = player.stop()
    override fun pause() = player.pause()
}
