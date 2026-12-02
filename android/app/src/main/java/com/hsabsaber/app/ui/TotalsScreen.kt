package com.hsabsaber.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hsabsaber.app.data.Repository.Companion.today
import java.util.Calendar
import java.util.Locale

private fun f2(n: Double) = String.format(Locale.US, "%.2f", n)

@Composable
fun TotalBox(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Brush.linearGradient(listOf(Color(0xFF16324F), Color(0xFF2B7DE9))), RoundedCornerShape(12.dp))
            .padding(14.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TotalsScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val items by vm.items.collectAsState()

    val t = today()
    val month = t.substring(0, 7)

    val todayProfit = remember(items) { items.filter { it.date == t }.sumOf { it.profit } }
    val monthProfit = remember(items) { items.filter { it.date.startsWith(month) }.sumOf { it.profit } }
    val allProfit = remember(items) { items.sumOf { it.profit } }
    val allSales = remember(items) { items.sumOf { it.sales } }
    val capital = remember(items) { items.sumOf { it.buy } }

    // آخر 7 أيام
    val days = remember(items) {
        val list = mutableListOf<Pair<String, Double>>()
        for (k in 6 downTo 0) {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -k)
            val ds = String.format(
                Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
            )
            val label = "${c.get(Calendar.DAY_OF_MONTH)}/${c.get(Calendar.MONTH) + 1}"
            list.add(label to items.filter { it.date == ds }.sumOf { it.profit })
        }
        list
    }
    val maxAbs = (days.maxOfOrNull { kotlin.math.abs(it.second) } ?: 0.0).coerceAtLeast(1.0)

    val top5 = remember(items) { items.sortedByDescending { it.profit }.take(5) }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("📊 إجمالي الأرباح", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16324F))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TotalBox("أرباح اليوم", f2(todayProfit), Modifier.weight(1f))
                    TotalBox("أرباح الشهر", f2(monthProfit), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TotalBox("إجمالي الأرباح", f2(allProfit), Modifier.weight(1f))
                    TotalBox("إجمالي المبيعات", f2(allSales), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                TotalBox("رأس المال", f2(capital))
            }
        }

        // ===== رسم 7 أيام =====
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("📈 أرباح آخر 7 أيام", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16324F))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEach { (label, profit) ->
                        val frac = (kotlin.math.abs(profit) / maxAbs).toFloat()
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (profit != 0.0) Text(f2(profit), fontSize = 8.sp, color = Color(0xFF555555), maxLines = 1)
                            Column(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height((frac * 100).dp.coerceAtLeast(2.dp))
                                    .background(
                                        if (profit < 0) Brush.verticalGradient(listOf(Color(0xFFC62828), Color(0xFFEF9A9A)))
                                        else Brush.verticalGradient(listOf(Color(0xFF1A8F3C), Color(0xFF7CD992))),
                                        RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                    ),
                                content = {}
                            )
                            Text(label, fontSize = 9.sp, color = Color(0xFF555555), modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
            }
        }

        // ===== أفضل 5 =====
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("🏆 أفضل 5 أصناف ربحاً", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16324F))
                Spacer(Modifier.height(8.dp))
                if (top5.isEmpty()) {
                    Text("لا توجد بيانات بعد", color = Color(0xFF888888), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                top5.forEachIndexed { k, it ->
                    val medal = listOf("🥇", "🥈", "🥉", "4️⃣", "5️⃣")[k]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF7FAFD), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$medal ${it.name}", fontSize = 13.sp)
                        Text(
                            f2(it.profit),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (it.profit >= 0) Color(0xFF1A8F3C) else Color(0xFFC62828)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
