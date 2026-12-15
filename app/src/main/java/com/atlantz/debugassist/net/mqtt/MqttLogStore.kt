package com.atlantz.debugassist.net.mqtt

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.atlantz.debugassist.DebugAssistApp

/**
 * MQTT 消息本地存储（SQLite，单线程写入）。
 * 订阅 # 的高频消息全部落库，UI 只从库里分页查询，避免内存列表膨胀导致闪退。
 */
object MqttLogStore {

    private const val DB_NAME = "mqtt_log.db"
    private const val TABLE = "mqtt_log"
    private const val MAX_ROWS = 100_000L // 库容量上限，超过自动裁剪最旧的

    private val helper: SQLiteOpenHelper by lazy {
        object : SQLiteOpenHelper(DebugAssistApp.get(), DB_NAME, null, 1) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE $TABLE(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, ts INTEGER, topic TEXT, " +
                        "payload TEXT, qos INTEGER, retained INTEGER, direction TEXT)"
                )
                db.execSQL("CREATE INDEX idx_${TABLE}_id ON $TABLE(id DESC)")
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }
    }

    /** 单线程串行写，消息风暴时不阻塞 UI/网络线程。 */
    private val writer = java.util.concurrent.Executors.newSingleThreadExecutor()

    fun insertAsync(e: MqttMessageEvent) {
        writer.execute { runCatching { insert(e) } }
    }

    private fun insert(e: MqttMessageEvent) {
        val db = helper.writableDatabase
        db.insert(
            TABLE, null,
            ContentValues().apply {
                put("ts", e.timestamp)
                put("topic", e.topic)
                put("payload", e.payload)
                put("qos", e.qos)
                put("retained", if (e.retained) 1 else 0)
                put("direction", e.direction.name)
            },
        )
        // 容量守卫：每隔一段时间裁掉最旧的
        val maxId = db.rawQuery("SELECT MAX(id) FROM $TABLE", null).use { c ->
            if (c.moveToFirst()) c.getLong(0) else 0L
        }
        if (maxId > 0 && maxId % 500 == 0L) {
            db.execSQL("DELETE FROM $TABLE WHERE id <= ?", arrayOf(maxId - MAX_ROWS))
        }
    }

    /** 分页查询（新→旧）。topicLike/payloadLike 为空则不过滤；beforeTs 为上一页最旧一条的 ts。 */
    fun query(topicLike: String?, payloadLike: String?, limit: Int, beforeTs: Long? = null): List<MqttMessageEvent> {
        val db = helper.readableDatabase
        val where = StringBuilder("1=1")
        val args = mutableListOf<String>()
        if (!topicLike.isNullOrBlank()) {
            where.append(" AND topic LIKE ?"); args.add("%$topicLike%")
        }
        if (!payloadLike.isNullOrBlank()) {
            where.append(" AND payload LIKE ?"); args.add("%$payloadLike%")
        }
        if (beforeTs != null) {
            where.append(" AND ts < ?"); args.add(beforeTs.toString())
        }
        args.add(limit.toString())
        val out = mutableListOf<MqttMessageEvent>()
        db.rawQuery(
            "SELECT id, ts, topic, payload, qos, retained, direction FROM $TABLE " +
                "WHERE $where ORDER BY id DESC LIMIT ?",
            args.toTypedArray(),
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    MqttMessageEvent(
                        topic = c.getString(2),
                        payload = c.getString(3) ?: "",
                        qos = c.getInt(4),
                        retained = c.getInt(5) == 1,
                        direction = runCatching {
                            MqttMessageEvent.Direction.valueOf(c.getString(6))
                        }.getOrDefault(MqttMessageEvent.Direction.RECEIVED),
                        timestamp = c.getLong(1),
                    )
                )
            }
        }
        return out
    }

    fun count(topicLike: String? = null, payloadLike: String? = null): Long {
        val db = helper.readableDatabase
        val where = StringBuilder("1=1")
        val args = mutableListOf<String>()
        if (!topicLike.isNullOrBlank()) {
            where.append(" AND topic LIKE ?"); args.add("%$topicLike%")
        }
        if (!payloadLike.isNullOrBlank()) {
            where.append(" AND payload LIKE ?"); args.add("%$payloadLike%")
        }
        return db.rawQuery("SELECT COUNT(*) FROM $TABLE WHERE $where", args.toTypedArray()).use { c ->
            if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    fun clear() {
        writer.execute { runCatching { helper.writableDatabase.delete(TABLE, null, null) } }
    }

    /** 最旧一条的 id（分页游标用）。 */
    fun oldestId(): Long = helper.readableDatabase
        .rawQuery("SELECT MIN(id) FROM $TABLE", null).use { c ->
            if (c.moveToFirst()) c.getLong(0) else 0L
        }
}
