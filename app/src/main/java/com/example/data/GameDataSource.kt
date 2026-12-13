package com.example.data

import kotlinx.coroutines.flow.Flow

interface GameDataSource {
    fun observeClubProfile(userId: String): Flow<ClubProfile?>
    fun observeSquadPlayers(userId: String): Flow<List<SquadPlayer>>
    fun observeCareerState(userId: String): Flow<CareerState?>
    fun observeManagerPlayers(userId: String): Flow<List<ManagerPlayer>>
    fun observeYouthProspects(userId: String): Flow<List<YouthProspect>>
    fun observeEventProgress(userId: String): Flow<List<EventProgress>>
    fun observeRetiredPlayers(userId: String): Flow<List<RetiredPlayer>>

    suspend fun ensureUserInitialized(displayName: String?): Result<Unit>

    suspend fun updateClubCurrenciesAndFormation(
        coins: Long? = null,
        gems: Long? = null,
        formation: String? = null,
        clubName: String? = null,
        matchesDelta: Int = 0,
        winsDelta: Int = 0
    ): Result<Unit>

    suspend fun addSquadPlayers(players: List<PlayerTemplate>): Result<Unit>

    suspend fun swapStarterPlayers(
        incomingPlayerId: String,
        targetSlotIndex: Int,
        outgoingPlayerId: String?
    ): Result<Unit>

    suspend fun quickSellSquadPlayer(playerId: String, coinsGain: Long): Result<Unit>

    suspend fun updateCareerFields(fields: Map<String, Any>): Result<Unit>

    suspend fun signManagerTransfer(
        player: PlayerTemplate,
        totalFeeEur: Long,
        negotiatedWageEur: Long = player.wageEur
    ): Result<Unit>

    suspend fun sellManagerPlayer(playerId: String, saleFeeEur: Long): Result<Unit>

    suspend fun addYouthProspect(prospect: YouthProspect): Result<Unit>

    suspend fun trainYouthProspect(prospect: YouthProspect): Result<Unit>

    suspend fun promoteYouthProspect(prospect: YouthProspect): Result<Unit>

    suspend fun advanceEventStage(
        eventDef: LiveEventDef,
        currentProgress: EventProgress?
    ): Result<Unit>

    suspend fun trainSquadPlayerStats(
        player: SquadPlayer,
        focus: SquadTrainingFocus,
        club: ClubProfile
    ): Result<SquadPlayer>

    suspend fun trainManagerPlayer(player: ManagerPlayer, trainingCostEur: Long): Result<Unit>

    suspend fun retireManagerPlayer(
        player: ManagerPlayer,
        retiredYear: Int,
        legacyNote: String
    ): Result<Unit>

    suspend fun ageManagerSquadAndRetire(
        managerSquad: List<ManagerPlayer>,
        newSeasonYear: Int
    ): Result<List<String>>

    suspend fun recordRivalsMatchResult(
        won: Boolean,
        draw: Boolean,
        divProgress: EventProgress?,
        ptsProgress: EventProgress?
    ): Result<Boolean>

    suspend fun claimRivalsWeeklyReward(
        divDef: RivalsDivisionDef,
        club: ClubProfile,
        ptsProgress: EventProgress?
    ): Result<Unit>

    suspend fun recordChampionsMatchResult(
        won: Boolean,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit>

    suspend fun claimChampionsReward(
        rankDef: FutChampionsRankDef,
        club: ClubProfile,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit>
}
