package com.example.studivasapp.core.crud

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.studivasapp.core.data.str
import com.example.studivasapp.core.ui.Input
import com.example.studivasapp.core.ui.Picker
import com.example.studivasapp.core.ui.Status
import com.example.studivasapp.core.ui.localTime
import com.example.studivasapp.core.ui.pickDate
import com.example.studivasapp.core.ui.pickTime
import com.example.studivasapp.core.viewmodel.UiState
import com.google.gson.JsonNull
import com.google.gson.JsonObject

fun validate(m: Module, v: Map<String, String>): String? {
    m.fields.forEach { f ->
        val value = v[f.key]?.trim().orEmpty()
        if (f.required && value.isEmpty()) return "${f.label} wajib diisi"
        if (f.kind == Kind.NUMBER && value.isNotEmpty() && (value.toDoubleOrNull() ?: -1.0) < 0) return "${f.label} harus angka positif"
    }
    fun bad(a: String, b: String, strict: Boolean): Boolean {
        val x = v[a].orEmpty().take(10); val y = v[b].orEmpty().take(10)
        return x.isNotEmpty() && y.isNotEmpty() && if (strict) y.take(5) <= x.take(5) else y < x
    }
    if (bad("start_time", "end_time", true)) return "Jam selesai harus setelah jam mulai"
    if (bad("start_date", "end_date", false)) return "Tanggal selesai tidak boleh sebelum mulai"
    return null
}

@Composable
fun FormDialog(m: Module, row: JsonObject, s: UiState, close: () -> Unit, save: (JsonObject) -> Unit) {
    val context = LocalContext.current
    var problem by remember { mutableStateOf<String?>(null) }
    val values = remember(row) {
        mutableStateMapOf<String, String>().apply { m.fields.forEach { f -> row.str(f.key)?.let { put(f.key, localTime(it)) } } }
    }
    AlertDialog(onDismissRequest = close,
        title = { Text(m.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                problem?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Status(s)
                m.fields.forEach { f ->
                    val value = values[f.key].orEmpty()
                    val label = if (f.required) "${f.label} *" else f.label
                    val set = { v: String -> values[f.key] = v }
                    when {
                        f.ref != null || f.options.isNotEmpty() -> Picker(label, optionsOf(f, s), value, set)
                        f.kind == Kind.DATE || f.kind == Kind.TIME || f.kind == Kind.DATETIME ->
                            OutlinedButton({
                                when (f.kind) {
                                    Kind.DATE -> pickDate(context, set)
                                    Kind.TIME -> pickTime(context, set)
                                    else -> pickDate(context) { d -> pickTime(context) { t -> set("$d $t") } }
                                }
                            }, Modifier.fillMaxWidth()) { Text("$label: ${value.ifEmpty { "pilih" }}") }
                        else -> Input(label, value, onChange = set)
                    }
                }
            }
        },
        confirmButton = {
            TextButton({
                problem = validate(m, values)
                if (problem == null) {
                    val body = JsonObject()
                    m.fields.forEach { f ->
                        val v = values[f.key]?.trim()
                        if (!v.isNullOrEmpty()) body.addProperty(f.key, v)
                        else if (row.str(f.key) != null) body.add(f.key, JsonNull.INSTANCE)
                    }
                    save(body)
                }
            }, enabled = !s.loading) { Text("Simpan") }
        },
        dismissButton = { TextButton(close) { Text("Batal") } })
}