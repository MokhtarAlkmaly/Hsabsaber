package com.hsabsaber.app.data

import com.hsabsaber.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * عميل Supabase REST (PostgREST) — يعمل بالمفتاح العام anon.
 * يُعطّل تلقائياً إذا لم يُضبط المفتاح بعد (المكان المؤقت).
 */
object SupabaseClient {
    private const val BASE = BuildConfig.SUPABASE_URL + "/rest/v1"
    private val key = BuildConfig.SUPABASE_ANON_KEY

    val isConfigured: Boolean
        get() = !key.startsWith("PASTE_YOUR_") && key.isNotBlank()

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun Request.Builder.auth(): Request.Builder = this
        .addHeader("apikey", key)
        .addHeader("Authorization", "Bearer $key")
        .addHeader("Content-Type", "application/json")

    /** إدراج/تحديث مجموعة صفوف (upsert) */
    suspend fun upsert(table: String, rows: JSONArray): Unit = withContext(Dispatchers.IO) {
        val body = rows.toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder()
            .url("$BASE/$table")
            .auth()
            .post(body)
            .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("upsert $table: HTTP ${resp.code}")
        }
    }

    /** جلب الصفوف المحدّثة بعد لحظة زمنية معينة */
    suspend fun pull(table: String, sinceMillis: Long): JSONArray = withContext(Dispatchers.IO) {
        val url = "$BASE/$table?updated_at=gt.$sinceMillis&order=updated_at.asc&limit=1000"
        val req = Request.Builder().url(url).auth().get().build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("pull $table: HTTP ${resp.code}")
            JSONArray(resp.body?.string() ?: "[]")
        }
    }
}
