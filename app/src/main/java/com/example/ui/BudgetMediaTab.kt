package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.theme.ParliamentEmerald
import com.example.ui.theme.SovereignSaffron
import kotlin.math.roundToInt

@Composable
fun BudgetMediaTab(
  state: SimulationState,
  onUpdateCentralBudget: (defence: Long, infra: Long, education: Long, health: Long, stateTransfers: Long) -> Unit,
  onUpdateStateBudget: (welfare: Long, infra: Long, salaries: Long) -> Unit,
  onResolveCrisis: (crisisId: String, optionId: String) -> Unit,
  onHoldPressConference: (String) -> Unit,
) {
  var defence by remember(state.centralBudget) { mutableStateOf(state.centralBudget.defenceSpendCrores.toFloat()) }
  var infra by remember(state.centralBudget) { mutableStateOf(state.centralBudget.infrastructureSpendCrores.toFloat()) }
  var education by remember(state.centralBudget) { mutableStateOf(state.centralBudget.educationSpendCrores.toFloat()) }
  var health by remember(state.centralBudget) { mutableStateOf(state.centralBudget.healthcareSpendCrores.toFloat()) }
  var transfers by remember(state.centralBudget) { mutableStateOf(state.centralBudget.stateTransfersCrores.toFloat()) }

  var stateWelfare by remember(state.stateBudget) { mutableStateOf(state.stateBudget.welfareSchemesCrores.toFloat()) }
  var stateInfra by remember(state.stateBudget) { mutableStateOf(state.stateBudget.infrastructureCrores.toFloat()) }
  var stateSalaries by remember(state.stateBudget) { mutableStateOf(state.stateBudget.salariesPensionsCrores.toFloat()) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Active Political Crises
    item {
      Text("Political Crises & Constitutional Challenges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }

    val openCrises = state.activeCrises.filter { !it.resolved }
    if (openCrises.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ParliamentEmerald.copy(alpha = 0.12f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Verified, contentDescription = null, tint = ParliamentEmerald)
            Text("No unresolved crises on your desk. Governance stability is steady.", style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    } else {
      items(openCrises, key = { it.id }) { crisis ->
        Card(
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.error) {
                Text(
                  "${crisis.severity.name} • ${crisis.category}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onError,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              if (crisis.affectedStateCode != null) {
                Text("State: ${crisis.affectedStateCode}", style = MaterialTheme.typography.labelSmall)
              }
            }
            Text(crisis.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(crisis.summary, style = MaterialTheme.typography.bodySmall)
            crisis.options.forEach { opt ->
              OutlinedButton(
                onClick = { onResolveCrisis(crisis.id, opt.id) },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("crisis_option_${opt.id}"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                  Text(opt.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                  Text(
                    "${opt.constitutionalNote} (Approval ${if (opt.approvalDelta >= 0) "+" else ""}${opt.approvalDelta}% • ₹${opt.costCrores} Cr)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Union Finance Ministry Budget
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val cb = state.centralBudget
          Text("Union Budget & Finance Ministry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            "Tax Receipts: ₹${cb.totalRevenueCrores / 1000}K Cr (Income ₹${cb.incomeTaxCrores / 1000}K • Corp ₹${cb.corporateTaxCrores / 1000}K • GST ₹${cb.gstRevenueCrores / 1000}K • Customs ₹${cb.customsDutiesCrores / 1000}K)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            "Fiscal Deficit: ${((cb.fiscalDeficitPctGdp * 100).roundToInt() / 100.0)}% of GDP • Borrowing: ₹${cb.borrowingCrores / 1000}K Cr",
            style = MaterialTheme.typography.labelLarge,
            color = if (cb.fiscalDeficitPctGdp > 5.5) MaterialTheme.colorScheme.error else SovereignSaffron,
          )

          BudgetSliderRow("Defence", defence, 300000f..1000000f) { defence = it }
          BudgetSliderRow("Infrastructure Capex", infra, 500000f..1800000f) { infra = it }
          BudgetSliderRow("Education", education, 60000f..350000f) { education = it }
          BudgetSliderRow("Healthcare", health, 50000f..300000f) { health = it }
          BudgetSliderRow("State Transfers & Grants", transfers, 800000f..2000000f) { transfers = it }

          Button(
            onClick = {
              onUpdateCentralBudget(
                defence.toLong(),
                infra.toLong(),
                education.toLong(),
                health.toLong(),
                transfers.toLong(),
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("present_central_budget_button"),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("Present Revised Union Demands for Grants")
          }
        }
      }
    }

    // Home State Budget
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val sb = state.stateBudget
          Text("${state.homeState.name} State Budget", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            "State GST ₹${sb.stateGstShareCrores} Cr • Own Tax ₹${sb.stateOwnTaxesCrores} Cr • Central Transfers ₹${sb.centralTransfersCrores} Cr • Grants ₹${sb.grantsReceivedCrores} Cr",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            "State Fiscal Deficit: ${((sb.fiscalDeficitPctGsdp * 100).roundToInt() / 100.0)}% of GSDP",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )

          BudgetSliderRow("Welfare Schemes", stateWelfare, 5000f..180000f) { stateWelfare = it }
          BudgetSliderRow("State Infrastructure", stateInfra, 5000f..180000f) { stateInfra = it }
          BudgetSliderRow("Salaries & Pensions", stateSalaries, 8000f..220000f) { stateSalaries = it }

          OutlinedButton(
            onClick = {
              onUpdateStateBudget(stateWelfare.toLong(), stateInfra.toLong(), stateSalaries.toLong())
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("Pass State Appropriation Allocation")
          }
        }
      }
    }

    // Media & Public Opinion Feed
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Media, Press & Opinion Polls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TextButton(onClick = { onHoldPressConference("Economic Growth & Constitutional Reforms") }) {
          Text("Press Briefing")
        }
      }
    }

    items(state.mediaHeadlines, key = { it.id }) { item ->
      Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${item.outlet} • ${item.channelType.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text("${item.sentimentTag} • ${item.dateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Text(item.headline, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun BudgetSliderRow(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
      Text("₹${value.toLong()} Cr", style = MaterialTheme.typography.labelMedium)
    }
    Slider(value = value, onValueChange = onValueChange, valueRange = range)
  }
}
