package com.example.model

enum class DifficultyMode(val label: String, val description: String) {
  REFORMER("Reformer", "Higher public patience, forgiving fiscal bounds, steady coalition loyalty."),
  COALITION("Coalition Era", "Balanced Indian electoral swings, active coalition bargaining, judicial scrutiny."),
  CONSTITUTIONAL_CRISIS("Constitutional Crisis", "Volatile alliances, razor-thin floor tests, tight fiscal rules, fierce opposition."),
}

enum class OfficeLevel(val title: String, val tierRank: Int, val scopeLabel: String) {
  LOCAL_LEADER("Independent Local Leader", 1, "Grassroots Ward / Gram Sabha"),
  PANCHAYAT_SARPANCH("Gram Panchayat Sarpanch", 2, "Panchayati Raj (73rd Amendment)"),
  MUNICIPAL_CORPORATOR("Municipal Mayor / Corporator", 3, "Urban Local Body (74th Amendment)"),
  MLA("Member of Legislative Assembly", 4, "State Vidhan Sabha"),
  STATE_MINISTER("State Cabinet Minister", 5, "State Executive"),
  CHIEF_MINISTER("Chief Minister", 6, "Head of State Government"),
  MP_LOK_SABHA("Member of Parliament (Lok Sabha)", 7, "Union Parliament"),
  UNION_MINISTER("Union Cabinet Minister", 8, "Central Council of Ministers"),
  PRIME_MINISTER("Prime Minister of India", 9, "Head of Union Government"),
  LEADER_OF_OPPOSITION("Leader of Opposition", 6, "Shadow Cabinet & Constitutional Watch"),
}

enum class PoliticalIdeology(val label: String, val summary: String) {
  DEVELOPMENT_CENTRIST("Development Centrist", "Infrastructure growth, digital governance, fiscal pragmatism"),
  SOCIAL_DEMOCRATIC("Social Democratic", "Welfare guarantees, public education, healthcare expansion"),
  CULTURAL_NATIONALIST("Cultural Nationalist", "National security, civilizational heritage, manufacturing push"),
  FEDERAL_REGIONALIST("Federal Regionalist", "Stronger state autonomy, linguistic pride, fiscal devolution"),
  AGRARIAN_POPULIST("Agrarian & Ruralist", "MSP guarantees, irrigation canals, rural employment focus"),
  GREEN_REFORMER("Civic & Green Reformer", "Clean energy transition, urban transit, anti-corruption"),
}

enum class PartyStatus(val label: String) {
  NATIONAL("National Party"),
  REGIONAL("State / Regional Party"),
  REGISTERED_UNRECOGNIZED("Registered Party"),
}

data class PoliticalParty(
  val id: String,
  val name: String,
  val abbr: String,
  val colorHex: Long,
  val symbolLabel: String,
  val ideology: PoliticalIdeology,
  val constitutionSummary: String,
  val status: PartyStatus,
  val headquarters: String,
  val presidentName: String,
  val memberCount: Int,
  val fundingCrores: Double,
  val isPlayerParty: Boolean = false,
  val historicalMode: Boolean = false,
  val allianceName: String = "Independent",
  val lokSabhaSeats: Int = 0,
  val rajyaSabhaSeats: Int = 0,
  val nationalVoteSharePct: Double = 0.0,
)

data class PlayerCareer(
  val leaderName: String,
  val partyId: String,
  val office: OfficeLevel,
  val homeStateCode: String,
  val constituencyName: String,
  val reputation: Double,
  val personalApproval: Double,
  val dualRoleNote: String = "",
  val milestones: List<String> = emptyList(),
)
