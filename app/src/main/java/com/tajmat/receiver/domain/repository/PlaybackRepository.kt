package com.tajmat.receiver.domain.repository

interface PlaybackRepository {
    fun play(uri: String, startPositionMs: Long = 0L)
    fun stop()
    fun pause()
}
