package com.drivemate.ui.screens

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivemate.ui.*
import com.drivemate.ui.theme.*

@Composable
fun VoiceScreen(vm: SettingsViewModel, back: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val voices by vm.voices.collectAsStateWithLifecycle()
    val loading by vm.voicesLoading.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val cur = s ?: return
    val ctx = LocalContext.current

    LaunchedEffect(cur.languageTag) { vm.loadVoices(cur.languageTag) }
    var rate by remember { mutableFloatStateOf(cur.speechRate) }
    var pitch by remember { mutableFloatStateOf(cur.pitch) }

    ScreenScaffold("Voice", back) {
        DmCard {
            Text("Language", style = MaterialTheme.typography.titleMedium)
            LanguageChips(cur.languageTag) { tag -> vm.update { it.copy(languageTag = tag, voiceName = "") } }
            DmSwitchRow("Prefer female voice", "Best effort: Android does not report voice gender, so pick manually below if needed", cur.preferFemale) { v -> vm.update { it.copy(preferFemale = v) } }
        }
        DmCard {
            Text("Speech speed: ${"%.2f".format(rate)}x", style = MaterialTheme.typography.titleMedium)
            Slider(rate, { rate = it }, valueRange = 0.5f..2.0f, onValueChangeFinished = { vm.update { it.copy(speechRate = rate) } },
                colors = SliderDefaults.colors(thumbColor = BurgundyLight, activeTrackColor = Burgundy))
            Text("Pitch: ${"%.2f".format(pitch)}", style = MaterialTheme.typography.titleMedium)
            Slider(pitch, { pitch = it }, valueRange = 0.5f..2.0f, onValueChangeFinished = { vm.update { it.copy(pitch = pitch) } },
                colors = SliderDefaults.colors(thumbColor = BurgundyLight, activeTrackColor = Burgundy))
            DmButton(if (busy) "Speaking..." else "Test Voice", { vm.testVoice() }, Modifier.fillMaxWidth(), enabled = !busy)
        }
        DmCard {
            Text("Installed voices", style = MaterialTheme.typography.titleMedium)
            VoiceRow("Automatic (recommended)", "", cur.voiceName.isEmpty()) { vm.update { it.copy(voiceName = "") } }
            when {
                loading -> Text("Loading voices...", color = TextMuted)
                voices.isEmpty() -> Text("No voices found for this language. Install voice data below.", color = Warn)
                else -> voices.take(40).forEach { v ->
                    VoiceRow(v.name, "${v.locale}${if (v.offline) "" else "  (needs internet)"}${if (v.looksFemale) "  (female)" else ""}", cur.voiceName == v.name) {
                        vm.update { it.copy(voiceName = v.name) }
                    }
                }
            }
        }
        DmCard {
            Text("Missing a language (e.g. Sinhala)?", style = MaterialTheme.typography.titleMedium)
            Text("Voice data comes from the speech engine installed on the car player, not from DriveMate.", color = TextMuted)
            DmButton("Install / check voice data", {
                try { ctx.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
            }, Modifier.fillMaxWidth(), primary = false)
            DmButton("Open text-to-speech settings", {
                try { ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { }
            }, Modifier.fillMaxWidth(), primary = false)
        }
    }
}

@Composable
private fun VoiceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = onClick), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        RadioButton(selected, onClick, colors = RadioButtonDefaults.colors(selectedColor = BurgundyLight))
        Column(Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
    }
}
