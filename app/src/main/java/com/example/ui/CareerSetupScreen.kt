package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampaignSaveDoc
import com.example.model.*
import com.example.simulation.IndiaSeedData
import com.example.ui.theme.BrassEmblemGold
import com.example.ui.theme.ConstitutionalNavy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerSetupScreen(
  userDisplayName: String,
  savedCampaignsState: UiState<List<CampaignSaveDoc>>,
  onStartCampaign: (
    leaderName: String,
    customParty: PoliticalParty?,
    existingPartyId: String?,
    office: OfficeLevel,
    homeStateCode: String,
    difficulty: DifficultyMode,
    historicalMode: Boolean,
    saveName: String,
  ) -> Unit,
  onLoadCampaign: (CampaignSaveDoc) -> Unit,
  onDeleteCampaign: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  var historicalMode by remember { mutableStateOf(false) }
  var difficulty by remember { mutableStateOf(DifficultyMode.COALITION) }
  var leaderName by remember { mutableStateOf(userDisplayName.ifBlank { "Aarav Deshmukh" }) }
  var saveName by remember { mutableStateOf("Republic Mandate 2026") }

  // Career track: 0 = Join Existing Party, 1 = Start New Party, 2 = Independent Leader
  var careerTrack by remember { mutableStateOf(0) }
  val availableParties = remember(historicalMode) { IndiaSeedData.defaultParties(historicalMode) }
  var selectedPartyId by remember(historicalMode) { mutableStateOf(availableParties.first().id) }

  // Custom Party builder fields
  var customPartyName by remember { mutableStateOf("Navbharat Vikas Party") }
  var customPartyAbbr by remember { mutableStateOf("NVP") }
  var customPartyIdeology by remember { mutableStateOf(PoliticalIdeology.DEVELOPMENT_CENTRIST) }
  var customPartyStatus by remember { mutableStateOf(PartyStatus.NATIONAL) }
  var customPartyHq by remember { mutableStateOf("New Delhi") }
  var customPartySymbol by remember { mutableStateOf("Ashoka Pillar") }
  var customPartyConstitution by remember {
    mutableStateOf("Committed to cooperative federalism, transparent digital budgets, and rapid human development.")
  }
  var customPartyColorHex by remember { mutableStateOf(0xFFD96B27L) }
  var customPartyFunding by remember { mutableStateOf(150f) }

  var selectedOffice by remember { mutableStateOf(OfficeLevel.PRIME_MINISTER) }
  val states = remember(availableParties) { IndiaSeedData.allStatesAndUTs(availableParties) }
  var homeStateCode by remember { mutableStateOf("MH") }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("INDIA: POWER & PARLIAMENT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Signed in as $userDisplayName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        },
        actions = {
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("sign_out_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.height(148.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_election_control_1796929863661),
              contentDescription = "Election Control Room",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(ConstitutionalNavy.copy(alpha = 0.92f), Color.Transparent))),
            )
            Column(
              modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(16.dp)
                .widthIn(max = 280.dp),
            ) {
              Text(
                "OPEN-ENDED POLITICAL SANDBOX",
                style = MaterialTheme.typography.labelSmall,
                color = BrassEmblemGold,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                "Forge Your Constitutional Legacy",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Text(
                "Start at Gram Panchayat or take oath at Rashtrapati Bhavan.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFDCE3F0),
              )
            }
          }
        }
      }

      // Saved Campaigns Section
      item {
        Text("Resume Saved Campaign", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        when (savedCampaignsState) {
          is UiState.Loading -> {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          is UiState.Error -> {
            Text(
              text = savedCampaignsState.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
          is UiState.Success -> {
            val saves = savedCampaignsState.data
            if (saves.isEmpty()) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Text(
                    "No saved campaigns yet. Launch your first political career below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                saves.forEach { doc ->
                  Card(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { onLoadCampaign(doc) }
                      .testTag("load_save_${doc.id}"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(doc.saveName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                          "${doc.leaderName} (${doc.partyAbbr}) • ${doc.currentOffice.replace('_', ' ')}",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                          "Turn ${doc.turnNumber} • LS ${doc.lokSabhaSeats}/543 • Approval ${doc.publicApproval.toInt()}%",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                      IconButton(onClick = { onDeleteCampaign(doc.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete save", tint = MaterialTheme.colorScheme.error)
                      }
                      FilledTonalButton(onClick = { onLoadCampaign(doc) }) {
                        Text("Load")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // New Campaign Setup
      item {
        HorizontalDivider()
        Spacer(modifier = Modifier.height(6.dp))
        Text("New Career & Constitutional Mandate", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      }

      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedTextField(
              value = leaderName,
              onValueChange = { leaderName = it },
              label = { Text("Leader Name") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("leader_name_input"),
            )
            OutlinedTextField(
              value = saveName,
              onValueChange = { saveName = it },
              label = { Text("Campaign Save Title") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Historical Simulation Mode", style = MaterialTheme.typography.titleSmall)
                Text(
                  if (historicalMode) "1991 Economic Liberalisation Era & historic blocs" else "Fictional modern parties & 2026+ timeline (Default)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = historicalMode,
                onCheckedChange = { historicalMode = it },
                modifier = Modifier.testTag("historical_mode_switch"),
              )
            }

            Text("Simulation Difficulty", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(DifficultyMode.entries) { mode ->
                FilterChip(
                  selected = difficulty == mode,
                  onClick = { difficulty = mode },
                  label = { Text(mode.label) },
                )
              }
            }
            Text(difficulty.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      // Party Selection / Custom Party Builder
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text("Political Affiliation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("Join Party", "Create Party", "Independent").forEachIndexed { idx, label ->
                FilterChip(
                  selected = careerTrack == idx,
                  onClick = { careerTrack = idx },
                  label = { Text(label) },
                  modifier = Modifier.testTag("track_chip_$idx"),
                )
              }
            }

            if (careerTrack == 0) {
              availableParties.forEach { party ->
                val selected = party.id == selectedPartyId
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPartyId = party.id },
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(party.colorHex)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${party.name} (${party.abbr})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      Text("${party.ideology.label} • ${party.status.label} • LS ${party.lokSabhaSeats}", style = MaterialTheme.typography.bodySmall)
                    }
                  }
                }
              }
            } else if (careerTrack == 1) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = customPartyName,
                  onValueChange = { customPartyName = it },
                  label = { Text("Party Name") },
                  singleLine = true,
                  modifier = Modifier.weight(2f),
                )
                OutlinedTextField(
                  value = customPartyAbbr,
                  onValueChange = { customPartyAbbr = it.uppercase().take(8) },
                  label = { Text("Abbr") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = customPartyHq,
                  onValueChange = { customPartyHq = it },
                  label = { Text("Headquarters") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = customPartySymbol,
                  onValueChange = { customPartySymbol = it },
                  label = { Text("Election Symbol") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = customPartyConstitution,
                onValueChange = { customPartyConstitution = it },
                label = { Text("Party Constitution & Core Charter") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
              )
              Text("Ideology & National/Regional Status", style = MaterialTheme.typography.labelLarge)
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PoliticalIdeology.entries) { idea ->
                  FilterChip(
                    selected = customPartyIdeology == idea,
                    onClick = { customPartyIdeology = idea },
                    label = { Text(idea.label) },
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PartyStatus.entries.forEach { st ->
                  FilterChip(
                    selected = customPartyStatus == st,
                    onClick = { customPartyStatus = st },
                    label = { Text(st.label) },
                  )
                }
              }
              Text("Party Flag Colour & Initial Treasury (₹${customPartyFunding.toInt()} Cr)", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0xFFD96B27L, 0xFF1E40AFL, 0xFF157347L, 0xFFC4962CL, 0xFF7B1FA2L, 0xFF00838FL).forEach { hex ->
                  Box(
                    modifier = Modifier
                      .size(32.dp)
                      .clip(CircleShape)
                      .background(Color(hex))
                      .clickable { customPartyColorHex = hex },
                    contentAlignment = Alignment.Center,
                  ) {
                    if (customPartyColorHex == hex) {
                      Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
              Slider(
                value = customPartyFunding,
                onValueChange = { customPartyFunding = it },
                valueRange = 20f..800f,
              )
            } else {
              Text(
                "Contest independently without party whip obligations. Build grassroots credibility, join floor alliances, or register your own party later.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Starting Office & Home State
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text("Starting Office & Home State", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(
                listOf(
                  OfficeLevel.LOCAL_LEADER,
                  OfficeLevel.PANCHAYAT_SARPANCH,
                  OfficeLevel.MUNICIPAL_CORPORATOR,
                  OfficeLevel.MLA,
                  OfficeLevel.CHIEF_MINISTER,
                  OfficeLevel.MP_LOK_SABHA,
                  OfficeLevel.UNION_MINISTER,
                  OfficeLevel.PRIME_MINISTER,
                )
              ) { office ->
                FilterChip(
                  selected = selectedOffice == office,
                  onClick = { selectedOffice = office },
                  label = { Text(office.title) },
                )
              }
            }
            Text(
              "Scope: ${selectedOffice.scopeLabel}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )

            Text("Home State / Union Territory", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(states.filter { it.lokSabhaSeats >= 2 || it.code in listOf("DL", "JK", "GA", "SK") }) { st ->
                FilterChip(
                  selected = homeStateCode == st.code,
                  onClick = { homeStateCode = st.code },
                  label = { Text("${st.code} (${st.name})") },
                )
              }
            }
          }
        }
      }

      item {
        Button(
          onClick = {
            val customParty = when (careerTrack) {
              1 -> PoliticalParty(
                id = "custom_${customPartyAbbr.lowercase().ifBlank { "ind" }}",
                name = customPartyName.ifBlank { "Janata Pragati Party" },
                abbr = customPartyAbbr.ifBlank { "JPP" },
                colorHex = customPartyColorHex,
                symbolLabel = customPartySymbol.ifBlank { "Ashoka Pillar" },
                ideology = customPartyIdeology,
                constitutionSummary = customPartyConstitution,
                status = customPartyStatus,
                headquarters = customPartyHq.ifBlank { "New Delhi" },
                presidentName = leaderName.ifBlank { "Leader" },
                memberCount = 240000,
                fundingCrores = customPartyFunding.toDouble(),
                isPlayerParty = true,
                historicalMode = historicalMode,
                allianceName = "Player Front",
              )
              2 -> PoliticalParty(
                id = "ind_player",
                name = "Independent Civic Caucus",
                abbr = "IND",
                colorHex = 0xFF546E7AL,
                symbolLabel = "Rising Torch",
                ideology = PoliticalIdeology.GREEN_REFORMER,
                constitutionSummary = "Independent grassroots accountability without party whip.",
                status = PartyStatus.REGISTERED_UNRECOGNIZED,
                headquarters = "Constituency Office",
                presidentName = leaderName.ifBlank { "Independent" },
                memberCount = 18000,
                fundingCrores = 12.0,
                isPlayerParty = true,
                historicalMode = historicalMode,
                allianceName = "Independent",
              )
              else -> null
            }
            onStartCampaign(
              leaderName,
              customParty,
              if (careerTrack == 0) selectedPartyId else null,
              selectedOffice,
              homeStateCode,
              difficulty,
              historicalMode,
              saveName,
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("launch_campaign_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.Gavel, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Take Oath & Enter Parliament", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
