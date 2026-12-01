package com.tajmat.receiver.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.tajmat.receiver.R
import com.tajmat.receiver.data.discovery.IpDetector
import com.tajmat.receiver.data.media.PlayerController
import com.tajmat.receiver.data.server.HttpReceiver
import com.tajmat.receiver.data.settings.SettingsStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReceiverService : Service() {

    @Inject lateinit var player: PlayerController
    @Inject lateinit var settings: SettingsStore

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var httpReceiver: HttpReceiver? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildNotification())
        scope.launch {
            val port = settings.port.first()
            val allowExternal = settings.allowExternal.first()
            val ip = IpDetector.getPhoneIp()
            httpReceiver = HttpReceiver(player, port, allowExternal)
            httpReceiver?.start()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        httpReceiver?.stop()
        scope.cancel()
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val channelId = "tajmat_receiver"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Taj-mat Receiver", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Taj-mat Receiver")
            .setContentText("Listening for casts...")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val NOTIF_ID = 1001
        fun start(context: Context) {
            val i = Intent(context, ReceiverService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(i)
            else context.startService(i)
        }
        fun stop(context: Context) = context.stopService(Intent(context, ReceiverService::class.java))
    }
}
