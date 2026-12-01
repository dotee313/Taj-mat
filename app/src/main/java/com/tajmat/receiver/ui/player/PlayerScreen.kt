package com.tajmat.receiver.ui.player

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.tajmat.receiver.data.media.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class PlayerViewModel @Inject constructor(val player: PlayerController) : ViewModel()

@Composable
fun PlayerScreen(nav: NavController, vm: PlayerViewModel = hiltViewModel()) {
    val ctx = LocalContext.current
    var url by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Player", style = MaterialTheme.typography.headlineSmall)
        AndroidView(
            factory = { PlayerView(it).apply { this.player = vm.player.player } },
            modifier = Modifier.fillMaxWidth().height(220.dp),
        )
        OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Stream URL") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (url.isNotBlank()) vm.player.playUri(url) }) { Text("Play") }
            OutlinedButton(onClick = { vm.player.stop() }) { Text("Stop") }
        }
        TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}
