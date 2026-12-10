package com.example.simulation

import com.example.model.*

object IndiaSeedData {

  fun defaultParties(historicalMode: Boolean): List<PoliticalParty> {
    return if (!historicalMode) {
      listOf(
        PoliticalParty(
          id = "rpf",
          name = "Rashtriya Pragati Front",
          abbr = "RPF",
          colorHex = 0xFFD96B27,
          symbolLabel = "Rising Sun Wheel",
          ideology = PoliticalIdeology.DEVELOPMENT_CENTRIST,
          constitutionSummary = "Federal parliamentary republic, digital public infrastructure, fiscal discipline.",
          status = PartyStatus.NATIONAL,
          headquarters = "New Delhi (Akbar Road)",
          presidentName = "Siddharth Verma",
          memberCount = 1480000,
          fundingCrores = 1240.0,
          allianceName = "Pragati National Alliance",
          lokSabhaSeats = 214,
          rajyaSabhaSeats = 92,
          nationalVoteSharePct = 34.2,
        ),
        PoliticalParty(
          id = "lsc",
          name = "Loktantrik Samajwadi Congress",
          abbr = "LSC",
          colorHex = 0xFF1E40AF,
          symbolLabel = "Open Constitution",
          ideology = PoliticalIdeology.SOCIAL_DEMOCRATIC,
          constitutionSummary = "Welfare guarantees, constitutional secularism, universal public health & schooling.",
          status = PartyStatus.NATIONAL,
          headquarters = "New Delhi (Kotla Marg)",
          presidentName = "Meera Kulkarni",
          memberCount = 1120000,
          fundingCrores = 890.0,
          allianceName = "Janata Samvaad Morcha",
          lokSabhaSeats = 142,
          rajyaSabhaSeats = 64,
          nationalVoteSharePct = 26.8,
        ),
        PoliticalParty(
          id = "bjs",
          name = "Bharatiya Janashakti Sangh",
          abbr = "BJS",
          colorHex = 0xFFC4962C,
          symbolLabel = "Golden Lotus Torch",
          ideology = PoliticalIdeology.CULTURAL_NATIONALIST,
          constitutionSummary = "Industrial self-reliance, strategic defence modernization, cultural heritage.",
          status = PartyStatus.NATIONAL,
          headquarters = "Lucknow / New Delhi",
          presidentName = "Raghavendra Rao",
          memberCount = 960000,
          fundingCrores = 780.0,
          allianceName = "Pragati National Alliance",
          lokSabhaSeats = 76,
          rajyaSabhaSeats = 34,
          nationalVoteSharePct = 15.4,
        ),
        PoliticalParty(
          id = "ddmk",
          name = "Dakshin Federal Kazhagam",
          abbr = "DFK",
          colorHex = 0xFF157347,
          symbolLabel = "Twin Rivers",
          ideology = PoliticalIdeology.FEDERAL_REGIONALIST,
          constitutionSummary = "State fiscal autonomy, GST share equity, linguistic federalism, manufacturing hubs.",
          status = PartyStatus.REGIONAL,
          headquarters = "Chennai",
          presidentName = "Karthikeyan Sundaram",
          memberCount = 540000,
          fundingCrores = 420.0,
          allianceName = "Janata Samvaad Morcha",
          lokSabhaSeats = 48,
          rajyaSabhaSeats = 23,
          nationalVoteSharePct = 9.1,
        ),
        PoliticalParty(
          id = "kkd",
          name = "Kisan Kranti Dal",
          abbr = "KKD",
          colorHex = 0xFF2E7D32,
          symbolLabel = "Wheat Sheaf & Plough",
          ideology = PoliticalIdeology.AGRARIAN_POPULIST,
          constitutionSummary = "Legal MSP floor, canal irrigation grid, cooperative rural credit reform.",
          status = PartyStatus.REGIONAL,
          headquarters = "Patna / Chandigarh",
          presidentName = "Balwinder Singh Gill",
          memberCount = 410000,
          fundingCrores = 260.0,
          allianceName = "Third Front Federalists",
          lokSabhaSeats = 39,
          rajyaSabhaSeats = 19,
          nationalVoteSharePct = 8.3,
        ),
        PoliticalParty(
          id = "pff",
          name = "Purvanchal & Civic Green Front",
          abbr = "CGF",
          colorHex = 0xFF00838F,
          symbolLabel = "Solar Turbine",
          ideology = PoliticalIdeology.GREEN_REFORMER,
          constitutionSummary = "Clean transit corridors, urban municipal empowerment, judicial accountability.",
          status = PartyStatus.REGIONAL,
          headquarters = "Kolkata / Bengaluru",
          presidentName = "Ananya Chatterjee",
          memberCount = 290000,
          fundingCrores = 195.0,
          allianceName = "Third Front Federalists",
          lokSabhaSeats = 24,
          rajyaSabhaSeats = 13,
          nationalVoteSharePct = 6.2,
        ),
      )
    } else {
      listOf(
        PoliticalParty(
          id = "inc_h",
          name = "Indian National Congress (Historical Era)",
          abbr = "INC-H",
          colorHex = 0xFF1E40AF,
          symbolLabel = "Tricolour Chakra",
          ideology = PoliticalIdeology.SOCIAL_DEMOCRATIC,
          constitutionSummary = "Mixed economy planning, non-aligned foreign policy, constitutional nation-building.",
          status = PartyStatus.NATIONAL,
          headquarters = "New Delhi (24 Akbar Road)",
          presidentName = "Era Leadership Council",
          memberCount = 1900000,
          fundingCrores = 950.0,
          historicalMode = true,
          allianceName = "United Democratic Front",
          lokSabhaSeats = 212,
          rajyaSabhaSeats = 104,
          nationalVoteSharePct = 36.4,
        ),
        PoliticalParty(
          id = "bjp_h",
          name = "Janata / Bharatiya Alliance (Historical)",
          abbr = "BJA-H",
          colorHex = 0xFFD96B27,
          symbolLabel = "Saffron Lamp",
          ideology = PoliticalIdeology.CULTURAL_NATIONALIST,
          constitutionSummary = "Swadeshi enterprise, decentralization, strategic autonomy.",
          status = PartyStatus.NATIONAL,
          headquarters = "New Delhi",
          presidentName = "National Presidium",
          memberCount = 1650000,
          fundingCrores = 1080.0,
          historicalMode = true,
          allianceName = "National Democratic Bloc",
          lokSabhaSeats = 198,
          rajyaSabhaSeats = 82,
          nationalVoteSharePct = 33.8,
        ),
        PoliticalParty(
          id = "uf_h",
          name = "United Left & Socialist Front",
          abbr = "ULSF",
          colorHex = 0xFFB3261E,
          symbolLabel = "Red Star & Sickle",
          ideology = PoliticalIdeology.AGRARIAN_POPULIST,
          constitutionSummary = "Land reform, public sector protection, labour rights.",
          status = PartyStatus.NATIONAL,
          headquarters = "Kolkata",
          presidentName = "Prakash Sen",
          memberCount = 620000,
          fundingCrores = 310.0,
          historicalMode = true,
          allianceName = "Third Front",
          lokSabhaSeats = 69,
          rajyaSabhaSeats = 31,
          nationalVoteSharePct = 15.1,
        ),
        PoliticalParty(
          id = "reg_h",
          name = "State Regional Alliance",
          abbr = "SRA",
          colorHex = 0xFF157347,
          symbolLabel = "Federal Pillars",
          ideology = PoliticalIdeology.FEDERAL_REGIONALIST,
          constitutionSummary = "Sarkaria Commission federalism, Article 356 restraint, state rights.",
          status = PartyStatus.REGIONAL,
          headquarters = "Hyderabad / Chennai",
          presidentName = "N. Venkataraman",
          memberCount = 480000,
          fundingCrores = 360.0,
          historicalMode = true,
          allianceName = "Federal Front",
          lokSabhaSeats = 64,
          rajyaSabhaSeats = 28,
          nationalVoteSharePct = 14.7,
        ),
      )
    }
  }

  fun allStatesAndUTs(parties: List<PoliticalParty>): List<IndiaState> {
    val p0 = parties.getOrElse(0) { parties.first() }.id
    val p1 = parties.getOrElse(1) { parties.first() }.id
    val p2 = parties.getOrElse(2) { parties.first() }.id
    val p3 = parties.getOrElse(3) { parties.first() }.id
    val p4 = parties.getOrElse(4) { parties.first() }.id
    val p5 = parties.getOrElse(5) { parties.first() }.id

    return listOf(
      IndiaState("JK", "Jammu & Kashmir", "Srinagar / Jammu", true, 5, 90, 4, false, 2.4, 1.4, p1, p0, 48, 30, "Omar Farooq", "Lt. Gov. Sinha", 68.0, 22.0, "Tourism & Hydro Connectivity", 4291, 78, false, 0.27f, 0.12f, "North"),
      IndiaState("LA", "Ladakh", "Leh", true, 1, 0, 0, false, 0.3, 0.03, p0, p1, 0, 0, "UT Administration", "Lt. Gov. Mishra", 72.0, 18.0, "Sixth Schedule & Border Roads", 193, 2, false, 0.36f, 0.10f, "North"),
      IndiaState("HP", "Himachal Pradesh", "Shimla", false, 4, 68, 3, false, 2.1, 0.75, p1, p0, 40, 25, "Vikram Thakur", "Gov. Pratap", 74.0, 24.0, "Horticulture & Green Hydro", 3615, 61, false, 0.33f, 0.19f, "North"),
      IndiaState("PB", "Punjab", "Chandigarh", false, 13, 117, 7, false, 7.6, 3.1, p4, p1, 68, 32, "Harpreet Sandhu", "Gov. Purohit", 66.0, 31.0, "MSP Diversification & Groundwater", 13241, 167, false, 0.25f, 0.22f, "North"),
      IndiaState("CH", "Chandigarh", "Chandigarh", true, 1, 0, 0, false, 0.6, 0.12, p0, p1, 0, 0, "UT Administration", "Administrator", 78.0, 15.0, "Urban Metro & Heritage Zoning", 0, 1, false, 0.30f, 0.23f, "North"),
      IndiaState("UK", "Uttarakhand", "Dehradun", false, 5, 70, 3, false, 3.5, 1.2, p0, p1, 44, 21, "Devendra Rawat", "Gov. Gurmit", 75.0, 20.0, "Char Dham Rail & Disaster Resilience", 7791, 102, false, 0.39f, 0.24f, "North"),
      IndiaState("HR", "Haryana", "Chandigarh", false, 10, 90, 5, false, 11.2, 3.0, p0, p4, 48, 34, "Naresh Khattar", "Gov. Bandaru", 69.0, 28.0, "NCR Logistics & Agri-Export", 6228, 87, false, 0.29f, 0.28f, "North"),
      IndiaState("DL", "NCT of Delhi", "New Delhi", true, 7, 70, 3, false, 11.8, 2.1, p5, p0, 42, 26, "Arvind Raghav", "Lt. Gov. Saxena", 64.0, 29.0, "Air Quality, Yamuna & Centre-UT Jurisdiction", 0, 3, false, 0.32f, 0.30f, "North"),
      IndiaState("RJ", "Rajasthan", "Jaipur", false, 25, 200, 10, false, 15.9, 8.2, p0, p1, 112, 74, "Bhairon Rathore", "Gov. Mishra", 71.0, 26.0, "Solar Parks & Eastern Canal Project", 11283, 240, false, 0.20f, 0.36f, "West"),
      IndiaState("UP", "Uttar Pradesh", "Lucknow", false, 80, 403, 31, true, 26.8, 24.1, p0, p2, 245, 118, "Aditya Narayan", "Gov. Patel", 76.0, 23.0, "Expressways, MSMEs & Semiconductor Corridor", 57691, 762, false, 0.44f, 0.34f, "North"),
      IndiaState("BR", "Bihar", "Patna", false, 40, 243, 16, true, 9.2, 13.1, p4, p0, 128, 92, "Nitish Mandal", "Gov. Arlekar", 63.0, 33.0, "Flood Control, Special Grant & Youth Jobs", 8058, 261, false, 0.57f, 0.38f, "East"),
      IndiaState("SK", "Sikkim", "Gangtok", false, 1, 32, 1, false, 0.5, 0.07, p3, p0, 24, 6, "Prem Tamang", "Gov. Mathur", 84.0, 14.0, "Organic Farming & Border Rail", 199, 7, false, 0.66f, 0.31f, "Northeast"),
      IndiaState("AR", "Arunachal Pradesh", "Itanagar", false, 2, 60, 1, false, 0.4, 0.16, p0, p1, 44, 12, "Pema Dorjee", "Gov. Parnaik", 79.0, 16.0, "Frontier Highways & Hydropower", 2108, 2, false, 0.86f, 0.28f, "Northeast"),
      IndiaState("NL", "Nagaland", "Kohima", false, 1, 60, 1, false, 0.4, 0.22, p3, p0, 38, 16, "Neiphiu Angami", "Gov. Ganesan", 70.0, 21.0, "Art. 371A Autonomous Governance", 1289, 39, false, 0.85f, 0.36f, "Northeast"),
      IndiaState("MN", "Manipur", "Imphal", false, 2, 60, 1, false, 0.45, 0.32, p0, p1, 33, 21, "Biren Meitei", "Gov. Bhalla", 52.0, 38.0, "Peace Accord, Highways & Relief", 165, 27, false, 0.83f, 0.41f, "Northeast"),
      IndiaState("MZ", "Mizoram", "Aizawl", false, 1, 40, 1, false, 0.38, 0.13, p3, p1, 27, 10, "Lalduhoma Sailo", "Gov. Kambhampati", 76.0, 17.0, "Kaladan Multimodal Transit", 834, 23, false, 0.80f, 0.46f, "Northeast"),
      IndiaState("TR", "Tripura", "Agartala", false, 2, 60, 1, false, 0.82, 0.42, p0, p1, 36, 20, "Manik Debbarma", "Gov. Reddy", 73.0, 22.0, "Cross-Border Rail & Bamboo Industry", 1178, 20, false, 0.76f, 0.45f, "Northeast"),
      IndiaState("ML", "Meghalaya", "Shillong", false, 2, 60, 1, false, 0.52, 0.34, p3, p0, 35, 19, "Conrad Sangma", "Gov. Chauhan", 74.0, 20.0, "Sixth Schedule Mining & Eco-Tourism", 1450, 10, false, 0.75f, 0.38f, "Northeast"),
      IndiaState("AS", "Assam", "Dispur", false, 14, 126, 7, false, 5.8, 3.6, p0, p1, 74, 42, "Himanta Sarma", "Gov. Acharya", 72.0, 24.0, "Brahmaputra Floods & Electronics Hub", 2197, 101, false, 0.79f, 0.34f, "Northeast"),
      IndiaState("WB", "West Bengal", "Kolkata", false, 42, 294, 16, false, 18.2, 10.0, p5, p0, 186, 94, "Subhashree Banerjee", "Gov. Bose", 69.0, 27.0, "Port Logistics, MSMEs & MGNREGA Arrears", 3339, 129, false, 0.64f, 0.44f, "East"),
      IndiaState("JH", "Jharkhand", "Ranchi", false, 14, 81, 6, false, 4.7, 4.0, p4, p0, 47, 29, "Hemant Oraon", "Gov. Gangwar", 67.0, 26.0, "Mineral Royalty & Tribal Welfare", 4345, 50, false, 0.55f, 0.46f, "East"),
      IndiaState("OD", "Odisha", "Bhubaneswar", false, 21, 147, 10, false, 9.1, 4.7, p0, p3, 82, 54, "Mohan Patnaik", "Gov. Das", 77.0, 19.0, "Cyclone Preparedness & Steel Ports", 6794, 115, false, 0.56f, 0.54f, "East"),
      IndiaState("CT", "Chhattisgarh", "Raipur", false, 11, 90, 5, false, 5.4, 3.1, p0, p1, 54, 35, "Vishnu Sai", "Gov. Deka", 72.0, 23.0, "Paddy Procurement & Forest Rights", 11664, 170, false, 0.46f, 0.51f, "Central"),
      IndiaState("MP", "Madhya Pradesh", "Bhopal", false, 29, 230, 11, false, 14.9, 8.8, p0, p1, 144, 78, "Mohan Joshi", "Gov. Patel", 75.0, 24.0, "River Linking & Agri-Processing", 23012, 413, false, 0.35f, 0.47f, "Central"),
      IndiaState("GJ", "Gujarat", "Gandhinagar", false, 26, 182, 11, false, 25.8, 7.2, p0, p1, 134, 38, "Bhupendra Mehta", "Gov. Devvrat", 81.0, 18.0, "GIFT FinTech, Semiconductors & Ports", 14526, 166, false, 0.14f, 0.49f, "West"),
      IndiaState("DN", "DNH & Daman Diu", "Daman", true, 2, 0, 0, false, 0.4, 0.06, p0, p1, 0, 0, "UT Administration", "Administrator", 80.0, 14.0, "Coastal Industrial Estates", 38, 3, false, 0.17f, 0.56f, "West"),
      IndiaState("MH", "Maharashtra", "Mumbai", false, 48, 288, 19, true, 42.6, 12.8, p0, p1, 162, 108, "Devendra Kulkarni", "Gov. Radhakrishnan", 67.0, 29.0, "Coastal Rail, Drought Relief & FDI", 27920, 417, false, 0.25f, 0.60f, "West"),
      IndiaState("GA", "Goa", "Panaji", false, 2, 40, 1, false, 1.1, 0.16, p0, p1, 25, 13, "Pramod Naik", "Gov. Pillai", 74.0, 21.0, "Sustainable Tourism & Iron Ore", 191, 14, false, 0.21f, 0.69f, "West"),
      IndiaState("TG", "Telangana", "Hyderabad", false, 17, 119, 7, true, 15.6, 3.9, p1, p3, 68, 42, "Revanth Reddy", "Gov. Varma", 71.0, 24.0, "Pharma City, IT & Krishna Waters", 12769, 142, false, 0.37f, 0.64f, "South"),
      IndiaState("AP", "Andhra Pradesh", "Amaravati", false, 25, 175, 11, true, 14.8, 5.4, p3, p0, 118, 44, "Chandrababu Naidu", "Gov. Nazeer", 72.0, 22.0, "Amaravati Capital Grant & Polavaram", 13371, 123, false, 0.41f, 0.72f, "South"),
      IndiaState("KA", "Karnataka", "Bengaluru", false, 28, 224, 12, true, 26.2, 6.8, p1, p0, 132, 76, "Siddharamaiah Gowda", "Gov. Gehlot", 70.0, 25.0, "Bengaluru Metro, Tech & Tax Devolution", 5958, 316, false, 0.28f, 0.73f, "South"),
      IndiaState("KL", "Kerala", "Thiruvananthapuram", false, 20, 140, 9, false, 11.8, 3.6, p3, p1, 86, 48, "Pinarayi Menon", "Gov. Arif", 71.0, 27.0, "Vizhinjam Port, Borrowing Cap & Health", 941, 93, false, 0.27f, 0.85f, "South"),
      IndiaState("TN", "Tamil Nadu", "Chennai", false, 39, 234, 18, false, 28.4, 7.8, p3, p0, 148, 64, "M.K. Sundaram", "Gov. Ravi", 77.0, 21.0, "EV Manufacturing, GST Share & Language Policy", 12525, 649, false, 0.36f, 0.84f, "South"),
      IndiaState("PY", "Puducherry", "Puducherry", true, 1, 30, 1, false, 0.49, 0.16, p0, p3, 18, 10, "N. Rangasamy", "Lt. Gov. Kailashnathan", 73.0, 19.0, "Statehood Demand & Port Modernization", 98, 5, false, 0.40f, 0.83f, "South"),
      IndiaState("LD", "Lakshadweep", "Kavaratti", true, 1, 0, 0, false, 0.08, 0.007, p1, p0, 0, 0, "UT Administration", "Administrator", 78.0, 14.0, "Coral Conservation & Island Desalination", 10, 0, false, 0.16f, 0.87f, "Islands"),
      IndiaState("AN", "Andaman & Nicobar", "Port Blair", true, 1, 0, 0, false, 0.14, 0.04, p0, p1, 0, 0, "UT Administration", "Lt. Gov. Joshi", 81.0, 12.0, "Great Nicobar Transshipment & Maritime Security", 70, 1, false, 0.86f, 0.82f, "Islands"),
    )
  }

  fun initialConstituencies(states: List<IndiaState>): List<ConstituencySummary> = listOf(
    ConstituencySummary("ls_varanasi", "Varanasi (Lok Sabha)", "UP", "Lok Sabha", 42, 39, states.first { it.code == "UP" }.rulingPartyId, 61.8, 6.4, "Ganga Freight & Weaving Clusters"),
    ConstituencySummary("ls_mumbai_s", "Mumbai South (Lok Sabha)", "MH", "Lok Sabha", 2, 34, states.first { it.code == "MH" }.rulingPartyId, 53.2, 3.1, "Coastal Road & Financial Hub Housing"),
    ConstituencySummary("ls_bengaluru_c", "Bengaluru Central (Lok Sabha)", "KA", "Lok Sabha", 4, 46, states.first { it.code == "KA" }.rulingPartyId, 54.9, 2.8, "Suburban Rail & Water Supply"),
    ConstituencySummary("ls_chennai_c", "Chennai Central (Lok Sabha)", "TN", "Lok Sabha", 0, 38, states.first { it.code == "TN" }.rulingPartyId, 60.4, 9.2, "Metro Phase-II & Flood Drains"),
    ConstituencySummary("ls_patna_s", "Patna Sahib (Lok Sabha)", "BR", "Lok Sabha", 28, 44, states.first { it.code == "BR" }.rulingPartyId, 56.1, 4.1, "University Jobs & Industrial Parks"),
    ConstituencySummary("ls_kolkata_n", "Kolkata Uttar (Lok Sabha)", "WB", "Lok Sabha", 0, 35, states.first { it.code == "WB" }.rulingPartyId, 63.7, 5.0, "Heritage Tramways & MSME Credit"),
    ConstituencySummary("as_baramati", "Baramati (Vidhan Sabha)", "MH", "Assembly", 58, 36, states.first { it.code == "MH" }.rulingPartyId, 67.4, 4.6, "Sugar Cooperatives & Drip Irrigation"),
    ConstituencySummary("mun_bmc", "Brihanmumbai Ward 227", "MH", "Municipal", 0, 41, states.first { it.code == "MH" }.rulingPartyId, 51.0, 2.2, "Monsoon Stormwater & Waste-to-Energy"),
    ConstituencySummary("pan_sevagram", "Sevagram Gram Panchayat", "MH", "Panchayat", 94, 42, states.first { it.code == "MH" }.rulingPartyId, 76.5, 5.8, "Jal Jeevan Tap Water & Rural Roads"),
  )

  fun initialCentralMinistries(parties: List<PoliticalParty>): List<GovernmentDepartment> {
    val leadAbbr = parties.first().abbr
    val allyAbbr = parties.getOrElse(2) { parties.first() }.abbr
    return listOf(
      GovernmentDepartment("m_fin", "Ministry of Finance", MinistryScope.CENTRAL, "Nirmala Deshpande", leadAbbr, 485000, 84, "Digital GST & Capital Capex Push", 74),
      GovernmentDepartment("m_home", "Ministry of Home Affairs", MinistryScope.CENTRAL, "Amiteshwar Shah", leadAbbr, 219000, 81, "Modern Policing & Disaster Response", 79),
      GovernmentDepartment("m_def", "Ministry of Defence", MinistryScope.CENTRAL, "Rajnath Rathore", leadAbbr, 621000, 86, "Atmanirbhar Defence Corridors", 71),
      GovernmentDepartment("m_mea", "Ministry of External Affairs", MinistryScope.CENTRAL, "S. Subrahmanyam", leadAbbr, 24000, 91, "Global South & Indo-Pacific Compacts", 88),
      GovernmentDepartment("m_edu", "Ministry of Education", MinistryScope.CENTRAL, "Dharmendra Nair", leadAbbr, 125000, 76, "PM-SHRI Model Schools & Higher Ed", 69),
      GovernmentDepartment("m_hlth", "Ministry of Health & Family Welfare", MinistryScope.CENTRAL, "Mansukh Patel", allyAbbr, 92000, 75, "Ayushman District Critical Care", 72),
      GovernmentDepartment("m_rail", "Ministry of Railways", MinistryScope.CENTRAL, "Ashwini Iyer", leadAbbr, 265000, 82, "Dedicated Freight & Vande Metro", 77),
      GovernmentDepartment("m_agri", "Ministry of Agriculture", MinistryScope.CENTRAL, "Shivraj Chouhan", leadAbbr, 132000, 73, "PM-KISAN & Crop Insurance", 75),
      GovernmentDepartment("m_road", "Ministry of Road Transport & Highways", MinistryScope.CENTRAL, "Nitin Gadkari", leadAbbr, 278000, 89, "Bharatmala Expressways", 84),
      GovernmentDepartment("m_it", "Ministry of Electronics & IT", MinistryScope.CENTRAL, "Rajeev Chandran", leadAbbr, 21900, 87, "India Semiconductor & AI Compute", 68),
      GovernmentDepartment("m_com", "Ministry of Commerce & Industry", MinistryScope.CENTRAL, "Piyush Goyal", allyAbbr, 16500, 80, "PLI Manufacturing & FTAs", 73),
      GovernmentDepartment("m_rur", "Ministry of Rural Development", MinistryScope.CENTRAL, "Giriraj Tiwari", allyAbbr, 180000, 74, "PMAY-Gramin & Rural Roads", 76),
      GovernmentDepartment("m_env", "Ministry of Environment & Climate", MinistryScope.CENTRAL, "Bhupender Yadav", leadAbbr, 11200, 72, "National Green Hydrogen & Forests", 65),
      GovernmentDepartment("m_lab", "Ministry of Labour & Employment", MinistryScope.CENTRAL, "Mansukh Verma", allyAbbr, 24500, 71, "EPFO Social Security & Skill App", 67),
    )
  }

  fun initialStateDepartments(state: IndiaState, partyAbbr: String): List<GovernmentDepartment> = listOf(
    GovernmentDepartment("s_home", "State Home Department", MinistryScope.STATE, "R. K. Sharma", partyAbbr, 28500, 76, "Coastal & Cyber Policing Grid", 72),
    GovernmentDepartment("s_fin", "State Finance Department", MinistryScope.STATE, "A. P. Kulkarni", partyAbbr, 44000, 80, "State GST Compliance & Treasury", 78),
    GovernmentDepartment("s_edu", "State Education Department", MinistryScope.STATE, "Savita Phule", partyAbbr, 68000, 74, "Smart Zilla Parishad Classrooms", 70),
    GovernmentDepartment("s_hlth", "State Public Health", MinistryScope.STATE, "Dr. Praveen Rao", partyAbbr, 36000, 75, "Taluka Diagnostics & Maternal Care", 71),
    GovernmentDepartment("s_agri", "State Agriculture Department", MinistryScope.STATE, "Vasant Pawar", partyAbbr, 31000, 73, "Drip Irrigation & Crop Credit", 68),
    GovernmentDepartment("s_irr", "Irrigation & Water Resources", MinistryScope.STATE, "Jayant Patil", partyAbbr, 29000, 69, "Basin Canal Lining & Check Dams", 62),
    GovernmentDepartment("s_rb", "Roads & Buildings (PWD)", MinistryScope.STATE, "N. K. Shinde", partyAbbr, 39500, 78, "District Ring Roads & Bridges", 74),
    GovernmentDepartment("s_elec", "Electricity & Energy", MinistryScope.STATE, "P. B. Bawankule", partyAbbr, 34000, 77, "Solar Agricultural Feeders", 75),
    GovernmentDepartment("s_ind", "Industries & Mining", MinistryScope.STATE, "Uday Samant", partyAbbr, 18500, 81, "MIDC Plug-and-Play EV Parks", 73),
    GovernmentDepartment("s_it", "Information Technology", MinistryScope.STATE, "Meghna Deshmukh", partyAbbr, 6400, 84, "e-Gram Panchayat Fiber Grid", 79),
    GovernmentDepartment("s_mun", "Municipal Administration", MinistryScope.STATE, "Eknath More", partyAbbr, 26000, 72, "AMRUT Urban Water & Metro", 67),
    GovernmentDepartment("s_rur", "Rural Development & Panchayat", MinistryScope.STATE, "G. R. Mahajan", partyAbbr, 24000, 74, "Gram Sadak & Self-Help Credit", 72),
    GovernmentDepartment("s_trp", "State Transport", MinistryScope.STATE, "Pratap Sarnaik", partyAbbr, 14500, 71, "Electric State Bus Fleet", 66),
    GovernmentDepartment("s_pol", "Police Administration", MinistryScope.STATE, "DGP Control Room", partyAbbr, 21000, 77, "Dial-112 Emergency Modernization", 80),
  )

  fun initialBills(sponsorName: String): List<Bill> = listOf(
    Bill(
      id = "bill_digital_infra",
      title = "Digital Public Infrastructure & Data Governance Bill",
      billType = BillType.ORDINARY,
      originHouse = HouseType.LOK_SABHA,
      stage = LegislativeStage.SECOND_READING,
      summary = "Establishes statutory interoperability for UPI, DigiLocker, and citizen data trusts with Parliamentary oversight.",
      sponsorName = sponsorName,
      whipIssued = true,
      committeeRecommended = true,
      approvalImpact = 2.4,
      gdpImpact = 0.35,
      costCrores = 8500,
    ),
    Bill(
      id = "bill_finance_act",
      title = "Union Finance & Rationalised GST Cess Bill",
      billType = BillType.MONEY_BILL,
      originHouse = HouseType.LOK_SABHA,
      stage = LegislativeStage.FIRST_READING,
      summary = "Adjusts MSME corporate tax slabs and green energy customs incentives under Article 110.",
      sponsorName = "Minister of Finance",
      whipIssued = true,
      committeeRecommended = false,
      speakerCertifiedMoneyBill = true,
      approvalImpact = 1.8,
      gdpImpact = 0.45,
      costCrores = 14000,
    ),
    Bill(
      id = "bill_federal_gst",
      title = "Constitution (Federal Fiscal Council) Amendment Bill",
      billType = BillType.CONSTITUTIONAL_AMENDMENT,
      originHouse = HouseType.LOK_SABHA,
      stage = LegislativeStage.COMMITTEE_REFERRAL,
      summary = "Strengthens State Finance Commission devolution benchmarks under Art. 280 & Art. 368.",
      sponsorName = "Union Law & Parliamentary Affairs",
      whipIssued = true,
      committeeRecommended = true,
      affectsFederalPowers = true,
      approvalImpact = 2.0,
      gdpImpact = 0.25,
      costCrores = 0,
    ),
  )

  fun initialGrantRequests(homeState: IndiaState): List<CentreStateGrantRequest> = listOf(
    CentreStateGrantRequest(
      id = "gr_devolution",
      stateCode = homeState.code,
      stateName = homeState.name,
      title = "16th Finance Commission Statutory Tax Devolution Tranche",
      category = GrantCategory.FINANCE_COMMISSION_DEVOLUTION,
      amountCrores = 42800,
      costSharingCentrePct = 100,
      stage = GrantStage.FUNDS_SANCTIONED,
      centralMinistryName = "Ministry of Finance",
      financeAssessmentNote = "Constitutionally mandated under Article 280; automatically protected from discretionary executive freeze.",
      utilizationCertificateSubmitted = true,
      progressPct = 65,
    ),
    CentreStateGrantRequest(
      id = "gr_highway",
      stateCode = homeState.code,
      stateName = homeState.name,
      title = "${homeState.name} Multimodal Logistics & NHAI Expressway Corridor",
      category = GrantCategory.HIGHWAY_NHAI,
      amountCrores = 14500,
      costSharingCentrePct = 60,
      stage = GrantStage.CENTRAL_MINISTRY_REVIEW,
      centralMinistryName = "Ministry of Road Transport & Highways",
      financeAssessmentNote = "Awaiting DPR land acquisition verification & 60:40 Centre-State cost-sharing commitment.",
      progressPct = 15,
    ),
    CentreStateGrantRequest(
      id = "gr_disaster",
      stateCode = "AS",
      stateName = "Assam",
      title = "Brahmaputra Flood Relief & River Embankment Resilience",
      category = GrantCategory.DISASTER_RELIEF,
      amountCrores = 4200,
      costSharingCentrePct = 90,
      stage = GrantStage.FINANCE_MINISTRY_ASSESSMENT,
      centralMinistryName = "Ministry of Home Affairs",
      financeAssessmentNote = "NDRF Inter-Ministerial Central Team damage report verified; fiscal release pending.",
      progressPct = 20,
    ),
  )

  fun initialCentralBudget(): CentralBudget = CentralBudget(
    incomeTaxCrores = 1185000,
    corporateTaxCrores = 1040000,
    gstRevenueCrores = 1090000,
    customsDutiesCrores = 245000,
    borrowingCrores = 1560000,
    defenceSpendCrores = 621000,
    infrastructureSpendCrores = 1111000,
    educationSpendCrores = 125000,
    healthcareSpendCrores = 92000,
    stateTransfersCrores = 1380000,
    nationalGdpLakhCrores = 326.5,
    gdpGrowthPct = 6.9,
    inflationPct = 4.6,
    unemploymentPct = 6.8,
    publicDebtPctGdp = 81.4,
  )

  fun initialStateBudget(state: IndiaState): StateBudget = StateBudget(
    stateCode = state.code,
    stateGstShareCrores = (state.gdpLakhCrores * 3600).toLong().coerceAtLeast(18000),
    stateOwnTaxesCrores = (state.gdpLakhCrores * 4800).toLong().coerceAtLeast(22000),
    centralTransfersCrores = (state.gdpLakhCrores * 2900).toLong().coerceAtLeast(16000),
    grantsReceivedCrores = 18500,
    borrowingsCrores = (state.gdpLakhCrores * 2400).toLong().coerceAtLeast(8000),
    salariesPensionsCrores = (state.gdpLakhCrores * 5600).toLong().coerceAtLeast(24000),
    welfareSchemesCrores = (state.gdpLakhCrores * 3800).toLong().coerceAtLeast(15000),
    infrastructureCrores = (state.gdpLakhCrores * 3400).toLong().coerceAtLeast(14000),
    stateGdpLakhCrores = state.gdpLakhCrores,
  )

  fun initialCrises(homeState: IndiaState): List<PoliticalCrisis> = listOf(
    PoliticalCrisis(
      id = "crisis_msp_farmers",
      title = "Kisan Mahapanchayat Demand for Legal MSP Guarantee",
      category = "Agrarian Protest",
      severity = CrisisSeverity.MODERATE,
      summary = "Farmer unions across Punjab, Haryana, and Western UP have called a peaceful highway sit-in demanding statutory procurement pricing and fertilizer subsidy protection.",
      affectedStateCode = "PB",
      options = listOf(
        CrisisResponseOption(
          id = "opt_msp_committee",
          label = "Constitute Parliamentary & Farmer Commission",
          constitutionalNote = "Uses cooperative dialogue; avoids heavy-handed Art. 19 restrictions.",
          approvalDelta = 2.1,
          stabilityDelta = 3.0,
          gdpDelta = -0.05,
          costCrores = 4500,
        ),
        CrisisResponseOption(
          id = "opt_msp_package",
          label = "Expand Direct Krishi Bonus & Cold-Chain Infra",
          constitutionalNote = "Requires Supplementary Demand for Grants in Lok Sabha.",
          approvalDelta = 3.8,
          stabilityDelta = 4.2,
          gdpDelta = 0.15,
          costCrores = 18000,
        ),
        CrisisResponseOption(
          id = "opt_msp_firm",
          label = "Enforce Highway Injunction & Reject Statutory MSP",
          constitutionalNote = "High risk of opposition adjournment motions & rural backlash.",
          approvalDelta = -4.2,
          stabilityDelta = -5.0,
          gdpDelta = 0.05,
          costCrores = 0,
        ),
      ),
    ),
    PoliticalCrisis(
      id = "crisis_gst_council",
      title = "State Finance Ministers Dispute Cess Distribution",
      category = "Centre-State Federal Dispute",
      severity = CrisisSeverity.SEVERE,
      summary = "Five major states including ${homeState.name} demand inclusion of central cesses in the divisible pool ahead of the GST Council meeting.",
      affectedStateCode = homeState.code,
      options = listOf(
        CrisisResponseOption(
          id = "opt_gst_compromise",
          label = "Convene Special GST Council (Art. 279A) Compromise",
          constitutionalNote = "Preserves federal consensus; Centre holds 1/3 weight, States 2/3.",
          approvalDelta = 2.6,
          stabilityDelta = 4.5,
          gdpDelta = 0.10,
          costCrores = 12000,
        ),
        CrisisResponseOption(
          id = "opt_gst_fc",
          label = "Refer Dispute to 16th Finance Commission Terms",
          constitutionalNote = "Respects Article 280 constitutional neutrality.",
          approvalDelta = 1.2,
          stabilityDelta = 2.0,
          gdpDelta = 0.0,
          costCrores = 0,
        ),
      ),
    ),
  )

  fun initialMediaHeadlines(dateLabel: String): List<MediaHeadline> = listOf(
    MediaHeadline(
      id = "med_1",
      outlet = "Doordarshan Sansad Desk",
      channelType = MediaChannelType.TV_NEWS,
      headline = "Parliament prepares for high-stakes debates on Digital Governance & GST rationalization.",
      sentimentTag = "Balanced",
      dateLabel = dateLabel,
    ),
    MediaHeadline(
      id = "med_2",
      outlet = "The Civic Chronicle",
      channelType = MediaChannelType.NEWSPAPER,
      headline = "Editorial: Fiscal discipline vs. welfare expansion tests coalition arithmetic in New Delhi.",
      sentimentTag = "Critical",
      dateLabel = dateLabel,
    ),
    MediaHeadline(
      id = "med_3",
      outlet = "LokNiti-CSDS Tracker",
      channelType = MediaChannelType.POLL,
      headline = "Voter sentiment survey flags inflation and youth employment as top electoral priorities.",
      sentimentTag = "Balanced",
      dateLabel = dateLabel,
    ),
  )

  fun initialDiplomacy(): List<DiplomaticPartner> = listOf(
    DiplomaticPartner("us", "United States", "Americas", 76, 128.4, "iCET Tech & Semiconductor Pact", "Quad Strategic Partnership"),
    DiplomaticPartner("ru", "Russia", "Eurasia", 72, 65.2, "Energy & Defence Sustainment", "Longstanding Bilateral Ties"),
    DiplomaticPartner("cn", "China", "East Asia", 41, 118.0, "Border Disengagement Talks", "LAC Vigilance & Trade Imbalance"),
    DiplomaticPartner("eu", "European Union", "Europe", 74, 134.8, "FTA & Green Hydrogen Dialogue", "CBAM Carbon Border Negotiations"),
    DiplomaticPartner("jp", "Japan", "East Asia", 84, 22.9, "High-Speed Rail & Indo-Pacific Infra", "Special Strategic Global Partnership"),
    DiplomaticPartner("uk", "United Kingdom", "Europe", 71, 38.6, "UK-India FTA Final Chapters", "Commonwealth & Services Mobility"),
    DiplomaticPartner("nbr", "SAARC & BIMSTEC Neighbours", "South Asia", 63, 48.2, "Cross-Border Power Grid & Rail", "Neighbourhood First Balance"),
    DiplomaticPartner("un", "United Nations", "Multilateral", 79, 0.0, "UNSC Reform & Climate Finance", "Global South Leadership"),
  )

  fun createInitialSimulation(
    leaderName: String,
    customParty: PoliticalParty?,
    selectedExistingPartyId: String?,
    office: OfficeLevel,
    homeStateCode: String,
    difficulty: DifficultyMode,
    historicalMode: Boolean,
    saveName: String,
  ): SimulationState {
    val baseParties = defaultParties(historicalMode).toMutableList()
    val chosenParty = if (customParty != null) {
      // Scale starting seats realistically based on chosen career office
      val adjusted = when (office) {
        OfficeLevel.PRIME_MINISTER -> customParty.copy(lokSabhaSeats = 238, rajyaSabhaSeats = 94, nationalVoteSharePct = 36.0)
        OfficeLevel.UNION_MINISTER -> customParty.copy(lokSabhaSeats = 84, rajyaSabhaSeats = 32, nationalVoteSharePct = 14.5)
        OfficeLevel.CHIEF_MINISTER -> customParty.copy(lokSabhaSeats = 32, rajyaSabhaSeats = 18, nationalVoteSharePct = 6.8)
        OfficeLevel.MP_LOK_SABHA -> customParty.copy(lokSabhaSeats = 14, rajyaSabhaSeats = 6, nationalVoteSharePct = 3.2)
        else -> customParty.copy(lokSabhaSeats = 3, rajyaSabhaSeats = 1, nationalVoteSharePct = 1.4)
      }
      // Trim first party seats so total stays 543
      val diffLs = adjusted.lokSabhaSeats
      val first = baseParties[0]
      baseParties[0] = first.copy(lokSabhaSeats = (first.lokSabhaSeats - diffLs).coerceAtLeast(40))
      baseParties.add(0, adjusted)
      adjusted
    } else {
      val idx = baseParties.indexOfFirst { it.id == selectedExistingPartyId }.takeIf { it >= 0 } ?: 0
      baseParties[idx] = baseParties[idx].copy(isPlayerParty = true)
      baseParties[idx]
    }

    val states = allStatesAndUTs(baseParties).map { st ->
      if (st.code == homeStateCode && (office == OfficeLevel.CHIEF_MINISTER || office == OfficeLevel.STATE_MINISTER)) {
        st.copy(
          rulingPartyId = chosenParty.id,
          cmName = if (office == OfficeLevel.CHIEF_MINISTER) leaderName else st.cmName,
          rulingSeats = (st.assemblySeats * 0.56).toInt().coerceAtLeast(18),
        )
      } else st
    }

    val homeState = states.firstOrNull { it.code == homeStateCode } ?: states.first()
    val startYear = if (historicalMode) 1991 else 2026
    val focus = if (office == OfficeLevel.CHIEF_MINISTER || office == OfficeLevel.STATE_MINISTER || office == OfficeLevel.MLA || office == OfficeLevel.PANCHAYAT_SARPANCH || office == OfficeLevel.MUNICIPAL_CORPORATOR) {
      GovernanceFocus.STATE
    } else {
      GovernanceFocus.CENTRAL
    }

    val alliedIds = baseParties
      .filter { it.id != chosenParty.id && it.allianceName == chosenParty.allianceName }
      .map { it.id }

    val startApproval = when (difficulty) {
      DifficultyMode.REFORMER -> 62.0
      DifficultyMode.COALITION -> 55.0
      DifficultyMode.CONSTITUTIONAL_CRISIS -> 47.0
    }

    val startStability = when (difficulty) {
      DifficultyMode.REFORMER -> 80.0
      DifficultyMode.COALITION -> 71.0
      DifficultyMode.CONSTITUTIONAL_CRISIS -> 58.0
    }

    val constituencyLabel = when (office) {
      OfficeLevel.PANCHAYAT_SARPANCH -> "${homeState.capital} Gram Panchayat"
      OfficeLevel.MUNICIPAL_CORPORATOR -> "${homeState.capital} Municipal Ward"
      OfficeLevel.MLA, OfficeLevel.STATE_MINISTER, OfficeLevel.CHIEF_MINISTER -> "${homeState.capital} Vidhan Sabha"
      else -> "${homeState.capital} Lok Sabha"
    }

    return SimulationState(
      saveName = saveName.ifBlank { "$leaderName — ${chosenParty.abbr}" },
      difficulty = difficulty,
      historicalMode = historicalMode,
      historicalEraLabel = if (historicalMode) "1991 Economic Liberalisation Era" else "Contemporary Republic",
      turnNumber = 1,
      currentYear = startYear,
      currentMonth = 4,
      activeSession = ParliamentSession.BUDGET,
      governanceFocus = focus,
      playerCareer = PlayerCareer(
        leaderName = leaderName,
        partyId = chosenParty.id,
        office = office,
        homeStateCode = homeState.code,
        constituencyName = constituencyLabel,
        reputation = 64.0,
        personalApproval = startApproval,
        milestones = listOf("Sworn in as ${office.title} representing ${homeState.name}"),
      ),
      parties = baseParties,
      states = states,
      constituencies = initialConstituencies(states),
      centralMinistries = initialCentralMinistries(baseParties),
      stateDepartments = initialStateDepartments(homeState, chosenParty.abbr),
      bills = initialBills(leaderName),
      grantRequests = initialGrantRequests(homeState),
      centralBudget = initialCentralBudget(),
      stateBudget = initialStateBudget(homeState),
      activeCrises = initialCrises(homeState),
      mediaHeadlines = initialMediaHeadlines("Apr $startYear"),
      diplomaticPartners = initialDiplomacy(),
      alliancePartyIds = alliedIds,
      coalitionStabilityPct = startStability,
      publicApprovalPct = startApproval,
      lokSabhaSpeakerPartyAbbr = chosenParty.abbr,
      partyManagement = initialPartyManagement(chosenParty, leaderName, difficulty),
    )
  }

  fun initialPartyManagement(
    party: PoliticalParty,
    leaderName: String,
    difficulty: DifficultyMode,
  ): PartyManagementState {
    val baseOffset = when (difficulty) {
      DifficultyMode.REFORMER -> 8.0
      DifficultyMode.COALITION -> 0.0
      DifficultyMode.CONSTITUTIONAL_CRISIS -> -10.0
    }
    val secondaryIdeology = when (party.ideology) {
      PoliticalIdeology.DEVELOPMENT_CENTRIST -> PoliticalIdeology.SOCIAL_DEMOCRATIC
      PoliticalIdeology.SOCIAL_DEMOCRATIC -> PoliticalIdeology.AGRARIAN_POPULIST
      PoliticalIdeology.CULTURAL_NATIONALIST -> PoliticalIdeology.DEVELOPMENT_CENTRIST
      PoliticalIdeology.FEDERAL_REGIONALIST -> PoliticalIdeology.SOCIAL_DEMOCRATIC
      PoliticalIdeology.AGRARIAN_POPULIST -> PoliticalIdeology.FEDERAL_REGIONALIST
      PoliticalIdeology.GREEN_REFORMER -> PoliticalIdeology.DEVELOPMENT_CENTRIST
    }
    val counterweightIdeology = when (party.ideology) {
      PoliticalIdeology.DEVELOPMENT_CENTRIST -> PoliticalIdeology.AGRARIAN_POPULIST
      PoliticalIdeology.SOCIAL_DEMOCRATIC -> PoliticalIdeology.DEVELOPMENT_CENTRIST
      PoliticalIdeology.CULTURAL_NATIONALIST -> PoliticalIdeology.FEDERAL_REGIONALIST
      PoliticalIdeology.FEDERAL_REGIONALIST -> PoliticalIdeology.CULTURAL_NATIONALIST
      PoliticalIdeology.AGRARIAN_POPULIST -> PoliticalIdeology.CULTURAL_NATIONALIST
      PoliticalIdeology.GREEN_REFORMER -> PoliticalIdeology.AGRARIAN_POPULIST
    }

    val factions = listOf(
      PartyFaction(
        id = "fac_core",
        name = "${party.abbr} Sangathan Mainstream",
        leaderName = leaderName,
        ideology = party.ideology,
        seatSharePct = 42,
        loyaltyPct = (84.0 + baseOffset).coerceIn(40.0, 96.0),
        ideologicalAlignmentPct = PartyManagementEngine.ideologicalProximityPct(party.ideology, party.ideology),
        influenceScore = 82,
        status = FactionStatus.PACIFIED,
        coreDemand = "Protect party manifesto continuity & central booth discipline",
      ),
      PartyFaction(
        id = "fac_reform",
        name = "Policy Technocrats & Urban Wing",
        leaderName = "Nandini Kulkarni",
        ideology = secondaryIdeology,
        seatSharePct = 24,
        loyaltyPct = (70.0 + baseOffset).coerceIn(30.0, 94.0),
        ideologicalAlignmentPct = PartyManagementEngine.ideologicalProximityPct(secondaryIdeology, party.ideology),
        influenceScore = 64,
        status = FactionStatus.LOYAL,
        coreDemand = "Accelerated capex reform & merit-based ministry berths",
      ),
      PartyFaction(
        id = "fac_regional",
        name = "State Satraps & Federal Caucus",
        leaderName = "Mahendra Chauhan",
        ideology = PoliticalIdeology.FEDERAL_REGIONALIST,
        seatSharePct = 20,
        loyaltyPct = (58.0 + baseOffset).coerceIn(25.0, 90.0),
        ideologicalAlignmentPct = PartyManagementEngine.ideologicalProximityPct(PoliticalIdeology.FEDERAL_REGIONALIST, party.ideology),
        influenceScore = 71,
        status = FactionStatus.RESTIVE,
        coreDemand = "Greater state ticket autonomy & GST devolution assurances",
      ),
      PartyFaction(
        id = "fac_dissident",
        name = "Ideological Purists & Old Guard",
        leaderName = "Keshav Narayan",
        ideology = counterweightIdeology,
        seatSharePct = 14,
        loyaltyPct = (46.0 + baseOffset).coerceIn(20.0, 88.0),
        ideologicalAlignmentPct = PartyManagementEngine.ideologicalProximityPct(counterweightIdeology, party.ideology),
        influenceScore = 54,
        status = FactionStatus.RESTIVE,
        coreDemand = "Halt ideological drift & restore Parliamentary Board primacy",
      ),
    )

    val rebels = listOf(
      PartyMemberRebel(
        id = "reb_1",
        name = "Harishankar Tiwari",
        roleTitle = "3-Term Lok Sabha MP",
        factionId = "fac_dissident",
        loyaltyPct = (42.0 + baseOffset).coerceIn(18.0, 80.0),
        ambitionLevel = 84,
        grievance = "Passed over in Cabinet expansion; threatening floor abstention on Money Bills.",
        rebellionRisk = RebellionRisk.CRITICAL,
        canTriggerAntiDefection = true,
      ),
      PartyMemberRebel(
        id = "reb_2",
        name = "Sulochana Pawar",
        roleTitle = "Pradesh Vice-President & MLA",
        factionId = "fac_regional",
        loyaltyPct = (55.0 + baseOffset).coerceIn(22.0, 84.0),
        ambitionLevel = 72,
        grievance = "Opposes high-command candidate nominations in home state districts.",
        rebellionRisk = RebellionRisk.WATCH,
        canTriggerAntiDefection = true,
      ),
      PartyMemberRebel(
        id = "reb_3",
        name = "Vikramaditya Bose",
        roleTitle = "Rajya Sabha Chief Spokesperson",
        factionId = "fac_reform",
        loyaltyPct = (68.0 + baseOffset).coerceIn(30.0, 90.0),
        ambitionLevel = 65,
        grievance = "Pushing for a formal Youth & Tech Wing quota in the Party Working Committee.",
        rebellionRisk = RebellionRisk.LOW,
        canTriggerAntiDefection = true,
      ),
    )

    val rawChallenge = if (difficulty == DifficultyMode.CONSTITUTIONAL_CRISIS) {
      LeadershipChallenge(
        id = "chal_init",
        challengerName = "Keshav Narayan",
        challengerFactionId = "fac_dissident",
        title = "Emergency CWC Requisition",
        supportPct = 46.0,
        turnsRemaining = 3,
        description = "Old Guard delegates demand an immediate review of High-Command ticket distribution and ideological alignment.",
      )
    } else null

    return PartyManagementEngine.recalculateMetrics(
      PartyManagementState(
        highCommandAuthorityPct = (72.0 + baseOffset * 0.5).coerceIn(45.0, 90.0),
        activeIdeologicalLine = party.ideology,
        whipStrictness = WhipPolicy.BALANCED_WHIP,
        factions = factions,
        rebelliousMembers = rebels,
        activeChallenge = rawChallenge,
        lastInternalDispatch = "${party.abbr} High Command convened; monitor factional loyalty and Tenth Schedule whip discipline.",
      ),
    )
  }
}
