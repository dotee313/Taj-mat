package com.tajmat.receiver.ui.smartview

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/**
 * Samsung Smart View compatibility notes (plan §8):
 * - Smart View (screen mirroring) is OS-level (Miracast/Wi-Fi Direct); apps cannot control it directly.
 * - "Support" here = making Taj-mat discoverable/controllable via MediaSession + DLNA DMR,
 *   so Samsung Smart View / SmartThings / Cast can send content to the app.
 * - V1: MediaSession (Media3) + HTTP receiver. V2: DLNA DMR (Cling) + Cast SDK.
 */
@Composable
fun SmartViewScreen(nav: NavController) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Samsung Smart View", style = MaterialTheme.typography.headlineSmall)
        Text("Smart View (screen mirroring) is an OS-level feature on Samsung devices. " +
            "Taj-mat does not control it directly; instead it exposes a MediaSession and an HTTP receiver " +
            "so Smart View / SmartThings / Cast / DLNA can send media to this app.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Compatibility layer (V1):")
                Text("• MediaSession (Media3) — exposed via PlaybackService")
                Text("• HTTP receiver — POST /api/v1/play on port 8000")
                Text("• DLNA DMR — planned for V2 (Cling)")
            }
        }
        Text("To mirror your screen to a Samsung TV: use the system Quick Settings → Smart View, " +
            "then select this device if listed, or cast media to Taj-mat via its IP:port.")
        TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}
