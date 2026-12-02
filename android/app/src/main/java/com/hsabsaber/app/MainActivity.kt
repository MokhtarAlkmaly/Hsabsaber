package com.hsabsaber.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hsabsaber.app.ui.AddScreen
import com.hsabsaber.app.ui.CompareScreen
import com.hsabsaber.app.ui.HomeScreen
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

private data class Tab(val id: String, val iconRes: Int, val label: String)

private val tabs = listOf(
    Tab("home", R.drawable.ic_tab_home, "الرئيسية"),
    Tab("add", R.drawable.ic_tab_add, "إضافة"),
    Tab("compare", R.drawable.ic_tab_compare, "مقارنة"),
    Tab("records", R.drawable.ic_tab_records, "السجل"),
    Tab("totals", R.drawable.ic_tab_totals, "الإجماليات")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(viewModel: MainViewModel = viewModel()) {
    var tab by rememberSaveable { mutableStateOf("home") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🧮 حاسب صابر",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF16324F),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 6.dp) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.id,
                        onClick = { tab = t.id },
                        icon = {
                            Icon(
                                painter = painterResource(t.iconRes),
                                contentDescription = t.label,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        },
                        label = { Text(t.label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFF16324F),
                            indicatorColor = Color(0xFF16324F),
                            unselectedIconColor = Color(0xFF9AA4B2),
                            unselectedTextColor = Color(0xFF9AA4B2)
                        )
                    )
                }
            }
        }
    ) { padding ->
        val mod = Modifier.padding(padding)
        when (tab) {
            "home" -> HomeScreen(viewModel, mod, onEdit = { tab = "add" })
            "add" -> AddScreen(viewModel, mod) { tab = "home" }
            "compare" -> CompareScreen(viewModel, mod) { tab = "home" }
            "records" -> RecordsScreen(viewModel, mod, onEdit = { tab = "add" })
            "totals" -> TotalsScreen(viewModel, mod)
        }
    }
}
