package pl.testowanie.daneosobowe.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E4A8C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E3FA),
    onPrimaryContainer = Color(0xFF0B1F3F),
    secondary = Color(0xFF4F5D75),
    secondaryContainer = Color(0xFFE3E7EF),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFF9DEDC),
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFF7F8FC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9C7FF),
    onPrimary = Color(0xFF0B2F63),
    primaryContainer = Color(0xFF1E4A8C),
    onPrimaryContainer = Color(0xFFD7E3FA),
    secondaryContainer = Color(0xFF3A4558),
)

@Composable
fun DaneOsoboweTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
