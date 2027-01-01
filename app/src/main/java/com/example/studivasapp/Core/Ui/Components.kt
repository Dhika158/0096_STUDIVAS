package com.example.studivasapp.core.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studivasapp.core.viewmodel.UiState
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun Status(s: UiState) {
    if (s.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
    s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
fun Input(label: String, value: String, secret: Boolean = false, onChange: (String) -> Unit) =
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), label = { Text(label) },
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None)

@Composable
fun Picker(label: String, options: List<Pair<String, String>>, value: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, Modifier.fillMaxWidth()) {
            Text("$label: ${options.firstOrNull { it.first == value }?.second ?: "pilih"}")
        }
        DropdownMenu(open, { open = false }) {
            options.forEach { (v, t) -> DropdownMenuItem({ Text(t) }, { onPick(v); open = false }) }
        }
    }
}

@Composable
fun InfoCard(title: String, vararg lines: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            lines.forEach { Text(it) }
        }
    }
}

@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

fun JsonObject.obj(key: String) = get(key)?.takeIf { it.isJsonObject }?.asJsonObject

fun JsonObject.list(key: String) = getAsJsonArray(key)?.map { it.asJsonObject }.orEmpty()

fun pretty(e: JsonElement, indent: String = ""): String = when {
    e.isJsonArray -> e.asJsonArray.joinToString("\n\n") { pretty(it, indent) }.ifEmpty { "$indent-" }
    e.isJsonObject -> e.asJsonObject.entrySet()
        .filterNot { it.key == "id" || it.key.endsWith("_id") }
        .joinToString("\n") { (k, v) ->
            val label = indent + k.replace('_', ' ')
            if (v.isJsonPrimitive) "$label: ${v.asString}" else if (v.isJsonNull) "$label: -"
            else "$label:\n${pretty(v, "$indent  ")}"
        }
    e.isJsonNull -> "$indent-"
    else -> indent + e.asString
}

// Waktu dari server (UTC) ditampilkan dalam WIB
fun localTime(value: String): String = if (!value.endsWith("Z")) value else runCatching {
    val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    val output = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = TimeZone.getTimeZone("Asia/Jakarta") }
    output.format(input.parse(value)!!)
}.getOrDefault(value)

fun pickDate(context: Context, done: (String) -> Unit) {
    val c = Calendar.getInstance()
    DatePickerDialog(context, { _, y, m, d -> done("%04d-%02d-%02d".format(Locale.US, y, m + 1, d)) },
        c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
}

fun pickTime(context: Context, done: (String) -> Unit) =
    TimePickerDialog(context, { _, h, m -> done("%02d:%02d".format(Locale.US, h, m)) }, 8, 0, true).show()