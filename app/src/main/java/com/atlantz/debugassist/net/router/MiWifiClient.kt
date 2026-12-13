package com.atlantz.debugassist.net.router

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 小米路由器 Web API 客户端（BE3600 等 newEncryptMode=1 机型）。
 * 登录算法来自网页 JS：SHA256(nonce + SHA256(密码 + 固定key))，
 * POST login 后返回 stok token，后续接口走 /cgi-bin/luci/;stok={token}/ 路径。
 */
object MiWifiClient {

    private const val KEY = "a2ffa5c9be07488bbb04a3a47d3c5f6a" // 固件固定 key

    data class RouterDevice(
        val mac: String,
        val ip: String,
        val name: String,
        val type: Int, // 0=有线 1=2.4G 2=5G（小米 API 语义）
    )

    private fun sha256hex(s: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun httpGet(url: String): String =
        (URL(url).openConnection() as HttpURLConnection).let { conn ->
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 8000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0")
            val text = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            text
        }

    private fun httpPost(url: String, form: String): String =
        (URL(url).openConnection() as HttpURLConnection).let { conn ->
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 8000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0")
            conn.outputStream.use { it.write(form.toByteArray(Charsets.UTF_8)) }
            val text = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            text
        }

    /**
     * 登录路由器，返回 stok token（失败返回 null）。
     * 密码为路由器管理密码。
     */
    fun login(routerIp: String, password: String): String? {
        return runCatching {
            // 1. 登录页拿 nonce 格式参数（deviceId 可为任意 MAC 格式）
            val nonce = "0_${randomMac()}_${System.currentTimeMillis() / 1000}_${(0..9999).random()}"
            val pwdHash = sha256hex(nonce + sha256hex(password + KEY))
            val form = "username=admin&password=$pwdHash&logtype=2&nonce=$nonce"
            val resp = httpPost("http://$routerIp/cgi-bin/luci/api/xqsystem/login", form)
            val j = JSONObject(resp)
            if (j.optInt("code", -1) != 0) return null
            j.optString("token").takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    /** 设备列表（含 MAC/IP/连接类型）。 */
    fun deviceList(routerIp: String, token: String): List<RouterDevice> {
        val resp = httpGet("http://$routerIp/cgi-bin/luci/;stok=$token/api/misystem/devicelist")
        val list = mutableListOf<RouterDevice>()
        runCatching {
            val arr = JSONObject(resp).optJSONArray("list") ?: return list
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val mac = o.optString("mac").uppercase()
                if (mac.isNotBlank()) {
                    list.add(RouterDevice(mac, o.optString("ip"), o.optString("name"), o.optInt("type", -1)))
                }
            }
        }
        return list
    }

    /** Wi-Fi 名（区分 2.4G/5G SSID），映射 type → 连接方式文本。 */
    fun typeLabel(type: Int): String = when (type) {
        0 -> "有线"
        1 -> "2.4G"
        2 -> "5G"
        else -> ""
    }

    private fun randomMac(): String = List(6) { (0..255).random() }
        .joinToString(":") { "%02x".format(it) }
}
