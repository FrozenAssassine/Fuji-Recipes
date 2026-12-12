package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = FujiDarkPrimary,
    onPrimary = Color.White,
    secondary = FujiCreamSecondary,
    tertiary = FujiCreamTertiary,
    background = FujiDarkBackground,
    surface = FujiDarkSurface,
    surfaceVariant = FujiDarkSurfaceVariant,
    onBackground = FujiDarkTextPrimary,
    onSurface = FujiDarkTextPrimary,
    onSurfaceVariant = FujiDarkTextSecondary,
    outline = Color(0xFF423D38)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = FujiCreamPrimary,
    onPrimary = Color.White,
    secondary = FujiCreamSecondary,
    tertiary = FujiCreamTertiary,
    background = FujiCreamBackground,
    surface = FujiCreamSurface,
    surfaceVariant = FujiCreamSurfaceVariant,
    onBackground = FujiCreamTextPrimary,
    onSurface = FujiCreamTextPrimary,
    onSurfaceVariant = FujiCreamTextSecondary,
    outline = FujiCreamBorder
  )

@Composable
fun FujiRecipesTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
