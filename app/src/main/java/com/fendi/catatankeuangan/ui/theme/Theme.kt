package com.fendi.catatankeuangan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IncomeGreen = Color(0xFF1E8E5A)
val ExpenseRed = Color(0xFFC6423A)

private val Light = lightColorScheme(
    primary = Color(0xFF1B6E4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFE8DC),
    onPrimaryContainer = Color(0xFF00210F),
    secondary = Color(0xFF4D6357),
    background = Color(0xFFF7F9F7),
    surface = Color(0xFFF7F9F7),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF8FD6B4),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1B6E4F),
    onPrimaryContainer = Color(0xFFCFE8DC),
)

/** Palet kategori untuk diagram lingkaran. */
val ChartColors = listOf(
    Color(0xFF1B6E4F), Color(0xFFE0A526), Color(0xFF3F7CC4), Color(0xFFC6423A),
    Color(0xFF8A5CB8), Color(0xFF2BA3A3), Color(0xFFD9733A), Color(0xFF6B7B3A),
    Color(0xFFB8527F), Color(0xFF7A8794),
)

@Composable
fun CatatanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
