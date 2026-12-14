package com.atlantz.debugassist.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "debug_assist_settings")

/** Simple connection history entry for SSH / Telnet / MQTT. */
data class HostEntry(
    val host: String,
    val port: Int,
    val user: String = "",
) {
    fun toJson(): JSONObject = JSONObject().put("host", host).put("port", port).put("user", user)

    companion object {
        fun fromJson(o: JSONObject) = HostEntry(
            host = o.optString("host", ""),
            port = o.optInt("port", 0),
            user = o.optString("user", ""),
        )
    }
}

/**
 * Persists connection configs and server settings via DataStore Preferences.
 * Singleton; owned by DebugAssistApp context.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val SSH_HISTORY = stringPreferencesKey("ssh_history")
        val TELNET_HISTORY = stringPreferencesKey("telnet_history")
        val MQTT_HISTORY = stringPreferencesKey("mqtt_history")
        val MQTT_TOPICS = stringPreferencesKey("mqtt_topics")

        val TFTP_ROOT = stringPreferencesKey("tftp_root")
        // 69 is privileged (<1024) and unbindable by Android apps; default to 1069.
        val TFTP_PORT = intPreferencesKey("tftp_port")
        val HTTP_ROOT = stringPreferencesKey("http_root")
        val HTTP_PORT = intPreferencesKey("http_port")
        val HTTP_ENABLED = booleanPreferencesKey("http_enabled")
        val ROUTER_PASSWORD = stringPreferencesKey("router_password")
        val UPDATE_URL = stringPreferencesKey("update_url")
        val BROKER_PORT = intPreferencesKey("broker_port")

        // Per-device saved credentials: key "device_cred:<ip>" -> JSON {user, password}
        fun deviceCredKey(ip: String) = stringPreferencesKey("device_cred:$ip")
    }

    // ---------- per-device credentials ----------
    // Debug-tool scope: stored plaintext in the app-private DataStore.

    data class DeviceCred(val ip: String, val user: String, val password: String)

    fun deviceCred(ip: String): Flow<DeviceCred?> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.deviceCredKey(ip)]?.let { raw ->
                runCatching {
                    val o = JSONObject(raw)
                    DeviceCred(ip, o.optString("user"), o.optString("password"))
                }.getOrNull()
            }
        }

    suspend fun saveDeviceCred(ip: String, user: String, password: String) {
        if (ip.isBlank()) return
        context.dataStore.edit { prefs ->
            val o = JSONObject().put("user", user).put("password", password)
            prefs[Keys.deviceCredKey(ip)] = o.toString()
        }
    }

    // ---------- history helpers ----------

    private fun readHistory(prefs: Preferences, key: Preferences.Key<String>): List<HostEntry> {
        val raw = prefs[key] ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { HostEntry.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun sshHistory(): Flow<List<HostEntry>> =
        context.dataStore.data.map { readHistory(it, Keys.SSH_HISTORY) }

    fun telnetHistory(): Flow<List<HostEntry>> =
        context.dataStore.data.map { readHistory(it, Keys.TELNET_HISTORY) }

    fun mqttHistory(): Flow<List<HostEntry>> =
        context.dataStore.data.map { readHistory(it, Keys.MQTT_HISTORY) }

    fun mqttTopics(): Flow<List<String>> =
        context.dataStore.data.map { prefs ->
            val raw = prefs[Keys.MQTT_TOPICS]
            raw?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        }

    suspend fun addSshHistory(entry: HostEntry) = prepend(Keys.SSH_HISTORY, entry)
    suspend fun addTelnetHistory(entry: HostEntry) = prepend(Keys.TELNET_HISTORY, entry)
    suspend fun addMqttHistory(entry: HostEntry) = prepend(Keys.MQTT_HISTORY, entry)

    suspend fun addMqttTopic(topic: String) {
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.MQTT_TOPICS]?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
            val updated = (listOf(topic) + existing.filter { it != topic }).take(20)
            prefs[Keys.MQTT_TOPICS] = updated.joinToString("\n")
        }
    }

    // ---------- gateway MQTT config backup (redirect / restore) ----------

    fun gwMqttBackup(ip: String): Flow<Map<String, String>> =
        context.dataStore.data.map { prefs ->
            val raw = prefs[Keys.deviceCredKey("gwmqttbak:$ip")] ?: return@map emptyMap()
            runCatching {
                val o = JSONObject(raw)
                val m = mutableMapOf<String, String>()
                o.keys().forEach { k -> m[k] = o.optString(k) }
                m
            }.getOrDefault(emptyMap())
        }

    suspend fun saveGwMqttBackup(ip: String, config: Map<String, String>) {
        context.dataStore.edit { prefs ->
            val o = JSONObject()
            config.forEach { (k, v) -> o.put(k, v) }
            prefs[Keys.deviceCredKey("gwmqttbak:$ip")] = o.toString()
        }
    }

    private suspend fun prepend(key: Preferences.Key<String>, entry: HostEntry) {
        context.dataStore.edit { prefs ->
            val rest = readHistory(prefs, key).filterNot {
                it.host == entry.host && it.port == entry.port && it.user == entry.user
            }
            val updated = (listOf(entry) + rest).take(5)
            val arr = JSONArray()
            updated.forEach { arr.put(it.toJson()) }
            prefs[key] = arr.toString()
        }
    }

    // ---------- file server settings ----------

    fun tftpRoot(): Flow<String> = context.dataStore.data.map {
        it[Keys.TFTP_ROOT]?.takeIf(String::isNotBlank) ?: defaultRoot()
    }
    fun tftpPort(): Flow<Int> = context.dataStore.data.map { it[Keys.TFTP_PORT] ?: 1069 }
    fun httpRoot(): Flow<String> = context.dataStore.data.map {
        it[Keys.HTTP_ROOT]?.takeIf(String::isNotBlank) ?: defaultRoot()
    }
    fun httpPort(): Flow<Int> = context.dataStore.data.map { it[Keys.HTTP_PORT] ?: 8080 }
    fun httpEnabled(): Flow<Boolean> = context.dataStore.data.map { it[Keys.HTTP_ENABLED] ?: false }
    fun routerPassword(): Flow<String> = context.dataStore.data.map {
        it[Keys.ROUTER_PASSWORD]?.takeIf(String::isNotBlank) ?: "12345678"
    }
    fun brokerPort(): Flow<Int> = context.dataStore.data.map { it[Keys.BROKER_PORT] ?: 1883 }

    suspend fun setTftpRoot(path: String) = context.dataStore.edit { it[Keys.TFTP_ROOT] = path }
    suspend fun setTftpPort(port: Int) = context.dataStore.edit { it[Keys.TFTP_PORT] = port }
    suspend fun setHttpRoot(path: String) = context.dataStore.edit { it[Keys.HTTP_ROOT] = path }
    suspend fun setHttpPort(port: Int) = context.dataStore.edit { it[Keys.HTTP_PORT] = port }
    suspend fun setHttpEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.HTTP_ENABLED] = enabled }
    suspend fun setRouterPassword(pwd: String) = context.dataStore.edit { it[Keys.ROUTER_PASSWORD] = pwd }

    /** 检查更新的版本清单地址（JSON：versionName/apkUrl/notes）。 */
    fun updateUrl(): Flow<String> = context.dataStore.data.map {
        it[Keys.UPDATE_URL]?.takeIf(String::isNotBlank) ?: ""
    }

    suspend fun setUpdateUrl(url: String) = context.dataStore.edit { it[Keys.UPDATE_URL] = url }
    suspend fun setBrokerPort(port: Int) = context.dataStore.edit { it[Keys.BROKER_PORT] = port }

    private fun defaultRoot(): String = defaultRoot(context)

    companion object {
        @Volatile private var instance: SettingsRepository? = null

        fun defaultRoot(context: Context): String =
            context.getExternalFilesDir(null)?.absolutePath ?: context.filesDir.absolutePath

        fun get(context: Context): SettingsRepository =
            instance ?: synchronized(this) {
                instance ?: SettingsRepository(context.applicationContext).also { instance = it }
            }
    }
}
