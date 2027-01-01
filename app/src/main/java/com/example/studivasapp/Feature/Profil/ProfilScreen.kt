package com.example.studivasapp.feature.profil

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.InfoCard
import com.example.studivasapp.core.ui.MenuItem
import com.example.studivasapp.core.ui.Page
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.viewmodel.InfoViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfilScreen(go: (String) -> Unit) {
    val vm = viewModel { InfoViewModel("profile") }
    val s by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.load() }
    Page("Profil") {
        Status(s)
        s.data?.asJsonObject?.let { InfoCard(it.str("full_name") ?: "-", it.str("email") ?: "-") }
        MenuItem("Ekspor / Baca File", "Simpan laporan TXT atau JSON") { go("files") }
        OutlinedButton({ scope.launch { Repo.logout() } }, Modifier.fillMaxWidth()) { Text("Logout") }
    }
}