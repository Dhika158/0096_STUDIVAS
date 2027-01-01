package com.example.studivasapp.feature.laporan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.core.data.errorText
import com.example.studivasapp.core.data.json
import com.example.studivasapp.core.ui.Picker
import com.example.studivasapp.core.ui.pretty
import kotlinx.coroutines.launch

@Composable
fun FileScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf("schedules") }
    var content by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var asJson by remember { mutableStateOf(false) }

    val saver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch {
            message = runCatching {
                val report = Repo.api.get("reports/$type")
                val text = if (asJson) report.toString() else pretty(report)
                context.contentResolver.openOutputStream(uri)!!.use { it.write(text.toByteArray()) }
                "Ekspor berhasil"
            }.getOrElse { "Ekspor gagal: ${errorText(it)}" }
        }
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            content = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            message = ""
        }.onFailure { message = "File tidak dapat dibaca" }
    }

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Laporan", style = MaterialTheme.typography.headlineMedium)
        Picker("Jenis", listOf("schedules" to "Jadwal", "tasks" to "Tugas", "todos" to "To Do List",
            "progress" to "Progres", "productivity" to "Produktivitas"), type) { type = it }
        Button({ asJson = false; saver.launch("studiva-$type.txt") }) { Text("Ekspor TXT") }
        Button({ asJson = true; saver.launch("studiva-$type.json") }) { Text("Ekspor JSON") }
        OutlinedButton({ opener.launch(arrayOf("*/*")) }) { Text("Baca file") }
        Text(message)
        Text(content)
    }
}