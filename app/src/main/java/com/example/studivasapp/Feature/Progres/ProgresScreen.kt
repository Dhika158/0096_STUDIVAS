package com.example.studivasapp.feature.progres

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.InfoCard
import com.example.studivasapp.core.ui.Page
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.list
import com.example.studivasapp.core.viewmodel.InfoViewModel

@Composable
fun ProgressScreen() {
    val vm = viewModel { InfoViewModel("progress") }
    val s by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    Page("Progres Akademik") {
        Status(s)
        s.data?.asJsonObject?.let { d ->
            InfoCard("IPK Kumulatif", d.str("gpa") ?: "-", "${d.str("total_credits")} SKS sudah bernilai")
            d.list("semesters").forEach {
                InfoCard("${it.str("name")} ${it.str("academic_year")}",
                    "IPS: ${it.str("semester_gpa") ?: "-"}  |  IPK: ${it.str("cumulative_gpa") ?: "-"}",
                    "${it.str("total_credits")} SKS")
            }
        }
    }
}