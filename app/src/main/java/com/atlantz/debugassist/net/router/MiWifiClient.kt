package com.atlantz.debugassist.net.router

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 小米路由器 Web API 客户端（BE3600 等机型实测可用）。
 * 登录算法来自网页 JS：SHA256(nonce + SHA256(密码 + 固定key))，
 * POST 为 urlencode 表单（JSON body 会被服务器判 Invalid token）。
 * token 缓存在内存中（记住登录状态），失败时重新登录。
 */
object MiWifiClient {

    private const val KEY = "a2ffa5c9be07488bbb04a3a47d3c5f6a" // 固件固定 key
    private const val DEVICE_ID = "18:cc:18:2b:e7:29"         // nonce 用（任意 MAC 格式）

    data class RouterDevice(
        val mac: String,
        val ips: List<String>,
        val name: String,
        val conn: String, // 有线 / 2.4G / 5G
    )

    private val tokens = HashMap<String, String>() // routerIp → stok

    fun cachedToken(routerIp: String): String? = tokens[routerIp]

    /** 按 MAC 前缀识别现场已知设备类型（未识别返回空串）。 */
    fun deviceTypeOfMac(mac: String): String {
        val m = mac.uppercase().replace(":", "").take(6)
        return when {
            m.startsWith("2C572C") -> "3.5寸屏"
            m.startsWith("4C5A00") -> "PLC中枢网关(有线)"
            m.startsWith("1020BA") -> "PLC中枢网关(无线)"
            m.startsWith("C49894") -> "zigbee中枢网关"
            else -> ""
        }
    }

    private fun sha256hex(s: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun http(url: String, form: String? = null): String =
        (URL(url).openConnection() as HttpURLConnection).let { conn ->
            // 所有 header/超时必须在写 body（请求提交）之前设置
            conn.connectTimeout = 5000
            conn.readTimeout = 8000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0")
            conn.setRequestProperty("Referer", "http://$routerIpRef/cgi-bin/luci/web")
            if (form != null) {
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.use { it.write(form.toByteArray(Charsets.UTF_8)) }
            }
            val text = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            text
        }

    @Volatile private var routerIpRef: String = ""

    /** 登录路由器（缓存 stok）。密码为路由器管理密码。 */
    fun login(routerIp: String, password: String): String? {
        routerIpRef = routerIp
        return runCatching {
            // 先 GET web 页种下会话 cookie（服务器校验需要）
            runCatching {
                (URL("http://$routerIp/cgi-bin/luci/web").openConnection() as HttpURLConnection)
                    .inputStream.bufferedReader().readText()
            }
            val nonce = "0_${DEVICE_ID}_${System.currentTimeMillis() / 1000}_${(0..9999).random()}"
            val pwdHash = sha256hex(nonce + sha256hex(password + KEY))
            val form = java.net.URLEncoder.encode("username", "UTF-8") + "=admin&" +
                java.net.URLEncoder.encode("password", "UTF-8") + "=$pwdHash&" +
                "logtype=2&" + java.net.URLEncoder.encode("nonce", "UTF-8") + "=" +
                java.net.URLEncoder.encode(nonce, "UTF-8")
            val resp = http("http://$routerIp/cgi-bin/luci/api/xqsystem/login", form)
            val j = JSONObject(resp)
            if (j.optInt("code", -1) != 0) return null
            val token = j.optString("token").takeIf { it.isNotBlank() } ?: return null
            tokens[routerIp] = token
            token
        }.getOrNull()
    }

    /**
     * 拉取设备列表（自动使用缓存 token；解析 ip 字段的 JSON 数组为真实 IP 列表，
     * 连接方式 type：0=有线 1=2.4G 2=5G）。登录失效返回 null。
     */
    fun devicesWithCache(routerIp: String): List<RouterDevice>? {
        val token = tokens[routerIp] ?: return null
        val resp = runCatching {
            http("http://$routerIp/cgi-bin/luci/;stok=$token/api/misystem/devicelist?mlo=1")
        }.getOrNull() ?: return null
        return parseDevices(resp).ifEmpty { null }
    }

    fun parseDevices(resp: String): List<RouterDevice> {
        val list = mutableListOf<RouterDevice>()
        runCatching {
            val arr = JSONObject(resp).optJSONArray("list") ?: return list
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val mac = o.optString("mac").uppercase()
                if (mac.isBlank()) continue
                // ip 字段是 JSON 数组（每项含真实 IP），解析出全部 IP
                val ips = mutableListOf<String>()
                o.optJSONArray("ip")?.let { ipArr ->
                    for (k in 0 until ipArr.length()) {
                        ipArr.optJSONObject(k)?.optString("ip")?.takeIf { it.isNotBlank() }
                            ?.let { ips.add(it) }
                    }
                }
                if (ips.isEmpty()) o.optString("ip").takeIf { it.isNotBlank() }?.let { ips.add(it) }
                val conn = when (o.optInt("type", -1)) {
                    0 -> "有线"
                    1 -> "2.4G"
                    2 -> "5G"
                    else -> ""
                }
                list.add(RouterDevice(mac, ips, o.optString("name").ifBlank { mac }, conn))
            }
        }
        return list
    }
}
