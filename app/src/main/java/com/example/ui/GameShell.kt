package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChronicleEntryDoc
import com.example.model.SimulationState
import com.example.ui.theme.BrassEmblemGold
import com.example.ui.theme.ConstitutionalNavy
import com.example.ui.theme.SovereignSaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameShell(
  state: SimulationState,
  selectedTab: GameTab,
  selectedMapStateCode: String,
  chroniclesState: UiState<List<ChronicleEntryDoc>>,
  isSaving: Boolean,
  toastMessage: String?,
  onClearToast: () -> Unit,
  onSelectTab: (GameTab) -> Unit,
  onSelectMapState: (String) -> Unit,
  onAdvanceTurn: () -> Unit,
  onToggleFocus: (com.example.model.GovernanceFocus) -> Unit,
  onDeliverAddress: (String) -> Unit,
  onHoldPressConference: (String) -> Unit,
  onCallConfidenceVote: (Boolean) -> Unit,
  onSaveNow: (String?) -> Unit,
  onRunElection: (
    com.example.model.ElectionType,
    String,
    Double,
    String,
    List<String>,
  ) -> Unit,
  onTriggerPresidentsRule: (String) -> Unit,
  onIntroduceBill: (
    String,
    String,
    com.example.model.BillType,
    com.example.model.HouseType,
    Boolean,
    Boolean,
    Long,
  ) -> Unit,
  onAdvanceBillStage: (String, Int, Boolean) -> Unit,
  onAppointMinister: (String, String, String) -> Unit,
  onConductCabinetMeeting: (com.example.model.MinistryScope) -> Unit,
  onSubmitGrantRequest: (String, com.example.model.GrantCategory, Long, Int) -> Unit,
  onAdvanceGrantPipeline: (String, Boolean) -> Unit,
  onAttendFederalForum: (com.example.model.FederalForumType) -> Unit,
  onConductDiplomacy: (String, String) -> Unit,
  onUpdateCentralBudget: (Long, Long, Long, Long, Long) -> Unit,
  onUpdateStateBudget: (Long, Long, Long) -> Unit,
  onResolveCrisis: (String, String) -> Unit,
  onOpenPartyManagement: () -> Unit,
  onExitToLobby: () -> Unit,
) {
  var showChroniclesDialog by remember { mutableStateOf(false) }
  var showSaveAsDialog by remember { mutableStateOf(false) }
  var saveTitleInput by remember(state.saveName) { mutableStateOf(state.saveName) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(toastMessage) {
    if (toastMessage != null) {
      snackbarHostState.showSnackbar(toastMessage)
      onClearToast()
    }
  }

  // Handle system back cleanly between tabs/dialogs and lobby
  BackHandler {
    when {
      showChroniclesDialog -> showChroniclesDialog = false
      showSaveAsDialog -> showSaveAsDialog = false
      selectedTab != GameTab.DASHBOARD -> onSelectTab(GameTab.DASHBOARD)
      else -> onExitToLobby()
    }
  }

  if (showSaveAsDialog) {
    AlertDialog(
      onDismissRequest = { showSaveAsDialog = false },
      title = { Text("Save Campaign to Cloud") },
      text = {
        OutlinedTextField(
          value = saveTitleInput,
          onValueChange = { saveTitleInput = it },
          label = { Text("Save Slot Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(onClick = {
          onSaveNow(saveTitleInput.ifBlank { state.saveName })
          showSaveAsDialog = false
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showSaveAsDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showChroniclesDialog) {
    AlertDialog(
      onDismissRequest = { showChroniclesDialog = false },
      title = { Text("Constitutional Gazette & Chronicles") },
      text = {
        Box(modifier = Modifier.heightIn(max = 360.dp)) {
          when (chroniclesState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Error -> Text(chroniclesState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
              val entries = chroniclesState.data
              if (entries.isEmpty()) {
                Text("No Gazette milestones logged yet. Pass Bills, win Elections, or resolve Crises to record history.")
              } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(entries, key = { it.id }) { entry ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(10.dp)) {
                        Text("${entry.category} • ${entry.simulatedDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(entry.summary, style = MaterialTheme.typography.bodySmall)
                      }
                    }
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = { showChroniclesDialog = false }) { Text("Close") }
      },
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 700.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        Column {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = ConstitutionalNavy,
              titleContentColor = Color.White,
              navigationIconContentColor = Color.White,
              actionIconContentColor = Color.White,
            ),
            navigationIcon = {
              IconButton(
                onClick = onExitToLobby,
                modifier = Modifier.testTag("back_to_lobby_button"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Career Lobby")
              }
            },
            title = {
              Column {
                Text(
                  text = "${state.playerCareer.office.title} • ${state.formattedDate}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${state.playerParty.abbr} | LS ${state.coalitionLokSabhaSeats}/543 | Approval ${state.publicApprovalPct.toInt()}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = BrassEmblemGold,
                  maxLines = 1,
                )
              }
            },
            actions = {
              val hasPartyAlert = state.partyManagement.activeChallenge?.resolved == false ||
                state.partyManagement.rebelliousMembers.any {
                  it.rebellionRisk == com.example.model.RebellionRisk.OPEN_DEFIANCE ||
                    it.rebellionRisk == com.example.model.RebellionRisk.CRITICAL
                }
              IconButton(
                onClick = onOpenPartyManagement,
                modifier = Modifier.testTag("open_party_management_button"),
              ) {
                BadgedBox(
                  badge = {
                    if (hasPartyAlert) {
                      Badge(containerColor = SovereignSaffron)
                    }
                  },
                ) {
                  Icon(Icons.Filled.ManageAccounts, contentDescription = "Internal Party Management")
                }
              }
              IconButton(
                onClick = { showChroniclesDialog = true },
                modifier = Modifier.testTag("open_chronicles_button"),
              ) {
                Icon(Icons.Filled.HistoryEdu, contentDescription = "Constitutional Chronicles")
              }
              IconButton(
                onClick = { showSaveAsDialog = true },
                modifier = Modifier.testTag("open_save_dialog_button"),
              ) {
                Icon(Icons.Filled.Save, contentDescription = "Save Campaign")
              }
            },
          )
          // Breaking News Ticker Bar
          Surface(
            color = SovereignSaffron.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                "DISPATCH",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SovereignSaffron,
              )
              Text(
                text = state.lastActionBanner,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      },
      bottomBar = {
        if (!isWideScreen) {
          NavigationBar {
            GameTab.entries.forEach { tab ->
              val selected = selectedTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_tab_${tab.name}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isWideScreen) {
          NavigationRail {
            GameTab.entries.forEach { tab ->
              val selected = selectedTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          Box(
            modifier = Modifier
              .widthIn(max = 840.dp)
              .fillMaxSize()
              .align(Alignment.TopCenter),
          ) {
            when (selectedTab) {
              GameTab.DASHBOARD -> DashboardTab(
                state = state,
                onAdvanceTurn = onAdvanceTurn,
                onToggleFocus = onToggleFocus,
                onDeliverAddress = onDeliverAddress,
                onHoldPressConference = onHoldPressConference,
                onCallConfidenceVote = onCallConfidenceVote,
                onNavigateTab = onSelectTab,
                onOpenPartyManagement = onOpenPartyManagement,
                onSaveNow = { onSaveNow(null) },
                isSaving = isSaving,
              )
              GameTab.MAP_ELECTION -> MapElectionsTab(
                state = state,
                selectedStateCode = selectedMapStateCode,
                onSelectState = onSelectMapState,
                onRunElection = onRunElection,
                onTriggerPresidentsRule = onTriggerPresidentsRule,
              )
              GameTab.PARLIAMENT -> ParliamentTab(
                state = state,
                onIntroduceBill = onIntroduceBill,
                onAdvanceBillStage = onAdvanceBillStage,
                onQuestionHourAction = { msg -> onHoldPressConference(msg) },
              )
              GameTab.CABINET -> CabinetTab(
                state = state,
                onAppointMinister = onAppointMinister,
                onConductCabinetMeeting = onConductCabinetMeeting,
                onSubmitGrantRequest = onSubmitGrantRequest,
                onAdvanceGrantPipeline = onAdvanceGrantPipeline,
                onAttendFederalForum = onAttendFederalForum,
                onConductDiplomacy = onConductDiplomacy,
              )
              GameTab.BUDGET_MEDIA -> BudgetMediaTab(
                state = state,
                onUpdateCentralBudget = onUpdateCentralBudget,
                onUpdateStateBudget = onUpdateStateBudget,
                onResolveCrisis = onResolveCrisis,
                onHoldPressConference = onHoldPressConference,
              )
            }
          }
        }
      }
    }
  }
}

private fun tabIcon(tab: GameTab, selected: Boolean): ImageVector = when (tab) {
  GameTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
  GameTab.MAP_ELECTION -> if (selected) Icons.Filled.Map else Icons.Outlined.Map
  GameTab.PARLIAMENT -> if (selected) Icons.Filled.AccountBalance else Icons.Outlined.AccountBalance
  GameTab.CABINET -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
  GameTab.BUDGET_MEDIA -> if (selected) Icons.Filled.Assessment else Icons.Outlined.Assessment
}
