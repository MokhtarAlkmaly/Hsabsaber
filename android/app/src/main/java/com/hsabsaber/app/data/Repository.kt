package com.hsabsaber.app.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * مستودع العمل: محلي أولاً (Room) ثم مزامنة سحابية مع Supabase.
 * كل تعديل محلي يُعلّم dirty=true ويُشغّل مزامنة.
 */
class Repository(private val context: Context) {

    private val db = AppDatabase.get(context)
    private val prefs = context.getSharedPreferences("hsab_sync", Context.MODE_PRIVATE)

    val items: Flow<List<ItemEntity>> = db.itemDao().observeAll()
    val compares: Flow<List<CompareEntity>> = db.compareDao().observeAll()

    // ===== الأصناف =====

    suspend fun saveItem(
        id: String? = null,
        name: String, date: String, buy: Double, units: Double,
        mType: String, mVal: Double
    ): ItemEntity = withContext(Dispatchers.IO) {
        val r = calc(buy, units, mType, mVal)
        val item = ItemEntity(
            id = id ?: UUID.randomUUID().toString(),
            name = name, date = date,
            buy = buy, units = units,
            unit = r.unit, mType = mType, mVal = mVal,
            sell = r.sell, pUnit = r.pUnit, profit = r.profit,
            sales = r.sales, margin = r.margin, roi = r.roi,
            updatedAt = System.currentTimeMillis(),
            deleted = false, dirty = true
        )
        db.itemDao().upsert(item)
        requestSync()
        item
    }

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        val cur = db.itemDao().getById(id) ?: return@withContext
        db.itemDao().upsert(cur.copy(deleted = true, dirty = true, updatedAt = System.currentTimeMillis()))
        requestSync()
    }

    suspend fun deleteAllItems() = withContext(Dispatchers.IO) {
        db.withTransaction { db.itemDao().clearAll() }
        requestSync()
    }

    // ===== المقارنة =====

    suspend fun saveCompare(
        id: String? = null,
        name: String, buy: Double, units: Double,
        mType: String, mVal: Double
    ): CompareEntity = withContext(Dispatchers.IO) {
        val r = calc(buy, units, mType, mVal)
        val opt = CompareEntity(
            id = id ?: UUID.randomUUID().toString(),
            name = name,
            buy = buy, units = units,
            unit = r.unit, mType = mType, mVal = mVal,
            sell = r.sell, pUnit = r.pUnit, profit = r.profit,
            sales = r.sales, margin = r.margin, roi = r.roi,
            updatedAt = System.currentTimeMillis(),
            deleted = false, dirty = true
        )
        db.compareDao().upsert(opt)
        requestSync()
        opt
    }

    suspend fun deleteCompare(id: String) = withContext(Dispatchers.IO) {
        val cur = db.compareDao().getById(id) ?: return@withContext
        db.compareDao().upsert(cur.copy(deleted = true, dirty = true, updatedAt = System.currentTimeMillis()))
        requestSync()
    }

    suspend fun clearCompare() = withContext(Dispatchers.IO) {
        db.withTransaction { db.compareDao().clearAll() }
        requestSync()
    }

    /** حفظ الفائز من المقارنة في السجل */
    suspend fun pickCompareAsItem(opt: CompareEntity): ItemEntity =
        saveItem(
            name = opt.name, date = today(),
            buy = opt.buy, units = opt.units,
            mType = opt.mType, mVal = opt.mVal
        )

    // ===== النسخ الاحتياطي =====

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val items = JSONArray(db.itemDao().getAllForExport().map { it.toBackupJson() })
        val cmps = JSONArray(db.compareDao().getAllForExport().map { it.toBackupJson() })
        JSONObject().apply {
            put("items", items)
            put("compare", cmps)
            put("exported", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                .format(java.util.Date()))
        }.toString(2)
    }

    suspend fun importJson(json: String) = withContext(Dispatchers.IO) {
        val obj = JSONObject(json)
        val items = obj.optJSONArray("items") ?: JSONArray()
        val cmps = obj.optJSONArray("compare") ?: JSONArray()
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.itemDao().clearAll()
            db.compareDao().clearAll()
            for (i in 0 until items.length()) {
                val o = items.getJSONObject(i)
                db.itemDao().upsert(
                    ItemEntity(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = o.optString("name"),
                        date = o.optString("date").ifBlank { today() },
                        buy = o.optDouble("buy", 0.0),
                        units = o.optDouble("units", 0.0),
                        unit = o.optDouble("unit", 0.0),
                        mType = o.optString("mType", "pct"),
                        mVal = o.optDouble("mVal", 0.0),
                        sell = o.optDouble("sell", 0.0),
                        pUnit = o.optDouble("pUnit", 0.0),
                        profit = o.optDouble("profit", 0.0),
                        sales = o.optDouble("sales", 0.0),
                        margin = o.optDouble("margin", 0.0),
                        roi = o.optDouble("roi", 0.0),
                        updatedAt = now, deleted = false, dirty = true
                    )
                )
            }
            for (i in 0 until cmps.length()) {
                val o = cmps.getJSONObject(i)
                db.compareDao().upsert(
                    CompareEntity(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = o.optString("name"),
                        buy = o.optDouble("buy", 0.0),
                        units = o.optDouble("units", 0.0),
                        unit = o.optDouble("unit", 0.0),
                        mType = o.optString("mType", "pct"),
                        mVal = o.optDouble("mVal", 0.0),
                        sell = o.optDouble("sell", 0.0),
                        pUnit = o.optDouble("pUnit", 0.0),
                        profit = o.optDouble("profit", 0.0),
                        sales = o.optDouble("sales", 0.0),
                        margin = o.optDouble("margin", 0.0),
                        roi = o.optDouble("roi", 0.0),
                        updatedAt = now, deleted = false, dirty = true
                    )
                )
            }
        }
        requestSync()
    }

    // ===== المزامنة =====

    /** طلب مزامنة فورية (عبر WorkManager — تعمل حتى دون اتصال وتُؤجّل) */
    fun requestSync() {
        SyncWorker.enqueue(context)
    }

    /**
     * المزامنة الفعلية: رفع المحلي المعدّل ثم جلب السحابي المحدّث.
     * التعارض: الأحدث زمنياً يفوز (last-write-wins).
     */
    suspend fun syncNow(): SyncResult = withContext(Dispatchers.IO) {
        if (!SupabaseClient.isConfigured) return@withContext SyncResult.NoKey

        var pushed = 0
        var pulled = 0
        try {
            // 1) رفع local → cloud
            val dirtyItems = db.itemDao().getDirty()
            if (dirtyItems.isNotEmpty()) {
                SupabaseClient.upsert("items", JSONArray(dirtyItems.map { it.toJson() }))
                db.itemDao().clearDirty(dirtyItems.map { it.id })
                db.itemDao().purgeDeleted()
                pushed += dirtyItems.size
            }
            val dirtyCmps = db.compareDao().getDirty()
            if (dirtyCmps.isNotEmpty()) {
                SupabaseClient.upsert("compare_options", JSONArray(dirtyCmps.map { it.toJson() }))
                db.compareDao().clearDirty(dirtyCmps.map { it.id })
                db.compareDao().purgeDeleted()
                pushed += dirtyCmps.size
            }

            // 2) جلب cloud → local
            val since = prefs.getLong("last_pull", 0L)
            val remoteItems = SupabaseClient.pull("items", since)
            var maxTs = since
            for (i in 0 until remoteItems.length()) {
                val r = remoteItems.getJSONObject(i).toItem()
                maxTs = maxOf(maxTs, r.updatedAt)
                val local = db.itemDao().getById(r.id)
                if (local == null || (!local.dirty && r.updatedAt > local.updatedAt)) {
                    db.itemDao().upsert(r.copy(dirty = false))
                    pulled++
                }
            }
            val remoteCmps = SupabaseClient.pull("compare_options", since)
            for (i in 0 until remoteCmps.length()) {
                val r = remoteCmps.getJSONObject(i).toCompare()
                maxTs = maxOf(maxTs, r.updatedAt)
                val local = db.compareDao().getById(r.id)
                if (local == null || (!local.dirty && r.updatedAt > local.updatedAt)) {
                    db.compareDao().upsert(r.copy(dirty = false))
                    pulled++
                }
            }
            prefs.edit().putLong("last_pull", maxTs).apply()
            SyncResult.Ok(pushed, pulled)
        } catch (e: Exception) {
            SyncResult.Error(e.message ?: e.javaClass.simpleName)
        }
    }

    companion object {
        // ===== حسابات مشتركة (نفس منطق الويب) =====

        data class Calc(
            val unit: Double, val sell: Double, val pUnit: Double,
            val profit: Double, val sales: Double, val margin: Double, val roi: Double
        )

        fun calc(buy: Double, units: Double, mType: String, mVal: Double): Calc {
            val unit = if (units > 0) buy / units else 0.0
            val add = if (mType == "pct") unit * mVal / 100.0 else mVal
            val sell = if (unit > 0) unit + add else 0.0
            val pUnit = sell - unit
            val profit = pUnit * units
            val sales = sell * units
            val margin = if (sell > 0) pUnit / sell * 100 else 0.0
            val roi = if (buy > 0) profit / buy * 100 else 0.0
            return Calc(unit, sell, pUnit, profit, sales, margin, roi)
        }

        fun today(): String {
            val c = java.util.Calendar.getInstance()
            return String.format(
                java.util.Locale.US, "%04d-%02d-%02d",
                c.get(java.util.Calendar.YEAR),
                c.get(java.util.Calendar.MONTH) + 1,
                c.get(java.util.Calendar.DAY_OF_MONTH)
            )
        }
    }
}

sealed class SyncResult {
    data class Ok(val pushed: Int, val pulled: Int) : SyncResult()
    object NoKey : SyncResult()
    data class Error(val msg: String) : SyncResult()
}

// ===== تحويل JSON (snake_case لـ PostgREST) =====

fun ItemEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("date", date)
    put("buy", buy)
    put("units", units)
    put("unit", unit)
    put("m_type", mType)
    put("m_val", mVal)
    put("sell", sell)
    put("p_unit", pUnit)
    put("profit", profit)
    put("sales", sales)
    put("margin", margin)
    put("roi", roi)
    put("updated_at", updatedAt)
    put("deleted", deleted)
}

fun CompareEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("buy", buy)
    put("units", units)
    put("unit", unit)
    put("m_type", mType)
    put("m_val", mVal)
    put("sell", sell)
    put("p_unit", pUnit)
    put("profit", profit)
    put("sales", sales)
    put("margin", margin)
    put("roi", roi)
    put("updated_at", updatedAt)
    put("deleted", deleted)
}

fun JSONObject.toItem(): ItemEntity = ItemEntity(
    id = optString("id"),
    name = optString("name"),
    date = optString("date"),
    buy = optDouble("buy", 0.0),
    units = optDouble("units", 0.0),
    unit = optDouble("unit", 0.0),
    mType = optString("m_type", "pct"),
    mVal = optDouble("m_val", 0.0),
    sell = optDouble("sell", 0.0),
    pUnit = optDouble("p_unit", 0.0),
    profit = optDouble("profit", 0.0),
    sales = optDouble("sales", 0.0),
    margin = optDouble("margin", 0.0),
    roi = optDouble("roi", 0.0),
    updatedAt = optLong("updated_at", 0),
    deleted = optBoolean("deleted", false),
    dirty = false
)

// ===== صيغة النسخ الاحتياطي (متوافقة مع نسخة الويب) =====

fun ItemEntity.toBackupJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("date", date)
    put("buy", buy)
    put("units", units)
    put("unit", unit)
    put("mType", mType)
    put("mVal", mVal)
    put("sell", sell)
    put("pUnit", pUnit)
    put("profit", profit)
    put("sales", sales)
    put("margin", margin)
    put("roi", roi)
}

fun CompareEntity.toBackupJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("buy", buy)
    put("units", units)
    put("unit", unit)
    put("mType", mType)
    put("mVal", mVal)
    put("sell", sell)
    put("pUnit", pUnit)
    put("profit", profit)
    put("sales", sales)
    put("margin", margin)
    put("roi", roi)
}

fun JSONObject.toCompare(): CompareEntity = CompareEntity(
    id = optString("id"),
    name = optString("name"),
    buy = optDouble("buy", 0.0),
    units = optDouble("units", 0.0),
    unit = optDouble("unit", 0.0),
    mType = optString("m_type", "pct"),
    mVal = optDouble("m_val", 0.0),
    sell = optDouble("sell", 0.0),
    pUnit = optDouble("p_unit", 0.0),
    profit = optDouble("profit", 0.0),
    sales = optDouble("sales", 0.0),
    margin = optDouble("margin", 0.0),
    roi = optDouble("roi", 0.0),
    updatedAt = optLong("updated_at", 0),
    deleted = optBoolean("deleted", false),
    dirty = false
)
