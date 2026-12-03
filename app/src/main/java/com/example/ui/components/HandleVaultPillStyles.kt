package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSurvivalPalette

val PillShape = RoundedCornerShape(99.dp)

/**
 * Primary green-power pill button matching HandleVault's gradient, border, and green glow shadow.
 */
@Composable
fun PowerGreenPillButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val palette = LocalSurvivalPalette.current
  val bgBrush = if (enabled) {
    Brush.verticalGradient(listOf(palette.greenGradientStart, palette.greenGradientEnd))
  } else {
    Brush.verticalGradient(
      listOf(
        MaterialTheme.colorScheme.surfaceVariant,
        MaterialTheme.colorScheme.surfaceVariant,
      )
    )
  }
  val contentColor = if (enabled) {
    MaterialTheme.colorScheme.onPrimary
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }

  Box(
    modifier = modifier
      .defaultMinSize(minHeight = 48.dp)
      .then(
        if (enabled) {
          Modifier.shadow(
            elevation = 8.dp,
            shape = PillShape,
            ambientColor = palette.greenGlow,
            spotColor = palette.greenGlow,
          )
        } else {
          Modifier
        }
      )
      .clip(PillShape)
      .background(bgBrush, PillShape)
      .border(
        width = 1.5.dp,
        color = if (enabled) palette.greenBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
        shape = PillShape,
      )
      .clickable(enabled = enabled, onClick = onClick)
      .alpha(if (enabled) 1f else 0.7f)
      .padding(horizontal = 18.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
      Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
      )
    }
  }
}

@Composable
fun handleVaultCardBorder(accentColor: Color? = null): BorderStroke {
  return BorderStroke(1.5.dp, accentColor ?: MaterialTheme.colorScheme.outline)
}
