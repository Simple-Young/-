package com.atlantz.debugassist.ui.gateway

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.net.gateway.GatewaySessionRegistry
import com.atlantz.debugassist.net.http.FileServerHttpd
import com.atlantz.debugassist.net.mqtt.MqttClientState
import com.atlantz.debugassist.net.mqtt.MqttClientWrapper
import com.atlantz.debugassist.util.NetUtil
import kotlinx.coroutines.launch
import java.io.File

/** OTA 固件专用 HTTP 服务（端口 8081，根目录 ota_firmware），按需启动。 */
private object OtaFileServerHolder {
    @Volatile private var server: FileServerHttpd? = null
    @Volatile private var started = false

    fun ensure(ctx: Context): File {
        val dir = File(ctx.getExternalFilesDir(null), "ota_firmware").apply { mkdirs() }
        if (!started) {
            FileServerHttpd(dir, 8081).also {
                runCatching { it.start(5000, false) }
                server = it
                started = true
            }
        }
        return dir
    }
}

/**
 * OTA 升级弹窗：选择本地固件 → 自动上传到 App HTTP 服务器并生成下载地址 →
 * 版本自动带出（可改）→ 组装 OTA 命令 → 本地直连（zigbee 中枢网关 broker）或云端下发。
 */
@Composable
fun OtaUpgradeDialog(
    targetMac: String,
    targetModel: String,
    parentMac: String,
    gatewayMac: String,
    gatewayModel: String,
    vendor: String,
    zigbeeProto: Boolean,
    defaultVersion: String,
    defaultType: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val registry = GatewaySessionRegistry
    val clientIds by registry.clientIds.collectAsState()

    var fwUrl by rememberSaveable { mutableStateOf("") }
    var fwFileName by rememberSaveable { mutableStateOf("") }
    var fwVersion by rememberSaveable { mutableStateOf(defaultVersion) }
    var devType by rememberSaveable { mutableStateOf(defaultType) }
    var channel by rememberSaveable { mutableStateOf("formal") }
    var status by rememberSaveable { mutableStateOf("") }

    // 全局常驻 hub MQTT 连接（扫描发现 zigbee 网关时已自动连上，发送时直接复用）
    val wrapper = com.atlantz.debugassist.net.gateway.HubMqttConnection.wrapper
    val mqttState by wrapper.state.collectAsState()

    // SAF 选文件：复制到 OTA HTTP 根目录并生成下载地址
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "正在复制固件文件..."
                val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching {
                        val dir = OtaFileServerHolder.ensure(context)
                        val name = uri.lastPathSegment?.substringAfterLast('/')
                            ?: "firmware_${System.currentTimeMillis()}.bin"
                        val dest = File(dir, name)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output -> input.copyTo(output) }
                        } ?: throw IllegalStateException("无法读取所选文件")
                        name
                    }.getOrElse { "COPY_FAIL:${it.message}" }
                }
                if (result.startsWith("COPY_FAIL:")) {
                    status = "固件文件复制失败: ${result.removePrefix("COPY_FAIL:")}"
                } else {
                    fwFileName = result
                    val phoneIp = NetUtil.localIpv4Addresses().firstOrNull() ?: ""
                    fwUrl = "http://$phoneIp:8081/$result"
                    status = "固件已就绪：$result（网关可从手机 HTTP 下载）"
                }
            }
        }
    }

    fun send() {
        if (fwUrl.isBlank()) { status = "请先选择固件文件（自动生成下载地址）"; return }
        val ts = System.currentTimeMillis().toString()
        val data = org.json.JSONObject().apply {
            put("deviceId", targetMac)
            put("model", targetModel)
            put("parentDeviceId", parentMac)
            put("value", fwUrl)
            put("code", "firmwareUrl")
            put("type", devType)
            if (zigbeeProto) put("version", fwVersion)
        }
        val message = org.json.JSONObject().apply {
            put("controlType", "ota")
            put("data", org.json.JSONArray().put(data))
            put("flowDirection", "0")
            put("messageType", "")
            put("sequence", ts + "000")
            put("timestamp", ts)
            put("vendor", vendor)
            put("version", "2.0")
        }
        val topic = "$vendor/${gatewayModel.replace(".", "_")}/$gatewayMac/command/down"

        scope.launch {
            if (channel == "local") {
                val hubIp = registry.sessions.value
                    .firstOrNull { it.type == com.atlantz.debugassist.net.scan.GwType.ZIGBEE }?.ip
                    ?: (NetUtil.localIpv4Addresses().firstOrNull()?.substringBeforeLast('.') ?: "192.168.31") + ".201"
                status = "连接中枢网关 broker $hubIp:1883 ..."
                val w = com.atlantz.debugassist.net.gateway.HubMqttConnection.ensure(hubIp)
                if (w == null) {
                    status = "连接中枢网关 broker 失败，可改用云端通道"; return@launch
                }
                w.publishRaw(topic, message.toString(), qos = 1)
                status = "OTA 命令已发布到 $topic"
            } else {
                status = "云端下发中..."
                val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching {
                        val body = org.json.JSONObject()
                            .put("clientId", gatewayMac)
                            .put("topic", topic)
                            .put("message", message.toString())
                        val conn = java.net.URL("https://platform.ikingcity.com/api/v2/mqtt/cmd/send")
                            .openConnection() as java.net.HttpURLConnection
                        conn.requestMethod = "POST"
                        conn.doOutput = true
                        conn.setRequestProperty("Content-Type", "application/json")
                        conn.connectTimeout = 10000
                        conn.outputStream.use { it.write(body.toString().toByteArray()) }
                        val code = conn.responseCode
                        (if (code in 200..299) conn.inputStream else conn.errorStream)
                            ?.bufferedReader()?.readText()?.take(160) ?: ""
                    }.getOrElse { "发送失败: ${it.message}" }
                }
                status = "云端下发结果：$result"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("固件升级") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "目标：${targetModel.ifBlank { "（未填写 model）" }}\n${targetMac}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                )
                Button(onClick = {
                    filePicker.launch(arrayOf("*/*"))
                }) { Text(if (fwFileName.isBlank()) "选择固件文件" else "重新选择固件文件") }
                if (fwFileName.isNotBlank()) {
                    Text(
                        "已选：$fwFileName",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                OutlinedTextField(
                    value = fwUrl, onValueChange = { fwUrl = it },
                    label = { Text("固件下载地址（选文件自动填充）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                if (zigbeeProto) {
                    OutlinedTextField(
                        value = fwVersion, onValueChange = { fwVersion = it },
                        label = { Text("固件版本号（自动带出，可改）") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = devType, onValueChange = { devType = it },
                    label = { Text("设备类型 type") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("通道：", style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp))
                    FilterChip(selected = channel == "local", onClick = { channel = "local" },
                        label = { Text("直连网关") })
                    FilterChip(selected = channel == "formal", onClick = { channel = "formal" },
                        label = { Text("云端") })
                }
                if (status.isNotBlank()) {
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { send() }, enabled = mqttState != MqttClientState.CONNECTING) {
                Text("发送 OTA 命令")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}
