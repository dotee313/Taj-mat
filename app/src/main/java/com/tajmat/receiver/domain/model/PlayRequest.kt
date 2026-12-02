package com.tajmat.receiver.domain.model

import kotlinx.serialization.Serializable

/**
 * Mirrors SuperCast's receiver protocol:
 * POST /api/v1/play  { "stream_type","media_type","action","uri","time" }
 */
@Serializable
data class PlayRequest(
    val stream_type: String = "net",
    val media_type: String = "video",
    val action: String = "play",
    val uri: String? = null,
    val time: Long = 0L,
)

enum class MediaType { VIDEO, AUDIO, IMAGE }
enum class PlayAction { PLAY, STOP, PAUSE }
