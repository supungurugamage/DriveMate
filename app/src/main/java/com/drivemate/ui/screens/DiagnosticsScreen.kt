package com.drivemate.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.drivemate.ui.*
import com.drivemate.ui.theme.TextMuted

@Composable
fun DiagnosticsScreen(vm: SettingsViewModel, dvm: DiagnosticsViewModel = viewModel(), back: () -> Unit) {
    val d by vm.diag.collectAsStateWithLifecycle()
    val log by dvm.log.collectAsStateWithLifecycle()
    val msg by dvm.exportMessage.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri -> uri?.let(dvm::export) }

    LaunchedEffect(d) { dvm.refresh() } // refresh log whenever any diagnostic value changes

    ScreenScaffold("Diagnostics", back) {
        DmCard {
            StatusLine("Last boot event", formatWall(d.lastBootWall))
            StatusLine("Last wake event", formatWall(d.lastWakeWall))
            StatusLine("Last greeting playback", formatWall(d.lastGreetingWall))
            StatusLine("TTS initialisation", d.ttsStatus)
            StatusLine("Audio focus", d.audioStatus)
            StatusLine("Last detected startup event", d.lastEvent)
            StatusLine("Duplicate prevention", d.duplicateStatus)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DmButton(if (busy) "Speaking..." else "Test Voice", { vm.testVoice() }, Modifier.weight(1f), enabled = !busy)
            DmButton("Export log", { export.launch("drivemate-log.txt") }, Modifier.weight(1f), primary = false)
            DmButton("Clear log", { dvm.clear() }, Modifier.weight(1f), primary = false)
        }
        msg?.let { Text(it, color = TextMuted) }
        DmCard {
            Text("Event log (newest last)", style = MaterialTheme.typography.titleMedium)
            Text(
                log.lines().filter { it.isNotBlank() }.takeLast(60).joinToString("\n").ifEmpty { "(empty)" },
                fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TextMuted
            )
        }
    }
}
