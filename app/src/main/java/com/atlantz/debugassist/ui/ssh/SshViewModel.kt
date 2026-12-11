package com.atlantz.debugassist.ui.ssh

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.data.HostEntry
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.ssh.SshSessionManager
import com.atlantz.debugassist.net.ssh.SshState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SshViewModel(private val settings: SettingsRepository) : ViewModel() {

    val manager = SshSessionManager()

    val state: StateFlow<SshState> = manager.state
    val lines: StateFlow<List<com.atlantz.debugassist.ui.components.TerminalLine>> = manager.lines

    val history: StateFlow<List<HostEntry>> =
        settings.sshHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _savedCred = MutableStateFlow<com.atlantz.debugassist.data.SettingsRepository.DeviceCred?>(null)
    val savedCred: StateFlow<com.atlantz.debugassist.data.SettingsRepository.DeviceCred?> = _savedCred

    /** Load previously saved credentials for this host (for auto-fill / one-tap connect). */
    fun loadCred(host: String) {
        if (host.isBlank()) return
        viewModelScope.launch {
            _savedCred.value = settings.deviceCred(host).first()
        }
    }

    fun connect(host: String, port: Int, user: String, password: String) {
        viewModelScope.launch {
            manager.connect(host, port, user, password)
            if (manager.state.value == SshState.CONNECTED) {
                settings.addSshHistory(HostEntry(host, port, user))
                settings.saveDeviceCred(host, user, password)
            }
        }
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
            SshViewModel(com.atlantz.debugassist.DebugAssistApp.get().settings) as T
    }
}
