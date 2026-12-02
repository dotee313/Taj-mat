package com.tajmat.receiver.ui.screen

import android.graphics.BitmapFactory
import android.widget.ImageView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.tajmat.receiver.data.media.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LiveScreenViewModel @Inject constructor(val player: PlayerController) : ViewModel()

@Composable
fun LiveScreen(nav: NavController, vm: LiveScreenViewModel = hiltViewModel()) {
    val frame by vm.player.liveFrame.collectAsState()
    val active by vm.player.isLiveScreenFlow.collectAsState()
    val bitmap = remember(frame) {
        frame?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Live Screen", style = MaterialTheme.typography.headlineSmall)
        Text("App-level live screen receiver. Send JPEG frames to /api/v1/screen/frame.")
        Text("Status: ${if (active) "Live" else "Idle"} · Frame: ${if (bitmap != null) "received" else "waiting"}")

        AndroidView(
            factory = {
                ImageView(it).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    adjustViewBounds = true
                }
            },
            update = { it.setImageBitmap(bitmap) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        Text("POST /api/v1/play with media_type=screen starts live mode.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.player.startLiveScreen() }) { Text("Start receiver") }
            OutlinedButton(onClick = { vm.player.stop() }) { Text("Stop") }
            TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
        }
    }
}
