package com.hsabsaber.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hsabsaber.app.data.CompareEntity
import com.hsabsaber.app.data.ItemEntity
import com.hsabsaber.app.data.Repository
import com.hsabsaber.app.data.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {

    val repo = Repository(app)

    val items: StateFlow<List<ItemEntity>> =
        repo.items.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val compares: StateFlow<List<CompareEntity>> =
        repo.compares.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _syncMsg = MutableStateFlow<String?>(null)
    val syncMsg: StateFlow<String?> = _syncMsg

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    // صنف قيد التعديل (من السجل ← الإضافة)
    private val _editing = MutableStateFlow<ItemEntity?>(null)
    val editing: StateFlow<ItemEntity?> = _editing

    fun startEdit(item: ItemEntity) { _editing.value = item }
    fun clearEditing() { _editing.value = null }

    fun sync() {
        viewModelScope.launch {
            _busy.value = true
            when (val r = repo.syncNow()) {
                is SyncResult.Ok -> _syncMsg.value = "✅ تمت المزامنة (رفع ${r.pushed} • جلب ${r.pulled})"
                is SyncResult.NoKey -> _syncMsg.value = "🔑 مفتاح Supabase غير مضبوط بعد"
                is SyncResult.Error -> _syncMsg.value = "⚠️ فشلت المزامنة: ${r.msg}"
            }
            _busy.value = false
        }
    }

    fun clearSyncMsg() { _syncMsg.value = null }

    // ===== الأصناف =====

    fun saveItem(
        id: String? = null, name: String, date: String, buy: Double, units: Double,
        mType: String, mVal: Double, onDone: (ItemEntity) -> Unit
    ) {
        viewModelScope.launch {
            onDone(repo.saveItem(id, name, date, buy, units, mType, mVal))
        }
    }

    fun deleteItem(id: String) = viewModelScope.launch { repo.deleteItem(id) }
    fun deleteAllItems() = viewModelScope.launch { repo.deleteAllItems() }

    // ===== المقارنة =====

    fun saveCompare(
        id: String? = null, name: String, buy: Double, units: Double,
        mType: String, mVal: Double, onDone: (CompareEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            onDone(repo.saveCompare(id, name, buy, units, mType, mVal))
        }
    }

    fun deleteCompare(id: String) = viewModelScope.launch { repo.deleteCompare(id) }
    fun clearCompare() = viewModelScope.launch { repo.clearCompare() }

    fun pickCompare(opt: CompareEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.pickCompareAsItem(opt)
            onDone()
        }
    }

    // ===== النسخ الاحتياطي =====

    fun exportJson(onDone: (String) -> Unit) {
        viewModelScope.launch { onDone(repo.exportJson()) }
    }

    fun importJson(json: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repo.importJson(json)
                onDone(true)
            } catch (e: Exception) {
                onDone(false)
            }
        }
    }
}
