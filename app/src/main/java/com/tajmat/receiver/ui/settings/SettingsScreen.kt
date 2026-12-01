package com.tajmat.receiver.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tajmat.receiver.data.settings.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@HiltViewModel
class SettingsViewModel @Inject constructor(val store: SettingsStore) : ViewModel()

@Composable
fun SettingsScreen(nav: NavController, vm: SettingsViewModel = hiltViewModel()) {
    val scope = rememberCoroutineScope()
    var port by remember { mutableStateOf("8000") }
    var name by remember { mutableStateOf("Taj-mat") }
    var autoStart by remember { mutableStateOf(false) }
    var allowExternal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.store.port.collect { port = it.toString() }
    }
    LaunchedEffect(Unit) { vm.store.deviceName.collect { name = it } }
    LaunchedEffect(Unit) { vm.store.autoStart.collect { autoStart = it } }
    LaunchedEffect(Unit) { vm.store.allowExternal.collect { allowExternal = it } }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = port, onValueChange = { port = it }, label = { Text("Port") })
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Device name") })
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = autoStart, onCheckedChange = { autoStart = it; scope.launch { vm.store.setAutoStart(it) } })
            Text("Auto-start receiver on boot")
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = allowExternal, onCheckedChange = { allowExternal = it; scope.launch { vm.store.setAllowExternal(it) } })
            Text("Allow external network access (default off)")
        }
        Button(onClick = {
            scope.launch {
                port.toIntOrNull()?.let { vm.store.setPort(it) }
                vm.store.setDeviceName(name)
            }
        }) { Text("Save") }
        TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}
