package com.example.studivasapp.feature.akademik

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.studivasapp.core.ui.MenuItem
import com.example.studivasapp.core.ui.Page

@Composable
fun AkademikScreen(go: (String) -> Unit) = Page("Akademik") {
    MenuItem("Semester", "Semester > Mata Kuliah") { go("semesters") }
    MenuItem("Mata Kuliah", "Punya Jadwal, Tugas, Catatan, To Do") { go("courses") }
    MenuItem("Skala Nilai", "Bobot untuk menghitung IPS dan IPK") { go("grade-scales") }
    MenuItem("Jadwal", "Jadwal tiap mata kuliah") { go("schedules") }
    MenuItem("Progres Akademik", "IPS tiap semester dan IPK") { go("progress") }
}