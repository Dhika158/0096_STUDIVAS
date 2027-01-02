package com.example.studivasapp.core.crud

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.Input
import com.example.studivasapp.core.ui.Picker
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.localTime
import com.example.studivasapp.core.ui.pickDate
import com.example.studivasapp.core.viewmodel.UiState
import com.google.gson.JsonObject

fun optionsOf(f: Field, s: UiState): List<Pair<String, String>> = f.ref?.let { r ->
    s.refs[r].orEmpty().map { it.str("id")!! to (it.str("course_name") ?: it.str("name") ?: "-") }
} ?: f.options

@Composable
fun CrudScreen(m: Module, parentKey: String = "", parentId: String = "", open: (String) -> Unit) {
    val context = LocalContext.current
    val vm = viewModel { CrudViewModel(m) }
    val s by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<JsonObject?>(null) }
    var deleting by remember { mutableStateOf<String?>(null) }
    val filters = remember { mutableStateMapOf<String, String>().apply { if (parentKey.isNotEmpty()) put(parentKey, parentId) } }
    LaunchedEffect(Unit) { vm.load() }
    val rows = s.data?.asJsonArray?.map { it.asJsonObject }.orEmpty()
        .filter { row -> filters.all { (k, v) -> v.isEmpty() || row.str(k) == v } }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(m.title, style = MaterialTheme.typography.headlineMedium)
        m.fields.firstOrNull { it.key == parentKey }?.let { f ->
            val parent = optionsOf(f, s).firstOrNull { it.first == parentId }?.second ?: "-"
            Text("${f.label}: $parent", color = MaterialTheme.colorScheme.primary)
        }
        if (parentKey == "grade_scale_id") Text("Mata kuliah yang memakai nilai ini")
        Input("Cari", query) { query = it; vm.load(it) }
        m.fields.filter { it.filter && it.key != parentKey }.forEach { f ->
            if (f.kind == Kind.DATE) Row {
                OutlinedButton({ pickDate(context) { filters[f.key] = it } }) {
                    Text("Filter ${f.label}: ${filters[f.key].orEmpty().ifEmpty { "Semua" }}")
                }
                TextButton({ filters[f.key] = "" }) { Text("Reset") }
            }
            else Picker("Filter ${f.label}", listOf("" to "Semua") + optionsOf(f, s), filters[f.key] ?: "") { filters[f.key] = it }
        }
        if (parentKey != "grade_scale_id") Button({
            editing = JsonObject().apply { if (parentKey.isNotEmpty()) addProperty(parentKey, parentId) }
        }, Modifier.fillMaxWidth()) { Text("+ Tambah") }
        Status(s)
        if (rows.isEmpty() && !s.loading) Text("Belum ada data")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rows) { row ->
                Card(Modifier.fillMaxWidth().clickable { editing = row }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(row.str(m.titleKey) ?: "-", style = MaterialTheme.typography.titleMedium)
                        m.fields.filter { it.key != m.titleKey }.forEach { f ->
                            val raw = row.str(f.key) ?: return@forEach
                            val shown = optionsOf(f, s).firstOrNull { it.first == raw }?.second ?: localTime(raw)
                            Text("${f.label}: $shown")
                        }
                        row.str("deadline_label")?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                        m.children.chunked(2).forEach { pair ->
                            Row {
                                pair.forEach { link ->
                                    TextButton({ open("${link.path}?key=${link.foreignKey}&id=${row.str("id")}") }) {
                                        Text("${link.label} >")
                                    }
                                }
                            }
                        }
                        TextButton({ deleting = row.str("id") }) { Text("Hapus") }
                    }
                }
            }
        }
    }

    editing?.let { row -> FormDialog(m, row, s, { editing = null }) { body ->
        vm.save(row.str("id"), body) { editing = null }
    } }
    deleting?.let { id ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Hapus data ini?") },
            text = { Text("Data yang terhubung dengannya bisa ikut terhapus.") },
            confirmButton = { TextButton({ vm.delete(id); deleting = null }) { Text("Hapus") } },
            dismissButton = { TextButton({ deleting = null }) { Text("Batal") } })
    }
}