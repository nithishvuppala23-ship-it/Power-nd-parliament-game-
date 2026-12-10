package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.theme.BrassEmblemGold
import com.example.ui.theme.ParliamentEmerald
import com.example.ui.theme.SovereignSaffron
import kotlin.math.roundToInt

@Composable
fun DashboardTab(
  state: SimulationState,
  onAdvanceTurn: () -> Unit,
  onToggleFocus: (GovernanceFocus) -> Unit,
  onDeliverAddress: (String) -> Unit,
  onHoldPressConference: (String) -> Unit,
  onCallConfidenceVote: (Boolean) -> Unit,
  onNavigateTab: (GameTab) -> Unit,
  onOpenPartyManagement: () -> Unit,
  onSaveNow: () -> Unit,
  isSaving: Boolean,
) {
  var showPressDialog by remember { mutableStateOf(false) }
  var pressTopic by remember { mutableStateOf("Infrastructure, Jobs & Fiscal Stability") }

  if (showPressDialog) {
    AlertDialog(
      onDismissRequest = { showPressDialog = false },
      title = { Text("Convene National Press Conference") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Answer tough questions from Parliamentary correspondents on your chosen policy topic:", style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(
            value = pressTopic,
            onValueChange = { pressTopic = it },
            label = { Text("Briefing Topic") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          onHoldPressConference(pressTopic.ifBlank { "Governance" })
          showPressDialog = false
        }) { Text("Go Live") }
      },
      dismissButton = {
        TextButton(onClick = { showPressDialog = false }) { Text("Cancel") }
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Constitutional Identity & Turn Control Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                  modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(state.playerParty.colorHex)),
                )
                Text(
                  text = "${state.playerParty.name} (${state.playerParty.abbr})",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = state.playerCareer.leaderName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${state.playerCareer.office.title} • ${state.playerCareer.constituencyName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.End,
              ) {
                Text("TURN ${state.turnNumber}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(state.formattedDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.AutoMirrored.Filled.EventNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Column {
                Text(state.activeSession.label, style = MaterialTheme.typography.labelLarge)
                Text(state.activeSession.constitutionalNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }

          // Role / Government Focus Switcher
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = state.governanceFocus == GovernanceFocus.CENTRAL,
              onClick = { onToggleFocus(GovernanceFocus.CENTRAL) },
              label = { Text("Central Govt (New Delhi)") },
              leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp)) },
              modifier = Modifier.weight(1f),
            )
            FilterChip(
              selected = state.governanceFocus == GovernanceFocus.STATE,
              onClick = { onToggleFocus(GovernanceFocus.STATE) },
              label = { Text("${state.homeState.code} State Govt") },
              leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp)) },
              modifier = Modifier.weight(1f),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
              onClick = onAdvanceTurn,
              modifier = Modifier
                .weight(1.4f)
                .height(48.dp)
                .testTag("next_turn_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.FastForward, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Advance Month")
            }
            OutlinedButton(
              onClick = onSaveNow,
              enabled = !isSaving,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("save_cloud_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              if (isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              } else {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save")
              }
            }
          }
        }
      }
    }

    // Parliamentary Strength & Approval Metrics
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricKpiCard(
          title = "Lok Sabha",
          value = "${state.coalitionLokSabhaSeats}/543",
          subtitle = if (state.coalitionLokSabhaSeats >= 272) "Majority Secured (≥272)" else "Need ${272 - state.coalitionLokSabhaSeats} more",
          accentColor = if (state.coalitionLokSabhaSeats >= 272) ParliamentEmerald else SovereignSaffron,
          modifier = Modifier.weight(1f),
        )
        MetricKpiCard(
          title = "Rajya Sabha",
          value = "${state.coalitionRajyaSabhaSeats}/245",
          subtitle = "Majority Mark: 123",
          accentColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricKpiCard(
          title = "Public Approval",
          value = "${state.publicApprovalPct.roundToInt()}%",
          subtitle = "Coalition Stability ${state.coalitionStabilityPct.roundToInt()}%",
          accentColor = if (state.publicApprovalPct >= 50.0) ParliamentEmerald else MaterialTheme.colorScheme.error,
          modifier = Modifier.weight(1f),
        )
        MetricKpiCard(
          title = "${state.homeState.code} Assembly",
          value = "${state.homeState.rulingSeats}/${state.homeState.assemblySeats}",
          subtitle = "CM: ${state.homeState.cmName}",
          accentColor = BrassEmblemGold,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Internal Party Command & Factionalism Card
    item {
      val pm = state.partyManagement
      val criticalRebels = pm.rebelliousMembers.count {
        it.rebellionRisk == RebellionRisk.CRITICAL || it.rebellionRisk == RebellionRisk.OPEN_DEFIANCE
      }
      val challenge = pm.activeChallenge
      val hasChallenge = challenge != null && !challenge.resolved
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
          width = if (hasChallenge) 1.5.dp else 1.dp,
          color = if (hasChallenge) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        ),
        colors = CardDefaults.cardColors(
          containerColor = if (hasChallenge) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
          } else {
            MaterialTheme.colorScheme.surface
          },
        ),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Internal Party & Factionalism",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (hasChallenge) {
                  "ALERT: ${challenge.title} (${challenge.turnsRemaining} turns)"
                } else {
                  "Ideology: ${pm.activeIdeologicalLine.label} • ${pm.whipStrictness.label}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (hasChallenge) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            FilledTonalButton(
              onClick = onOpenPartyManagement,
              modifier = Modifier
                .height(48.dp)
                .testTag("dashboard_open_party_button"),
            ) {
              Text("Party HQ")
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatPill("Party Unity", "${pm.partyUnityPct.roundToInt()}%")
            StatPill("Cohesion", "${pm.ideologicalCohesionPct.roundToInt()}%")
            StatPill("Authority", "${pm.highCommandAuthorityPct.roundToInt()}%")
            StatPill("Dissenters", "$criticalRebels critical")
          }
        }
      }
    }

    // Macro Economy & Fiscal Health
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Macroeconomic & Fiscal Pulse", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onNavigateTab(GameTab.BUDGET_MEDIA) }) {
              Text("Open Treasury")
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatPill("National GDP", "₹${((state.centralBudget.nationalGdpLakhCrores * 10).roundToInt() / 10.0)}L Cr")
            StatPill("GDP Growth", "${state.centralBudget.gdpGrowthPct}%")
            StatPill("Inflation", "${state.centralBudget.inflationPct}%")
            StatPill("Jobs Unemp.", "${state.centralBudget.unemploymentPct}%")
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatPill("${state.homeState.code} GSDP", "₹${state.homeState.gdpLakhCrores}L Cr")
            StatPill("Union Deficit", "${((state.centralBudget.fiscalDeficitPctGdp * 100).roundToInt() / 100.0)}%")
            StatPill("Public Debt", "${state.centralBudget.publicDebtPctGdp}% GDP")
          }
        }
      }
    }

    // Pending Governance Queues & Constitutional Actions
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Constitutional Duties & Pending Dossiers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          val pendingBills = state.bills.count { it.stage.stepIndex < 13 }
          val pendingGrants = state.grantRequests.count { it.stage.step < 8 }
          val openCrises = state.activeCrises.count { !it.resolved }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionSummaryBadge("Pending Bills", "$pendingBills", Modifier.weight(1f)) { onNavigateTab(GameTab.PARLIAMENT) }
            ActionSummaryBadge("Grant Requests", "$pendingGrants", Modifier.weight(1f)) { onNavigateTab(GameTab.CABINET) }
            ActionSummaryBadge("Active Crises", "$openCrises", Modifier.weight(1f)) { onNavigateTab(GameTab.BUDGET_MEDIA) }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
              onClick = { onDeliverAddress("Independence Day / Red Fort Address") },
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("National Address", maxLines = 1)
            }
            FilledTonalButton(
              onClick = { showPressDialog = true },
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Press Brief", maxLines = 1)
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { onCallConfidenceVote(false) },
              modifier = Modifier.weight(1f),
            ) {
              Text("Floor Confidence Vote")
            }
            OutlinedButton(
              onClick = { onNavigateTab(GameTab.MAP_ELECTION) },
              modifier = Modifier.weight(1f),
            ) {
              Text("Election War Room")
            }
          }
        }
      }
    }

    // Recent Career Milestones
    item {
      Text("Constitutional Milestones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
    items(state.playerCareer.milestones.take(5)) { milestone ->
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = BrassEmblemGold, modifier = Modifier.size(20.dp))
          Text(milestone, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun MetricKpiCard(
  title: String,
  value: String,
  subtitle: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = accentColor)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun StatPill(label: String, value: String) {
  Column(horizontalAlignment = Alignment.Start) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun ActionSummaryBadge(
  label: String,
  count: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  FilledTonalButton(
    onClick = onClick,
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(count, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
  }
}
