package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.SovereignSaffron

private enum class CabinetSubView(val label: String) {
  CENTRE_STATE("Centre-State"),
  CENTRAL_CABINET("Union Cabinet (14)"),
  STATE_CABINET("State Govt (14)"),
  DIPLOMACY("Foreign Affairs"),
}

@Composable
fun CabinetTab(
  state: SimulationState,
  onAppointMinister: (departmentId: String, ministerName: String, partyAbbr: String) -> Unit,
  onConductCabinetMeeting: (MinistryScope) -> Unit,
  onSubmitGrantRequest: (title: String, category: GrantCategory, amountCrores: Long, centrePct: Int) -> Unit,
  onAdvanceGrantPipeline: (grantId: String, approve: Boolean) -> Unit,
  onAttendFederalForum: (FederalForumType) -> Unit,
  onConductDiplomacy: (partnerId: String, actionType: String) -> Unit,
) {
  var subView by remember { mutableStateOf(CabinetSubView.CENTRE_STATE) }

  var appointTarget by remember { mutableStateOf<GovernmentDepartment?>(null) }
  var newMinisterName by remember { mutableStateOf("") }
  var newMinisterParty by remember { mutableStateOf(state.playerParty.abbr) }

  var showGrantDialog by remember { mutableStateOf(false) }
  var grantTitle by remember { mutableStateOf("") }
  var grantCategory by remember { mutableStateOf(GrantCategory.HIGHWAY_NHAI) }
  var grantAmount by remember { mutableStateOf(6500f) }
  var grantCentrePct by remember { mutableStateOf(60f) }

  if (appointTarget != null) {
    AlertDialog(
      onDismissRequest = { appointTarget = null },
      title = { Text("Appoint Minister: ${appointTarget?.name}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = newMinisterName,
            onValueChange = { newMinisterName = it },
            label = { Text("Minister Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.parties) { p ->
              FilterChip(
                selected = newMinisterParty == p.abbr,
                onClick = { newMinisterParty = p.abbr },
                label = { Text(p.abbr) },
              )
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          appointTarget?.let { onAppointMinister(it.id, newMinisterName.ifBlank { "Senior MP" }, newMinisterParty) }
          appointTarget = null
          newMinisterName = ""
        }) { Text("Confirm Oath") }
      },
      dismissButton = {
        TextButton(onClick = { appointTarget = null }) { Text("Cancel") }
      },
    )
  }

  if (showGrantDialog) {
    AlertDialog(
      onDismissRequest = { showGrantDialog = false },
      title = { Text("CM Proposal to Central Government") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = grantTitle,
            onValueChange = { grantTitle = it },
            label = { Text("Project / Grant Title") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("grant_title_input"),
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GrantCategory.entries.filter { !it.isConstitutionallyProtected }) { cat ->
              FilterChip(
                selected = grantCategory == cat,
                onClick = { grantCategory = cat },
                label = { Text(cat.label) },
              )
            }
          }
          Text("Requested Amount: ₹${grantAmount.toInt()} Cr", style = MaterialTheme.typography.labelLarge)
          Slider(value = grantAmount, onValueChange = { grantAmount = it }, valueRange = 500f..40000f)
          Text("Proposed Centre Cost-Share: ${grantCentrePct.toInt()}%", style = MaterialTheme.typography.labelLarge)
          Slider(value = grantCentrePct, onValueChange = { grantCentrePct = it }, valueRange = 40f..100f)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSubmitGrantRequest(
              grantTitle.ifBlank { "${state.homeState.name} Corridor & Irrigation Grant" },
              grantCategory,
              grantAmount.toLong(),
              grantCentrePct.toInt(),
            )
            grantTitle = ""
            showGrantDialog = false
          },
          modifier = Modifier.testTag("confirm_submit_grant"),
        ) { Text("Submit Proposal") }
      },
      dismissButton = {
        TextButton(onClick = { showGrantDialog = false }) { Text("Cancel") }
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(shape = RoundedCornerShape(18.dp)) {
        Box(modifier = Modifier.height(132.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_cabinet_chamber_1796929863839),
            contentDescription = "Cabinet Chamber",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Transparent, ConstitutionalNavy.copy(alpha = 0.9f)))),
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(14.dp),
          ) {
            Text("EXECUTIVE & FEDERALISM DESK", style = MaterialTheme.typography.labelSmall, color = BrassEmblemGold)
            Text("Union Ministries, State Secretariat & Centre-State Grants", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CabinetSubView.entries) { view ->
          FilterChip(
            selected = subView == view,
            onClick = { subView = view },
            label = { Text(view.label) },
            modifier = Modifier.testTag("cabinet_subview_${view.name}"),
          )
        }
      }
    }

    when (subView) {
      CabinetSubView.CENTRE_STATE -> {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Federal Councils & Cooperative Governance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FederalForumType.entries) { forum ->
                  FilledTonalButton(onClick = { onAttendFederalForum(forum) }) {
                    Text("${forum.label} (${forum.articleRef})")
                  }
                }
              }
              Button(
                onClick = { showGrantDialog = true },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("new_grant_request_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.RequestQuote, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CM Submit Grant / Infra Proposal to Centre")
              }
            }
          }
        }

        item {
          Text("Full 8-Stage Constitutional Funding Pipeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(state.grantRequests, key = { it.id }) { req ->
          val isTerminal = req.stage == GrantStage.CAG_AUDIT_REVIEW || req.stage == GrantStage.REJECTED
          Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
              1.dp,
              if (req.category.isConstitutionallyProtected) ParliamentEmerald else MaterialTheme.colorScheme.outlineVariant,
            ),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = if (req.category.isConstitutionallyProtected) ParliamentEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    req.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                Text("₹${req.amountCrores} Cr", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              }

              Text("${req.stateName}: ${req.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("Reviewing: ${req.centralMinistryName} • Cost-Share ${req.costSharingCentrePct}:${100 - req.costSharingCentrePct}", style = MaterialTheme.typography.bodySmall)

              LinearProgressIndicator(
                progress = { (req.stage.step.coerceAtMost(8) / 8f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = if (req.stage == GrantStage.REJECTED) MaterialTheme.colorScheme.error else SovereignSaffron,
              )

              Text("Stage ${req.stage.step}/8: ${req.stage.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
              Text(req.financeAssessmentNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

              if (!isTerminal) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                  Button(
                    onClick = { onAdvanceGrantPipeline(req.id, true) },
                    modifier = Modifier
                      .weight(1.4f)
                      .testTag("advance_grant_${req.id}"),
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Text(
                      when (req.stage) {
                        GrantStage.CM_SUBMITTED -> "Forward to Ministry"
                        GrantStage.CENTRAL_MINISTRY_REVIEW -> "Send to Finance"
                        GrantStage.FINANCE_MINISTRY_ASSESSMENT -> "Send for PM Approval"
                        GrantStage.PM_CABINET_APPROVAL -> "Sanction Funds"
                        GrantStage.FUNDS_SANCTIONED -> "Release to State"
                        GrantStage.FUNDS_RELEASED -> "Start State Work"
                        GrantStage.STATE_IMPLEMENTATION -> "Submit UC & CAG Audit"
                        GrantStage.CAG_AUDIT_REVIEW, GrantStage.REJECTED -> "Completed"
                      }
                    )
                  }
                  OutlinedButton(
                    onClick = { onAdvanceGrantPipeline(req.id, false) },
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Text(if (req.category.isConstitutionallyProtected) "Block Test" else "Return")
                  }
                }
              }
            }
          }
        }
      }

      CabinetSubView.CENTRAL_CABINET -> {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Union Council of Ministers (14)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { onConductCabinetMeeting(MinistryScope.CENTRAL) }) {
              Text("Cabinet Meeting")
            }
          }
        }
        items(state.centralMinistries, key = { it.id }) { dept ->
          DepartmentCard(dept = dept) {
            appointTarget = dept
            newMinisterName = dept.ministerName
            newMinisterParty = dept.ministerPartyAbbr
          }
        }
      }

      CabinetSubView.STATE_CABINET -> {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("${state.homeState.name} Departments (14)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { onConductCabinetMeeting(MinistryScope.STATE) }) {
              Text("State Cabinet")
            }
          }
        }
        items(state.stateDepartments, key = { it.id }) { dept ->
          DepartmentCard(dept = dept) {
            appointTarget = dept
            newMinisterName = dept.ministerName
            newMinisterParty = dept.ministerPartyAbbr
          }
        }
      }

      CabinetSubView.DIPLOMACY -> {
        item {
          Text("External Affairs & Strategic Diplomacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("Manage bilateral summits, trade agreements, FDI corridors & border security.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(state.diplomaticPartners, key = { it.id }) { partner ->
          Card(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                  Text(partner.countryOrBloc, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text("${partner.regionTag} • Trade $${partner.tradeVolumeBillionUsd}B", style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                  Text("Trust ${partner.relationScore}/100", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
              }
              Text("Active Pact: ${partner.activeAgreement}", style = MaterialTheme.typography.bodySmall)
              Text("Status: ${partner.borderOrStrategicStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { onConductDiplomacy(partner.id, "SUMMIT") }, modifier = Modifier.weight(1f)) {
                  Text("Summit")
                }
                FilledTonalButton(onClick = { onConductDiplomacy(partner.id, "TRADE") }, modifier = Modifier.weight(1f)) {
                  Text("Trade Deal")
                }
                OutlinedButton(onClick = { onConductDiplomacy(partner.id, "BORDER") }, modifier = Modifier.weight(1f)) {
                  Text("Talks")
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun DepartmentCard(
  dept: GovernmentDepartment,
  onAssignMinister: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text(dept.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text("Minister: ${dept.ministerName} (${dept.ministerPartyAbbr})", style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onAssignMinister) {
          Text("Reshuffle")
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Allocation: ₹${dept.budgetCrores} Cr", style = MaterialTheme.typography.labelMedium)
        Text("Efficiency: ${dept.efficiencyPct}%", style = MaterialTheme.typography.labelMedium, color = ParliamentEmerald)
      }
      Text("Flagship Scheme: ${dept.activeScheme} (${dept.projectCompletionPct}% complete)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      LinearProgressIndicator(
        progress = { dept.projectCompletionPct / 100f },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
      )
    }
  }
}
