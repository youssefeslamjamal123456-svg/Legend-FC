package com.example.ui.gameplay

import com.example.data.LiveEventDef
import com.example.ui.MatchStance
import kotlin.math.atan2
import kotlin.math.cos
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
    val stridePhase: Float = 0f
)

data class PitchBall(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val z: Float = 0f,   // Height in meters (0f = on turf, 2.44f = crossbar)
    val vz: Float = 0f,  // Vertical velocity in m/s
    val ownerTeam: Int = 0, // 0 = home, 1 = away, -1 = loose
    val ownerIndex: Int = 5,
    val lastTouchHomeIndex: Int = 5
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
    val proPlayerName: String = "",
    val elapsedSeconds: Float = 0f,
    val matchDurationSeconds: Float = 65f,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val stance: MatchStance = MatchStance.BALANCED,
    val cameraMode: MatchCameraMode = MatchCameraMode.PRO_3D,
    val players: List<PitchPlayer> = emptyList(),
    val ball: PitchBall = PitchBall(),
    val controlledHomeIndex: Int = 5,
    val goalBannerText: String? = null,
    val goalFlashTimer: Float = 0f,
    val commentaryBanner: String = "المباراة 3D بدأت! حرّك بالمتحكم وسدد بقوة نحو الشباك",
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

    fun createInitialPlayers(
        homeNames: List<String>,
        proName: String? = null
    ): List<PitchPlayer> {
        val safeNames = List(6) { idx ->
            if (idx == 5 && !proName.isNullOrBlank()) proName
            else homeNames.getOrNull(idx)?.substringBefore(" ") ?: listOf("الحارس", "صخرة", "قائد", "المايسترو", "الجناح", "الهداف")[idx]
        }
        val homeFormation = listOf(
            PitchPlayer(0, safeNames[0], 1, true, true, 0.50f, 0.94f, 0.50f, 0.94f),
            PitchPlayer(1, safeNames[1], 4, true, false, 0.30f, 0.76f, 0.30f, 0.76f),
            PitchPlayer(2, safeNames[2], 5, true, false, 0.70f, 0.76f, 0.70f, 0.76f),
            PitchPlayer(3, safeNames[3], 8, true, false, 0.25f, 0.58f, 0.25f, 0.58f),
            PitchPlayer(4, safeNames[4], 7, true, false, 0.75f, 0.58f, 0.75f, 0.58f),
            PitchPlayer(5, safeNames[5], 10, true, false, 0.50f, 0.54f, 0.50f, 0.54f)
        )
        val awayNames = listOf("حارس الخصم", "قلب دفاع", "ظهير", "محور", "صانع لعب", "مهاجم")
        val awayFormation = listOf(
            PitchPlayer(6, awayNames[0], 1, false, true, 0.50f, 0.06f, 0.50f, 0.06f),
            PitchPlayer(7, awayNames[1], 3, false, false, 0.32f, 0.23f, 0.32f, 0.23f),
            PitchPlayer(8, awayNames[2], 6, false, false, 0.68f, 0.23f, 0.68f, 0.23f),
            PitchPlayer(9, awayNames[3], 14, false, false, 0.26f, 0.38f, 0.26f, 0.38f),
            PitchPlayer(10, awayNames[4], 11, false, false, 0.74f, 0.38f, 0.74f, 0.38f),
            PitchPlayer(11, awayNames[5], 9, false, false, 0.50f, 0.42f, 0.50f, 0.42f)
        )
        return homeFormation + awayFormation
    }

    fun step(
        state: PlayableMatchState,
        dt: Float,
        joyX: Float,
        joyY: Float,
        sprinting: Boolean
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
        val homeSpeedBoost = 1f + ((state.homeOvr - 78) * 0.008f).coerceIn(-0.08f, 0.16f)
        val awaySpeedBoost = 1f + ((state.awayOvr - 78) * 0.008f).coerceIn(-0.08f, 0.16f)
        val stanceYOffset = when (state.stance) {
            MatchStance.ATTACKING -> -0.10f
            MatchStance.BALANCED -> 0f
            MatchStance.DEFENSIVE -> 0.10f
        }

        var ball = state.ball
        var controlledIdx = state.controlledHomeIndex
        var stats = state.stats
        var commentary = state.commentaryBanner
        var homeGoals = state.homeGoals
        var awayGoals = state.awayGoals
        var goalBanner: String? = null
        var goalFlash = 0f
        var penalty = state.penalty

        val updatedPlayers = state.players.toMutableList()

        // Update all players in 3D pitch space
        for (i in updatedPlayers.indices) {
            val p = updatedPlayers[i]
            val nextCool = (p.tackleCooldown - dt).coerceAtLeast(0f)
            val nextSkill = (p.skillTimer - dt).coerceAtLeast(0f)

            if (p.isHome && i == controlledIdx) {
                val mag = hypot(joyX, joyY)
                val activeSprint = sprinting && p.stamina > 0.08f
                val baseSpeed = 0.34f * homeSpeedBoost * (if (activeSprint) 1.38f else 1f) * (if (nextSkill > 0f) 1.25f else 1f)
                val nx = if (mag > 0.08f) joyX / mag.coerceAtLeast(1f) else 0f
                val ny = if (mag > 0.08f) joyY / mag.coerceAtLeast(1f) else 0f

                val newX = (p.x + nx * baseSpeed * dt).coerceIn(0.05f, 0.95f)
                val newY = (p.y + ny * baseSpeed * dt).coerceIn(0.05f, 0.95f)
                val newStamina = if (activeSprint && mag > 0.1f) {
                    (p.stamina - dt * 0.25f).coerceAtLeast(0f)
                } else {
                    (p.stamina + dt * 0.14f).coerceAtMost(1f)
                }
                val strideInc = if (mag > 0.1f) dt * (if (activeSprint) 15f else 10f) else 0f
                updatedPlayers[i] = p.copy(
                    x = newX,
                    y = newY,
                    vx = nx * baseSpeed,
                    vy = ny * baseSpeed,
                    facingX = if (mag > 0.12f) nx else p.facingX,
                    facingY = if (mag > 0.12f) ny else p.facingY,
                    stamina = newStamina,
                    skillTimer = nextSkill,
                    tackleCooldown = nextCool,
                    stridePhase = (p.stridePhase + strideInc) % 6.283f
                )
            } else if (p.isGk) {
                val targetX = ball.x.coerceIn(0.41f, 0.59f)
                val targetY = if (p.isHome) 0.94f else 0.06f
                val dx = targetX - p.x
                val gkSpeed = if (p.isHome) 0.25f * homeSpeedBoost else 0.25f * awaySpeedBoost
                val stepX = dx.coerceIn(-gkSpeed * dt, gkSpeed * dt)
                val strideInc = if (kotlin.math.abs(stepX) > 0.001f) dt * 7f else 0f
                updatedPlayers[i] = p.copy(
                    x = p.x + stepX,
                    y = targetY,
                    vx = stepX / dt.coerceAtLeast(0.01f),
                    vy = 0f,
                    skillTimer = nextSkill,
                    tackleCooldown = nextCool,
                    stridePhase = (p.stridePhase + strideInc) % 6.283f
                )
            } else if (p.isHome) {
                val hasBall = ball.ownerTeam == 0 && ball.ownerIndex == i
                val target = if (ball.ownerTeam == 0 && !hasBall) {
                    Pair(
                        (p.homeX + (ball.x - 0.5f) * 0.35f).coerceIn(0.10f, 0.90f),
                        (p.homeY + stanceYOffset - 0.14f).coerceIn(0.14f, 0.86f)
                    )
                } else if (ball.ownerTeam != 0 && isClosestOnTeam(updatedPlayers, i, ball.x, ball.y, true) && i != controlledIdx) {
                    Pair(ball.x, ball.y)
                } else {
                    Pair(
                        (p.homeX + (ball.x - 0.5f) * 0.25f).coerceIn(0.08f, 0.92f),
                        (p.homeY + stanceYOffset).coerceIn(0.16f, 0.88f)
                    )
                }
                updatedPlayers[i] = moveToward(p, target.first, target.second, 0.25f * homeSpeedBoost, dt, nextSkill, nextCool)
            } else {
                val isCarrier = ball.ownerTeam == 1 && ball.ownerIndex == i
                val isClosestDef = ball.ownerTeam != 1 && isClosestOnTeam(updatedPlayers, i, ball.x, ball.y, false)
                val target = when {
                    isCarrier -> {
                        val weaveX = if (p.x < 0.5f) 0.45f else 0.55f
                        Pair(weaveX, 0.90f)
                    }
                    isClosestDef -> Pair(ball.x, ball.y)
                    else -> Pair(
                        (p.homeX + (ball.x - 0.5f) * 0.30f).coerceIn(0.10f, 0.90f),
                        (p.homeY + (ball.y - 0.5f) * 0.22f).coerceIn(0.12f, 0.84f)
                    )
                }
                updatedPlayers[i] = moveToward(p, target.first, target.second, 0.24f * awaySpeedBoost, dt, nextSkill, nextCool)
            }
        }

        // AI opponent ball actions
        if (ball.ownerTeam == 1 && ball.ownerIndex in updatedPlayers.indices) {
            val carrier = updatedPlayers[ball.ownerIndex]
            if (carrier.y > 0.72f && Random.nextFloat() < dt * 1.4f) {
                val aimX = Random.nextFloat() * 0.20f + 0.40f
                val dx = aimX - carrier.x
                val dy = 0.97f - carrier.y
                val len = hypot(dx, dy).coerceAtLeast(0.01f)
                val shotSpd = 0.78f
                ball = ball.copy(
                    vx = (dx / len) * shotSpd,
                    vy = (dy / len) * shotSpd,
                    z = 0.15f,
                    vz = 3.6f,
                    ownerTeam = -1,
                    ownerIndex = -1
                )
                stats = stats.copy(awayShots = stats.awayShots + 1)
                commentary = "تسديدة قوية من ${state.awayClub}!"
            } else {
                val nearestHome = updatedPlayers.filter { it.isHome && !it.isGk }
                    .minByOrNull { hypot(it.x - carrier.x, it.y - carrier.y) }
                if (nearestHome != null && hypot(nearestHome.x - carrier.x, nearestHome.y - carrier.y) < 0.075f && Random.nextFloat() < dt * 2.2f) {
                    val mate = updatedPlayers.filter { !it.isHome && !it.isGk && it.id != carrier.id }
                        .maxByOrNull { it.y }
                    if (mate != null) {
                        val dx = mate.x - carrier.x
                        val dy = mate.y - carrier.y
                        val len = hypot(dx, dy).coerceAtLeast(0.01f)
                        ball = ball.copy(
                            vx = (dx / len) * 0.58f,
                            vy = (dy / len) * 0.58f,
                            z = 0.1f,
                            vz = 1.6f,
                            ownerTeam = -1,
                            ownerIndex = -1
                        )
                    }
                }
            }
        }

        // Ball Physics & 3D Altitude
        if (ball.ownerTeam >= 0 && ball.ownerIndex in updatedPlayers.indices) {
            val carrier = updatedPlayers[ball.ownerIndex]
            ball = ball.copy(
                x = (carrier.x + carrier.facingX * 0.020f).coerceIn(0.03f, 0.97f),
                y = (carrier.y + carrier.facingY * 0.020f).coerceIn(0.03f, 0.97f),
                vx = carrier.vx,
                vy = carrier.vy,
                z = 0f,
                vz = 0f
            )

            if (ball.ownerTeam == 0 && carrier.skillTimer <= 0f) {
                val tackler = updatedPlayers.firstOrNull { opp ->
                    !opp.isHome && !opp.isGk && opp.tackleCooldown <= 0f &&
                        hypot(opp.x - ball.x, opp.y - ball.y) < 0.038f
                }
                if (tackler != null && Random.nextFloat() < dt * (2.6f + (state.awayOvr - state.homeOvr) * 0.08f)) {
                    if (carrier.y < 0.19f && carrier.x in 0.25f..0.75f && Random.nextFloat() < 0.38f) {
                        penalty = PenaltyChallengeState(
                            active = true,
                            keeperGuessCol = Random.nextInt(3),
                            resultMessage = null
                        )
                        commentary = "ضربة جزاء لصالح ${state.homeClub}! صوّب من زاوية 3D!"
                    } else {
                        val tIdx = updatedPlayers.indexOf(tackler)
                        updatedPlayers[ball.ownerIndex] = carrier.copy(tackleCooldown = 1.1f)
                        ball = ball.copy(ownerTeam = 1, ownerIndex = tIdx)
                        commentary = "${state.awayClub} يقطع الكرة!"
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
                nextBvz = if (kotlin.math.abs(nextBvz) > 1.8f) -nextBvz * 0.48f else 0f
            }

            val friction = if (nextBz > 0.05f) 0.986f else 0.962f
            var nvx = ball.vx * friction
            var nvy = ball.vy * friction
            var clampedX = nextBx
            var clampedY = nextBy

            // Check 3D Goal Mouth (horizontal width 0.39..0.61 AND under crossbar height!)
            val inGoalMouthX = nextBx in 0.39f..0.61f
            val underCrossbar = nextBz <= CROSSBAR_HEIGHT_M
            if (nextBy <= 0.03f && inGoalMouthX && underCrossbar) {
                homeGoals++
                val scorer = updatedPlayers.getOrNull(ball.lastTouchHomeIndex)?.name ?: "الهداف"
                goalBanner = "جوووووول! $scorer ⚽🔥"
                goalFlash = 1.6f
                commentary = "هدف عالمي لـ ${state.homeClub} بتوقيع $scorer!"
                stats = stats.copy(scorers = stats.scorers + scorer)
            } else if (nextBy >= 0.97f && inGoalMouthX && underCrossbar) {
                awayGoals++
                goalBanner = "هدف لـ ${state.awayClub}!"
                goalFlash = 1.4f
                commentary = "سجل ${state.awayClub} هدفاً في شباكك!"
            } else {
                // Hit crossbar if too high in goal mouth
                if (inGoalMouthX && !underCrossbar && (nextBy <= 0.035f || nextBy >= 0.965f)) {
                    commentary = "يا الله! الكرة تعلو العارضة بقليل!"
                }
                if (clampedX < 0.04f) {
                    clampedX = 0.04f; nvx = -nvx * 0.65f
                } else if (clampedX > 0.96f) {
                    clampedX = 0.96f; nvx = -nvx * 0.65f
                }
                if (clampedY < 0.035f) {
                    clampedY = 0.035f; nvy = -nvy * 0.55f
                } else if (clampedY > 0.965f) {
                    clampedY = 0.965f; nvy = -nvy * 0.55f
                }

                // Pickup check (ball must be below player jump reach 2.2m)
                val speed = hypot(nvx, nvy)
                var picked = false
                if (nextBz < 2.2f) {
                    for (idx in updatedPlayers.indices) {
                        val p = updatedPlayers[idx]
                        if (p.tackleCooldown > 0f) continue
                        val dist = hypot(p.x - clampedX, p.y - clampedY)
                        val catchRadius = if (p.isGk) 0.055f else 0.036f
                        if (dist < catchRadius && (p.isGk || (speed < 0.66f && nextBz < 1.35f))) {
                            if (p.isGk && speed > 0.45f) {
                                commentary = "تصدي طائر من ${p.name}!"
                                val clearDir = if (p.isHome) -1f else 1f
                                nvx = (Random.nextFloat() - 0.5f) * 0.35f
                                nvy = clearDir * 0.55f
                                nextBvz = 3.8f
                            } else {
                                ball = ball.copy(
                                    x = clampedX,
                                    y = clampedY,
                                    vx = 0f,
                                    vy = 0f,
                                    z = 0f,
                                    vz = 0f,
                                    ownerTeam = if (p.isHome) 0 else 1,
                                    ownerIndex = idx,
                                    lastTouchHomeIndex = if (p.isHome) idx else ball.lastTouchHomeIndex
                                )
                                if (p.isHome && !p.isGk) {
                                    controlledIdx = idx
                                }
                                picked = true
                            }
                            break
                        }
                    }
                }
                if (!picked) {
                    ball = ball.copy(x = clampedX, y = clampedY, vx = nvx, vy = nvy, z = nextBz, vz = nextBvz)
                }
            }
        }

        stats = stats.copy(
            homePossessionTicks = stats.homePossessionTicks + if (ball.ownerTeam == 0) 1 else 0,
            totalTicks = stats.totalTicks + 1
        )

        val finished = nextElapsed >= state.matchDurationSeconds
        return state.copy(
            elapsedSeconds = nextElapsed.coerceAtMost(state.matchDurationSeconds),
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            players = updatedPlayers,
            ball = ball,
            controlledHomeIndex = controlledIdx,
            goalBannerText = goalBanner,
            goalFlashTimer = goalFlash,
            commentaryBanner = commentary,
            stats = stats,
            penalty = penalty,
            finished = finished
        )
    }

    fun performPass(state: PlayableMatchState, throughBall: Boolean): PlayableMatchState {
        val ball = state.ball
        if (ball.ownerTeam != 0 || ball.ownerIndex !in state.players.indices) return state
        val passer = state.players[ball.ownerIndex]
        val mates = state.players.mapIndexedNotNull { idx, p ->
            if (p.isHome && idx != ball.ownerIndex) idx to p else null
        }
        if (mates.isEmpty()) return state

        val best = mates.maxByOrNull { (_, mate) ->
            val dx = mate.x - passer.x
            val dy = mate.y - passer.y
            val dist = hypot(dx, dy).coerceAtLeast(0.01f)
            val dot = (dx / dist) * passer.facingX + (dy / dist) * passer.facingY
            val forwardBonus = if (throughBall && !mate.isGk) (passer.y - mate.y) * 1.4f else 0f
            dot + forwardBonus - dist * 0.35f
        } ?: return state

        val (targetIdx, targetPlayer) = best
        val leadY = if (throughBall) (targetPlayer.y - 0.11f).coerceAtLeast(0.09f) else targetPlayer.y
        val dx = targetPlayer.x - passer.x
        val dy = leadY - passer.y
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        val passSpeed = if (throughBall) 0.72f else 0.62f

        val players = state.players.toMutableList()
        players[ball.ownerIndex] = passer.copy(tackleCooldown = 0.35f)

        return state.copy(
            players = players,
            ball = ball.copy(
                vx = (dx / len) * passSpeed,
                vy = (dy / len) * passSpeed,
                z = if (throughBall) 0.25f else 0.05f,
                vz = if (throughBall) 4.4f else 1.2f, // Lobbed arc for 3D through balls!
                ownerTeam = -1,
                ownerIndex = -1,
                lastTouchHomeIndex = ball.ownerIndex
            ),
            controlledHomeIndex = if (!targetPlayer.isGk) targetIdx else state.controlledHomeIndex,
            stats = state.stats.copy(passesCompleted = state.stats.passesCompleted + 1),
            commentaryBanner = if (throughBall) "بينية ساقطة 3D رائعة نحو ${targetPlayer.name}!" else "تمريرة متقنة من ${passer.name}"
        )
    }

    fun performShoot(
        state: PlayableMatchState,
        power: Float,
        aimXOffset: Float
    ): PlayableMatchState {
        val ball = state.ball
        if (ball.ownerTeam != 0 || ball.ownerIndex !in state.players.indices) return state
        val shooter = state.players[ball.ownerIndex]
        val clampedPower = power.coerceIn(0.25f, 1.0f)
        val overcharged = clampedPower > 0.94f
        val targetX = (0.5f + aimXOffset * 0.14f + if (overcharged) 0.12f else 0f).coerceIn(0.28f, 0.72f)
        val targetY = 0.015f
        val dx = targetX - shooter.x
        val dy = targetY - shooter.y
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        val speed = 0.66f + clampedPower * 0.45f
        val loftVz = 2.6f + clampedPower * 4.4f + (if (overcharged) 3.4f else 0f)
        val onTarget = targetX in 0.39f..0.61f && !overcharged

        val players = state.players.toMutableList()
        players[ball.ownerIndex] = shooter.copy(tackleCooldown = 0.45f)

        return state.copy(
            players = players,
            ball = ball.copy(
                vx = (dx / len) * speed,
                vy = (dy / len) * speed,
                z = 0.18f,
                vz = loftVz,
                ownerTeam = -1,
                ownerIndex = -1,
                lastTouchHomeIndex = ball.ownerIndex
            ),
            stats = state.stats.copy(
                homeShots = state.stats.homeShots + 1,
                homeShotsOnTarget = state.stats.homeShotsOnTarget + if (onTarget) 1 else 0
            ),
            commentaryBanner = when {
                overcharged -> "قذيفة عالية جداً فوق المرمى!"
                clampedPower in 0.58f..0.89f -> "تسديدة صاروخية في الزاوية العليا من ${shooter.name}!"
                else -> "تسديدة أرضية متقنة من ${shooter.name}!"
            }
        )
    }

    fun performSkillMove(state: PlayableMatchState): PlayableMatchState {
        val idx = state.controlledHomeIndex
        if (idx !in state.players.indices) return state
        val p = state.players[idx]
        if (p.skillTimer > 0f) return state
        val players = state.players.toMutableList()
        players[idx] = p.copy(skillTimer = 0.85f, stamina = (p.stamina - 0.12f).coerceAtLeast(0.05f))
        return state.copy(
            players = players,
            stats = state.stats.copy(skillsPerformed = state.stats.skillsPerformed + 1),
            commentaryBanner = "مراوغة فنية مذهلة من ${p.name}!"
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
        val nx = (tackler.x + cos(angle) * 0.045f).coerceIn(0.05f, 0.95f)
        val ny = (tackler.y + sin(angle) * 0.045f).coerceIn(0.05f, 0.95f)
        players[tacklerIdx] = tackler.copy(x = nx, y = ny, tackleCooldown = 0.65f)

        return if (distToBall < 0.095f && ball.ownerTeam != 0) {
            if (ball.ownerTeam == 1 && ball.ownerIndex in players.indices) {
                players[ball.ownerIndex] = players[ball.ownerIndex].copy(tackleCooldown = 1.2f)
            }
            state.copy(
                players = players,
                ball = ball.copy(ownerTeam = 0, ownerIndex = tacklerIdx, lastTouchHomeIndex = tacklerIdx, vx = 0f, vy = 0f, z = 0f, vz = 0f),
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
        val resetPlayers = state.players.map { p ->
            p.copy(x = p.homeX, y = p.homeY, vx = 0f, vy = 0f, skillTimer = 0f, tackleCooldown = 0f, stridePhase = 0f)
        }
        return state.copy(
            players = resetPlayers,
            ball = PitchBall(x = 0.5f, y = 0.5f, z = 0f, vz = 0f, ownerTeam = 0, ownerIndex = 5, lastTouchHomeIndex = 5),
            controlledHomeIndex = 5,
            commentaryBanner = "استئناف اللعب من منتصف الملعب!"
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
        nextCool: Float
    ): PitchPlayer {
        val dx = tx - p.x
        val dy = ty - p.y
        val dist = hypot(dx, dy)
        if (dist < 0.01f) {
            return p.copy(vx = 0f, vy = 0f, skillTimer = nextSkill, tackleCooldown = nextCool)
        }
        val nx = dx / dist
        val ny = dy / dist
        val step = (speed * dt).coerceAtMost(dist)
        return p.copy(
            x = (p.x + nx * step).coerceIn(0.05f, 0.95f),
            y = (p.y + ny * step).coerceIn(0.05f, 0.95f),
            vx = nx * speed,
            vy = ny * speed,
            facingX = nx,
            facingY = ny,
            skillTimer = nextSkill,
            tackleCooldown = nextCool,
            stridePhase = (p.stridePhase + dt * 9f) % 6.283f
        )
    }
}
