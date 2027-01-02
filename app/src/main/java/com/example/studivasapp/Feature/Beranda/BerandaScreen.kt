package com.example.studivasapp.feature.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.InfoCard
import com.example.studivasapp.core.ui.Page
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.list
import com.example.studivasapp.core.ui.localTime
import com.example.studivasapp.core.ui.obj
import com.example.studivasapp.core.viewmodel.InfoViewModel
import com.example.studivasapp.ui.theme.IpkCardBg
import com.example.studivasapp.ui.theme.IpkCardText
import com.example.studivasapp.ui.theme.IpsCardBg
import com.example.studivasapp.ui.theme.IpsCardText

@Composable
fun HomeScreen() {
    val vm = viewModel { InfoViewModel("dashboard") }
    val s by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    Page("Dashboard") {
        Status(s)
        s.data?.asJsonObject?.let { d ->
            val semester = d.obj("active_semester")

            // Semester Aktif Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Semester Aktif",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = semester?.let { "${it.str("name")} ${it.str("academic_year")}" } ?: "Belum ada semester aktif",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(
                            onClick = {},
                            label = { Text("${semester?.str("course_count") ?: 0} Mata Kuliah") },
                            shape = RoundedCornerShape(12.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        SuggestionChip(
                            onClick = {},
                            label = { Text("${semester?.str("credits") ?: 0} SKS") },
                            shape = RoundedCornerShape(12.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }
            }

            // Stat Cards: IPS & IPK
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // IPS Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = IpsCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "IPS",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IpsCardText
                            )
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = IpsCardText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = d.str("semester_gpa") ?: "-",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp
                            ),
                            color = IpsCardText
                        )
                        Text(
                            text = "Semester ini",
                            style = MaterialTheme.typography.bodySmall,
                            color = IpsCardText.copy(alpha = 0.7f)
                        )
                    }
                }

                // IPK Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = IpkCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "IPK",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IpkCardText
                            )
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = IpkCardText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = d.str("gpa") ?: "-",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp
                            ),
                            color = IpkCardText
                        )
                        Text(
                            text = "Kumulatif",
                            style = MaterialTheme.typography.bodySmall,
                            color = IpkCardText.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Jadwal Hari Ini
            val schedules = d.list("today_schedules")
            InfoCard(
                "Jadwal Hari Ini",
                *schedules.map {
                    "${it.str("start_time")?.take(5)} - ${it.str("end_time")?.take(5)} • ${it.str("course_name")} (${it.str("room").orEmpty()})"
                }.ifEmpty { listOf("Tidak ada jadwal kuliah hari ini ✨") }.toTypedArray(),
                icon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )

            // Tugas & To-Do
            val nextTask = d.obj("nearest_task")
            InfoCard(
                "Tugas & Pendataan",
                "${d.str("open_tasks")} tugas belum selesai, ${d.str("open_todos")} To Do",
                nextTask?.let { "Terdekat: ${it.str("title")} (${localTime(it.str("deadline") ?: "")})" } ?: "Tidak ada deadline mendesak 👍",
                icon = {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )

            // Produktivitas 30 Hari
            d.obj("productivity")?.let { prod ->
                InfoCard(
                    "Produktivitas 30 Hari",
                    "Kategori: ${prod.str("category") ?: "-"}",
                    "Skor: ${prod.str("score") ?: "-"}",
                    icon = {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
            }
        }
    }
}
