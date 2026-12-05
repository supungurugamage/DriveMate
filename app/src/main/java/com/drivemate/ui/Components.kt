package com.drivemate.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.drivemate.ui.theme.*

@Composable
fun ScreenScaffold(title: String, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Black, Charcoal)))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                DmButton("Back", onBack, primary = false, modifier = Modifier.padding(end = 16.dp))
            }
            Text(title.uppercase(), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            content()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun DmCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Surface2),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content) }
}

@Composable
fun DmButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = true, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Burgundy else Surface2,
            contentColor = TextPrimary
        ),
        border = if (primary) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun DmSwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Burgundy, checkedThumbColor = TextPrimary)
        )
    }
}

@Composable
fun DmField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, error: String? = null, singleLine: Boolean = true) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) },
        isError = error != null, supportingText = { if (error != null) Text(error) },
        singleLine = singleLine, modifier = modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge, shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BurgundyLight, focusedLabelColor = BurgundyLight, cursorColor = BurgundyLight)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LanguageChips(selectedTag: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("en-US" to "English", "si-LK" to "Sinhala (සිංහල)").forEach { (tag, label) ->
            FilterChip(
                selected = selectedTag == tag, onClick = { onSelect(tag) }, label = { Text(label, style = MaterialTheme.typography.bodyLarge) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Burgundy, selectedLabelColor = TextPrimary)
            )
        }
    }
}

@Composable
fun StatusLine(label: String, value: String) {
    Column {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
