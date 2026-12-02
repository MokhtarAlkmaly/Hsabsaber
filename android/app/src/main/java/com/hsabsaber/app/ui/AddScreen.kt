package com.hsabsaber.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.data.Repository
import com.hsabsaber.app.data.Repository.Companion.calc
import com.hsabsaber.app.data.Repository.Companion.today

private fun fmt(n: Double) = String.format(java.util.Locale.US, "%.2f", n)

/** قسم بحدود ملوّنة مثل الويب */
@Composable
private fun SectionCard(title: String, accent: Color, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun ResultBox(label: String, value: String, color: Color = Color(0xFF16324F), modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFEEF6FF), RoundedCornerShape(9.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 12.sp, color = Color(0xFF555555))
        Text(value, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

/** شريط تبديل نسبة/مبلغ */
@Composable
private fun SegToggle(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFFE8F5E9), RoundedCornerShape(9.dp))
    ) {
        listOf("pct" to "نسبة %", "amt" to "مبلغ").forEach { (v, lbl) ->
            val on = selected == v
            Text(
                lbl,
                modifier = Modifier
                    .weight(1f)
                    .background(if (on) Color(0xFF1A8F3C) else Color.Transparent, RoundedCornerShape(9.dp))
                    .padding(vertical = 10.dp),
                color = if (on) Color.White else Color(0xFF1A8F3C),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun AddScreen(vm: MainViewModel, modifier: Modifier = Modifier, onSaved: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var buy by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf("") }
    var mType by rememberSaveable { mutableStateOf("pct") }
    var mVal by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }

    // تحميل الصنف عند التعديل من السجل
    val editing by vm.editing.collectAsState()
    LaunchedEffect(editing) {
        editing?.let { e ->
            editingId = e.id
            name = e.name
            date = e.date
            buy = if (e.buy == e.buy.toLong().toDouble()) e.buy.toLong().toString() else e.buy.toString()
            units = if (e.units == e.units.toLong().toDouble()) e.units.toLong().toString() else e.units.toString()
            mType = e.mType
            mVal = if (e.mVal == e.mVal.toLong().toDouble()) e.mVal.toLong().toString() else e.mVal.toString()
            vm.clearEditing()
        }
    }

    val buyD = buy.toDoubleOrNull() ?: 0.0
    val unitsD = units.toDoubleOrNull() ?: 0.0
    val mValD = mVal.toDoubleOrNull() ?: 0.0
    val c = calc(buyD, unitsD, mType, mValD)

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ===== قسم الشراء =====
        SectionCard("🛒 قسم الشراء", Color(0xFF2B7DE9)) {
            OutlinedTextField(name, { name = it }, label = { Text("اسم الصنف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(date, { date = it }, label = { Text("التاريخ") }, singleLine = true, modifier = Modifier.weight(1f))
                NumField("سعر الشراء الإجمالي", buy, { buy = it }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField("عدد الوحدات", units, { units = it }, Modifier.weight(1f))
                OutlinedTextField(
                    value = if (c.unit > 0) fmt(c.unit) else "",
                    onValueChange = {},
                    label = { Text("🔒 سعر شراء الوحدة") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ===== قسم البيع =====
        SectionCard("💰 قسم البيع", Color(0xFF1A8F3C)) {
            Text("نوع ربح الوحدة", fontSize = 13.sp, color = Color(0xFF555555))
            Spacer(Modifier.height(6.dp))
            SegToggle(mType) { mType = it }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box_weight1(mVal, { mVal = it }, Modifier.weight(1f))
                OutlinedTextField(
                    value = if (c.unit > 0) fmt(c.sell) else "",
                    onValueChange = {},
                    label = { Text("🔒 سعر البيع للوحدة") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                if (c.unit > 0)
                    "سعر البيع = ${fmt(c.unit)} + ${fmt(c.pUnit)} = ${fmt(c.sell)}  |  الإجمالي = ${fmt(c.sell)} × ${unitsD} = ${fmt(c.sales)}"
                else "سعر البيع = سعر شراء الوحدة + ربح الوحدة",
                fontSize = 12.sp,
                color = Color(0xFF555555),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF7FAFD), RoundedCornerShape(9.dp))
                    .padding(8.dp)
            )

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultBox("ربح الوحدة", fmt(c.pUnit), if (c.profit > 0) Color(0xFF1A8F3C) else Color(0xFFC62828), Modifier.weight(1f))
                ResultBox("سعر البيع", fmt(c.sell), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultBox("إجمالي البيع", fmt(c.sales), modifier = Modifier.weight(1f))
                ResultBox("إجمالي الربح", fmt(c.profit), if (c.profit > 0) Color(0xFF1A8F3C) else Color(0xFFC62828), Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (name.isBlank()) { msg = "أدخل اسم الصنف"; return@Button }
                        if (buyD <= 0 || unitsD <= 0) { msg = "أدخل سعر الشراء وعدد الوحدات بشكل صحيح"; return@Button }
                        vm.saveItem(id = editingId, name = name.trim(), date = date.ifBlank { today() }, buy = buyD, units = unitsD, mType = mType, mVal = mValD) {
                            msg = "✅ تم حفظ الصنف"
                            name = ""; buy = ""; units = ""; mVal = ""; editingId = null
                            onSaved()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B7DE9))
                ) { Text("💾 حفظ الصنف") }

                OutlinedButton(
                    onClick = {
                        if (name.isBlank()) { msg = "أدخل اسم الصنف"; return@OutlinedButton }
                        if (buyD <= 0 || unitsD <= 0) { msg = "أدخل سعر الشراء وعدد الوحدات بشكل صحيح"; return@OutlinedButton }
                        vm.saveCompare(name = name.trim(), buy = buyD, units = unitsD, mType = mType, mVal = mValD) {
                            msg = "✅ أُضيف إلى المقارنة"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("⚖️ للمقارنة") }
            }
            msg?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFF16324F), fontSize = 13.sp)
            }
        }
    }
}

/** حقل مبلغ مع لاحقة */
@Composable
private fun Box_weight1(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("ربح الوحدة") },
        trailingIcon = { Text("%/مبلغ", fontSize = 11.sp, color = Color(0xFF1A8F3C)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}
