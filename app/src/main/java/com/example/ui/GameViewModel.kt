package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CareerDilemma
import com.example.data.CareerState
import com.example.data.ClubProfile
import com.example.data.EventProgress
import com.example.data.Fc27Database
import com.example.data.FcIqTactic
import com.example.data.FootballCatalog
import com.example.data.UflFcHybridSystems
import com.example.data.GameDataSource
import com.example.data.LiveEventDef
import com.example.data.ManagerPlayer
import com.example.data.PackDefinition
import com.example.data.PersonalityType
import com.example.data.PlayerTemplate
import com.example.data.FutChampionsRankDef
import com.example.data.RetiredPlayer
import com.example.data.RivalsDivisionDef
import com.example.data.SquadPlayer
import com.example.data.SquadTrainingFocus
import com.example.data.YouthProspect
import com.example.data.fairPotentialCap
import com.example.data.fairTrainingCoinsCost
import com.example.data.formatEuroValue
import com.example.data.transferWindowForMonth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.example.ui.gameplay.PlayableMatchEngine
import com.example.ui.gameplay.PlayableMatchState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class GameDashboardData(
    val club: ClubProfile,
    val squad: List<SquadPlayer>,
    val career: CareerState,
    val managerSquad: List<ManagerPlayer>,
    val youthProspects: List<YouthProspect>,
    val eventProgress: List<EventProgress>,
    val retiredPlayers: List<RetiredPlayer> = emptyList()
) {
    val starters: List<SquadPlayer>
        get() = squad.filter { it.starter && it.slotIndex in 0..10 }.sortedBy { it.slotIndex }

    val clubOvr: Int
        get() = if (starters.isEmpty()) 78 else starters.map { it.ovr }.average().toInt()
}

enum class MatchStance(val titleAr: String, val attackBonus: Int, val defensePenalty: Int) {
    DEFENSIVE("دفاعي", -4, -5),
    BALANCED("متوازن", 0, 0),
    ATTACKING("هجومي", 6, 4)
}

data class PackRevealState(
    val pack: PackDefinition,
    val players: List<PlayerTemplate>,
    val savedToClub: Boolean = false
)

enum class NegotiationStage { CLUB_TALKS, PLAYER_CONTRACT }

enum class SquadRole(val titleAr: String, val prestigeFactor: Double) {
    CRUCIAL("أساسي حاسم", 1.0),
    IMPORTANT("لاعب مهم", 0.90),
    ROTATION("تدوير", 0.78)
}

data class NegotiationState(
    val target: PlayerTemplate,
    val stage: NegotiationStage = NegotiationStage.CLUB_TALKS,
    val currentOfferEur: Long,
    val clubDemandEur: Long,
    val sellOnClause: Boolean = false,
    val squadRole: SquadRole = SquadRole.IMPORTANT,
    val contractYears: Int = 4,
    val offeredWageEur: Long = 100_000L,
    val signingBonusEur: Long = 2_000_000L,
    val statusText: String,
    val accepted: Boolean = false,
    val collapsed: Boolean = false
)

class GameViewModel(
    private val repository: GameDataSource,
    private val currentUserId: String,
    displayName: String?
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _packReveal = MutableStateFlow<PackRevealState?>(null)
    val packReveal: StateFlow<PackRevealState?> = _packReveal.asStateFlow()

    private val _playableMatch = MutableStateFlow<PlayableMatchState?>(null)
    val playableMatch: StateFlow<PlayableMatchState?> = _playableMatch.asStateFlow()

    private var matchLoopJob: Job? = null
    private var joyX: Float = 0f
    private var joyY: Float = 0f
    private var sprinting: Boolean = false
    private var pressing: Boolean = false

    private val _negotiation = MutableStateFlow<NegotiationState?>(null)
    val negotiation: StateFlow<NegotiationState?> = _negotiation.asStateFlow()

    private val _currentDilemma = MutableStateFlow(FootballCatalog.careerDilemmas.random())
    val currentDilemma: StateFlow<CareerDilemma> = _currentDilemma.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(displayName)
                .onFailure { err ->
                    _statusBanner.value = "تعذر تهيئة بيانات النادي: ${err.localizedMessage ?: "خطأ غير متوقع"}"
                }
        }
    }

    private fun <T> Flow<T>.unwrapFirestoreErrors(label: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("GameViewModel", "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "فشل تحميل $label"))
            }

    val dashboardState: StateFlow<UiState<GameDashboardData>> = combine(
        repository.observeClubProfile(currentUserId),
        repository.observeSquadPlayers(currentUserId),
        repository.observeCareerState(currentUserId),
        repository.observeManagerPlayers(currentUserId),
        repository.observeYouthProspects(currentUserId),
        repository.observeEventProgress(currentUserId),
        repository.observeRetiredPlayers(currentUserId)
    ) { arr ->
        val club = arr[0] as? ClubProfile
        @Suppress("UNCHECKED_CAST")
        val squad = (arr[1] as? List<SquadPlayer>) ?: emptyList()
        val career = arr[2] as? CareerState
        @Suppress("UNCHECKED_CAST")
        val managerSquad = (arr[3] as? List<ManagerPlayer>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val youth = (arr[4] as? List<YouthProspect>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val events = (arr[5] as? List<EventProgress>) ?: emptyList()
        @Suppress("UNCHECKED_CAST")
        val retired = (arr[6] as? List<RetiredPlayer>) ?: emptyList()

        if (club == null || career == null) {
            null
        } else {
            GameDashboardData(
                club = club,
                squad = squad.sortedByDescending { it.ovr },
                career = career,
                managerSquad = managerSquad.sortedByDescending { it.ovr },
                youthProspects = youth.sortedByDescending { it.potMax },
                eventProgress = events,
                retiredPlayers = retired.sortedByDescending { it.retiredYear }
            )
        }
    }
        .map { data ->
            if (data == null) UiState.Loading else UiState.Success(data)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w("GameViewModel", "Error observing dashboard", rootError)
            emit(UiState.Error(rootError.message ?: "حدث خطأ في الاتصال بقاعدة البيانات"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun changeFormation(formationCode: String) {
        viewModelScope.launch {
            repository.updateClubCurrenciesAndFormation(formation = formationCode)
                .onSuccess { _statusBanner.value = "تم تغيير التكتيك إلى $formationCode" }
                .onFailure { _statusBanner.value = "فشل تحديث الخطة" }
        }
    }

    fun swapStarter(incoming: SquadPlayer, slotIndex: Int, currentStarters: List<SquadPlayer>) {
        val outgoing = currentStarters.firstOrNull { it.slotIndex == slotIndex }
        viewModelScope.launch {
            repository.swapStarterPlayers(incoming.id, slotIndex, outgoing?.id)
                .onSuccess { _statusBanner.value = "تم الدفع بـ ${incoming.name} في التشكيل الأساسي" }
                .onFailure { _statusBanner.value = "فشل تعديل التشكيلة" }
        }
    }

    fun quickSellPlayer(player: SquadPlayer) {
        if (player.starter) {
            _statusBanner.value = "استبدل اللاعب أولاً من التشكيلة الأساسية قبل البيع"
            return
        }
        val currentCoins = (dashboardState.value as? UiState.Success)?.data?.club?.coins ?: 0L
        val rawGain = (player.marketValueEur * 0.85).toLong().coerceAtLeast(1_000_000L)
        val coinsGain = rawGain.coerceAtMost((999_000_000L - currentCoins).coerceAtLeast(0L))
        viewModelScope.launch {
            repository.quickSellSquadPlayer(player.id, coinsGain)
                .onSuccess { _statusBanner.value = "تم بيع ${player.name} مقابل ${formatEuroValue(rawGain)}" }
                .onFailure { _statusBanner.value = "تعذر إتمام البيع" }
        }
    }

    fun trainSquadPlayer(player: SquadPlayer, focus: SquadTrainingFocus, club: ClubProfile) {
        val fairCoins = fairTrainingCoinsCost(player, focus)
        val cap = fairPotentialCap(player)
        if (player.ovr >= cap && focus != SquadTrainingFocus.EVOLUTION) {
            _statusBanner.value = "${player.name} وصل لسقف التطور الواقعي ($cap OVR)! استخدم Evolution لتجاوزه"
            return
        }
        if (player.ovr >= 99) {
            _statusBanner.value = "${player.name} وصل إلى الحد الأقصى (99 OVR)!"
            return
        }
        if (fairCoins > 0 && club.coins < fairCoins) {
            _statusBanner.value = "رصيد النادي لا يكفي لتدريب ${player.name} (CP ${formatEuroValue(fairCoins)})"
            return
        }
        if (focus.gemsCost > 0 && club.gems < focus.gemsCost) {
            _statusBanner.value = "تحتاج ${focus.gemsCost} LP لتطوير ${player.name}"
            return
        }
        viewModelScope.launch {
            repository.trainSquadPlayerStats(player, focus, club)
                .onSuccess { updated ->
                    _statusBanner.value = "تطورت طاقات ${updated.name} إلى ${updated.ovr} OVR! (${focus.titleAr})"
                }
                .onFailure {
                    _statusBanner.value = "تعذر حفظ تدريب اللاعب"
                }
        }
    }

    fun selectLicensedClub(clubName: String) {
        val clean = clubName.trim().take(40).ifEmpty { "ريال مدريد" }
        viewModelScope.launch {
            repository.updateClubCurrenciesAndFormation(clubName = clean)
            repository.updateCareerFields(mapOf("managedClub" to clean, "playerClub" to clean))
                .onSuccess {
                    _statusBanner.value = "تم اعتماد نادي وشعار $clean رسمياً!"
                }
        }
    }

    fun buyMarketPlayer(player: PlayerTemplate, club: ClubProfile) {
        if (club.coins < player.marketValueEur) {
            _statusBanner.value = "رصيد النادي (${formatEuroValue(club.coins)}) لا يكفي للتعاقد مع ${player.name} (${formatEuroValue(player.marketValueEur)})"
            return
        }
        viewModelScope.launch {
            repository.updateClubCurrenciesAndFormation(coins = club.coins - player.marketValueEur)
                .onSuccess {
                    repository.addSquadPlayers(listOf(player))
                        .onSuccess {
                            _statusBanner.value = "صفقة عالمية! انضم ${player.name} لناديك مقابل ${formatEuroValue(player.marketValueEur)}"
                        }
                        .onFailure {
                            _statusBanner.value = "تعذر تسجيل اللاعب في قائمة الفريق"
                        }
                }
                .onFailure {
                    _statusBanner.value = "تعذر إتمام عملية الشراء"
                }
        }
    }

    fun signNominatingContract(player: PlayerTemplate, gemsCost: Long, club: ClubProfile) {
        if (club.gems < gemsCost) {
            _statusBanner.value = "تحتاج $gemsCost جوهرة لتوقيع عقد الترشيح الخاص لـ ${player.name}"
            return
        }
        viewModelScope.launch {
            repository.updateClubCurrenciesAndFormation(gems = club.gems - gemsCost)
                .onSuccess {
                    repository.addSquadPlayers(listOf(player))
                        .onSuccess {
                            _statusBanner.value = "تم تفعيل عقد الترشيح وضم ${player.name} (${player.ovr} OVR)!"
                        }
                }
        }
    }

    fun openPack(pack: PackDefinition, useGems: Boolean, club: ClubProfile) {
        if (useGems && club.gems < pack.gemsCost) {
            _statusBanner.value = "لا تملك جواهر كافية لفتح ${pack.titleAr}"
            return
        }
        if (!useGems && club.coins < pack.coinsCost) {
            _statusBanner.value = "لا تملك أموالاً كافية (${formatEuroValue(pack.coinsCost)}) لفتح ${pack.titleAr}"
            return
        }
        val rolled = FootballCatalog.rollPackPlayers(pack)
        viewModelScope.launch {
            val newCoins = if (useGems) club.coins else club.coins - pack.coinsCost
            val newGems = if (useGems) club.gems - pack.gemsCost else club.gems
            repository.updateClubCurrenciesAndFormation(coins = newCoins, gems = newGems)
                .onSuccess {
                    repository.addSquadPlayers(rolled)
                        .onSuccess {
                            _packReveal.value = PackRevealState(pack = pack, players = rolled, savedToClub = true)
                        }
                        .onFailure {
                            _statusBanner.value = "تم فتح الباك ولكن تعذر حفظ اللاعبين"
                        }
                }
                .onFailure {
                    _statusBanner.value = "تعذر خصم رصيد الباك"
                }
        }
    }

    fun dismissPackReveal() {
        _packReveal.value = null
    }

    // --- Real-Time 3D Playable Match Engine ---
    fun startMatch(
        titleAr: String,
        homeClub: String,
        awayClub: String,
        homeOvr: Int,
        awayOvr: Int,
        eventDef: LiveEventDef? = null,
        isManagerLeagueMatch: Boolean = false,
        isPlayerCareerMatch: Boolean = false,
        isRivalsMatch: Boolean = false,
        isChampionsMatch: Boolean = false,
        isVsaMode: Boolean = false
    ) {
        if (_playableMatch.value != null) return
        val dashboard = (dashboardState.value as? UiState.Success)?.data
        val starters = dashboard?.starters.orEmpty()
        val chemBoost = UflFcHybridSystems.calculateChemistry(starters).ovrBoost
        val effectiveHomeOvr = (homeOvr + chemBoost).coerceAtMost(99)
        val starterNames = starters.map { it.name }
        val awayNames = Fc27Database.playersForClub(awayClub, 11).map { it.name }
        val proName = if (isPlayerCareerMatch) dashboard?.career?.playerName else null
        val players = PlayableMatchEngine.createInitialPlayers(starterNames, awayNames, proName)

        val baseSession = PlayableMatchState(
            titleAr = titleAr,
            homeClub = homeClub,
            awayClub = awayClub,
            homeOvr = effectiveHomeOvr,
            awayOvr = awayOvr,
            eventDef = eventDef,
            isManagerLeagueMatch = isManagerLeagueMatch,
            isPlayerCareerMatch = isPlayerCareerMatch,
            isRivalsMatch = isRivalsMatch,
            isChampionsMatch = isChampionsMatch,
            isVsaMode = isVsaMode,
            matchDurationSeconds = if (isVsaMode) 45f else 75f,
            proPlayerName = proName ?: "",
            players = players,
            ball = com.example.ui.gameplay.PitchBall(
                x = 0.50f,
                y = 0.52f,
                ownerTeam = 0,
                ownerIndex = 10,
                lastTouchHomeIndex = 10
            ),
            controlledHomeIndex = 10
        )
        val session = if (isVsaMode) PlayableMatchEngine.spawnNextVsaChance(baseSession) else baseSession
        joyX = 0f
        joyY = 0f
        sprinting = false
        pressing = false
        _playableMatch.value = session
        startMatchLoop()
    }

    fun updateJoystick(x: Float, y: Float, sprint: Boolean, press: Boolean = false) {
        joyX = x
        joyY = y
        sprinting = sprint
        pressing = press
    }

    fun passBall(throughBall: Boolean) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.performPass(cur, throughBall, joyX, joyY)
    }

    fun shootBall(power: Float, aimX: Float) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.performShoot(cur, power, aimX, finesse = false)
    }

    fun finesseShootBall(aimX: Float) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.performShoot(cur, 0.78f, aimX, finesse = true)
    }

    fun triggerSkillMove() {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.performSkillMove(cur)
    }

    fun tackleOrSwitch(switchOnly: Boolean) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.performTackleOrSwitch(cur, switchOnly)
    }

    fun resolvePenalty(chosenCol: Int) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = PlayableMatchEngine.resolvePenaltyKick(cur, chosenCol)
    }

    fun setMatchStance(stance: MatchStance) {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = cur.copy(
            stance = stance,
            commentaryBanner = "تغيير تكتيكي: الفريق يلعب بأسلوب ${stance.titleAr}"
        )
    }

    fun cycleFcIqTactic() {
        val cur = _playableMatch.value ?: return
        val tactics = FcIqTactic.entries
        val next = tactics[(cur.fcIqTactic.ordinal + 1) % tactics.size]
        _playableMatch.value = cur.copy(
            fcIqTactic = next,
            commentaryBanner = "FC IQ • تفعيل خطة ${next.titleAr} (${next.badgeEn})"
        )
    }

    fun toggleMatchPause() {
        val cur = _playableMatch.value ?: return
        _playableMatch.value = cur.copy(paused = !cur.paused)
    }

    fun cycleCameraMode() {
        val cur = _playableMatch.value ?: return
        val modes = com.example.ui.gameplay.MatchCameraMode.entries
        val next = modes[(cur.cameraMode.ordinal + 1) % modes.size]
        _playableMatch.value = cur.copy(
            cameraMode = next,
            commentaryBanner = "تم تبديل الكاميرا إلى: ${next.titleAr}"
        )
    }

    private fun startMatchLoop() {
        matchLoopJob?.cancel()
        matchLoopJob = viewModelScope.launch {
            while (true) {
                delay(28L)
                val cur = _playableMatch.value ?: break
                if (cur.finished) {
                    if (!cur.rewardsClaimed) {
                        _playableMatch.value = cur.copy(rewardsClaimed = true)
                        onMatchFinished(cur)
                    }
                    break
                }
                val next = PlayableMatchEngine.step(cur, 0.028f, joyX, joyY, sprinting, pressing)
                _playableMatch.value = next
                if (next.finished && !next.rewardsClaimed) {
                    _playableMatch.value = next.copy(rewardsClaimed = true)
                    onMatchFinished(next)
                    break
                }
            }
        }
    }

    private fun onMatchFinished(finalMatch: PlayableMatchState) {
        val won = finalMatch.homeGoals > finalMatch.awayGoals
        val draw = finalMatch.homeGoals == finalMatch.awayGoals
        val dashboard = (dashboardState.value as? UiState.Success)?.data ?: return

        viewModelScope.launch {
            val coinsReward = when {
                won -> 14_000_000L
                draw -> 7_500_000L
                else -> 3_500_000L
            } + (finalMatch.homeGoals * 2_000_000L)
            val gemsReward = if (won) 90L else 25L
            repository.updateClubCurrenciesAndFormation(
                coins = (dashboard.club.coins + coinsReward).coerceAtMost(999_000_000L),
                gems = dashboard.club.gems + gemsReward,
                matchesDelta = 1,
                winsDelta = if (won) 1 else 0
            )

            finalMatch.eventDef?.let { ev ->
                if (won || draw) {
                    val existing = dashboard.eventProgress.firstOrNull { it.eventKey == ev.key }
                    repository.advanceEventStage(ev, existing)
                }
            }

            if (finalMatch.isRivalsMatch) {
                val divProg = dashboard.eventProgress.firstOrNull { it.eventKey == "rivals_division" }
                val ptsProg = dashboard.eventProgress.firstOrNull { it.eventKey == "rivals_points" }
                repository.recordRivalsMatchResult(won, draw, divProg, ptsProg)
                    .onSuccess { promoted ->
                        _statusBanner.value = when {
                            promoted -> "مبروك الصعود إلى قسم أعلى في Division Rivals!"
                            won -> "+3 نقاط في Division Rivals!"
                            draw -> "+1 نقطة في Division Rivals!"
                            else -> "انتهت مباراة Division Rivals"
                        }
                    }
            }

            if (finalMatch.isChampionsMatch) {
                val winsProg = dashboard.eventProgress.firstOrNull { it.eventKey == "fut_champions" }
                val playedProg = dashboard.eventProgress.firstOrNull { it.eventKey == "fut_champions_played" }
                repository.recordChampionsMatchResult(won, winsProg, playedProg)
                    .onSuccess {
                        _statusBanner.value = if (won) {
                            "فوز جديد في نهائيات FUT Champions!"
                        } else {
                            "انتهت مواجهة FUT Champions"
                        }
                    }
            }

            if (finalMatch.isManagerLeagueMatch) {
                val c = dashboard.career
                val ptsDelta = when {
                    won -> 3
                    draw -> 1
                    else -> 0
                }
                repository.updateCareerFields(
                    mapOf(
                        "leagueWins" to c.leagueWins + if (won) 1 else 0,
                        "leagueDraws" to c.leagueDraws + if (draw) 1 else 0,
                        "leagueLosses" to c.leagueLosses + if (!won && !draw) 1 else 0,
                        "goalsFor" to c.goalsFor + finalMatch.homeGoals,
                        "goalsAgainst" to c.goalsAgainst + finalMatch.awayGoals,
                        "leaguePoints" to c.leaguePoints + ptsDelta
                    )
                )
            }

            if (finalMatch.isPlayerCareerMatch) {
                val c = dashboard.career
                val mavGain = (finalMatch.homeGoals * 25) + (finalMatch.stats.skillsPerformed * 12) + 10
                val virGain = (finalMatch.stats.passesCompleted * 8) + (finalMatch.stats.homeShotsOnTarget * 6) + 10
                val heartGain = (finalMatch.stats.tacklesWon * 16) + (if (won) 20 else 10)
                val assistsEarned = (finalMatch.stats.passesCompleted / 3).coerceAtMost(finalMatch.homeGoals)
                val ovrBoost = if (won || finalMatch.homeGoals >= 2) 1 else 0
                val newOvr = (c.playerOvr + ovrBoost).coerceAtMost(99)
                val newValue = c.playerMarketValueEur + (ovrBoost * 4_500_000L) + (finalMatch.homeGoals * 800_000L)

                repository.updateCareerFields(
                    mapOf(
                        "maverickPoints" to c.maverickPoints + mavGain,
                        "virtuosoPoints" to c.virtuosoPoints + virGain,
                        "heartbeatPoints" to c.heartbeatPoints + heartGain,
                        "playerMatches" to c.playerMatches + 1,
                        "playerGoals" to c.playerGoals + finalMatch.homeGoals,
                        "playerAssists" to c.playerAssists + assistsEarned,
                        "playerOvr" to newOvr,
                        "playerMarketValueEur" to newValue
                    )
                )
                _statusBanner.value = "نقاط المباراة: +$mavGain مافريك • +$virGain فيرتشوزو • +$heartGain هارت بيت"
            }
        }
    }

    fun claimRivalsReward(divDef: RivalsDivisionDef, club: ClubProfile, ptsProg: EventProgress?) {
        viewModelScope.launch {
            repository.claimRivalsWeeklyReward(divDef, club, ptsProg)
                .onSuccess {
                    _statusBanner.value = "تم استلام مكافأة Division Rivals: ${formatEuroValue(divDef.weeklyCoinsReward)} + ${divDef.weeklyGemsReward} جوهرة!"
                }
        }
    }

    fun claimChampionsReward(
        rankDef: FutChampionsRankDef,
        club: ClubProfile,
        winsProg: EventProgress?,
        playedProg: EventProgress?
    ) {
        viewModelScope.launch {
            repository.claimChampionsReward(rankDef, club, winsProg, playedProg)
                .onSuccess {
                    _statusBanner.value = "جائزة ${rankDef.rankTitleAr}: ${formatEuroValue(rankDef.coinsReward)} + ${rankDef.gemsReward} جوهرة!"
                }
        }
    }

    fun closeMatchModal() {
        matchLoopJob?.cancel()
        matchLoopJob = null
        _playableMatch.value = null
    }

    override fun onCleared() {
        super.onCleared()
        matchLoopJob?.cancel()
    }

    // --- Player Career Mode (Maverick / Virtuoso / Heartbeat) ---
    fun updateProPlayerInfo(name: String, position: String, number: Int, club: String) {
        val cleanName = name.trim().take(40).ifEmpty { "يوسف النجم" }
        val cleanClub = club.trim().take(40).ifEmpty { "سترايك إف سي" }
        val cleanNumber = number.coerceIn(1, 99)
        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf(
                    "playerName" to cleanName,
                    "playerPosition" to position,
                    "playerNumber" to cleanNumber,
                    "playerClub" to cleanClub
                )
            ).onSuccess {
                _statusBanner.value = "تم تحديث بطاقة لاعبك المحترف"
            }
        }
    }

    fun makeCareerChoice(career: CareerState, chosen: PersonalityType) {
        val pointsBoost = Random.nextInt(30, 55)
        val newMav = career.maverickPoints + if (chosen == PersonalityType.MAVERICK) pointsBoost else 5
        val newVir = career.virtuosoPoints + if (chosen == PersonalityType.VIRTUOSO) pointsBoost else 5
        val newHeart = career.heartbeatPoints + if (chosen == PersonalityType.HEARTBEAT) pointsBoost else 5

        val goalScored = if (chosen == PersonalityType.MAVERICK) Random.nextInt(0, 3) else Random.nextInt(0, 2)
        val assistMade = if (chosen == PersonalityType.VIRTUOSO) Random.nextInt(1, 3) else Random.nextInt(0, 2)
        val ovrUp = if ((career.playerMatches + 1) % 2 == 0 && career.playerOvr < 96) 1 else 0
        val newOvr = career.playerOvr + ovrUp
        val newValue = career.playerMarketValueEur + (ovrUp * 4_500_000L) + 650_000L

        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf(
                    "maverickPoints" to newMav,
                    "virtuosoPoints" to newVir,
                    "heartbeatPoints" to newHeart,
                    "playerMatches" to career.playerMatches + 1,
                    "playerGoals" to career.playerGoals + goalScored,
                    "playerAssists" to career.playerAssists + assistMade,
                    "playerOvr" to newOvr,
                    "playerMarketValueEur" to newValue
                )
            ).onSuccess {
                _currentDilemma.value = FootballCatalog.careerDilemmas.random()
                _statusBanner.value = "+$pointsBoost نقطة ${chosen.titleAr} (${chosen.titleEn})!"
            }
        }
    }

    fun acceptPlayerTransfer(career: CareerState, targetClub: String) {
        val salaryBonusValue = career.playerMarketValueEur + 2_500_000L
        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf(
                    "playerClub" to targetClub,
                    "playerMarketValueEur" to salaryBonusValue
                )
            ).onSuccess {
                _statusBanner.value = "انتقلت رسمياً إلى $targetClub!"
            }
        }
    }

    // --- Single-Player Agent / Personal Manager Mode ---
    fun selectAgentClient(name: String, club: String, ovr: Int, valueEur: Long) {
        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf(
                    "playerName" to name.take(40),
                    "playerClub" to club.take(40),
                    "playerOvr" to ovr.coerceIn(50, 99),
                    "playerMarketValueEur" to valueEur.coerceAtLeast(1_000_000L)
                )
            ).onSuccess {
                _statusBanner.value = "أصبحت الوكيل الرسمي ومدير أعمال النجم $name!"
            }
        }
    }

    fun signAgentSponsorship(brand: String, valueBoostEur: Long, commissionEur: Long, career: CareerState, club: ClubProfile) {
        viewModelScope.launch {
            val newCoins = (club.coins + commissionEur).coerceAtMost(999_000_000L)
            repository.updateClubCurrenciesAndFormation(coins = newCoins)
            repository.updateCareerFields(
                mapOf(
                    "playerMarketValueEur" to career.playerMarketValueEur + valueBoostEur,
                    "maverickPoints" to career.maverickPoints + 20
                )
            ).onSuccess {
                _statusBanner.value = "توقيع عقد $brand! عمولتك: +${formatEuroValue(commissionEur)}"
            }
        }
    }

    fun bookAgentTrainingCamp(career: CareerState, club: ClubProfile) {
        val campCost = 2_000_000L
        if (club.coins < campCost) {
            _statusBanner.value = "تحتاج €2M لحجز معسكر التدريب الفردي"
            return
        }
        val nextOvr = (career.playerOvr + 1).coerceAtMost(99)
        viewModelScope.launch {
            repository.updateClubCurrenciesAndFormation(coins = (club.coins - campCost).coerceAtLeast(0L))
            repository.updateCareerFields(
                mapOf(
                    "playerOvr" to nextOvr,
                    "playerMarketValueEur" to career.playerMarketValueEur + 3_500_000L,
                    "virtuosoPoints" to career.virtuosoPoints + 25
                )
            ).onSuccess {
                _statusBanner.value = "تطور موكلك ${career.playerName} إلى $nextOvr OVR!"
            }
        }
    }

    fun brokerAgentTransfer(targetClub: String, commissionEur: Long, career: CareerState, club: ClubProfile) {
        viewModelScope.launch {
            val newCoins = (club.coins + commissionEur).coerceAtMost(999_000_000L)
            repository.updateClubCurrenciesAndFormation(coins = newCoins)
            repository.updateCareerFields(
                mapOf(
                    "playerClub" to targetClub,
                    "playerMarketValueEur" to career.playerMarketValueEur + 6_000_000L,
                    "heartbeatPoints" to career.heartbeatPoints + 15
                )
            ).onSuccess {
                _statusBanner.value = "صفقة انتقال ناجحة إلى $targetClub! عمولتك +${formatEuroValue(commissionEur)}"
            }
        }
    }

    // --- Manager Career Mode (Calendar, Aging & Retirement, Summer/Winter Windows, Negotiations, Youth Academy) ---
    fun advanceSeasonMonth(career: CareerState, managerSquad: List<ManagerPlayer>) {
        val yearChanged = career.currentMonth >= 12
        val nextMonth = if (yearChanged) 1 else career.currentMonth + 1
        val nextYear = if (yearChanged) (career.seasonYear + 1).coerceAtMost(2060) else career.seasonYear
        val window = transferWindowForMonth(nextMonth)
        val monthlySponsorIncome = 4_500_000L
        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf(
                    "currentMonth" to nextMonth,
                    "seasonYear" to nextYear,
                    "transferBudgetEur" to career.transferBudgetEur + monthlySponsorIncome
                )
            ).onSuccess {
                if (yearChanged && managerSquad.isNotEmpty()) {
                    repository.ageManagerSquadAndRetire(managerSquad, nextYear)
                        .onSuccess { retiredList ->
                            _statusBanner.value = if (retiredList.isNotEmpty()) {
                                "سنة جديدة $nextYear! كبر اللاعبون +1 عام، واعتزل: ${retiredList.joinToString("، ")}"
                            } else {
                                "بدأ موسم $nextYear! زاد عمر كل اللاعبين +1 وتطورت طاقات الشباب!"
                            }
                        }
                } else {
                    _statusBanner.value = if (window.open) {
                        "بدأ شهر جديد: ${window.titleAr}!"
                    } else {
                        "تقدم الموسم! +${formatEuroValue(monthlySponsorIncome)} عوائد رعاية"
                    }
                }
            }
        }
    }

    fun trainManagerPlayer(player: ManagerPlayer, career: CareerState) {
        val trainingCost = 2_500_000L
        if (career.transferBudgetEur < trainingCost) {
            _statusBanner.value = "تحتاج €2.5M من ميزانية النادي لتدريب ${player.name}"
            return
        }
        val cap = maxOf(player.pot, 96).coerceAtMost(99)
        if (player.ovr >= cap) {
            _statusBanner.value = "${player.name} بلغ أعلى طاقة ممكنة ($cap OVR)"
            return
        }
        viewModelScope.launch {
            repository.trainManagerPlayer(player, trainingCost)
                .onSuccess {
                    _statusBanner.value = "ارتفع تقييم ${player.name} (+1 OVR) في التدريبات!"
                }
        }
    }

    fun retireManagerPlayer(player: ManagerPlayer, career: CareerState) {
        if (player.age < 28) {
            _statusBanner.value = "اللاعب ${player.name} ما زال شاباً (${player.age} سنة) — الاعتزال متاح من سن 28+"
            return
        }
        viewModelScope.launch {
            repository.retireManagerPlayer(
                player = player,
                retiredYear = career.seasonYear,
                legacyNote = "اعتزل في ${career.managedClub} بعمر ${player.age} وتقييم ${player.ovr}"
            ).onSuccess {
                _statusBanner.value = "حفل اعتزال تكريمي لـ ${player.name} عام ${career.seasonYear}!"
            }
        }
    }

    fun startNegotiation(player: PlayerTemplate, career: CareerState) {
        val window = transferWindowForMonth(career.currentMonth)
        if (!window.open) {
            _statusBanner.value = "سوق الانتقالات مغلق! انتظر الانتقالات الصيفية (يوليو-أغسطس) أو الشتوية (يناير)."
            return
        }
        val demand = (player.marketValueEur * 1.12).toLong()
        val defaultRole = when {
            player.ovr >= 88 -> SquadRole.CRUCIAL
            player.ovr >= 80 -> SquadRole.IMPORTANT
            else -> SquadRole.ROTATION
        }
        val defaultBonus = (player.marketValueEur * 0.04).toLong().coerceIn(500_000L, 8_000_000L)
        _negotiation.value = NegotiationState(
            target = player,
            stage = NegotiationStage.CLUB_TALKS,
            currentOfferEur = player.marketValueEur,
            clubDemandEur = demand,
            sellOnClause = false,
            squadRole = defaultRole,
            contractYears = 4,
            offeredWageEur = player.wageEur,
            signingBonusEur = defaultBonus,
            statusText = "المرحلة 1 (التفاوض مع ${player.club}): يطالب النادي بمبلغ ${formatEuroValue(demand)} للتخلي عن اللاعب."
        )
    }

    fun toggleSellOnClause() {
        val cur = _negotiation.value ?: return
        if (cur.stage != NegotiationStage.CLUB_TALKS) return
        val nextClause = !cur.sellOnClause
        val adjustedDemand = if (nextClause) (cur.clubDemandEur * 0.92).toLong() else (cur.clubDemandEur / 0.92).toLong()
        _negotiation.value = cur.copy(
            sellOnClause = nextClause,
            clubDemandEur = adjustedDemand,
            statusText = if (nextClause) {
                "أضفت بند 10% من إعادة البيع — خفّض النادي طلبه إلى ${formatEuroValue(adjustedDemand)}!"
            } else {
                "تمت إزالة بند إعادة البيع — طلب النادي ${formatEuroValue(adjustedDemand)}."
            }
        )
    }

    fun adjustOffer(deltaEur: Long) {
        val cur = _negotiation.value ?: return
        val nextOffer = (cur.currentOfferEur + deltaEur).coerceAtLeast(500_000L)
        _negotiation.value = cur.copy(currentOfferEur = nextOffer)
    }

    fun updateContractTerms(
        role: SquadRole? = null,
        years: Int? = null,
        wageDeltaEur: Long = 0L,
        bonusDeltaEur: Long = 0L
    ) {
        val cur = _negotiation.value ?: return
        if (cur.stage != NegotiationStage.PLAYER_CONTRACT) return
        _negotiation.value = cur.copy(
            squadRole = role ?: cur.squadRole,
            contractYears = years ?: cur.contractYears,
            offeredWageEur = (cur.offeredWageEur + wageDeltaEur).coerceAtLeast(10_000L),
            signingBonusEur = (cur.signingBonusEur + bonusDeltaEur).coerceAtLeast(0L)
        )
    }

    fun submitOffer(career: CareerState) {
        val cur = _negotiation.value ?: return
        if (cur.stage == NegotiationStage.CLUB_TALKS) {
            if (cur.currentOfferEur > career.transferBudgetEur) {
                _negotiation.value = cur.copy(
                    statusText = "ميزانية الانتقالات (${formatEuroValue(career.transferBudgetEur)}) لا تكفي لهذا العرض!"
                )
                return
            }
            val ratio = cur.currentOfferEur.toDouble() / cur.clubDemandEur.toDouble()
            if (ratio >= 0.94) {
                _negotiation.value = cur.copy(
                    stage = NegotiationStage.PLAYER_CONTRACT,
                    statusText = "وافق نادي ${cur.target.club} على رسوم الانتقال (${formatEuroValue(cur.currentOfferEur)})! الآن المرحلة 2: تفاوض مع اللاعب ووكيله على العقد والراتب."
                )
            } else if (ratio >= 0.80) {
                val reducedDemand = ((cur.clubDemandEur + cur.currentOfferEur) / 2L)
                _negotiation.value = cur.copy(
                    clubDemandEur = reducedDemand,
                    statusText = "عرض قريب! خفّض ${cur.target.club} طلبه إلى ${formatEuroValue(reducedDemand)}."
                )
            } else {
                _negotiation.value = cur.copy(
                    collapsed = true,
                    statusText = "رفض نادي ${cur.target.club} العرض وانسحب من المفاوضات لأنه أقل من القيمة الواقعية!"
                )
            }
        } else {
            // Stage 2: Player & Agent Contract Negotiation
            val totalCost = cur.currentOfferEur + cur.signingBonusEur
            if (totalCost > career.transferBudgetEur) {
                _negotiation.value = cur.copy(
                    statusText = "إجمالي الصفقة + مكافأة التوقيع (${formatEuroValue(totalCost)}) يتجاوز ميزانيتك!"
                )
                return
            }
            if (cur.target.ovr >= 86 && cur.squadRole == SquadRole.ROTATION) {
                _negotiation.value = cur.copy(
                    statusText = "وكيل ${cur.target.name}: موكلي نجم عالمي ويرفض دور التدوير! امنحه دور أساسي حاسم أو مهم."
                )
                return
            }
            val requiredWage = (cur.target.wageEur / cur.squadRole.prestigeFactor).toLong()
            val effectiveWeeklyPackage = cur.offeredWageEur + (cur.signingBonusEur / 52L)
            val wageRatio = effectiveWeeklyPackage.toDouble() / requiredWage.toDouble().coerceAtLeast(1.0)

            if (wageRatio >= 0.94) {
                viewModelScope.launch {
                    repository.signManagerTransfer(
                        player = cur.target,
                        totalFeeEur = totalCost,
                        negotiatedWageEur = cur.offeredWageEur
                    )
                        .onSuccess {
                            _negotiation.value = cur.copy(
                                accepted = true,
                                statusText = "تم التوقيع رسمياً! انضم ${cur.target.name} بعقد ${cur.contractYears} سنوات (${cur.squadRole.titleAr}) وراتب ${formatEuroValue(cur.offeredWageEur)}/أسبوع."
                            )
                        }
                        .onFailure {
                            _negotiation.value = cur.copy(statusText = "تعذر تسجيل العقد في قاعدة البيانات.")
                        }
                }
            } else if (wageRatio >= 0.76) {
                val suggestedWage = ((cur.offeredWageEur + requiredWage) / 2L)
                _negotiation.value = cur.copy(
                    statusText = "وكيل اللاعب: العرض يحتاج تحسين! يطلب اللاعب راتباً يقارب ${formatEuroValue(suggestedWage)}/أسبوع أو زيادة مكافأة التوقيع."
                )
            } else {
                _negotiation.value = cur.copy(
                    collapsed = true,
                    statusText = "انسحب اللاعب ووكيله من طاولة المفاوضات بسبب ضعف الراتب المعروض!"
                )
            }
        }
    }

    fun dismissNegotiation() {
        _negotiation.value = null
    }

    fun sellManagerPlayer(player: ManagerPlayer, career: CareerState) {
        val window = transferWindowForMonth(career.currentMonth)
        if (!window.open) {
            _statusBanner.value = "البيع متاح فقط خلال سوق الانتقالات الصيفية أو الشتوية!"
            return
        }
        val salePrice = (player.marketValueEur * 1.05).toLong()
        viewModelScope.launch {
            repository.sellManagerPlayer(player.id, salePrice)
                .onSuccess {
                    _statusBanner.value = "تم بيع ${player.name} مقابل ${formatEuroValue(salePrice)}"
                }
        }
    }

    fun scoutYouthPlayer(region: String, career: CareerState) {
        val scoutCost = 1_500_000L
        if (career.transferBudgetEur < scoutCost) {
            _statusBanner.value = "تحتاج €1.5M لإرسال كشاف المواهب إلى $region"
            return
        }
        val prospect = FootballCatalog.generateYouthProspect(currentUserId, region)
        viewModelScope.launch {
            repository.updateCareerFields(
                mapOf("transferBudgetEur" to career.transferBudgetEur - scoutCost)
            ).onSuccess {
                repository.addYouthProspect(prospect)
                    .onSuccess {
                        _statusBanner.value = "تم اكتشاف موهبة شابة: ${prospect.name} (${prospect.ovr} OVR | بوتنشال ${prospect.potMin}-${prospect.potMax})"
                    }
            }
        }
    }

    fun trainYouth(prospect: YouthProspect) {
        viewModelScope.launch {
            repository.trainYouthProspect(prospect)
                .onSuccess {
                    _statusBanner.value = "تطور ${prospect.name} في تدريبات فريق الشباب! (+2 OVR)"
                }
        }
    }

    fun promoteYouth(prospect: YouthProspect) {
        if (prospect.age < 16) {
            _statusBanner.value = "يجب أن يبلغ اللاعب 16 عاماً للترقية للفريق الأول"
            return
        }
        viewModelScope.launch {
            repository.promoteYouthProspect(prospect)
                .onSuccess {
                    _statusBanner.value = "تم تصعيد ${prospect.name} من فريق الشباب إلى الفريق الأول!"
                }
        }
    }
}
