package com.example.studivasapp.feature.statistik

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.InfoCard
import com.example.studivasapp.core.ui.Page
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.pickDate
import com.example.studivasapp.core.viewmodel.InfoViewModel

@Composable
fun StatisticsScreen() {
    val context = LocalContext.current
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    val path = "statistics?from=$from&to=$to"
    val vm = viewModel(key = path) { InfoViewModel(path) }
    val s by vm.state.collectAsState()
    LaunchedEffect(path) { vm.load() }
    Page("Statistik Produktivitas") {
        OutlinedButton({ pickDate(context) { from = it } }) { Text("Dari: ${from.ifEmpty { "30 hari lalu" }}") }
        OutlinedButton({ pickDate(context) { to = it } }) { Text("Sampai: ${to.ifEmpty { "hari ini" }}") }
        Status(s)
        s.data?.asJsonObject?.let { d ->
            InfoCard(d.str("category") ?: "-", "Skor: ${d.str("score") ?: "-"}")
            InfoCard("Rincian", "Penyelesaian: ${d.str("completion") ?: "-"}%",
                "Tepat waktu: ${d.str("ontime") ?: "-"}%", "Konsistensi: ${d.str("consistency") ?: "-"}%",
                d.str("note") ?: "")
        }
    }
}