package com.atlantz.debugassist.net.router

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 小米路由器 Web API 客户端（BE3600 等机型实测可用）。
 * 登录算法来自网页 JS：SHA256(nonce + SHA256(密码 + 固定key))，
 * POST 为 urlencode 表单（JSON body 会被服务器判 Invalid token）。
 */
object MiWifiClient {

    private const val KEY = "a2ffa5c9be07488bbb04a3a47d3c5f6a" // 固件固定 key
    private const val DEVICE_ID = "18:cc:18:2b:e7:29"         // nonce 用（任意 MAC 格式）

    data class RouterDevice(
        val mac: String,
        val ip: String,
        val name: String,
        val type: Int, // 0=有线 1=2.4G 2=5G
    )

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
            conn.setRequestProperty("Referer", "http://$routerIpHost/cgi-bin/luci/web")
            if (form != null) {
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.use { it.write(form.toByteArray(Charsets.UTF_8)) }
            }
            val text = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            text
        }

    @Volatile private var routerIpHost: String = ""

    /** 登录路由器，返回 stok token（失败返回 null）。密码为路由器管理密码。 */
    fun login(routerIp: String, password: String): String? {
        routerIpHost = routerIp
        return runCatching {
            // 先 GET web 页种下会话 cookie（服务器校验需要）
            runCatching {
                (URL("http://$routerIp/cgi-bin/luci/web").openConnection() as HttpURLConnection)
                    .inputStream.bufferedReader().readText()
            }
            val nonce = "0_${DEVICE_ID}_${System.currentTimeMillis() / 1000}_${(0..9999).random()}"
            val pwdHash = sha256hex(nonce + sha256hex(password + KEY))
            val form = URLEncoder.encode("username", "UTF-8") + "=admin&" +
                URLEncoder.encode("password", "UTF-8") + "=$pwdHash&" +
                "logtype=2&" + URLEncoder.encode("nonce", "UTF-8") + "=" + URLEncoder.encode(nonce, "UTF-8")
            val resp = http("http://$routerIp/cgi-bin/luci/api/xqsystem/login", form)
            val j = JSONObject(resp)
            if (j.optInt("code", -1) != 0) return null
            j.optString("token").takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    /** 设备列表（含 MAC/IP/连接类型）。 */
    fun deviceList(routerIp: String, token: String): List<RouterDevice> {
        routerIpHost = routerIp
        val resp = http("http://$routerIp/cgi-bin/luci/;stok=$token/api/misystem/devicelist?mlo=1")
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

    /** type → 连接方式文本（小米 API：0=有线 1=2.4G 2=5G）。 */
    fun typeLabel(type: Int): String = when (type) {
        0 -> "有线"
        1 -> "2.4G"
        2 -> "5G"
        else -> ""
    }
}
