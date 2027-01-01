package com.example.studivasapp.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

private val tabs = listOf("beranda" to ("🏠" to "Beranda"), "akademik" to ("🎓" to "Akademik"),
    "aktivitas" to ("✅" to "Aktivitas"), "profil" to ("👤" to "Profil"))
private val modules = listOf(semesterModule, skalaNilaiModule, mataKuliahModule, jadwalModule,
    tugasModule, todoModule, catatanModule)

@Composable
fun AppNav() {
    val loggedIn by Repo.loggedIn.collectAsState()
    if (!loggedIn) { AuthScreen(); return }
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    val go: (String) -> Unit = { nav.navigate(it) }
    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEach { (route, look) ->
                NavigationBarItem(selected = current == route,
                    onClick = { nav.navigate(route) { popUpTo("beranda"); launchSingleTop = true } },
                    icon = { Text(look.first) }, label = { Text(look.second) })
            }
        }
    }) { inner ->
        NavHost(nav, "beranda", Modifier.padding(inner).padding(horizontal = 16.dp)) {
            composable("beranda") { HomeScreen() }
            composable("akademik") { AkademikScreen(go) }
            composable("aktivitas") { AktivitasScreen(go) }
            composable("profil") { ProfilScreen(go) }
            composable("progress") { ProgressScreen() }
            composable("statistics") { StatisticsScreen() }
            composable("files") { FileScreen() }
            modules.forEach { m ->
                composable("${m.path}?key={key}&id={id}", arguments = listOf(
                    navArgument("key") { defaultValue = "" }, navArgument("id") { defaultValue = "" })) {
                    CrudScreen(m, it.arguments?.getString("key").orEmpty(), it.arguments?.getString("id").orEmpty(), go)
                }
            }
        }
    }
}