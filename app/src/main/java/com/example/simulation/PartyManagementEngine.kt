package com.example.simulation

import com.example.model.*
import kotlin.math.roundToInt

object PartyManagementEngine {

  fun ideologicalProximityPct(a: PoliticalIdeology, b: PoliticalIdeology): Double {
    if (a == b) return 92.0
    val matrix = mapOf(
      setOf(PoliticalIdeology.DEVELOPMENT_CENTRIST, PoliticalIdeology.CULTURAL_NATIONALIST) to 72.0,
      setOf(PoliticalIdeology.DEVELOPMENT_CENTRIST, PoliticalIdeology.GREEN_REFORMER) to 74.0,
      setOf(PoliticalIdeology.DEVELOPMENT_CENTRIST, PoliticalIdeology.SOCIAL_DEMOCRATIC) to 64.0,
      setOf(PoliticalIdeology.DEVELOPMENT_CENTRIST, PoliticalIdeology.FEDERAL_REGIONALIST) to 60.0,
      setOf(PoliticalIdeology.DEVELOPMENT_CENTRIST, PoliticalIdeology.AGRARIAN_POPULIST) to 52.0,
      setOf(PoliticalIdeology.SOCIAL_DEMOCRATIC, PoliticalIdeology.AGRARIAN_POPULIST) to 78.0,
      setOf(PoliticalIdeology.SOCIAL_DEMOCRATIC, PoliticalIdeology.GREEN_REFORMER) to 76.0,
      setOf(PoliticalIdeology.SOCIAL_DEMOCRATIC, PoliticalIdeology.FEDERAL_REGIONALIST) to 72.0,
      setOf(PoliticalIdeology.SOCIAL_DEMOCRATIC, PoliticalIdeology.CULTURAL_NATIONALIST) to 34.0,
      setOf(PoliticalIdeology.CULTURAL_NATIONALIST, PoliticalIdeology.AGRARIAN_POPULIST) to 56.0,
      setOf(PoliticalIdeology.CULTURAL_NATIONALIST, PoliticalIdeology.GREEN_REFORMER) to 46.0,
      setOf(PoliticalIdeology.CULTURAL_NATIONALIST, PoliticalIdeology.FEDERAL_REGIONALIST) to 38.0,
      setOf(PoliticalIdeology.FEDERAL_REGIONALIST, PoliticalIdeology.AGRARIAN_POPULIST) to 74.0,
      setOf(PoliticalIdeology.FEDERAL_REGIONALIST, PoliticalIdeology.GREEN_REFORMER) to 66.0,
      setOf(PoliticalIdeology.AGRARIAN_POPULIST, PoliticalIdeology.GREEN_REFORMER) to 62.0,
    )
    return matrix[setOf(a, b)] ?: 55.0
  }

  fun recalculateMetrics(pm: PartyManagementState): PartyManagementState {
    val updatedFactions = pm.factions.map { f ->
      val clampedLoyalty = f.loyaltyPct.coerceIn(10.0, 99.0)
      val clampedAlignment = f.ideologicalAlignmentPct.coerceIn(15.0, 99.0)
      val status = when {
        clampedLoyalty < 38.0 -> FactionStatus.REBELLIOUS
        clampedLoyalty < 60.0 -> FactionStatus.RESTIVE
        clampedLoyalty >= 82.0 -> FactionStatus.PACIFIED
        else -> FactionStatus.LOYAL
      }
      f.copy(
        loyaltyPct = round1(clampedLoyalty),
        ideologicalAlignmentPct = round1(clampedAlignment),
        status = status,
      )
    }

    val updatedRebels = pm.rebelliousMembers.map { r ->
      val clampedLoyalty = r.loyaltyPct.coerceIn(5.0, 99.0)
      val risk = when {
        clampedLoyalty < 28.0 -> RebellionRisk.OPEN_DEFIANCE
        clampedLoyalty < 48.0 -> RebellionRisk.CRITICAL
        clampedLoyalty < 68.0 -> RebellionRisk.WATCH
        else -> RebellionRisk.LOW
      }
      r.copy(
        loyaltyPct = round1(clampedLoyalty),
        rebellionRisk = risk,
      )
    }

    val totalShare = updatedFactions.sumOf { it.seatSharePct }.coerceAtLeast(1)
    val weightedLoyalty = updatedFactions.sumOf { it.loyaltyPct * it.seatSharePct } / totalShare
    val weightedCohesion = updatedFactions.sumOf { it.ideologicalAlignmentPct * it.seatSharePct } / totalShare
    val rebelPenalty = updatedRebels.sumOf {
      when (it.rebellionRisk) {
        RebellionRisk.OPEN_DEFIANCE -> 5.5
        RebellionRisk.CRITICAL -> 3.0
        RebellionRisk.WATCH -> 1.0
        RebellionRisk.LOW -> 0.0
      }
    }
    val rawUnity = (weightedLoyalty * 0.65 + weightedCohesion * 0.20 + pm.highCommandAuthorityPct * 0.15 - rebelPenalty)
      .coerceIn(12.0, 98.0)

    return pm.copy(
      partyUnityPct = round1(rawUnity),
      ideologicalCohesionPct = round1(weightedCohesion),
      highCommandAuthorityPct = round1(pm.highCommandAuthorityPct.coerceIn(15.0, 98.0)),
      factions = updatedFactions,
      rebelliousMembers = updatedRebels,
    )
  }

  fun shiftIdeologicalLine(state: SimulationState, newIdeology: PoliticalIdeology): SimulationState {
    val pm = state.partyManagement
    if (pm.activeIdeologicalLine == newIdeology) return state

    val updatedFactions = pm.factions.map { f ->
      val newAlign = ideologicalProximityPct(f.ideology, newIdeology)
      val alignDelta = newAlign - f.ideologicalAlignmentPct
      val loyaltyShift = when {
        alignDelta >= 15.0 -> 8.0
        alignDelta >= 5.0 -> 4.0
        alignDelta <= -15.0 -> -8.5
        alignDelta <= -5.0 -> -4.5
        else -> 0.0
      }
      f.copy(
        ideologicalAlignmentPct = newAlign,
        loyaltyPct = (f.loyaltyPct + loyaltyShift).coerceIn(12.0, 98.0),
      )
    }

    val updatedParties = state.parties.map { p ->
      if (p.id == state.playerCareer.partyId) p.copy(ideology = newIdeology) else p
    }
    val dispatch = "Ideological Line Realigned to ${newIdeology.label}: sympathetic factions rallied while dissenting wings raised objections."
    val nextPm = recalculateMetrics(
      pm.copy(
        activeIdeologicalLine = newIdeology,
        factions = updatedFactions,
        lastInternalDispatch = dispatch,
      ),
    )
    return state.copy(
      parties = updatedParties,
      partyManagement = nextPm,
      lastActionBanner = dispatch,
    )
  }

  fun setWhipPolicy(state: SimulationState, policy: WhipPolicy): SimulationState {
    val pm = state.partyManagement
    if (pm.whipStrictness == policy) return state

    val (authDelta, loyaltyDelta, note) = when (policy) {
      WhipPolicy.IRON_DISCIPLINE -> Triple(
        7.5,
        -4.5,
        "Iron High-Command Whip activated: Tenth Schedule enforcement tightened across parliamentary wings.",
      )
      WhipPolicy.FLEXIBLE_CONSENSUS -> Triple(
        -6.0,
        5.5,
        "Flexible Consensus adopted: MPs granted conscience debate latitude on ordinary legislation.",
      )
      WhipPolicy.BALANCED_WHIP -> Triple(
        2.0,
        1.5,
        "Balanced Three-Line Whip restored for Finance and Constitutional business.",
      )
    }

    val updatedFactions = pm.factions.map { f ->
      val modifier = if (f.loyaltyPct < 60.0 || policy != WhipPolicy.IRON_DISCIPLINE) loyaltyDelta else -1.5
      f.copy(loyaltyPct = (f.loyaltyPct + modifier).coerceIn(12.0, 98.0))
    }

    val nextPm = recalculateMetrics(
      pm.copy(
        whipStrictness = policy,
        highCommandAuthorityPct = pm.highCommandAuthorityPct + authDelta,
        factions = updatedFactions,
        lastInternalDispatch = note,
      ),
    )
    return state.copy(
      partyManagement = nextPm,
      lastActionBanner = note,
    )
  }

  fun negotiateWithRebel(
    state: SimulationState,
    rebelId: String,
    concessionType: String,
  ): SimulationState {
    val pm = state.partyManagement
    val rebel = pm.rebelliousMembers.firstOrNull { it.id == rebelId } ?: return state

    val isBerth = concessionType == "CABINET_BERTH"
    val fundCost = if (isBerth) 15.0 else 6.0
    val hasFunds = state.playerParty.fundingCrores >= fundCost
    val authCost = if (isBerth) (if (hasFunds) 4.0 else 7.5) else 2.5
    val rebelGain = if (isBerth) 26.0 else 18.0
    val factionGain = if (isBerth) 10.0 else 7.0
    val alignGain = if (isBerth) 2.0 else 11.0

    val updatedParties = if (hasFunds) {
      state.parties.map { p ->
        if (p.id == state.playerCareer.partyId) {
          p.copy(fundingCrores = (p.fundingCrores - fundCost).coerceAtLeast(0.0))
        } else p
      }
    } else state.parties

    val updatedRebels = pm.rebelliousMembers.map { r ->
      if (r.id != rebelId) r
      else r.copy(
        loyaltyPct = (r.loyaltyPct + rebelGain).coerceAtMost(95.0),
        ambitionLevel = (r.ambitionLevel - 10).coerceAtLeast(20),
        grievance = if (isBerth) {
          "Accommodated with Parliamentary Committee / Ministerial portfolio."
        } else {
          "Assuaged through manifesto & constituency policy compromise."
        },
      )
    }

    val updatedFactions = pm.factions.map { f ->
      if (f.id != rebel.factionId) f
      else f.copy(
        loyaltyPct = (f.loyaltyPct + factionGain).coerceAtMost(96.0),
        ideologicalAlignmentPct = (f.ideologicalAlignmentPct + alignGain).coerceAtMost(96.0),
      )
    }

    val dispatch = if (isBerth) {
      "Negotiated with ${rebel.name}: Offered committee/cabinet berth (${if (hasFunds) "-₹15 Cr party fund" else "authority concession"}), lifting loyalty."
    } else {
      "Policy Compromise struck with ${rebel.name}: Faction alignment & loyalty strengthened."
    }

    val nextPm = recalculateMetrics(
      pm.copy(
        highCommandAuthorityPct = pm.highCommandAuthorityPct - authCost,
        factions = updatedFactions,
        rebelliousMembers = updatedRebels,
        lastInternalDispatch = dispatch,
      ),
    )

    return state.copy(
      parties = updatedParties,
      partyManagement = nextPm,
      coalitionStabilityPct = (state.coalitionStabilityPct + 1.4).coerceAtMost(96.0),
      lastActionBanner = dispatch,
    )
  }

  fun suppressRebel(
    state: SimulationState,
    rebelId: String,
    suppressionType: String,
  ): SimulationState {
    val pm = state.partyManagement
    val rebel = pm.rebelliousMembers.firstOrNull { it.id == rebelId } ?: return state
    val targetFaction = pm.factions.firstOrNull { it.id == rebel.factionId }

    return if (suppressionType == "EXPEL_MEMBER") {
      val severeBacklash = (rebel.rebellionRisk == RebellionRisk.OPEN_DEFIANCE || rebel.rebellionRisk == RebellionRisk.CRITICAL) &&
        (targetFaction?.loyaltyPct ?: 60.0) < 50.0
      val seatLoss = if (severeBacklash) 2 else if (rebel.roleTitle.contains("MP", ignoreCase = true) || rebel.roleTitle.contains("Whip", ignoreCase = true)) 1 else 0
      val updatedParties = state.parties.map { p ->
        if (p.id == state.playerCareer.partyId && seatLoss > 0) {
          p.copy(lokSabhaSeats = (p.lokSabhaSeats - seatLoss).coerceAtLeast(1))
        } else p
      }
      val factionLoyaltyHit = if (severeBacklash) -11.0 else -4.0
      val updatedFactions = pm.factions.map { f ->
        if (f.id == rebel.factionId) f.copy(loyaltyPct = (f.loyaltyPct + factionLoyaltyHit).coerceAtLeast(12.0)) else f
      }
      val dispatch = if (severeBacklash) {
        "Expelled ${rebel.name}: Factional backlash triggered (-$seatLoss Lok Sabha seats, High-Command Authority +12%)."
      } else {
        "Expelled ${rebel.name} under Tenth Schedule / Disciplinary Code (+12% Authority${if (seatLoss > 0) ", -$seatLoss MP seat" else ""})."
      }
      val nextPm = recalculateMetrics(
        pm.copy(
          highCommandAuthorityPct = pm.highCommandAuthorityPct + 12.0,
          factions = updatedFactions,
          rebelliousMembers = pm.rebelliousMembers.filterNot { it.id == rebelId },
          lastInternalDispatch = dispatch,
        ),
      )
      state.copy(
        parties = updatedParties,
        partyManagement = nextPm,
        publicApprovalPct = (state.publicApprovalPct - if (severeBacklash) 1.5 else 0.4).coerceAtLeast(10.0),
        playerCareer = state.playerCareer.copy(
          milestones = (listOf("Expelled rebel ${rebel.name} from ${state.playerParty.abbr}") + state.playerCareer.milestones).take(12),
        ),
        lastActionBanner = dispatch,
      )
    } else {
      // SHOW_CAUSE_WHIP
      val intimidated = pm.highCommandAuthorityPct >= 56.0
      val rebelDelta = if (intimidated) 14.0 else -7.0
      val factionDelta = if (intimidated) -5.0 else -9.0
      val updatedRebels = pm.rebelliousMembers.map { r ->
        if (r.id != rebelId) r
        else r.copy(
          loyaltyPct = (r.loyaltyPct + rebelDelta).coerceIn(8.0, 92.0),
          ambitionLevel = (r.ambitionLevel - if (intimidated) 14 else 4).coerceAtLeast(15),
          grievance = if (intimidated) {
            "Warned under Tenth Schedule Show-Cause Notice; pledged floor compliance."
          } else {
            "Defying weak High-Command whip notice; rallying dissident MPs!"
          },
        )
      }
      val updatedFactions = pm.factions.map { f ->
        if (f.id == rebel.factionId) f.copy(loyaltyPct = (f.loyaltyPct + factionDelta).coerceAtLeast(12.0)) else f
      }
      val dispatch = if (intimidated) {
        "Show-Cause Whip served on ${rebel.name}: Rebel fell in line (+14% loyalty, +8% Authority, faction -5%)."
      } else {
        "Show-Cause Whip on ${rebel.name} backfired due to low High-Command Authority (-7% loyalty)!"
      }
      val nextPm = recalculateMetrics(
        pm.copy(
          highCommandAuthorityPct = pm.highCommandAuthorityPct + 8.0,
          factions = updatedFactions,
          rebelliousMembers = updatedRebels,
          lastInternalDispatch = dispatch,
        ),
      )
      state.copy(
        partyManagement = nextPm,
        publicApprovalPct = (state.publicApprovalPct - 0.6).coerceAtLeast(10.0),
        lastActionBanner = dispatch,
      )
    }
  }

  fun negotiateFaction(state: SimulationState, factionId: String): SimulationState {
    val pm = state.partyManagement
    val target = pm.factions.firstOrNull { it.id == factionId } ?: return state
    val cost = 20.0
    val hasFunds = state.playerParty.fundingCrores >= cost

    val updatedParties = if (hasFunds) {
      state.parties.map { p ->
        if (p.id == state.playerCareer.partyId) p.copy(fundingCrores = p.fundingCrores - cost) else p
      }
    } else state.parties

    val updatedFactions = pm.factions.map { f ->
      if (f.id != factionId) f
      else f.copy(
        loyaltyPct = (f.loyaltyPct + 13.0).coerceAtMost(97.0),
        ideologicalAlignmentPct = (f.ideologicalAlignmentPct + 5.0).coerceAtMost(96.0),
      )
    }
    val updatedRebels = pm.rebelliousMembers.map { r ->
      if (r.factionId == factionId) r.copy(loyaltyPct = (r.loyaltyPct + 8.0).coerceAtMost(94.0)) else r
    }
    val dispatch = "Conceded Pradesh Committee seats & organizational charter to ${target.name} (+13% faction loyalty)."
    val nextPm = recalculateMetrics(
      pm.copy(
        highCommandAuthorityPct = pm.highCommandAuthorityPct - if (hasFunds) 3.0 else 5.5,
        factions = updatedFactions,
        rebelliousMembers = updatedRebels,
        lastInternalDispatch = dispatch,
      ),
    )
    return state.copy(
      parties = updatedParties,
      partyManagement = nextPm,
      coalitionStabilityPct = (state.coalitionStabilityPct + 1.5).coerceAtMost(96.0),
      lastActionBanner = dispatch,
    )
  }

  fun suppressFaction(state: SimulationState, factionId: String): SimulationState {
    val pm = state.partyManagement
    val target = pm.factions.firstOrNull { it.id == factionId } ?: return state
    val strongGrip = pm.highCommandAuthorityPct >= 62.0

    val updatedFactions = pm.factions.map { f ->
      if (f.id != factionId) f
      else f.copy(
        loyaltyPct = (f.loyaltyPct + if (strongGrip) 5.0 else -10.0).coerceIn(12.0, 96.0),
        influenceScore = (f.influenceScore - 14).coerceAtLeast(15),
      )
    }
    val dispatch = if (strongGrip) {
      "Dissolved parallel state units of ${target.name}: High-Command authority asserted (+8% Authority, -14 faction clout)."
    } else {
      "Crackdown on ${target.name} triggered resistance (-10% faction loyalty) while consolidating High-Command control."
    }
    val nextPm = recalculateMetrics(
      pm.copy(
        highCommandAuthorityPct = pm.highCommandAuthorityPct + 8.0,
        factions = updatedFactions,
        lastInternalDispatch = dispatch,
      ),
    )
    return state.copy(
      partyManagement = nextPm,
      coalitionStabilityPct = (state.coalitionStabilityPct + if (strongGrip) 0.5 else -2.0).coerceIn(12.0, 98.0),
      lastActionBanner = dispatch,
    )
  }

  fun resolveLeadershipChallenge(state: SimulationState, resolutionType: String): SimulationState {
    val pm = state.partyManagement
    val challenge = pm.activeChallenge ?: return state

    return when (resolutionType) {
      "POWER_SHARING_PACT" -> {
        val cost = 25.0
        val hasFunds = state.playerParty.fundingCrores >= cost
        val updatedParties = if (hasFunds) {
          state.parties.map { p ->
            if (p.id == state.playerCareer.partyId) p.copy(fundingCrores = p.fundingCrores - cost) else p
          }
        } else state.parties

        val updatedFactions = pm.factions.map { f ->
          if (f.id == challenge.challengerFactionId) {
            f.copy(
              loyaltyPct = (f.loyaltyPct + 18.0).coerceAtMost(95.0),
              ideologicalAlignmentPct = (f.ideologicalAlignmentPct + 6.0).coerceAtMost(95.0),
            )
          } else f.copy(loyaltyPct = (f.loyaltyPct + 4.0).coerceAtMost(95.0))
        }
        val updatedRebels = pm.rebelliousMembers.map { r ->
          if (r.factionId == challenge.challengerFactionId) r.copy(loyaltyPct = (r.loyaltyPct + 20.0).coerceAtMost(90.0)) else r
        }
        val dispatch = "Power-Sharing Pact signed with ${challenge.challengerName}: Working Committee seat-sharing averted split!"
        val nextPm = recalculateMetrics(
          pm.copy(
            highCommandAuthorityPct = pm.highCommandAuthorityPct - 6.0,
            factions = updatedFactions,
            rebelliousMembers = updatedRebels,
            activeChallenge = null,
            lastInternalDispatch = dispatch,
          ),
        )
        state.copy(
          parties = updatedParties,
          partyManagement = nextPm,
          coalitionStabilityPct = (state.coalitionStabilityPct + 3.0).coerceAtMost(96.0),
          playerCareer = state.playerCareer.copy(
            milestones = (listOf("Forged Party Power-Sharing Pact with ${challenge.challengerName}") + state.playerCareer.milestones).take(12),
          ),
          lastActionBanner = dispatch,
        )
      }

      "PURGE_DISSIDENTS" -> {
        val cleanPurge = pm.highCommandAuthorityPct >= 60.0
        val seatLoss = if (cleanPurge) 2 else 6
        val updatedParties = state.parties.map { p ->
          if (p.id == state.playerCareer.partyId) {
            p.copy(lokSabhaSeats = (p.lokSabhaSeats - seatLoss).coerceAtLeast(1))
          } else p
        }
        val updatedFactions = pm.factions.map { f ->
          if (f.id == challenge.challengerFactionId) {
            f.copy(
              loyaltyPct = if (cleanPurge) 58.0 else 28.0,
              influenceScore = (f.influenceScore - 20).coerceAtLeast(12),
            )
          } else f
        }
        val remainingRebels = pm.rebelliousMembers.filterNot { it.factionId == challenge.challengerFactionId }
        val dispatch = if (cleanPurge) {
          "Decisive Purge crushed ${challenge.challengerName}'s revolt (+12% Authority, -$seatLoss defector seats)."
        } else {
          "Botched Purge triggered a party split under ${challenge.challengerName} (-$seatLoss Lok Sabha seats, -10% Approval)!"
        }
        val nextPm = recalculateMetrics(
          pm.copy(
            highCommandAuthorityPct = pm.highCommandAuthorityPct + if (cleanPurge) 12.0 else -10.0,
            factions = updatedFactions,
            rebelliousMembers = remainingRebels,
            activeChallenge = null,
            lastInternalDispatch = dispatch,
          ),
        )
        state.copy(
          parties = updatedParties,
          partyManagement = nextPm,
          publicApprovalPct = (state.publicApprovalPct - if (cleanPurge) 1.5 else 9.0).coerceAtLeast(10.0),
          coalitionStabilityPct = (state.coalitionStabilityPct - if (cleanPurge) 1.0 else 9.5).coerceAtLeast(12.0),
          playerCareer = state.playerCareer.copy(
            milestones = (listOf(if (cleanPurge) "Suppressed Internal Revolt" else "Survived Factional Split") + state.playerCareer.milestones).take(12),
          ),
          lastActionBanner = dispatch,
        )
      }

      else -> {
        // CALL_CWC_VOTE
        val playerScore = pm.partyUnityPct * 0.55 + pm.highCommandAuthorityPct * 0.45
        val won = playerScore >= challenge.supportPct + 4.0
        if (won) {
          val updatedFactions = pm.factions.map { f ->
            f.copy(loyaltyPct = (f.loyaltyPct + 8.5).coerceAtMost(96.0))
          }
          val dispatch = "CWC Secret Ballot WON (${playerScore.roundToInt()}% backing): ${challenge.challengerName}'s leadership bid defeated!"
          val nextPm = recalculateMetrics(
            pm.copy(
              highCommandAuthorityPct = pm.highCommandAuthorityPct + 10.0,
              factions = updatedFactions,
              activeChallenge = null,
              lastInternalDispatch = dispatch,
            ),
          )
          state.copy(
            partyManagement = nextPm,
            publicApprovalPct = (state.publicApprovalPct + 2.0).coerceAtMost(95.0),
            coalitionStabilityPct = (state.coalitionStabilityPct + 4.0).coerceAtMost(96.0),
            playerCareer = state.playerCareer.copy(
              milestones = (listOf("Won CWC Leadership Confidence Vote") + state.playerCareer.milestones).take(12),
            ),
            lastActionBanner = dispatch,
          )
        } else {
          val updatedParties = state.parties.map { p ->
            if (p.id == state.playerCareer.partyId) p.copy(presidentName = challenge.challengerName) else p
          }
          val updatedFactions = pm.factions.map { f ->
            if (f.id == challenge.challengerFactionId) f.copy(loyaltyPct = 42.0)
            else f.copy(loyaltyPct = (f.loyaltyPct - 6.0).coerceAtLeast(18.0))
          }
          val dispatch = "CWC Vote LOST: ${challenge.challengerName} seized Party Presidency (-15% Authority, coalition shaken)!"
          val nextPm = recalculateMetrics(
            pm.copy(
              highCommandAuthorityPct = pm.highCommandAuthorityPct - 15.0,
              factions = updatedFactions,
              activeChallenge = null,
              lastInternalDispatch = dispatch,
            ),
          )
          state.copy(
            parties = updatedParties,
            partyManagement = nextPm,
            publicApprovalPct = (state.publicApprovalPct - 4.5).coerceAtLeast(12.0),
            coalitionStabilityPct = (state.coalitionStabilityPct - 7.5).coerceAtLeast(15.0),
            playerCareer = state.playerCareer.copy(
              milestones = (listOf("Lost Party Presidency to ${challenge.challengerName}") + state.playerCareer.milestones).take(12),
            ),
            lastActionBanner = dispatch,
          )
        }
      }
    }
  }

  fun onTurnAdvance(state: SimulationState): SimulationState {
    var pm = state.partyManagement
    if (pm.factions.isEmpty()) return state

    val approvalDrift = when {
      state.publicApprovalPct >= 60.0 -> 1.4
      state.publicApprovalPct < 45.0 -> -2.2
      else -> 0.0
    }
    val whipDrift = when (pm.whipStrictness) {
      WhipPolicy.IRON_DISCIPLINE -> -1.4
      WhipPolicy.BALANCED_WHIP -> 0.2
      WhipPolicy.FLEXIBLE_CONSENSUS -> 1.0
    }

    val updatedFactions = pm.factions.map { f ->
      val alignFactor = when {
        f.ideologicalAlignmentPct < 45.0 -> -1.8
        f.ideologicalAlignmentPct >= 75.0 -> 0.9
        else -> 0.0
      }
      f.copy(loyaltyPct = (f.loyaltyPct + approvalDrift + whipDrift + alignFactor).coerceIn(12.0, 98.0))
    }

    var updatedRebels = pm.rebelliousMembers.map { r ->
      val f = updatedFactions.firstOrNull { it.id == r.factionId }
      val drift = if ((f?.loyaltyPct ?: 60.0) < 50.0) -2.2 else 0.8
      r.copy(loyaltyPct = (r.loyaltyPct + drift).coerceIn(6.0, 96.0))
    }

    // Spawn an emerging rebel if a faction becomes restive/rebellious and few active rebels exist
    val restiveFaction = updatedFactions.firstOrNull { it.loyaltyPct < 46.0 }
    if (restiveFaction != null && updatedRebels.size < 4 && updatedRebels.none { it.factionId == restiveFaction.id && it.loyaltyPct < 50.0 }) {
      val newRebel = PartyMemberRebel(
        id = "reb_t${state.turnNumber}_${restiveFaction.id}",
        name = "${restiveFaction.leaderName.substringBefore(' ')} Deshmukh",
        roleTitle = "Dissident Lok Sabha MP",
        factionId = restiveFaction.id,
        loyaltyPct = 36.0,
        ambitionLevel = 78,
        grievance = "Demands action on ${restiveFaction.coreDemand}",
        rebellionRisk = RebellionRisk.CRITICAL,
        canTriggerAntiDefection = true,
      )
      updatedRebels = listOf(newRebel) + updatedRebels
    }

    pm = recalculateMetrics(
      pm.copy(
        factions = updatedFactions,
        rebelliousMembers = updatedRebels,
      ),
    )

    var nextState = state.copy(partyManagement = pm)

    // Tick or spawn Leadership Challenge
    val currentChallenge = pm.activeChallenge
    if (currentChallenge != null && !currentChallenge.resolved) {
      val remaining = currentChallenge.turnsRemaining - 1
      if (remaining <= 0) {
        nextState = resolveLeadershipChallenge(nextState, "CALL_CWC_VOTE")
      } else {
        nextState = nextState.copy(
          partyManagement = nextState.partyManagement.copy(
            activeChallenge = currentChallenge.copy(turnsRemaining = remaining),
          ),
        )
      }
    } else if (currentChallenge == null && (pm.partyUnityPct < 54.0 || pm.factions.any { it.status == FactionStatus.REBELLIOUS })) {
      val challengerFaction = pm.factions.minByOrNull { it.loyaltyPct } ?: pm.factions.first()
      val challenge = LeadershipChallenge(
        id = "chal_${state.turnNumber}",
        challengerName = challengerFaction.leaderName,
        challengerFactionId = challengerFaction.id,
        title = "CWC Leadership Requisition (${challengerFaction.name})",
        supportPct = (100.0 - pm.partyUnityPct + 12.0).coerceIn(28.0, 72.0),
        turnsRemaining = 3,
        description = "${challengerFaction.leaderName} has mobilized ${challengerFaction.seatSharePct}% of party delegates demanding a Party Working Committee vote over '${challengerFaction.coreDemand}'.",
      )
      val headline = MediaHeadline(
        id = "med_party_${state.turnNumber}",
        outlet = "Sansad Insider Bureau",
        channelType = MediaChannelType.NEWSPAPER,
        headline = "REVOLT IN ${state.playerParty.abbr}: ${challengerFaction.leaderName} challenges ${state.playerCareer.leaderName} for party command.",
        sentimentTag = "Critical",
        dateLabel = state.formattedDate,
      )
      nextState = nextState.copy(
        partyManagement = nextState.partyManagement.copy(
          activeChallenge = challenge,
          lastInternalDispatch = "INTERNAL ALERT: ${challenge.title} tabled! Resolve within 3 turns.",
        ),
        mediaHeadlines = (listOf(headline) + nextState.mediaHeadlines).take(8),
      )
    }

    // Low unity affects coalition stability
    if (nextState.partyManagement.partyUnityPct < 50.0) {
      nextState = nextState.copy(
        coalitionStabilityPct = (nextState.coalitionStabilityPct - 1.5).coerceAtLeast(15.0),
      )
    }
    return nextState
  }

  private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
