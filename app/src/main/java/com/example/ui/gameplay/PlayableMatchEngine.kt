package com.example.ui.gameplay

import com.example.data.FcIqTactic
import com.example.data.LiveEventDef
import com.example.data.VsaChanceType
import com.example.ui.MatchStance
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class MatchCameraMode(val titleAr: String) {
    PRO_3D("3D خلف اللاعب"),
    BROADCAST_3D("3D تلفزيوني"),
    WIDE_3D("3D بانوراما")
}

data class PitchPlayer(
    val id: Int,
    val name: String,
    val number: Int,
    val isHome: Boolean,
    val isGk: Boolean,
    val homeX: Float,
    val homeY: Float,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingX: Float = 0f,
    val facingY: Float = if (isHome) -1f else 1f,
    val stamina: Float = 1f,
    val skillTimer: Float = 0f,
    val tackleCooldown: Float = 0f,
    val stridePhase: Float = 0f,
    val diveDir: Float = 0f,
    val diveTimer: Float = 0f
)

data class PitchBall(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val z: Float = 0f,   // Height in meters (0f = on turf, 2.65f = crossbar)
    val vz: Float = 0f,  // Vertical velocity in m/s
    val spinX: Float = 0f, // Lateral curve/finesse swerve
    val ownerTeam: Int = 0, // 0 = home, 1 = away, -1 = loose
    val ownerIndex: Int = 10,
    val lastTouchHomeIndex: Int = 10
)

data class MatchGameplayStats(
    val homeShots: Int = 0,
    val homeShotsOnTarget: Int = 0,
    val awayShots: Int = 0,
    val passesCompleted: Int = 0,
    val tacklesWon: Int = 0,
    val skillsPerformed: Int = 0,
    val homePossessionTicks: Int = 1,
    val totalTicks: Int = 1,
    val scorers: List<String> = emptyList()
) {
    val homePossessionPct: Int
        get() = ((homePossessionTicks * 100f) / totalTicks.coerceAtLeast(1)).toInt().coerceIn(20, 80)
}

data class PenaltyChallengeState(
    val active: Boolean = false,
    val keeperGuessCol: Int = 1, // 0 = left, 1 = center, 2 = right
    val resultMessage: String? = null
)

data class PlayableMatchState(
    val titleAr: String,
    val homeClub: String,
    val awayClub: String,
    val homeOvr: Int,
    val awayOvr: Int,
    val eventDef: LiveEventDef? = null,
    val isManagerLeagueMatch: Boolean = false,
    val isPlayerCareerMatch: Boolean = false,
    val isRivalsMatch: Boolean = false,
    val isChampionsMatch: Boolean = false,
    val isVsaMode: Boolean = false,
    val fcIqTactic: FcIqTactic = FcIqTactic.BUILD_UP,
    val vsaChanceLabel: String? = null,
    val vsaAiScoreTimer: Float = 9.5f,
    val activePlayStyle: String? = null,
    val playStyleTimer: Float = 0f,
    val xpEarned: Int = 0,
    val rpEarned: Int = 0,
    val proPlayerName: String = "",
    val elapsedSeconds: Float = 0f,
    val matchDurationSeconds: Float = 75f,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val stance: MatchStance = MatchStance.BALANCED,
    val cameraMode: MatchCameraMode = MatchCameraMode.PRO_3D,
    val players: List<PitchPlayer> = emptyList(),
    val ball: PitchBall = PitchBall(),
    val controlledHomeIndex: Int = 10,
    val camFocusX: Float = 0.5f,
    val camFocusY: Float = 0.54f,
    val goalBannerText: String? = null,
    val goalFlashTimer: Float = 0f,
    val commentaryBanner: String = "صافرة البداية! مرر الكرة، انطلق بالسبرينت، وسدد في الزاوية",
    val stats: MatchGameplayStats = MatchGameplayStats(),
    val penalty: PenaltyChallengeState = PenaltyChallengeState(),
    val paused: Boolean = false,
    val finished: Boolean = false,
    val rewardsClaimed: Boolean = false
) {
    val displayMinute: Int
        get() = ((elapsedSeconds / matchDurationSeconds) * 90f).toInt().coerceIn(0, 90)
}

object PlayableMatchEngine {

    private const val GRAVITY_MPS2 = 16.5f
    private const val CROSSBAR_HEIGHT_M = 2.65f
    private const val GOAL_LEFT_X = 0.392f
    private const val GOAL_RIGHT_X = 0.608f

    fun createInitialPlayers(
        homeNames: List<String>,
        awayNames: List<String> = emptyList(),
        proName: String? = null
    ): List<PitchPlayer> {
        val defaultHomeLabels = listOf(
            "الحارس", "ظهير أيسر", "مدافع", "صخرة", "ظهير أيمن",
            "محور", "وسط", "مايسترو", "جناح أيسر", "جناح أيمن", "الهداف"
        )
        val homeNumbers = listOf(1, 3, 4, 5, 2, 6, 8, 14, 11, 7, 10)
        val safeHome = List(11) { idx ->
            if (idx == 10 && !proName.isNullOrBlank()) proName
            else homeNames.getOrNull(idx)?.substringBefore(" ")?.ifBlank { defaultHomeLabels[idx] }
                ?: defaultHomeLabels[idx]
        }

        val homeFormation = listOf(
            PitchPlayer(0, safeHome[0], homeNumbers[0], true, true, 0.50f, 0.94f, 0.50f, 0.94f),
            PitchPlayer(1, safeHome[1], homeNumbers[1], true, false, 0.18f, 0.78f, 0.18f, 0.78f),
            PitchPlayer(2, safeHome[2], homeNumbers[2], true, false, 0.38f, 0.81f, 0.38f, 0.81f),
            PitchPlayer(3, safeHome[3], homeNumbers[3], true, false, 0.62f, 0.81f, 0.62f, 0.81f),
            PitchPlayer(4, safeHome[4], homeNumbers[4], true, false, 0.82f, 0.78f, 0.82f, 0.78f),
            PitchPlayer(5, safeHome[5], homeNumbers[5], true, false, 0.50f, 0.68f, 0.50f, 0.68f),
            PitchPlayer(6, safeHome[6], homeNumbers[6], true, false, 0.31f, 0.59f, 0.31f, 0.59f),
            PitchPlayer(7, safeHome[7], homeNumbers[7], true, false, 0.69f, 0.59f, 0.69f, 0.59f),
            PitchPlayer(8, safeHome[8], homeNumbers[8], true, false, 0.21f, 0.53f, 0.21f, 0.53f),
            PitchPlayer(9, safeHome[9], homeNumbers[9], true, false, 0.79f, 0.53f, 0.79f, 0.53f),
            PitchPlayer(10, safeHome[10], homeNumbers[10], true, false, 0.50f, 0.52f, 0.50f, 0.52f)
        )

        val defaultAwayLabels = listOf(
            "حارس", "ظهير", "دفاع", "قلب دفاع", "ظهير",
            "ارتكاز", "وسط", "صانع", "جناح", "جناح", "رأس حربة"
        )
        val awayNumbers = listOf(1, 2, 5, 4, 3, 6, 8, 10, 7, 11, 9)
        val safeAway = List(11) { idx ->
            awayNames.getOrNull(idx)?.substringBefore(" ")?.ifBlank { defaultAwayLabels[idx] }
                ?: defaultAwayLabels[idx]
        }

        val awayFormation = listOf(
            PitchPlayer(11, safeAway[0], awayNumbers[0], false, true, 0.50f, 0.06f, 0.50f, 0.06f),
            PitchPlayer(12, safeAway[1], awayNumbers[1], false, false, 0.18f, 0.21f, 0.18f, 0.21f),
            PitchPlayer(13, safeAway[2], awayNumbers[2], false, false, 0.38f, 0.19f, 0.38f, 0.19f),
            PitchPlayer(14, safeAway[3], awayNumbers[3], false, false, 0.62f, 0.19f, 0.62f, 0.19f),
            PitchPlayer(15, safeAway[4], awayNumbers[4], false, false, 0.82f, 0.21f, 0.82f, 0.21f),
            PitchPlayer(16, safeAway[5], awayNumbers[5], false, false, 0.50f, 0.31f, 0.50f, 0.31f),
            PitchPlayer(17, safeAway[6], awayNumbers[6], false, false, 0.32f, 0.39f, 0.32f, 0.39f),
            PitchPlayer(18, safeAway[7], awayNumbers[7], false, false, 0.68f, 0.39f, 0.68f, 0.39f),
            PitchPlayer(19, safeAway[8], awayNumbers[8], false, false, 0.22f, 0.45f, 0.22f, 0.45f),
            PitchPlayer(20, safeAway[9], awayNumbers[9], false, false, 0.78f, 0.45f, 0.78f, 0.45f),
            PitchPlayer(21, safeAway[10], awayNumbers[10], false, false, 0.50f, 0.45f, 0.50f, 0.45f)
        )

        return homeFormation + awayFormation
    }

    fun step(
        state: PlayableMatchState,
        dt: Float,
        joyX: Float,
        joyY: Float,
        sprinting: Boolean,
        pressing: Boolean = false
    ): PlayableMatchState {
        if (state.paused || state.finished || state.penalty.active) return state

        if (state.goalFlashTimer > 0f) {
            val nextFlash = (state.goalFlashTimer - dt).coerceAtLeast(0f)
            return if (nextFlash <= 0f) {
                resetAfterGoal(state.copy(goalFlashTimer = 0f, goalBannerText = null))
            } else {
                state.copy(goalFlashTimer = nextFlash)
            }
        }

        val nextElapsed = state.elapsedSeconds + dt
        val homeSpeedBoost = 1f + ((state.homeOvr - 78) * 0.008f).coerceIn(-0.08f, 0.17f)
        val awaySpeedBoost = 1f + ((state.awayOvr - 78) * 0.008f).coerceIn(-0.08f, 0.17f)
        val stanceYOffset = when (state.stance) {
            MatchStance.ATTACKING -> -0.11f
            MatchStance.BALANCED -> 0f
            MatchStance.DEFENSIVE -> 0.10f
        } + state.fcIqTactic.lineShiftY

        var ball = state.ball
        var controlledIdx = state.controlledHomeIndex
        var stats = state.stats
        var commentary = state.commentaryBanner
        var homeGoals = state.homeGoals
        var awayGoals = state.awayGoals
        var goalBanner: String? = null
        var goalFlash = 0f
        var penalty = state.penalty
        var nextPlayStyleTimer = (state.playStyleTimer - dt).coerceAtLeast(0f)
        var nextPlayStyle = if (nextPlayStyleTimer <= 0f) null else state.activePlayStyle
        var nextXp = state.xpEarned
        var nextVsaTimer = state.vsaAiScoreTimer
        var nextVsaLabel = state.vsaChanceLabel

        // FC Mobile VS Attack live opponent background scoring ticker
        if (state.isVsaMode) {
            nextVsaTimer -= dt
            if (nextVsaTimer <= 0f) {
                val aiChance = 0.56f + ((state.awayOvr - state.homeOvr) * 0.015f).coerceIn(-0.18f, 0.22f)
                if (Random.nextFloat() < aiChance) {
                    awayGoals++
                    commentary = "VSA مباشر: ${state.awayClub} سجل هدفاً! رد بسرعة!"
                }
                nextVsaTimer = Random.nextFloat() * 4.5f + 7.2f
            }
        }

        val updatedPlayers = state.players.toMutableList()
        val joyMag = hypot(joyX, joyY)

        // Update all 22 players in realistic pitch space
        for (i in updatedPlayers.indices) {
            val p = updatedPlayers[i]
            val nextCool = (p.tackleCooldown - dt).coerceAtLeast(0f)
            val nextSkill = (p.skillTimer - dt).coerceAtLeast(0f)
            val nextDiveTimer = (p.diveTimer - dt).coerceAtLeast(0f)
            val nextDiveDir = if (nextDiveTimer <= 0f) 0f else p.diveDir

            if (p.isHome && i == controlledIdx) {
                val autoPress = pressing && ball.ownerTeam != 0 && joyMag <= 0.15f
                val activeSprint = (sprinting || (pressing && ball.ownerTeam != 0)) && p.stamina > 0.06f
                val staminaFactor = 0.80f + p.stamina * 0.20f
                val maxSpeed = 0.31f * homeSpeedBoost * staminaFactor *
                    (if (activeSprint) 1.38f else 1f) *
                    (if (nextSkill > 0f) 1.24f else 1f)

                val (dirX, dirY, inputStrength) = if (autoPress) {
                    val dx = ball.x - p.x
                    val dy = ball.y - p.y
                    val d = hypot(dx, dy).coerceAtLeast(0.001f)
                    Triple(dx / d, dy / d, 1f)
                } else if (joyMag > 0.06f) {
                    val norm = joyMag.coerceAtLeast(1f)
                    Triple(joyX / norm, joyY / norm, joyMag.coerceIn(0.25f, 1f))
                } else {
                    Triple(0f, 0f, 0f)
                }

                val targetVx = dirX * maxSpeed * inputStrength
                val targetVy = dirY * maxSpeed * inputStrength
                val blend = (dt * (if (inputStrength > 0.05f) 16.5f else 12.0f)).coerceIn(0f, 1f)
                val newVx = p.vx + (targetVx - p.vx) * blend
                val newVy = p.vy + (targetVy - p.vy) * blend

                val newX = (p.x + newVx * dt).coerceIn(0.035f, 0.965f)
                val newY = (p.y + newVy * dt).coerceIn(0.035f, 0.965f)
                val newStamina = if (activeSprint && inputStrength > 0.15f) {
                    (p.stamina - dt * 0.17f).coerceAtLeast(0f)
                } else {
                    (p.stamina + dt * 0.15f).coerceAtMost(1f)
                }
                val actualSpeed = hypot(newVx, newVy)
                val strideInc = if (actualSpeed > 0.03f) dt * (actualSpeed * 42f) else 0f

                updatedPlayers[i] = p.copy(
                    x = newX,
                    y = newY,
                    vx = newVx,
                    vy = newVy,
                    facingX = if (inputStrength > 0.10f) dirX else p.facingX,
                    facingY = if (inputStrength > 0.10f) dirY else p.facingY,
                    stamina = newStamina,
                    skillTimer = nextSkill,
                    tackleCooldown = nextCool,
                    diveTimer = nextDiveTimer,
                    diveDir = nextDiveDir,
                    stridePhase = (p.stridePhase + strideInc) % 6.283f
                )
            } else if (p.isGk) {
                val boxDanger = if (p.isHome) ball.y > 0.72f else ball.y < 0.28f
                val targetX = ball.x.coerceIn(0.40f, 0.60f)
                val targetY = if (p.isHome) {
                    if (boxDanger) 0.922f else 0.945f
                } else {
                    if (boxDanger) 0.078f else 0.055f
                }
                val dx = targetX - p.x
                val dy = targetY - p.y
                val gkSpeed = (if (p.isHome) 0.24f * homeSpeedBoost else 0.24f * awaySpeedBoost) *
                    (if (nextDiveTimer > 0f) 1.35f else 1f)
                val stepX = dx.coerceIn(-gkSpeed * dt, gkSpeed * dt)
                val stepY = dy.coerceIn(-gkSpeed * dt, gkSpeed * dt)
                val strideInc = if (abs(stepX) > 0.001f) dt * 8f else 0f
                updatedPlayers[i] = p.copy(
                    x = p.x + stepX,
                    y = p.y + stepY,
                    vx = stepX / dt.coerceAtLeast(0.01f),
                    vy = stepY / dt.coerceAtLeast(0.01f),
                    skillTimer = nextSkill,
                    tackleCooldown = nextCool,
                    diveTimer = nextDiveTimer,
                    diveDir = nextDiveDir,
                    stridePhase = (p.stridePhase + strideInc) % 6.283f
                )
            } else if (p.isHome) {
                // Intelligent teammate positioning: forward runs in attack, compact block in defense
                val aiPressBoost = if (ball.ownerTeam != 0 && isClosestOnTeam(updatedPlayers, i, ball.x, ball.y, true)) {
                    state.fcIqTactic.aiPressMultiplier
                } else 1f
                val target = if (ball.ownerTeam == 0) {
                    val isForwardLine = i >= 8
                    val isMidfield = i in 5..7
                    val attackPush = when {
                        isForwardLine -> state.fcIqTactic.attackPushBonus - 0.10f
                        isMidfield -> state.fcIqTactic.attackPushBonus
                        else -> state.fcIqTactic.attackPushBonus + 0.07f
                    }
                    val flankShift = (ball.x - 0.5f) * 0.28f
                    val wingerCutIn = if ((i == 8 || i == 9) && ball.y < 0.55f) {
                        if (i == 8) 0.06f else -0.06f
                    } else 0f
                    Pair(
                        (p.homeX + flankShift + wingerCutIn).coerceIn(0.08f, 0.92f),
                        (p.homeY + stanceYOffset + attackPush).coerceIn(0.11f, 0.87f)
                    )
                } else if (isClosestOnTeam(updatedPlayers, i, ball.x, ball.y, true) && i != controlledIdx) {
                    // Teammate AI presses carrier scaled by FC IQ tactic
                    val containX = ball.x + (0.5f - ball.x) * 0.12f
                    val containY = (ball.y + 0.03f).coerceAtMost(0.90f)
                    Pair(containX, containY)
                } else {
                    val shiftY = ((ball.y - 0.5f) * 0.24f + stanceYOffset)
                    Pair(
                        (p.homeX + (ball.x - 0.5f) * 0.24f).coerceIn(0.08f, 0.92f),
                        (p.homeY + shiftY).coerceIn(0.14f, 0.89f)
                    )
                }
                updatedPlayers[i] = moveToward(
                    p, target.first, target.second,
                    0.235f * homeSpeedBoost * aiPressBoost, dt, nextSkill, nextCool, nextDiveTimer, nextDiveDir
                )
            } else {
                // Intelligent Opponent AI
                val isCarrier = ball.ownerTeam == 1 && ball.ownerIndex == i
                val isClosestDef = ball.ownerTeam != 1 && isClosestOnTeam(updatedPlayers, i, ball.x, ball.y, false)
                val target = when {
                    isCarrier -> {
                        val nearestHome = updatedPlayers.filter { it.isHome && !it.isGk }
                            .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
                        val evadeX = if (nearestHome != null && hypot(nearestHome.x - p.x, nearestHome.y - p.y) < 0.12f) {
                            if (nearestHome.x > p.x) (p.x - 0.14f).coerceAtLeast(0.18f) else (p.x + 0.14f).coerceAtMost(0.82f)
                        } else {
                            p.x + (0.5f - p.x) * 0.35f
                        }
                        Pair(evadeX, 0.89f)
                    }
                    isClosestDef -> Pair(ball.x, ball.y)
                    else -> Pair(
                        (p.homeX + (ball.x - 0.5f) * 0.28f).coerceIn(0.08f, 0.92f),
                        (p.homeY + (ball.y - 0.45f) * 0.30f).coerceIn(0.10f, 0.85f)
                    )
                }
                updatedPlayers[i] = moveToward(
                    p, target.first, target.second,
                    0.215f * awaySpeedBoost, dt, nextSkill, nextCool, nextDiveTimer, nextDiveDir
                )
            }
        }

        // Active Auto-Press Tackle when player holds PRESS button
        if (pressing && ball.ownerTeam != 0 && controlledIdx in updatedPlayers.indices) {
            val defender = updatedPlayers[controlledIdx]
            if (defender.tackleCooldown <= 0f && hypot(defender.x - ball.x, defender.y - ball.y) < 0.044f) {
                if (ball.ownerTeam == 1 && ball.ownerIndex in updatedPlayers.indices) {
                    updatedPlayers[ball.ownerIndex] = updatedPlayers[ball.ownerIndex].copy(tackleCooldown = 1.0f)
                }
                updatedPlayers[controlledIdx] = defender.copy(tackleCooldown = 0.4f)
                ball = ball.copy(
                    ownerTeam = 0,
                    ownerIndex = controlledIdx,
                    lastTouchHomeIndex = controlledIdx,
                    vx = 0f,
                    vy = 0f,
                    z = 0f,
                    vz = 0f,
                    spinX = 0f
                )
                stats = stats.copy(tacklesWon = stats.tacklesWon + 1)
                nextXp += 35
                nextPlayStyle = "ANTICIPATE+"
                nextPlayStyleTimer = 1.2f
                commentary = "ANTICIPATE+ • افتكاك نظيف من ${defender.name}!"
            }
        }

        // AI Opponent Build-up Passing & Finishing
        if (ball.ownerTeam == 1 && ball.ownerIndex in updatedPlayers.indices) {
            val carrier = updatedPlayers[ball.ownerIndex]
            val aiPassSkill = (1.6f + (state.awayOvr - 75) * 0.06f).coerceIn(1.0f, 3.2f)
            if (carrier.y > 0.70f && Random.nextFloat() < dt * 1.55f) {
                val spread = (0.18f - ((state.awayOvr - 75) * 0.004f)).coerceIn(0.07f, 0.16f)
                val aimX = 0.5f + (Random.nextFloat() - 0.5f) * spread * 2f
                val dx = aimX - carrier.x
                val dy = 0.98f - carrier.y
                val len = hypot(dx, dy).coerceAtLeast(0.01f)
                val shotSpd = 0.78f + (state.awayOvr - 75).coerceAtLeast(0) * 0.008f
                ball = ball.copy(
                    vx = (dx / len) * shotSpd,
                    vy = (dy / len) * shotSpd,
                    z = 0.16f,
                    vz = 3.2f + Random.nextFloat() * 1.6f,
                    spinX = (0.5f - aimX) * 0.25f,
                    ownerTeam = -1,
                    ownerIndex = -1
                )
                // Trigger Home GK Dive animation
                updatedPlayers[0] = updatedPlayers[0].copy(
                    diveDir = if (aimX >= updatedPlayers[0].x) 1f else -1f,
                    diveTimer = 0.65f
                )
                stats = stats.copy(awayShots = stats.awayShots + 1)
                commentary = "تسديدة خطيرة من ${carrier.name} (${state.awayClub})!"
            } else {
                val nearestHome = updatedPlayers.filter { it.isHome && !it.isGk }
                    .minByOrNull { hypot(it.x - carrier.x, it.y - carrier.y) }
                val pressured = nearestHome != null && hypot(nearestHome.x - carrier.x, nearestHome.y - carrier.y) < 0.088f
                val shouldProgress = carrier.isGk || (pressured && Random.nextFloat() < dt * aiPassSkill)
                if (shouldProgress) {
                    val mate = updatedPlayers
                        .filter { !it.isHome && !it.isGk && it.id != carrier.id }
                        .maxByOrNull { it.y - hypot(it.x - carrier.x, it.y - carrier.y) * 0.35f }
                    if (mate != null) {
                        val dx = mate.x - carrier.x
                        val dy = mate.y - carrier.y
                        val len = hypot(dx, dy).coerceAtLeast(0.01f)
                        updatedPlayers[ball.ownerIndex] = carrier.copy(tackleCooldown = 0.35f)
                        ball = ball.copy(
                            vx = (dx / len) * 0.58f,
                            vy = (dy / len) * 0.58f,
                            z = 0.08f,
                            vz = 1.4f,
                            spinX = 0f,
                            ownerTeam = -1,
                            ownerIndex = -1
                        )
                    }
                }
            }
        }

        // Ball Physics, Dribbling Stride, Goalpost Clangs, Goal Kicks & 3D Altitude
        if (ball.ownerTeam >= 0 && ball.ownerIndex in updatedPlayers.indices) {
            val carrier = updatedPlayers[ball.ownerIndex]
            val dribbleSpeed = hypot(carrier.vx, carrier.vy)
            val touchDist = if (dribbleSpeed > 0.30f) 0.023f else 0.016f
            val bobOffset = abs(sin(carrier.stridePhase)) * 0.005f
            ball = ball.copy(
                x = (carrier.x + carrier.facingX * (touchDist + bobOffset)).coerceIn(0.03f, 0.97f),
                y = (carrier.y + carrier.facingY * (touchDist + bobOffset)).coerceIn(0.03f, 0.97f),
                vx = carrier.vx,
                vy = carrier.vy,
                z = 0f,
                vz = 0f,
                spinX = 0f
            )

            // AI Defender Challenge on User Carrier
            if (ball.ownerTeam == 0 && carrier.skillTimer <= 0f) {
                val tackler = updatedPlayers.firstOrNull { opp ->
                    !opp.isHome && !opp.isGk && opp.tackleCooldown <= 0f &&
                        hypot(opp.x - ball.x, opp.y - ball.y) < 0.036f
                }
                if (tackler != null && Random.nextFloat() < dt * (2.3f + (state.awayOvr - state.homeOvr) * 0.07f)) {
                    if (carrier.y < 0.19f && carrier.x in 0.25f..0.75f && Random.nextFloat() < 0.36f) {
                        penalty = PenaltyChallengeState(
                            active = true,
                            keeperGuessCol = Random.nextInt(3),
                            resultMessage = null
                        )
                        commentary = "ضربة جزاء لصالح ${state.homeClub}! اختر زاوية التصويب!"
                    } else {
                        val tIdx = updatedPlayers.indexOf(tackler)
                        updatedPlayers[ball.ownerIndex] = carrier.copy(tackleCooldown = 0.95f)
                        ball = ball.copy(ownerTeam = 1, ownerIndex = tIdx)
                        commentary = "${tackler.name} يقطع الكرة لصالح ${state.awayClub}!"
                    }
                }
            }
        } else {
            val nextBx = ball.x + ball.vx * dt
            val nextBy = ball.y + ball.vy * dt
            var nextBz = ball.z + ball.vz * dt
            var nextBvz = ball.vz - GRAVITY_MPS2 * dt
            if (nextBz <= 0f) {
                nextBz = 0f
                nextBvz = if (abs(nextBvz) > 1.6f) -nextBvz * 0.45f else 0f
            }

            // Frame-rate independent drag + Magnus swerve
            val drag = exp(-(if (nextBz > 0.06f) 0.55f else 1.65f) * dt)
            var nvx = (ball.vx + ball.spinX * dt * 0.42f) * drag
            var nvy = ball.vy * drag
            var clampedX = nextBx
            var clampedY = nextBy
            var nextSpinX = ball.spinX * exp(-1.2f * dt)

            val inGoalMouthX = nextBx in GOAL_LEFT_X..GOAL_RIGHT_X
            val nearPostX = (abs(nextBx - GOAL_LEFT_X) < 0.015f || abs(nextBx - GOAL_RIGHT_X) < 0.015f)
            val underCrossbar = nextBz <= CROSSBAR_HEIGHT_M

            if (nextBy <= 0.028f && inGoalMouthX && underCrossbar) {
                homeGoals++
                nextXp += 140
                val scorer = updatedPlayers.getOrNull(ball.lastTouchHomeIndex)?.name ?: "الهداف"
                goalBanner = "جوووووول! $scorer ⚽🔥"
                goalFlash = if (state.isVsaMode) 1.05f else 1.55f
                commentary = if (state.isVsaMode) "VSA هدف سريع بتوقيع $scorer! (+140 XP)" else "هدف عالمي لـ ${state.homeClub} بتوقيع $scorer! (+140 XP)"
                stats = stats.copy(scorers = stats.scorers + scorer)
            } else if (nextBy >= 0.972f && inGoalMouthX && underCrossbar) {
                awayGoals++
                goalBanner = "هدف لـ ${state.awayClub}!"
                goalFlash = 1.4f
                commentary = "سجل ${state.awayClub} هدفاً في شباكك!"
            } else if ((nextBy <= 0.032f || nextBy >= 0.968f) && nearPostX && nextBz <= CROSSBAR_HEIGHT_M + 0.15f) {
                // Goalpost clang rebound!
                clampedY = if (nextBy <= 0.032f) 0.038f else 0.962f
                nvy = -nvy * 0.58f
                nvx = (Random.nextFloat() - 0.5f) * 0.34f
                nextBvz = 2.1f
                commentary = "يا الله! الكرة ترتطم بالقائم!"
                ball = ball.copy(x = clampedX, y = clampedY, vx = nvx, vy = nvy, z = nextBz, vz = nextBvz, spinX = 0f)
            } else if (nextBy <= 0.020f || nextBy >= 0.980f) {
                if (state.isVsaMode) {
                    val vsaReset = spawnNextVsaChance(state.copy(players = updatedPlayers, homeGoals = homeGoals, awayGoals = awayGoals, elapsedSeconds = nextElapsed))
                    return vsaReset.copy(
                        stats = stats,
                        xpEarned = nextXp,
                        commentaryBanner = if (inGoalMouthX && !underCrossbar) "عالية! هجمة VSA جديدة فوراً" else "ضاعت الفرصة! هجمة VSA جديدة!"
                    )
                }
                // Realistic Goal Kick restart instead of invisible back wall bounce!
                val isAwayEnd = nextBy <= 0.020f
                val gkIdx = if (isAwayEnd) 11 else 0
                val gk = updatedPlayers[gkIdx]
                val resetY = if (isAwayEnd) 0.075f else 0.925f
                updatedPlayers[gkIdx] = gk.copy(x = 0.50f, y = resetY, diveTimer = 0f)
                ball = PitchBall(
                    x = 0.50f,
                    y = resetY,
                    vx = 0f,
                    vy = 0f,
                    z = 0f,
                    vz = 0f,
                    spinX = 0f,
                    ownerTeam = if (isAwayEnd) 1 else 0,
                    ownerIndex = gkIdx,
                    lastTouchHomeIndex = ball.lastTouchHomeIndex
                )
                if (!isAwayEnd) controlledIdx = 0
                commentary = if (inGoalMouthX && !underCrossbar) "تسديدة تعلو العارضة! ضربة مرمى" else "خارج المرمى — ضربة مرمى"
            } else {
                if (clampedX < 0.035f) {
                    clampedX = 0.035f; nvx = abs(nvx) * 0.55f
                } else if (clampedX > 0.965f) {
                    clampedX = 0.965f; nvx = -abs(nvx) * 0.55f
                }

                // Pickup / Goalkeeper Diving Save check
                val speed = hypot(nvx, nvy)
                var picked = false
                if (nextBz < 2.35f) {
                    for (idx in updatedPlayers.indices) {
                        val p = updatedPlayers[idx]
                        if (p.tackleCooldown > 0f) continue
                        val dist = hypot(p.x - clampedX, p.y - clampedY)
                        val gkDiveBonus = if (p.isGk && p.diveTimer > 0f) 0.022f else 0f
                        val catchRadius = if (p.isGk) 0.056f + gkDiveBonus else 0.046f
                        if (dist < catchRadius && (p.isGk || (speed < 0.94f && nextBz < 1.45f))) {
                            if (p.isGk && state.isVsaMode && !p.isHome) {
                                // In VSA mode, GK save immediately advances to next chance
                                val vsaReset = spawnNextVsaChance(
                                    state.copy(players = updatedPlayers, homeGoals = homeGoals, awayGoals = awayGoals, elapsedSeconds = nextElapsed)
                                )
                                return vsaReset.copy(
                                    stats = stats,
                                    xpEarned = nextXp,
                                    commentaryBanner = "تصدي من ${p.name}! هجمة VSA جديدة فوراً"
                                )
                            }
                            if (p.isGk && speed > 0.44f) {
                                // Realistic parried save
                                commentary = "تصدي عالمي من الحارس ${p.name}!"
                                val clearDir = if (p.isHome) -1f else 1f
                                nvx = (if (clampedX > 0.5f) 0.26f else -0.26f) + (Random.nextFloat() - 0.5f) * 0.14f
                                nvy = clearDir * 0.46f
                                nextBvz = 3.2f
                                nextSpinX = 0f
                                updatedPlayers[idx] = p.copy(
                                    diveDir = if (clampedX >= p.x) 1f else -1f,
                                    diveTimer = 0.55f,
                                    tackleCooldown = 0.35f
                                )
                            } else {
                                ball = ball.copy(
                                    x = clampedX,
                                    y = clampedY,
                                    vx = 0f,
                                    vy = 0f,
                                    z = 0f,
                                    vz = 0f,
                                    spinX = 0f,
                                    ownerTeam = if (p.isHome) 0 else 1,
                                    ownerIndex = idx,
                                    lastTouchHomeIndex = if (p.isHome) idx else ball.lastTouchHomeIndex
                                )
                                if (p.isHome) {
                                    controlledIdx = idx
                                }
                                picked = true
                            }
                            break
                        }
                    }
                }
                if (!picked) {
                    ball = ball.copy(
                        x = clampedX,
                        y = clampedY,
                        vx = nvx,
                        vy = nvy,
                        z = nextBz,
                        vz = nextBvz,
                        spinX = nextSpinX
                    )
                }
            }
        }

        // Smooth Broadcast Camera Tracking
        val targetCamX = (ball.x * 0.72f + 0.5f * 0.28f).coerceIn(0.18f, 0.82f)
        val targetCamY = (ball.y - 0.04f).coerceIn(0.10f, 0.90f)
        val camLerp = (dt * 5.2f).coerceIn(0f, 1f)
        val nextCamX = state.camFocusX + (targetCamX - state.camFocusX) * camLerp
        val nextCamY = state.camFocusY + (targetCamY - state.camFocusY) * camLerp

        stats = stats.copy(
            homePossessionTicks = stats.homePossessionTicks + if (ball.ownerTeam == 0) 1 else 0,
            totalTicks = stats.totalTicks + 1
        )

        val finished = nextElapsed >= state.matchDurationSeconds
        val rpLive = if (homeGoals > awayGoals) 185 + homeGoals * 35 else if (homeGoals == awayGoals) 85 else 35
        return state.copy(
            elapsedSeconds = nextElapsed.coerceAtMost(state.matchDurationSeconds),
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            players = updatedPlayers,
            ball = ball,
            controlledHomeIndex = controlledIdx,
            camFocusX = nextCamX,
            camFocusY = nextCamY,
            goalBannerText = goalBanner,
            goalFlashTimer = goalFlash,
            commentaryBanner = commentary,
            activePlayStyle = nextPlayStyle,
            playStyleTimer = nextPlayStyleTimer,
            xpEarned = nextXp,
            rpEarned = rpLive,
            vsaAiScoreTimer = nextVsaTimer,
            vsaChanceLabel = nextVsaLabel,
            stats = stats,
            penalty = penalty,
            finished = finished
        )
    }

    fun intendedPassTarget(
        state: PlayableMatchState,
        joyX: Float = 0f,
        joyY: Float = 0f
    ): Int? {
        val ball = state.ball
        if (ball.ownerTeam != 0 || ball.ownerIndex !in state.players.indices) return null
        val passer = state.players[ball.ownerIndex]
        val mates = state.players.mapIndexedNotNull { idx, p ->
            if (p.isHome && idx != ball.ownerIndex) idx to p else null
        }
        if (mates.isEmpty()) return null

        val jMag = hypot(joyX, joyY)
        val aimX = if (jMag > 0.16f) joyX / jMag else passer.facingX
        val aimY = if (jMag > 0.16f) joyY / jMag else passer.facingY

        return mates.maxByOrNull { (_, mate) ->
            val dx = mate.x - passer.x
            val dy = mate.y - passer.y
            val dist = hypot(dx, dy).coerceAtLeast(0.01f)
            val dot = (dx / dist) * aimX + (dy / dist) * aimY
            dot * 1.35f - dist * 0.45f
        }?.first
    }

    fun performPass(
        state: PlayableMatchState,
        throughBall: Boolean,
        joyX: Float = 0f,
        joyY: Float = 0f
    ): PlayableMatchState {
        val ball = state.ball
        if (ball.ownerTeam != 0 || ball.ownerIndex !in state.players.indices) return state
        val passer = state.players[ball.ownerIndex]
        val mates = state.players.mapIndexedNotNull { idx, p ->
            if (p.isHome && idx != ball.ownerIndex) idx to p else null
        }
        if (mates.isEmpty()) return state

        val jMag = hypot(joyX, joyY)
        val aimX = if (jMag > 0.16f) joyX / jMag else passer.facingX
        val aimY = if (jMag > 0.16f) joyY / jMag else passer.facingY

        val best = mates.maxByOrNull { (_, mate) ->
            val dx = mate.x - passer.x
            val dy = mate.y - passer.y
            val dist = hypot(dx, dy).coerceAtLeast(0.01f)
            val dot = (dx / dist) * aimX + (dy / dist) * aimY
            val forwardBonus = if (throughBall && !mate.isGk) (passer.y - mate.y) * 1.15f else 0f
            dot * 1.35f + forwardBonus - dist * 0.40f
        } ?: return state

        val (targetIdx, targetPlayer) = best
        val leadX = if (throughBall) (targetPlayer.x + targetPlayer.vx * 0.25f).coerceIn(0.06f, 0.94f) else targetPlayer.x
        val leadY = if (throughBall) (targetPlayer.y - 0.12f).coerceAtLeast(0.08f) else targetPlayer.y
        val dx = leadX - passer.x
        val dy = leadY - passer.y
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        val passSpeed = if (throughBall) 0.86f else (0.72f + len * 0.32f).coerceAtMost(0.90f)

        val players = state.players.toMutableList()
        players[ball.ownerIndex] = passer.copy(tackleCooldown = 0.32f)

        return state.copy(
            players = players,
            ball = ball.copy(
                vx = (dx / len) * passSpeed,
                vy = (dy / len) * passSpeed,
                z = if (throughBall) 0.22f else 0.04f,
                vz = if (throughBall) 4.2f else 1.0f,
                spinX = 0f,
                ownerTeam = -1,
                ownerIndex = -1,
                lastTouchHomeIndex = ball.ownerIndex
            ),
            controlledHomeIndex = if (!targetPlayer.isGk) targetIdx else state.controlledHomeIndex,
            activePlayStyle = if (throughBall) "INCISIVE PASS+" else state.activePlayStyle,
            playStyleTimer = if (throughBall) 1.15f else state.playStyleTimer,
            xpEarned = state.xpEarned + if (throughBall) 25 else 15,
            stats = state.stats.copy(passesCompleted = state.stats.passesCompleted + 1),
            commentaryBanner = if (throughBall) "INCISIVE PASS+ • بينية قاتلة نحو ${targetPlayer.name}!" else "تمريرة متقنة إلى ${targetPlayer.name}"
        )
    }

    fun performShoot(
        state: PlayableMatchState,
        power: Float,
        aimXOffset: Float,
        finesse: Boolean = false
    ): PlayableMatchState {
        val ball = state.ball
        if (ball.ownerTeam != 0 || ball.ownerIndex !in state.players.indices) return state
        val shooter = state.players[ball.ownerIndex]
        val clampedPower = power.coerceIn(0.25f, 1.0f)
        val greenTimed = !finesse && clampedPower in 0.70f..0.88f
        val overcharged = !finesse && clampedPower > 0.94f

        val targetX = when {
            finesse -> (0.5f + (if (aimXOffset >= 0f) 0.088f else -0.088f)).coerceIn(0.398f, 0.602f)
            greenTimed -> (0.5f + aimXOffset.coerceIn(-1f, 1f) * 0.095f).coerceIn(0.398f, 0.602f)
            else -> (0.5f + aimXOffset.coerceIn(-1f, 1f) * 0.11f + if (overcharged) 0.09f else 0f).coerceIn(0.32f, 0.68f)
        }
        val targetY = 0.015f
        val dx = targetX - shooter.x
        val dy = targetY - shooter.y
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        val speed = when {
            greenTimed -> 1.12f
            finesse -> 0.88f
            else -> 0.68f + clampedPower * 0.44f
        }
        val loftVz = when {
            finesse -> 3.4f
            greenTimed -> 3.1f
            overcharged -> 7.6f
            else -> 2.4f + clampedPower * 3.8f
        }
        val finesseCurl = if (finesse) {
            (if (shooter.x <= 0.5f) -0.62f else 0.62f)
        } else {
            -aimXOffset.coerceIn(-1f, 1f) * 0.30f
        }
        val onTarget = targetX in GOAL_LEFT_X..GOAL_RIGHT_X && !overcharged

        val players = state.players.toMutableList()
        players[ball.ownerIndex] = shooter.copy(tackleCooldown = 0.42f)
        if (players.size > 11) {
            val awayGk = players[11]
            players[11] = awayGk.copy(
                diveDir = if (targetX >= awayGk.x) 1f else -1f,
                diveTimer = 0.65f
            )
        }

        val badge = when {
            finesse -> "FINESSE SHOT+"
            greenTimed -> "GREEN TIMED+"
            clampedPower > 0.88f -> "POWER SHOT+"
            else -> null
        }

        return state.copy(
            players = players,
            ball = ball.copy(
                vx = (dx / len) * speed,
                vy = (dy / len) * speed,
                z = 0.18f,
                vz = loftVz,
                spinX = finesseCurl,
                ownerTeam = -1,
                ownerIndex = -1,
                lastTouchHomeIndex = ball.ownerIndex
            ),
            activePlayStyle = badge ?: state.activePlayStyle,
            playStyleTimer = if (badge != null) 1.5f else state.playStyleTimer,
            xpEarned = state.xpEarned + if (greenTimed || finesse) 30 else 10,
            stats = state.stats.copy(
                homeShots = state.stats.homeShots + 1,
                homeShotsOnTarget = state.stats.homeShotsOnTarget + if (onTarget) 1 else 0
            ),
            commentaryBanner = when {
                finesse -> "FINESSE SHOT+ • تسديدة R2 مقوّسة رائعة من ${shooter.name}!"
                greenTimed -> "GREEN TIMED+ • توقيت أخضر مثالي من ${shooter.name}!"
                overcharged -> "قذيفة عالية فوق المرمى!"
                clampedPower > 0.88f -> "POWER SHOT+ • صاروخية من ${shooter.name}!"
                else -> "تسديدة أرضية خادعة من ${shooter.name}!"
            }
        )
    }

    fun performSkillMove(state: PlayableMatchState): PlayableMatchState {
        val idx = state.controlledHomeIndex
        if (idx !in state.players.indices) return state
        val p = state.players[idx]
        if (p.skillTimer > 0f) return state
        val players = state.players.toMutableList()
        players[idx] = p.copy(
            skillTimer = 0.85f,
            stamina = (p.stamina - 0.10f).coerceAtLeast(0.05f),
            x = (p.x + p.facingX * 0.022f).coerceIn(0.04f, 0.96f),
            y = (p.y + p.facingY * 0.022f).coerceIn(0.04f, 0.96f)
        )
        return state.copy(
            players = players,
            activePlayStyle = "TRICKSTER+",
            playStyleTimer = 1.1f,
            xpEarned = state.xpEarned + 20,
            stats = state.stats.copy(skillsPerformed = state.stats.skillsPerformed + 1),
            commentaryBanner = "TRICKSTER+ • مراوغة ساحرة من ${p.name}!"
        )
    }

    fun performTackleOrSwitch(state: PlayableMatchState, switchOnly: Boolean): PlayableMatchState {
        val ball = state.ball
        val players = state.players.toMutableList()
        if (switchOnly) {
            val closestIdx = players.indices
                .filter { players[it].isHome && !players[it].isGk && it != state.controlledHomeIndex }
                .minByOrNull { hypot(players[it].x - ball.x, players[it].y - ball.y) }
                ?: return state
            return state.copy(controlledHomeIndex = closestIdx)
        }

        val tacklerIdx = state.controlledHomeIndex
        val tackler = players.getOrNull(tacklerIdx) ?: return state
        if (tackler.tackleCooldown > 0f) return state

        val distToBall = hypot(tackler.x - ball.x, tackler.y - ball.y)
        val angle = atan2(ball.y - tackler.y, ball.x - tackler.x)
        val nx = (tackler.x + cos(angle) * 0.048f).coerceIn(0.04f, 0.96f)
        val ny = (tackler.y + sin(angle) * 0.048f).coerceIn(0.04f, 0.96f)
        players[tacklerIdx] = tackler.copy(x = nx, y = ny, tackleCooldown = 0.55f)

        return if (distToBall < 0.098f && ball.ownerTeam != 0) {
            if (ball.ownerTeam == 1 && ball.ownerIndex in players.indices) {
                players[ball.ownerIndex] = players[ball.ownerIndex].copy(tackleCooldown = 1.15f)
            }
            state.copy(
                players = players,
                ball = ball.copy(ownerTeam = 0, ownerIndex = tacklerIdx, lastTouchHomeIndex = tacklerIdx, vx = 0f, vy = 0f, z = 0f, vz = 0f, spinX = 0f),
                stats = state.stats.copy(tacklesWon = state.stats.tacklesWon + 1),
                commentaryBanner = "افتكاك نظيف وحاسم من ${tackler.name}!"
            )
        } else {
            state.copy(players = players)
        }
    }

    fun resolvePenaltyKick(state: PlayableMatchState, chosenCol: Int): PlayableMatchState {
        if (!state.penalty.active) return state
        val scored = chosenCol != state.penalty.keeperGuessCol || Random.nextFloat() < 0.35f
        val taker = state.players.getOrNull(state.controlledHomeIndex)?.name ?: "الهداف"
        return if (scored) {
            state.copy(
                homeGoals = state.homeGoals + 1,
                penalty = PenaltyChallengeState(active = false),
                goalBannerText = "جوووووول من ضربة جزاء! $taker ⚽",
                goalFlashTimer = 1.6f,
                stats = state.stats.copy(
                    homeShots = state.stats.homeShots + 1,
                    homeShotsOnTarget = state.stats.homeShotsOnTarget + 1,
                    scorers = state.stats.scorers + taker
                ),
                commentaryBanner = "$taker يسجل ركلة الجزاء في الزاوية المستحيلة!"
            )
        } else {
            state.copy(
                penalty = PenaltyChallengeState(active = false),
                stats = state.stats.copy(
                    homeShots = state.stats.homeShots + 1,
                    homeShotsOnTarget = state.stats.homeShotsOnTarget + 1
                ),
                commentaryBanner = "الحارس يطير ويتصدى لركلة الجزاء!"
            )
        }
    }

    private fun resetAfterGoal(state: PlayableMatchState): PlayableMatchState {
        if (state.isVsaMode) return spawnNextVsaChance(state)
        val resetPlayers = state.players.map { p ->
            p.copy(x = p.homeX, y = p.homeY, vx = 0f, vy = 0f, skillTimer = 0f, tackleCooldown = 0f, stridePhase = 0f, diveTimer = 0f, diveDir = 0f)
        }
        val kickoffIdx = if (resetPlayers.size > 10) 10 else resetPlayers.lastIndex.coerceAtLeast(0)
        return state.copy(
            players = resetPlayers,
            ball = PitchBall(x = 0.5f, y = 0.5f, z = 0f, vz = 0f, spinX = 0f, ownerTeam = 0, ownerIndex = kickoffIdx, lastTouchHomeIndex = kickoffIdx),
            controlledHomeIndex = kickoffIdx,
            camFocusX = 0.5f,
            camFocusY = 0.5f,
            commentaryBanner = "استئناف اللعب من منتصف الملعب!"
        )
    }

    fun spawnNextVsaChance(state: PlayableMatchState): PlayableMatchState {
        val chance = VsaChanceType.entries.random()
        val spawnX = chance.spawnXRange.start + Random.nextFloat() * (chance.spawnXRange.endInclusive - chance.spawnXRange.start)
        val spawnY = chance.spawnY
        val players = state.players.mapIndexed { idx, p ->
            when {
                idx == 10 -> p.copy(x = spawnX, y = spawnY, vx = 0f, vy = 0f, facingX = 0f, facingY = -1f, tackleCooldown = 0f, skillTimer = 0f)
                idx == 8 -> p.copy(x = (spawnX - 0.16f).coerceAtLeast(0.14f), y = (spawnY + 0.03f).coerceAtMost(0.55f), vx = 0f, vy = 0f)
                idx == 9 -> p.copy(x = (spawnX + 0.16f).coerceAtMost(0.86f), y = (spawnY + 0.03f).coerceAtMost(0.55f), vx = 0f, vy = 0f)
                idx == 11 -> p.copy(x = 0.50f, y = 0.06f, vx = 0f, vy = 0f, diveTimer = 0f)
                idx in 12..15 -> p.copy(x = p.homeX, y = (spawnY - 0.12f).coerceAtLeast(0.12f), vx = 0f, vy = 0f)
                else -> p.copy(x = p.homeX, y = p.homeY, vx = 0f, vy = 0f, tackleCooldown = 0f, diveTimer = 0f)
            }
        }
        return state.copy(
            players = players,
            ball = PitchBall(x = spawnX, y = spawnY - 0.01f, ownerTeam = 0, ownerIndex = 10, lastTouchHomeIndex = 10),
            controlledHomeIndex = 10,
            camFocusX = spawnX,
            camFocusY = spawnY,
            vsaChanceLabel = chance.titleAr,
            commentaryBanner = "هجمة VS Attack: ${chance.titleAr} — سدد بسرعة!"
        )
    }

    private fun isClosestOnTeam(
        players: List<PitchPlayer>,
        candidateIdx: Int,
        bx: Float,
        by: Float,
        isHome: Boolean
    ): Boolean {
        val best = players.indices
            .filter { players[it].isHome == isHome && !players[it].isGk }
            .minByOrNull { hypot(players[it].x - bx, players[it].y - by) }
        return best == candidateIdx
    }

    private fun moveToward(
        p: PitchPlayer,
        tx: Float,
        ty: Float,
        speed: Float,
        dt: Float,
        nextSkill: Float,
        nextCool: Float,
        nextDiveTimer: Float,
        nextDiveDir: Float
    ): PitchPlayer {
        val dx = tx - p.x
        val dy = ty - p.y
        val dist = hypot(dx, dy)
        if (dist < 0.012f) {
            val decel = (1f - dt * 8f).coerceAtLeast(0f)
            return p.copy(
                vx = p.vx * decel,
                vy = p.vy * decel,
                skillTimer = nextSkill,
                tackleCooldown = nextCool,
                diveTimer = nextDiveTimer,
                diveDir = nextDiveDir
            )
        }
        val nx = dx / dist
        val ny = dy / dist
        val blend = (dt * 9.5f).coerceIn(0f, 1f)
        val vx = p.vx + (nx * speed - p.vx) * blend
        val vy = p.vy + (ny * speed - p.vy) * blend
        return p.copy(
            x = (p.x + vx * dt).coerceIn(0.035f, 0.965f),
            y = (p.y + vy * dt).coerceIn(0.035f, 0.965f),
            vx = vx,
            vy = vy,
            facingX = nx,
            facingY = ny,
            skillTimer = nextSkill,
            tackleCooldown = nextCool,
            diveTimer = nextDiveTimer,
            diveDir = nextDiveDir,
            stridePhase = (p.stridePhase + dt * hypot(vx, vy) * 40f) % 6.283f
        )
    }
}
