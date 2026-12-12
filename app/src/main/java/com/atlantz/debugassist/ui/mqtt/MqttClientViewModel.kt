package com.atlantz.debugassist.ui.mqtt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.atlantz.debugassist.DebugAssistApp
import com.atlantz.debugassist.data.HostEntry
import com.atlantz.debugassist.data.SettingsRepository
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.net.mqtt.MqttClientWrapper
import com.atlantz.debugassist.net.mqtt.MqttMessageEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MqttClientViewModel(private val settings: SettingsRepository) : ViewModel() {

    val wrapper = MqttClientWrapper()

    val state: StateFlow<MqttClientState> = wrapper.state
    val messages: StateFlow<List<MqttMessageEvent>> = wrapper.messages
    val subscriptions: StateFlow<Map<String, Int>> = wrapper.subscriptions
    val logs: StateFlow<List<String>> = wrapper.logs

    val history: StateFlow<List<HostEntry>> =
        settings.mqttHistory().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val topics: StateFlow<List<String>> =
        settings.mqttTopics().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun connect(host: String, port: Int, user: String, password: String) {
        viewModelScope.launch {
            wrapper.connect(host, port, user.ifBlank { null }, password.ifBlank { null })
            settings.addMqttHistory(HostEntry(host, port, user))
            // 连上网关 broker 后静默订阅 #：既展示全部消息，也自动学习 topic 候选
            kotlinx.coroutines.delay(1200)
            if (wrapper.state.value == MqttClientState.CONNECTED) {
                runCatching { wrapper.subscribe("#", 0) }
            }
        }
    }

    fun subscribe(topic: String, qos: Int) {
        viewModelScope.launch {
            wrapper.subscribe(topic, qos)
            settings.addMqttTopic(topic)
        }
    }

    fun unsubscribe(topic: String) = wrapper.unsubscribe(topic)

    fun publish(topic: String, payload: String, qos: Int) = wrapper.publish(topic, payload, qos)

    fun disconnect() = wrapper.disconnect()

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MqttClientViewModel(DebugAssistApp.get().settings) as T
    }
}
