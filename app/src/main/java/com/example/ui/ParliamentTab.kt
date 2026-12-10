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

@Composable
fun ParliamentTab(
  state: SimulationState,
  onIntroduceBill: (
    title: String,
    summary: String,
    billType: BillType,
    originHouse: HouseType,
    affectsFederal: Boolean,
    fundamentalRightsRisk: Boolean,
    costCrores: Long,
  ) -> Unit,
  onAdvanceBillStage: (billId: String, amendmentsAdd: Int, referToCommittee: Boolean) -> Unit,
  onQuestionHourAction: (String) -> Unit,
) {
  var activeHouse by remember { mutableStateOf(HouseType.LOK_SABHA) }
  var showDraftDialog by remember { mutableStateOf(false) }

  var draftTitle by remember { mutableStateOf("") }
  var draftSummary by remember { mutableStateOf("") }
  var draftType by remember { mutableStateOf(BillType.ORDINARY) }
  var draftOrigin by remember { mutableStateOf(HouseType.LOK_SABHA) }
  var draftFederal by remember { mutableStateOf(false) }
  var draftRightsRisk by remember { mutableStateOf(false) }
  var draftCost by remember { mutableStateOf(5000f) }

  if (showDraftDialog) {
    AlertDialog(
      onDismissRequest = { showDraftDialog = false },
      title = { Text("Draft & Introduce Parliamentary Bill") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = draftTitle,
            onValueChange = { draftTitle = it },
            label = { Text("Bill Title") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("bill_title_input"),
          )
          OutlinedTextField(
            value = draftSummary,
            onValueChange = { draftSummary = it },
            label = { Text("Statement of Objects & Reasons") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
          Text("Constitutional Category", style = MaterialTheme.typography.labelLarge)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BillType.entries) { bt ->
              FilterChip(
                selected = draftType == bt,
                onClick = { draftType = bt },
                label = { Text(bt.label) },
              )
            }
          }
          Text(draftType.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
              selected = draftOrigin == HouseType.LOK_SABHA,
              onClick = { draftOrigin = HouseType.LOK_SABHA },
              label = { Text("Lok Sabha") },
            )
            FilterChip(
              selected = draftOrigin == HouseType.RAJYA_SABHA,
              onClick = { draftOrigin = HouseType.RAJYA_SABHA },
              label = { Text("Rajya Sabha") },
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = draftFederal, onCheckedChange = { draftFederal = it })
            Text("Alters Centre-State Federal Powers (Art. 368 ratification)", style = MaterialTheme.typography.bodySmall)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = draftRightsRisk, onCheckedChange = { draftRightsRisk = it })
            Text("Restricts Fundamental Rights (Triggers Judicial Review)", style = MaterialTheme.typography.bodySmall)
          }
          Text("Fiscal Outlay: ₹${draftCost.toInt()} Cr", style = MaterialTheme.typography.labelMedium)
          Slider(value = draftCost, onValueChange = { draftCost = it }, valueRange = 0f..50000f)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onIntroduceBill(
              draftTitle.ifBlank { "National Innovation & Skills Bill" },
              draftSummary,
              draftType,
              draftOrigin,
              draftFederal,
              draftRightsRisk,
              draftCost.toLong(),
            )
            draftTitle = ""
            draftSummary = ""
            showDraftDialog = false
          },
          modifier = Modifier.testTag("confirm_introduce_bill"),
        ) {
          Text("Introduce Bill")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDraftDialog = false }) { Text("Cancel") }
      },
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Sansad Bhavan Hero Card
    item {
      Card(shape = RoundedCornerShape(18.dp)) {
        Box(modifier = Modifier.height(145.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_parliament_hero_1796929862101),
            contentDescription = "Parliament House Sansad Bhavan",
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
            Text(state.activeSession.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = BrassEmblemGold)
            Text("Parliament of India & State Legislature", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text(
              "Speaker (${state.lokSabhaSpeakerPartyAbbr}) • Chairman: ${state.rajyaSabhaChairmanName} • LoP: ${state.leaderOfOppositionName}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFDCE3F0),
            )
          }
        }
      }
    }

    // House Selector & Parliamentary Procedures
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        FilterChip(
          selected = activeHouse == HouseType.LOK_SABHA,
          onClick = { activeHouse = HouseType.LOK_SABHA },
          label = { Text("Lok Sabha (543)") },
          modifier = Modifier.weight(1f),
        )
        FilterChip(
          selected = activeHouse == HouseType.RAJYA_SABHA,
          onClick = { activeHouse = HouseType.RAJYA_SABHA },
          label = { Text("Rajya Sabha (245)") },
          modifier = Modifier.weight(1f),
        )
        FilterChip(
          selected = activeHouse == HouseType.VIDHAN_SABHA,
          onClick = { activeHouse = HouseType.VIDHAN_SABHA },
          label = { Text("${state.homeState.code} Assembly") },
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          val houseTitle = when (activeHouse) {
            HouseType.LOK_SABHA -> "Lok Sabha (House of the People • 543 Seats)"
            HouseType.RAJYA_SABHA -> "Rajya Sabha (Council of States • 233 Elected + 12 Nominated)"
            HouseType.VIDHAN_SABHA -> "${state.homeState.name} Vidhan Sabha (${state.homeState.assemblySeats} Seats)" +
              if (state.homeState.hasLegislativeCouncil) " + Vidhan Parishad" else ""
          }
          Text(houseTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

          // Party Seat Composition Bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(14.dp)
              .clip(RoundedCornerShape(7.dp)),
          ) {
            state.parties.forEach { p ->
              val seats = when (activeHouse) {
                HouseType.LOK_SABHA -> p.lokSabhaSeats
                HouseType.RAJYA_SABHA -> p.rajyaSabhaSeats
                HouseType.VIDHAN_SABHA -> if (p.id == state.homeState.rulingPartyId) state.homeState.rulingSeats else (p.lokSabhaSeats / 3).coerceAtLeast(2)
              }
              if (seats > 0) {
                Box(
                  modifier = Modifier
                    .weight(seats.toFloat())
                    .fillMaxHeight()
                    .background(Color(p.colorHex)),
                )
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
              onClick = { onQuestionHourAction("Question Hour & Zero Hour answered in ${activeHouse.label}") },
              modifier = Modifier.weight(1f),
            ) { Text("Question / Zero Hour") }
            FilledTonalButton(
              onClick = { onQuestionHourAction("Calling Attention Motion debated with Leader of Opposition") },
              modifier = Modifier.weight(1f),
            ) { Text("Calling Attention") }
          }

          Button(
            onClick = { showDraftDialog = true },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("draft_bill_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Filled.PostAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Draft & Introduce Bill")
          }
        }
      }
    }

    item {
      Text("Legislative Pipeline (13 Constitutional Stages)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }

    items(state.bills, key = { it.id }) { bill ->
      val isTerminal = bill.stage.stepIndex >= 13
      val progress = (bill.stage.stepIndex.coerceAtMost(13) / 13f)
      Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
          1.dp,
          when (bill.stage) {
            LegislativeStage.IMPLEMENTED -> ParliamentEmerald
            LegislativeStage.DEFEATED, LegislativeStage.STRUCK_DOWN_JUDICIAL_REVIEW -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.outlineVariant
          },
        ),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
              Text(
                "${bill.billType.label} (${bill.billType.articleRef})",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(bill.originHouse.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          Text(bill.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(bill.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = when (bill.stage) {
              LegislativeStage.DEFEATED, LegislativeStage.STRUCK_DOWN_JUDICIAL_REVIEW -> MaterialTheme.colorScheme.error
              LegislativeStage.IMPLEMENTED -> ParliamentEmerald
              else -> SovereignSaffron
            },
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(bill.stage.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            if (bill.whipIssued) {
              Text("Whip Issued", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
          }

          if (bill.votesFor > 0 || bill.votesAgainst > 0) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  "Aye: ${bill.votesFor} • Nay: ${bill.votesAgainst} • Abstain: ${bill.abstentions}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text("Rule: ${bill.majorityRule}", style = MaterialTheme.typography.bodySmall)
                if (bill.partyVotesSummary.isNotEmpty()) {
                  Text(
                    bill.partyVotesSummary.entries.joinToString(" | ") { "${it.key}: ${it.value}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          if (!isTerminal) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              Button(
                onClick = { onAdvanceBillStage(bill.id, 0, false) },
                modifier = Modifier
                  .weight(1f)
                  .testTag("advance_bill_${bill.id}"),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  when (bill.stage) {
                    LegislativeStage.VOTING_HOUSE_1 -> "Call House 1 Vote"
                    LegislativeStage.OTHER_HOUSE_PASSAGE -> "Call Other House Vote"
                    LegislativeStage.PRESIDENTIAL_ASSENT -> "Presidential Assent"
                    LegislativeStage.GAZETTE_PUBLICATION -> "Notify Gazette"
                    else -> "Advance Stage"
                  }
                )
              }
              OutlinedButton(
                onClick = { onAdvanceBillStage(bill.id, 1, true) },
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("+Amend")
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}
