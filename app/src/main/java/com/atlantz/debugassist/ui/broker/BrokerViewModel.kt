package com.atlantz.debugassist.ui.broker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.broker.BrokerClientInfo
import com.atlantz.debugassist.net.broker.BrokerState
import com.atlantz.debugassist.service.ServerRegistry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BrokerViewModel(private val settings: SettingsRepository) : ViewModel() {

    private val manager get() = ServerRegistry.broker

    val state: StateFlow<BrokerState> = manager.state
    val clients: StateFlow<List<BrokerClientInfo>> = manager.clients
    val messages: StateFlow<List<String>> = manager.messages
    val logs: StateFlow<List<String>> = manager.logs

    val brokerPort = settings.brokerPort().stateIn(viewModelScope, SharingStarted.Lazily, 1883)

    fun setPort(port: Int) = viewModelScope.launch { settings.setBrokerPort(port) }

    fun start(port: Int) {
        viewModelScope.launch {
            settings.setBrokerPort(port)
            if (manager.start(port)) {
                com.atlantz.debugassist.service.DebugServerService.start(DebugAssistApp.get())
            }
        }
    }

    fun stop() = manager.stop()

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BrokerViewModel(DebugAssistApp.get().settings) as T
    }
}
