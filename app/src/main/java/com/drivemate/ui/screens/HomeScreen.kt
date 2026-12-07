package com.drivemate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivemate.data.AppSettings
import com.drivemate.data.DiagState
import com.drivemate.greeting.GreetingEngine
import com.drivemate.ui.*
import com.drivemate.ui.theme.*
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(vm: SettingsViewModel, onSettings: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val d by vm.diag.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val settings = s ?: return

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Black, Charcoal))).safeDrawingPadding().padding(24.dp)
    ) {
        if (maxWidth > maxHeight) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                LeftPanel(settings, Modifier.weight(1.25f).fillMaxHeight())
                RightPanel(settings, d, busy, vm::testVoice, onSettings, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                LeftPanel(settings, Modifier.fillMaxWidth())
                RightPanel(settings, d, busy, vm::testVoice, onSettings, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun LeftPanel(s: AppSettings, modifier: Modifier) {
    val now by produceState(LocalDateTime.now()) { while (true) { value = LocalDateTime.now(); delay(1000) } }
    Column(modifier, verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("DRIVEMATE", style = MaterialTheme.typography.titleLarge, color = BurgundyLight)
            Text(now.format(DateTimeFormatter.ofPattern("HH:mm")), style = MaterialTheme.typography.displayLarge)
            Text(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")), style = MaterialTheme.typography.headlineMedium, color = TextMuted)
        }
        val greeting = GreetingEngine.build(s.slots, s.personName, s.vehicleName, now, ignoreEnabled = true)
        DmCard(Modifier.padding(top = 16.dp)) {
            Text(greeting?.slot?.type?.title?.uppercase() ?: "", style = MaterialTheme.typography.labelMedium, color = BurgundyLight)
            Text(greeting?.text ?: "", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun RightPanel(s: AppSettings, d: DiagState, busy: Boolean, onTest: () -> Unit, onSettings: () -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DmCard {
            StatusLine("Vehicle", s.vehicleName)
            StatusLine("Voice assistant", d.ttsStatus)
            StatusLine("Auto greeting", if (s.autoGreeting) "ON" else "OFF")
            StatusLine("Last greeting", formatWall(d.lastGreetingWall))
        }
        Spacer(Modifier.weight(1f))
        DmButton(if (busy) "Speaking..." else "Test Voice", onTest, Modifier.fillMaxWidth().heightIn(min = 72.dp), enabled = !busy)
        DmButton("Settings", onSettings, Modifier.fillMaxWidth().heightIn(min = 72.dp), primary = false)
    }
}

internal fun formatWall(ms: Long): String =
    if (ms <= 0) "Never" else
        LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm:ss"))
