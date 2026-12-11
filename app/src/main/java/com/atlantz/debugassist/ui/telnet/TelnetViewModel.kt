package com.atlantz.debugassist.ui.telnet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.data.HostEntry
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.telnet.TelnetSessionManager
import com.atlantz.debugassist.net.telnet.TelnetState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TelnetViewModel(private val settings: SettingsRepository) : ViewModel() {

    val manager = TelnetSessionManager()

    val state: StateFlow<TelnetState> = manager.state
    val lines: StateFlow<List<com.atlantz.debugassist.ui.components.TerminalLine>> = manager.lines

    val history: StateFlow<List<HostEntry>> =
        settings.telnetHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _savedCred = MutableStateFlow<SettingsRepository.DeviceCred?>(null)
    val savedCred: StateFlow<SettingsRepository.DeviceCred?> = _savedCred

    fun loadCred(host: String) {
        if (host.isBlank()) return
        viewModelScope.launch {
            _savedCred.value = settings.deviceCred(host).first()
        }
    }

    fun connect(host: String, port: Int, user: String = "", password: String = "") {
        viewModelScope.launch {
            manager.connect(host, port)
            val ok = manager.state.value == TelnetState.CONNECTED
            if (ok) {
                settings.addTelnetHistory(HostEntry(host, port))
                if (user.isNotBlank()) {
                    settings.saveDeviceCred(host, user, password)
                    // Telnet login is interactive: feed credentials to the login prompt.
                    autoLogin(user, password)
                }
            }
        }
    }

    /** Send user/password to the device's login prompt after connect. */
    private suspend fun autoLogin(user: String, password: String) {
        delay(1000)
        manager.send(user)
        delay(800)
        if (password.isNotBlank()) manager.send(password)
    }

    fun send(command: String) {
        viewModelScope.launch { manager.send(command) }
    }

    fun disconnect() {
        viewModelScope.launch { manager.disconnect() }
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TelnetViewModel(com.atlantz.debugassist.DebugAssistApp.get().settings) as T
    }
}
