package com.example.studivasapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studivasapp.core.crud.CrudScreen
import com.example.studivasapp.core.data.Repo
import com.example.studivasapp.feature.akademik.AkademikScreen
import com.example.studivasapp.feature.aktivitas.AktivitasScreen
import com.example.studivasapp.feature.auth.AuthScreen
import com.example.studivasapp.feature.beranda.HomeScreen
import com.example.studivasapp.feature.catatan.catatanModule
import com.example.studivasapp.feature.jadwal.jadwalModule
import com.example.studivasapp.feature.laporan.FileScreen
import com.example.studivasapp.feature.matakuliah.mataKuliahModule
import com.example.studivasapp.feature.profil.ProfilScreen
import com.example.studivasapp.feature.progres.ProgressScreen
import com.example.studivasapp.feature.semester.semesterModule
import com.example.studivasapp.feature.skalanilai.skalaNilaiModule
import com.example.studivasapp.feature.statistik.StatisticsScreen
import com.example.studivasapp.feature.todo.todoModule
import com.example.studivasapp.feature.tugas.tugasModule

private data class TabItem(val route: String, val icon: ImageVector, val label: String)

private val tabs = listOf(
    TabItem("beranda", Icons.Default.Home, "Beranda"),
    TabItem("akademik", Icons.Default.School, "Akademik"),
    TabItem("aktivitas", Icons.Default.CheckCircle, "Aktivitas"),
    TabItem("profil", Icons.Default.Person, "Profil")
)

private val modules = listOf(
    semesterModule, skalaNilaiModule, mataKuliahModule, jadwalModule,
    tugasModule, todoModule, catatanModule
)

@Composable
fun AppNav() {
    val loggedIn by Repo.loggedIn.collectAsState()
    if (!loggedIn) {
        AuthScreen()
        return
    }
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    val go: (String) -> Unit = { nav.navigate(it) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                tabs.forEach { tab ->
                    val selected = current == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo("beranda")
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = "beranda",
            modifier = Modifier
                .padding(inner)
                .padding(horizontal = 16.dp)
        ) {
            composable("beranda") { HomeScreen() }
            composable("akademik") { AkademikScreen(go) }
            composable("aktivitas") { AktivitasScreen(go) }
            composable("profil") { ProfilScreen(go) }
            composable("progress") { ProgressScreen() }
            composable("statistics") { StatisticsScreen() }
            composable("files") { FileScreen() }
            modules.forEach { m ->
                composable(
                    "${m.path}?key={key}&id={id}",
                    arguments = listOf(
                        navArgument("key") { defaultValue = "" },
                        navArgument("id") { defaultValue = "" }
                    )
                ) {
                    CrudScreen(m, it.arguments?.getString("key").orEmpty(), it.arguments?.getString("id").orEmpty(), go)
                }
            }
        }
    }
}
