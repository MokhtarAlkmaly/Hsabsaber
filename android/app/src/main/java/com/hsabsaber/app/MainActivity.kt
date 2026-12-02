package com.hsabsaber.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hsabsaber.app.ui.AddScreen
import com.hsabsaber.app.ui.CompareScreen
import com.hsabsaber.app.ui.MainViewModel
import com.hsabsaber.app.ui.RecordsScreen
import com.hsabsaber.app.ui.TotalsScreen
import com.hsabsaber.app.ui.theme.HsabsaberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HsabsaberTheme {
                AppRoot()
            }
        }
    }
}

private data class Tab(val id: String, val icon: String, val label: String)

private val tabs = listOf(
    Tab("add", "➕", "إضافة"),
    Tab("compare", "⚖️", "مقارنة"),
    Tab("records", "🗂️", "السجل"),
    Tab("totals", "📊", "الإجماليات")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(viewModel: MainViewModel = viewModel()) {
    var tab by rememberSaveable { mutableStateOf("add") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📦 حاسب صابر", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E3A5F),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.id,
                        onClick = { tab = t.id },
                        icon = { Text(t.icon, fontSize = 18.sp) },
                        label = { Text(t.label, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { padding ->
        val mod = Modifier.padding(padding)
        when (tab) {
            "add" -> AddScreen(viewModel, mod) { tab = "records" }
            "compare" -> CompareScreen(viewModel, mod) { tab = "records" }
            "records" -> RecordsScreen(viewModel, mod, onEdit = { tab = "add" })
            "totals" -> TotalsScreen(viewModel, mod)
        }
    }
}
