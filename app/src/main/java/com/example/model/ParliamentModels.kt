package com.example.model

enum class ParliamentSession(val label: String, val constitutionalNote: String) {
  BUDGET("Budget Session (Feb–May)", "Finance Bill, Demands for Grants, Appropriation Bill"),
  MONSOON("Monsoon Session (Jul–Aug)", "Legislative agenda, Calling Attention & Oversight"),
  WINTER("Winter Session (Nov–Dec)", "Supplementary Grants & Constitutional Bills"),
  RECESS("Inter-Session Recess", "Standing Committees & Ordinance Scrutiny (Art. 123)"),
}

enum class BillType(val label: String, val articleRef: String, val description: String) {
  ORDINARY("Ordinary Bill", "Art. 107–108", "Simple majority in both Houses; deadlock allows Joint Sitting."),
  MONEY_BILL("Money Bill", "Art. 110", "Speaker-certified; originates only in Lok Sabha; Rajya Sabha has 14 days to recommend only."),
  FINANCE_BILL("Finance Bill", "Art. 117", "Taxation & fiscal proposals accompanying the Union Budget."),
  APPROPRIATION_BILL("Appropriation Bill", "Art. 114", "Authorizes withdrawal of funds from Consolidated Fund of India."),
  CONSTITUTIONAL_AMENDMENT("Constitutional Amendment Bill", "Art. 368", "Requires Special Majority (2/3 present & >50% total strength) in BOTH Houses; no Joint Sitting."),
  PRIVATE_MEMBER("Private Member Bill", "Rule 65", "Introduced by a non-minister MP; high scrutiny, requires broad consensus."),
}

enum class LegislativeStage(val stepIndex: Int, val label: String) {
  DRAFTING(1, "1. Bill Drafting"),
  CABINET_APPROVAL(2, "2. Cabinet Approval"),
  INTRODUCED(3, "3. Introduction in House"),
  FIRST_READING(4, "4. First Reading"),
  SECOND_READING(5, "5. Second Reading"),
  COMMITTEE_REFERRAL(6, "6. Standing Committee"),
  CLAUSE_BY_CLAUSE(7, "7. Clause-by-Clause"),
  AMENDMENTS(8, "8. Amendments Debate"),
  VOTING_HOUSE_1(9, "9. House Division Vote"),
  OTHER_HOUSE_PASSAGE(10, "10. Other House Consideration"),
  PRESIDENTIAL_ASSENT(11, "11. Presidential Assent (Art. 111)"),
  GAZETTE_PUBLICATION(12, "12. Gazette Publication"),
  IMPLEMENTED(13, "13. Act Implemented"),
  DEFEATED(14, "Defeated on Floor"),
  STRUCK_DOWN_JUDICIAL_REVIEW(15, "Stayed / Struck Down (Art. 13/32)"),
}

enum class HouseType(val label: String, val totalStrength: Int) {
  LOK_SABHA("Lok Sabha (House of the People)", 543),
  RAJYA_SABHA("Rajya Sabha (Council of States)", 245),
  VIDHAN_SABHA("State Vidhan Sabha", 200),
}

data class Bill(
  val id: String,
  val title: String,
  val billType: BillType,
  val originHouse: HouseType,
  val stage: LegislativeStage,
  val summary: String,
  val sponsorName: String,
  val whipIssued: Boolean,
  val committeeRecommended: Boolean,
  val affectsFederalPowers: Boolean = false,
  val fundamentalRightsRisk: Boolean = false,
  val votesFor: Int = 0,
  val votesAgainst: Int = 0,
  val abstentions: Int = 0,
  val partyVotesSummary: Map<String, String> = emptyMap(), // "JVD" -> "Aye (240)"
  val majorityRule: String = "Simple Majority",
  val amendmentsProposed: Int = 0,
  val speakerCertifiedMoneyBill: Boolean = false,
  val stateRatifications: Int = 0,
  val approvalImpact: Double = 1.5,
  val gdpImpact: Double = 0.2,
  val costCrores: Long = 0L,
)
