package com.example.studivasapp.feature.beranda

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.InfoCard
import com.example.studivasapp.core.ui.Page
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.list
import com.example.studivasapp.core.ui.localTime
import com.example.studivasapp.core.ui.obj
import com.example.studivasapp.core.viewmodel.InfoViewModel

@Composable
fun HomeScreen() {
    val vm = viewModel { InfoViewModel("dashboard") }
    val s by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    Page("Dashboard") {
        Status(s)
        s.data?.asJsonObject?.let { d ->
            val semester = d.obj("active_semester")
            InfoCard("Semester Aktif",
                semester?.let { "${it.str("name")} ${it.str("academic_year")}" } ?: "Belum ada",
                "${semester?.str("course_count") ?: 0} mata kuliah, ${semester?.str("credits") ?: 0} SKS")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { InfoCard("IPS", d.str("semester_gpa") ?: "-") }
                Box(Modifier.weight(1f)) { InfoCard("IPK", d.str("gpa") ?: "-") }
            }
            InfoCard("Jadwal Hari Ini", *d.list("today_schedules").map {
                "${it.str("start_time")?.take(5)} - ${it.str("end_time")?.take(5)}  ${it.str("course_name")}  ${it.str("room").orEmpty()}"
            }.ifEmpty { listOf("Tidak ada jadwal") }.toTypedArray())
            val next = d.obj("nearest_task")
            InfoCard("Tugas", "${d.str("open_tasks")} tugas belum selesai, ${d.str("open_todos")} To Do",
                next?.let { "Terdekat: ${it.str("title")} (${localTime(it.str("deadline") ?: "")})" } ?: "Tidak ada deadline")
            d.obj("productivity")?.let {
                InfoCard("Produktivitas 30 Hari", it.str("category") ?: "-", "Skor: ${it.str("score") ?: "-"}")
            }
        }
    }
}