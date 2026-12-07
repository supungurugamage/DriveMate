package com.drivemate.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drivemate.ui.*
import com.drivemate.ui.theme.TextMuted

@Composable
fun SetupScreen(vm: SettingsViewModel, onDone: () -> Unit) {
    val initial = remember { vm.settings.value ?: com.drivemate.data.AppSettings() }
    var name by remember { mutableStateOf(initial.personName) }
    var vehicle by remember { mutableStateOf(initial.vehicleName) }
    var lang by remember { mutableStateOf(initial.languageTag) }
    var female by remember { mutableStateOf(initial.preferFemale) }
    var auto by remember { mutableStateOf(initial.autoGreeting) }

    fun finish() {
        vm.update {
            it.copy(
                onboardingDone = true, personName = name.trim().ifEmpty { it.personName },
                vehicleName = vehicle.trim().ifEmpty { it.vehicleName },
                languageTag = lang, preferFemale = female, autoGreeting = auto
            )
        }
        onDone()
    }

    // Notification permission is only used for the "tap to open" fallback after boot; setup works if denied.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish() }

    ScreenScaffold("Welcome to DriveMate", onBack = null) {
        Text("Let's set up your personal greeting.", style = MaterialTheme.typography.headlineMedium)
        DmCard {
            DmField("Your name", name, { name = it })
            DmField("Vehicle name", vehicle, { vehicle = it })
            Text("Language", color = TextMuted)
            LanguageChips(lang) { lang = it }
        }
        DmCard {
            DmSwitchRow("Prefer a female voice", "Used when the installed speech engine offers one", female) { female = it }
            DmSwitchRow("Automatic greeting", "Greet me when the car player starts or wakes", auto) { auto = it }
        }
        DmButton("Finish setup", { if (android.os.Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS) else finish() }, Modifier.fillMaxWidth())
        Text("Everything can be changed later in Settings.", color = TextMuted, modifier = Modifier.padding(top = 4.dp))
    }
}
