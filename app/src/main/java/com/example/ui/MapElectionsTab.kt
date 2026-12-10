package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.*
import com.example.ui.theme.BrassEmblemGold
import com.example.ui.theme.ConstitutionalNavy
import com.example.ui.theme.ParliamentEmerald
import kotlin.math.hypot

@Composable
fun MapElectionsTab(
  state: SimulationState,
  selectedStateCode: String,
  onSelectState: (String) -> Unit,
  onRunElection: (
    electionType: ElectionType,
    targetStateCode: String,
    campaignBudgetCrores: Double,
    manifestoFocus: String,
    invitedAllianceIds: List<String>,
  ) -> Unit,
  onTriggerPresidentsRule: (String) -> Unit,
) {
  val selectedState = state.states.firstOrNull { it.code == selectedStateCode } ?: state.homeState
  val partyById = remember(state.parties) { state.parties.associateBy { it.id } }

  var selectedElectionType by remember { mutableStateOf(ElectionType.LOK_SABHA) }
  var campaignBudget by remember { mutableStateOf(240f) }
  var manifestoFocus by remember { mutableStateOf("Jobs, Expressways & Cooperative Federalism") }
  var chosenAllies by remember(state.alliancePartyIds) { mutableStateOf(state.alliancePartyIds.toSet()) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Interactive India Map Canvas
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("Interactive Map of India (36 States & UTs)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text("Tap any state node to inspect Lok Sabha, Assembly & Panchayats", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
              Text("543 LS", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(310.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.radialGradient(
                  listOf(Color(0xFF13264A), ConstitutionalNavy)
                )
              ),
          ) {
            Canvas(
              modifier = Modifier
                .fillMaxSize()
                .pointerInput(state.states) {
                  detectTapGestures { tapOffset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val closest = state.states.minByOrNull { st ->
                      val sx = st.mapX * w
                      val sy = st.mapY * h
                      hypot(tapOffset.x - sx, tapOffset.y - sy)
                    }
                    if (closest != null) {
                      val sx = closest.mapX * w
                      val sy = closest.mapY * h
                      if (hypot(tapOffset.x - sx, tapOffset.y - sy) < 64f) {
                        onSelectState(closest.code)
                      }
                    }
                  }
                },
            ) {
              val w = size.width
              val h = size.height

              // Stylized India silhouette polygon backdrop
              val outline = Path().apply {
                moveTo(w * 0.28f, h * 0.08f)
                lineTo(w * 0.42f, h * 0.14f)
                lineTo(w * 0.48f, h * 0.26f)
                lineTo(w * 0.65f, h * 0.30f)
                lineTo(w * 0.88f, h * 0.26f)
                lineTo(w * 0.85f, h * 0.48f)
                lineTo(w * 0.66f, h * 0.44f)
                lineTo(w * 0.56f, h * 0.58f)
                lineTo(w * 0.42f, h * 0.78f)
                lineTo(w * 0.33f, h * 0.91f)
                lineTo(w * 0.25f, h * 0.78f)
                lineTo(w * 0.18f, h * 0.56f)
                lineTo(w * 0.12f, h * 0.46f)
                lineTo(w * 0.20f, h * 0.30f)
                close()
              }
              drawPath(outline, color = Color(0xFF1B335E).copy(alpha = 0.7f))
              drawPath(outline, color = BrassEmblemGold.copy(alpha = 0.45f), style = Stroke(width = 2.5f))

              // Draw state nodes sized by Lok Sabha weight & colored by ruling party
              state.states.forEach { st ->
                val cx = st.mapX * w
                val cy = st.mapY * h
                val partyColor = Color(partyById[st.rulingPartyId]?.colorHex ?: 0xFFD96B27L)
                val radius = (7f + (st.lokSabhaSeats / 8f)).coerceIn(7f, 19f)
                val isSelected = st.code == selectedState.code

                if (isSelected) {
                  drawCircle(
                    color = BrassEmblemGold,
                    radius = radius + 6f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.5f),
                  )
                }
                drawCircle(
                  color = if (st.presidentsRuleActive) Color(0xFFB3261E) else partyColor,
                  radius = radius,
                  center = Offset(cx, cy),
                )
              }
            }
          }

          // Quick State Chips for exact accessibility & rapid jump
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.states) { st ->
              FilterChip(
                selected = st.code == selectedState.code,
                onClick = { onSelectState(st.code) },
                label = { Text("${st.code} (${st.lokSabhaSeats})") },
              )
            }
          }
        }
      }
    }

    // Selected State & Constituency Deep Dive
    item {
      val rulingParty = partyById[selectedState.rulingPartyId]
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
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${selectedState.name} (${selectedState.code})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Capital: ${selectedState.capital} • ${selectedState.regionZone} Zone",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (selectedState.hasLegislativeCouncil) {
              AssistChip(
                onClick = {},
                label = { Text("Bicameral (Vidhan Parishad)") },
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text("Lok Sabha", style = MaterialTheme.typography.labelSmall)
              Text("${selectedState.lokSabhaSeats} seats", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Column {
              Text("Assembly", style = MaterialTheme.typography.labelSmall)
              Text("${selectedState.assemblySeats} seats", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Column {
              Text("Rajya Sabha", style = MaterialTheme.typography.labelSmall)
              Text("${selectedState.rajyaSabhaSeats} seats", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Column {
              Text("State GDP", style = MaterialTheme.typography.labelSmall)
              Text("₹${selectedState.gdpLakhCrores}L Cr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                "Ruling: ${rulingParty?.name ?: "Alliance"} (${selectedState.rulingSeats}/${selectedState.assemblySeats}) • CM: ${selectedState.cmName}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                "Governor / Lt. Gov: ${selectedState.governorName} • Stability: ${selectedState.stabilityPct.toInt()}% • Anti-Incumbency: ${selectedState.antiIncumbencyPct.toInt()}%",
                style = MaterialTheme.typography.bodySmall,
              )
              Text(
                "Local Bodies: ${selectedState.panchayatUnits} Gram Panchayats • ${selectedState.municipalBodies} Municipalities",
                style = MaterialTheme.typography.bodySmall,
              )
              Text(
                "Key Regional Issue: ${selectedState.keyRegionalIssue}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          // State-level Constituency cards if present
          val stateConstituencies = state.constituencies.filter { it.stateCode == selectedState.code }
          if (stateConstituencies.isNotEmpty()) {
            Text("Key Battleground Constituencies", style = MaterialTheme.typography.labelLarge)
            stateConstituencies.forEach { c ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${c.name} [${c.type}]", style = MaterialTheme.typography.titleSmall)
                    Text("Turnout ${c.turnoutPct}% • Swing ±${c.swingMarginPct}% • ${c.keyIssue}", style = MaterialTheme.typography.bodySmall)
                  }
                  Text("${c.ruralPct}% Rural", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          }

          if (state.canGovernCentre && !selectedState.isUnionTerritory) {
            OutlinedButton(
              onClick = { onTriggerPresidentsRule(selectedState.code) },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Filled.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Test Article 356 (President's Rule Check)")
            }
          }
        }
      }
    }

    // Election Control Room
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column {
          Box(modifier = Modifier.height(120.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_election_control_1796929863661),
              contentDescription = "Election Commission Control Room",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(ConstitutionalNavy.copy(alpha = 0.65f)),
            )
            Column(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp),
            ) {
              Text("ELECTION COMMISSION CONTROL ROOM", style = MaterialTheme.typography.labelSmall, color = BrassEmblemGold)
              Text("Manifesto, Seat-Sharing & Live FPTP Counting", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
          }

          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(ElectionType.entries) { et ->
                FilterChip(
                  selected = selectedElectionType == et,
                  onClick = { selectedElectionType = et },
                  label = { Text(et.label) },
                )
              }
            }

            OutlinedTextField(
              value = manifestoFocus,
              onValueChange = { manifestoFocus = it },
              label = { Text("Election Manifesto Core Pledge") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )

            Text("Campaign War-Chest Budget: ₹${campaignBudget.toInt()} Cr", style = MaterialTheme.typography.labelLarge)
            Slider(
              value = campaignBudget,
              onValueChange = { campaignBudget = it },
              valueRange = 20f..800f,
            )

            Text("Pre-Poll Alliance & Seat-Sharing Partners", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(state.parties.filter { it.id != state.playerCareer.partyId }) { party ->
                val isAlly = party.id in chosenAllies
                FilterChip(
                  selected = isAlly,
                  onClick = {
                    chosenAllies = if (isAlly) chosenAllies - party.id else chosenAllies + party.id
                  },
                  label = { Text("${party.abbr} (${party.lokSabhaSeats} LS)") },
                )
              }
            }

            Button(
              onClick = {
                onRunElection(
                  selectedElectionType,
                  selectedState.code,
                  campaignBudget.toDouble(),
                  manifestoFocus,
                  chosenAllies.toList(),
                )
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("run_election_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.HowToVote, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Conduct Polls & Count Votes")
            }
          }
        }
      }
    }

    // Live Election Results Card
    val res = state.lastElectionResult
    if (res != null) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (res.floorTestPassed) ParliamentEmerald.copy(alpha = 0.10f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
          ),
          border = BorderStroke(1.dp, if (res.floorTestPassed) ParliamentEmerald else MaterialTheme.colorScheme.error),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Certified Verdict: ${res.scopeTitle}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text("Turnout ${res.turnoutPct}%", style = MaterialTheme.typography.labelMedium)
            }
            Text(res.constitutionalNote, style = MaterialTheme.typography.bodySmall)
            if (res.isHungHouse) {
              Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                  "Hung House Triggered — Coalition negotiations & Floor Test determined governance!",
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(8.dp),
                )
              }
            }
            res.partySeats.entries.sortedByDescending { it.value }.forEach { (pid, seats) ->
              val p = partyById[pid]
              val voteShare = res.partyVoteSharePct[pid] ?: 0.0
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(Color(p?.colorHex ?: 0xFF888888L)),
                  )
                  Text("${p?.name ?: pid} (${p?.abbr ?: pid})", style = MaterialTheme.typography.bodySmall)
                }
                Text("$seats seats ($voteShare%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
