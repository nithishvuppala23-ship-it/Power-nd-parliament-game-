package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyManagementScreen(
  state: SimulationState,
  onShiftIdeology: (PoliticalIdeology) -> Unit,
  onSetWhipPolicy: (WhipPolicy) -> Unit,
  onNegotiateRebel: (String, String) -> Unit,
  onSuppressRebel: (String, String) -> Unit,
  onNegotiateFaction: (String) -> Unit,
  onSuppressFaction: (String) -> Unit,
  onResolveChallenge: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val pm = state.partyManagement
  val party = state.playerParty
  var confirmExpelRebel by remember { mutableStateOf<PartyMemberRebel?>(null) }

  if (confirmExpelRebel != null) {
    val target = confirmExpelRebel!!
    AlertDialog(
      onDismissRequest = { confirmExpelRebel = null },
      title = { Text("Expel ${target.name}?") },
      text = {
        Text(
          "Expulsion under the Party Constitution & Tenth Schedule boosts High-Command Authority (+12%) but may trigger a Lok Sabha seat defection or backlash from their faction.",
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSuppressRebel(target.id, "EXPEL_MEMBER")
            confirmExpelRebel = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) { Text("Confirm Expulsion") }
      },
      dismissButton = {
        TextButton(onClick = { confirmExpelRebel = null }) { Text("Cancel") }
      },
    )
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = ConstitutionalNavy,
          titleContentColor = Color.White,
          navigationIconContentColor = Color.White,
        ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("party_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Dashboard")
          }
        },
        title = {
          Column {
            Text(
              text = "${party.abbr} High Command & Factions",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "President: ${party.presidentName} • Treasury ₹${party.fundingCrores.roundToInt()} Cr",
              style = MaterialTheme.typography.labelSmall,
              color = BrassEmblemGold,
              maxLines = 1,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 840.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // High-Level Unity / Cohesion / Authority KPI Strip
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(
                    modifier = Modifier
                      .size(14.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(Color(party.colorHex)),
                  )
                  Text(party.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                  text = "${party.lokSabhaSeats} LS • ${party.rajyaSabhaSeats} RS",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PartyMetricTile(
                  label = "Party Unity",
                  value = "${pm.partyUnityPct.roundToInt()}%",
                  accent = if (pm.partyUnityPct >= 62.0) ParliamentEmerald else if (pm.partyUnityPct >= 48.0) SovereignSaffron else CrisisCrimson,
                  modifier = Modifier.weight(1f),
                )
                PartyMetricTile(
                  label = "Ideology Fit",
                  value = "${pm.ideologicalCohesionPct.roundToInt()}%",
                  accent = AshokaCobalt,
                  modifier = Modifier.weight(1f),
                )
                PartyMetricTile(
                  label = "Authority",
                  value = "${pm.highCommandAuthorityPct.roundToInt()}%",
                  accent = BrassEmblemGold,
                  modifier = Modifier.weight(1f),
                )
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Filled.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                  Text(pm.lastInternalDispatch, style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }
        }

        // Active Leadership Challenge Alert
        pm.activeChallenge?.let { challenge ->
          if (!challenge.resolved) {
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCrimsonContainer),
                border = BorderStroke(1.5.dp, CrisisCrimson),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Icon(Icons.Filled.Warning, contentDescription = "Leadership Challenge", tint = CrisisCrimson)
                      Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnCrimsonContainer,
                      )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = CrisisCrimson) {
                      Text(
                        text = "${challenge.turnsRemaining} turns left",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                  Text(
                    text = "Challenger: ${challenge.challengerName} • Delegate Backing: ${challenge.supportPct.roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnCrimsonContainer,
                  )
                  Text(
                    text = challenge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnCrimsonContainer,
                  )

                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                      onClick = { onResolveChallenge("CALL_CWC_VOTE") },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("challenge_cwc_vote_button"),
                      colors = ButtonDefaults.buttonColors(containerColor = ConstitutionalNavy),
                    ) {
                      Text("Call CWC Secret Ballot (Test Unity & Authority)")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedButton(
                        onClick = { onResolveChallenge("POWER_SHARING_PACT") },
                        modifier = Modifier
                          .weight(1f)
                          .height(48.dp)
                          .testTag("challenge_power_pact_button"),
                      ) {
                        Text("Power Pact (-₹25Cr)", maxLines = 1)
                      }
                      Button(
                        onClick = { onResolveChallenge("PURGE_DISSIDENTS") },
                        colors = ButtonDefaults.buttonColors(containerColor = CrisisCrimson),
                        modifier = Modifier
                          .weight(1f)
                          .height(48.dp)
                          .testTag("challenge_purge_button"),
                      ) {
                        Text("Purge Rebels", maxLines = 1)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Ideological Alignment & Tenth Schedule Whip Control
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Ideological Line & Parliamentary Whip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                text = "Realigning your party's core ideology shifts loyalty across internal factions and impacts manifesto credibility.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                PoliticalIdeology.entries.forEach { ideology ->
                  FilterChip(
                    selected = pm.activeIdeologicalLine == ideology,
                    onClick = { onShiftIdeology(ideology) },
                    label = { Text(ideology.label) },
                    modifier = Modifier.testTag("ideology_chip_${ideology.name}"),
                  )
                }
              }

              HorizontalDivider()

              Text("Tenth Schedule Whip Discipline", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WhipPolicy.entries.forEach { policy ->
                  val selected = pm.whipStrictness == policy
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    onClick = { onSetWhipPolicy(policy) },
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("whip_policy_${policy.name}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      RadioButton(selected = selected, onClick = null)
                      Column(modifier = Modifier.weight(1f)) {
                        Text(policy.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(policy.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Factionalism Section
        item {
          Text(
            text = "Internal Party Factions (${pm.factions.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        items(pm.factions, key = { it.id }) { faction ->
          FactionCard(
            faction = faction,
            onNegotiate = { onNegotiateFaction(faction.id) },
            onSuppress = { onSuppressFaction(faction.id) },
          )
        }

        // Rebellious Members & Whip Watchlist
        item {
          Text(
            text = "Member Loyalty & Rebel Watchlist (${pm.rebelliousMembers.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        if (pm.rebelliousMembers.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = SoftEmeraldContainer),
            ) {
              Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ParliamentEmerald)
                Text("No active rebellious leaders inside ${party.abbr}. Parliamentary discipline is intact.", color = OnEmeraldContainer, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        } else {
          items(pm.rebelliousMembers, key = { it.id }) { rebel ->
            RebelMemberCard(
              rebel = rebel,
              factionName = pm.factions.firstOrNull { it.id == rebel.factionId }?.name ?: "Party Wing",
              onOfferBerth = { onNegotiateRebel(rebel.id, "CABINET_BERTH") },
              onCompromise = { onNegotiateRebel(rebel.id, "POLICY_COMPROMISE") },
              onShowCauseWhip = { onSuppressRebel(rebel.id, "SHOW_CAUSE_WHIP") },
              onExpel = { confirmExpelRebel = rebel },
            )
          }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }
      }
    }
  }
}

@Composable
private fun PartyMetricTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.1f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
    }
  }
}

@Composable
private fun FactionCard(
  faction: PartyFaction,
  onNegotiate: () -> Unit,
  onSuppress: () -> Unit,
) {
  val statusColor = when (faction.status) {
    FactionStatus.PACIFIED, FactionStatus.LOYAL -> ParliamentEmerald
    FactionStatus.RESTIVE -> SovereignSaffron
    FactionStatus.REBELLIOUS -> CrisisCrimson
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(faction.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            text = "Led by ${faction.leaderName} • ${faction.ideology.label}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.14f)) {
          Text(
            text = faction.status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Loyalty ${faction.loyaltyPct.roundToInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Text("Ideology Align ${faction.ideologicalAlignmentPct.roundToInt()}% • ${faction.seatSharePct}% Bloc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      LinearProgressIndicator(
        progress = { (faction.loyaltyPct / 100.0).toFloat().coerceIn(0f, 1f) },
        color = statusColor,
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
      )

      Text("Core Demand: ${faction.coreDemand}", style = MaterialTheme.typography.bodySmall)

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
          onClick = onNegotiate,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("negotiate_faction_${faction.id}"),
        ) {
          Text("Negotiate (-₹20Cr)", maxLines = 1)
        }
        OutlinedButton(
          onClick = onSuppress,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("suppress_faction_${faction.id}"),
        ) {
          Text("Curb Parallel Unit", maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun RebelMemberCard(
  rebel: PartyMemberRebel,
  factionName: String,
  onOfferBerth: () -> Unit,
  onCompromise: () -> Unit,
  onShowCauseWhip: () -> Unit,
  onExpel: () -> Unit,
) {
  val riskColor = when (rebel.rebellionRisk) {
    RebellionRisk.LOW -> ParliamentEmerald
    RebellionRisk.WATCH -> BrassEmblemGold
    RebellionRisk.CRITICAL -> SovereignSaffron
    RebellionRisk.OPEN_DEFIANCE -> CrisisCrimson
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, if (rebel.rebellionRisk == RebellionRisk.OPEN_DEFIANCE) CrisisCrimson else MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(rebel.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            text = "${rebel.roleTitle} • $factionName",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = riskColor.copy(alpha = 0.14f)) {
          Text(
            text = rebel.rebellionRisk.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = riskColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Loyalty ${rebel.loyaltyPct.roundToInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = riskColor)
        Text("Ambition ${rebel.ambitionLevel} • ${if (rebel.canTriggerAntiDefection) "10th Schedule Covered" else "Independent"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      LinearProgressIndicator(
        progress = { (rebel.loyaltyPct / 100.0).toFloat().coerceIn(0f, 1f) },
        color = riskColor,
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
      )

      Text(rebel.grievance, style = MaterialTheme.typography.bodySmall)

      // Negotiate Row
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
          onClick = onOfferBerth,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("negotiate_berth_${rebel.id}"),
        ) {
          Text("Offer Berth (-₹15Cr)", maxLines = 1)
        }
        OutlinedButton(
          onClick = onCompromise,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("negotiate_policy_${rebel.id}"),
        ) {
          Text("Policy Pact", maxLines = 1)
        }
      }

      // Suppress Row
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = onShowCauseWhip,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("suppress_whip_${rebel.id}"),
        ) {
          Text("Show-Cause Whip", maxLines = 1)
        }
        Button(
          onClick = onExpel,
          colors = ButtonDefaults.buttonColors(containerColor = CrisisCrimson),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("suppress_expel_${rebel.id}"),
        ) {
          Text("Expel Member", maxLines = 1)
        }
      }
    }
  }
}
