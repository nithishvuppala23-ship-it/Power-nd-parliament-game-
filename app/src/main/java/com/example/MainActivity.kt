package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CampaignRepository
import com.example.data.signOutUser
import com.example.ui.*
import com.example.ui.theme.PowerParliamentTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PowerParliamentTheme {
        AppRootNavigation()
      }
    }
  }
}

@Composable
fun AppRootNavigation(auth: FirebaseAuth = Firebase.auth) {
  var currentUser by remember { mutableStateOf(auth.currentUser) }

  DisposableEffect(auth) {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      currentUser = firebaseAuth.currentUser
    }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      onAuthSuccess = { currentUser = auth.currentUser },
    )
  } else {
    val uid = user.uid
    val displayName = user.displayName ?: user.email?.substringBefore('@') ?: "Statesperson"
    key(uid) {
      AuthenticatedCampaignHost(
        currentUserId = uid,
        userDisplayName = displayName,
      )
    }
  }
}

@Composable
private fun AuthenticatedCampaignHost(
  currentUserId: String,
  userDisplayName: String,
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val vm: GameViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        GameViewModel(
          repository = CampaignRepository(db),
          currentUserId = currentUserId,
          userDisplayName = userDisplayName,
        )
      }
    },
  )

  val activeGame by vm.activeGame.collectAsStateWithLifecycle()
  val savedCampaignsState by vm.savedCampaigns.collectAsStateWithLifecycle()
  val chroniclesState by vm.chronicles.collectAsStateWithLifecycle()
  val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
  val selectedMapStateCode by vm.selectedMapStateCode.collectAsStateWithLifecycle()
  val showPartyScreen by vm.showPartyScreen.collectAsStateWithLifecycle()
  val isSaving by vm.isSaving.collectAsStateWithLifecycle()
  val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

  val sim = activeGame
  if (sim == null) {
    CareerSetupScreen(
      userDisplayName = userDisplayName,
      savedCampaignsState = savedCampaignsState,
      onStartCampaign = vm::startNewCampaign,
      onLoadCampaign = vm::loadCampaign,
      onDeleteCampaign = vm::deleteCampaign,
      onSignOut = {
        signOutUser(credentialManager, scope)
      },
    )
  } else if (showPartyScreen) {
    PartyManagementScreen(
      state = sim,
      onShiftIdeology = vm::shiftPartyIdeology,
      onSetWhipPolicy = vm::setWhipPolicy,
      onNegotiateRebel = vm::negotiateWithRebel,
      onSuppressRebel = vm::suppressRebel,
      onNegotiateFaction = vm::negotiateFaction,
      onSuppressFaction = vm::suppressFaction,
      onResolveChallenge = vm::resolveLeadershipChallenge,
      onBack = vm::closePartyScreen,
    )
  } else {
    GameShell(
      state = sim,
      selectedTab = selectedTab,
      selectedMapStateCode = selectedMapStateCode,
      chroniclesState = chroniclesState,
      isSaving = isSaving,
      toastMessage = toastMessage,
      onClearToast = vm::clearToast,
      onSelectTab = vm::selectTab,
      onSelectMapState = vm::selectMapState,
      onAdvanceTurn = vm::advanceTurn,
      onToggleFocus = vm::toggleGovernanceFocus,
      onDeliverAddress = vm::deliverAddress,
      onHoldPressConference = vm::holdPressConference,
      onCallConfidenceVote = vm::callConfidenceVote,
      onSaveNow = { customTitle -> vm.saveCurrentCampaign(customSaveName = customTitle) },
      onRunElection = vm::runElection,
      onTriggerPresidentsRule = vm::triggerPresidentsRuleCheck,
      onIntroduceBill = vm::introduceBill,
      onAdvanceBillStage = vm::advanceBillStage,
      onAppointMinister = vm::appointMinister,
      onConductCabinetMeeting = vm::conductCabinetMeeting,
      onSubmitGrantRequest = vm::submitGrantRequest,
      onAdvanceGrantPipeline = vm::advanceGrantPipeline,
      onAttendFederalForum = vm::attendFederalForum,
      onConductDiplomacy = vm::conductDiplomacy,
      onUpdateCentralBudget = vm::updateCentralBudget,
      onUpdateStateBudget = vm::updateStateBudget,
      onResolveCrisis = vm::resolveCrisis,
      onOpenPartyManagement = vm::openPartyScreen,
      onExitToLobby = vm::exitToCareerLobby,
    )
  }
}
