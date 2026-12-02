package com.hsabsaber.app.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.data.ItemEntity
import com.hsabsaber.app.data.Repository.Companion.today
import com.hsabsaber.app.data.exportPdf
import com.hsabsaber.app.data.exportXlsx
import java.util.Locale

private fun f2(n: Double) = String.format(Locale.US, "%.2f", n)

/** بطاقة قسم بعنوان ملوّن (تصميم موحّد راقي) */
@Composable
private fun FancyCard(
    title: String,
    accent: Color,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.75f))))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column {
                    Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    subtitle?.let {
                        Text(it, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }
            }
            Column(Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun HomeScreen(vm: MainViewModel, modifier: Modifier = Modifier, onEdit: () -> Unit) {
    val items by vm.items.collectAsState()
    val context = LocalContext.current

    // ===== حاسبة سريعة: مبلغ ← عدد الوحدات =====
    var amount by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var pickedName by rememberSaveable { mutableStateOf("") }
    var pickerOpen by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }

    val amountD = amount.toDoubleOrNull() ?: 0.0
    val priceD = price.toDoubleOrNull() ?: 0.0
    val units = if (priceD > 0) amountD / priceD else 0.0

    // ===== تصدير =====
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> handleExport(context, uri, true, items) { msg = it } }

    val xlsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri -> handleExport(context, uri, false, items) { msg = it } }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ===== ترويسة ترحيبية =====
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF16324F), Color(0xFF2B7DE9))), RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Column {
                Text("أهلاً بك في حاسب صابر", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "احسب • قارن • سجّل • صدّر — كل أرقامك في مكان واحد",
                    color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderChip("${items.size} صنف")
                    HeaderChip("ربح ${f2(items.sumOf { it.profit })}")
                    HeaderChip("مبيعات ${f2(items.sumOf { it.sales })}")
                }
            }
        }

        // ===== الحاسبة السريعة (مبلغ ← وحدات) =====
        FancyCard("⚡ حاسبة سريعة", Color(0xFF7C4DFF), "أدخل المبلغ ليظهر عدد الوحدات في المربع الخاص") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    amount, { amount = it },
                    label = { Text("المبلغ (الإجمالي)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    price, { price = it },
                    label = { Text("سعر الوحدة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // اختيار سريع من الأصناف لملء سعر الوحدة
            Spacer(Modifier.height(8.dp))
            Box {
                OutlinedButton(onClick = { pickerOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (pickedName.isBlank()) "⬇ اختيار سعر وحدة من أصنافي"
                        else "الصنف: $pickedName",
                        fontSize = 12.sp,
                        color = Color(0xFF7C4DFF)
                    )
                }
                androidx.compose.material3.DropdownMenu(
                    expanded = pickerOpen,
                    onDismissRequest = { pickerOpen = false }
                ) {
                    if (items.isEmpty()) {
                        Text("لا توجد أصناف بعد", modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = Color(0xFF888888))
                    }
                    items.forEach { item ->
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("${item.name} — ${f2(item.unit)}", fontSize = 13.sp) },
                            onClick = {
                                price = if (item.unit == item.unit.toLong().toDouble()) item.unit.toLong().toString() else f2(item.unit)
                                pickedName = item.name
                                pickerOpen = false
                            }
                        )
                    }
                }
            }

            // ===== المربع الخاص بالنتيجة =====
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        if (priceD > 0 && amountD > 0) Brush.horizontalGradient(listOf(Color(0xFF1A8F3C), Color(0xFF43C46A)))
                        else Brush.horizontalGradient(listOf(Color(0xFFE3E9F2), Color(0xFFF3F6FB))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "عدد الوحدات",
                        color = if (priceD > 0 && amountD > 0) Color.White.copy(alpha = 0.9f) else Color(0xFF66707F),
                        fontSize = 13.sp, fontWeight = FontWeight.Medium
                    )
                    Text(
                        if (priceD > 0 && amountD > 0) {
                            val u = if (units == units.toLong().toDouble()) units.toLong().toString()
                            else String.format(Locale.US, "%.2f", units)
                            "$u وحدة"
                        } else "—",
                        color = if (priceD > 0 && amountD > 0) Color.White else Color(0xFF9AA4B2),
                        fontSize = 34.sp, fontWeight = FontWeight.ExtraBold
                    )
                    if (priceD > 0 && amountD > 0) {
                        Text(
                            "${f2(amountD)} ÷ ${f2(priceD)} = ${f2(units)}",
                            color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp
                        )
                    } else {
                        Text("أدخل المبلغ وسعر الوحدة", color = Color(0xFF9AA4B2), fontSize = 12.sp)
                    }
                }
            }
        }

        // ===== الجدول الكامل + التصدير =====
        FancyCard("📋 كل الأصناف — كل البيانات", Color(0xFF16324F), "جميع الأعمدة من قسم الشراء وقسم البيع") {
            // أزرار التصدير
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (items.isEmpty()) { msg = "لا توجد بيانات للتصدير"; return@Button }
                        pdfLauncher.launch("hsab-items-${today()}.pdf")
                    },
                    enabled = items.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.weight(1f)
                ) { Text("⬇ تصدير PDF", fontSize = 12.sp) }

                Button(
                    onClick = {
                        if (items.isEmpty()) { msg = "لا توجد بيانات للتصدير"; return@Button }
                        xlsLauncher.launch("hsab-items-${today()}.xlsx")
                    },
                    enabled = items.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A8F3C)),
                    modifier = Modifier.weight(1f)
                ) { Text("⬇ تصدير Excel", fontSize = 12.sp) }
            }
            msg?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, fontSize = 12.sp, color = Color(0xFF16324F))
            }

            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Text(
                    "لا توجد أصناف بعد — أضف أول صنف من صفحة «إضافة»",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F6FB), RoundedCornerShape(12.dp))
                        .padding(22.dp),
                    textAlign = TextAlign.Center, color = Color(0xFF888888), fontSize = 13.sp
                )
            } else {
                // الجدول القابل للتمرير أفقياً
                Column(Modifier.horizontalScroll(rememberScrollState())) {
                    // رأس الجدول
                    Row(
                        Modifier
                            .background(Color(0xFF16324F), RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                            .padding(vertical = 7.dp)
                    ) {
                        hCell("#", 34); hCell("الصنف", 96); hCell("التاريخ", 76)
                        hCell("الشراء", 74); hCell("الوحدات", 58); hCell("شراء الوحدة", 78)
                        hCell("نوع الربح", 62); hCell("قيمة الربح", 66); hCell("بيع الوحدة", 78)
                        hCell("ربح الوحدة", 74); hCell("المبيعات", 78); hCell("الربح", 76)
                        hCell("الهامش %", 62); hCell("العائد %", 62)
                    }
                    items.forEachIndexed { idx, it ->
                        val alt = idx % 2 == 1
                        val bg = if (alt) Color(0xFFF7FAFD) else Color.White
                        val pos = it.profit >= 0
                        Row(
                            Modifier
                                .background(bg)
                                .padding(vertical = 4.dp)
                        ) {
                            vCell("${idx + 1}", 34, bold = true)
                            vCell(it.name, 96, bold = true)
                            vCell(it.date, 76)
                            vCell(f2(it.buy), 74)
                            vCell(trimNum(it.units), 58)
                            vCell(f2(it.unit), 78)
                            vCell(if (it.mType == "pct") "نسبة %" else "مبلغ", 62)
                            vCell(f2(it.mVal), 66)
                            vCell(f2(it.sell), 78)
                            vCell(f2(it.pUnit), 74)
                            vCell(f2(it.sales), 78)
                            vCell(f2(it.profit), 76, color = if (pos) Color(0xFF1A8F3C) else Color(0xFFC62828), bold = true)
                            vCell(f2(it.margin), 62)
                            vCell(f2(it.roi), 62)
                        }
                    }
                    // صف الإجماليات
                    Row(
                        Modifier
                            .background(Color(0xFFEAF3FF), RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                            .padding(vertical = 7.dp)
                    ) {
                        vCell("", 34)
                        vCell("الإجمالي", 96, bold = true, color = Color(0xFF16324F))
                        vCell("", 76)
                        vCell(f2(items.sumOf { i -> i.buy }), 74, bold = true, color = Color(0xFF16324F))
                        vCell("", 58); vCell("", 78); vCell("", 62); vCell("", 66); vCell("", 78); vCell("", 74)
                        vCell(f2(items.sumOf { i -> i.sales }), 78, bold = true, color = Color(0xFF16324F))
                        vCell(f2(items.sumOf { i -> i.profit }), 76, bold = true,
                            color = if (items.sumOf { i -> i.profit } >= 0) Color(0xFF1A8F3C) else Color(0xFFC62828))
                        vCell("", 62); vCell("", 62)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    "اضغط على أي صنف لتعديله",
                    fontSize = 11.sp, color = Color(0xFF9AA4B2), textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                // أزرار تعديل سريعة
                items.take(50).forEach { it ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF7FAFD), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(it.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A2230))
                            Text(
                                "${it.date} • شراء ${f2(it.buy)} • ${trimNum(it.units)} وحدة",
                                fontSize = 11.sp, color = Color(0xFF66707F)
                            )
                        }
                        Text(
                            f2(it.profit),
                            fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                            color = if (it.profit >= 0) Color(0xFF1A8F3C) else Color(0xFFC62828)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { vm.startEdit(it); onEdit() }) {
                            Text("✏️ تعديل", fontSize = 11.sp, color = Color(0xFF2B7DE9))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun HeaderChip(text: String) {
    Text(
        text,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun trimNum(n: Double): String =
    if (n == n.toLong().toDouble()) n.toLong().toString() else f2(n)

@Composable
private fun hCell(label: String, w: Int) {
    Text(
        label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center, maxLines = 1,
        modifier = Modifier.width(w.dp).padding(horizontal = 3.dp)
    )
}

@Composable
private fun vCell(
    value: String, w: Int, bold: Boolean = false,
    color: Color = Color(0xFF222222)
) {
    Text(
        value,
        fontSize = 10.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.width(w.dp).padding(horizontal = 3.dp, vertical = 2.dp)
    )
}

// ===== تنفيذ التصدير على خيط خلفي =====

private fun handleExport(
    context: Context,
    uri: Uri?,
    isPdf: Boolean,
    items: List<ItemEntity>,
    onDone: (String) -> Unit
) {
    if (uri == null) { onDone("⚠️ أُلغي التصدير"); return }
    Thread {
        val ok = try {
            if (isPdf) exportPdf(context, uri, items) else exportXlsx(context, uri, items)
        } catch (e: Exception) {
            false
        }
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            onDone(if (ok) "✅ تم التصدير بنجاح" else "⚠️ فشل التصدير")
        }
    }.start()
}
