package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val preferredDifficulty: String = "COALITION",
  val highestOffice: String = "Local Leader",
  val campaignsPlayed: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CampaignSaveDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val saveName: String = "",
  val leaderName: String = "",
  val partyName: String = "",
  val partyAbbr: String = "",
  val currentOffice: String = "",
  val homeStateCode: String = "MH",
  val difficulty: String = "COALITION",
  val historicalMode: Boolean = false,
  val turnNumber: Long = 1L,
  val currentYear: Long = 2026L,
  val currentMonth: Long = 4L,
  val publicApproval: Double = 55.0,
  val nationalGdpGrowth: Double = 6.9,
  val lokSabhaSeats: Long = 0L,
  val stateAssemblySeats: Long = 0L,
  val stateSnapshot: Map<String, Any> = emptyMap(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChronicleEntryDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val campaignId: String = "",
  val title: String = "",
  val category: String = "CONSTITUTION",
  val summary: String = "",
  val simulatedDate: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)
