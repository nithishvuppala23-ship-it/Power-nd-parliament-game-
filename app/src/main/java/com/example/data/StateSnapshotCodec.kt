package com.example.data

import com.example.model.*
import com.example.simulation.IndiaSeedData

object StateSnapshotCodec {

  fun encode(state: SimulationState): Map<String, Any> {
    return mapOf(
      "historicalEraLabel" to state.historicalEraLabel,
      "activeSession" to state.activeSession.name,
      "governanceFocus" to state.governanceFocus.name,
      "constituencyName" to state.playerCareer.constituencyName,
      "reputation" to state.playerCareer.reputation,
      "personalApproval" to state.playerCareer.personalApproval,
      "partyId" to state.playerCareer.partyId,
      "milestones" to state.playerCareer.milestones,
      "alliancePartyIds" to state.alliancePartyIds,
      "coalitionStabilityPct" to state.coalitionStabilityPct,
      "independenceAddressDeliveredYear" to state.independenceAddressDeliveredYear,
      "caretakerGovernmentActive" to state.caretakerGovernmentActive,
      "lastActionBanner" to state.lastActionBanner,
      "parties" to state.parties.map { p ->
        mapOf(
          "id" to p.id,
          "name" to p.name,
          "abbr" to p.abbr,
          "colorHex" to p.colorHex,
          "symbolLabel" to p.symbolLabel,
          "ideology" to p.ideology.name,
          "constitutionSummary" to p.constitutionSummary,
          "status" to p.status.name,
          "headquarters" to p.headquarters,
          "presidentName" to p.presidentName,
          "memberCount" to p.memberCount,
          "fundingCrores" to p.fundingCrores,
          "isPlayerParty" to p.isPlayerParty,
          "historicalMode" to p.historicalMode,
          "allianceName" to p.allianceName,
          "lokSabhaSeats" to p.lokSabhaSeats,
          "rajyaSabhaSeats" to p.rajyaSabhaSeats,
          "nationalVoteSharePct" to p.nationalVoteSharePct,
        )
      },
      "stateOverrides" to state.states.map { s ->
        mapOf(
          "code" to s.code,
          "rulingPartyId" to s.rulingPartyId,
          "rulingSeats" to s.rulingSeats,
          "cmName" to s.cmName,
          "stabilityPct" to s.stabilityPct,
          "antiIncumbencyPct" to s.antiIncumbencyPct,
          "presidentsRuleActive" to s.presidentsRuleActive,
        )
      },
      "bills" to state.bills.map { b ->
        mapOf(
          "id" to b.id,
          "title" to b.title,
          "billType" to b.billType.name,
          "originHouse" to b.originHouse.name,
          "stage" to b.stage.name,
          "summary" to b.summary,
          "sponsorName" to b.sponsorName,
          "whipIssued" to b.whipIssued,
          "committeeRecommended" to b.committeeRecommended,
          "affectsFederalPowers" to b.affectsFederalPowers,
          "fundamentalRightsRisk" to b.fundamentalRightsRisk,
          "votesFor" to b.votesFor,
          "votesAgainst" to b.votesAgainst,
          "abstentions" to b.abstentions,
          "partyVotesSummary" to b.partyVotesSummary,
          "majorityRule" to b.majorityRule,
          "amendmentsProposed" to b.amendmentsProposed,
          "speakerCertifiedMoneyBill" to b.speakerCertifiedMoneyBill,
          "stateRatifications" to b.stateRatifications,
          "approvalImpact" to b.approvalImpact,
          "gdpImpact" to b.gdpImpact,
          "costCrores" to b.costCrores,
        )
      },
      "grantRequests" to state.grantRequests.map { g ->
        mapOf(
          "id" to g.id,
          "stateCode" to g.stateCode,
          "stateName" to g.stateName,
          "title" to g.title,
          "category" to g.category.name,
          "amountCrores" to g.amountCrores,
          "costSharingCentrePct" to g.costSharingCentrePct,
          "stage" to g.stage.name,
          "centralMinistryName" to g.centralMinistryName,
          "financeAssessmentNote" to g.financeAssessmentNote,
          "utilizationCertificateSubmitted" to g.utilizationCertificateSubmitted,
          "progressPct" to g.progressPct,
        )
      },
      "centralBudget" to mapOf(
        "incomeTaxCrores" to state.centralBudget.incomeTaxCrores,
        "corporateTaxCrores" to state.centralBudget.corporateTaxCrores,
        "gstRevenueCrores" to state.centralBudget.gstRevenueCrores,
        "customsDutiesCrores" to state.centralBudget.customsDutiesCrores,
        "borrowingCrores" to state.centralBudget.borrowingCrores,
        "defenceSpendCrores" to state.centralBudget.defenceSpendCrores,
        "infrastructureSpendCrores" to state.centralBudget.infrastructureSpendCrores,
        "educationSpendCrores" to state.centralBudget.educationSpendCrores,
        "healthcareSpendCrores" to state.centralBudget.healthcareSpendCrores,
        "stateTransfersCrores" to state.centralBudget.stateTransfersCrores,
        "nationalGdpLakhCrores" to state.centralBudget.nationalGdpLakhCrores,
        "gdpGrowthPct" to state.centralBudget.gdpGrowthPct,
        "inflationPct" to state.centralBudget.inflationPct,
        "unemploymentPct" to state.centralBudget.unemploymentPct,
        "publicDebtPctGdp" to state.centralBudget.publicDebtPctGdp,
      ),
      "stateBudget" to mapOf(
        "stateCode" to state.stateBudget.stateCode,
        "stateGstShareCrores" to state.stateBudget.stateGstShareCrores,
        "stateOwnTaxesCrores" to state.stateBudget.stateOwnTaxesCrores,
        "centralTransfersCrores" to state.stateBudget.centralTransfersCrores,
        "grantsReceivedCrores" to state.stateBudget.grantsReceivedCrores,
        "borrowingsCrores" to state.stateBudget.borrowingsCrores,
        "salariesPensionsCrores" to state.stateBudget.salariesPensionsCrores,
        "welfareSchemesCrores" to state.stateBudget.welfareSchemesCrores,
        "infrastructureCrores" to state.stateBudget.infrastructureCrores,
        "stateGdpLakhCrores" to state.stateBudget.stateGdpLakhCrores,
      ),
      "diplomacy" to state.diplomaticPartners.map { d ->
        mapOf(
          "id" to d.id,
          "countryOrBloc" to d.countryOrBloc,
          "regionTag" to d.regionTag,
          "relationScore" to d.relationScore,
          "tradeVolumeBillionUsd" to d.tradeVolumeBillionUsd,
          "activeAgreement" to d.activeAgreement,
          "borderOrStrategicStatus" to d.borderOrStrategicStatus,
        )
      },
      "headlines" to state.mediaHeadlines.map { h ->
        mapOf(
          "id" to h.id,
          "outlet" to h.outlet,
          "channelType" to h.channelType.name,
          "headline" to h.headline,
          "sentimentTag" to h.sentimentTag,
          "dateLabel" to h.dateLabel,
        )
      },
      "partyManagement" to encodePartyManagement(state.partyManagement),
    )
  }

  private fun encodePartyManagement(pm: PartyManagementState): Map<String, Any> {
    val map = mutableMapOf<String, Any>(
      "partyUnityPct" to pm.partyUnityPct,
      "ideologicalCohesionPct" to pm.ideologicalCohesionPct,
      "highCommandAuthorityPct" to pm.highCommandAuthorityPct,
      "activeIdeologicalLine" to pm.activeIdeologicalLine.name,
      "whipStrictness" to pm.whipStrictness.name,
      "lastInternalDispatch" to pm.lastInternalDispatch,
      "factions" to pm.factions.map { f ->
        mapOf(
          "id" to f.id,
          "name" to f.name,
          "leaderName" to f.leaderName,
          "ideology" to f.ideology.name,
          "seatSharePct" to f.seatSharePct,
          "loyaltyPct" to f.loyaltyPct,
          "ideologicalAlignmentPct" to f.ideologicalAlignmentPct,
          "influenceScore" to f.influenceScore,
          "status" to f.status.name,
          "coreDemand" to f.coreDemand,
        )
      },
      "rebelliousMembers" to pm.rebelliousMembers.map { r ->
        mapOf(
          "id" to r.id,
          "name" to r.name,
          "roleTitle" to r.roleTitle,
          "factionId" to r.factionId,
          "loyaltyPct" to r.loyaltyPct,
          "ambitionLevel" to r.ambitionLevel,
          "grievance" to r.grievance,
          "rebellionRisk" to r.rebellionRisk.name,
          "canTriggerAntiDefection" to r.canTriggerAntiDefection,
        )
      },
    )
    pm.activeChallenge?.let { ch ->
      map["activeChallenge"] = mapOf(
        "id" to ch.id,
        "challengerName" to ch.challengerName,
        "challengerFactionId" to ch.challengerFactionId,
        "title" to ch.title,
        "supportPct" to ch.supportPct,
        "turnsRemaining" to ch.turnsRemaining,
        "description" to ch.description,
        "resolved" to ch.resolved,
      )
    }
    return map
  }

  @Suppress("UNCHECKED_CAST")
  fun decode(doc: CampaignSaveDoc): SimulationState {
    val m = doc.stateSnapshot
    val difficulty = safeEnum(doc.difficulty, DifficultyMode.COALITION)
    val office = safeEnum(doc.currentOffice, OfficeLevel.MP_LOK_SABHA)
    val base = IndiaSeedData.createInitialSimulation(
      leaderName = doc.leaderName.ifBlank { "Leader" },
      customParty = null,
      selectedExistingPartyId = null,
      office = office,
      homeStateCode = doc.homeStateCode.ifBlank { "MH" },
      difficulty = difficulty,
      historicalMode = doc.historicalMode,
      saveName = doc.saveName,
    )

    val rawParties = m["parties"] as? List<Map<String, Any?>>
    val decodedParties = rawParties?.mapNotNull { pm ->
      PoliticalParty(
        id = pm["id"] as? String ?: return@mapNotNull null,
        name = pm["name"] as? String ?: "Party",
        abbr = pm["abbr"] as? String ?: "PTY",
        colorHex = (pm["colorHex"] as? Number)?.toLong() ?: 0xFFD96B27L,
        symbolLabel = pm["symbolLabel"] as? String ?: "Emblem",
        ideology = safeEnum(pm["ideology"] as? String, PoliticalIdeology.DEVELOPMENT_CENTRIST),
        constitutionSummary = pm["constitutionSummary"] as? String ?: "",
        status = safeEnum(pm["status"] as? String, PartyStatus.REGIONAL),
        headquarters = pm["headquarters"] as? String ?: "New Delhi",
        presidentName = pm["presidentName"] as? String ?: doc.leaderName,
        memberCount = (pm["memberCount"] as? Number)?.toInt() ?: 10000,
        fundingCrores = (pm["fundingCrores"] as? Number)?.toDouble() ?: 50.0,
        isPlayerParty = pm["isPlayerParty"] as? Boolean ?: false,
        historicalMode = pm["historicalMode"] as? Boolean ?: doc.historicalMode,
        allianceName = pm["allianceName"] as? String ?: "Independent",
        lokSabhaSeats = (pm["lokSabhaSeats"] as? Number)?.toInt() ?: 0,
        rajyaSabhaSeats = (pm["rajyaSabhaSeats"] as? Number)?.toInt() ?: 0,
        nationalVoteSharePct = (pm["nationalVoteSharePct"] as? Number)?.toDouble() ?: 0.0,
      )
    }?.takeIf { it.isNotEmpty() } ?: base.parties

    val overrideList = m["stateOverrides"] as? List<Map<String, Any?>> ?: emptyList()
    val overrideByCode = overrideList.associateBy { it["code"] as? String ?: "" }
    val decodedStates = base.states.map { st ->
      val ov = overrideByCode[st.code]
      if (ov == null) st else st.copy(
        rulingPartyId = ov["rulingPartyId"] as? String ?: st.rulingPartyId,
        rulingSeats = (ov["rulingSeats"] as? Number)?.toInt() ?: st.rulingSeats,
        cmName = ov["cmName"] as? String ?: st.cmName,
        stabilityPct = (ov["stabilityPct"] as? Number)?.toDouble() ?: st.stabilityPct,
        antiIncumbencyPct = (ov["antiIncumbencyPct"] as? Number)?.toDouble() ?: st.antiIncumbencyPct,
        presidentsRuleActive = ov["presidentsRuleActive"] as? Boolean ?: st.presidentsRuleActive,
      )
    }

    val rawBills = m["bills"] as? List<Map<String, Any?>>
    val decodedBills = rawBills?.mapNotNull { bm ->
      val partyVotesRaw = bm["partyVotesSummary"] as? Map<String, Any?> ?: emptyMap()
      Bill(
        id = bm["id"] as? String ?: return@mapNotNull null,
        title = bm["title"] as? String ?: "Bill",
        billType = safeEnum(bm["billType"] as? String, BillType.ORDINARY),
        originHouse = safeEnum(bm["originHouse"] as? String, HouseType.LOK_SABHA),
        stage = safeEnum(bm["stage"] as? String, LegislativeStage.INTRODUCED),
        summary = bm["summary"] as? String ?: "",
        sponsorName = bm["sponsorName"] as? String ?: doc.leaderName,
        whipIssued = bm["whipIssued"] as? Boolean ?: true,
        committeeRecommended = bm["committeeRecommended"] as? Boolean ?: true,
        affectsFederalPowers = bm["affectsFederalPowers"] as? Boolean ?: false,
        fundamentalRightsRisk = bm["fundamentalRightsRisk"] as? Boolean ?: false,
        votesFor = (bm["votesFor"] as? Number)?.toInt() ?: 0,
        votesAgainst = (bm["votesAgainst"] as? Number)?.toInt() ?: 0,
        abstentions = (bm["abstentions"] as? Number)?.toInt() ?: 0,
        partyVotesSummary = partyVotesRaw.mapValues { it.value?.toString() ?: "" },
        majorityRule = bm["majorityRule"] as? String ?: "Simple Majority",
        amendmentsProposed = (bm["amendmentsProposed"] as? Number)?.toInt() ?: 0,
        speakerCertifiedMoneyBill = bm["speakerCertifiedMoneyBill"] as? Boolean ?: false,
        stateRatifications = (bm["stateRatifications"] as? Number)?.toInt() ?: 0,
        approvalImpact = (bm["approvalImpact"] as? Number)?.toDouble() ?: 1.5,
        gdpImpact = (bm["gdpImpact"] as? Number)?.toDouble() ?: 0.2,
        costCrores = (bm["costCrores"] as? Number)?.toLong() ?: 0L,
      )
    } ?: base.bills

    val rawGrants = m["grantRequests"] as? List<Map<String, Any?>>
    val decodedGrants = rawGrants?.mapNotNull { gm ->
      CentreStateGrantRequest(
        id = gm["id"] as? String ?: return@mapNotNull null,
        stateCode = gm["stateCode"] as? String ?: doc.homeStateCode,
        stateName = gm["stateName"] as? String ?: "",
        title = gm["title"] as? String ?: "",
        category = safeEnum(gm["category"] as? String, GrantCategory.CENTRAL_SCHEME),
        amountCrores = (gm["amountCrores"] as? Number)?.toLong() ?: 1000L,
        costSharingCentrePct = (gm["costSharingCentrePct"] as? Number)?.toInt() ?: 60,
        stage = safeEnum(gm["stage"] as? String, GrantStage.CM_SUBMITTED),
        centralMinistryName = gm["centralMinistryName"] as? String ?: "Ministry of Finance",
        financeAssessmentNote = gm["financeAssessmentNote"] as? String ?: "",
        utilizationCertificateSubmitted = gm["utilizationCertificateSubmitted"] as? Boolean ?: false,
        progressPct = (gm["progressPct"] as? Number)?.toInt() ?: 0,
      )
    } ?: base.grantRequests

    val cbMap = m["centralBudget"] as? Map<String, Any?>
    val decodedCentralBudget = if (cbMap != null) {
      CentralBudget(
        incomeTaxCrores = (cbMap["incomeTaxCrores"] as? Number)?.toLong() ?: base.centralBudget.incomeTaxCrores,
        corporateTaxCrores = (cbMap["corporateTaxCrores"] as? Number)?.toLong() ?: base.centralBudget.corporateTaxCrores,
        gstRevenueCrores = (cbMap["gstRevenueCrores"] as? Number)?.toLong() ?: base.centralBudget.gstRevenueCrores,
        customsDutiesCrores = (cbMap["customsDutiesCrores"] as? Number)?.toLong() ?: base.centralBudget.customsDutiesCrores,
        borrowingCrores = (cbMap["borrowingCrores"] as? Number)?.toLong() ?: base.centralBudget.borrowingCrores,
        defenceSpendCrores = (cbMap["defenceSpendCrores"] as? Number)?.toLong() ?: base.centralBudget.defenceSpendCrores,
        infrastructureSpendCrores = (cbMap["infrastructureSpendCrores"] as? Number)?.toLong() ?: base.centralBudget.infrastructureSpendCrores,
        educationSpendCrores = (cbMap["educationSpendCrores"] as? Number)?.toLong() ?: base.centralBudget.educationSpendCrores,
        healthcareSpendCrores = (cbMap["healthcareSpendCrores"] as? Number)?.toLong() ?: base.centralBudget.healthcareSpendCrores,
        stateTransfersCrores = (cbMap["stateTransfersCrores"] as? Number)?.toLong() ?: base.centralBudget.stateTransfersCrores,
        nationalGdpLakhCrores = (cbMap["nationalGdpLakhCrores"] as? Number)?.toDouble() ?: base.centralBudget.nationalGdpLakhCrores,
        gdpGrowthPct = (cbMap["gdpGrowthPct"] as? Number)?.toDouble() ?: doc.nationalGdpGrowth,
        inflationPct = (cbMap["inflationPct"] as? Number)?.toDouble() ?: base.centralBudget.inflationPct,
        unemploymentPct = (cbMap["unemploymentPct"] as? Number)?.toDouble() ?: base.centralBudget.unemploymentPct,
        publicDebtPctGdp = (cbMap["publicDebtPctGdp"] as? Number)?.toDouble() ?: base.centralBudget.publicDebtPctGdp,
      )
    } else base.centralBudget

    val sbMap = m["stateBudget"] as? Map<String, Any?>
    val decodedStateBudget = if (sbMap != null) {
      StateBudget(
        stateCode = sbMap["stateCode"] as? String ?: doc.homeStateCode,
        stateGstShareCrores = (sbMap["stateGstShareCrores"] as? Number)?.toLong() ?: base.stateBudget.stateGstShareCrores,
        stateOwnTaxesCrores = (sbMap["stateOwnTaxesCrores"] as? Number)?.toLong() ?: base.stateBudget.stateOwnTaxesCrores,
        centralTransfersCrores = (sbMap["centralTransfersCrores"] as? Number)?.toLong() ?: base.stateBudget.centralTransfersCrores,
        grantsReceivedCrores = (sbMap["grantsReceivedCrores"] as? Number)?.toLong() ?: base.stateBudget.grantsReceivedCrores,
        borrowingsCrores = (sbMap["borrowingsCrores"] as? Number)?.toLong() ?: base.stateBudget.borrowingsCrores,
        salariesPensionsCrores = (sbMap["salariesPensionsCrores"] as? Number)?.toLong() ?: base.stateBudget.salariesPensionsCrores,
        welfareSchemesCrores = (sbMap["welfareSchemesCrores"] as? Number)?.toLong() ?: base.stateBudget.welfareSchemesCrores,
        infrastructureCrores = (sbMap["infrastructureCrores"] as? Number)?.toLong() ?: base.stateBudget.infrastructureCrores,
        stateGdpLakhCrores = (sbMap["stateGdpLakhCrores"] as? Number)?.toDouble() ?: base.stateBudget.stateGdpLakhCrores,
      )
    } else base.stateBudget

    val rawDiplomacy = m["diplomacy"] as? List<Map<String, Any?>>
    val decodedDiplomacy = rawDiplomacy?.mapNotNull { dm ->
      DiplomaticPartner(
        id = dm["id"] as? String ?: return@mapNotNull null,
        countryOrBloc = dm["countryOrBloc"] as? String ?: "",
        regionTag = dm["regionTag"] as? String ?: "",
        relationScore = (dm["relationScore"] as? Number)?.toInt() ?: 60,
        tradeVolumeBillionUsd = (dm["tradeVolumeBillionUsd"] as? Number)?.toDouble() ?: 0.0,
        activeAgreement = dm["activeAgreement"] as? String ?: "",
        borderOrStrategicStatus = dm["borderOrStrategicStatus"] as? String ?: "",
      )
    } ?: base.diplomaticPartners

    val rawHeadlines = m["headlines"] as? List<Map<String, Any?>>
    val decodedHeadlines = rawHeadlines?.mapNotNull { hm ->
      MediaHeadline(
        id = hm["id"] as? String ?: return@mapNotNull null,
        outlet = hm["outlet"] as? String ?: "",
        channelType = safeEnum(hm["channelType"] as? String, MediaChannelType.NEWSPAPER),
        headline = hm["headline"] as? String ?: "",
        sentimentTag = hm["sentimentTag"] as? String ?: "Balanced",
        dateLabel = hm["dateLabel"] as? String ?: "",
      )
    } ?: base.mediaHeadlines

    val partyId = m["partyId"] as? String ?: decodedParties.first().id
    val milestones = (m["milestones"] as? List<*>)?.mapNotNull { it?.toString() } ?: base.playerCareer.milestones
    val allies = (m["alliancePartyIds"] as? List<*>)?.mapNotNull { it?.toString() } ?: base.alliancePartyIds
    val playerPartyDecoded = decodedParties.firstOrNull { it.id == partyId } ?: decodedParties.first()
    val decodedPartyManagement = decodePartyManagement(
      raw = m["partyManagement"] as? Map<String, Any?>,
      fallbackParty = playerPartyDecoded,
      leaderName = doc.leaderName.ifBlank { "Leader" },
      difficulty = difficulty,
    )

    return base.copy(
      saveId = doc.id,
      saveName = doc.saveName,
      difficulty = difficulty,
      historicalMode = doc.historicalMode,
      historicalEraLabel = m["historicalEraLabel"] as? String ?: base.historicalEraLabel,
      turnNumber = doc.turnNumber.toInt().coerceAtLeast(1),
      currentYear = doc.currentYear.toInt(),
      currentMonth = doc.currentMonth.toInt().coerceIn(1, 12),
      activeSession = safeEnum(m["activeSession"] as? String, ParliamentSession.BUDGET),
      governanceFocus = safeEnum(m["governanceFocus"] as? String, GovernanceFocus.CENTRAL),
      playerCareer = PlayerCareer(
        leaderName = doc.leaderName,
        partyId = partyId,
        office = office,
        homeStateCode = doc.homeStateCode,
        constituencyName = m["constituencyName"] as? String ?: base.playerCareer.constituencyName,
        reputation = (m["reputation"] as? Number)?.toDouble() ?: 64.0,
        personalApproval = (m["personalApproval"] as? Number)?.toDouble() ?: doc.publicApproval,
        milestones = milestones,
      ),
      parties = decodedParties,
      states = decodedStates,
      bills = decodedBills,
      grantRequests = decodedGrants,
      centralBudget = decodedCentralBudget,
      stateBudget = decodedStateBudget,
      diplomaticPartners = decodedDiplomacy,
      mediaHeadlines = decodedHeadlines,
      alliancePartyIds = allies,
      coalitionStabilityPct = (m["coalitionStabilityPct"] as? Number)?.toDouble() ?: 70.0,
      publicApprovalPct = doc.publicApproval,
      independenceAddressDeliveredYear = (m["independenceAddressDeliveredYear"] as? Number)?.toInt() ?: 0,
      caretakerGovernmentActive = m["caretakerGovernmentActive"] as? Boolean ?: false,
      partyManagement = decodedPartyManagement,
      lastActionBanner = m["lastActionBanner"] as? String ?: "Loaded campaign '${doc.saveName}'.",
    )
  }

  @Suppress("UNCHECKED_CAST")
  private fun decodePartyManagement(
    raw: Map<String, Any?>?,
    fallbackParty: PoliticalParty,
    leaderName: String,
    difficulty: DifficultyMode,
  ): PartyManagementState {
    if (raw == null) {
      return IndiaSeedData.initialPartyManagement(fallbackParty, leaderName, difficulty)
    }
    val rawFactions = raw["factions"] as? List<Map<String, Any?>>
    val factions = rawFactions?.mapNotNull { fm ->
      PartyFaction(
        id = fm["id"] as? String ?: return@mapNotNull null,
        name = fm["name"] as? String ?: "Faction",
        leaderName = fm["leaderName"] as? String ?: "Leader",
        ideology = safeEnum(fm["ideology"] as? String, fallbackParty.ideology),
        seatSharePct = (fm["seatSharePct"] as? Number)?.toInt() ?: 25,
        loyaltyPct = (fm["loyaltyPct"] as? Number)?.toDouble() ?: 65.0,
        ideologicalAlignmentPct = (fm["ideologicalAlignmentPct"] as? Number)?.toDouble() ?: 70.0,
        influenceScore = (fm["influenceScore"] as? Number)?.toInt() ?: 50,
        status = safeEnum(fm["status"] as? String, FactionStatus.LOYAL),
        coreDemand = fm["coreDemand"] as? String ?: "",
      )
    }.orEmpty()

    val rawRebels = raw["rebelliousMembers"] as? List<Map<String, Any?>>
    val rebels = rawRebels?.mapNotNull { rm ->
      PartyMemberRebel(
        id = rm["id"] as? String ?: return@mapNotNull null,
        name = rm["name"] as? String ?: "Member",
        roleTitle = rm["roleTitle"] as? String ?: "MP",
        factionId = rm["factionId"] as? String ?: "fac_core",
        loyaltyPct = (rm["loyaltyPct"] as? Number)?.toDouble() ?: 50.0,
        ambitionLevel = (rm["ambitionLevel"] as? Number)?.toInt() ?: 60,
        grievance = rm["grievance"] as? String ?: "",
        rebellionRisk = safeEnum(rm["rebellionRisk"] as? String, RebellionRisk.WATCH),
        canTriggerAntiDefection = rm["canTriggerAntiDefection"] as? Boolean ?: true,
      )
    }.orEmpty()

    val chMap = raw["activeChallenge"] as? Map<String, Any?>
    val challenge = if (chMap != null) {
      LeadershipChallenge(
        id = chMap["id"] as? String ?: "chal_saved",
        challengerName = chMap["challengerName"] as? String ?: "Challenger",
        challengerFactionId = chMap["challengerFactionId"] as? String ?: "fac_dissident",
        title = chMap["title"] as? String ?: "Leadership Challenge",
        supportPct = (chMap["supportPct"] as? Number)?.toDouble() ?: 45.0,
        turnsRemaining = (chMap["turnsRemaining"] as? Number)?.toInt() ?: 2,
        description = chMap["description"] as? String ?: "",
        resolved = chMap["resolved"] as? Boolean ?: false,
      )
    } else null

    if (factions.isEmpty()) {
      return IndiaSeedData.initialPartyManagement(fallbackParty, leaderName, difficulty)
    }

    return PartyManagementState(
      partyUnityPct = (raw["partyUnityPct"] as? Number)?.toDouble() ?: 72.0,
      ideologicalCohesionPct = (raw["ideologicalCohesionPct"] as? Number)?.toDouble() ?: 74.0,
      highCommandAuthorityPct = (raw["highCommandAuthorityPct"] as? Number)?.toDouble() ?: 70.0,
      activeIdeologicalLine = safeEnum(raw["activeIdeologicalLine"] as? String, fallbackParty.ideology),
      whipStrictness = safeEnum(raw["whipStrictness"] as? String, WhipPolicy.BALANCED_WHIP),
      factions = factions,
      rebelliousMembers = rebels,
      activeChallenge = challenge,
      lastInternalDispatch = raw["lastInternalDispatch"] as? String ?: "Party High Command dossier restored.",
    )
  }

  private inline fun <reified T : Enum<T>> safeEnum(raw: String?, default: T): T {
    if (raw == null) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
  }
}
