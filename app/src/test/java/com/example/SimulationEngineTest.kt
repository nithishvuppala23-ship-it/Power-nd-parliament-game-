package com.example

import com.example.data.CampaignSaveDoc
import com.example.data.StateSnapshotCodec
import com.example.model.*
import com.example.simulation.IndiaSeedData
import com.example.simulation.PartyManagementEngine
import com.example.simulation.SimulationEngine
import org.junit.Assert.*
import org.junit.Test

class SimulationEngineTest {

  private fun createSampleState(office: OfficeLevel = OfficeLevel.PRIME_MINISTER): SimulationState {
    return IndiaSeedData.createInitialSimulation(
      leaderName = "Aarav Deshmukh",
      customParty = null,
      selectedExistingPartyId = "rpf",
      office = office,
      homeStateCode = "MH",
      difficulty = DifficultyMode.COALITION,
      historicalMode = false,
      saveName = "Test Republic",
    )
  }

  @Test
  fun statesSumToExactConstitutionalSeatCounts() {
    val state = createSampleState()
    assertEquals(36, state.states.size)
    assertEquals(543, state.states.sumOf { it.lokSabhaSeats })
    assertEquals(233, state.states.sumOf { it.rajyaSabhaSeats })
    assertEquals(14, state.centralMinistries.size)
    assertEquals(14, state.stateDepartments.size)
  }

  @Test
  fun moneyBillEnforcesArticle110LokSabhaOrigin() {
    var state = createSampleState()
    state = SimulationEngine.introduceBill(
      state = state,
      title = "Digital Tax Rationalisation Bill",
      summary = "Money Bill test",
      billType = BillType.MONEY_BILL,
      originHouse = HouseType.RAJYA_SABHA,
      affectsFederal = false,
      fundamentalRightsRisk = false,
      costCrores = 1000L,
    )
    val bill = state.bills.first()
    assertEquals(HouseType.LOK_SABHA, bill.originHouse)
    assertTrue(bill.speakerCertifiedMoneyBill)
  }

  @Test
  fun centreStateStatutoryTransferCannotBeArbitrarilyBlocked() {
    val state = createSampleState()
    val statutory = state.grantRequests.first { it.category.isConstitutionallyProtected }
    val afterBlockAttempt = SimulationEngine.advanceGrantPipeline(state, statutory.id, approve = false)
    val updated = afterBlockAttempt.grantRequests.first { it.id == statutory.id }
    assertNotEquals(GrantStage.REJECTED, updated.stage)
    assertTrue(afterBlockAttempt.lastActionBanner.contains("Art. 280"))
  }

  @Test
  fun discretionaryGrantAdvancesThroughAll8Stages() {
    var state = createSampleState()
    state = SimulationEngine.submitGrantRequest(
      state = state,
      title = "Konkan Coastal Railway Doubling",
      category = GrantCategory.RAILWAY_CORRIDOR,
      amountCrores = 8200L,
      costSharingCentrePct = 70,
    )
    val id = state.grantRequests.first().id
    val expectedStages = listOf(
      GrantStage.CENTRAL_MINISTRY_REVIEW,
      GrantStage.FINANCE_MINISTRY_ASSESSMENT,
      GrantStage.PM_CABINET_APPROVAL,
      GrantStage.FUNDS_SANCTIONED,
      GrantStage.FUNDS_RELEASED,
      GrantStage.STATE_IMPLEMENTATION,
      GrantStage.CAG_AUDIT_REVIEW,
    )
    for (stage in expectedStages) {
      state = SimulationEngine.advanceGrantPipeline(state, id, approve = true)
      assertEquals(stage, state.grantRequests.first { it.id == id }.stage)
    }
    assertTrue(state.grantRequests.first { it.id == id }.utilizationCertificateSubmitted)
  }

  @Test
  fun lokSabhaElectionCountsExact543Seats() {
    val state = createSampleState()
    val next = SimulationEngine.runElection(
      state = state,
      electionType = ElectionType.LOK_SABHA,
      targetStateCode = "MH",
      campaignBudgetCrores = 350.0,
      manifestoFocus = "Infrastructure & Jobs",
      invitedAllianceIds = state.alliancePartyIds,
    )
    val result = next.lastElectionResult
    assertNotNull(result)
    assertEquals(543, result!!.partySeats.values.sum())
  }

  @Test
  fun snapshotCodecRoundTripPreservesCoreState() {
    val initial = SimulationEngine.advanceTurn(createSampleState())
    val encoded = StateSnapshotCodec.encode(initial)
    val doc = CampaignSaveDoc(
      id = "slot_test",
      userId = "uid_1",
      saveName = initial.saveName,
      leaderName = initial.playerCareer.leaderName,
      partyName = initial.playerParty.name,
      partyAbbr = initial.playerParty.abbr,
      currentOffice = initial.playerCareer.office.name,
      homeStateCode = initial.playerCareer.homeStateCode,
      difficulty = initial.difficulty.name,
      historicalMode = initial.historicalMode,
      turnNumber = initial.turnNumber.toLong(),
      currentYear = initial.currentYear.toLong(),
      currentMonth = initial.currentMonth.toLong(),
      publicApproval = initial.publicApprovalPct,
      nationalGdpGrowth = initial.centralBudget.gdpGrowthPct,
      lokSabhaSeats = initial.coalitionLokSabhaSeats.toLong(),
      stateAssemblySeats = initial.homeState.rulingSeats.toLong(),
      stateSnapshot = encoded,
    )
    val decoded = StateSnapshotCodec.decode(doc)
    assertEquals(initial.turnNumber, decoded.turnNumber)
    assertEquals(initial.playerCareer.leaderName, decoded.playerCareer.leaderName)
    assertEquals(initial.parties.size, decoded.parties.size)
    assertEquals(initial.bills.size, decoded.bills.size)
    assertEquals(initial.grantRequests.size, decoded.grantRequests.size)
    assertEquals(initial.partyManagement.factions.size, decoded.partyManagement.factions.size)
    assertEquals(initial.partyManagement.rebelliousMembers.size, decoded.partyManagement.rebelliousMembers.size)
    assertEquals(initial.partyManagement.whipStrictness, decoded.partyManagement.whipStrictness)
    assertEquals(initial.partyManagement.partyUnityPct, decoded.partyManagement.partyUnityPct, 0.01)
  }

  @Test
  fun ideologicalShiftUpdatesFactionAlignmentAndLoyalty() {
    val initial = createSampleState()
    val beforeLine = initial.partyManagement.activeIdeologicalLine
    assertEquals(PoliticalIdeology.DEVELOPMENT_CENTRIST, beforeLine)

    val shifted = PartyManagementEngine.shiftIdeologicalLine(initial, PoliticalIdeology.AGRARIAN_POPULIST)
    assertEquals(PoliticalIdeology.AGRARIAN_POPULIST, shifted.partyManagement.activeIdeologicalLine)
    assertEquals(PoliticalIdeology.AGRARIAN_POPULIST, shifted.playerParty.ideology)

    val coreFactionBefore = initial.partyManagement.factions.first { it.id == "fac_core" }
    val coreFactionAfter = shifted.partyManagement.factions.first { it.id == "fac_core" }
    assertTrue(coreFactionAfter.ideologicalAlignmentPct < coreFactionBefore.ideologicalAlignmentPct)
    assertTrue(coreFactionAfter.loyaltyPct < coreFactionBefore.loyaltyPct)
  }

  @Test
  fun negotiateAndSuppressRebelsHaveDistinctOutcomes() {
    val initial = createSampleState()
    val rebel = initial.partyManagement.rebelliousMembers.first { it.id == "reb_1" }

    // Negotiate with Cabinet Berth -> boosts loyalty, costs party funds & slight authority
    val negotiated = PartyManagementEngine.negotiateWithRebel(initial, rebel.id, "CABINET_BERTH")
    val afterNeg = negotiated.partyManagement.rebelliousMembers.first { it.id == rebel.id }
    assertTrue(afterNeg.loyaltyPct > rebel.loyaltyPct)
    assertTrue(negotiated.playerParty.fundingCrores < initial.playerParty.fundingCrores)
    assertTrue(negotiated.partyManagement.highCommandAuthorityPct < initial.partyManagement.highCommandAuthorityPct)

    // Suppress via Expulsion -> removes member, boosts authority, costs Lok Sabha seat
    val expelled = PartyManagementEngine.suppressRebel(initial, rebel.id, "EXPEL_MEMBER")
    assertFalse(expelled.partyManagement.rebelliousMembers.any { it.id == rebel.id })
    assertTrue(expelled.partyManagement.highCommandAuthorityPct > initial.partyManagement.highCommandAuthorityPct)
    assertTrue(expelled.playerParty.lokSabhaSeats < initial.playerParty.lokSabhaSeats)
  }

  @Test
  fun leadershipChallengeTriggersOnLowUnityAndCanBeResolved() {
    val initial = createSampleState()
    val strainedFactions = initial.partyManagement.factions.map {
      it.copy(loyaltyPct = 32.0, status = FactionStatus.REBELLIOUS)
    }
    val strained = initial.copy(
      partyManagement = PartyManagementEngine.recalculateMetrics(
        initial.partyManagement.copy(factions = strainedFactions, activeChallenge = null),
      ),
    )
    assertTrue(strained.partyManagement.partyUnityPct < 54.0)

    val afterTurn = PartyManagementEngine.onTurnAdvance(strained)
    assertNotNull(afterTurn.partyManagement.activeChallenge)

    // Power-sharing pact resolves challenge and boosts challenger faction loyalty
    val resolvedPact = PartyManagementEngine.resolveLeadershipChallenge(afterTurn, "POWER_SHARING_PACT")
    assertNull(resolvedPact.partyManagement.activeChallenge)
    val challengerFaction = resolvedPact.partyManagement.factions.first {
      it.id == afterTurn.partyManagement.activeChallenge!!.challengerFactionId
    }
    assertTrue(challengerFaction.loyaltyPct > 40.0)
  }
}
