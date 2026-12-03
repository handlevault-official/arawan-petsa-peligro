package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.BudgetUiState
import com.example.model.PesoFormatter
import com.example.ui.theme.LocalSurvivalPalette
import kotlin.math.max

@Composable
fun PetsaDePeligroCalculatorCard(
  state: BudgetUiState,
  onDailySpendInputChange: (String) -> Unit,
  onSelectPreset: (Double) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalSurvivalPalette.current
  val projection = state.sevenDayDeclineProjection()
  val startCash = projection.firstOrNull()?.second ?: 0.0
  val day7Balance = projection.lastOrNull()?.second ?: 0.0
  val totalDecline = state.sevenDayTotalDecline()
  val zeroDay = state.dayCashHitsZero()
  val isDepleted = day7Balance <= 0.0

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = handleVaultCardBorder(),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = palette.redSoft,
            shape = PillShape,
          ) {
            Icon(
              imageVector = Icons.Filled.Calculate,
              contentDescription = null,
              tint = palette.redAccent,
              modifier = Modifier
                .padding(8.dp)
                .size(20.dp),
            )
          }
          Column {
            Text(
              text = "Petsa De Peligro Calculator",
              style = MaterialTheme.typography.titleLarge,
              color = palette.redAccent,
            )
            Text(
              text = "7-day cash decline simulator at current pace",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      OutlinedTextField(
        value = state.calculatorDailySpendText,
        onValueChange = onDailySpendInputChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("calculator_daily_spend_input"),
        label = { Text("Current Daily Expenses (₱/day)") },
        prefix = { Text("₱ ") },
        placeholder = { Text("350") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = MaterialTheme.shapes.small,
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (state.expenses.isNotEmpty()) {
          AssistChip(
            onClick = { onSelectPreset(state.observedDailySpendRate) },
            shape = PillShape,
            label = { Text("Use My Avg (${PesoFormatter.format(state.observedDailySpendRate)})") },
          )
        }
        listOf(200.0 to "₱200/d", 350.0 to "₱350/d", 500.0 to "₱500/d", 750.0 to "₱750/d").forEach { (amt, label) ->
          AssistChip(
            onClick = { onSelectPreset(amt) },
            shape = PillShape,
            label = { Text(label) },
            modifier = Modifier.testTag("calc_preset_${amt.toInt()}"),
          )
        }
      }

      // 7-Day Summary Banner
      Surface(
        color = if (isDepleted) palette.criticalContainer else palette.safeContainer.copy(alpha = 0.7f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("calculator_result_banner"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = if (zeroDay != null) {
              "🚨 Cash hits ₱0 on Day $zeroDay!"
            } else {
              "7-Day Projected Balance: ${PesoFormatter.format(day7Balance)}"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDepleted) palette.onCriticalContainer else palette.onSafeContainer,
          )
          Text(
            text = "Starting from ${PesoFormatter.format(startCash)}, spending ${PesoFormatter.format(state.calculatorDailySpend)}/day reduces your cash by -${PesoFormatter.format(totalDecline)} over 7 days (net: ${PesoFormatter.formatSigned(day7Balance)}).",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDepleted) palette.onCriticalContainer else palette.onSafeContainer,
          )
        }
      }

      // 7-Day Cash Decline Chart
      val lineColor = if (isDepleted) palette.criticalColor else palette.safeColor
      val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      val maxVal = max(startCash, 500.0).toFloat()

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(120.dp)
          .testTag("calculator_decline_chart")
      ) {
        val padH = 14.dp.toPx()
        val padV = 12.dp.toPx()
        val chartW = size.width - padH * 2
        val chartH = size.height - padV * 2

        drawLine(
          color = gridColor,
          start = Offset(padH, padV + chartH),
          end = Offset(padH + chartW, padV + chartH),
          strokeWidth = 1.5.dp.toPx(),
        )
        drawLine(
          color = gridColor,
          start = Offset(padH, padV + chartH / 2f),
          end = Offset(padH + chartW, padV + chartH / 2f),
          strokeWidth = 1.dp.toPx(),
        )

        val stepX = chartW / 7f
        val pts = projection.map { (day, bal) ->
          val x = padH + stepX * day
          val y = padV + chartH * (1f - (bal.coerceAtLeast(0.0).toFloat() / maxVal).coerceIn(0f, 1f))
          Offset(x, y)
        }

        val linePath = Path().apply {
          moveTo(pts.first().x, pts.first().y)
          for (i in 1 until pts.size) {
            lineTo(pts[i].x, pts[i].y)
          }
        }
        val fillPath = Path().apply {
          addPath(linePath)
          lineTo(pts.last().x, padV + chartH)
          lineTo(pts.first().x, padV + chartH)
          close()
        }
        drawPath(
          path = fillPath,
          brush = Brush.verticalGradient(
            colors = listOf(lineColor.copy(alpha = 0.25f), lineColor.copy(alpha = 0.02f)),
            startY = padV,
            endY = padV + chartH,
          ),
        )
        drawPath(
          path = linePath,
          color = lineColor,
          style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )
        pts.forEach { pt ->
          drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = pt)
        }
      }

      // Day 1 - Day 7 Compact Grid Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        projection.drop(1).forEach { (day, bal) ->
          val depletedDay = bal <= 0.0
          Surface(
            color = if (depletedDay) palette.criticalContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "D$day",
                style = MaterialTheme.typography.labelSmall,
                color = if (depletedDay) palette.onCriticalContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = if (bal <= 0.0) "₱0" else PesoFormatter.format(bal),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (depletedDay) palette.onCriticalContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
