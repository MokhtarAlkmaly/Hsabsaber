package com.hsabsaber.app

import android.app.Application
import com.hsabsaber.app.data.AppDatabase
import com.hsabsaber.app.data.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HsabsaberApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // تهيئة قاعدة البيانات مبكراً + محاولة مزامنة عند الإقلاع
        AppDatabase.get(this)
        appScope.launch {
            SyncWorker.enqueue(this@HsabsaberApp)
        }
    }
}
