package com.example.model

data class CentralBudget(
  val incomeTaxCrores: Long,
  val corporateTaxCrores: Long,
  val gstRevenueCrores: Long,
  val customsDutiesCrores: Long,
  val borrowingCrores: Long,
  val defenceSpendCrores: Long,
  val infrastructureSpendCrores: Long,
  val educationSpendCrores: Long,
  val healthcareSpendCrores: Long,
  val stateTransfersCrores: Long,
  val nationalGdpLakhCrores: Double,
  val gdpGrowthPct: Double,
  val inflationPct: Double,
  val unemploymentPct: Double,
  val publicDebtPctGdp: Double,
) {
  val totalRevenueCrores: Long
    get() = incomeTaxCrores + corporateTaxCrores + gstRevenueCrores + customsDutiesCrores
  val totalExpenditureCrores: Long
    get() = defenceSpendCrores + infrastructureSpendCrores + educationSpendCrores + healthcareSpendCrores + stateTransfersCrores
  val fiscalDeficitCrores: Long
    get() = (totalExpenditureCrores - totalRevenueCrores).coerceAtLeast(0L)
  val fiscalDeficitPctGdp: Double
    get() = (fiscalDeficitCrores.toDouble() / (nationalGdpLakhCrores * 100000.0)) * 100.0
}

data class StateBudget(
  val stateCode: String,
  val stateGstShareCrores: Long,
  val stateOwnTaxesCrores: Long,
  val centralTransfersCrores: Long,
  val grantsReceivedCrores: Long,
  val borrowingsCrores: Long,
  val salariesPensionsCrores: Long,
  val welfareSchemesCrores: Long,
  val infrastructureCrores: Long,
  val stateGdpLakhCrores: Double,
) {
  val totalRevenueCrores: Long
    get() = stateGstShareCrores + stateOwnTaxesCrores + centralTransfersCrores + grantsReceivedCrores
  val totalExpenditureCrores: Long
    get() = salariesPensionsCrores + welfareSchemesCrores + infrastructureCrores
  val fiscalDeficitPctGsdp: Double
    get() = ((totalExpenditureCrores - totalRevenueCrores).coerceAtLeast(0L).toDouble() /
      (stateGdpLakhCrores * 100000.0)) * 100.0
}

enum class CrisisSeverity { LOW, MODERATE, SEVERE, CONSTITUTIONAL }

data class CrisisResponseOption(
  val id: String,
  val label: String,
  val constitutionalNote: String,
  val approvalDelta: Double,
  val stabilityDelta: Double,
  val gdpDelta: Double,
  val costCrores: Long,
)

data class PoliticalCrisis(
  val id: String,
  val title: String,
  val category: String,
  val severity: CrisisSeverity,
  val summary: String,
  val affectedStateCode: String?,
  val options: List<CrisisResponseOption>,
  val resolved: Boolean = false,
)

enum class MediaChannelType(val label: String) {
  TV_NEWS("24x7 News Desk"),
  NEWSPAPER("National Daily"),
  SOCIAL_TREND("Digital Pulse"),
  POLL("Opinion Survey"),
}

data class MediaHeadline(
  val id: String,
  val outlet: String,
  val channelType: MediaChannelType,
  val headline: String,
  val sentimentTag: String, // "Critical", "Balanced", "Favourable"
  val dateLabel: String,
)

data class DiplomaticPartner(
  val id: String,
  val countryOrBloc: String,
  val regionTag: String,
  val relationScore: Int, // 0..100
  val tradeVolumeBillionUsd: Double,
  val activeAgreement: String,
  val borderOrStrategicStatus: String,
)

enum class ElectionType(val label: String, val totalSeats: Int) {
  LOK_SABHA("Lok Sabha General Election", 543),
  STATE_ASSEMBLY("State Vidhan Sabha Election", 200),
  BY_ELECTION("Parliamentary / Assembly By-Election", 5),
  MUNICIPAL("Municipal Corporation Election", 120),
  PANCHAYAT("Gram Panchayat Election", 300),
  RAJYA_SABHA("Rajya Sabha Biennial Election", 60),
}

data class ElectionResult(
  val electionType: ElectionType,
  val scopeTitle: String,
  val turnoutPct: Double,
  val partySeats: Map<String, Int>,
  val partyVoteSharePct: Map<String, Double>,
  val winningPartyId: String,
  val majorityMark: Int,
  val isHungHouse: Boolean,
  val coalitionPartners: List<String>,
  val floorTestPassed: Boolean,
  val constitutionalNote: String,
)
