package com.tajmat.receiver.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tajmat.receiver.service.ReceiverService
import com.tajmat.receiver.ui.navigation.Route

@Composable
fun HomeScreen(nav: NavController, vm: HomeViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()
    val ctx = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Taj-mat Receiver", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status: ${if (state.running) "Running" else "Stopped"}")
                Text("IP: ${state.ip ?: "—"}")
                Text("Port: ${state.port}")
                Text("Endpoint: http://${state.ip ?: "<ip>"}:${state.port}/api/v1/play")
            }
        }
        Button(onClick = {
            if (state.running) ReceiverService.stop(ctx) else ReceiverService.start(ctx)
            vm.setRunning(!state.running)
        }) {
            Text(if (state.running) "Stop receiver" else "Start receiver")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { nav.navigate(Route.Player.path) }) { Text("Player") }
            OutlinedButton(onClick = { nav.navigate(Route.LiveScreen.path) }) { Text("Live Screen") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { nav.navigate(Route.SmartView.path) }) { Text("Smart View") }
            OutlinedButton(onClick = { nav.navigate(Route.Settings.path) }) { Text("Settings") }
        }
    }
}
