package com.atlantz.debugassist.net.gateway

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Flat overview model for the native gateway-info tab. */
data class GatewayOverview(
    val state: Int,
    val productKey: String,
    val mac: String,
    val version: String,
    val deviceTotal: Int,
    val network: Map<String, String>,
    val components: List<Component>,
    val plugins: List<Plugin>,
    val devices: List<Device>,
) {
    data class Component(val name: String, val version: String)
    data class Plugin(val name: String, val version: String, val state: Int)
    data class Device(
        val displayName: String,
        val deviceName: String,
        val productKey: String,
        val productName: String,
        val online: Boolean,
    )
}

/** One child-device log entry from POST /log/list. */
data class DeviceLogEntry(
    val timestampMs: Long,
    val level: String,
    val deviceName: String,
    val source: String,
    val content: String,
)

/** 本地场景（/usr/scene 的插件原生格式）。detail 为触发/条件/动作的可读明细。 */
data class GwScene(
    val sceneId: String,
    val name: String,
    val enable: Boolean,
    val actionCount: Int,
    val triggerCount: Int,
    val detail: String = "",
)

internal fun fmtParams(params: JSONObject?): String =
    params?.let { p ->
        p.keys().asSequence().map { k -> "$k=${p.optString(k)}" }.joinToString(", ")
    } ?: ""

/** 场景明细文本：触发条件 / 执行条件 / 执行动作。 */
internal fun buildSceneDetail(sj: JSONObject): String {
    val sb = StringBuilder()
    fun section(title: String, arr: org.json.JSONArray?, render: (JSONObject) -> String) {
        if (arr == null || arr.length() == 0) return
        sb.append(title).append('\n')
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            sb.append("· ").append(render(o)).append('\n')
        }
    }
    section("触发条件:", sj.optJSONArray("triggers")) { o ->
        "${o.optString("type")}: ${fmtParams(o.optJSONObject("params"))}"
    }
    section("执行条件:", sj.optJSONArray("conditions")) { o ->
        "${o.optString("type")}: ${fmtParams(o.optJSONObject("params"))}"
    }
    section("执行动作:", sj.optJSONArray("actions")) { o ->
        val svc = o.optString("serviceName")
        "${o.optString("devAlias")} [$svc]: ${fmtParams(o.optJSONObject("params"))}"
    }
    return sb.toString().trimEnd()
}

/**
 * Client for the gateway's local management API (Libuhttpd + Vue SPA backend,
 * base path /api/v1, token auth via the Authorization header).
 */
class GatewayApiClient(private val host: String, private val httpPort: Int) {

    /** Management-web credentials (admin / 87654321 on stock gateways). */
    var username: String = "admin"
    var password: String = "87654321"

    private var token: String? = null

    private val baseUrl get() = "http://$host:$httpPort/api/v1"

    private suspend fun http(method: String, path: String, body: String? = null): String =
        withContext(Dispatchers.IO) {
            val conn = URL("$baseUrl$path").openConnection() as HttpURLConnection
            conn.requestMethod = method
            conn.connectTimeout = 5000
            conn.readTimeout = 15000
            conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8")
            token?.let { conn.setRequestProperty("Authorization", it) }
            if (body != null) {
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.readBytes()?.toString(Charsets.UTF_8) ?: ""
            conn.disconnect()
            text
        }

    private fun ok(text: String): JSONObject? =
        runCatching { JSONObject(text) }.getOrNull()?.takeIf { it.optInt("code", -1) == 200 }

    /**
     * Login and store the token. Credentials live here so callers can
     * pre-configure them before the first fetchOverview().
     */
    suspend fun login(user: String? = null, pass: String? = null): String? {
        user?.let { username = it }
        pass?.let { password = it }
        val text = http(
            "POST", "/login",
            """{"username":"$username","password":"$password"}"""
        )
        val json = runCatching { JSONObject(text) }.getOrNull() ?: return "响应解析失败"
        if (json.optInt("code", -1) != 200) return json.optString("message", "登录失败")
        token = json.optJSONObject("data")?.optString("token")
        return if (token.isNullOrBlank()) "未返回 token" else null
    }

    /** 点名（identify）：设备闪烁/鸣响以便现场定位。 */
    suspend fun identify(deviceId: String): String? {
        if (token == null) runCatching { login() }
        return ok(http("POST", "/device/identify", """{"deviceId":"$deviceId"}"""))?.let { null }
            ?: "点名失败"
    }

    /**
     * 本地场景列表（POST /scene/get 逐个取详情）。
     * GET /scene/list 无需 token；/scene/get 为 POST JSON {sceneId}。
     */
    suspend fun fetchScenes(): List<GwScene> {
        if (token == null) runCatching { login() }
        val ids = ok(http("GET", "/scene/list"))?.optJSONArray("data")
            ?: return emptyList()
        val out = mutableListOf<GwScene>()
        for (i in 0 until ids.length()) {
            val sid = ids.optJSONObject(i)?.optString("sceneId") ?: continue
            val detail = runCatching {
                ok(http("POST", "/scene/get", """{"sceneId":"$sid"}"""))
            }.getOrNull() ?: continue
            val sj = runCatching {
                JSONObject(detail?.optJSONObject("data")?.optString("sceneJson") ?: "{}")
            }.getOrNull() ?: continue
            out.add(
                GwScene(
                    sceneId = sid,
                    name = sj.optString("name").ifBlank { sid },
                    enable = sj.optBoolean("enable", false),
                    actionCount = sj.optJSONArray("actions")?.length() ?: 0,
                    triggerCount = sj.optJSONArray("triggers")?.length() ?: 0,
                    detail = buildSceneDetail(sj),
                )
            )
        }
        return out
    }

    suspend fun fetchOverview(): GatewayOverview {
        if (token == null) login()

        val basic = ok(http("GET", "/gateway/basic-info"))?.optJSONObject("data")

        val components = runCatching {
            val arr = JSONObject(http("GET", "/gateway/version")).optJSONArray("data")
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GatewayOverview.Component(o.optString("name"), o.optString("version"))
            }
        }.getOrDefault(emptyList())

        val network = ok(http("GET", "/gateway/network"))?.optJSONObject("data")?.let { n ->
            buildMap {
                put("PAN ID", n.optString("panId"))
                put("信道", n.optString("channel"))
                put("节点 ID", n.optString("nodeId"))
                put("扩展 PAN ID", n.optString("extendedPanId"))
                put("网络状态", n.optString("networkState"))
            }.filterValues { it.isNotBlank() }
        } ?: emptyMap()

        val devices = runCatching {
            val arr = JSONObject(http("GET", "/device/list")).optJSONArray("data") ?: JSONArray()
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val status = o.optInt("status", -1)
                // Gateway web UI semantics (verified from its JS):
                // status 0 = 在线, 1 = 离线, >=2 = unrecognized (filtered out).
                if (status < 0 || status >= 2) return@mapNotNull null
                val alias = o.optString("alias")
                val productName = o.optString("productName")
                val deviceName = o.optString("deviceName")
                GatewayOverview.Device(
                    displayName = alias.ifBlank { productName.ifBlank { deviceName } },
                    deviceName = deviceName,
                    productKey = o.optString("productKey"),
                    productName = productName,
                    online = status == 0,
                )
            }
        }.getOrDefault(emptyList())

        val plugins = runCatching {
            val arr = JSONObject(http("GET", "/gateway/plugin/list"))
                .optJSONObject("data")?.optJSONArray("pluginList") ?: JSONArray()
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GatewayOverview.Plugin(
                    name = o.optString("name"),
                    version = o.optString("version"),
                    state = o.optInt("state", 0),
                )
            }
        }.getOrDefault(emptyList())

        return GatewayOverview(
            state = basic?.optInt("state", 0) ?: 0,
            productKey = basic?.optString("productKey") ?: "",
            mac = basic?.optString("mac") ?: "",
            version = basic?.optString("version") ?: "",
            deviceTotal = devices.size,
            network = network,
            components = components,
            plugins = plugins,
            devices = devices,
        )
    }

    /**
     * Open the device-pairing window: POST /gateway/permit/join {"time": seconds}.
     * Verified on rg002 firmware: returns {"code":200,"message":"Success"}.
     */
    suspend fun postPermitJoin(seconds: Int): String {
        if (token == null) login()
        val text = http(
            "POST", "/gateway/permit/join",
            """{"time":$seconds}"""
        )
        val json = runCatching { JSONObject(text) }.getOrNull()
        return if (json != null) "code=${json.optInt("code")} ${json.optString("message")}" else text.take(120)
    }

    /**
     * Remove a child device: POST /device/remove {"deviceName": ...}.
     * Verified on rg002: gateway responds Success even for unknown names.
     */
    suspend fun deleteDevice(deviceName: String): String {
        if (token == null) login()
        val text = http(
            "POST", "/device/remove",
            """{"deviceName":"$deviceName"}"""
        )
        val json = runCatching { JSONObject(text) }.getOrNull()
        return if (json != null) {
            if (json.optInt("code", -1) == 200) "" else json.optString("message", "删除失败")
        } else "响应解析失败"
    }

    /**
     * Child-device logs via POST /log/list (no params; the gateway returns the
     * full buffer). Entries carry motion/battery/property reports per device.
     */
    suspend fun fetchDeviceLogs(): List<DeviceLogEntry> {
        if (token == null) login()
        val text = http("POST", "/log/list")
        val root = ok(text) ?: return emptyList()
        val arr = root.optJSONArray("data") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            DeviceLogEntry(
                timestampMs = o.optLong("time", 0L),
                level = o.optString("level"),
                deviceName = o.optString("deviceName"),
                source = o.optString("source"),
                content = o.optString("content"),
            )
        }
    }

    // ---------------- 设备控制（8080 物模型，扒自网关管理页 JS 实测） ----------------

    data class TslProperty(
        val identifier: String,
        val name: String,
        val writable: Boolean,
        val type: String,           // int/float/double/enum/bool/string...
        val specs: Map<String, String>, // enum: "0"->"关闭"; int: min/max/step/unit
    )

    /**
     * 物模型：POST /thing/tsl/get {"productKey":...} → data.tslJson。
     * tslJson.properties[]: identifier/name/accessMode(rw)/dataType{type,specs}。
     */
    suspend fun getDeviceTsl(productKey: String): List<TslProperty> {
        if (token == null) login()
        val text = http("POST", "/thing/tsl/get", """{"productKey":"$productKey"}""")
        val root = ok(text) ?: return emptyList()
        val tslJson = root.optJSONObject("data")?.optString("tslJson") ?: return emptyList()
        val tsl = runCatching { JSONObject(tslJson) }.getOrNull() ?: return emptyList()
        val arr = tsl.optJSONArray("properties") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val dt = o.optJSONObject("dataType")
            val specs = mutableMapOf<String, String>()
            dt?.optJSONObject("specs")?.let { sp ->
                sp.keys().forEach { k -> specs[k] = sp.optString(k) }
            }
            TslProperty(
                identifier = o.optString("identifier"),
                name = o.optString("name"),
                writable = o.optString("accessMode") == "rw",
                type = dt?.optString("type") ?: "string",
                specs = specs,
            )
        }
    }

    /** POST /thing/attribute/get {"deviceName":...} → [{attribute, value}]。 */
    suspend fun getDeviceAttributes(deviceName: String): Map<String, String> {
        if (token == null) login()
        val text = http("POST", "/thing/attribute/get", """{"deviceName":"$deviceName"}""")
        val root = ok(text) ?: return emptyMap()
        val arr = root.optJSONArray("data") ?: return emptyMap()
        val map = mutableMapOf<String, String>()
        (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.forEach { o ->
            val v = o.opt("value")
            map[o.optString("attribute")] = if (v == null || v == JSONObject.NULL) "" else v.toString()
        }
        return map
    }

    /**
     * 属性下发：POST /thing/attribute/set
     * 载荷（反汇编 zigbee_bridge 实测确认）：
     * {"deviceName": X, "items": {"属性": 值, ...}}——items 每项 key=属性名。
     * 数值/布尔尽量转成数字类型下发（后端按 TSL 类型解析）。
     * 返回 null=成功，否则为错误描述。
     */
    suspend fun setDeviceAttributes(deviceName: String, props: Map<String, String>): String? {
        if (token == null) login()
        val body = JSONObject()
        body.put("deviceName", deviceName)
        val items = JSONObject()
        props.forEach { (k, v) ->
            v.toIntOrNull()?.let { items.put(k, it) }
                ?: v.toDoubleOrNull()?.let { items.put(k, it) }
                ?: items.put(k, v)
        }
        body.put("items", items)
        val text = http("POST", "/thing/attribute/set", body.toString())
        val json = runCatching { JSONObject(text) }.getOrNull()
            ?: return "响应解析失败: ${text.take(80)}"
        return if (json.optInt("code", -1) == 200) null
        else "code=${json.optInt("code")} ${json.optString("message")}"
    }
}
