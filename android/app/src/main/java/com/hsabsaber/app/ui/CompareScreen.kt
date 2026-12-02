package com.hsabsaber.app.ui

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.data.CompareEntity
import com.hsabsaber.app.data.Repository.Companion.calc
import java.util.Locale

private fun f2(n: Double) = String.format(Locale.US, "%.2f", n)

private val CRITERIA = linkedMapOf(
    "profit" to "أعلى إجمالي ربح",
    "pUnit" to "أعلى ربح للوحدة",
    "margin" to "أعلى نسبة ربح %",
    "unit" to "أقل سعر شراء للوحدة",
    "roi" to "أعلى عائد على رأس المال %"
)

private fun valueOf(o: CompareEntity, crit: String): Double = when (crit) {
    "profit" -> o.profit
    "pUnit" -> o.pUnit
    "margin" -> o.margin
    "unit" -> o.unit
    else -> o.roi
}

@Composable
fun CompareScreen(vm: MainViewModel, modifier: Modifier = Modifier, onPicked: () -> Unit) {
    val compares by vm.compares.collectAsState()

    var cName by rememberSaveable { mutableStateOf("") }
    var cBuy by rememberSaveable { mutableStateOf("") }
    var cUnits by rememberSaveable { mutableStateOf("") }
    var cMType by rememberSaveable { mutableStateOf("pct") }
    var cMVal by rememberSaveable { mutableStateOf("") }
    var criteria by rememberSaveable { mutableStateOf("profit") }
    var msg by remember { mutableStateOf<String?>(null) }

    val buyD = cBuy.toDoubleOrNull() ?: 0.0
    val unitsD = cUnits.toDoubleOrNull() ?: 0.0
    val mValD = cMVal.toDoubleOrNull() ?: 0.0
    val c = calc(buyD, unitsD, cMType, mValD)

    // تحديد الأفضل لكل معيار (الأعلى أفضل، عدا سعر الوحدة الأقل أفضل)
    val best = remember(compares, criteria) {
        CRITERIA.keys.associateWith { crit ->
            if (compares.isEmpty()) null
            else if (crit == "unit") compares.minOfOrNull { valueOf(it, crit) }
            else compares.maxOfOrNull { valueOf(it, crit) }
        }
    }
    val winner = remember(compares, criteria) {
        if (compares.isEmpty()) null
        else if (criteria == "unit") compares.minByOrNull { valueOf(it, criteria) }
        else compares.maxByOrNull { valueOf(it, criteria) }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("⚖️ المقارنة واختيار الأفضل", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E3A5F))
                Text(
                    "أضف خيارات متعددة وسيحدد التطبيق الأفضل حسب المعيار، ثم احفظ الفائز بزر ✔",
                    fontSize = 12.sp, color = Color(0xFF666666)
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(cName, { cName = it }, label = { Text("اسم الخيار / المورد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cBuy, { cBuy = it }, label = { Text("سعر الشراء") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(cUnits, { cUnits = it }, label = { Text("عدد الوحدات") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("نوع ربح الوحدة", fontSize = 12.sp, color = Color(0xFF555555))
                        Row(Modifier.background(Color(0xFFE8F5E9), RoundedCornerShape(9.dp))) {
                            listOf("pct" to "نسبة %", "amt" to "مبلغ").forEach { (v, lbl) ->
                                val on = cMType == v
                                Text(lbl,
                                    modifier = Modifier.weight(1f)
                                        .background(if (on) Color(0xFF1A8F3C) else Color.Transparent, RoundedCornerShape(9.dp))
                                        .padding(vertical = 8.dp),
                                    color = if (on) Color.White else Color(0xFF1A8F3C),
                                    fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                    textAlign = TextAlign.Center)
                            }
                        }
                    }
                    OutlinedTextField(cMVal, { cMVal = it }, label = { Text("ربح الوحدة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = CRITERIA.getValue(criteria),
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("معيار الاختيار") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                // اختيار المعيار بأزرار سريعة
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CRITERIA.forEach { (k, label) ->
                        TextButton(onClick = { criteria = k }) {
                            Text(label, fontSize = 11.sp,
                                color = if (criteria == k) Color.White else Color(0xFF1E3A5F),
                                modifier = if (criteria == k) Modifier.background(Color(0xFF2B7DE9), RoundedCornerShape(8.dp)).padding(horizontal = 6.dp) else Modifier)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (cName.isBlank()) { msg = "أدخل اسم الخيار"; return@Button }
                        if (buyD <= 0 || unitsD <= 0) { msg = "أدخل سعر الشراء وعدد الوحدات"; return@Button }
                        vm.saveCompare(name = cName.trim(), buy = buyD, units = unitsD, mType = cMType, mVal = mValD) {
                            msg = "✅ أُضيف الخيار"
                            cName = ""; cBuy = ""; cUnits = ""; cMVal = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A8F3C)),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("➕ إضافة خيار") }
                msg?.let { Text(it, fontSize = 13.sp, color = Color(0xFF1E3A5F)) }
            }
        }

        // ===== جدول الخيارات =====
        if (compares.isEmpty()) {
            Text(
                "لم تُضف خيارات بعد — أضف خيارين على الأقل للمقارنة",
                modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(18.dp),
                textAlign = TextAlign.Center, color = Color(0xFF888888)
            )
        } else {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.horizontalScroll(rememberScrollState())) {
                    // رأس الجدول
                    Row(Modifier.background(Color(0xFF1E3A5F)).padding(vertical = 6.dp)) {
                        th("الخيار", 90); th("شراء الوحدة", 80); th("ربح الوحدة", 80)
                        th("بيع الوحدة", 80); th("إجمالي الربح", 85); th("نسبة %", 60); th("عائد %", 60); th("إجراء", 80)
                    }
                    compares.forEach { o ->
                        val isWinner = winner?.id == o.id && compares.size > 1
                        val rowBg = if (isWinner) Color(0xFFFFF8E1) else Color.White
                        Row(Modifier.background(rowBg).padding(vertical = 6.dp)) {
                            td("${if (isWinner) "🏆 " else ""}${o.name}", 90, FontWeight.Bold)
                            td(f2(o.unit), 80, highlight = best["unit"] == o.unit && compares.size > 1)
                            td(f2(o.pUnit), 80, highlight = best["pUnit"] == o.pUnit && compares.size > 1)
                            td(f2(o.sell), 80)
                            td(f2(o.profit), 85, highlight = best["profit"] == o.profit && compares.size > 1)
                            td("${f2(o.margin)}%", 60, highlight = best["margin"] == o.margin && compares.size > 1)
                            td("${f2(o.roi)}%", 60, highlight = best["roi"] == o.roi && compares.size > 1)
                            Row(Modifier.width(80.dp), horizontalArrangement = Arrangement.Center) {
                                TextButton(onClick = { vm.pickCompare(o) { onPicked() } }) { Text("✔", fontSize = 14.sp) }
                                TextButton(onClick = { vm.deleteCompare(o.id) }) { Text("🗑", fontSize = 14.sp) }
                            }
                        }
                    }
                }
            }

            // ===== الفائز =====
            winner?.let { w ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9A825)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏆 الخيار الأفضل حسب «${CRITERIA.getValue(criteria)}»", fontSize = 13.sp, color = Color(0xFF333333))
                        Text(w.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
                        Text(
                            "شراء الوحدة ${f2(w.unit)} • بيع الوحدة ${f2(w.sell)} • ربح الوحدة ${f2(w.pUnit)} • إجمالي الربح ${f2(w.profit)} • العائد ${f2(w.roi)}%",
                            fontSize = 11.sp, color = Color(0xFF444444), textAlign = TextAlign.Center
                        )
                    }
                }
            }

            OutlinedButton(onClick = { vm.clearCompare() }, modifier = Modifier.fillMaxWidth()) {
                Text("مسح كل الخيارات", color = Color(0xFFC62828))
            }
        }
    }
}

@Composable
private fun th(label: String, w: Int) {
    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center, modifier = Modifier.width(w.dp).padding(horizontal = 4.dp))
}

@Composable
private fun td(value: String, w: Int, weight: FontWeight = FontWeight.Normal, highlight: Boolean = false) {
    Text(
        value,
        fontSize = 11.sp,
        fontWeight = weight,
        color = if (highlight) Color(0xFF1A8F3C) else Color(0xFF222222),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .width(w.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .then(if (highlight) Modifier.background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp)) else Modifier)
    )
}
