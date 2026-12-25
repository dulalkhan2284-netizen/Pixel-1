package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = PurpleNeon,
  secondary = PinkNeon,
  tertiary = BlueNeon,
  background = BgDark,
  surface = CardBg,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onTertiary = Color.White,
  onBackground = Color.White,
  onSurface = Color.White,
  surfaceVariant = SurfaceLight,
  onSurfaceVariant = TextSecondary
)

// PixEasy promotes a premium dark mode, but we fall back nicely.
@Composable
fun PixEasyTheme(
  darkTheme: Boolean = true, // Force dark theme by default for PixEasy premium finish
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else DarkColorScheme // Always look futuristic

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
