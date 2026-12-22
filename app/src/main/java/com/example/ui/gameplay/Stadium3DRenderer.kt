package com.example.ui.gameplay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.FootballCatalog
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MaverickFlame
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchTurfDark
import com.example.ui.theme.PitchTurfLight
import com.example.ui.theme.StadiumMidnight
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )
    fun normalized(): Vec3 {
        val len = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-5f)
        return Vec3(x / len, y / len, z / len)
    }
}

data class ProjectedPoint(
    val sx: Float,
    val sy: Float,
    val depth: Float,
    val scale: Float
)

class Camera3D(
    val eye: Vec3,
    lookAt: Vec3,
    val width: Float,
    val height: Float
) {
    val forward: Vec3 = (lookAt - eye).normalized()
    val right: Vec3 = forward.cross(Vec3(0f, 1f, 0f)).normalized()
    val up: Vec3 = right.cross(forward).normalized()
    val focal: Float = minOf(width * 0.90f, height * 1.65f)
    private val nearZ = 1.2f

    fun toCameraSpace(p: Vec3): Vec3 {
        val d = p - eye
        return Vec3(d.dot(right), d.dot(up), d.dot(forward))
    }

    fun projectCameraPoint(c: Vec3): ProjectedPoint? {
        if (c.z < nearZ) return null
        val scale = focal / c.z
        return ProjectedPoint(
            sx = width * 0.5f + c.x * scale,
            sy = height * 0.5f - c.y * scale,
            depth = c.z,
            scale = scale
        )
    }

    fun project(world: Vec3): ProjectedPoint? = projectCameraPoint(toCameraSpace(world))

    fun projectClippedSegment(a: Vec3, b: Vec3): Pair<ProjectedPoint, ProjectedPoint>? {
        var ca = toCameraSpace(a)
        var cb = toCameraSpace(b)
        if (ca.z < nearZ && cb.z < nearZ) return null
        if (ca.z < nearZ) {
            val t = (nearZ - ca.z) / (cb.z - ca.z)
            ca = ca + (cb - ca) * t
        } else if (cb.z < nearZ) {
            val t = (nearZ - cb.z) / (ca.z - cb.z)
            cb = cb + (ca - cb) * t
        }
        val pa = projectCameraPoint(ca) ?: return null
        val pb = projectCameraPoint(cb) ?: return null
        return pa to pb
    }

    fun projectClippedPolygon(worldPts: List<Vec3>): List<ProjectedPoint> {
        val camPts = worldPts.map { toCameraSpace(it) }
        val clipped = mutableListOf<Vec3>()
        for (i in camPts.indices) {
            val cur = camPts[i]
            val next = camPts[(i + 1) % camPts.size]
            val curIn = cur.z >= nearZ
            val nextIn = next.z >= nearZ
            if (curIn && nextIn) {
                clipped.add(next)
            } else if (curIn && !nextIn) {
                val t = (nearZ - cur.z) / (next.z - cur.z)
                clipped.add(cur + (next - cur) * t)
            } else if (!curIn && nextIn) {
                val t = (nearZ - cur.z) / (next.z - cur.z)
                clipped.add(cur + (next - cur) * t)
                clipped.add(next)
            }
        }
        return clipped.mapNotNull { projectCameraPoint(it) }
    }

    companion object {
        private const val PITCH_W = 68f
        private const val PITCH_L = 105f

        fun pitchX(nx: Float): Float = (nx - 0.5f) * PITCH_W
        fun pitchZ(ny: Float): Float = (ny - 0.5f) * PITCH_L

        fun fromMatchState(state: PlayableMatchState, width: Float, height: Float): Camera3D {
            val bx = pitchX(state.camFocusX)
            val bz = pitchZ(state.camFocusY)
            return if (state.penalty.active) {
                Camera3D(
                    eye = Vec3(0f, 3.2f, -31.5f),
                    lookAt = Vec3(0f, 1.35f, -52.5f),
                    width = width,
                    height = height
                )
            } else when (state.cameraMode) {
                MatchCameraMode.PRO_3D -> Camera3D(
                    eye = Vec3(bx * 0.48f, 14.8f, bz + 25.5f),
                    lookAt = Vec3(bx * 0.72f, 0.8f, bz - 25f),
                    width = width,
                    height = height
                )
                MatchCameraMode.BROADCAST_3D -> Camera3D(
                    eye = Vec3(bx * 0.35f - 21f, 23.0f, bz + 29f),
                    lookAt = Vec3(bx * 0.65f, 0.5f, bz - 15f),
                    width = width,
                    height = height
                )
                MatchCameraMode.WIDE_3D -> Camera3D(
                    eye = Vec3(0f, 33.5f, bz * 0.45f + 45f),
                    lookAt = Vec3(0f, 0f, bz * 0.35f - 9f),
                    width = width,
                    height = height
                )
            }
        }
    }
}

private sealed interface DepthEntity {
    val depth: Float
    data class PlayerEntity(val index: Int, val player: PitchPlayer, override val depth: Float) : DepthEntity
    data class BallEntity(val ball: PitchBall, override val depth: Float) : DepthEntity
    data class GoalEntity(val isAwayGoal: Boolean, override val depth: Float) : DepthEntity
}

fun DrawScope.drawStadium3DMatch(
    state: PlayableMatchState,
    textMeasurer: TextMeasurer,
    intendedPassIdx: Int? = null
) {
    val w = size.width
    val h = size.height
    if (w <= 10f || h <= 10f) return

    val cam = Camera3D.fromMatchState(state, w, h)

    // Derive authentic Home & Away kit colors with high-contrast protection
    val homeStyle = FootballCatalog.crestForClub(state.homeClub)
    val awayStyle = FootballCatalog.crestForClub(state.awayClub)
    val homeMain = Color(homeStyle.primaryHex)
    val homeDark = Color(homeStyle.secondaryHex)
    var awayMain = Color(awayStyle.primaryHex)
    var awayDark = Color(awayStyle.secondaryHex)
    val colorDist = abs(homeMain.red - awayMain.red) + abs(homeMain.green - awayMain.green) + abs(homeMain.blue - awayMain.blue)
    if (colorDist < 0.55f) {
        awayMain = awayDark
        awayDark = Color(0xFF991B1B)
        if (abs(homeMain.red - awayMain.red) + abs(homeMain.green - awayMain.green) + abs(homeMain.blue - awayMain.blue) < 0.45f) {
            awayMain = ErrorCrimson
            awayDark = Color(0xFF7F1D1D)
        }
    }

    // 1. UFL Obsidian Night Stadium Sky + Subtle Volt-Lime Arena Glow
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF030406), Color(0xFF070A0E), Color(0xFF0B1310))
        )
    )

    // 2. Outer Stadium Apron
    drawQuad3D(
        cam,
        listOf(
            Vec3(-48f, -0.05f, -66f),
            Vec3(48f, -0.05f, -66f),
            Vec3(48f, -0.05f, 66f),
            Vec3(-48f, -0.05f, 66f)
        ),
        Color(0xFF07150E)
    )

    // 3. 3D Stadium Stands & Floodlights
    drawStadiumStandsAndFloodlights(cam)

    // 4. 3D Mowed Grass Stripes (14 perspective bands)
    val bandCount = 14
    val zStart = -52.5f
    val bandLen = 105f / bandCount
    for (b in 0 until bandCount) {
        val z0 = zStart + b * bandLen
        val z1 = z0 + bandLen
        drawQuad3D(
            cam,
            listOf(
                Vec3(-34f, 0f, z0),
                Vec3(34f, 0f, z0),
                Vec3(34f, 0f, z1),
                Vec3(-34f, 0f, z1)
            ),
            if (b % 2 == 0) PitchTurfLight else PitchTurfDark
        )
    }

    // 5. 3D Pitch Line Markings
    drawPitchLines3D(cam)

    // 6. 3D Perimeter LED Advertising Boards
    drawLedBoards3D(cam)

    // 7. Ground Shadows + Controlled Player Stamina Ring + Pass Target Ring
    drawEntityShadows3D(cam, state, intendedPassIdx)

    // 8. Aiming / Pass Direction Guide for active player with ball
    if (state.ball.ownerTeam == 0 && state.controlledHomeIndex in state.players.indices) {
        val carrier = state.players[state.controlledHomeIndex]
        val cx = Camera3D.pitchX(carrier.x)
        val cz = Camera3D.pitchZ(carrier.y)
        val dirEnd = Vec3(cx + carrier.facingX * 7.2f, 0.05f, cz + carrier.facingY * 7.2f)
        drawLine3D(cam, Vec3(cx, 0.05f, cz), dirEnd, ChampionshipGold.copy(alpha = 0.58f), 4f)
    }

    // 9. Depth-Sort 3D Goals, 3D Players & 3D Ball
    val entities = mutableListOf<DepthEntity>()
    cam.toCameraSpace(Vec3(0f, 0f, -52.5f)).let { if (it.z > 0.5f) entities.add(DepthEntity.GoalEntity(true, it.z)) }
    cam.toCameraSpace(Vec3(0f, 0f, 52.5f)).let { if (it.z > 0.5f) entities.add(DepthEntity.GoalEntity(false, it.z)) }

    state.players.forEachIndexed { idx, p ->
        val wp = Vec3(Camera3D.pitchX(p.x), 0.9f, Camera3D.pitchZ(p.y))
        val cz = cam.toCameraSpace(wp).z
        if (cz > 1.2f) {
            entities.add(DepthEntity.PlayerEntity(idx, p, cz))
        }
    }

    val ballWorld = Vec3(Camera3D.pitchX(state.ball.x), 0.24f + state.ball.z, Camera3D.pitchZ(state.ball.y))
    val ballCam = cam.toCameraSpace(ballWorld)
    if (ballCam.z > 1.0f) {
        entities.add(DepthEntity.BallEntity(state.ball, ballCam.z))
    }

    entities.sortByDescending { it.depth }

    for (entity in entities) {
        when (entity) {
            is DepthEntity.GoalEntity -> drawGoal3D(cam, isAway = entity.isAwayGoal)
            is DepthEntity.PlayerEntity -> drawPlayer3D(
                cam = cam,
                p = entity.player,
                isControlled = entity.player.isHome && entity.index == state.controlledHomeIndex,
                homeMain = homeMain,
                homeDark = homeDark,
                awayMain = awayMain,
                awayDark = awayDark,
                textMeasurer = textMeasurer
            )
            is DepthEntity.BallEntity -> drawBall3D(cam, entity.ball)
        }
    }
}

private fun DrawScope.drawStadiumStandsAndFloodlights(cam: Camera3D) {
    drawQuad3D(
        cam,
        listOf(Vec3(-44f, 1.2f, -58f), Vec3(44f, 1.2f, -58f), Vec3(48f, 12.5f, -68f), Vec3(-48f, 12.5f, -68f)),
        Color(0xFF0C1014)
    )
    drawLine3D(cam, Vec3(-46f, 6.8f, -63f), Vec3(46f, 6.8f, -63f), PitchEmerald.copy(alpha = 0.72f), 2.2f)
    drawQuad3D(
        cam,
        listOf(Vec3(-48f, 13.5f, -68f), Vec3(48f, 13.5f, -68f), Vec3(44f, 15.2f, -60f), Vec3(-44f, 15.2f, -60f)),
        Color(0xFF14191F)
    )
    drawLine3D(cam, Vec3(-44f, 13.6f, -60f), Vec3(44f, 13.6f, -60f), PitchEmerald.copy(alpha = 0.85f), 2.6f)
    drawQuad3D(
        cam,
        listOf(Vec3(-39f, 1.2f, -58f), Vec3(-39f, 1.2f, 58f), Vec3(-48f, 12f, 62f), Vec3(-48f, 12f, -62f)),
        Color(0xFF0A0E12)
    )
    drawQuad3D(
        cam,
        listOf(Vec3(39f, 1.2f, 58f), Vec3(39f, 1.2f, -58f), Vec3(48f, 12f, -62f), Vec3(48f, 12f, 62f)),
        Color(0xFF0A0E12)
    )

    val crowdColors = listOf(ElectricCyan, ChampionshipGold, PitchEmerald, Color.White, ErrorCrimson)
    for (row in 0..3) {
        val y = 2.6f + row * 2.2f
        val z = -59.5f - row * 2.1f
        for (col in -18..18) {
            val pt = cam.project(Vec3(col * 2.3f, y, z)) ?: continue
            val rad = (0.38f * pt.scale).coerceIn(1.5f, 5.5f)
            drawCircle(
                color = crowdColors[(col + row + 40) % crowdColors.size].copy(alpha = 0.72f),
                radius = rad,
                center = Offset(pt.sx, pt.sy)
            )
        }
    }

    val towers = listOf(
        Vec3(-45f, 0f, -64f),
        Vec3(45f, 0f, -64f),
        Vec3(-45f, 0f, 60f),
        Vec3(45f, 0f, 60f)
    )
    towers.forEach { base ->
        val top = Vec3(base.x, 22f, base.z)
        drawLine3D(cam, base, top, Color(0xFF64748B), 4.5f)
        val topPt = cam.project(top) ?: return@forEach
        val glowR = (7.5f * topPt.scale).coerceIn(18f, 90f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.62f), PitchEmerald.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(topPt.sx, topPt.sy),
                radius = glowR
            ),
            radius = glowR,
            center = Offset(topPt.sx, topPt.sy)
        )
        val panelW = (3.4f * topPt.scale).coerceIn(8f, 34f)
        val panelH = (1.6f * topPt.scale).coerceIn(4f, 18f)
        drawRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(topPt.sx - panelW / 2f, topPt.sy - panelH / 2f),
            size = androidx.compose.ui.geometry.Size(panelW, panelH)
        )
    }
}

private fun DrawScope.drawLedBoards3D(cam: Camera3D) {
    drawQuad3D(
        cam,
        listOf(Vec3(-35f, 0f, -55.8f), Vec3(-9.5f, 0f, -55.8f), Vec3(-9.5f, 1.15f, -55.8f), Vec3(-35f, 1.15f, -55.8f)),
        Color(0xFF0C1014)
    )
    drawLine3D(cam, Vec3(-35f, 1.15f, -55.8f), Vec3(-9.5f, 1.15f, -55.8f), PitchEmerald, 2.8f)

    drawQuad3D(
        cam,
        listOf(Vec3(9.5f, 0f, -55.8f), Vec3(35f, 0f, -55.8f), Vec3(35f, 1.15f, -55.8f), Vec3(9.5f, 1.15f, -55.8f)),
        Color(0xFF0C1014)
    )
    drawLine3D(cam, Vec3(9.5f, 1.15f, -55.8f), Vec3(35f, 1.15f, -55.8f), PitchEmerald, 2.8f)

    drawQuad3D(
        cam,
        listOf(Vec3(-36.5f, 0f, -55f), Vec3(-36.5f, 0f, 55f), Vec3(-36.5f, 1.15f, 55f), Vec3(-36.5f, 1.15f, -55f)),
        Color(0xFF0A0F0E)
    )
    drawLine3D(cam, Vec3(-36.5f, 1.15f, -55f), Vec3(-36.5f, 1.15f, 55f), PitchEmerald.copy(alpha = 0.85f), 2.5f)

    drawQuad3D(
        cam,
        listOf(Vec3(36.5f, 0f, 55f), Vec3(36.5f, 0f, -55f), Vec3(36.5f, 1.15f, -55f), Vec3(36.5f, 1.15f, 55f)),
        Color(0xFF0A0F0E)
    )
    drawLine3D(cam, Vec3(36.5f, 1.15f, -55f), Vec3(36.5f, 1.15f, 55f), PitchEmerald.copy(alpha = 0.85f), 2.5f)
}

private fun DrawScope.drawPitchLines3D(cam: Camera3D) {
    val lineColor = Color.White.copy(alpha = 0.68f)
    val y = 0.02f

    drawLine3D(cam, Vec3(-34f, y, -52.5f), Vec3(34f, y, -52.5f), lineColor, 3f)
    drawLine3D(cam, Vec3(34f, y, -52.5f), Vec3(34f, y, 52.5f), lineColor, 3f)
    drawLine3D(cam, Vec3(34f, y, 52.5f), Vec3(-34f, y, 52.5f), lineColor, 3f)
    drawLine3D(cam, Vec3(-34f, y, 52.5f), Vec3(-34f, y, -52.5f), lineColor, 3f)

    drawLine3D(cam, Vec3(-34f, y, 0f), Vec3(34f, y, 0f), lineColor, 2.8f)

    val segs = 32
    val radius = 9.15f
    for (s in 0 until segs) {
        val a0 = (s * 6.28318f) / segs
        val a1 = ((s + 1) * 6.28318f) / segs
        drawLine3D(
            cam,
            Vec3(cos(a0) * radius, y, sin(a0) * radius),
            Vec3(cos(a1) * radius, y, sin(a1) * radius),
            lineColor,
            2.6f
        )
    }

    drawLine3D(cam, Vec3(-20.16f, y, -52.5f), Vec3(-20.16f, y, -36f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(-20.16f, y, -36f), Vec3(20.16f, y, -36f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(20.16f, y, -36f), Vec3(20.16f, y, -52.5f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(-9.16f, y, -52.5f), Vec3(-9.16f, y, -47f), lineColor, 2.4f)
    drawLine3D(cam, Vec3(-9.16f, y, -47f), Vec3(9.16f, y, -47f), lineColor, 2.4f)
    drawLine3D(cam, Vec3(9.16f, y, -47f), Vec3(9.16f, y, -52.5f), lineColor, 2.4f)

    drawLine3D(cam, Vec3(-20.16f, y, 52.5f), Vec3(-20.16f, y, 36f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(-20.16f, y, 36f), Vec3(20.16f, y, 36f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(20.16f, y, 36f), Vec3(20.16f, y, 52.5f), lineColor, 2.8f)
    drawLine3D(cam, Vec3(-9.16f, y, 52.5f), Vec3(-9.16f, y, 47f), lineColor, 2.4f)
    drawLine3D(cam, Vec3(-9.16f, y, 47f), Vec3(9.16f, y, 47f), lineColor, 2.4f)
    drawLine3D(cam, Vec3(9.16f, y, 47f), Vec3(9.16f, y, 52.5f), lineColor, 2.4f)
}

private fun DrawScope.drawGoal3D(cam: Camera3D, isAway: Boolean) {
    val frontZ = if (isAway) -52.5f else 52.5f
    val backZ = if (isAway) -55.0f else 55.0f
    val halfW = 7.6f
    val h = 2.65f
    val postColor = Color(0xFFF8FAFC)
    val netColor = Color.White.copy(alpha = 0.28f)

    drawQuad3D(
        cam,
        listOf(Vec3(-halfW, 0f, backZ), Vec3(halfW, 0f, backZ), Vec3(halfW, h, backZ), Vec3(-halfW, h, backZ)),
        Color.White.copy(alpha = 0.08f)
    )
    drawQuad3D(
        cam,
        listOf(Vec3(-halfW, 0f, frontZ), Vec3(-halfW, 0f, backZ), Vec3(-halfW, h, backZ), Vec3(-halfW, h, frontZ)),
        Color.White.copy(alpha = 0.06f)
    )
    drawQuad3D(
        cam,
        listOf(Vec3(halfW, 0f, frontZ), Vec3(halfW, 0f, backZ), Vec3(halfW, h, backZ), Vec3(halfW, h, frontZ)),
        Color.White.copy(alpha = 0.06f)
    )

    for (i in 1..7) {
        val x = -halfW + (i / 8f) * (halfW * 2f)
        drawLine3D(cam, Vec3(x, 0f, backZ), Vec3(x, h, backZ), netColor, 1.4f)
        drawLine3D(cam, Vec3(x, h, backZ), Vec3(x, h, frontZ), netColor, 1.4f)
    }
    for (j in 1..3) {
        val y = (j / 4f) * h
        drawLine3D(cam, Vec3(-halfW, y, backZ), Vec3(halfW, y, backZ), netColor, 1.4f)
        drawLine3D(cam, Vec3(-halfW, y, frontZ), Vec3(-halfW, y, backZ), netColor, 1.4f)
        drawLine3D(cam, Vec3(halfW, y, frontZ), Vec3(halfW, y, backZ), netColor, 1.4f)
    }

    drawLine3D(cam, Vec3(-halfW, 0f, backZ), Vec3(-halfW, h, backZ), postColor.copy(alpha = 0.55f), 2.5f)
    drawLine3D(cam, Vec3(halfW, 0f, backZ), Vec3(halfW, h, backZ), postColor.copy(alpha = 0.55f), 2.5f)
    drawLine3D(cam, Vec3(-halfW, h, backZ), Vec3(halfW, h, backZ), postColor.copy(alpha = 0.55f), 2.5f)
    drawLine3D(cam, Vec3(-halfW, h, frontZ), Vec3(-halfW, h, backZ), postColor.copy(alpha = 0.7f), 2.8f)
    drawLine3D(cam, Vec3(halfW, h, frontZ), Vec3(halfW, h, backZ), postColor.copy(alpha = 0.7f), 2.8f)

    val postWidth = if (isAway) 5.5f else 6.5f
    drawLine3D(cam, Vec3(-halfW, 0f, frontZ), Vec3(-halfW, h, frontZ), postColor, postWidth)
    drawLine3D(cam, Vec3(halfW, 0f, frontZ), Vec3(halfW, h, frontZ), postColor, postWidth)
    drawLine3D(cam, Vec3(-halfW, h, frontZ), Vec3(halfW, h, frontZ), postColor, postWidth)
}

private fun DrawScope.drawEntityShadows3D(
    cam: Camera3D,
    state: PlayableMatchState,
    intendedPassIdx: Int?
) {
    state.players.forEachIndexed { idx, p ->
        val px = Camera3D.pitchX(p.x)
        val pz = Camera3D.pitchZ(p.y)
        val groundPt = cam.project(Vec3(px, 0.02f, pz)) ?: return@forEachIndexed
        val rx = (0.75f * groundPt.scale).coerceIn(5f, 30f)
        val ry = (rx * 0.42f).coerceAtLeast(3f)

        drawOval(
            color = Color.Black.copy(alpha = 0.40f),
            topLeft = Offset(groundPt.sx - rx, groundPt.sy - ry),
            size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f)
        )

        if (p.isHome && idx == state.controlledHomeIndex) {
            val haloRx = rx * 1.72f
            val haloRy = ry * 1.72f
            drawOval(
                color = ChampionshipGold.copy(alpha = 0.22f),
                topLeft = Offset(groundPt.sx - haloRx, groundPt.sy - haloRy),
                size = androidx.compose.ui.geometry.Size(haloRx * 2f, haloRy * 2f)
            )
            // Stamina arc around active player's gold ring!
            drawArc(
                color = if (p.stamina > 0.35f) PitchEmerald else ErrorCrimson,
                startAngle = -90f,
                sweepAngle = 360f * p.stamina.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(groundPt.sx - haloRx, groundPt.sy - haloRy),
                size = androidx.compose.ui.geometry.Size(haloRx * 2f, haloRy * 2f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        } else if (intendedPassIdx != null && idx == intendedPassIdx) {
            // Pass target receiver indicator ring
            val targetRx = rx * 1.50f
            val targetRy = ry * 1.50f
            drawOval(
                color = ElectricCyan.copy(alpha = 0.72f),
                topLeft = Offset(groundPt.sx - targetRx, groundPt.sy - targetRy),
                size = androidx.compose.ui.geometry.Size(targetRx * 2f, targetRy * 2f),
                style = Stroke(width = 2.2f)
            )
        }

        if (p.skillTimer > 0f) {
            val skillRx = rx * 1.90f
            val skillRy = ry * 1.90f
            drawOval(
                color = MaverickFlame,
                topLeft = Offset(groundPt.sx - skillRx, groundPt.sy - skillRy),
                size = androidx.compose.ui.geometry.Size(skillRx * 2f, skillRy * 2f),
                style = Stroke(width = 2.8f)
            )
        }
    }

    val bx = Camera3D.pitchX(state.ball.x)
    val bz = Camera3D.pitchZ(state.ball.y)
    val bShadow = cam.project(Vec3(bx, 0.02f, bz))
    if (bShadow != null) {
        val altFactor = (1f - state.ball.z * 0.10f).coerceIn(0.40f, 1f)
        val r = (0.45f * bShadow.scale * altFactor).coerceIn(4f, 18f)
        drawOval(
            color = Color.Black.copy(alpha = 0.50f * altFactor),
            topLeft = Offset(bShadow.sx - r, bShadow.sy - r * 0.45f),
            size = androidx.compose.ui.geometry.Size(r * 2f, r * 0.9f)
        )
    }
}

private fun DrawScope.drawPlayer3D(
    cam: Camera3D,
    p: PitchPlayer,
    isControlled: Boolean,
    homeMain: Color,
    homeDark: Color,
    awayMain: Color,
    awayDark: Color,
    textMeasurer: TextMeasurer
) {
    val wx = Camera3D.pitchX(p.x)
    val wz = Camera3D.pitchZ(p.y)
    val diveShift = if (p.isGk && p.diveTimer > 0f) p.diveDir * 0.85f * (p.diveTimer / 0.65f) else 0f

    val footCenter = cam.project(Vec3(wx, 0.02f, wz)) ?: return
    val hipPt = cam.project(Vec3(wx + diveShift * 0.35f, if (p.diveTimer > 0f) 0.65f else 0.85f, wz)) ?: return
    val shoulderPt = cam.project(Vec3(wx + diveShift * 0.72f, if (p.diveTimer > 0f) 1.05f else 1.48f, wz)) ?: return
    val headPt = cam.project(Vec3(wx + diveShift, if (p.diveTimer > 0f) 1.25f else 1.76f, wz)) ?: return

    val pxHeight = (footCenter.sy - headPt.sy).coerceIn(14f, 130f)
    val torsoW = (pxHeight * 0.34f).coerceIn(6f, 44f)
    val headR = (pxHeight * 0.13f).coerceIn(3f, 17f)

    val speedFactor = hypot(p.vx, p.vy).coerceIn(0f, 0.38f) / 0.38f
    val stride = sin(p.stridePhase) * 0.34f * speedFactor
    val leftFootWorld = Vec3(wx - 0.16f, 0.04f + kotlin.math.max(0f, stride) * 0.3f, wz + stride)
    val rightFootWorld = Vec3(wx + 0.16f, 0.04f + kotlin.math.max(0f, -stride) * 0.3f, wz - stride)
    val lfPt = cam.project(leftFootWorld) ?: footCenter
    val rfPt = cam.project(rightFootWorld) ?: footCenter

    val jerseyMain = when {
        p.isGk && p.isHome -> ChampionshipGold
        p.isGk && !p.isHome -> Color(0xFFFB923C)
        p.isHome -> homeMain
        else -> awayMain
    }
    val jerseyDark = when {
        p.isGk && p.isHome -> Color(0xFFB45309)
        p.isGk && !p.isHome -> Color(0xFFC2410C)
        p.isHome -> homeDark
        else -> awayDark
    }
    val shortsColor = if (p.isHome) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val skinColor = Color(0xFFE5B890)
    val legStroke = (torsoW * 0.28f).coerceIn(2f, 10f)
    val armStroke = (torsoW * 0.20f).coerceIn(1.5f, 7f)

    // Animated Arms (outstretched when GK diving!)
    val armSwing = sin(p.stridePhase) * torsoW * 0.32f * speedFactor
    if (p.isGk && p.diveTimer > 0f) {
        drawLine(jerseyMain, Offset(shoulderPt.sx, shoulderPt.sy), Offset(headPt.sx + p.diveDir * torsoW * 0.9f, headPt.sy - headR), strokeWidth = armStroke, cap = StrokeCap.Round)
    } else {
        drawLine(skinColor, Offset(shoulderPt.sx - torsoW * 0.45f, shoulderPt.sy + 2f), Offset(shoulderPt.sx - torsoW * 0.62f, hipPt.sy - armSwing), strokeWidth = armStroke, cap = StrokeCap.Round)
        drawLine(skinColor, Offset(shoulderPt.sx + torsoW * 0.45f, shoulderPt.sy + 2f), Offset(shoulderPt.sx + torsoW * 0.62f, hipPt.sy + armSwing), strokeWidth = armStroke, cap = StrokeCap.Round)
    }

    // Legs + Boots
    drawLine(skinColor, Offset(hipPt.sx - torsoW * 0.22f, hipPt.sy), Offset(lfPt.sx, lfPt.sy), strokeWidth = legStroke)
    drawLine(skinColor, Offset(hipPt.sx + torsoW * 0.22f, hipPt.sy), Offset(rfPt.sx, rfPt.sy), strokeWidth = legStroke)
    drawCircle(Color(0xFF0B0F1A), radius = (legStroke * 0.65f).coerceAtLeast(2f), center = Offset(lfPt.sx, lfPt.sy))
    drawCircle(Color(0xFF0B0F1A), radius = (legStroke * 0.65f).coerceAtLeast(2f), center = Offset(rfPt.sx, rfPt.sy))

    // Shorts
    drawRect(
        color = shortsColor,
        topLeft = Offset(hipPt.sx - torsoW * 0.44f, hipPt.sy - pxHeight * 0.11f),
        size = androidx.compose.ui.geometry.Size(torsoW * 0.88f, pxHeight * 0.16f)
    )

    // Jersey
    val torsoTop = shoulderPt.sy
    val torsoBot = hipPt.sy - pxHeight * 0.05f
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(jerseyDark, jerseyMain, jerseyDark)),
        topLeft = Offset(shoulderPt.sx - torsoW * 0.50f, torsoTop),
        size = androidx.compose.ui.geometry.Size(torsoW, (torsoBot - torsoTop).coerceAtLeast(4f)),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(torsoW * 0.25f, torsoW * 0.25f)
    )

    if (pxHeight >= 28f) {
        val textLum = jerseyMain.red * 0.3f + jerseyMain.green * 0.6f + jerseyMain.blue * 0.1f
        val numText = textMeasurer.measure(
            text = p.number.toString(),
            style = TextStyle(
                color = if (textLum > 0.65f) StadiumMidnight else Color.White,
                fontSize = (pxHeight * 0.17f).coerceIn(7f, 16f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        drawText(
            textLayoutResult = numText,
            topLeft = Offset(
                shoulderPt.sx - numText.size.width / 2f,
                (torsoTop + torsoBot) * 0.5f - numText.size.height / 2f
            )
        )
    }

    // Head & Hair
    drawCircle(
        color = skinColor,
        radius = headR,
        center = Offset(headPt.sx, headPt.sy)
    )
    drawArc(
        color = Color(0xFF1E293B),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headPt.sx - headR, headPt.sy - headR * 1.05f),
        size = androidx.compose.ui.geometry.Size(headR * 2f, headR * 1.5f)
    )

    if (isControlled) {
        val markerY = headPt.sy - headR - 10f
        val tri = Path().apply {
            moveTo(headPt.sx, markerY + 7f)
            lineTo(headPt.sx - 7f, markerY - 4f)
            lineTo(headPt.sx + 7f, markerY - 4f)
            close()
        }
        drawPath(tri, color = ChampionshipGold)

        val labelResult = textMeasurer.measure(
            text = p.name,
            style = TextStyle(
                color = ChampionshipGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(
            textLayoutResult = labelResult,
            topLeft = Offset(headPt.sx - labelResult.size.width / 2f, markerY - labelResult.size.height - 6f)
        )
    }
}

private fun DrawScope.drawBall3D(cam: Camera3D, ball: PitchBall) {
    val bx = Camera3D.pitchX(ball.x)
    val bz = Camera3D.pitchZ(ball.y)
    val world = Vec3(bx, 0.25f + ball.z, bz)
    val pt = cam.project(world) ?: return
    val radius = (0.34f * pt.scale).coerceIn(5.5f, 20f)

    // Subtle motion trail on high-speed shots/passes
    val spd = hypot(ball.vx, ball.vy)
    if (ball.ownerTeam < 0 && spd > 0.50f) {
        val prevWorld = Vec3(
            Camera3D.pitchX(ball.x - ball.vx * 0.04f),
            (0.25f + ball.z - ball.vz * 0.03f).coerceAtLeast(0.18f),
            Camera3D.pitchZ(ball.y - ball.vy * 0.04f)
        )
        cam.project(prevWorld)?.let { prevPt ->
            drawLine(
                color = ElectricCyan.copy(alpha = 0.42f),
                start = Offset(prevPt.sx, prevPt.sy),
                end = Offset(pt.sx, pt.sy),
                strokeWidth = radius * 1.15f,
                cap = StrokeCap.Round
            )
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF64748B)),
            center = Offset(pt.sx - radius * 0.28f, pt.sy - radius * 0.28f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = Offset(pt.sx, pt.sy)
    )
    drawCircle(
        color = StadiumMidnight,
        radius = radius * 0.34f,
        center = Offset(pt.sx, pt.sy)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius,
        center = Offset(pt.sx, pt.sy),
        style = Stroke(width = 1.2f)
    )
}

private fun DrawScope.drawLine3D(
    cam: Camera3D,
    a: Vec3,
    b: Vec3,
    color: Color,
    strokeWidth: Float
) {
    val seg = cam.projectClippedSegment(a, b) ?: return
    drawLine(
        color = color,
        start = Offset(seg.first.sx, seg.first.sy),
        end = Offset(seg.second.sx, seg.second.sy),
        strokeWidth = strokeWidth
    )
}

private fun DrawScope.drawQuad3D(
    cam: Camera3D,
    worldPts: List<Vec3>,
    color: Color
) {
    val pts = cam.projectClippedPolygon(worldPts)
    if (pts.size < 3) return
    val path = Path().apply {
        moveTo(pts[0].sx, pts[0].sy)
        for (i in 1 until pts.size) {
            lineTo(pts[i].sx, pts[i].sy)
        }
        close()
    }
    drawPath(path = path, color = color)
}
