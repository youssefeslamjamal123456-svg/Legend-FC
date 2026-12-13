package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : GameDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.handleStreamErrors(uid: String, path: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    override fun observeClubProfile(userId: String): Flow<ClubProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(ClubProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeSquadPlayers(userId: String): Flow<List<SquadPlayer>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/squadPlayers"
        emitAll(
            db.collection("users").document(uid).collection("squadPlayers")
                .snapshots()
                .map { snap -> snap.toObjects(SquadPlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeCareerState(userId: String): Flow<CareerState?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/careerState/main"
        emitAll(
            db.collection("users").document(uid).collection("careerState").document("main")
                .snapshots()
                .map { snap -> snap.toObject(CareerState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeManagerPlayers(userId: String): Flow<List<ManagerPlayer>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/managerPlayers"
        emitAll(
            db.collection("users").document(uid).collection("managerPlayers")
                .snapshots()
                .map { snap -> snap.toObjects(ManagerPlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeYouthProspects(userId: String): Flow<List<YouthProspect>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/youthProspects"
        emitAll(
            db.collection("users").document(uid).collection("youthProspects")
                .snapshots()
                .map { snap -> snap.toObjects(YouthProspect::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeEventProgress(userId: String): Flow<List<EventProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/eventProgress"
        emitAll(
            db.collection("users").document(uid).collection("eventProgress")
                .snapshots()
                .map { snap -> snap.toObjects(EventProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override fun observeRetiredPlayers(userId: String): Flow<List<RetiredPlayer>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/retiredPlayers"
        emitAll(
            db.collection("users").document(uid).collection("retiredPlayers")
                .snapshots()
                .map { snap -> snap.toObjects(RetiredPlayer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path)
        )
    }

    override suspend fun ensureUserInitialized(displayName: String?): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userDoc = db.collection("users").document(uid)
        return try {
            val profileSnap = userDoc.get().await()
            val cleanManager = (displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "المدرب").take(40)
            if (!profileSnap.exists()) {
                val batch = db.batch()
                batch.set(
                    userDoc,
                    mapOf(
                        "userId" to uid,
                        "clubName" to "ريال مدريد",
                        "managerName" to cleanManager,
                        "coins" to 250_000_000L,
                        "gems" to 1_500L,
                        "formation" to "4-3-3",
                        "clubMatchesPlayed" to 0,
                        "clubWins" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                FootballCatalog.starterSquadTemplates.forEachIndexed { index, t ->
                    val pRef = userDoc.collection("squadPlayers").document()
                    val isStarter = index < 11
                    batch.set(
                        pRef,
                        mapOf(
                            "userId" to uid,
                            "name" to t.name,
                            "position" to t.position,
                            "nation" to t.nation,
                            "club" to t.club,
                            "ovr" to t.ovr,
                            "pot" to t.pot,
                            "pac" to t.pac,
                            "sho" to t.sho,
                            "pas" to t.pas,
                            "dri" to t.dri,
                            "def" to t.def,
                            "phy" to t.phy,
                            "rarity" to t.rarity.name,
                            "marketValueEur" to t.marketValueEur,
                            "starter" to isStarter,
                            "slotIndex" to if (isStarter) index else -1,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            } else {
                // Smoothly upgrade legacy low-coin accounts (< €2M) to the realistic €250M economy
                val existingCoins = profileSnap.getLong("coins") ?: 0L
                if (existingCoins < 2_000_000L) {
                    userDoc.update(
                        mapOf(
                            "coins" to 250_000_000L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val careerDoc = userDoc.collection("careerState").document("main")
            if (!careerDoc.get().await().exists()) {
                val batch = db.batch()
                batch.set(
                    careerDoc,
                    mapOf(
                        "userId" to uid,
                        "playerName" to cleanManager,
                        "playerPosition" to "ST",
                        "playerNumber" to 10,
                        "playerClub" to "ريال مدريد",
                        "playerOvr" to 74,
                        "playerMarketValueEur" to 8_500_000L,
                        "maverickPoints" to 120,
                        "virtuosoPoints" to 100,
                        "heartbeatPoints" to 110,
                        "playerMatches" to 0,
                        "playerGoals" to 0,
                        "playerAssists" to 0,
                        "managedClub" to "ريال مدريد",
                        "transferBudgetEur" to 85_000_000L,
                        "wageBudgetEur" to 1_200_000L,
                        "currentMonth" to 7,
                        "seasonYear" to 2026,
                        "leagueWins" to 0,
                        "leagueDraws" to 0,
                        "leagueLosses" to 0,
                        "goalsFor" to 0,
                        "goalsAgainst" to 0,
                        "leaguePoints" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                FootballCatalog.initialManagerSquad(uid).forEach { mp ->
                    val mpRef = userDoc.collection("managerPlayers").document()
                    batch.set(
                        mpRef,
                        mapOf(
                            "userId" to uid,
                            "name" to mp.name,
                            "age" to mp.age,
                            "position" to mp.position,
                            "nation" to mp.nation,
                            "ovr" to mp.ovr,
                            "pot" to mp.pot,
                            "marketValueEur" to mp.marketValueEur,
                            "wageEur" to mp.wageEur,
                            "youthGraduate" to mp.youthGraduate,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                listOf("مصر وشمال أفريقيا", "البرازيل", "إسبانيا").forEach { region ->
                    val y = FootballCatalog.generateYouthProspect(uid, region)
                    val yRef = userDoc.collection("youthProspects").document()
                    batch.set(
                        yRef,
                        mapOf(
                            "userId" to uid,
                            "name" to y.name,
                            "age" to y.age,
                            "position" to y.position,
                            "nation" to y.nation,
                            "scoutRegion" to y.scoutRegion,
                            "ovr" to y.ovr,
                            "potMin" to y.potMin,
                            "potMax" to y.potMax,
                            "marketValueEur" to y.marketValueEur,
                            "promoted" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDoc.path)
            Result.failure(e)
        }
    }

    override suspend fun updateClubCurrenciesAndFormation(
        coins: Long?,
        gems: Long?,
        formation: String?,
        clubName: String?,
        matchesDelta: Int,
        winsDelta: Int
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            coins?.let { updates["coins"] = it.coerceIn(0L, 999_000_000L) }
            gems?.let { updates["gems"] = it.coerceIn(0L, 9_999_999L) }
            formation?.let { updates["formation"] = it }
            clubName?.let { updates["clubName"] = it.trim().take(40).ifEmpty { "سترايك إف سي" } }
            if (matchesDelta != 0) updates["clubMatchesPlayed"] = FieldValue.increment(matchesDelta.toLong())
            if (winsDelta != 0) updates["clubWins"] = FieldValue.increment(winsDelta.toLong())
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun addSquadPlayers(players: List<PlayerTemplate>): Result<Unit> {
        var path = "users/unknown/squadPlayers"
        return try {
            val uid = requireUserId()
            path = "users/$uid/squadPlayers"
            val batch = db.batch()
            players.forEach { t ->
                val docRef = db.collection("users").document(uid).collection("squadPlayers").document()
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "name" to t.name,
                        "position" to t.position,
                        "nation" to t.nation,
                        "club" to t.club,
                        "ovr" to t.ovr,
                        "pot" to t.pot,
                        "pac" to t.pac,
                        "sho" to t.sho,
                        "pas" to t.pas,
                        "dri" to t.dri,
                        "def" to t.def,
                        "phy" to t.phy,
                        "rarity" to t.rarity.name,
                        "marketValueEur" to t.marketValueEur,
                        "starter" to false,
                        "slotIndex" to -1,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun swapStarterPlayers(
        incomingPlayerId: String,
        targetSlotIndex: Int,
        outgoingPlayerId: String?
    ): Result<Unit> {
        var path = "users/unknown/squadPlayers"
        return try {
            val uid = requireUserId()
            require(incomingPlayerId.isNotBlank())
            require(targetSlotIndex in 0..10)
            path = "users/$uid/squadPlayers/$incomingPlayerId"
            val col = db.collection("users").document(uid).collection("squadPlayers")
            val batch = db.batch()
            if (!outgoingPlayerId.isNullOrBlank() && outgoingPlayerId != incomingPlayerId) {
                batch.update(
                    col.document(outgoingPlayerId),
                    mapOf(
                        "starter" to false,
                        "slotIndex" to -1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                col.document(incomingPlayerId),
                mapOf(
                    "starter" to true,
                    "slotIndex" to targetSlotIndex,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun quickSellSquadPlayer(playerId: String, coinsGain: Long): Result<Unit> {
        var path = "users/unknown/squadPlayers/$playerId"
        return try {
            val uid = requireUserId()
            require(playerId.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val playerRef = userRef.collection("squadPlayers").document(playerId)
            path = playerRef.path
            val batch = db.batch()
            batch.delete(playerRef)
            batch.update(
                userRef,
                mapOf(
                    "coins" to FieldValue.increment(coinsGain.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateCareerFields(fields: Map<String, Any>): Result<Unit> {
        var path = "users/unknown/careerState/main"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("careerState").document("main")
            path = ref.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun signManagerTransfer(
        player: PlayerTemplate,
        totalFeeEur: Long,
        negotiatedWageEur: Long
    ): Result<Unit> {
        var path = "users/unknown/managerPlayers"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val careerRef = userRef.collection("careerState").document("main")
            val newPlayerRef = userRef.collection("managerPlayers").document()
            path = newPlayerRef.path
            val batch = db.batch()
            batch.set(
                newPlayerRef,
                mapOf(
                    "userId" to uid,
                    "name" to player.name,
                    "age" to player.age,
                    "position" to player.position,
                    "nation" to player.nation,
                    "ovr" to player.ovr,
                    "pot" to player.pot,
                    "marketValueEur" to player.marketValueEur,
                    "wageEur" to negotiatedWageEur.coerceAtLeast(1_000L),
                    "youthGraduate" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                careerRef,
                mapOf(
                    "transferBudgetEur" to FieldValue.increment(-totalFeeEur.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun sellManagerPlayer(playerId: String, saleFeeEur: Long): Result<Unit> {
        var path = "users/unknown/managerPlayers/$playerId"
        return try {
            val uid = requireUserId()
            require(playerId.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val playerRef = userRef.collection("managerPlayers").document(playerId)
            val careerRef = userRef.collection("careerState").document("main")
            path = playerRef.path
            val batch = db.batch()
            batch.delete(playerRef)
            batch.update(
                careerRef,
                mapOf(
                    "transferBudgetEur" to FieldValue.increment(saleFeeEur.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun addYouthProspect(prospect: YouthProspect): Result<Unit> {
        var path = "users/unknown/youthProspects"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("youthProspects").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to prospect.name,
                    "age" to prospect.age,
                    "position" to prospect.position,
                    "nation" to prospect.nation,
                    "scoutRegion" to prospect.scoutRegion,
                    "ovr" to prospect.ovr,
                    "potMin" to prospect.potMin,
                    "potMax" to prospect.potMax,
                    "marketValueEur" to prospect.marketValueEur,
                    "promoted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun trainYouthProspect(prospect: YouthProspect): Result<Unit> {
        var path = "users/unknown/youthProspects/${prospect.id}"
        return try {
            val uid = requireUserId()
            require(prospect.id.isNotBlank())
            val ref = db.collection("users").document(uid).collection("youthProspects").document(prospect.id)
            path = ref.path
            val newOvr = (prospect.ovr + 2).coerceAtMost(85)
            val newPotMin = (prospect.potMin + 1).coerceAtMost(prospect.potMax)
            val newValue = prospect.marketValueEur + 450_000L
            ref.update(
                mapOf(
                    "ovr" to newOvr,
                    "potMin" to newPotMin,
                    "marketValueEur" to newValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun promoteYouthProspect(prospect: YouthProspect): Result<Unit> {
        var path = "users/unknown/youthProspects/${prospect.id}"
        return try {
            val uid = requireUserId()
            require(prospect.id.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val youthRef = userRef.collection("youthProspects").document(prospect.id)
            val seniorRef = userRef.collection("managerPlayers").document()
            path = youthRef.path
            val batch = db.batch()
            batch.update(
                youthRef,
                mapOf(
                    "promoted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                seniorRef,
                mapOf(
                    "userId" to uid,
                    "name" to prospect.name,
                    "age" to prospect.age.coerceAtLeast(16),
                    "position" to prospect.position,
                    "nation" to prospect.nation,
                    "ovr" to prospect.ovr,
                    "pot" to ((prospect.potMin + prospect.potMax) / 2),
                    "marketValueEur" to prospect.marketValueEur,
                    "wageEur" to 12_000L,
                    "youthGraduate" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun advanceEventStage(
        eventDef: LiveEventDef,
        currentProgress: EventProgress?
    ): Result<Unit> {
        var path = "users/unknown/eventProgress/${eventDef.key}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val eventRef = userRef.collection("eventProgress").document(eventDef.key)
            path = eventRef.path
            val currentStage = currentProgress?.stage ?: 0
            val nextStage = (currentStage + 1).coerceAtMost(eventDef.maxStages)
            val isNowCompleted = nextStage >= eventDef.maxStages
            val alreadyClaimed = currentProgress?.rewardClaimed == true

            val batch = db.batch()
            if (currentProgress == null) {
                batch.set(
                    eventRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to eventDef.key,
                        "stage" to nextStage,
                        "completed" to isNowCompleted,
                        "rewardClaimed" to isNowCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    eventRef,
                    mapOf(
                        "stage" to nextStage,
                        "completed" to isNowCompleted,
                        "rewardClaimed" to (alreadyClaimed || isNowCompleted),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (isNowCompleted && !alreadyClaimed) {
                batch.update(
                    userRef,
                    mapOf(
                        "coins" to FieldValue.increment(eventDef.coinsReward),
                        "gems" to FieldValue.increment(eventDef.gemsReward),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun trainSquadPlayerStats(
        player: SquadPlayer,
        focus: SquadTrainingFocus,
        club: ClubProfile
    ): Result<SquadPlayer> {
        var path = "users/unknown/squadPlayers/${player.id}"
        return try {
            val uid = requireUserId()
            require(player.id.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val playerRef = userRef.collection("squadPlayers").document(player.id)
            path = playerRef.path

            val deltas = when (focus) {
                SquadTrainingFocus.ATTACK -> intArrayOf(2, 2, 0, 1, 0, 0, 1)
                SquadTrainingFocus.TACTICAL -> intArrayOf(0, 0, 2, 0, 2, 1, 1)
                SquadTrainingFocus.EVOLUTION -> intArrayOf(2, 2, 2, 2, 2, 2, 2)
            }
            val newPac = (player.pac + deltas[0]).coerceIn(1, 99)
            val newSho = (player.sho + deltas[1]).coerceIn(1, 99)
            val newPas = (player.pas + deltas[2]).coerceIn(1, 99)
            val newDri = (player.dri + deltas[3]).coerceIn(1, 99)
            val newDef = (player.def + deltas[4]).coerceIn(1, 99)
            val newPhy = (player.phy + deltas[5]).coerceIn(1, 99)
            val newOvr = (player.ovr + deltas[6]).coerceIn(40, 99)
            val newValue = (player.marketValueEur + (deltas[6] * 3_500_000L)).coerceAtLeast(1_000_000L)

            val batch = db.batch()
            batch.update(
                playerRef,
                mapOf(
                    "ovr" to newOvr,
                    "pac" to newPac,
                    "sho" to newSho,
                    "pas" to newPas,
                    "dri" to newDri,
                    "def" to newDef,
                    "phy" to newPhy,
                    "marketValueEur" to newValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val newCoins = (club.coins - focus.coinsCost).coerceIn(0L, 999_000_000L)
            val newGems = (club.gems - focus.gemsCost).coerceIn(0L, 9_999_999L)
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(
                player.copy(
                    ovr = newOvr,
                    pac = newPac,
                    sho = newSho,
                    pas = newPas,
                    dri = newDri,
                    def = newDef,
                    phy = newPhy,
                    marketValueEur = newValue
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun trainManagerPlayer(player: ManagerPlayer, trainingCostEur: Long): Result<Unit> {
        var path = "users/unknown/managerPlayers/${player.id}"
        return try {
            val uid = requireUserId()
            require(player.id.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val playerRef = userRef.collection("managerPlayers").document(player.id)
            val careerRef = userRef.collection("careerState").document("main")
            path = playerRef.path

            val cap = maxOf(player.pot, 96).coerceAtMost(99)
            val newOvr = (player.ovr + 1).coerceAtMost(cap)
            val newValue = (player.marketValueEur * 1.07).toLong().coerceAtLeast(player.marketValueEur + 1_500_000L)

            val batch = db.batch()
            batch.update(
                playerRef,
                mapOf(
                    "ovr" to newOvr,
                    "marketValueEur" to newValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                careerRef,
                mapOf(
                    "transferBudgetEur" to FieldValue.increment(-trainingCostEur.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun retireManagerPlayer(
        player: ManagerPlayer,
        retiredYear: Int,
        legacyNote: String
    ): Result<Unit> {
        var path = "users/unknown/retiredPlayers"
        return try {
            val uid = requireUserId()
            require(player.id.isNotBlank())
            val userRef = db.collection("users").document(uid)
            val playerRef = userRef.collection("managerPlayers").document(player.id)
            val retiredRef = userRef.collection("retiredPlayers").document()
            path = retiredRef.path

            val safeAge = player.age.coerceIn(28, 50)
            val safeYear = retiredYear.coerceIn(2024, 2060)
            val safeNote = legacyNote.trim().take(78).ifEmpty { "أسطورة معتزل للنادي" }

            val batch = db.batch()
            batch.set(
                retiredRef,
                mapOf(
                    "userId" to uid,
                    "name" to player.name.take(50),
                    "position" to player.position,
                    "nation" to player.nation.take(40).ifEmpty { "دولي" },
                    "ageAtRetirement" to safeAge,
                    "finalOvr" to player.ovr.coerceIn(40, 99),
                    "retiredYear" to safeYear,
                    "legacyNote" to safeNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.delete(playerRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun ageManagerSquadAndRetire(
        managerSquad: List<ManagerPlayer>,
        newSeasonYear: Int
    ): Result<List<String>> {
        var path = "users/unknown/managerPlayers"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.collection("managerPlayers").path
            val safeYear = newSeasonYear.coerceIn(2024, 2060)
            val retiredNames = mutableListOf<String>()
            val batch = db.batch()

            managerSquad.forEach { mp ->
                if (mp.id.isBlank()) return@forEach
                val nextAge = (mp.age + 1).coerceAtMost(45)
                val shouldRetire = nextAge >= 36 || (nextAge >= 34 && mp.ovr <= 82)
                val mpRef = userRef.collection("managerPlayers").document(mp.id)

                if (shouldRetire) {
                    retiredNames.add(mp.name)
                    val retiredRef = userRef.collection("retiredPlayers").document()
                    batch.set(
                        retiredRef,
                        mapOf(
                            "userId" to uid,
                            "name" to mp.name.take(50),
                            "position" to mp.position,
                            "nation" to mp.nation.take(40).ifEmpty { "دولي" },
                            "ageAtRetirement" to nextAge.coerceIn(28, 50),
                            "finalOvr" to mp.ovr.coerceIn(40, 99),
                            "retiredYear" to safeYear,
                            "legacyNote" to "اعتزل مع الفريق بعمر $nextAge في $safeYear",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.delete(mpRef)
                } else {
                    val delta = when {
                        nextAge <= 21 && mp.ovr < mp.pot -> 2
                        nextAge <= 26 && mp.ovr < mp.pot -> 1
                        nextAge >= 32 -> -1
                        else -> 0
                    }
                    val nextOvr = (mp.ovr + delta).coerceIn(45, 99)
                    val nextValue = when {
                        delta > 0 -> (mp.marketValueEur * 1.12).toLong()
                        delta < 0 -> (mp.marketValueEur * 0.78).toLong().coerceAtLeast(1_000_000L)
                        else -> mp.marketValueEur
                    }
                    batch.update(
                        mpRef,
                        mapOf(
                            "age" to nextAge,
                            "ovr" to nextOvr,
                            "marketValueEur" to nextValue,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(retiredNames)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordRivalsMatchResult(
        won: Boolean,
        draw: Boolean,
        divProgress: EventProgress?,
        ptsProgress: EventProgress?
    ): Result<Boolean> {
        var path = "users/unknown/eventProgress/rivals_division"
        return try {
            val uid = requireUserId()
            val eventsCol = db.collection("users").document(uid).collection("eventProgress")
            val divRef = eventsCol.document("rivals_division")
            val ptsRef = eventsCol.document("rivals_points")
            path = divRef.path

            val curDiv = (divProgress?.stage ?: 1).coerceIn(1, 10)
            val curPts = (ptsProgress?.stage ?: 0).coerceIn(0, 20)
            val ptsDelta = when {
                won -> 3
                draw -> 1
                else -> 0
            }
            val divDef = FootballCatalog.rivalsDivisions.first { it.divisionLevel == curDiv }
            var nextPts = (curPts + ptsDelta).coerceAtMost(20)
            var nextDiv = curDiv
            var promoted = false
            if (won && nextPts >= divDef.targetPoints && curDiv < 10) {
                nextDiv = curDiv + 1
                promoted = true
            }
            val rewardReady = nextPts >= divDef.targetPoints

            val batch = db.batch()
            if (divProgress == null) {
                batch.set(
                    divRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to "rivals_division",
                        "stage" to nextDiv,
                        "completed" to (nextDiv == 10),
                        "rewardClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    divRef,
                    mapOf(
                        "stage" to nextDiv,
                        "completed" to (nextDiv == 10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (ptsProgress == null) {
                batch.set(
                    ptsRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to "rivals_points",
                        "stage" to nextPts,
                        "completed" to rewardReady,
                        "rewardClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    ptsRef,
                    mapOf(
                        "stage" to nextPts,
                        "completed" to rewardReady,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(promoted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimRivalsWeeklyReward(
        divDef: RivalsDivisionDef,
        club: ClubProfile,
        ptsProgress: EventProgress?
    ): Result<Unit> {
        var path = "users/unknown/eventProgress/rivals_points"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val ptsRef = userRef.collection("eventProgress").document("rivals_points")
            path = ptsRef.path

            val newCoins = (club.coins + divDef.weeklyCoinsReward).coerceAtMost(999_000_000L)
            val newGems = (club.gems + divDef.weeklyGemsReward).coerceAtMost(9_999_999L)
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (ptsProgress == null) {
                batch.set(
                    ptsRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to "rivals_points",
                        "stage" to 0,
                        "completed" to false,
                        "rewardClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    ptsRef,
                    mapOf(
                        "stage" to 0,
                        "completed" to false,
                        "rewardClaimed" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordChampionsMatchResult(
        won: Boolean,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit> {
        var path = "users/unknown/eventProgress/fut_champions"
        return try {
            val uid = requireUserId()
            val eventsCol = db.collection("users").document(uid).collection("eventProgress")
            val winsRef = eventsCol.document("fut_champions")
            val playedRef = eventsCol.document("fut_champions_played")
            path = winsRef.path

            val curWins = (winsProg?.stage ?: 0).coerceIn(0, 15)
            val curPlayed = (playedProg?.stage ?: 0).coerceIn(0, 15)
            val nextPlayed = (curPlayed + 1).coerceAtMost(15)
            val nextWins = (curWins + if (won) 1 else 0).coerceAtMost(15)
            val done = nextPlayed >= 15

            val batch = db.batch()
            if (winsProg == null) {
                batch.set(
                    winsRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to "fut_champions",
                        "stage" to nextWins,
                        "completed" to done,
                        "rewardClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    winsRef,
                    mapOf(
                        "stage" to nextWins,
                        "completed" to done,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (playedProg == null) {
                batch.set(
                    playedRef,
                    mapOf(
                        "userId" to uid,
                        "eventKey" to "fut_champions_played",
                        "stage" to nextPlayed,
                        "completed" to done,
                        "rewardClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    playedRef,
                    mapOf(
                        "stage" to nextPlayed,
                        "completed" to done,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun claimChampionsReward(
        rankDef: FutChampionsRankDef,
        club: ClubProfile,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit> {
        var path = "users/unknown/eventProgress/fut_champions"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val winsRef = userRef.collection("eventProgress").document("fut_champions")
            val playedRef = userRef.collection("eventProgress").document("fut_champions_played")
            path = winsRef.path

            val newCoins = (club.coins + rankDef.coinsReward).coerceAtMost(999_000_000L)
            val newGems = (club.gems + rankDef.gemsReward).coerceAtMost(9_999_999L)
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "gems" to newGems,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (winsProg != null) {
                batch.update(
                    winsRef,
                    mapOf(
                        "stage" to 0,
                        "completed" to false,
                        "rewardClaimed" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (playedProg != null) {
                batch.update(
                    playedRef,
                    mapOf(
                        "stage" to 0,
                        "completed" to false,
                        "rewardClaimed" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
