package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = TurqPrimary,
    secondary = TurqSecondary,
    tertiary = TurqTertiary,
    background = TurqBackground,
    surface = TurqSurface,
    surfaceVariant = TurqSurfaceVariant,
    onPrimary = TurqOnPrimary,
    onSecondary = TurqOnSecondary,
    onBackground = TurqOnBackground,
    onSurface = TurqOnSurface,
    outline = TurqOutline
  )

private val LightColorScheme =
  darkColorScheme( // Map light to dark color scheme as well to ensure it stays a robust Dark Theme!
    primary = TurqPrimary,
    secondary = TurqSecondary,
    tertiary = TurqTertiary,
    background = TurqBackground,
    surface = TurqSurface,
    surfaceVariant = TurqSurfaceVariant,
    onPrimary = TurqOnPrimary,
    onSecondary = TurqOnSecondary,
    onBackground = TurqOnBackground,
    onSurface = TurqOnSurface,
    outline = TurqOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme by default
  dynamicColor: Boolean = false, // Disable dynamic colors to keep turquoise accents
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme


  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
