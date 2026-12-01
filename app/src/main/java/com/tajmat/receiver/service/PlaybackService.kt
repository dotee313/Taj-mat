package com.tajmat.receiver.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.tajmat.receiver.MainActivity
import com.tajmat.receiver.R
import com.tajmat.receiver.data.media.PlayerController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * MediaSessionService exposing a MediaSession built on ExoPlayer.
 * This is what makes Taj-mat discoverable/controllable by Samsung Smart View,
 * Google Cast and DLNA controllers (V1 compatibility layer).
 */
@UnstableApi
@AndroidEntryPoint
class PlaybackService : MediaSessionService() {

    @Inject lateinit var playerController: PlayerController

    private var mediaSession: MediaSession? = null

    @UnstableApi
    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSession.Builder(this, playerController.player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }
}
