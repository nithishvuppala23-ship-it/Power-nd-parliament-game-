package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampaignRepository
import com.example.data.CampaignSaveDoc
import com.example.data.ChronicleEntryDoc
import com.example.data.StateSnapshotCodec
import com.example.model.*
import com.example.simulation.IndiaSeedData
import com.example.simulation.PartyManagementEngine
import com.example.simulation.SimulationEngine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class GameTab(val label: String) {
  DASHBOARD("Dashboard"),
  MAP_ELECTION("Map & Polls"),
  PARLIAMENT("Parliament"),
  CABINET("Cabinet & States"),
  BUDGET_MEDIA("Budget & Crises"),
}

class GameViewModel(
  private val repository: CampaignRepository,
  private val currentUserId: String,
  private val userDisplayName: String,
) : ViewModel() {

  val savedCampaigns: StateFlow<UiState<List<CampaignSaveDoc>>> =
    repository.observeCampaigns(currentUserId)
      .map<List<CampaignSaveDoc>, UiState<List<CampaignSaveDoc>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing saved campaigns", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load saved campaigns"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val chronicles: StateFlow<UiState<List<ChronicleEntryDoc>>> =
    repository.observeChronicles(currentUserId)
      .map<List<ChronicleEntryDoc>, UiState<List<ChronicleEntryDoc>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing chronicles", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load chronicles"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _activeGame = MutableStateFlow<SimulationState?>(null)
  val activeGame: StateFlow<SimulationState?> = _activeGame.asStateFlow()

  private val _selectedTab = MutableStateFlow(GameTab.DASHBOARD)
  val selectedTab: StateFlow<GameTab> = _selectedTab.asStateFlow()

  private val _selectedMapStateCode = MutableStateFlow("MH")
  val selectedMapStateCode: StateFlow<String> = _selectedMapStateCode.asStateFlow()

  private val _showPartyScreen = MutableStateFlow(false)
  val showPartyScreen: StateFlow<Boolean> = _showPartyScreen.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureUserProfile(currentUserId, userDisplayName)
    }
  }

  fun selectTab(tab: GameTab) {
    _selectedTab.value = tab
    _showPartyScreen.value = false
  }

  fun openPartyScreen() {
    _showPartyScreen.value = true
  }

  fun closePartyScreen() {
    _showPartyScreen.value = false
  }

  fun selectMapState(code: String) {
    _selectedMapStateCode.value = code
  }

  fun clearToast() {
    _toastMessage.value = null
  }

  fun exitToCareerLobby() {
    _showPartyScreen.value = false
    _activeGame.value = null
    _selectedTab.value = GameTab.DASHBOARD
  }

  fun startNewCampaign(
    leaderName: String,
    customParty: PoliticalParty?,
    selectedExistingPartyId: String?,
    office: OfficeLevel,
    homeStateCode: String,
    difficulty: DifficultyMode,
    historicalMode: Boolean,
    saveName: String,
  ) {
    val sim = IndiaSeedData.createInitialSimulation(
      leaderName = leaderName.trim().ifBlank { userDisplayName.ifBlank { "Aarav Deshmukh" } },
      customParty = customParty,
      selectedExistingPartyId = selectedExistingPartyId,
      office = office,
      homeStateCode = homeStateCode,
      difficulty = difficulty,
      historicalMode = historicalMode,
      saveName = saveName,
    )
    _activeGame.value = sim
    _selectedMapStateCode.value = sim.homeState.code
    _selectedTab.value = GameTab.DASHBOARD
    saveCurrentCampaign(logTitle = "Campaign Inaugurated: ${office.title}", logCategory = "CONSTITUTION")
  }

  fun loadCampaign(doc: CampaignSaveDoc) {
    val decoded = StateSnapshotCodec.decode(doc)
    _activeGame.value = decoded
    _selectedMapStateCode.value = decoded.homeState.code
    _selectedTab.value = GameTab.DASHBOARD
    _toastMessage.value = "Loaded '${doc.saveName}' (${decoded.formattedDate})"
  }

  fun deleteCampaign(campaignId: String) {
    viewModelScope.launch {
      val res = repository.deleteCampaign(campaignId)
      _toastMessage.value = if (res.isSuccess) "Save slot deleted" else "Could not delete save slot"
    }
  }

  fun saveCurrentCampaign(
    customSaveName: String? = null,
    logTitle: String? = null,
    logCategory: String = "CONSTITUTION",
  ) {
    val current = _activeGame.value ?: return
    val toSave = if (customSaveName != null) current.copy(saveName = customSaveName) else current
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveCampaign(toSave, toSave.saveId)
      _isSaving.value = false
      result.onSuccess { newId ->
        _activeGame.value = _activeGame.value?.copy(saveId = newId, saveName = toSave.saveName)
        _toastMessage.value = "Saved '${toSave.saveName}' to cloud"
        if (logTitle != null) {
          repository.logChronicle(
            campaignId = newId,
            title = logTitle,
            category = logCategory,
            summary = toSave.lastActionBanner,
            simulatedDate = toSave.formattedDate,
          )
        }
      }.onFailure { err ->
        _toastMessage.value = "Cloud save failed: ${err.localizedMessage ?: "Check network"}"
      }
    }
  }

  fun advanceTurn() {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.advanceTurn(current)
    _activeGame.value = next
    if (next.turnNumber % 3 == 0 && next.saveId.isNotBlank()) {
      saveCurrentCampaign()
    }
  }

  fun toggleGovernanceFocus(focus: GovernanceFocus) {
    val current = _activeGame.value ?: return
    _activeGame.value = current.copy(
      governanceFocus = focus,
      lastActionBanner = if (focus == GovernanceFocus.CENTRAL) {
        "Switched briefing desk to Union Government (New Delhi)."
      } else {
        "Switched briefing desk to ${current.homeState.name} State Secretariat."
      },
    )
  }

  fun runElection(
    electionType: ElectionType,
    targetStateCode: String,
    campaignBudgetCrores: Double,
    manifestoFocus: String,
    invitedAllianceIds: List<String>,
  ) {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.runElection(
      state = current,
      electionType = electionType,
      targetStateCode = targetStateCode,
      campaignBudgetCrores = campaignBudgetCrores,
      manifestoFocus = manifestoFocus,
      invitedAllianceIds = invitedAllianceIds,
    )
    _activeGame.value = next
    if (next.saveId.isNotBlank()) {
      saveCurrentCampaign(
        logTitle = "${electionType.label} Verdict (${next.lastElectionResult?.turnoutPct ?: 60.0}% turnout)",
        logCategory = "ELECTION",
      )
    }
  }

  fun introduceBill(
    title: String,
    summary: String,
    billType: BillType,
    originHouse: HouseType,
    affectsFederal: Boolean,
    fundamentalRightsRisk: Boolean,
    costCrores: Long,
  ) {
    val current = _activeGame.value ?: return
    if (title.isBlank()) {
      _toastMessage.value = "Enter a valid Bill title."
      return
    }
    _activeGame.value = SimulationEngine.introduceBill(
      current, title, summary, billType, originHouse, affectsFederal, fundamentalRightsRisk, costCrores
    )
  }

  fun advanceBillStage(billId: String, amendmentsAdd: Int = 0, referToCommittee: Boolean = false) {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.advanceBillStage(current, billId, amendmentsAdd, referToCommittee)
    _activeGame.value = next
    val bill = next.bills.firstOrNull { it.id == billId }
    if (bill?.stage == LegislativeStage.IMPLEMENTED && next.saveId.isNotBlank()) {
      saveCurrentCampaign(logTitle = "Enacted Act: ${bill.title}", logCategory = "LEGISLATION")
    }
  }

  fun submitGrantRequest(
    title: String,
    category: GrantCategory,
    amountCrores: Long,
    costSharingCentrePct: Int,
  ) {
    val current = _activeGame.value ?: return
    if (title.isBlank()) {
      _toastMessage.value = "Enter a proposal title."
      return
    }
    _activeGame.value = SimulationEngine.submitGrantRequest(
      current, title, category, amountCrores, costSharingCentrePct
    )
  }

  fun advanceGrantPipeline(grantId: String, approve: Boolean) {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.advanceGrantPipeline(current, grantId, approve)
    _activeGame.value = next
    val g = next.grantRequests.firstOrNull { it.id == grantId }
    if (g?.stage == GrantStage.FUNDS_SANCTIONED && next.saveId.isNotBlank()) {
      saveCurrentCampaign(logTitle = "Sanctioned Grant: ${g.title}", logCategory = "CENTRE_STATE")
    }
  }

  fun appointMinister(departmentId: String, newMinisterName: String, partyAbbr: String) {
    val current = _activeGame.value ?: return
    if (newMinisterName.isBlank()) return
    val updatedCentral = current.centralMinistries.map {
      if (it.id == departmentId) it.copy(ministerName = newMinisterName.trim(), ministerPartyAbbr = partyAbbr) else it
    }
    val updatedState = current.stateDepartments.map {
      if (it.id == departmentId) it.copy(ministerName = newMinisterName.trim(), ministerPartyAbbr = partyAbbr) else it
    }
    _activeGame.value = current.copy(
      centralMinistries = updatedCentral,
      stateDepartments = updatedState,
      coalitionStabilityPct = (current.coalitionStabilityPct + 1.5).coerceAtMost(96.0),
      lastActionBanner = "Cabinet Portfolio Assigned: $newMinisterName ($partyAbbr) appointed.",
    )
  }

  fun conductCabinetMeeting(scope: MinistryScope) {
    val current = _activeGame.value ?: return
    val boost = 2
    val nextCentral = if (scope == MinistryScope.CENTRAL) {
      current.centralMinistries.map { it.copy(efficiencyPct = (it.efficiencyPct + boost).coerceAtMost(98)) }
    } else current.centralMinistries
    val nextState = if (scope == MinistryScope.STATE) {
      current.stateDepartments.map { it.copy(efficiencyPct = (it.efficiencyPct + boost).coerceAtMost(98)) }
    } else current.stateDepartments
    _activeGame.value = current.copy(
      centralMinistries = nextCentral,
      stateDepartments = nextState,
      coalitionStabilityPct = (current.coalitionStabilityPct + 1.8).coerceAtMost(96.0),
      lastActionBanner = "${if (scope == MinistryScope.CENTRAL) "Union" else current.homeState.name} Cabinet Meeting concluded: ministerial coordination +2%.",
    )
  }

  fun attendFederalForum(forum: FederalForumType) {
    val current = _activeGame.value ?: return
    _activeGame.value = current.copy(
      publicApprovalPct = (current.publicApprovalPct + 1.4).coerceAtMost(95.0),
      coalitionStabilityPct = (current.coalitionStabilityPct + 2.0).coerceAtMost(96.0),
      lastActionBanner = "${forum.label} (${forum.articleRef}): Cooperative federalism resolution adopted with Chief Ministers.",
    )
  }

  fun deliverAddress(addressTitle: String) {
    val current = _activeGame.value ?: return
    _activeGame.value = current.copy(
      publicApprovalPct = (current.publicApprovalPct + 2.2).coerceAtMost(95.0),
      independenceAddressDeliveredYear = current.currentYear,
      lastActionBanner = "$addressTitle delivered by ${current.playerCareer.leaderName}: policy vision broadcast nationwide.",
    )
  }

  fun triggerPresidentsRuleCheck(stateCode: String) {
    val current = _activeGame.value ?: return
    val target = current.states.firstOrNull { it.code == stateCode } ?: return
    if (target.isUnionTerritory) {
      _activeGame.value = current.copy(
        lastActionBanner = "Constitutional Rule: Article 356 applies to States; UTs follow Art. 239AA/239AB governance.",
      )
      return
    }
    if (target.stabilityPct >= 45.0) {
      _activeGame.value = current.copy(
        publicApprovalPct = (current.publicApprovalPct - 3.5).coerceAtLeast(10.0),
        lastActionBanner = "Bommai Judgment Check (Art. 356): Supreme Court & Governor block President's Rule in ${target.name}—constitutional machinery has NOT broken down (Stability ${target.stabilityPct.toInt()}%).",
      )
    } else {
      _activeGame.value = current.copy(
        states = current.states.map { if (it.code == stateCode) it.copy(presidentsRuleActive = true) else it },
        lastActionBanner = "Art. 356 invoked in ${target.name} on Governor's report; subject to Parliamentary ratification within 2 months.",
      )
    }
  }

  fun resolveCrisis(crisisId: String, optionId: String) {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.resolveCrisis(current, crisisId, optionId)
    _activeGame.value = next
    if (next.saveId.isNotBlank()) {
      saveCurrentCampaign(logTitle = "Crisis Resolution", logCategory = "CRISIS")
    }
  }

  fun updateCentralBudget(defence: Long, infra: Long, education: Long, health: Long, stateTransfers: Long) {
    val current = _activeGame.value ?: return
    _activeGame.value = SimulationEngine.updateCentralAllocations(current, defence, infra, education, health, stateTransfers)
  }

  fun updateStateBudget(welfare: Long, infra: Long, salaries: Long) {
    val current = _activeGame.value ?: return
    _activeGame.value = SimulationEngine.updateStateAllocations(current, welfare, infra, salaries)
  }

  fun conductDiplomacy(partnerId: String, actionType: String) {
    val current = _activeGame.value ?: return
    _activeGame.value = SimulationEngine.conductDiplomacy(current, partnerId, actionType)
  }

  fun callConfidenceVote(isNoConfidence: Boolean) {
    val current = _activeGame.value ?: return
    val next = SimulationEngine.triggerConfidenceVote(current, isNoConfidence)
    _activeGame.value = next
    if (next.saveId.isNotBlank()) {
      saveCurrentCampaign(
        logTitle = if (isNoConfidence) "No-Confidence Floor Test" else "Confidence Motion Vote",
        logCategory = "CONSTITUTION",
      )
    }
  }

  fun holdPressConference(topic: String) {
    val current = _activeGame.value ?: return
    val headline = MediaHeadline(
      id = "press_${current.turnNumber}_${current.mediaHeadlines.size}",
      outlet = "PIB & National Press Corps",
      channelType = MediaChannelType.TV_NEWS,
      headline = "${current.playerCareer.leaderName} fields tough press questions on $topic.",
      sentimentTag = if (current.publicApprovalPct > 52.0) "Favourable" else "Balanced",
      dateLabel = current.formattedDate,
    )
    _activeGame.value = current.copy(
      mediaHeadlines = (listOf(headline) + current.mediaHeadlines).take(8),
      publicApprovalPct = (current.publicApprovalPct + 0.9).coerceAtMost(95.0),
      lastActionBanner = "Press Conference on '$topic' concluded with national editors.",
    )
  }

  fun shiftPartyIdeology(newIdeology: PoliticalIdeology) {
    val current = _activeGame.value ?: return
    _activeGame.value = PartyManagementEngine.shiftIdeologicalLine(current, newIdeology)
  }

  fun setWhipPolicy(policy: WhipPolicy) {
    val current = _activeGame.value ?: return
    _activeGame.value = PartyManagementEngine.setWhipPolicy(current, policy)
  }

  fun negotiateWithRebel(rebelId: String, concessionType: String) {
    val current = _activeGame.value ?: return
    _activeGame.value = PartyManagementEngine.negotiateWithRebel(current, rebelId, concessionType)
  }

  fun suppressRebel(rebelId: String, suppressionType: String) {
    val current = _activeGame.value ?: return
    val next = PartyManagementEngine.suppressRebel(current, rebelId, suppressionType)
    _activeGame.value = next
    if (suppressionType == "EXPEL_MEMBER" && next.saveId.isNotBlank()) {
      saveCurrentCampaign(logTitle = "Party Disciplinary Expulsion", logCategory = "PARTY")
    }
  }

  fun negotiateFaction(factionId: String) {
    val current = _activeGame.value ?: return
    _activeGame.value = PartyManagementEngine.negotiateFaction(current, factionId)
  }

  fun suppressFaction(factionId: String) {
    val current = _activeGame.value ?: return
    _activeGame.value = PartyManagementEngine.suppressFaction(current, factionId)
  }

  fun resolveLeadershipChallenge(resolutionType: String) {
    val current = _activeGame.value ?: return
    val next = PartyManagementEngine.resolveLeadershipChallenge(current, resolutionType)
    _activeGame.value = next
    if (next.saveId.isNotBlank()) {
      saveCurrentCampaign(logTitle = "Party Leadership Challenge Resolved", logCategory = "PARTY")
    }
  }

  private companion object {
    const val TAG = "GameViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
