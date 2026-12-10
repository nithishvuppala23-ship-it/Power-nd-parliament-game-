package com.example.model

enum class MinistryScope {
  CENTRAL,
  STATE,
}

data class GovernmentDepartment(
  val id: String,
  val name: String,
  val scope: MinistryScope,
  val ministerName: String,
  val ministerPartyAbbr: String,
  val budgetCrores: Long,
  val efficiencyPct: Int,
  val activeScheme: String,
  val projectCompletionPct: Int,
)

enum class GrantStage(val step: Int, val label: String) {
  CM_SUBMITTED(1, "CM Proposal Submitted"),
  CENTRAL_MINISTRY_REVIEW(2, "Central Ministry Review"),
  FINANCE_MINISTRY_ASSESSMENT(3, "Finance Ministry Assessment"),
  PM_CABINET_APPROVAL(4, "PM / Cabinet Approval"),
  FUNDS_SANCTIONED(5, "Funds Sanctioned"),
  FUNDS_RELEASED(6, "Funds Released"),
  STATE_IMPLEMENTATION(7, "State Implementation"),
  CAG_AUDIT_REVIEW(8, "CAG Audit & Progress Review"),
  REJECTED(9, "Returned / Declined"),
}

enum class GrantCategory(val label: String, val isConstitutionallyProtected: Boolean) {
  FINANCE_COMMISSION_DEVOLUTION("Art. 280 Tax Devolution (Statutory)", true),
  GST_COMPENSATION("GST Council Statutory Share", true),
  DISASTER_RELIEF("SDRF / NDRF Disaster Relief", false),
  SPECIAL_GRANT("Special Category / Gap Grant (Art. 275)", false),
  HIGHWAY_NHAI("National Highway Corridor", false),
  RAILWAY_CORRIDOR("Railway Connectivity Project", false),
  IRRIGATION_RIVER("Inter-State River & Irrigation", false),
  CENTRAL_SCHEME("Centrally Sponsored Scheme", false),
}

data class CentreStateGrantRequest(
  val id: String,
  val stateCode: String,
  val stateName: String,
  val title: String,
  val category: GrantCategory,
  val amountCrores: Long,
  val costSharingCentrePct: Int,
  val stage: GrantStage,
  val centralMinistryName: String,
  val financeAssessmentNote: String,
  val utilizationCertificateSubmitted: Boolean = false,
  val progressPct: Int = 0,
)

enum class FederalForumType(val label: String, val articleRef: String) {
  NITI_AAYOG("NITI Aayog Governing Council", "Cooperative Federalism"),
  GST_COUNCIL("GST Council", "Article 279A"),
  INTER_STATE_COUNCIL("Inter-State Council", "Article 263"),
}
