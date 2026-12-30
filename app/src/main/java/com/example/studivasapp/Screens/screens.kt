package com.example.studivasapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.google.gson.*
import kotlinx.coroutines.launch

@Composable
fun AppNav() {
    val loggedIn by Repo.loggedIn.collectAsState()
    if (!loggedIn) { AuthScreen(); return }
    val nav = rememberNavController()
    NavHost(nav, "home", Modifier.safeDrawingPadding().padding(16.dp)) {
        composable("home") { HomeScreen { nav.navigate(it) } }
        modules.forEach { m -> composable(m.path) { CrudScreen(m) } }
        composable("progress") { InfoScreen("progress", "Progres Akademik") }
        composable("statistics") { InfoScreen("statistics", "Statistik 30 Hari") }
        composable("profile") { InfoScreen("profile", "Profil") }
        composable("files") { FileScreen() }
    }
}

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
fun AuthScreen(vm: AuthViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("STUDIVA", style = MaterialTheme.typography.headlineLarge)
        if (register) Input("Nama lengkap", name) { name = it }
        Input("Email", email) { email = it }
        Input("Kata sandi", pass, true) { pass = it }
        if (register) Input("Konfirmasi kata sandi", confirm, true) { confirm = it }
        Status(s)
        Button({ vm.submit(register, name, email.trim(), pass, confirm) }, Modifier.fillMaxWidth(), enabled = !s.loading) {
            Text(if (register) "Daftar" else "Masuk")
        }
        TextButton({ register = !register }) { Text(if (register) "Sudah punya akun" else "Buat akun") }
    }
}

// Tampilkan JSON sebagai teks yang mudah dibaca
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

@Composable
fun HomeScreen(go: (String) -> Unit) {
    val vm = viewModel { InfoViewModel("dashboard") }
    val s by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.load() }
    val menu = modules.map { it.path to it.title } + listOf("progress" to "Progres Akademik",
        "statistics" to "Statistik Produktivitas", "files" to "Ekspor / Baca File", "profile" to "Profil")
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
        Status(s)
        s.data?.let { Card(Modifier.fillMaxWidth()) { Text(pretty(it), Modifier.padding(12.dp)) } }
        menu.forEach { (route, title) -> Button({ go(route) }, Modifier.fillMaxWidth()) { Text(title) } }
        OutlinedButton({ scope.launch { Repo.logout() } }, Modifier.fillMaxWidth()) { Text("Logout") }
    }
}

@Composable
fun InfoScreen(path: String, title: String) {
    val vm = viewModel { InfoViewModel(path) }
    val s by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Status(s)
        s.data?.let { Text(pretty(it)) }
    }
}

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
fun CrudScreen(m: Module) {
    val vm = viewModel { CrudViewModel(m) }
    val s by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<JsonObject?>(null) } // kosong = data baru
    var deleting by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.load() }
    val items = s.data?.asJsonArray?.map { it.asJsonObject }.orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(m.title, style = MaterialTheme.typography.headlineMedium)
        Input("Cari", query) { query = it; vm.load(it) }
        Button({ editing = JsonObject() }) { Text("Tambah") }
        Status(s)
        if (items.isEmpty() && !s.loading) Text("Belum ada data")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { item ->
                Card(Modifier.fillMaxWidth().clickable { editing = item }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.str(m.titleKey) ?: "-", style = MaterialTheme.typography.titleMedium)
                        m.fields.filter { it.key != m.titleKey }.forEach { f ->
                            val raw = item.str(f.key) ?: return@forEach
                            val shown = f.ref?.let { r -> s.refs[r]?.firstOrNull { it.str("id") == raw }
                                ?.let { it.str("course_name") ?: it.str("name") } }
                                ?: f.options.firstOrNull { it.first == raw }?.second ?: raw
                            Text("${f.label.substringBefore(" (")}: $shown")
                        }
                        item.str("deadline_label")?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                        TextButton({ deleting = item.str("id") }) { Text("Hapus") }
                    }
                }
            }
        }
    }

    editing?.let { item -> FormDialog(m, item, s, { editing = null }) { body ->
        vm.save(item.str("id"), body) { editing = null }
    } }
    deleting?.let { id ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Hapus data ini?") },
            confirmButton = { TextButton({ vm.delete(id); deleting = null }) { Text("Hapus") } },
            dismissButton = { TextButton({ deleting = null }) { Text("Batal") } })
    }
}

@Composable
fun FormDialog(m: Module, item: JsonObject, s: UiState, close: () -> Unit, save: (JsonObject) -> Unit) {
    val values = remember(item) {
        mutableStateMapOf<String, String>().apply { m.fields.forEach { f -> item.str(f.key)?.let { put(f.key, it) } } }
    }
    AlertDialog(onDismissRequest = close,
        title = { Text(m.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Status(s)
                m.fields.forEach { f ->
                    val options = f.ref?.let { r -> s.refs[r].orEmpty().map {
                        it.str("id")!! to (it.str("course_name") ?: it.str("name") ?: "-") } } ?: f.options
                    val value = values[f.key].orEmpty()
                    if (f.ref != null || f.options.isNotEmpty()) Picker(f.label, options, value) { values[f.key] = it }
                    else Input(f.label, value) { values[f.key] = it }
                }
            }
        },
        confirmButton = {
            TextButton({
                val body = JsonObject()
                m.fields.forEach { f ->
                    val v = values[f.key]?.trim()
                    if (!v.isNullOrEmpty()) body.addProperty(f.key, v)
                    else if (item.str(f.key) != null) body.add(f.key, JsonNull.INSTANCE)
                }
                save(body)
            }, enabled = !s.loading) { Text("Simpan") }
        },
        dismissButton = { TextButton(close) { Text("Batal") } })
}
