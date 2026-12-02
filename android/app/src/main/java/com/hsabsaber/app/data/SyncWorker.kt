package com.hsabsaber.app.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters

/**
 * عامل مزامنة يعمل عبر WorkManager:
 * - يُطلب بعد كل تعديل محلي
 * - يعمل تلقائياً عند توفر الشبكة حتى لو أُغلق التطبيق
 */
class SyncWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repo = Repository(applicationContext)
            when (repo.syncNow()) {
                is SyncResult.Ok -> Result.success()
                is SyncResult.NoKey -> Result.success() // لا مفتاح بعد — ليس خطأ
                is SyncResult.Error -> Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "hsab_sync"

        fun enqueue(context: Context) {
            if (!SupabaseClient.isConfigured) return
            val req = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, req)
        }
    }
}
