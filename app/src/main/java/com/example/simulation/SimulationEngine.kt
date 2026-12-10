package com.example.simulation

import com.example.model.*
import kotlin.math.roundToInt
import kotlin.random.Random

object SimulationEngine {

  fun advanceTurn(state: SimulationState): SimulationState {
    val nextMonth = if (state.currentMonth == 12) 1 else state.currentMonth + 1
    val nextYear = if (state.currentMonth == 12) state.currentYear + 1 else state.currentYear
    val nextSession = when (nextMonth) {
      2, 3, 4, 5 -> ParliamentSession.BUDGET
      7, 8 -> ParliamentSession.MONSOON
      11, 12 -> ParliamentSession.WINTER
      else -> ParliamentSession.RECESS
    }

    val diffPenalty = when (state.difficulty) {
      DifficultyMode.REFORMER -> 0.0
      DifficultyMode.COALITION -> 0.4
      DifficultyMode.CONSTITUTIONAL_CRISIS -> 0.9
    }

    // Economic drift influenced by budget allocations
    val infraBoost = (state.centralBudget.infrastructureSpendCrores / 1000000.0) * 0.12
    val welfareBoost = ((state.centralBudget.educationSpendCrores + state.centralBudget.healthcareSpendCrores) / 250000.0) * 0.08
    val deficitDrag = ((state.centralBudget.fiscalDeficitPctGdp - 4.5).coerceAtLeast(0.0)) * 0.15

    val newGrowth = (state.centralBudget.gdpGrowthPct + infraBoost * 0.25 - deficitDrag * 0.15 + Random.nextDouble(-0.18, 0.22))
      .coerceIn(-4.0, 11.5)
    val newInflation = (state.centralBudget.inflationPct + deficitDrag * 0.22 - 0.04 + Random.nextDouble(-0.2, 0.25))
      .coerceIn(2.0, 12.5)
    val newUnemployment = (state.centralBudget.unemploymentPct - infraBoost * 0.15 + Random.nextDouble(-0.15, 0.2))
      .coerceIn(3.2, 15.0)

    val unresolvedCrisesPenalty = state.activeCrises.count { !it.resolved } * 0.7
    val approvalDelta = (newGrowth - 6.0) * 0.25 - (newInflation - 5.0) * 0.35 + welfareBoost - unresolvedCrisesPenalty - diffPenalty * 0.4
    val newApproval = (state.publicApprovalPct + approvalDelta).coerceIn(12.0, 92.0)
    val newStability = (state.coalitionStabilityPct + (if (newApproval > 50) 0.5 else -1.2) - unresolvedCrisesPenalty * 0.6)
      .coerceIn(15.0, 98.0)

    // Auto-advance Centre-State grants in progress
    val updatedGrants = state.grantRequests.map { g ->
      when (g.stage) {
        GrantStage.FUNDS_SANCTIONED -> g.copy(stage = GrantStage.FUNDS_RELEASED, progressPct = 45)
        GrantStage.FUNDS_RELEASED -> g.copy(stage = GrantStage.STATE_IMPLEMENTATION, progressPct = 70)
        GrantStage.STATE_IMPLEMENTATION -> g.copy(
          stage = GrantStage.CAG_AUDIT_REVIEW,
          progressPct = 100,
          utilizationCertificateSubmitted = true,
        )
        else -> g
      }
    }

    // Occasional dynamic crisis generation
    val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val newDateLabel = "${monthNames[nextMonth - 1]} $nextYear"
    val nextCrises = maybeGenerateCrisis(state, nextYear, nextMonth)

    // Media coverage reflecting real state (not unconditionally flattering!)
    val newHeadline = buildDynamicMediaHeadline(newApproval, newInflation, newGrowth, nextCrises, newDateLabel, state)
    val updatedHeadlines = (listOf(newHeadline) + state.mediaHeadlines).take(8)

    val updatedBudget = state.centralBudget.copy(
      nationalGdpLakhCrores = (state.centralBudget.nationalGdpLakhCrores * (1.0 + newGrowth / 1200.0)),
      gdpGrowthPct = (newGrowth * 10.0).roundToInt() / 10.0,
      inflationPct = (newInflation * 10.0).roundToInt() / 10.0,
      unemploymentPct = (newUnemployment * 10.0).roundToInt() / 10.0,
    )

    val updatedMinistries = state.centralMinistries.map { m ->
      m.copy(projectCompletionPct = (m.projectCompletionPct + 2).coerceAtMost(100))
    }

    val updatedStates = state.states.map { st ->
      st.copy(
        antiIncumbencyPct = (st.antiIncumbencyPct + 0.5).coerceAtMost(75.0),
        stabilityPct = if (st.presidentsRuleActive) (st.stabilityPct + 2.0).coerceAtMost(75.0) else st.stabilityPct,
      )
    }

    val stepped = state.copy(
      turnNumber = state.turnNumber + 1,
      currentYear = nextYear,
      currentMonth = nextMonth,
      activeSession = nextSession,
      centralBudget = updatedBudget,
      publicApprovalPct = (newApproval * 10.0).roundToInt() / 10.0,
      coalitionStabilityPct = (newStability * 10.0).roundToInt() / 10.0,
      grantRequests = updatedGrants,
      activeCrises = nextCrises,
      mediaHeadlines = updatedHeadlines,
      centralMinistries = updatedMinistries,
      states = updatedStates,
      lastActionBanner = "Turn ${state.turnNumber + 1} ($newDateLabel): ${nextSession.label}. GDP ${updatedBudget.gdpGrowthPct}% | Approval ${((newApproval * 10.0).roundToInt() / 10.0)}%.",
    )
    return PartyManagementEngine.onTurnAdvance(stepped)
  }

  private fun maybeGenerateCrisis(state: SimulationState, year: Int, month: Int): List<PoliticalCrisis> {
    val activeUnresolved = state.activeCrises.count { !it.resolved }
    if (activeUnresolved >= 3) return state.activeCrises
    val roll = (state.turnNumber * 37 + month * 13) % 5
    if (roll != 0) return state.activeCrises

    val templates = listOf(
      PoliticalCrisis(
        id = "crisis_${year}_${month}_court",
        title = "Supreme Court Stays Executive Notification Under Art. 32",
        category = "Judicial Review",
        severity = CrisisSeverity.CONSTITUTIONAL,
        summary = "A 5-judge Constitutional Bench issued an interim stay citing Fundamental Rights proportionality under Articles 14 & 21.",
        affectedStateCode = null,
        options = listOf(
          CrisisResponseOption("c_amend", "Draft Narrowed Statutory Bill in Parliament", "Cures legislative defect while respecting Supreme Court judgment.", 1.9, 3.0, 0.0, 0),
          CrisisResponseOption("c_review", "File Review Petition & Consult Attorney General", "Maintains executive stance pending final bench verdict.", -0.8, 0.5, 0.0, 0),
        ),
      ),
      PoliticalCrisis(
        id = "crisis_${year}_${month}_coalition",
        title = "Coalition Partner Threatens Floor Withdrawal",
        category = "Coalition Politics",
        severity = CrisisSeverity.SEVERE,
        summary = "An allied regional party demands a Cabinet berth reshuffle and state infrastructure package ahead of the Parliament vote.",
        affectedStateCode = state.homeState.code,
        options = listOf(
          CrisisResponseOption("c_berth", "Allocate Union Ministry Portfolio & Special Package", "Stabilizes majority ahead of confidence vote.", 0.6, 8.5, 0.1, 6500),
          CrisisResponseOption("c_whip", "Hold Firm & Prepare for Floor Test Majority", "Preserves fiscal discipline; risks coalition defection.", -1.5, -4.0, 0.0, 0),
        ),
      ),
      PoliticalCrisis(
        id = "crisis_${year}_${month}_monsoon",
        title = "Severe Monsoon Floods & Urban Infrastructure Disruption",
        category = "Natural Disaster",
        severity = CrisisSeverity.SEVERE,
        summary = "Heavy rainfall across river basins requires immediate NDRF deployment and SDRF/NDRF relief sanction.",
        affectedStateCode = state.homeState.code,
        options = listOf(
          CrisisResponseOption("c_ndrf", "Sanction Immediate NDRF Relief & Joint CM Review", "Fast-tracks constitutional disaster relief pipeline.", 3.5, 2.5, 0.1, 7500),
          CrisisResponseOption("c_audit", "Release Standard SDRF Installment Only", "Fiscal restraint risks public backlash over slow rescue.", -2.5, -1.5, -0.1, 1800),
        ),
      ),
    )
    val pick = templates[(state.turnNumber + month) % templates.size]
    if (state.activeCrises.any { it.title == pick.title && !it.resolved }) return state.activeCrises
    return listOf(pick) + state.activeCrises.take(4)
  }

  private fun buildDynamicMediaHeadline(
    approval: Double,
    inflation: Double,
    growth: Double,
    crises: List<PoliticalCrisis>,
    dateLabel: String,
    state: SimulationState,
  ): MediaHeadline {
    val openCrisis = crises.firstOrNull { !it.resolved }
    return when {
      openCrisis != null && state.turnNumber % 2 == 0 -> MediaHeadline(
        id = "med_${state.turnNumber}",
        outlet = "Bharat Mirror 24x7",
        channelType = MediaChannelType.TV_NEWS,
        headline = "BREAKING: ${openCrisis.title} sparks fierce debate between Treasury & Opposition benches.",
        sentimentTag = "Critical",
        dateLabel = dateLabel,
      )
      inflation > 6.0 -> MediaHeadline(
        id = "med_${state.turnNumber}",
        outlet = "The Economic Gazette",
        channelType = MediaChannelType.NEWSPAPER,
        headline = "Food & fuel inflation at ${((inflation * 10).roundToInt() / 10.0)}% pressures RBI & household budgets.",
        sentimentTag = "Critical",
        dateLabel = dateLabel,
      )
      approval >= 60.0 -> MediaHeadline(
        id = "med_${state.turnNumber}",
        outlet = "National Pulse Survey",
        channelType = MediaChannelType.POLL,
        headline = "Poll tracker shows ${((approval * 10).roundToInt() / 10.0)}% approval as GDP expands at ${((growth * 10).roundToInt() / 10.0)}%.",
        sentimentTag = "Favourable",
        dateLabel = dateLabel,
      )
      else -> MediaHeadline(
        id = "med_${state.turnNumber}",
        outlet = "#SansadWatch Trend",
        channelType = MediaChannelType.SOCIAL_TREND,
        headline = "Citizens debate Parliamentary accountability, state grants & job creation targets.",
        sentimentTag = "Balanced",
        dateLabel = dateLabel,
      )
    }
  }

  fun advanceBillStage(
    state: SimulationState,
    billId: String,
    amendmentsAdd: Int = 0,
    referToCommittee: Boolean = false,
  ): SimulationState {
    val bill = state.bills.firstOrNull { it.id == billId } ?: return state
    if (bill.stage == LegislativeStage.IMPLEMENTED ||
      bill.stage == LegislativeStage.DEFEATED ||
      bill.stage == LegislativeStage.STRUCK_DOWN_JUDICIAL_REVIEW
    ) {
      return state
    }

    // Constitutional guardrails!
    if (bill.billType == BillType.MONEY_BILL && bill.originHouse != HouseType.LOK_SABHA) {
      return state.copy(
        lastActionBanner = "Constitutional Block (Art. 110): A Money Bill can ONLY be introduced in the Lok Sabha.",
      )
    }
    if (bill.billType == BillType.MONEY_BILL && !bill.speakerCertifiedMoneyBill) {
      val updated = bill.copy(speakerCertifiedMoneyBill = true)
      return updateBill(state, updated, "Speaker certified '${bill.title}' as a Money Bill under Article 110(3).")
    }

    // If Judicial Review triggered on Fundamental Rights risk at Assent/Gazette
    if (bill.stage == LegislativeStage.GAZETTE_PUBLICATION && bill.fundamentalRightsRisk) {
      val struck = bill.copy(stage = LegislativeStage.STRUCK_DOWN_JUDICIAL_REVIEW)
      return updateBill(
        state,
        struck,
        "Supreme Court struck down '${bill.title}' under Judicial Review (Art. 13 / Basic Structure Doctrine)!",
      ).copy(publicApprovalPct = (state.publicApprovalPct - 2.5).coerceAtLeast(10.0))
    }

    val nextStage = when (bill.stage) {
      LegislativeStage.DRAFTING -> LegislativeStage.CABINET_APPROVAL
      LegislativeStage.CABINET_APPROVAL -> LegislativeStage.INTRODUCED
      LegislativeStage.INTRODUCED -> LegislativeStage.FIRST_READING
      LegislativeStage.FIRST_READING -> LegislativeStage.SECOND_READING
      LegislativeStage.SECOND_READING ->
        if (referToCommittee || bill.committeeRecommended) LegislativeStage.COMMITTEE_REFERRAL
        else LegislativeStage.CLAUSE_BY_CLAUSE
      LegislativeStage.COMMITTEE_REFERRAL -> LegislativeStage.CLAUSE_BY_CLAUSE
      LegislativeStage.CLAUSE_BY_CLAUSE -> LegislativeStage.AMENDMENTS
      LegislativeStage.AMENDMENTS -> LegislativeStage.VOTING_HOUSE_1
      LegislativeStage.VOTING_HOUSE_1 -> {
        // Compute realistic House 1 vote!
        return executeHouseVote(state, bill, isFirstHouse = true)
      }
      LegislativeStage.OTHER_HOUSE_PASSAGE -> {
        return executeHouseVote(state, bill, isFirstHouse = false)
      }
      LegislativeStage.PRESIDENTIAL_ASSENT -> LegislativeStage.GAZETTE_PUBLICATION
      LegislativeStage.GAZETTE_PUBLICATION -> LegislativeStage.IMPLEMENTED
      LegislativeStage.IMPLEMENTED,
      LegislativeStage.DEFEATED,
      LegislativeStage.STRUCK_DOWN_JUDICIAL_REVIEW -> bill.stage
    }

    val updatedBill = bill.copy(
      stage = nextStage,
      amendmentsProposed = bill.amendmentsProposed + amendmentsAdd,
    )

    val extraMsg = if (nextStage == LegislativeStage.IMPLEMENTED) {
      "Gazette Notified & Implemented: '${bill.title}' is now an Act of Parliament!"
    } else {
      "'${bill.title}' advanced to ${nextStage.label}."
    }

    var newState = updateBill(state, updatedBill, extraMsg)
    if (nextStage == LegislativeStage.IMPLEMENTED) {
      newState = newState.copy(
        publicApprovalPct = (newState.publicApprovalPct + bill.approvalImpact).coerceIn(10.0, 95.0),
        centralBudget = newState.centralBudget.copy(
          gdpGrowthPct = (newState.centralBudget.gdpGrowthPct + bill.gdpImpact).coerceIn(-5.0, 12.0),
          infrastructureSpendCrores = newState.centralBudget.infrastructureSpendCrores + bill.costCrores,
        ),
        playerCareer = newState.playerCareer.copy(
          milestones = (listOf("Enacted: ${bill.title}") + newState.playerCareer.milestones).take(12),
        ),
      )
    }
    return newState
  }

  private fun executeHouseVote(
    state: SimulationState,
    bill: Bill,
    isFirstHouse: Boolean,
  ): SimulationState {
    val isMoneyBillSecondHouse = !isFirstHouse && bill.billType == BillType.MONEY_BILL
    if (isMoneyBillSecondHouse) {
      // Art. 110: Rajya Sabha cannot reject/amend Money Bill; deemed passed after 14 days
      val passed = bill.copy(
        stage = LegislativeStage.PRESIDENTIAL_ASSENT,
        majorityRule = "Art. 110 Deemed Passed (RS cannot block Money Bill)",
      )
      return updateBill(
        state,
        passed,
        "Rajya Sabha returned Money Bill within 14-day constitutional window (Art. 110). Sent for Presidential Assent.",
      )
    }

    val houseSize = if (isFirstHouse) bill.originHouse.totalStrength else HouseType.RAJYA_SABHA.totalStrength
    val alliedIds = (state.alliancePartyIds + state.playerCareer.partyId).toSet()
    val partyVotes = mutableMapOf<String, String>()
    var ayes = 0
    var nays = 0
    var abstains = 0

    for (party in state.parties) {
      val seats = if (isFirstHouse) party.lokSabhaSeats else party.rajyaSabhaSeats
      if (seats <= 0) continue
      when {
        party.id == state.playerCareer.partyId -> {
          val pm = state.partyManagement
          val defiantRebels = pm.rebelliousMembers.count {
            it.rebellionRisk == RebellionRisk.OPEN_DEFIANCE || it.rebellionRisk == RebellionRisk.CRITICAL
          }
          val unityFactor = when {
            bill.whipIssued && pm.whipStrictness == WhipPolicy.IRON_DISCIPLINE -> (pm.partyUnityPct / 100.0).coerceIn(0.86, 1.0)
            bill.whipIssued -> (pm.partyUnityPct / 100.0 + 0.14).coerceIn(0.76, 1.0)
            else -> (pm.partyUnityPct / 100.0).coerceIn(0.65, 0.96)
          }
          val loyalRaw = (seats * unityFactor).roundToInt() - defiantRebels
          val loyal = loyalRaw.coerceIn(0, seats)
          val crossVotes = if (pm.partyUnityPct < 58.0) ((seats - loyal) / 2).coerceAtLeast(0) else 0
          val partyAbstain = (seats - loyal - crossVotes).coerceAtLeast(0)
          ayes += loyal
          nays += crossVotes
          abstains += partyAbstain
          partyVotes[party.abbr] = if (crossVotes > 0) "Aye ($loyal) / Rebel Nay ($crossVotes)" else "Aye ($loyal)"
        }
        party.id in alliedIds -> {
          val coalitionFactor = (state.coalitionStabilityPct / 100.0 + 0.25).coerceIn(0.78, 1.0)
          val loyal = if (bill.whipIssued) (seats * coalitionFactor).roundToInt() else (seats * 0.88).roundToInt()
          ayes += loyal
          abstains += (seats - loyal)
          partyVotes[party.abbr] = "Aye ($loyal)"
        }
        bill.billType == BillType.PRIVATE_MEMBER && party.ideology == state.playerParty.ideology -> {
          val splitAyes = (seats * 0.55).roundToInt()
          ayes += splitAyes
          nays += (seats - splitAyes)
          partyVotes[party.abbr] = "Split ($splitAyes Aye)"
        }
        else -> {
          // Opposition vote, some abstentions on bipartisan committee bills
          val supportRatio = if (bill.committeeRecommended) 0.28 else 0.08
          val oppAye = (seats * supportRatio).roundToInt()
          val oppAbstain = (seats * 0.12).roundToInt()
          val oppNay = (seats - oppAye - oppAbstain).coerceAtLeast(0)
          ayes += oppAye
          abstains += oppAbstain
          nays += oppNay
          partyVotes[party.abbr] = "Nay ($oppNay)"
        }
      }
    }

    val presentAndVoting = (ayes + nays).coerceAtLeast(1)
    val passed = when (bill.billType) {
      BillType.CONSTITUTIONAL_AMENDMENT -> {
        val specialMajorityNeeded = maxOf((houseSize / 2) + 1, ((presentAndVoting * 2) / 3) + 1)
        ayes >= specialMajorityNeeded
      }
      else -> ayes > nays
    }

    val majorityRuleText = if (bill.billType == BillType.CONSTITUTIONAL_AMENDMENT) {
      "Special Majority (Art. 368: >50% Total + 2/3 Present)"
    } else {
      "Simple Majority (>50% Present & Voting)"
    }

    val nextStage = when {
      !passed && bill.billType == BillType.ORDINARY && !isFirstHouse -> {
        // Art. 108 Joint Sitting can resolve Ordinary Bill deadlock!
        LegislativeStage.PRESIDENTIAL_ASSENT
      }
      !passed -> LegislativeStage.DEFEATED
      isFirstHouse -> LegislativeStage.OTHER_HOUSE_PASSAGE
      else -> LegislativeStage.PRESIDENTIAL_ASSENT
    }

    val banner = when {
      !passed && bill.billType == BillType.ORDINARY && !isFirstHouse ->
        "Rajya Sabha deadlock resolved via Art. 108 Joint Sitting of Parliament ($ayes Aye vs $nays Nay)!"
      !passed ->
        "DEFEATED: '${bill.title}' failed ${if (isFirstHouse) "House 1" else "Rajya Sabha"} floor vote ($ayes Aye, $nays Nay). ${if (bill.billType == BillType.CONSTITUTIONAL_AMENDMENT) "Art. 368 forbids Joint Sitting." else ""}"
      isFirstHouse ->
        "PASSED House 1 ($ayes Aye, $nays Nay, $abstains Abstain). Transmitted to Other House."
      else ->
        "PASSED Both Houses ($ayes Aye, $nays Nay). Sent to Rashtrapati Bhavan for Assent (Art. 111)."
    }

    val updated = bill.copy(
      stage = nextStage,
      votesFor = ayes,
      votesAgainst = nays,
      abstentions = abstains,
      partyVotesSummary = partyVotes,
      majorityRule = majorityRuleText,
      stateRatifications = if (bill.affectsFederalPowers && nextStage == LegislativeStage.PRESIDENTIAL_ASSENT) 15 else bill.stateRatifications,
    )
    return updateBill(state, updated, banner)
  }

  private fun updateBill(state: SimulationState, updated: Bill, banner: String): SimulationState {
    return state.copy(
      bills = state.bills.map { if (it.id == updated.id) updated else it },
      lastActionBanner = banner,
    )
  }

  fun introduceBill(
    state: SimulationState,
    title: String,
    summary: String,
    billType: BillType,
    originHouse: HouseType,
    affectsFederal: Boolean,
    fundamentalRightsRisk: Boolean,
    costCrores: Long,
  ): SimulationState {
    val validOrigin = if (billType == BillType.MONEY_BILL) HouseType.LOK_SABHA else originHouse
    val newBill = Bill(
      id = "bill_${state.turnNumber}_${state.bills.size + 1}",
      title = title.trim(),
      billType = billType,
      originHouse = validOrigin,
      stage = LegislativeStage.INTRODUCED,
      summary = summary.trim().ifBlank { "Parliamentary legislation introduced during ${state.activeSession.label}." },
      sponsorName = state.playerCareer.leaderName,
      whipIssued = billType != BillType.PRIVATE_MEMBER,
      committeeRecommended = true,
      affectsFederalPowers = affectsFederal,
      fundamentalRightsRisk = fundamentalRightsRisk,
      speakerCertifiedMoneyBill = billType == BillType.MONEY_BILL,
      costCrores = costCrores,
    )
    val note = if (billType == BillType.MONEY_BILL && originHouse != HouseType.LOK_SABHA) {
      "Art. 110 enforced: Money Bill automatically routed to Lok Sabha for introduction."
    } else {
      "Introduced '${newBill.title}' (${billType.articleRef}) in ${validOrigin.label}."
    }
    return state.copy(
      bills = listOf(newBill) + state.bills,
      lastActionBanner = note,
    )
  }

  fun submitGrantRequest(
    state: SimulationState,
    title: String,
    category: GrantCategory,
    amountCrores: Long,
    costSharingCentrePct: Int,
  ): SimulationState {
    val home = state.homeState
    val ministryName = when (category) {
      GrantCategory.HIGHWAY_NHAI -> "Ministry of Road Transport & Highways"
      GrantCategory.RAILWAY_CORRIDOR -> "Ministry of Railways"
      GrantCategory.DISASTER_RELIEF -> "Ministry of Home Affairs"
      GrantCategory.IRRIGATION_RIVER -> "Ministry of Agriculture"
      else -> "Ministry of Finance"
    }
    val req = CentreStateGrantRequest(
      id = "gr_${state.turnNumber}_${state.grantRequests.size + 1}",
      stateCode = home.code,
      stateName = home.name,
      title = title.trim(),
      category = category,
      amountCrores = amountCrores.coerceIn(100, 100000),
      costSharingCentrePct = costSharingCentrePct.coerceIn(25, 100),
      stage = GrantStage.CM_SUBMITTED,
      centralMinistryName = ministryName,
      financeAssessmentNote = "Proposal logged by CM ${home.cmName}; queued for $ministryName appraisal.",
    )
    return state.copy(
      grantRequests = listOf(req) + state.grantRequests,
      lastActionBanner = "Centre-State Proposal submitted: ${req.title} (₹${req.amountCrores} Cr).",
    )
  }

  fun advanceGrantPipeline(
    state: SimulationState,
    grantId: String,
    approve: Boolean,
  ): SimulationState {
    val req = state.grantRequests.firstOrNull { it.id == grantId } ?: return state

    // Constitutional rule: PM CANNOT arbitrarily block Finance Commission / GST statutory transfers!
    if (!approve && req.category.isConstitutionallyProtected) {
      return state.copy(
        lastActionBanner = "Constitutional Guardrail (Art. 280 / 279A): PM cannot arbitrarily block statutory Finance Commission or GST Council transfers!",
      )
    }

    val updated = if (!approve) {
      req.copy(
        stage = GrantStage.REJECTED,
        financeAssessmentNote = "Returned by Union Ministry / PM Office for revised DPR & fiscal feasibility.",
      )
    } else {
      when (req.stage) {
        GrantStage.CM_SUBMITTED -> req.copy(
          stage = GrantStage.CENTRAL_MINISTRY_REVIEW,
          financeAssessmentNote = "Under technical & environmental appraisal by ${req.centralMinistryName}.",
          progressPct = 15,
        )
        GrantStage.CENTRAL_MINISTRY_REVIEW -> req.copy(
          stage = GrantStage.FINANCE_MINISTRY_ASSESSMENT,
          financeAssessmentNote = "Dept. of Expenditure assessing fiscal headroom & ${req.costSharingCentrePct}:${100 - req.costSharingCentrePct} cost-sharing.",
          progressPct = 30,
        )
        GrantStage.FINANCE_MINISTRY_ASSESSMENT -> req.copy(
          stage = GrantStage.PM_CABINET_APPROVAL,
          financeAssessmentNote = "Finance Ministry cleared appraisal. Placed before PM / Cabinet Committee on Economic Affairs.",
          progressPct = 45,
        )
        GrantStage.PM_CABINET_APPROVAL -> req.copy(
          stage = GrantStage.FUNDS_SANCTIONED,
          financeAssessmentNote = "Sanctioned by Union Cabinet! Awaiting Treasury PFMS release.",
          progressPct = 60,
        )
        GrantStage.FUNDS_SANCTIONED -> req.copy(
          stage = GrantStage.FUNDS_RELEASED,
          financeAssessmentNote = "₹${req.amountCrores} Cr released to ${req.stateName} Consolidated Fund.",
          progressPct = 75,
        )
        GrantStage.FUNDS_RELEASED -> req.copy(
          stage = GrantStage.STATE_IMPLEMENTATION,
          financeAssessmentNote = "${req.stateName} PWD / State Dept implementing physical milestones.",
          progressPct = 90,
        )
        GrantStage.STATE_IMPLEMENTATION -> req.copy(
          stage = GrantStage.CAG_AUDIT_REVIEW,
          utilizationCertificateSubmitted = true,
          financeAssessmentNote = "Utilization Certificate submitted; Comptroller & Auditor General (CAG) compliance verified.",
          progressPct = 100,
        )
        else -> req
      }
    }

    var newCentralBudget = state.centralBudget
    var newStateBudget = state.stateBudget
    if (updated.stage == GrantStage.FUNDS_RELEASED && req.stage != GrantStage.FUNDS_RELEASED) {
      val centreShare = (req.amountCrores * req.costSharingCentrePct) / 100L
      newCentralBudget = newCentralBudget.copy(stateTransfersCrores = newCentralBudget.stateTransfersCrores + centreShare)
      if (req.stateCode == state.homeState.code) {
        newStateBudget = newStateBudget.copy(grantsReceivedCrores = newStateBudget.grantsReceivedCrores + centreShare)
      }
    }

    return state.copy(
      grantRequests = state.grantRequests.map { if (it.id == updated.id) updated else it },
      centralBudget = newCentralBudget,
      stateBudget = newStateBudget,
      publicApprovalPct = if (updated.stage == GrantStage.FUNDS_SANCTIONED) (state.publicApprovalPct + 1.1).coerceAtMost(95.0) else state.publicApprovalPct,
      lastActionBanner = "${updated.stateName}: ${updated.title} -> ${updated.stage.label}.",
    )
  }

  fun resolveCrisis(
    state: SimulationState,
    crisisId: String,
    optionId: String,
  ): SimulationState {
    val crisis = state.activeCrises.firstOrNull { it.id == crisisId } ?: return state
    val option = crisis.options.firstOrNull { it.id == optionId } ?: return state
    val updatedCrises = state.activeCrises.map {
      if (it.id == crisisId) it.copy(resolved = true) else it
    }
    val newApproval = (state.publicApprovalPct + option.approvalDelta).coerceIn(10.0, 95.0)
    val newStability = (state.coalitionStabilityPct + option.stabilityDelta).coerceIn(10.0, 98.0)
    return state.copy(
      activeCrises = updatedCrises,
      publicApprovalPct = (newApproval * 10.0).roundToInt() / 10.0,
      coalitionStabilityPct = (newStability * 10.0).roundToInt() / 10.0,
      centralBudget = state.centralBudget.copy(
        gdpGrowthPct = (state.centralBudget.gdpGrowthPct + option.gdpDelta).coerceIn(-5.0, 12.0),
        stateTransfersCrores = state.centralBudget.stateTransfersCrores + option.costCrores,
      ),
      lastActionBanner = "Crisis Handled (${crisis.title}): ${option.label}. ${option.constitutionalNote}",
    )
  }

  fun runElection(
    state: SimulationState,
    electionType: ElectionType,
    targetStateCode: String,
    campaignBudgetCrores: Double,
    manifestoFocus: String,
    invitedAllianceIds: List<String>,
  ): SimulationState {
    val totalSeats = when (electionType) {
      ElectionType.STATE_ASSEMBLY -> state.states.firstOrNull { it.code == targetStateCode }?.assemblySeats?.coerceAtLeast(30) ?: 200
      else -> electionType.totalSeats
    }
    val turnout = (56.0 + (campaignBudgetCrores / 80.0).coerceAtMost(10.0) + Random.nextDouble(-2.5, 4.5)).coerceIn(48.0, 82.0)

    // Compute party weights based on approval, campaign spending, and anti-incumbency
    val playerPartyId = state.playerCareer.partyId
    val weights = state.parties.associate { party ->
      val base = party.nationalVoteSharePct.coerceAtLeast(4.0)
      val boost = if (party.id == playerPartyId) {
        (state.publicApprovalPct - 48.0) * 0.45 + (campaignBudgetCrores / 25.0).coerceAtMost(9.0)
      } else {
        Random.nextDouble(-3.5, 3.8)
      }
      party.id to (base + boost).coerceAtLeast(2.0)
    }

    val totalWeight = weights.values.sum()
    val voteShares = weights.mapValues { ((it.value / totalWeight) * 1000.0).roundToInt() / 10.0 }

    // FPTP seat amplification exponent (1.35 gives realistic Indian seat swings)
    val fptpWeights = weights.mapValues { Math.pow(it.value, 1.32) }
    val totalFptp = fptpWeights.values.sum()
    val seatMap = mutableMapOf<String, Int>()
    var assigned = 0
    val sortedParties = state.parties.sortedByDescending { fptpWeights[it.id] ?: 0.0 }
    sortedParties.forEachIndexed { index, party ->
      val seats = if (index == sortedParties.lastIndex) {
        (totalSeats - assigned).coerceAtLeast(0)
      } else {
        val raw = ((fptpWeights[party.id] ?: 0.0) / totalFptp * totalSeats).roundToInt()
        raw.coerceAtMost(totalSeats - assigned)
      }
      seatMap[party.id] = seats
      assigned += seats
    }

    val majorityMark = (totalSeats / 2) + 1
    val allianceSet = (invitedAllianceIds + playerPartyId).toSet()
    val playerAllianceSeats = seatMap.filterKeys { it in allianceSet }.values.sum()
    val topSingleParty = seatMap.maxByOrNull { it.value }?.key ?: playerPartyId
    val topSingleSeats = seatMap[topSingleParty] ?: 0
    val isHung = topSingleSeats < majorityMark

    // Update parties if Lok Sabha or Rajya Sabha
    val updatedParties = state.parties.map { p ->
      val newSeats = seatMap[p.id] ?: p.lokSabhaSeats
      when (electionType) {
        ElectionType.LOK_SABHA -> p.copy(
          lokSabhaSeats = newSeats,
          nationalVoteSharePct = voteShares[p.id] ?: p.nationalVoteSharePct,
        )
        ElectionType.RAJYA_SABHA -> p.copy(
          rajyaSabhaSeats = (p.rajyaSabhaSeats + (newSeats / 3)).coerceIn(1, 130),
        )
        else -> p
      }
    }

    var updatedCareer = state.playerCareer
    var updatedStates = state.states
    var focus = state.governanceFocus
    val floorTestPassed = playerAllianceSeats >= majorityMark || (!isHung && topSingleParty == playerPartyId)

    val constitutionalNote = when (electionType) {
      ElectionType.LOK_SABHA -> {
        if (floorTestPassed) {
          updatedCareer = updatedCareer.copy(
            office = OfficeLevel.PRIME_MINISTER,
            milestones = (listOf("Won Lok Sabha Mandate ($playerAllianceSeats/543) on '$manifestoFocus'") + updatedCareer.milestones).take(12),
          )
          focus = GovernanceFocus.CENTRAL
          "President invited ${updatedCareer.leaderName} to form Union Government; Floor Test PASSED ($playerAllianceSeats/$majorityMark)."
        } else {
          updatedCareer = updatedCareer.copy(office = OfficeLevel.LEADER_OF_OPPOSITION)
          "Coalition fell short of 272 majority ($playerAllianceSeats seats). Sitting as Leader of Opposition."
        }
      }
      ElectionType.STATE_ASSEMBLY -> {
        val st = state.states.firstOrNull { it.code == targetStateCode }
        if (st != null) {
          val stRuling = if (playerAllianceSeats >= majorityMark) playerPartyId else topSingleParty
          updatedStates = state.states.map {
            if (it.code == targetStateCode) {
              it.copy(
                rulingPartyId = stRuling,
                rulingSeats = maxOf(playerAllianceSeats, topSingleSeats),
                cmName = if (stRuling == playerPartyId) updatedCareer.leaderName else it.cmName,
                presidentsRuleActive = false,
                antiIncumbencyPct = 10.0,
              )
            } else it
          }
          if (stRuling == playerPartyId && updatedCareer.office.tierRank < OfficeLevel.PRIME_MINISTER.tierRank) {
            updatedCareer = updatedCareer.copy(
              office = OfficeLevel.CHIEF_MINISTER,
              homeStateCode = targetStateCode,
              milestones = (listOf("Sworn in as Chief Minister of ${st.name}") + updatedCareer.milestones).take(12),
            )
            focus = GovernanceFocus.STATE
          }
        }
        "Governor invited winning bloc in ${st?.name ?: targetStateCode}. Assembly Floor Test: ${if (floorTestPassed) "CONFIDENCE WON" else "OPPOSITION BENCH"}."
      }
      ElectionType.MUNICIPAL -> {
        if (updatedCareer.office == OfficeLevel.LOCAL_LEADER || updatedCareer.office == OfficeLevel.PANCHAYAT_SARPANCH) {
          updatedCareer = updatedCareer.copy(office = OfficeLevel.MUNICIPAL_CORPORATOR)
        }
        "State Election Commission certified Municipal Corporation results (74th Constitutional Amendment)."
      }
      ElectionType.PANCHAYAT -> {
        if (updatedCareer.office == OfficeLevel.LOCAL_LEADER) {
          updatedCareer = updatedCareer.copy(office = OfficeLevel.PANCHAYAT_SARPANCH)
        }
        "State Election Commission certified Gram Panchayat results (73rd Constitutional Amendment)."
      }
      else -> "Election Commission certified ${electionType.label} results."
    }

    val result = ElectionResult(
      electionType = electionType,
      scopeTitle = if (electionType == ElectionType.STATE_ASSEMBLY) {
        "${state.states.firstOrNull { it.code == targetStateCode }?.name ?: targetStateCode} Assembly"
      } else electionType.label,
      turnoutPct = (turnout * 10.0).roundToInt() / 10.0,
      partySeats = seatMap,
      partyVoteSharePct = voteShares,
      winningPartyId = if (playerAllianceSeats >= majorityMark) playerPartyId else topSingleParty,
      majorityMark = majorityMark,
      isHungHouse = isHung,
      coalitionPartners = invitedAllianceIds,
      floorTestPassed = floorTestPassed,
      constitutionalNote = constitutionalNote,
    )

    return state.copy(
      parties = updatedParties,
      states = updatedStates,
      playerCareer = updatedCareer,
      governanceFocus = focus,
      alliancePartyIds = invitedAllianceIds,
      lastElectionResult = result,
      coalitionStabilityPct = if (floorTestPassed) 76.0 else 44.0,
      lastActionBanner = constitutionalNote,
    )
  }

  fun conductDiplomacy(state: SimulationState, partnerId: String, actionType: String): SimulationState {
    val updated = state.diplomaticPartners.map { p ->
      if (p.id != partnerId) p
      else when (actionType) {
        "SUMMIT" -> p.copy(
          relationScore = (p.relationScore + 5).coerceAtMost(98),
          borderOrStrategicStatus = "Joint Bilateral Summit Concluded",
        )
        "TRADE" -> p.copy(
          relationScore = (p.relationScore + 3).coerceAtMost(98),
          tradeVolumeBillionUsd = ((p.tradeVolumeBillionUsd * 1.04) * 10.0).roundToInt() / 10.0,
          activeAgreement = "Expanded Trade & FDI Corridor",
        )
        else -> p.copy(
          relationScore = (p.relationScore + 2).coerceAtMost(98),
          borderOrStrategicStatus = "Flag-Meeting & Diplomatic De-escalation",
        )
      }
    }
    val partnerName = updated.firstOrNull { it.id == partnerId }?.countryOrBloc ?: "Partner"
    return state.copy(
      diplomaticPartners = updated,
      publicApprovalPct = (state.publicApprovalPct + 0.8).coerceAtMost(95.0),
      lastActionBanner = "External Affairs: $actionType initiative completed with $partnerName.",
    )
  }

  fun updateCentralAllocations(
    state: SimulationState,
    defence: Long,
    infra: Long,
    education: Long,
    health: Long,
    stateTransfers: Long,
  ): SimulationState {
    val updatedBudget = state.centralBudget.copy(
      defenceSpendCrores = defence,
      infrastructureSpendCrores = infra,
      educationSpendCrores = education,
      healthcareSpendCrores = health,
      stateTransfersCrores = stateTransfers,
    )
    val welfareDelta = ((education + health) - (state.centralBudget.educationSpendCrores + state.centralBudget.healthcareSpendCrores))
    val updatedFactions = state.partyManagement.factions.map { f ->
      when {
        f.ideology == PoliticalIdeology.SOCIAL_DEMOCRATIC && welfareDelta > 10000 -> f.copy(loyaltyPct = (f.loyaltyPct + 2.5).coerceAtMost(98.0))
        f.ideology == PoliticalIdeology.SOCIAL_DEMOCRATIC && welfareDelta < -10000 -> f.copy(loyaltyPct = (f.loyaltyPct - 3.0).coerceAtLeast(15.0))
        else -> f
      }
    }
    val nextPm = PartyManagementEngine.recalculateMetrics(state.partyManagement.copy(factions = updatedFactions))
    return state.copy(
      centralBudget = updatedBudget,
      partyManagement = nextPm,
      lastActionBanner = "Union Budget revised: Fiscal Deficit is ${((updatedBudget.fiscalDeficitPctGdp * 100.0).roundToInt() / 100.0)}% of GDP.",
    )
  }

  fun updateStateAllocations(
    state: SimulationState,
    welfare: Long,
    infra: Long,
    salaries: Long,
  ): SimulationState {
    val updated = state.stateBudget.copy(
      welfareSchemesCrores = welfare,
      infrastructureCrores = infra,
      salariesPensionsCrores = salaries,
    )
    return state.copy(
      stateBudget = updated,
      lastActionBanner = "${state.homeState.name} State Budget updated: Deficit ${((updated.fiscalDeficitPctGsdp * 100.0).roundToInt() / 100.0)}% of GSDP.",
    )
  }

  fun triggerConfidenceVote(state: SimulationState, isNoConfidence: Boolean): SimulationState {
    val majority = 272
    val alliedSeats = state.coalitionLokSabhaSeats
    val survives = alliedSeats >= majority && state.coalitionStabilityPct >= 35.0
    return if (survives) {
      state.copy(
        coalitionStabilityPct = (state.coalitionStabilityPct + 6.0).coerceAtMost(95.0),
        publicApprovalPct = (state.publicApprovalPct + 1.5).coerceAtMost(95.0),
        lastActionBanner = "${if (isNoConfidence) "No-Confidence Motion" else "Confidence Motion"} DEFEATED Opposition! Government proved majority ($alliedSeats / 543).",
      )
    } else {
      state.copy(
        caretakerGovernmentActive = true,
        coalitionStabilityPct = 22.0,
        playerCareer = state.playerCareer.copy(office = OfficeLevel.LEADER_OF_OPPOSITION),
        lastActionBanner = "Government LOST Floor Test ($alliedSeats < 272)! Caretaker mode triggered; Lok Sabha fresh elections required.",
      )
    }
  }
}
