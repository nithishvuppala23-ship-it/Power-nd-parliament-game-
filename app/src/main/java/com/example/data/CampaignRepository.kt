package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.SimulationState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CampaignRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeCampaigns(userId: String): Flow<List<CampaignSaveDoc>> = flow {
    require(userId.isNotBlank()) { "userId must not be blank" }
    val path = "users/$userId/campaigns"
    emitAll(
      db.collection("users").document(userId).collection("campaigns")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            CampaignSaveDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeChronicles(userId: String): Flow<List<ChronicleEntryDoc>> = flow {
    require(userId.isNotBlank()) { "userId must not be blank" }
    val path = "users/$userId/chronicles"
    emitAll(
      db.collection("users").document(userId).collection("chronicles")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(40)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ChronicleEntryDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch" }
      val docRef = db.collection("users").document(uid)
      val snap = docRef.get().await()
      val safeName = displayName.trim().ifBlank { "Statesperson" }.take(80)
      if (!snap.exists()) {
        val payload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "preferredDifficulty" to "COALITION",
          "highestOffice" to "Local Leader",
          "campaignsPlayed" to 0L,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun saveCampaign(
    state: SimulationState,
    existingDocId: String = state.saveId,
  ): Result<String> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns"
    return try {
      val uid = requireUserId()
      val isCreate = existingDocId.isBlank()
      val docRef = if (isCreate) {
        db.collection("users").document(uid).collection("campaigns").document()
      } else {
        db.collection("users").document(uid).collection("campaigns").document(existingDocId)
      }
      path = docRef.path

      val saveName = state.saveName.trim().ifBlank { "${state.playerCareer.leaderName} Campaign" }.take(80)
      val leaderName = state.playerCareer.leaderName.trim().ifBlank { "Leader" }.take(60)
      val partyName = state.playerParty.name.trim().ifBlank { "Independent" }.take(80)
      val partyAbbr = state.playerParty.abbr.trim().ifBlank { "IND" }.take(12)
      val stateSeats = state.homeState.rulingSeats.coerceIn(0, 403)
      val lsSeats = state.coalitionLokSabhaSeats.coerceIn(0, 543)
      val approval = state.publicApprovalPct.coerceIn(0.0, 100.0)
      val gdpGrowth = state.centralBudget.gdpGrowthPct.coerceIn(-30.0, 30.0)
      val snapshotMap = StateSnapshotCodec.encode(state)

      if (isCreate) {
        val createPayload = mapOf(
          "userId" to uid,
          "saveName" to saveName,
          "leaderName" to leaderName,
          "partyName" to partyName,
          "partyAbbr" to partyAbbr,
          "currentOffice" to state.playerCareer.office.name,
          "homeStateCode" to state.playerCareer.homeStateCode,
          "difficulty" to state.difficulty.name,
          "historicalMode" to state.historicalMode,
          "turnNumber" to state.turnNumber.toLong().coerceIn(1L, 100000L),
          "currentYear" to state.currentYear.toLong().coerceIn(1950L, 2200L),
          "currentMonth" to state.currentMonth.toLong().coerceIn(1L, 12L),
          "publicApproval" to approval,
          "nationalGdpGrowth" to gdpGrowth,
          "lokSabhaSeats" to lsSeats.toLong(),
          "stateAssemblySeats" to stateSeats.toLong(),
          "stateSnapshot" to snapshotMap,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(createPayload).await()
      } else {
        val updatePayload = mapOf(
          "saveName" to saveName,
          "leaderName" to leaderName,
          "partyName" to partyName,
          "partyAbbr" to partyAbbr,
          "currentOffice" to state.playerCareer.office.name,
          "homeStateCode" to state.playerCareer.homeStateCode,
          "difficulty" to state.difficulty.name,
          "historicalMode" to state.historicalMode,
          "turnNumber" to state.turnNumber.toLong().coerceIn(1L, 100000L),
          "currentYear" to state.currentYear.toLong().coerceIn(1950L, 2200L),
          "currentMonth" to state.currentMonth.toLong().coerceIn(1L, 12L),
          "publicApproval" to approval,
          "nationalGdpGrowth" to gdpGrowth,
          "lokSabhaSeats" to lsSeats.toLong(),
          "stateAssemblySeats" to stateSeats.toLong(),
          "stateSnapshot" to snapshotMap,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(updatePayload).await()
      }

      // Best-effort update user profile highest office
      try {
        db.collection("users").document(uid).update(
          mapOf(
            "highestOffice" to state.playerCareer.office.title.take(60),
            "preferredDifficulty" to state.difficulty.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } catch (profileErr: Exception) {
        Log.w("CampaignRepo", "Non-critical profile update skipped: ${profileErr.message}")
      }

      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteCampaign(campaignId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns/$campaignId"
    return try {
      val uid = requireUserId()
      require(campaignId.isNotBlank()) { "campaignId cannot be blank" }
      val docRef = db.collection("users").document(uid).collection("campaigns").document(campaignId)
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun logChronicle(
    campaignId: String,
    title: String,
    category: String,
    summary: String,
    simulatedDate: String,
  ): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chronicles"
    return try {
      val uid = requireUserId()
      val safeCampaignId = campaignId.ifBlank { "session_active" }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
      val docRef = db.collection("users").document(uid).collection("chronicles").document()
      path = docRef.path
      val payload = mapOf(
        "userId" to uid,
        "campaignId" to safeCampaignId,
        "title" to title.trim().ifBlank { "Constitutional Milestone" }.take(140),
        "category" to category,
        "summary" to summary.trim().ifBlank { title }.take(600),
        "simulatedDate" to simulatedDate.trim().ifBlank { "2026" }.take(40),
        "createdAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }
}
