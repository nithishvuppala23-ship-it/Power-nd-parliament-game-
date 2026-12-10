package com.example.model

enum class GovernanceFocus {
  CENTRAL,
  STATE,
}

data class SimulationState(
  val saveId: String = "",
  val saveName: String = "New Campaign",
  val difficulty: DifficultyMode = DifficultyMode.COALITION,
  val historicalMode: Boolean = false,
  val historicalEraLabel: String = "Contemporary Republic",
  val turnNumber: Int = 1,
  val currentYear: Int = 2026,
  val currentMonth: Int = 4,
  val activeSession: ParliamentSession = ParliamentSession.BUDGET,
  val governanceFocus: GovernanceFocus = GovernanceFocus.CENTRAL,
  val playerCareer: PlayerCareer,
  val parties: List<PoliticalParty>,
  val states: List<IndiaState>,
  val constituencies: List<ConstituencySummary>,
  val centralMinistries: List<GovernmentDepartment>,
  val stateDepartments: List<GovernmentDepartment>,
  val bills: List<Bill>,
  val grantRequests: List<CentreStateGrantRequest>,
  val centralBudget: CentralBudget,
  val stateBudget: StateBudget,
  val activeCrises: List<PoliticalCrisis>,
  val mediaHeadlines: List<MediaHeadline>,
  val diplomaticPartners: List<DiplomaticPartner>,
  val lastElectionResult: ElectionResult? = null,
  val alliancePartyIds: List<String> = emptyList(),
  val coalitionStabilityPct: Double = 72.0,
  val publicApprovalPct: Double = 56.0,
  val lokSabhaSpeakerPartyAbbr: String = "RPF",
  val rajyaSabhaChairmanName: String = "Hon. Vice President",
  val leaderOfOppositionName: String = "Meera Kulkarni",
  val independenceAddressDeliveredYear: Int = 0,
  val caretakerGovernmentActive: Boolean = false,
  val partyManagement: PartyManagementState = PartyManagementState(),
  val lastActionBanner: String = "Sworn into constitutional duty. Review Parliament, Cabinet, and State briefings.",
) {
  val formattedDate: String
    get() {
      val monthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
      )
      val m = monthNames[(currentMonth - 1).coerceIn(0, 11)]
      return "$m $currentYear"
    }

  val playerParty: PoliticalParty
    get() = parties.firstOrNull { it.id == playerCareer.partyId } ?: parties.first()

  val homeState: IndiaState
    get() = states.firstOrNull { it.code == playerCareer.homeStateCode } ?: states.first()

  val coalitionLokSabhaSeats: Int
    get() {
      val alliedIds = (alliancePartyIds + playerCareer.partyId).toSet()
      return parties.filter { it.id in alliedIds }.sumOf { it.lokSabhaSeats }
    }

  val coalitionRajyaSabhaSeats: Int
    get() {
      val alliedIds = (alliancePartyIds + playerCareer.partyId).toSet()
      return parties.filter { it.id in alliedIds }.sumOf { it.rajyaSabhaSeats }
    }

  val canGovernCentre: Boolean
    get() = playerCareer.office == OfficeLevel.PRIME_MINISTER || playerCareer.office == OfficeLevel.UNION_MINISTER

  val canGovernState: Boolean
    get() = playerCareer.office == OfficeLevel.CHIEF_MINISTER || playerCareer.office == OfficeLevel.STATE_MINISTER ||
      playerCareer.office == OfficeLevel.PRIME_MINISTER
}
