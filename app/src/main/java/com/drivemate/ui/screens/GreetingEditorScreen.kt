package com.drivemate.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivemate.greeting.GreetingDefaults
import com.drivemate.greeting.GreetingEngine
import com.drivemate.greeting.GreetingSlot
import com.drivemate.ui.*
import com.drivemate.ui.theme.TextMuted

/** Exactly three editors: Morning, Afternoon, Evening. */
@Composable
fun GreetingEditorScreen(vm: SettingsViewModel, back: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cur = s ?: return
    ScreenScaffold("Greetings", back) {
        Text(
            "Variables: {name} {vehicle} {time} {date}. Times use 24-hour HH:mm. " +
                "Any time not covered by a range (by default 00:00-04:59) uses the Morning greeting.",
            color = TextMuted
        )
        cur.slots.forEach { slot ->
            SlotEditor(slot,
                onChange = { t -> vm.updateSlot(slot.type, t) },
                onReset = { vm.updateSlot(slot.type) { GreetingDefaults.slot(slot.type) } })
        }
    }
}

@Composable
private fun SlotEditor(slot: GreetingSlot, onChange: ((GreetingSlot) -> GreetingSlot) -> Unit, onReset: () -> Unit) {
    var resetKey by remember { mutableIntStateOf(0) }
    var start by remember(resetKey) { mutableStateOf(GreetingEngine.formatTime(slot.startMinute)) }
    var end by remember(resetKey) { mutableStateOf(GreetingEngine.formatTime(slot.endMinute)) }
    var msg by remember(resetKey) { mutableStateOf(slot.message) }
    val startErr = if (GreetingEngine.parseTime(start) == null) "Use HH:mm, e.g. 05:00" else null
    val endErr = if (GreetingEngine.parseTime(end) == null) "Use HH:mm, e.g. 11:59" else null

    DmCard {
        DmSwitchRow(slot.type.title, "Enabled", slot.enabled) { v -> onChange { it.copy(enabled = v) } }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DmField("From", start, { start = it; GreetingEngine.parseTime(it)?.let { m -> onChange { s -> s.copy(startMinute = m) } } }, Modifier.weight(1f), startErr)
            DmField("To (inclusive)", end, { end = it; GreetingEngine.parseTime(it)?.let { m -> onChange { s -> s.copy(endMinute = m) } } }, Modifier.weight(1f), endErr)
        }
        DmField("Message", msg, { msg = it; onChange { s -> s.copy(message = it) } }, singleLine = false)
        DmButton("Reset to default", { onReset(); resetKey++ }, primary = false)
    }
}
