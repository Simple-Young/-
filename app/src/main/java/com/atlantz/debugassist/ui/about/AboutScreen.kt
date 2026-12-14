package com.atlantz.debugassist.ui.about

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.atlantz.debugassist.DebugAssistApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class UpdateInfo(
    val versionName: String,
    val apkUrl: String,
    val notes: String,
    val commit: String,
)

/** 关于页：应用版本信息 + 检查更新（拉取远端版本清单，可选下载 APK）。 */
@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val settings = DebugAssistApp.get().settings
    val scope = rememberCoroutineScope()

    val pkgInfo = remember {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    val versionName = pkgInfo.versionName ?: "?"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= 28) {
        pkgInfo.longVersionCode.toString()
    } else {
        @Suppress("DEPRECATION") pkgInfo.versionCode.toString()
    }

    var updateUrl by rememberSaveable { mutableStateOf("") }
    var checking by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf("") }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }

    LaunchedEffect(Unit) { updateUrl = settings.updateUrl().first() }

    fun checkUpdate() {
        val url = updateUrl.trim()
        if (url.isBlank()) {
            status = "请先填写更新服务器地址"
            return
        }
        scope.launch {
            checking = true
            status = "检查更新中..."
            try {
                val info = withContext(Dispatchers.IO) {
                    val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    val text = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    val j = org.json.JSONObject(text)
                    UpdateInfo(
                        versionName = j.optString("versionName"),
                        apkUrl = j.optString("apkUrl"),
                        notes = j.optString("notes"),
                        commit = j.optString("commit"),
                    )
                }
                updateUrl.let { scope.launch { settings.setUpdateUrl(it.trim()) } }
                if (info.versionName.isBlank() || info.apkUrl.isBlank()) {
                    status = "清单格式错误（需要 versionName/apkUrl 字段）"
                } else if (info.versionName == versionName &&
                    (info.commit.isBlank() || info.commit == com.atlantz.debugassist.BuildConfig.GIT_HASH)
                ) {
                    updateInfo = null
                    status = "已是最新版本（$versionName）"
                } else {
                    status = "发现新版本 ${info.versionName}"
                    updateInfo = info
                }
            } catch (e: Exception) {
                status = "检查失败: ${e.message}"
            } finally {
                checking = false
            }
        }
    }

    fun downloadApk(info: UpdateInfo) {
        try {
            val fileName = "debug_assist_${info.versionName}.apk"
            val req = DownloadManager.Request(Uri.parse(info.apkUrl))
                .setTitle(fileName)
                .setDescription("调试助手更新包")
                .setMimeType("application/vnd.android.package-archive")
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            context.getSystemService(DownloadManager::class.java).enqueue(req)
            status = "已开始下载 $fileName，完成后在通知栏点击安装"
        } catch (e: Exception) {
            status = "下载失败: ${e.message}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("调试助手", style = MaterialTheme.typography.titleMedium)
                InfoLine("版本", versionName)
                InfoLine("版本号", versionCode)
                InfoLine("Commit", com.atlantz.debugassist.BuildConfig.GIT_HASH)
                InfoLine("用途", "现场网关调试工具（SSH/Telnet/TFTP/HTTP/MQTT）")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("检查更新", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = updateUrl,
                    onValueChange = { updateUrl = it },
                    label = { Text("更新服务器地址（返回 versionName/apkUrl/notes 的 JSON）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Button(onClick = { checkUpdate() }, enabled = !checking) {
                    Text(if (checking) "检查中..." else "检查更新")
                }
                if (status.isNotBlank()) {
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    updateInfo?.let { info ->
        AlertDialog(
            onDismissRequest = { updateInfo = null },
            title = { Text("发现新版本 ${info.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("当前版本：$versionName（${com.atlantz.debugassist.BuildConfig.GIT_HASH}）")
                    if (info.commit.isNotBlank()) Text("新版本 Commit：${info.commit}")
                    if (info.notes.isNotBlank()) Text("更新说明：${info.notes}")
                }
            },
            confirmButton = {
                Button(onClick = {
                    updateInfo = null
                    downloadApk(info)
                }) { Text("下载安装包") }
            },
            dismissButton = {
                TextButton(onClick = { updateInfo = null }) { Text("稍后再说") }
            },
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
    }
}
