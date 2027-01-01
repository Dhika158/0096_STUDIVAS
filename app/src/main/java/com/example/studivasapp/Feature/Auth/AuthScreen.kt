package com.example.studivasapp.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studivasapp.core.ui.Input
import com.example.studivasapp.core.ui.Status

@Composable
fun AuthScreen(vm: AuthViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    var register by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf<String?>(null) }
    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("STUDIVA", style = MaterialTheme.typography.headlineLarge)
        Text(if (register) "Buat akun baru" else "Masuk ke akun Anda")
        if (register) Input("Nama lengkap", name) { name = it }
        Input("Email", email) { email = it }
        Input("Kata sandi", pass, true) { pass = it }
        if (register) Input("Konfirmasi kata sandi", confirm, true) { confirm = it }
        problem?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Status(s)
        Button({
            problem = when {
                register && name.isBlank() -> "Nama wajib diisi"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
                pass.isEmpty() -> "Kata sandi wajib diisi"
                register && pass.length < 8 -> "Kata sandi minimal 8 karakter"
                register && pass != confirm -> "Konfirmasi kata sandi tidak sama"
                else -> null
            }
            if (problem == null) vm.submit(register, name, email.trim(), pass, confirm)
        }, Modifier.fillMaxWidth(), enabled = !s.loading) { Text(if (register) "Daftar" else "Masuk") }
        TextButton({ register = !register; problem = null }) { Text(if (register) "Sudah punya akun" else "Buat akun") }
    }
}