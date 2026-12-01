package com.tajmat.receiver.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajmat.receiver.data.discovery.IpDetector
import com.tajmat.receiver.data.settings.SettingsStore
import com.tajmat.receiver.service.ReceiverService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val running: Boolean = false,
    val ip: String? = null,
    val port: Int = 8000,
    val deviceName: String = "Taj-mat",
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settings: SettingsStore,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(settings.port, settings.deviceName) { port, name ->
                HomeState(running = _state.value.running, ip = IpDetector.getPhoneIp(), port = port, deviceName = name)
            }.collect { _state.value = it }
        }
    }

    fun setRunning(r: Boolean) { _state.value = _state.value.copy(running = r) }
    fun refreshIp() { _state.value = _state.value.copy(ip = IpDetector.getPhoneIp()) }
}
