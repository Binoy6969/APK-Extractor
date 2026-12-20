package com.apkextractor.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

fun parseAccent(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    Color(android.graphics.Color.parseColor("#0063B3"))
}

/** Text/icon colour that stays readable on a solid [color] background (brand bars, dots, check marks). */
fun contrastOnColor(color: Color): Color =
    if (color.luminance() > 0.2f) Color(0xFF10131A) else Color.White

/** Accent tuned for use as text/icon colour on dark surfaces: dark accents are lifted towards white. */
private fun readableOnDark(accent: Color): Color {
    val lum = accent.luminance()
    val amount = when {
        lum < 0.15f -> 0.45f
        lum < 0.30f -> 0.24f
        else -> 0.10f
    }
    return lerp(accent, Color.White, amount)
}

/** Accent tuned for use as text/icon colour on light surfaces: bright accents are darkened for contrast. */
private fun readableOnLight(accent: Color): Color {
    val lum = accent.luminance()
    return when {
        lum > 0.50f -> lerp(accent, Color.Black, 0.62f)
        lum > 0.30f -> lerp(accent, Color.Black, 0.45f)
        else -> lerp(accent, Color.Black, 0.18f)
    }
}

private fun darkScheme(accent: Color) = darkColorScheme(
    primary = readableOnDark(accent),
    onPrimary = contrastOnColor(readableOnDark(accent)),
    primaryContainer = lerp(Color(0xFF1B222D), accent, 0.46f),
    onPrimaryContainer = lerp(Color.White, accent, 0.12f),
    secondary = lerp(readableOnDark(accent), Color.White, 0.14f),
    onSecondary = contrastOnColor(lerp(readableOnDark(accent), Color.White, 0.14f)),
    secondaryContainer = lerp(Color(0xFF1B222D), accent, 0.32f),
    onSecondaryContainer = Color(0xFFE6ECF5),
    background = Color(0xFF0E1218),
    onBackground = Color(0xFFE6EAF2),
    surface = Color(0xFF141A22),
    onSurface = Color(0xFFE6EAF2),
    surfaceVariant = Color(0xFF1C2531),
    onSurfaceVariant = Color(0xFF9FAEBF),
    surfaceContainerLowest = Color(0xFF0B0F14),
    surfaceContainerLow = Color(0xFF121821),
    surfaceContainer = Color(0xFF18202A),
    surfaceContainerHigh = Color(0xFF1D2733),
    surfaceContainerHighest = Color(0xFF232E3C),
    outline = Color(0xFF3D4A5C),
    outlineVariant = Color(0xFF2A3442)
)

private fun lightScheme(accent: Color) = lightColorScheme(
    primary = readableOnLight(accent),
    onPrimary = contrastOnColor(readableOnLight(accent)),
    primaryContainer = lerp(Color.White, accent, 0.18f),
    onPrimaryContainer = lerp(readableOnLight(accent), Color.Black, 0.35f),
    secondary = readableOnLight(accent),
    onSecondary = contrastOnColor(readableOnLight(accent)),
    secondaryContainer = lerp(Color.White, accent, 0.12f),
    onSecondaryContainer = lerp(readableOnLight(accent), Color.Black, 0.3f),
    background = Color(0xFFF5F7FB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFEDF1F7),
    onSurfaceVariant = Color(0xFF5B6779),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Color(0xFFF2F5FA),
    surfaceContainerHigh = Color(0xFFECF0F6),
    surfaceContainerHighest = Color(0xFFE4E9F1),
    outline = Color(0xFFC9D2DF),
    outlineVariant = Color(0xFFDDE4ED)
)

@Composable
fun ExtractorTheme(
    accentHex: String,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val accent = parseAccent(accentHex)
    MaterialTheme(
        colorScheme = if (darkTheme) darkScheme(accent) else lightScheme(accent),
        content = content
    )
}
