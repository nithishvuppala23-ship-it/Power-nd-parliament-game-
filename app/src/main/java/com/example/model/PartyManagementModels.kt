package com.example.model

enum class FactionStatus(val label: String) {
  LOYAL("Loyal"),
  RESTIVE("Restive"),
  REBELLIOUS("Rebellious"),
  PACIFIED("Pacified"),
}

enum class RebellionRisk(val label: String) {
  LOW("Low Risk"),
  WATCH("Under Watch"),
  CRITICAL("Critical Dissent"),
  OPEN_DEFIANCE("Open Defiance"),
}

enum class WhipPolicy(val label: String, val description: String) {
  FLEXIBLE_CONSENSUS(
    "Flexible Consensus",
    "Allows conscience floor debates on non-Money Bills; boosts faction loyalty (+5) while softening High-Command grip (-Authority).",
  ),
  BALANCED_WHIP(
    "Balanced Whip",
    "Issues Three-Line Whip only on Finance, Confidence, and Constitution Amendment votes.",
  ),
  IRON_DISCIPLINE(
    "Iron High-Command Whip",
    "Strict Tenth Schedule discipline across all sittings; strengthens Authority (+7) at the cost of restive faction resentment.",
  ),
}

data class PartyFaction(
  val id: String,
  val name: String,
  val leaderName: String,
  val ideology: PoliticalIdeology,
  val seatSharePct: Int,
  val loyaltyPct: Double,
  val ideologicalAlignmentPct: Double,
  val influenceScore: Int,
  val status: FactionStatus,
  val coreDemand: String,
)

data class PartyMemberRebel(
  val id: String,
  val name: String,
  val roleTitle: String,
  val factionId: String,
  val loyaltyPct: Double,
  val ambitionLevel: Int,
  val grievance: String,
  val rebellionRisk: RebellionRisk,
  val canTriggerAntiDefection: Boolean = true,
)

data class LeadershipChallenge(
  val id: String,
  val challengerName: String,
  val challengerFactionId: String,
  val title: String,
  val supportPct: Double,
  val turnsRemaining: Int,
  val description: String,
  val resolved: Boolean = false,
)

data class PartyManagementState(
  val partyUnityPct: Double = 76.0,
  val ideologicalCohesionPct: Double = 78.0,
  val highCommandAuthorityPct: Double = 72.0,
  val activeIdeologicalLine: PoliticalIdeology = PoliticalIdeology.DEVELOPMENT_CENTRIST,
  val whipStrictness: WhipPolicy = WhipPolicy.BALANCED_WHIP,
  val factions: List<PartyFaction> = emptyList(),
  val rebelliousMembers: List<PartyMemberRebel> = emptyList(),
  val activeChallenge: LeadershipChallenge? = null,
  val lastInternalDispatch: String = "Party Working Committee operating smoothly under parliamentary discipline.",
)
