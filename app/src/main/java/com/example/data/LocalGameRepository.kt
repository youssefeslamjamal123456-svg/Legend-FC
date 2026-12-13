package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LocalGameRepository(context: Context) : GameDataSource {

    private val prefs = context.applicationContext.getSharedPreferences("legend_fc_local_save", Context.MODE_PRIVATE)
    private val mutex = Mutex()

    private val clubFlow = MutableStateFlow<ClubProfile?>(null)
    private val squadFlow = MutableStateFlow<List<SquadPlayer>>(emptyList())
    private val careerFlow = MutableStateFlow<CareerState?>(null)
    private val managerFlow = MutableStateFlow<List<ManagerPlayer>>(emptyList())
    private val youthFlow = MutableStateFlow<List<YouthProspect>>(emptyList())
    private val eventsFlow = MutableStateFlow<List<EventProgress>>(emptyList())
    private val retiredFlow = MutableStateFlow<List<RetiredPlayer>>(emptyList())

    init {
        loadFromPrefs()
    }

    override fun observeClubProfile(userId: String): Flow<ClubProfile?> = clubFlow.asStateFlow()
    override fun observeSquadPlayers(userId: String): Flow<List<SquadPlayer>> = squadFlow.asStateFlow()
    override fun observeCareerState(userId: String): Flow<CareerState?> = careerFlow.asStateFlow()
    override fun observeManagerPlayers(userId: String): Flow<List<ManagerPlayer>> = managerFlow.asStateFlow()
    override fun observeYouthProspects(userId: String): Flow<List<YouthProspect>> = youthFlow.asStateFlow()
    override fun observeEventProgress(userId: String): Flow<List<EventProgress>> = eventsFlow.asStateFlow()
    override fun observeRetiredPlayers(userId: String): Flow<List<RetiredPlayer>> = retiredFlow.asStateFlow()

    override suspend fun ensureUserInitialized(displayName: String?): Result<Unit> = mutex.withLock {
        val uid = "local_manager"
        val cleanManager = (displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "المدرب").take(40)
        if (clubFlow.value == null) {
            clubFlow.value = ClubProfile(
                id = uid,
                userId = uid,
                clubName = "ريال مدريد",
                managerName = cleanManager,
                coins = 250_000_000L,
                gems = 1_500L,
                formation = "4-3-3",
                clubMatchesPlayed = 0,
                clubWins = 0
            )
        } else {
            val c = clubFlow.value!!
            if (c.coins < 2_000_000L) {
                clubFlow.value = c.copy(coins = 250_000_000L)
            }
        }

        if (squadFlow.value.isEmpty()) {
            squadFlow.value = FootballCatalog.starterSquadTemplates.mapIndexed { index, t ->
                val isStarter = index < 11
                SquadPlayer(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    name = t.name,
                    position = t.position,
                    nation = t.nation,
                    club = t.club,
                    ovr = t.ovr,
                    pot = t.pot,
                    pac = t.pac,
                    sho = t.sho,
                    pas = t.pas,
                    dri = t.dri,
                    def = t.def,
                    phy = t.phy,
                    rarity = t.rarity.name,
                    marketValueEur = t.marketValueEur,
                    starter = isStarter,
                    slotIndex = if (isStarter) index else -1
                )
            }
        }

        if (careerFlow.value == null) {
            careerFlow.value = CareerState(
                id = "main",
                userId = uid,
                playerName = cleanManager,
                playerPosition = "ST",
                playerNumber = 10,
                playerClub = "ريال مدريد",
                playerOvr = 74,
                playerMarketValueEur = 8_500_000L,
                maverickPoints = 120,
                virtuosoPoints = 100,
                heartbeatPoints = 110,
                managedClub = "ريال مدريد",
                transferBudgetEur = 85_000_000L,
                wageBudgetEur = 1_200_000L,
                currentMonth = 7,
                seasonYear = 2026
            )
        }

        if (managerFlow.value.isEmpty()) {
            managerFlow.value = FootballCatalog.initialManagerSquad(uid).map {
                it.copy(id = UUID.randomUUID().toString())
            }
        }

        if (youthFlow.value.isEmpty()) {
            youthFlow.value = listOf("مصر وشمال أفريقيا", "البرازيل", "إسبانيا").map { region ->
                FootballCatalog.generateYouthProspect(uid, region).copy(id = UUID.randomUUID().toString())
            }
        }

        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun updateClubCurrenciesAndFormation(
        coins: Long?,
        gems: Long?,
        formation: String?,
        clubName: String?,
        matchesDelta: Int,
        winsDelta: Int
    ): Result<Unit> = mutex.withLock {
        val current = clubFlow.value ?: return Result.failure(IllegalStateException("Club not initialized"))
        clubFlow.value = current.copy(
            coins = coins?.coerceIn(0L, 999_000_000L) ?: current.coins,
            gems = gems?.coerceIn(0L, 9_999_999L) ?: current.gems,
            formation = formation ?: current.formation,
            clubName = clubName?.trim()?.take(40)?.ifEmpty { "Legend FC" } ?: current.clubName,
            clubMatchesPlayed = (current.clubMatchesPlayed + matchesDelta).coerceAtLeast(0),
            clubWins = (current.clubWins + winsDelta).coerceAtLeast(0)
        )
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun addSquadPlayers(players: List<PlayerTemplate>): Result<Unit> = mutex.withLock {
        val uid = "local_manager"
        val additions = players.map { t ->
            SquadPlayer(
                id = UUID.randomUUID().toString(),
                userId = uid,
                name = t.name,
                position = t.position,
                nation = t.nation,
                club = t.club,
                ovr = t.ovr,
                pot = t.pot,
                pac = t.pac,
                sho = t.sho,
                pas = t.pas,
                dri = t.dri,
                def = t.def,
                phy = t.phy,
                rarity = t.rarity.name,
                marketValueEur = t.marketValueEur,
                starter = false,
                slotIndex = -1
            )
        }
        squadFlow.value = squadFlow.value + additions
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun swapStarterPlayers(
        incomingPlayerId: String,
        targetSlotIndex: Int,
        outgoingPlayerId: String?
    ): Result<Unit> = mutex.withLock {
        require(incomingPlayerId.isNotBlank())
        require(targetSlotIndex in 0..10)
        squadFlow.value = squadFlow.value.map { p ->
            when {
                p.id == incomingPlayerId -> p.copy(starter = true, slotIndex = targetSlotIndex)
                outgoingPlayerId != null && p.id == outgoingPlayerId -> p.copy(starter = false, slotIndex = -1)
                else -> p
            }
        }
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun quickSellSquadPlayer(playerId: String, coinsGain: Long): Result<Unit> = mutex.withLock {
        val currentClub = clubFlow.value ?: return Result.failure(IllegalStateException("Club not initialized"))
        squadFlow.value = squadFlow.value.filterNot { it.id == playerId }
        clubFlow.value = currentClub.copy(
            coins = (currentClub.coins + coinsGain.coerceAtLeast(0L)).coerceAtMost(999_000_000L)
        )
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun updateCareerFields(fields: Map<String, Any>): Result<Unit> = mutex.withLock {
        val c = careerFlow.value ?: return Result.failure(IllegalStateException("Career not initialized"))
        careerFlow.value = c.copy(
            playerName = (fields["playerName"] as? String) ?: c.playerName,
            playerPosition = (fields["playerPosition"] as? String) ?: c.playerPosition,
            playerNumber = (fields["playerNumber"] as? Number)?.toInt() ?: c.playerNumber,
            playerClub = (fields["playerClub"] as? String) ?: c.playerClub,
            playerOvr = (fields["playerOvr"] as? Number)?.toInt() ?: c.playerOvr,
            playerMarketValueEur = (fields["playerMarketValueEur"] as? Number)?.toLong() ?: c.playerMarketValueEur,
            maverickPoints = (fields["maverickPoints"] as? Number)?.toInt() ?: c.maverickPoints,
            virtuosoPoints = (fields["virtuosoPoints"] as? Number)?.toInt() ?: c.virtuosoPoints,
            heartbeatPoints = (fields["heartbeatPoints"] as? Number)?.toInt() ?: c.heartbeatPoints,
            playerMatches = (fields["playerMatches"] as? Number)?.toInt() ?: c.playerMatches,
            playerGoals = (fields["playerGoals"] as? Number)?.toInt() ?: c.playerGoals,
            playerAssists = (fields["playerAssists"] as? Number)?.toInt() ?: c.playerAssists,
            managedClub = (fields["managedClub"] as? String) ?: c.managedClub,
            transferBudgetEur = (fields["transferBudgetEur"] as? Number)?.toLong() ?: c.transferBudgetEur,
            wageBudgetEur = (fields["wageBudgetEur"] as? Number)?.toLong() ?: c.wageBudgetEur,
            currentMonth = (fields["currentMonth"] as? Number)?.toInt() ?: c.currentMonth,
            seasonYear = (fields["seasonYear"] as? Number)?.toInt() ?: c.seasonYear,
            leagueWins = (fields["leagueWins"] as? Number)?.toInt() ?: c.leagueWins,
            leagueDraws = (fields["leagueDraws"] as? Number)?.toInt() ?: c.leagueDraws,
            leagueLosses = (fields["leagueLosses"] as? Number)?.toInt() ?: c.leagueLosses,
            goalsFor = (fields["goalsFor"] as? Number)?.toInt() ?: c.goalsFor,
            goalsAgainst = (fields["goalsAgainst"] as? Number)?.toInt() ?: c.goalsAgainst,
            leaguePoints = (fields["leaguePoints"] as? Number)?.toInt() ?: c.leaguePoints
        )
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun signManagerTransfer(
        player: PlayerTemplate,
        totalFeeEur: Long,
        negotiatedWageEur: Long
    ): Result<Unit> = mutex.withLock {
        val c = careerFlow.value ?: return Result.failure(IllegalStateException("Career not initialized"))
        val newPlayer = ManagerPlayer(
            id = UUID.randomUUID().toString(),
            userId = "local_manager",
            name = player.name,
            age = player.age,
            position = player.position,
            nation = player.nation,
            ovr = player.ovr,
            pot = player.pot,
            marketValueEur = player.marketValueEur,
            wageEur = negotiatedWageEur.coerceAtLeast(1_000L),
            youthGraduate = false
        )
        managerFlow.value = managerFlow.value + newPlayer
        careerFlow.value = c.copy(transferBudgetEur = (c.transferBudgetEur - totalFeeEur.coerceAtLeast(0L)).coerceAtLeast(0L))
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun sellManagerPlayer(playerId: String, saleFeeEur: Long): Result<Unit> = mutex.withLock {
        val c = careerFlow.value ?: return Result.failure(IllegalStateException("Career not initialized"))
        managerFlow.value = managerFlow.value.filterNot { it.id == playerId }
        careerFlow.value = c.copy(transferBudgetEur = c.transferBudgetEur + saleFeeEur.coerceAtLeast(0L))
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun addYouthProspect(prospect: YouthProspect): Result<Unit> = mutex.withLock {
        youthFlow.value = youthFlow.value + prospect.copy(
            id = prospect.id.ifBlank { UUID.randomUUID().toString() },
            userId = "local_manager"
        )
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun trainYouthProspect(prospect: YouthProspect): Result<Unit> = mutex.withLock {
        val newOvr = (prospect.ovr + 2).coerceAtMost(85)
        val newPotMin = (prospect.potMin + 1).coerceAtMost(prospect.potMax)
        val newValue = prospect.marketValueEur + 450_000L
        youthFlow.value = youthFlow.value.map {
            if (it.id == prospect.id) it.copy(ovr = newOvr, potMin = newPotMin, marketValueEur = newValue) else it
        }
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun promoteYouthProspect(prospect: YouthProspect): Result<Unit> = mutex.withLock {
        youthFlow.value = youthFlow.value.map {
            if (it.id == prospect.id) it.copy(promoted = true) else it
        }
        val senior = ManagerPlayer(
            id = UUID.randomUUID().toString(),
            userId = "local_manager",
            name = prospect.name,
            age = prospect.age.coerceAtLeast(16),
            position = prospect.position,
            nation = prospect.nation,
            ovr = prospect.ovr,
            pot = (prospect.potMin + prospect.potMax) / 2,
            marketValueEur = prospect.marketValueEur,
            wageEur = 12_000L,
            youthGraduate = true
        )
        managerFlow.value = managerFlow.value + senior
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun advanceEventStage(
        eventDef: LiveEventDef,
        currentProgress: EventProgress?
    ): Result<Unit> = mutex.withLock {
        val currentClub = clubFlow.value ?: return Result.failure(IllegalStateException("Club not initialized"))
        val currentStage = currentProgress?.stage ?: 0
        val nextStage = (currentStage + 1).coerceAtMost(eventDef.maxStages)
        val isNowCompleted = nextStage >= eventDef.maxStages
        val alreadyClaimed = currentProgress?.rewardClaimed == true

        val updated = EventProgress(
            id = eventDef.key,
            userId = "local_manager",
            eventKey = eventDef.key,
            stage = nextStage,
            completed = isNowCompleted,
            rewardClaimed = alreadyClaimed || isNowCompleted
        )
        eventsFlow.value = eventsFlow.value.filterNot { it.eventKey == eventDef.key } + updated

        if (isNowCompleted && !alreadyClaimed) {
            clubFlow.value = currentClub.copy(
                coins = (currentClub.coins + eventDef.coinsReward).coerceAtMost(999_000_000L),
                gems = (currentClub.gems + eventDef.gemsReward).coerceAtMost(9_999_999L)
            )
        }
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun trainSquadPlayerStats(
        player: SquadPlayer,
        focus: SquadTrainingFocus,
        club: ClubProfile
    ): Result<SquadPlayer> = mutex.withLock {
        val currentClub = clubFlow.value ?: club
        val deltas = when (focus) {
            SquadTrainingFocus.ATTACK -> intArrayOf(2, 2, 0, 1, 0, 0, 1)
            SquadTrainingFocus.TACTICAL -> intArrayOf(0, 0, 2, 0, 2, 1, 1)
            SquadTrainingFocus.EVOLUTION -> intArrayOf(2, 2, 2, 2, 2, 2, 2)
        }
        val updatedPlayer = player.copy(
            pac = (player.pac + deltas[0]).coerceIn(1, 99),
            sho = (player.sho + deltas[1]).coerceIn(1, 99),
            pas = (player.pas + deltas[2]).coerceIn(1, 99),
            dri = (player.dri + deltas[3]).coerceIn(1, 99),
            def = (player.def + deltas[4]).coerceIn(1, 99),
            phy = (player.phy + deltas[5]).coerceIn(1, 99),
            ovr = (player.ovr + deltas[6]).coerceIn(40, 99),
            marketValueEur = (player.marketValueEur + (deltas[6] * 3_500_000L)).coerceAtLeast(1_000_000L)
        )
        squadFlow.value = squadFlow.value.map { if (it.id == player.id) updatedPlayer else it }
        clubFlow.value = currentClub.copy(
            coins = (currentClub.coins - focus.coinsCost).coerceIn(0L, 999_000_000L),
            gems = (currentClub.gems - focus.gemsCost).coerceIn(0L, 9_999_999L)
        )
        saveToPrefs()
        Result.success(updatedPlayer)
    }

    override suspend fun trainManagerPlayer(player: ManagerPlayer, trainingCostEur: Long): Result<Unit> = mutex.withLock {
        val c = careerFlow.value ?: return Result.failure(IllegalStateException("Career not initialized"))
        val cap = maxOf(player.pot, 96).coerceAtMost(99)
        val newOvr = (player.ovr + 1).coerceAtMost(cap)
        val newValue = (player.marketValueEur * 1.07).toLong().coerceAtLeast(player.marketValueEur + 1_500_000L)
        managerFlow.value = managerFlow.value.map {
            if (it.id == player.id) it.copy(ovr = newOvr, marketValueEur = newValue) else it
        }
        careerFlow.value = c.copy(transferBudgetEur = (c.transferBudgetEur - trainingCostEur.coerceAtLeast(0L)).coerceAtLeast(0L))
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun retireManagerPlayer(
        player: ManagerPlayer,
        retiredYear: Int,
        legacyNote: String
    ): Result<Unit> = mutex.withLock {
        val retired = RetiredPlayer(
            id = UUID.randomUUID().toString(),
            userId = "local_manager",
            name = player.name.take(50),
            position = player.position,
            nation = player.nation.take(40).ifEmpty { "دولي" },
            ageAtRetirement = player.age.coerceIn(28, 50),
            finalOvr = player.ovr.coerceIn(40, 99),
            retiredYear = retiredYear.coerceIn(2024, 2060),
            legacyNote = legacyNote.trim().take(78).ifEmpty { "أسطورة معتزل للنادي" }
        )
        managerFlow.value = managerFlow.value.filterNot { it.id == player.id }
        retiredFlow.value = retiredFlow.value + retired
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun ageManagerSquadAndRetire(
        managerSquad: List<ManagerPlayer>,
        newSeasonYear: Int
    ): Result<List<String>> = mutex.withLock {
        val safeYear = newSeasonYear.coerceIn(2024, 2060)
        val retiredNames = mutableListOf<String>()
        val remaining = mutableListOf<ManagerPlayer>()
        val newlyRetired = mutableListOf<RetiredPlayer>()

        managerFlow.value.forEach { mp ->
            val nextAge = (mp.age + 1).coerceAtMost(45)
            val shouldRetire = nextAge >= 36 || (nextAge >= 34 && mp.ovr <= 82)
            if (shouldRetire) {
                retiredNames.add(mp.name)
                newlyRetired.add(
                    RetiredPlayer(
                        id = UUID.randomUUID().toString(),
                        userId = "local_manager",
                        name = mp.name.take(50),
                        position = mp.position,
                        nation = mp.nation.take(40).ifEmpty { "دولي" },
                        ageAtRetirement = nextAge.coerceIn(28, 50),
                        finalOvr = mp.ovr.coerceIn(40, 99),
                        retiredYear = safeYear,
                        legacyNote = "اعتزل مع الفريق بعمر $nextAge في $safeYear"
                    )
                )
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
                remaining.add(mp.copy(age = nextAge, ovr = nextOvr, marketValueEur = nextValue))
            }
        }

        managerFlow.value = remaining
        retiredFlow.value = retiredFlow.value + newlyRetired
        saveToPrefs()
        Result.success(retiredNames)
    }

    override suspend fun recordRivalsMatchResult(
        won: Boolean,
        draw: Boolean,
        divProgress: EventProgress?,
        ptsProgress: EventProgress?
    ): Result<Boolean> = mutex.withLock {
        val curDiv = (divProgress?.stage ?: 1).coerceIn(1, 10)
        val curPts = (ptsProgress?.stage ?: 0).coerceIn(0, 20)
        val ptsDelta = when {
            won -> 3
            draw -> 1
            else -> 0
        }
        val divDef = FootballCatalog.rivalsDivisions.first { it.divisionLevel == curDiv }
        val nextPts = (curPts + ptsDelta).coerceAtMost(20)
        var nextDiv = curDiv
        var promoted = false
        if (won && nextPts >= divDef.targetPoints && curDiv < 10) {
            nextDiv = curDiv + 1
            promoted = true
        }
        val rewardReady = nextPts >= divDef.targetPoints

        val newDiv = EventProgress(
            id = "rivals_division",
            userId = "local_manager",
            eventKey = "rivals_division",
            stage = nextDiv,
            completed = nextDiv == 10,
            rewardClaimed = false
        )
        val newPts = EventProgress(
            id = "rivals_points",
            userId = "local_manager",
            eventKey = "rivals_points",
            stage = nextPts,
            completed = rewardReady,
            rewardClaimed = false
        )
        eventsFlow.value = eventsFlow.value
            .filterNot { it.eventKey == "rivals_division" || it.eventKey == "rivals_points" } + newDiv + newPts
        saveToPrefs()
        Result.success(promoted)
    }

    override suspend fun claimRivalsWeeklyReward(
        divDef: RivalsDivisionDef,
        club: ClubProfile,
        ptsProgress: EventProgress?
    ): Result<Unit> = mutex.withLock {
        val currentClub = clubFlow.value ?: club
        clubFlow.value = currentClub.copy(
            coins = (currentClub.coins + divDef.weeklyCoinsReward).coerceAtMost(999_000_000L),
            gems = (currentClub.gems + divDef.weeklyGemsReward).coerceAtMost(9_999_999L)
        )
        val resetPts = EventProgress(
            id = "rivals_points",
            userId = "local_manager",
            eventKey = "rivals_points",
            stage = 0,
            completed = false,
            rewardClaimed = false
        )
        eventsFlow.value = eventsFlow.value.filterNot { it.eventKey == "rivals_points" } + resetPts
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun recordChampionsMatchResult(
        won: Boolean,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit> = mutex.withLock {
        val curWins = (winsProg?.stage ?: 0).coerceIn(0, 15)
        val curPlayed = (playedProg?.stage ?: 0).coerceIn(0, 15)
        val nextPlayed = (curPlayed + 1).coerceAtMost(15)
        val nextWins = (curWins + if (won) 1 else 0).coerceAtMost(15)
        val done = nextPlayed >= 15

        val newWins = EventProgress(
            id = "fut_champions",
            userId = "local_manager",
            eventKey = "fut_champions",
            stage = nextWins,
            completed = done,
            rewardClaimed = false
        )
        val newPlayed = EventProgress(
            id = "fut_champions_played",
            userId = "local_manager",
            eventKey = "fut_champions_played",
            stage = nextPlayed,
            completed = done,
            rewardClaimed = false
        )
        eventsFlow.value = eventsFlow.value
            .filterNot { it.eventKey == "fut_champions" || it.eventKey == "fut_champions_played" } + newWins + newPlayed
        saveToPrefs()
        Result.success(Unit)
    }

    override suspend fun claimChampionsReward(
        rankDef: FutChampionsRankDef,
        club: ClubProfile,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ): Result<Unit> = mutex.withLock {
        val currentClub = clubFlow.value ?: club
        clubFlow.value = currentClub.copy(
            coins = (currentClub.coins + rankDef.coinsReward).coerceAtMost(999_000_000L),
            gems = (currentClub.gems + rankDef.gemsReward).coerceAtMost(9_999_999L)
        )
        val resetWins = EventProgress(
            id = "fut_champions",
            userId = "local_manager",
            eventKey = "fut_champions",
            stage = 0,
            completed = false,
            rewardClaimed = false
        )
        val resetPlayed = EventProgress(
            id = "fut_champions_played",
            userId = "local_manager",
            eventKey = "fut_champions_played",
            stage = 0,
            completed = false,
            rewardClaimed = false
        )
        eventsFlow.value = eventsFlow.value
            .filterNot { it.eventKey == "fut_champions" || it.eventKey == "fut_champions_played" } + resetWins + resetPlayed
        saveToPrefs()
        Result.success(Unit)
    }

    private fun saveToPrefs() {
        val root = JSONObject()
        clubFlow.value?.let { c ->
            root.put("club", JSONObject().apply {
                put("id", c.id)
                put("userId", c.userId)
                put("clubName", c.clubName)
                put("managerName", c.managerName)
                put("coins", c.coins)
                put("gems", c.gems)
                put("formation", c.formation)
                put("clubMatchesPlayed", c.clubMatchesPlayed)
                put("clubWins", c.clubWins)
            })
        }
        root.put("squad", JSONArray().apply {
            squadFlow.value.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("userId", p.userId)
                    put("name", p.name)
                    put("position", p.position)
                    put("nation", p.nation)
                    put("club", p.club)
                    put("ovr", p.ovr)
                    put("pot", p.pot)
                    put("pac", p.pac)
                    put("sho", p.sho)
                    put("pas", p.pas)
                    put("dri", p.dri)
                    put("def", p.def)
                    put("phy", p.phy)
                    put("rarity", p.rarity)
                    put("marketValueEur", p.marketValueEur)
                    put("starter", p.starter)
                    put("slotIndex", p.slotIndex)
                })
            }
        })
        careerFlow.value?.let { c ->
            root.put("career", JSONObject().apply {
                put("id", c.id)
                put("userId", c.userId)
                put("playerName", c.playerName)
                put("playerPosition", c.playerPosition)
                put("playerNumber", c.playerNumber)
                put("playerClub", c.playerClub)
                put("playerOvr", c.playerOvr)
                put("playerMarketValueEur", c.playerMarketValueEur)
                put("maverickPoints", c.maverickPoints)
                put("virtuosoPoints", c.virtuosoPoints)
                put("heartbeatPoints", c.heartbeatPoints)
                put("playerMatches", c.playerMatches)
                put("playerGoals", c.playerGoals)
                put("playerAssists", c.playerAssists)
                put("managedClub", c.managedClub)
                put("transferBudgetEur", c.transferBudgetEur)
                put("wageBudgetEur", c.wageBudgetEur)
                put("currentMonth", c.currentMonth)
                put("seasonYear", c.seasonYear)
                put("leagueWins", c.leagueWins)
                put("leagueDraws", c.leagueDraws)
                put("leagueLosses", c.leagueLosses)
                put("goalsFor", c.goalsFor)
                put("goalsAgainst", c.goalsAgainst)
                put("leaguePoints", c.leaguePoints)
            })
        }
        root.put("manager", JSONArray().apply {
            managerFlow.value.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("userId", m.userId)
                    put("name", m.name)
                    put("age", m.age)
                    put("position", m.position)
                    put("nation", m.nation)
                    put("ovr", m.ovr)
                    put("pot", m.pot)
                    put("marketValueEur", m.marketValueEur)
                    put("wageEur", m.wageEur)
                    put("youthGraduate", m.youthGraduate)
                })
            }
        })
        root.put("youth", JSONArray().apply {
            youthFlow.value.forEach { y ->
                put(JSONObject().apply {
                    put("id", y.id)
                    put("userId", y.userId)
                    put("name", y.name)
                    put("age", y.age)
                    put("position", y.position)
                    put("nation", y.nation)
                    put("scoutRegion", y.scoutRegion)
                    put("ovr", y.ovr)
                    put("potMin", y.potMin)
                    put("potMax", y.potMax)
                    put("marketValueEur", y.marketValueEur)
                    put("promoted", y.promoted)
                })
            }
        })
        root.put("events", JSONArray().apply {
            eventsFlow.value.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("userId", e.userId)
                    put("eventKey", e.eventKey)
                    put("stage", e.stage)
                    put("completed", e.completed)
                    put("rewardClaimed", e.rewardClaimed)
                })
            }
        })
        root.put("retired", JSONArray().apply {
            retiredFlow.value.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("userId", r.userId)
                    put("name", r.name)
                    put("position", r.position)
                    put("nation", r.nation)
                    put("ageAtRetirement", r.ageAtRetirement)
                    put("finalOvr", r.finalOvr)
                    put("retiredYear", r.retiredYear)
                    put("legacyNote", r.legacyNote)
                })
            }
        })
        prefs.edit().putString("state_json", root.toString()).apply()
    }

    private fun loadFromPrefs() {
        val raw = prefs.getString("state_json", null) ?: return
        try {
            val root = JSONObject(raw)
            root.optJSONObject("club")?.let { o ->
                clubFlow.value = ClubProfile(
                    id = o.optString("id", "local_manager"),
                    userId = o.optString("userId", "local_manager"),
                    clubName = o.optString("clubName", "ريال مدريد"),
                    managerName = o.optString("managerName", "المدرب"),
                    coins = o.optLong("coins", 250_000_000L),
                    gems = o.optLong("gems", 1_500L),
                    formation = o.optString("formation", "4-3-3"),
                    clubMatchesPlayed = o.optInt("clubMatchesPlayed", 0),
                    clubWins = o.optInt("clubWins", 0)
                )
            }
            root.optJSONArray("squad")?.let { arr ->
                val list = mutableListOf<SquadPlayer>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        SquadPlayer(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            name = o.optString("name"),
                            position = o.optString("position"),
                            nation = o.optString("nation"),
                            club = o.optString("club"),
                            ovr = o.optInt("ovr"),
                            pot = o.optInt("pot"),
                            pac = o.optInt("pac"),
                            sho = o.optInt("sho"),
                            pas = o.optInt("pas"),
                            dri = o.optInt("dri"),
                            def = o.optInt("def"),
                            phy = o.optInt("phy"),
                            rarity = o.optString("rarity"),
                            marketValueEur = o.optLong("marketValueEur"),
                            starter = o.optBoolean("starter"),
                            slotIndex = o.optInt("slotIndex", -1)
                        )
                    )
                }
                squadFlow.value = list
            }
            root.optJSONObject("career")?.let { o ->
                careerFlow.value = CareerState(
                    id = o.optString("id", "main"),
                    userId = o.optString("userId", "local_manager"),
                    playerName = o.optString("playerName", "يوسف النجم"),
                    playerPosition = o.optString("playerPosition", "ST"),
                    playerNumber = o.optInt("playerNumber", 10),
                    playerClub = o.optString("playerClub", "ريال مدريد"),
                    playerOvr = o.optInt("playerOvr", 74),
                    playerMarketValueEur = o.optLong("playerMarketValueEur", 8_500_000L),
                    maverickPoints = o.optInt("maverickPoints", 120),
                    virtuosoPoints = o.optInt("virtuosoPoints", 100),
                    heartbeatPoints = o.optInt("heartbeatPoints", 110),
                    playerMatches = o.optInt("playerMatches", 0),
                    playerGoals = o.optInt("playerGoals", 0),
                    playerAssists = o.optInt("playerAssists", 0),
                    managedClub = o.optString("managedClub", "ريال مدريد"),
                    transferBudgetEur = o.optLong("transferBudgetEur", 85_000_000L),
                    wageBudgetEur = o.optLong("wageBudgetEur", 1_200_000L),
                    currentMonth = o.optInt("currentMonth", 7),
                    seasonYear = o.optInt("seasonYear", 2026),
                    leagueWins = o.optInt("leagueWins", 0),
                    leagueDraws = o.optInt("leagueDraws", 0),
                    leagueLosses = o.optInt("leagueLosses", 0),
                    goalsFor = o.optInt("goalsFor", 0),
                    goalsAgainst = o.optInt("goalsAgainst", 0),
                    leaguePoints = o.optInt("leaguePoints", 0)
                )
            }
            root.optJSONArray("manager")?.let { arr ->
                val list = mutableListOf<ManagerPlayer>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        ManagerPlayer(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            name = o.optString("name"),
                            age = o.optInt("age"),
                            position = o.optString("position"),
                            nation = o.optString("nation"),
                            ovr = o.optInt("ovr"),
                            pot = o.optInt("pot"),
                            marketValueEur = o.optLong("marketValueEur"),
                            wageEur = o.optLong("wageEur"),
                            youthGraduate = o.optBoolean("youthGraduate")
                        )
                    )
                }
                managerFlow.value = list
            }
            root.optJSONArray("youth")?.let { arr ->
                val list = mutableListOf<YouthProspect>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        YouthProspect(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            name = o.optString("name"),
                            age = o.optInt("age"),
                            position = o.optString("position"),
                            nation = o.optString("nation"),
                            scoutRegion = o.optString("scoutRegion"),
                            ovr = o.optInt("ovr"),
                            potMin = o.optInt("potMin"),
                            potMax = o.optInt("potMax"),
                            marketValueEur = o.optLong("marketValueEur"),
                            promoted = o.optBoolean("promoted")
                        )
                    )
                }
                youthFlow.value = list
            }
            root.optJSONArray("events")?.let { arr ->
                val list = mutableListOf<EventProgress>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        EventProgress(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            eventKey = o.optString("eventKey"),
                            stage = o.optInt("stage"),
                            completed = o.optBoolean("completed"),
                            rewardClaimed = o.optBoolean("rewardClaimed")
                        )
                    )
                }
                eventsFlow.value = list
            }
            root.optJSONArray("retired")?.let { arr ->
                val list = mutableListOf<RetiredPlayer>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        RetiredPlayer(
                            id = o.optString("id"),
                            userId = o.optString("userId"),
                            name = o.optString("name"),
                            position = o.optString("position"),
                            nation = o.optString("nation"),
                            ageAtRetirement = o.optInt("ageAtRetirement"),
                            finalOvr = o.optInt("finalOvr"),
                            retiredYear = o.optInt("retiredYear"),
                            legacyNote = o.optString("legacyNote")
                        )
                    )
                }
                retiredFlow.value = list
            }
        } catch (_: Exception) {
            // Reset cleanly if saved JSON is corrupted
        }
    }
}
