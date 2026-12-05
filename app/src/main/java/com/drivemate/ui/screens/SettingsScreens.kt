package com.drivemate.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivemate.ui.*
import com.drivemate.ui.theme.Burgundy
import com.drivemate.ui.theme.TextMuted
import com.drivemate.ui.theme.TextPrimary

@Composable
fun SettingsMenuScreen(back: () -> Unit, go: (String) -> Unit) {
    ScreenScaffold("Settings", back) {
        listOf(
            "profile" to "Profile  -  name, vehicle, language",
            "greetings" to "Greetings  -  messages and schedule",
            "voice" to "Voice  -  speaker, speed, pitch",
            "automation" to "Automation  -  when to greet",
            "diagnostics" to "Diagnostics  -  events, logs"
        ).forEach { (route, label) ->
            DmButton(label, { go(route) }, Modifier.fillMaxWidth().heightIn(min = 72.dp), primary = false)
        }
    }
}

@Composable
fun ProfileScreen(vm: SettingsViewModel, back: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cur = s ?: return
    var name by remember { mutableStateOf(cur.personName) }
    var vehicle by remember { mutableStateOf(cur.vehicleName) }
    ScreenScaffold("Profile", back) {
        DmCard {
            DmField("Your name", name, { name = it; vm.update { s -> s.copy(personName = it) } })
            DmField("Vehicle name", vehicle, { vehicle = it; vm.update { s -> s.copy(vehicleName = it) } })
            Text("Language", color = TextMuted)
            LanguageChips(cur.languageTag) { tag -> vm.update { it.copy(languageTag = tag, voiceName = "") } }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationScreen(vm: SettingsViewModel, back: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cur = s ?: return
    val ctx = LocalContext.current
    ScreenScaffold("Automation", back) {
        DmCard {
            DmSwitchRow("Automatic greeting", "Master switch", cur.autoGreeting) { v -> vm.update { it.copy(autoGreeting = v) } }
            DmSwitchRow("Greet after full reboot", "Uses the boot-completed broadcast", cur.greetOnBoot) { v -> vm.update { it.copy(greetOnBoot = v) } }
            DmSwitchRow("Greet after waking from sleep", "Screen-on / unlock while DriveMate's process is alive", cur.greetOnWake) { v -> vm.update { it.copy(greetOnWake = v) } }
            DmSwitchRow("Open dashboard after boot", "Android or the head unit may block this; a tap-to-open notification is posted as a fallback", cur.openDashboardOnBoot) { v -> vm.update { it.copy(openDashboardOnBoot = v) } }
        }
        DmCard {
            Text("Wake greeting cooldown", style = MaterialTheme.typography.titleMedium)
            Text("Ignore repeated wake events within this time (prevents double greetings).", color = TextMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(1, 3, 5, 10, 15, 30).forEach { m ->
                    FilterChip(
                        selected = cur.wakeCooldownMinutes == m, onClick = { vm.update { it.copy(wakeCooldownMinutes = m) } },
                        label = { Text("$m min", style = MaterialTheme.typography.bodyLarge) }, modifier = Modifier.heightIn(min = 48.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Burgundy, selectedLabelColor = TextPrimary)
                    )
                }
            }
        }
        DmCard {
            Text("Reliability tip", style = MaterialTheme.typography.titleMedium)
            Text("Some head units kill background apps or block boot broadcasts. Allow DriveMate to auto-start / ignore battery optimisation in the unit's own settings if it has them.", color = TextMuted)
            DmButton("Open battery optimisation settings", {
                try { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
            }, Modifier.fillMaxWidth(), primary = false)
        }
    }
}
