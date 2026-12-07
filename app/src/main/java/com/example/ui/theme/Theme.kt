package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GameDarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    secondary = TacticalBlue,
    tertiary = PlasmaGold,
    background = DeepNavyBg,
    surface = TacticalSurface,
    onBackground = LightText,
    onSurface = LightText,
    error = CrimsonAlert,
  )

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = GameDarkColorScheme, typography = Typography, content = content)
}
