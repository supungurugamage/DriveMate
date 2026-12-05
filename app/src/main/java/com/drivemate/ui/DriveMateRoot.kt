package com.drivemate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.drivemate.ui.screens.*
import com.drivemate.ui.theme.Black

@Composable
fun DriveMateRoot(vm: SettingsViewModel = viewModel()) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val current = s
    if (current == null) { Box(Modifier.fillMaxSize().background(Black)); return }

    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    NavHost(nav, startDestination = if (current.onboardingDone) "home" else "setup") {
        composable("setup") {
            SetupScreen(vm) { nav.navigate("home") { popUpTo("setup") { inclusive = true } } }
        }
        composable("home") { HomeScreen(vm) { nav.navigate("settings") } }
        composable("settings") { SettingsMenuScreen(back) { nav.navigate(it) } }
        composable("profile") { ProfileScreen(vm, back) }
        composable("greetings") { GreetingEditorScreen(vm, back) }
        composable("voice") { VoiceScreen(vm, back) }
        composable("automation") { AutomationScreen(vm, back) }
        composable("diagnostics") { DiagnosticsScreen(vm, back = back) }
    }
}
