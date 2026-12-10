package com.example.model

data class ConstituencySummary(
  val id: String,
  val name: String,
  val stateCode: String,
  val type: String, // "Lok Sabha", "Assembly", "Municipal", "Panchayat"
  val ruralPct: Int,
  val youthPct: Int,
  val incumbentPartyId: String,
  val turnoutPct: Double,
  val swingMarginPct: Double,
  val keyIssue: String,
)

data class IndiaState(
  val code: String,
  val name: String,
  val capital: String,
  val isUnionTerritory: Boolean,
  val lokSabhaSeats: Int,
  val assemblySeats: Int,
  val rajyaSabhaSeats: Int,
  val hasLegislativeCouncil: Boolean,
  val gdpLakhCrores: Double,
  val populationCrores: Double,
  val rulingPartyId: String,
  val oppositionPartyId: String,
  val rulingSeats: Int,
  val oppositionSeats: Int,
  val cmName: String,
  val governorName: String,
  val stabilityPct: Double,
  val antiIncumbencyPct: Double,
  val keyRegionalIssue: String,
  val panchayatUnits: Int,
  val municipalBodies: Int,
  val presidentsRuleActive: Boolean = false,
  // Normalized coordinates (0f..1f) for interactive India map Canvas
  val mapX: Float,
  val mapY: Float,
  val regionZone: String, // North, West, South, East, Central, Northeast, Islands
) {
  val assemblyMajorityMark: Int
    get() = if (assemblySeats > 0) (assemblySeats / 2) + 1 else 0
}
