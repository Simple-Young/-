package com.atlantz.debugassist.ui.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.http.FileServerHttpd
import com.atlantz.debugassist.net.tftp.SimpleTftpServer
import com.atlantz.debugassist.service.DebugServerService
import com.atlantz.debugassist.service.ServerRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class FilesViewModel(private val settings: SettingsRepository) : ViewModel() {

    private val _tftpLogs = MutableStateFlow<List<String>>(emptyList())
    val tftpLogs: StateFlow<List<String>> = _tftpLogs

    private val _httpLogs = MutableStateFlow<List<String>>(emptyList())
    val httpLogs: StateFlow<List<String>> = _httpLogs

    val tftpRunning = MutableStateFlow(false)
    val httpRunning = MutableStateFlow(false)

    val tftpRoot = settings.tftpRoot().stateIn(viewModelScope, SharingStarted.Lazily, defaultRoot())
    val tftpPort = settings.tftpPort().stateIn(viewModelScope, SharingStarted.Lazily, 1069)
    val httpRoot = settings.httpRoot().stateIn(viewModelScope, SharingStarted.Lazily, defaultRoot())
    val httpPort = settings.httpPort().stateIn(viewModelScope, SharingStarted.Lazily, 8080)

    private var tftpServer: SimpleTftpServer? = null
    private var httpServer: FileServerHttpd? = null

    fun defaultRoot(): String {
        val ctx = DebugAssistApp.get()
        return ctx.getExternalFilesDir(null)?.absolutePath
            ?: ctx.filesDir.absolutePath
    }

    fun setTftpRoot(path: String) = viewModelScope.launch { settings.setTftpRoot(path) }
    fun setTftpPort(port: Int) = viewModelScope.launch { settings.setTftpPort(port) }
    fun setHttpRoot(path: String) = viewModelScope.launch { settings.setHttpRoot(path) }
    fun setHttpPort(port: Int) = viewModelScope.launch { settings.setHttpPort(port) }

    fun startTftp(root: String, port: Int) {
        if (tftpRunning.value) return
        viewModelScope.launch {
            settings.setTftpRoot(root)
            settings.setTftpPort(port)
            val server = SimpleTftpServer(File(root), port)
            if (server.start()) {
                tftpServer = server
                ServerRegistry.tftpServer = server
                tftpRunning.value = true
                viewModelScope.launch {
                    server.logs.collect { _tftpLogs.value = it }
                }
                DebugServerService.start(DebugAssistApp.get())
            } else {
                _tftpLogs.value = server.logs.value
            }
        }
    }

    fun stopTftp() {
        tftpServer?.stop()
        _tftpLogs.value = tftpServer?.logs?.value ?: _tftpLogs.value
        tftpServer = null
        ServerRegistry.tftpServer = null
        tftpRunning.value = false
    }

    fun startHttp(root: String, port: Int) {
        if (httpRunning.value) return
        viewModelScope.launch {
            settings.setHttpRoot(root)
            settings.setHttpPort(port)
            settings.setHttpEnabled(true)
            val dir = File(root)
            if (!dir.isDirectory && !dir.mkdirs()) {
                _httpLogs.value = _httpLogs.value + "无法创建根目录: $root"
                return@launch
            }
            val server = FileServerHttpd(dir, port)
            try {
                server.start(5000, false) // daemon thread; hostname "0.0.0.0" already bound in constructor
                httpServer = server
                ServerRegistry.httpServer = server
                httpRunning.value = true
                viewModelScope.launch {
                    server.logs.collect { _httpLogs.value = it }
                }
                DebugServerService.start(DebugAssistApp.get())
            } catch (e: Exception) {
                _httpLogs.value = _httpLogs.value + "HTTP 启动失败: ${e.message}（端口被占用？）"
            }
        }
    }

    fun stopHttp() {
        httpServer?.stop()
        httpServer = null
        ServerRegistry.httpServer = null
        httpRunning.value = false
        viewModelScope.launch { settings.setHttpEnabled(false) }
    }

    /** App 进程重启后自动恢复上次的 HTTP 服务状态。 */
    fun autoRestoreHttp() {
        if (httpRunning.value) return
        viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            val enabled = settings.httpEnabled().firstOrNull() ?: false
            if (enabled) {
                val root = settings.httpRoot().firstOrNull() ?: return@launch
                val port = settings.httpPort().firstOrNull() ?: 8080
                startHttp(root, port)
            }
        }
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FilesViewModel(DebugAssistApp.get().settings) as T
    }
}
