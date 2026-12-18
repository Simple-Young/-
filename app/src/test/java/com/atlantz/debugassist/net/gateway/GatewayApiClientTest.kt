package com.atlantz.debugassist.net.gateway

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class GatewayApiClientTest {

    @Test
    fun `fmt params renders every key and value`() {
        assertEquals("", fmtParams(null))
        assertEquals("", fmtParams(JSONObject()))
        assertEquals("power=on", fmtParams(JSONObject("""{"power":"on"}""")))
    }

    @Test
    fun `scene detail lists trigger condition and action sections`() {
        val scene = JSONObject(
            """{"triggers":[{"type":"time","params":{"hour":"7"}}],
                "conditions":[{"type":"device","params":{"status":"home"}}],
                "actions":[{"devAlias":"灯","serviceName":"switch","params":{"power":"on"}},
                           {"devAlias":"窗帘","serviceName":"open","params":{}}]}""",
        )
        assertEquals(
            listOf(
                "触发条件:", "· time: hour=7",
                "执行条件:", "· device: status=home",
                "执行动作:", "· 灯 [switch]: power=on", "· 窗帘 [open]:",
            ),
            buildSceneDetail(scene).split("\n"),
        )
    }

    @Test
    fun `empty sections are omitted`() {
        val scene = JSONObject("""{"triggers":[],"conditions":null,"actions":[{"devAlias":"a"}]}""")
        assertEquals(listOf("执行动作:", "· a []:"), buildSceneDetail(scene).split("\n"))
    }

    @Test
    fun `scene without any detail is blank`() {
        assertEquals("", buildSceneDetail(JSONObject("{}")))
        assertEquals("", buildSceneDetail(JSONObject("""{"triggers":[]}""")))
    }

    @Test
    fun `array entries that are not objects are skipped`() {
        val scene = JSONObject()
        scene.put("triggers", JSONArray().put("junk").put(5).put(JSONObject("""{"type":"t","params":{"k":"v"}}""")))
        assertEquals(listOf("触发条件:", "· t: k=v"), buildSceneDetail(scene).split("\n"))
    }
}
