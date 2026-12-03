package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BudgetUiState
import com.example.model.DateHelper
import com.example.model.ExpenseCategory
import com.example.model.PaisaPisoEntry
import com.example.model.PesoFormatter
import com.example.ui.theme.LocalSurvivalPalette

@Composable
fun PaisaPisoJarHistoryCard(
  state: BudgetUiState,
  onToggleRoundUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalSurvivalPalette.current
  var showAllHistory by remember { mutableStateOf(false) }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("paisa_piso_jar_history_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = handleVaultCardBorder(),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = palette.redSoft,
            shape = PillShape,
          ) {
            Icon(
              imageVector = Icons.Filled.Savings,
              contentDescription = null,
              tint = palette.redAccent,
              modifier = Modifier
                .padding(8.dp)
                .size(20.dp),
            )
          }
          Column {
            Text(
              text = "Paisa-Piso Jar History",
              style = MaterialTheme.typography.titleLarge,
              color = palette.redAccent,
            )
            Text(
              text = "Loose change saved separately from general spends",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
          color = palette.redSoft,
          shape = PillShape,
          modifier = Modifier.testTag("paisa_piso_card_total"),
        ) {
          Text(
            text = PesoFormatter.formatExactIfNeeded(state.paisaPisoJar),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = palette.onRedSoft,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      // Jar Summary Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            brush = Brush.horizontalGradient(
              colors = listOf(
                palette.safeContainer.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              )
            ),
            shape = MaterialTheme.shapes.medium,
          )
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        JarStatBlock(
          label = "CHANGE SAVED",
          value = PesoFormatter.formatExactIfNeeded(state.paisaPisoJar),
          valueColor = palette.safeColor,
        )
        JarStatBlock(
          label = "ROUND-UPS",
          value = "${state.paisaPisoHistory.size}",
          valueColor = MaterialTheme.colorScheme.onSurface,
        )
        JarStatBlock(
          label = if (state.paisaPisoHistory.isNotEmpty()) "AVG / TXN" else "RULE",
          value = if (state.paisaPisoHistory.isNotEmpty()) {
            PesoFormatter.formatExactIfNeeded(state.averageRoundUpDeposit)
          } else if (state.roundUpEnabled) {
            "₱${state.roundUpIncrement}"
          } else {
            "Off"
          },
          valueColor = if (state.roundUpEnabled || state.paisaPisoHistory.isNotEmpty()) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

      if (state.paisaPisoHistory.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Savings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = if (state.paisaPisoJar > 0.0) {
                "You have ${PesoFormatter.formatExactIfNeeded(state.paisaPisoJar)} saved in your jar. New round-up deposits will appear here separately from regular gastos."
              } else {
                "Wala pang round-up barya saved yet. Enable Paisa-Piso Round-Up Savings to track exact loose change collected from every purchase."
              },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (!state.roundUpEnabled) {
            PowerGreenPillButton(
              onClick = onToggleRoundUp,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("jar_enable_roundup_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Savings,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Turn On Round-Up Savings (Nearest ₱${state.roundUpIncrement})",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      } else {
        val visibleItems = if (showAllHistory) {
          state.paisaPisoHistory
        } else {
          state.paisaPisoHistory.take(6)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Recent Round-Up Deposits (${state.paisaPisoHistory.size})",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.paisaPisoHistory.size > 6) {
              TextButton(
                onClick = { showAllHistory = !showAllHistory },
                modifier = Modifier.testTag("paisa_piso_toggle_all_button"),
              ) {
                Text(if (showAllHistory) "Show Recent" else "Show All")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = if (showAllHistory) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }

          visibleItems.forEach { entry ->
            PaisaPisoHistoryRow(entry = entry)
          }
        }
      }
    }
  }
}

@Composable
private fun JarStatBlock(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = valueColor,
    )
  }
}

@Composable
private fun PaisaPisoHistoryRow(entry: PaisaPisoEntry) {
  val palette = LocalSurvivalPalette.current
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    shape = MaterialTheme.shapes.small,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("paisa_piso_row_${entry.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = palette.safeContainer,
        shape = CircleShape,
      ) {
        Icon(
          imageVector = jarCategoryIcon(entry.category),
          contentDescription = entry.category.label,
          tint = palette.onSafeContainer,
          modifier = Modifier
            .padding(7.dp)
            .size(16.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (entry.note.isNotBlank()) {
            "${entry.category.label} • ${entry.note}"
          } else {
            "${entry.category.label} Round-Up"
          },
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${PesoFormatter.formatExactIfNeeded(entry.expenseAmount)} → ${PesoFormatter.formatExactIfNeeded(entry.roundedToAmount)} (₱${entry.increment}) • ${DateHelper.formatTime(entry.timestampMillis)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        color = palette.safeContainer,
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = "+${PesoFormatter.formatExactIfNeeded(entry.roundUpSaved)}",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = palette.onSafeContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

private fun jarCategoryIcon(category: ExpenseCategory) = when (category) {
  ExpenseCategory.PAGKAIN -> Icons.Filled.Restaurant
  ExpenseCategory.PAMASAHE_LOAD -> Icons.Filled.DirectionsTransit
  ExpenseCategory.BILLS -> Icons.Filled.ReceiptLong
  ExpenseCategory.IBA_PA -> Icons.Filled.Category
}
