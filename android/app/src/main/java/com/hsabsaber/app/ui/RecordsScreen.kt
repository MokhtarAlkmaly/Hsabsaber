package com.hsabsaber.app.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.data.ItemEntity
import java.io.File
import java.util.Locale

private fun f2(n: Double) = String.format(Locale.US, "%.2f", n)

@Composable
fun RecordsScreen(vm: MainViewModel, modifier: Modifier = Modifier, onEdit: () -> Unit) {
    val items by vm.items.collectAsState()
    val context = LocalContext.current

    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }

    val filtered = remember(items, from, to, query) {
        items.filter { i ->
            (from.isBlank() || i.date >= from) &&
                (to.isBlank() || i.date <= to) &&
                (query.isBlank() || i.name.contains(query, ignoreCase = true))
        }
    }

    // تجميع حسب التاريخ
    val groups = remember(filtered) {
        filtered.groupBy { it.date }.toList().sortedByDescending { it.first }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("🗂️ سجل الأصناف حسب التاريخ", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16324F))
                Spacer(Modifier.height(10.dp))

                // الفلاتر
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(from, { from = it }, label = { Text("من تاريخ") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(to, { to = it }, label = { Text("إلى تاريخ") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(query, { query = it }, label = { Text("بحث بالاسم") }, singleLine = true, modifier = Modifier.weight(1f))
                    TextButton(onClick = { from = ""; to = ""; query = "" }) { Text("إلغاء الفلتر", fontSize = 12.sp) }
                }

                Spacer(Modifier.height(8.dp))
                // النسخ الاحتياطي
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            vm.exportJson { json -> saveBackup(context, json) { msg = it } }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A8F3C)),
                        modifier = Modifier.weight(1f)
                    ) { Text("📤 تصدير", fontSize = 12.sp) }

                    Button(
                        onClick = {
                            loadBackup(context) { json ->
                                if (json == null) msg = "لا توجد نسخة سابقة"
                                else vm.importJson(json) { ok ->
                                    msg = if (ok) "✅ تم الاستيراد" else "⚠️ ملف غير صالح"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B7DE9)),
                        modifier = Modifier.weight(1f)
                    ) { Text("📥 استيراد", fontSize = 12.sp) }

                    Button(
                        onClick = { confirmDeleteAll = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        modifier = Modifier.weight(1f)
                    ) { Text("🗑️ حذف الكل", fontSize = 12.sp) }
                }
                msg?.let { Text(it, fontSize = 13.sp, color = Color(0xFF16324F)) }
            }
        }

        // ===== الجدول =====
        if (groups.isEmpty()) {
            Text(
                "لا توجد سجلات",
                modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(18.dp),
                textAlign = TextAlign.Center, color = Color(0xFF888888)
            )
        }

        var index = 0
        groups.forEach { (date, dayItems) ->
            val dayProfit = dayItems.sumOf { it.profit }
            val daySales = dayItems.sumOf { it.sales }
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column {
                    Text(
                        "📅 $date — المبيعات: ${f2(daySales)} — الربح: ${f2(dayProfit)}",
                        modifier = Modifier.fillMaxWidth().background(Color(0xFFF0F5FA)).padding(8.dp),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16324F)
                    )
                    Column(Modifier.horizontalScroll(rememberScrollState())) {
                        Row(Modifier.background(Color(0xFF16324F)).padding(vertical = 5.dp)) {
                            th2("#", 34); th2("الصنف", 90); th2("الشراء", 75); th2("الوحدات", 60)
                            th2("شراء الوحدة", 85); th2("بيع الوحدة", 85); th2("الربح", 80); th2("إجراء", 75)
                        }
                        dayItems.forEach { it ->
                            index++
                            val pos = it.profit >= 0
                            Row(Modifier.padding(vertical = 3.dp)) {
                                td2("$index", 34)
                                td2(it.name, 90, FontWeight.Bold)
                                td2(f2(it.buy), 75)
                                td2("${it.units}", 60)
                                td2(f2(it.unit), 85)
                                td2(f2(it.sell), 85)
                                td2(f2(it.profit), 80, color = if (pos) Color(0xFF1A8F3C) else Color(0xFFC62828), bold = true)
                                Row(Modifier.width(75.dp), horizontalArrangement = Arrangement.Center) {
                                    TextButton(onClick = { vm.startEdit(it); onEdit() }) { Text("✏️", fontSize = 13.sp) }
                                    TextButton(onClick = { vm.deleteItem(it.id) }) { Text("🗑", fontSize = 13.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("حذف الكل") },
            text = { Text("سيتم حذف جميع السجلات نهائياً. متابعة؟") },
            confirmButton = {
                TextButton(onClick = { vm.deleteAllItems(); confirmDeleteAll = false }) { Text("حذف", color = Color(0xFFC62828)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text("إلغاء") }
            }
        )
    }
}

// تعديل الصنف يمر عبر ViewModel
@Composable
private fun th2(label: String, w: Int) {
    Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center, modifier = Modifier.width(w.dp).padding(horizontal = 3.dp))
}

@Composable
private fun td2(value: String, w: Int, weight: FontWeight = FontWeight.Normal, color: Color = Color(0xFF222222), bold: Boolean = false) {
    Text(
        value,
        fontSize = 10.sp,
        fontWeight = if (bold) FontWeight.Bold else weight,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.width(w.dp).padding(horizontal = 3.dp, vertical = 2.dp)
    )
}

// ===== حفظ/قراءة النسخ الاحتياطي محلياً =====

private const val BACKUP_NAME = "hsab-backup-latest.json"

private fun backupFile(context: Context): File = File(context.filesDir, BACKUP_NAME)

fun saveBackup(context: Context, json: String, onDone: (String) -> Unit) {
    try {
        backupFile(context).writeText(json, Charsets.UTF_8)
        onDone("✅ حُفظت نسخة احتياطية على الجهاز")
    } catch (e: Exception) {
        onDone("⚠️ تعذّر الحفظ: ${e.message}")
    }
}

fun loadBackup(context: Context, onDone: (String?) -> Unit) {
    val f = backupFile(context)
    onDone(if (f.exists()) f.readText(Charsets.UTF_8) else null)
}
