package com.drivemate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Black = Color(0xFF0B0B0D)
val Charcoal = Color(0xFF17171B)
val Surface2 = Color(0xFF222228)
val Burgundy = Color(0xFF8C1C3A)
val BurgundyLight = Color(0xFFB3294D)
val TextPrimary = Color(0xFFEDEDED)
val TextMuted = Color(0xFF9A9AA3)
val Ok = Color(0xFF4CAF7A)
val Warn = Color(0xFFE0A030)

private val Scheme = darkColorScheme(
    primary = BurgundyLight, onPrimary = Color.White,
    primaryContainer = Burgundy, onPrimaryContainer = Color.White,
    background = Black, onBackground = TextPrimary,
    surface = Charcoal, onSurface = TextPrimary,
    surfaceVariant = Surface2, onSurfaceVariant = TextMuted,
    outline = Color(0xFF3A3A44), error = Color(0xFFFF6B6B)
)

private val Serif = FontFamily.SansSerif
private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Thin, fontSize = 88.sp, letterSpacing = 2.sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Light, fontSize = 30.sp, letterSpacing = 0.5.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 24.sp, letterSpacing = 1.sp),
    titleMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 18.sp),
    bodyLarge = TextStyle(fontFamily = Serif, fontSize = 20.sp, lineHeight = 28.sp),
    bodyMedium = TextStyle(fontFamily = Serif, fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 18.sp, letterSpacing = 0.8.sp)
)

/** Always dark: this is a car dashboard. */
@Composable
fun DriveMateTheme(content: @Composable () -> Unit) {
    @Suppress("UNUSED_VARIABLE") val ignored = isSystemInDarkTheme()
    MaterialTheme(colorScheme = Scheme, typography = AppTypography, content = content)
}
