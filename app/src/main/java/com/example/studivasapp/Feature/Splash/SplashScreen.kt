package com.example.studivasapp.feature.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(done: () -> Unit) {
    LaunchedEffect(Unit) { delay(1500); done() }
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Text("STUDIVA", style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary)
        Text("Personal Academic Management System")
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator()
    }
}