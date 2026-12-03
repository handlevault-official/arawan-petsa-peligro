package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

data class SurvivalPalette(
  val safeColor: Color,
  val safeContainer: Color,
  val onSafeContainer: Color,
  val tightColor: Color,
  val tightContainer: Color,
  val onTightContainer: Color,
  val criticalColor: Color,
  val criticalContainer: Color,
  val onCriticalContainer: Color,
  val pageGradientTop: Color,
  val pageGradientBottom: Color,
  val greenGradientStart: Color,
  val greenGradientEnd: Color,
  val greenBorder: Color,
  val greenGlow: Color,
  val redAccent: Color,
  val redSoft: Color,
  val onRedSoft: Color,
  val kofiBg: Color,
  val kofiBorder: Color,
  val kofiAccent: Color,
)

private val LightSurvivalPalette = SurvivalPalette(
  safeColor = GreenPowerLight,
  safeContainer = GreenPowerSoftLight,
  onSafeContainer = GreenPowerOnPrimaryLight,
  tightColor = PesoGoldLight,
  tightContainer = PesoGoldSoftLight,
  onTightContainer = PesoGoldOnSoftLight,
  criticalColor = RedAccentLight,
  criticalContainer = RedSoftLight,
  onCriticalContainer = RedOnSoftLight,
  pageGradientTop = LightPageBgTop,
  pageGradientBottom = LightPageBgBottom,
  greenGradientStart = GreenPowerGradientStart,
  greenGradientEnd = GreenPowerGradientEnd,
  greenBorder = GreenPowerBorderLight,
  greenGlow = GreenGlowShadow,
  redAccent = RedAccentLight,
  redSoft = RedSoftLight,
  onRedSoft = RedOnSoftLight,
  kofiBg = KofiWarmBgLight,
  kofiBorder = KofiWarmBorderLight,
  kofiAccent = KofiAccentLight,
)

private val DarkSurvivalPalette = SurvivalPalette(
  safeColor = GreenPowerDark,
  safeContainer = GreenPowerSoftDark,
  onSafeContainer = GreenPowerOnPrimaryDark,
  tightColor = PesoGoldDark,
  tightContainer = PesoGoldSoftDark,
  onTightContainer = PesoGoldOnSoftDark,
  criticalColor = RedAccentDark,
  criticalContainer = RedSoftDark,
  onCriticalContainer = RedOnSoftDark,
  pageGradientTop = DarkPageBgTop,
  pageGradientBottom = DarkPageBgBottom,
  greenGradientStart = GreenPowerDark,
  greenGradientEnd = GreenPowerBorderDark,
  greenBorder = GreenPowerBorderDark,
  greenGlow = GreenGlowShadow,
  redAccent = RedAccentDark,
  redSoft = RedSoftDark,
  onRedSoft = RedOnSoftDark,
  kofiBg = KofiWarmBgDark,
  kofiBorder = KofiWarmBorderDark,
  kofiAccent = KofiAccentDark,
)

val LocalSurvivalPalette = staticCompositionLocalOf { LightSurvivalPalette }

private val DarkColorScheme = darkColorScheme(
  primary = GreenPowerDark,
  onPrimary = GreenPowerOnPrimaryDark,
  primaryContainer = GreenPowerSoftDark,
  onPrimaryContainer = GreenPowerDark,
  secondary = RedAccentDark,
  onSecondary = Color.White,
  secondaryContainer = RedSoftDark,
  onSecondaryContainer = RedOnSoftDark,
  tertiary = PesoGoldDark,
  onTertiary = PesoGoldOnSoftDark,
  tertiaryContainer = PesoGoldSoftDark,
  onTertiaryContainer = PesoGoldOnSoftDark,
  error = RedAccentDark,
  errorContainer = RedSoftDark,
  onErrorContainer = RedOnSoftDark,
  background = DarkPageBgTop,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutline,
)

private val LightColorScheme = lightColorScheme(
  primary = GreenPowerLight,
  onPrimary = GreenPowerOnPrimaryLight,
  primaryContainer = GreenPowerSoftLight,
  onPrimaryContainer = GreenPowerOnPrimaryLight,
  secondary = RedAccentLight,
  onSecondary = Color.White,
  secondaryContainer = RedSoftLight,
  onSecondaryContainer = RedOnSoftLight,
  tertiary = PesoGoldLight,
  onTertiary = Color.White,
  tertiaryContainer = PesoGoldSoftLight,
  onTertiaryContainer = PesoGoldOnSoftLight,
  error = RedAccentLight,
  errorContainer = RedSoftLight,
  onErrorContainer = RedOnSoftLight,
  background = LightPageBgTop,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = LightOutline,
)

private val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(99.dp),
  small = RoundedCornerShape(18.dp),
  medium = RoundedCornerShape(22.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ArawanBudgetTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val survivalPalette = if (darkTheme) DarkSurvivalPalette else LightSurvivalPalette

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
      }
    }
  }

  CompositionLocalProvider(LocalSurvivalPalette provides survivalPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
