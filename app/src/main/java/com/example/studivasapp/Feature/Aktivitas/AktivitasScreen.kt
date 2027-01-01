package com.example.studivasapp.feature.aktivitas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.studivasapp.core.ui.MenuItem
import com.example.studivasapp.core.ui.Page

@Composable
fun AktivitasScreen(go: (String) -> Unit) = Page("Aktivitas") {
    MenuItem("Tugas Kuliah", "Terhubung ke mata kuliah") { go("tasks") }
    MenuItem("To Do List", "Bebas atau terhubung ke mata kuliah") { go("todos") }
    MenuItem("Catatan", "Materi tiap mata kuliah") { go("notes") }
    MenuItem("Statistik", "Produktivitas dari Tugas dan To Do") { go("statistics") }
}