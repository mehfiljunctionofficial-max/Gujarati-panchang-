package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
  primary = SaffronPrimary,
  onPrimary = Color.White,
  primaryContainer = SurfaceWarm,
  onPrimaryContainer = SaffronDark,
  secondary = GoldAccent,
  onSecondary = Color(0xFF3E2723),
  secondaryContainer = Color(0xFFFFECB3),
  onSecondaryContainer = Color(0xFF5D4037),
  tertiary = MaroonRoyal,
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFFFCDD2),
  onTertiaryContainer = Color(0xFF4A0000),
  background = CreamBackground,
  onBackground = Color(0xFF211A14),
  surface = CardSurfaceLight,
  onSurface = Color(0xFF211A14),
  surfaceVariant = SurfaceWarm,
  onSurfaceVariant = Color(0xFF5D4037),
  outline = Color(0xFFD7CCC8),
  outlineVariant = Color(0xFFEFEBE9)
)

private val DarkColorScheme = darkColorScheme(
  primary = SaffronPrimaryDark,
  onPrimary = Color(0xFF3E1200),
  primaryContainer = DarkSurfaceVariant,
  onPrimaryContainer = SaffronLight,
  secondary = GoldAccentDark,
  onSecondary = Color(0xFF3E2723),
  secondaryContainer = Color(0xFF4A3810),
  onSecondaryContainer = Color(0xFFFFECB3),
  tertiary = Color(0xFFFF8A80),
  onTertiary = Color(0xFF4A0000),
  tertiaryContainer = Color(0xFF5C1B1B),
  onTertiaryContainer = Color(0xFFFFCDD2),
  background = DarkBackground,
  onBackground = CreamTextDark,
  surface = DarkSurface,
  onSurface = CreamTextDark,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFD7CCC8),
  outline = Color(0xFF5D4037),
  outlineVariant = Color(0xFF3E2723)
)

@Composable
fun GujaratiPanchangTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        window.statusBarColor = colorScheme.primary.toArgb()
        window.navigationBarColor = colorScheme.surface.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
