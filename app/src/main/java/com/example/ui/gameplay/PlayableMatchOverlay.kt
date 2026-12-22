package com.example.ui.gameplay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.MatchStance
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MaverickFlame
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

enum class ControllerLayoutMode(val titleAr: String) {
    CLASSIC_ARC("قوس احترافي"),
    COMPACT_DIAMOND("ماسي مدمج"),
    LEFTY_MIRROR("معكوس (يسار)")
}

private data class ButtonSpot(val x: Dp, val y: Dp, val size: Dp)

private data class PadGeometry(
    val padWidth: Dp,
    val padHeight: Dp,
    val joySize: Dp,
    val shoot: ButtonSpot,
    val pass: ButtonSpot,
    val through: ButtonSpot,
    val sprint: ButtonSpot,
    val skill: ButtonSpot
)

private fun geometryFor(mode: ControllerLayoutMode): PadGeometry = when (mode) {
    ControllerLayoutMode.CLASSIC_ARC -> PadGeometry(
        padWidth = 228.dp,
        padHeight = 166.dp,
        joySize = 128.dp,
        shoot = ButtonSpot(x = 148.dp, y = 84.dp, size = 72.dp),
        pass = ButtonSpot(x = 76.dp, y = 98.dp, size = 60.dp),
        through = ButtonSpot(x = 84.dp, y = 30.dp, size = 54.dp),
        sprint = ButtonSpot(x = 156.dp, y = 16.dp, size = 54.dp),
        skill = ButtonSpot(x = 12.dp, y = 96.dp, size = 50.dp)
    )
    ControllerLayoutMode.COMPACT_DIAMOND -> PadGeometry(
        padWidth = 198.dp,
        padHeight = 154.dp,
        joySize = 116.dp,
        shoot = ButtonSpot(x = 126.dp, y = 78.dp, size = 66.dp),
        pass = ButtonSpot(x = 62.dp, y = 88.dp, size = 56.dp),
        through = ButtonSpot(x = 68.dp, y = 26.dp, size = 50.dp),
        sprint = ButtonSpot(x = 132.dp, y = 14.dp, size = 50.dp),
        skill = ButtonSpot(x = 6.dp, y = 62.dp, size = 48.dp)
    )
    ControllerLayoutMode.LEFTY_MIRROR -> PadGeometry(
        padWidth = 228.dp,
        padHeight = 166.dp,
        joySize = 128.dp,
        // Mirrored ergonomic arc for Left-Hand Action / Right-Hand Joystick
        shoot = ButtonSpot(x = 8.dp, y = 84.dp, size = 72.dp),
        pass = ButtonSpot(x = 92.dp, y = 98.dp, size = 60.dp),
        through = ButtonSpot(x = 90.dp, y = 30.dp, size = 54.dp),
        sprint = ButtonSpot(x = 18.dp, y = 16.dp, size = 54.dp),
        skill = ButtonSpot(x = 166.dp, y = 96.dp, size = 50.dp)
    )
}

@Composable
fun PlayableMatchOverlay(
    match: PlayableMatchState,
    onJoystickInput: (Float, Float, Boolean, Boolean) -> Unit,
    onPass: (Boolean) -> Unit,
    onShoot: (Float, Float) -> Unit,
    onFinesseShoot: (Float) -> Unit = {},
    onCycleFcIq: () -> Unit = {},
    onSkill: () -> Unit,
    onTackleOrSwitch: (Boolean) -> Unit,
    onResolvePenalty: (Int) -> Unit,
    onSetStance: (MatchStance) -> Unit,
    onCycleCamera: () -> Unit,
    onTogglePause: () -> Unit,
    onCloseMatch: () -> Unit
) {
    val textMeasurer = rememberTextMeasurer()
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }
    var joyOriginX by remember { mutableFloatStateOf(0f) }
    var joyOriginY by remember { mutableFloatStateOf(0f) }
    var sprintHeld by remember { mutableStateOf(false) }
    var sprintLocked by remember { mutableStateOf(false) }
    var pressingHeld by remember { mutableStateOf(false) }
    var layoutMode by remember { mutableStateOf(ControllerLayoutMode.CLASSIC_ARC) }

    var chargingShot by remember { mutableStateOf(false) }
    var shotPower by remember { mutableFloatStateOf(0f) }

    val activeSprint = sprintHeld || sprintLocked
    val intendedPassIdx = remember(match.ball, match.players, joyX, joyY) {
        PlayableMatchEngine.intendedPassTarget(match, joyX, joyY)
    }

    // Forward joystick, sprint, and active-press states smoothly to the engine
    LaunchedEffect(joyX, joyY, activeSprint, pressingHeld) {
        onJoystickInput(joyX, joyY, activeSprint, pressingHeld)
    }

    // Charge shot power bar while user holds SHOOT
    LaunchedEffect(chargingShot) {
        if (chargingShot) {
            shotPower = 0.25f
            while (chargingShot) {
                delay(24L)
                shotPower = (shotPower + 0.045f).coerceAtMost(1.0f)
            }
        } else {
            shotPower = 0f
        }
    }

    Dialog(
        onDismissRequest = { if (match.finished) onCloseMatch() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StadiumMidnight)
                .systemBarsPadding()
        ) {
            // Full-bleed 3D Interactive Football Stadium Viewport
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStadium3DMatch(
                    state = match,
                    textMeasurer = textMeasurer,
                    intendedPassIdx = intendedPassIdx
                )
            }

            // Top Compact Broadcast Bar + Inline Stance + Camera & Controller Layout Switchers
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StadiumMidnight.copy(alpha = 0.90f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StadiumBorder, RoundedCornerShape(6.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 3.dp, height = 28.dp)
                                .background(PitchEmerald)
                        )
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text(
                                text = match.titleAr,
                                fontSize = 9.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${match.homeClub} ${match.homeGoals} - ${match.awayGoals} ${match.awayClub}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Inline Tactical Stance + FC IQ Switcher
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MatchStance.entries.forEach { stance ->
                                val selected = match.stance == stance
                                Surface(
                                    onClick = { onSetStance(stance) },
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (selected) PitchEmerald else StadiumCard,
                                    modifier = Modifier.border(
                                        1.dp,
                                        if (selected) PitchEmerald else StadiumBorder,
                                        RoundedCornerShape(4.dp)
                                    )
                                ) {
                                    Text(
                                        text = stance.titleAr,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) StadiumMidnight else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // FC 27 Live FC IQ Tactic Switcher Pill
                            Surface(
                                onClick = onCycleFcIq,
                                shape = RoundedCornerShape(4.dp),
                                color = ElectricCyan.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                    .testTag("btn_fciq_tactic")
                            ) {
                                Text(
                                    text = "IQ: ${match.fcIqTactic.titleAr}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PitchEmerald)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (match.finished) "FT" else "${match.displayMinute}'",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = StadiumMidnight
                                )
                            }

                            // Controller Button Arrangement Switcher
                            Surface(
                                onClick = {
                                    val modes = ControllerLayoutMode.entries
                                    layoutMode = modes[(layoutMode.ordinal + 1) % modes.size]
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = ChampionshipGold.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .testTag("btn_controller_layout")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Gamepad,
                                        contentDescription = "تبديل أماكن الأزرار",
                                        tint = ChampionshipGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = layoutMode.titleAr,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampionshipGold
                                    )
                                }
                            }

                            // 3D Camera Switcher
                            Surface(
                                onClick = onCycleCamera,
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricCyan.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .testTag("btn_camera_3d")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Videocam,
                                        contentDescription = "تبديل الكاميرا 3D",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = match.cameraMode.titleAr,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan
                                    )
                                }
                            }

                            IconButton(onClick = onTogglePause, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    imageVector = if (match.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                    contentDescription = "إيقاف مؤقت",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            if (match.finished || match.paused) {
                                IconButton(onClick = onCloseMatch, modifier = Modifier.size(28.dp)) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "خروج",
                                        tint = ErrorCrimson,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (match.isVsaMode && !match.vsaChanceLabel.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ChampionshipGold)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .testTag("vsa_chance_badge")
                        ) {
                            Text(
                                text = "VSA • ${match.vsaChanceLabel}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = StadiumMidnight
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(StadiumMidnight.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = match.commentaryBanner,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Active PlayStyle+ floating chip
                AnimatedVisibility(
                    visible = !match.activePlayStyle.isNullOrBlank(),
                    enter = scaleIn(),
                    exit = scaleOut(),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PitchEmerald)
                            .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = match.activePlayStyle ?: "",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = StadiumMidnight
                        )
                    }
                }
            }

            // Compact Bottom-Center Tactical Mini-Radar (11v11 dots)
            if (!match.finished && !match.penalty.active) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .size(width = 56.dp, height = 74.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(StadiumMidnight.copy(alpha = 0.80f))
                        .border(1.dp, PitchEmerald.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rw = size.width
                        val rh = size.height
                        drawLine(Color.White.copy(alpha = 0.28f), Offset(0f, rh / 2f), Offset(rw, rh / 2f), 1.5f)
                        drawCircle(Color.White.copy(alpha = 0.2f), radius = rw * 0.16f, center = Offset(rw / 2f, rh / 2f))
                        match.players.forEachIndexed { idx, p ->
                            val c = when {
                                p.isHome && idx == match.controlledHomeIndex -> ChampionshipGold
                                p.isHome -> ElectricCyan
                                else -> ErrorCrimson
                            }
                            drawCircle(
                                c,
                                radius = if (idx == match.controlledHomeIndex) 3.8f else 2.4f,
                                center = Offset(p.x * rw, p.y * rh)
                            )
                        }
                        drawCircle(Color.White, radius = 3f, center = Offset(match.ball.x * rw, match.ball.y * rh))
                    }
                }
            }

            // Shot Power Meter with Green Timed Finishing Sweet Spot (70% - 88%)
            if (chargingShot) {
                val inGreenZone = shotPower in 0.70f..0.88f
                val overcharged = shotPower > 0.94f
                val barColor = when {
                    overcharged -> ErrorCrimson
                    inGreenZone -> Color(0xFF00E676)
                    shotPower > 0.52f -> ChampionshipGold
                    else -> PitchEmerald
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumMidnight.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 94.dp)
                        .widthIn(max = 270.dp)
                        .fillMaxWidth()
                        .border(1.2.dp, if (inGreenZone) Color(0xFF00E676) else StadiumBorder, RoundedCornerShape(8.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    inGreenZone -> "GREEN TIMED! ${(shotPower * 100).toInt()}%"
                                    overcharged -> "عالية جداً! ${(shotPower * 100).toInt()}%"
                                    else -> "قوة التسديدة: ${(shotPower * 100).toInt()}%"
                                },
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = barColor
                            )
                            Text(
                                text = "GREEN ZONE • 70-88%",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = Color(0xFF00E676)
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        ) {
                            val w = size.width
                            val h = size.height
                            // Track
                            drawRoundRect(
                                color = StadiumCardElevated,
                                size = Size(w, h),
                                cornerRadius = CornerRadius(h / 2f, h / 2f)
                            )
                            // Green Sweet Spot zone (70% to 88%)
                            drawRect(
                                color = Color(0xFF00E676).copy(alpha = 0.35f),
                                topLeft = Offset(w * 0.70f, 0f),
                                size = Size(w * 0.18f, h)
                            )
                            // Red Overcharge zone (94% to 100%)
                            drawRect(
                                color = ErrorCrimson.copy(alpha = 0.35f),
                                topLeft = Offset(w * 0.94f, 0f),
                                size = Size(w * 0.06f, h)
                            )
                            // Active Charge Fill
                            drawRoundRect(
                                color = barColor,
                                size = Size((w * shotPower).coerceAtLeast(4f), h),
                                cornerRadius = CornerRadius(h / 2f, h / 2f)
                            )
                            // Sweet spot border markers
                            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.70f, 0f), Offset(w * 0.70f, h), 2f)
                            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.88f, 0f), Offset(w * 0.88f, h), 2f)
                            // Glowing needle indicator
                            val needleX = (w * shotPower).coerceIn(2f, w - 2f)
                            drawLine(Color.White, Offset(needleX, 0f), Offset(needleX, h), 4f)
                        }
                    }
                }
            }

            // Ergonomic Console Thumb-Arc Controls + Responsive Touch Joystick
            if (!match.finished && !match.penalty.active) {
                val homeHasBall = match.ball.ownerTeam == 0
                val geom = geometryFor(layoutMode)
                val isLefty = layoutMode == ControllerLayoutMode.LEFTY_MIRROR

                // 1) Magnetic Floating 360° Virtual Analog Joystick + Directional Arrow Wedge
                Box(
                    modifier = Modifier
                        .align(if (isLefty) Alignment.BottomEnd else Alignment.BottomStart)
                        .padding(
                            start = if (isLefty) 0.dp else 18.dp,
                            end = if (isLefty) 18.dp else 0.dp,
                            bottom = 14.dp
                        )
                        .size(geom.joySize)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    StadiumCard.copy(alpha = 0.55f),
                                    StadiumMidnight.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .border(
                            width = if (activeSprint) 2.5.dp else 1.8.dp,
                            color = if (activeSprint) PitchEmerald.copy(alpha = 0.95f) else ElectricCyan.copy(alpha = 0.55f),
                            shape = CircleShape
                        )
                        .pointerInput(geom.joySize) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                val defaultCenter = Offset(size.width / 2f, size.height / 2f)
                                val maxShift = size.width * 0.14f
                                val anchor = Offset(
                                    (down.position.x).coerceIn(defaultCenter.x - maxShift, defaultCenter.x + maxShift),
                                    (down.position.y).coerceIn(defaultCenter.y - maxShift, defaultCenter.y + maxShift)
                                )
                                joyOriginX = anchor.x - defaultCenter.x
                                joyOriginY = anchor.y - defaultCenter.y
                                val maxR = (size.width * 0.36f).coerceAtLeast(1f)

                                fun updateFromPos(pos: Offset) {
                                    val dx = pos.x - anchor.x
                                    val dy = pos.y - anchor.y
                                    val dist = hypot(dx, dy)
                                    if (dist < 4f) {
                                        joyX = 0f
                                        joyY = 0f
                                    } else {
                                        val clamped = dist.coerceAtMost(maxR)
                                        joyX = (dx / dist) * (clamped / maxR)
                                        joyY = (dy / dist) * (clamped / maxR)
                                    }
                                }

                                updateFromPos(down.position)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val activeChange = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                    if (activeChange == null || !activeChange.pressed) {
                                        break
                                    }
                                    activeChange.consume()
                                    updateFromPos(activeChange.position)
                                }
                                joyX = 0f
                                joyY = 0f
                                joyOriginX = 0f
                                joyOriginY = 0f
                            }
                        }
                        .testTag("virtual_joystick"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f + joyOriginX
                        val cy = size.height / 2f + joyOriginY
                        val radius = size.minDimension * 0.44f
                        val accent = if (activeSprint) PitchEmerald else ElectricCyan
                        val mag = hypot(joyX, joyY)

                        // Glowing outer sprint ring
                        if (activeSprint) {
                            drawCircle(
                                color = PitchEmerald.copy(alpha = 0.25f),
                                radius = size.minDimension * 0.48f,
                                center = Offset(size.width / 2f, size.height / 2f),
                                style = Stroke(width = 5f)
                            )
                        }
                        // Inner guide ring
                        drawCircle(
                            color = accent.copy(alpha = 0.22f),
                            radius = radius * 0.62f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2f)
                        )
                        // Directional Neon Chevron / Arrow Wedge pointing in stick direction
                        if (mag > 0.14f) {
                            val angleDeg = (atan2(joyY.toDouble(), joyX.toDouble()) * 180.0 / PI).toFloat()
                            rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                                val arrowPath = Path().apply {
                                    moveTo(cx + radius * 0.94f, cy)
                                    lineTo(cx + radius * 0.60f, cy - 12f)
                                    lineTo(cx + radius * 0.68f, cy)
                                    lineTo(cx + radius * 0.60f, cy + 12f)
                                    close()
                                }
                                drawPath(arrowPath, color = accent.copy(alpha = 0.92f))
                            }
                        }
                        val knobX = cx + joyX * (size.width * 0.30f)
                        val knobY = cy + joyY * (size.height * 0.30f)
                        drawCircle(
                            color = accent.copy(alpha = 0.28f),
                            radius = 34f,
                            center = Offset(knobX, knobY)
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.95f),
                            radius = 22f,
                            center = Offset(knobX, knobY)
                        )
                        drawCircle(
                            color = StadiumMidnight,
                            radius = 7f,
                            center = Offset(knobX, knobY)
                        )
                    }
                }

                // 2) Circular Console Thumb-Arc Action Pad (5 rearranged ergonomic buttons)
                Box(
                    modifier = Modifier
                        .align(if (isLefty) Alignment.BottomStart else Alignment.BottomEnd)
                        .padding(
                            start = if (isLefty) 14.dp else 0.dp,
                            end = if (isLefty) 0.dp else 14.dp,
                            bottom = 12.dp
                        )
                        .size(width = geom.padWidth, height = geom.padHeight)
                ) {
                    // A) PRIMARY SHOOT (Attack) / SLIDE TACKLE (Defense)
                    Box(
                        modifier = Modifier
                            .offset(x = geom.shoot.x, y = geom.shoot.y)
                            .size(geom.shoot.size)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    if (homeHasBall) {
                                        listOf(Color(0xFF00E676), PitchEmerald)
                                    } else {
                                        listOf(ErrorCrimson.copy(alpha = 0.95f), Color(0xFFB71C1C))
                                    }
                                )
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                            .pointerInput(homeHasBall) {
                                detectTapGestures(
                                    onPress = {
                                        if (homeHasBall) {
                                            chargingShot = true
                                            tryAwaitRelease()
                                            val finalPower = shotPower.coerceAtLeast(0.42f)
                                            chargingShot = false
                                            onShoot(finalPower, joyX)
                                        } else {
                                            onTackleOrSwitch(false)
                                        }
                                    }
                                )
                            }
                            .testTag("btn_shoot"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (homeHasBall) Icons.Filled.SportsSoccer else Icons.Filled.Shield,
                                contentDescription = if (homeHasBall) "تسديد" else "افتكاك",
                                tint = if (homeHasBall) StadiumMidnight else Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = if (homeHasBall) "تسديد" else "افتكاك",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (homeHasBall) StadiumMidnight else Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // B) PASS (Attack) / PRESS & CONTAIN (Defense: hold to press, tap to lunge)
                    Box(
                        modifier = Modifier
                            .offset(x = geom.pass.x, y = geom.pass.y)
                            .size(geom.pass.size)
                            .clip(CircleShape)
                            .background(
                                if (homeHasBall) {
                                    ElectricCyan.copy(alpha = 0.92f)
                                } else if (pressingHeld) {
                                    ChampionshipGold
                                } else {
                                    ElectricCyan.copy(alpha = 0.34f)
                                }
                            )
                            .border(
                                2.dp,
                                if (!homeHasBall && pressingHeld) ChampionshipGold else ElectricCyan,
                                CircleShape
                            )
                            .pointerInput(homeHasBall) {
                                detectTapGestures(
                                    onPress = {
                                        if (homeHasBall) {
                                            tryAwaitRelease()
                                            onPass(false)
                                        } else {
                                            val t0 = System.currentTimeMillis()
                                            pressingHeld = true
                                            val released = tryAwaitRelease()
                                            pressingHeld = false
                                            if (released && System.currentTimeMillis() - t0 < 230L) {
                                                onTackleOrSwitch(false)
                                            }
                                        }
                                    }
                                )
                            }
                            .testTag("btn_pass_tackle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (homeHasBall) Icons.AutoMirrored.Filled.Forward else Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = if (homeHasBall) "تمرير" else "ضغط",
                                tint = if (homeHasBall || pressingHeld) StadiumMidnight else TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (homeHasBall) "تمرير" else "ضغط",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (homeHasBall || pressingHeld) StadiumMidnight else TextPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // C) THROUGH BALL (Attack) / SWITCH PLAYER (Defense)
                    CircularActionButton(
                        spot = geom.through,
                        label = if (homeHasBall) "بينية" else "تبديل",
                        icon = if (homeHasBall) Icons.Filled.Bolt else Icons.Filled.SwapHoriz,
                        bgColor = if (homeHasBall) ChampionshipGold.copy(alpha = 0.28f) else StadiumCard.copy(alpha = 0.80f),
                        borderColor = if (homeHasBall) ChampionshipGold else ElectricCyan,
                        contentColor = if (homeHasBall) ChampionshipGold else TextPrimary,
                        tag = if (homeHasBall) "btn_through" else "btn_switch",
                        onClick = {
                            if (homeHasBall) onPass(true) else onTackleOrSwitch(true)
                        }
                    )

                    // D) SPRINT (ALWAYS VISIBLE — Hold to sprint, quick tap locks/unlocks sprint)
                    Box(
                        modifier = Modifier
                            .offset(x = geom.sprint.x, y = geom.sprint.y)
                            .size(geom.sprint.size)
                            .clip(CircleShape)
                            .background(
                                if (activeSprint) ChampionshipGold else StadiumCard.copy(alpha = 0.80f)
                            )
                            .border(2.dp, ChampionshipGold, CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        val t0 = System.currentTimeMillis()
                                        sprintHeld = true
                                        val released = tryAwaitRelease()
                                        sprintHeld = false
                                        if (released && System.currentTimeMillis() - t0 < 210L) {
                                            sprintLocked = !sprintLocked
                                        }
                                    }
                                )
                            }
                            .testTag("btn_sprint"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = "سبرينت",
                                tint = if (activeSprint) StadiumMidnight else ChampionshipGold,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = if (sprintLocked) "سريع 🔒" else "سبرينت",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (activeSprint) StadiumMidnight else ChampionshipGold,
                                fontSize = 9.sp
                            )
                        }
                    }

                    // E) SKILL MOVE (Attack) / CLOSE LUNGE (Defense)
                    CircularActionButton(
                        spot = geom.skill,
                        label = if (homeHasBall) "مهارة" else "اندفاع",
                        icon = Icons.Filled.Bolt,
                        bgColor = if (homeHasBall) MaverickFlame.copy(alpha = 0.34f) else StadiumCard.copy(alpha = 0.78f),
                        borderColor = MaverickFlame,
                        contentColor = TextPrimary,
                        tag = "btn_skill",
                        onClick = {
                            if (homeHasBall) onSkill() else onTackleOrSwitch(false)
                        }
                    )

                    // F) DEDICATED R2 FINESSE SHOT (Visible when attacking)
                    if (homeHasBall) {
                        Surface(
                            onClick = { onFinesseShoot(joyX) },
                            shape = RoundedCornerShape(50),
                            color = ChampionshipGold.copy(alpha = 0.90f),
                            modifier = Modifier
                                .offset(x = if (isLefty) 130.dp else 8.dp, y = 24.dp)
                                .height(48.dp)
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(50))
                                .testTag("btn_finesse")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = "تسديدة مقوّسة",
                                    tint = StadiumMidnight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "R2 مقوّسة",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = StadiumMidnight
                                )
                            }
                        }
                    }
                }
            }

            // Goal Celebration Overlay
            AnimatedVisibility(
                visible = match.goalBannerText != null,
                enter = scaleIn(),
                exit = scaleOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ChampionshipGold,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = match.goalBannerText ?: "",
                        style = MaterialTheme.typography.headlineLarge,
                        color = StadiumMidnight,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }

            // Interactive Penalty Shootout Overlay
            if (match.penalty.active) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StadiumMidnight.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "ضربة جزاء! اختر زاوية التسديد",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampionshipGold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onResolvePenalty(0) },
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight)
                            ) { Text("يسار المرمى", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = { onResolvePenalty(1) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StadiumMidnight)
                            ) { Text("في المنتصف", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = { onResolvePenalty(2) },
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight)
                            ) { Text("يمين المرمى", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            // Full-Time Summary Card (scrollable in landscape)
            if (match.finished) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StadiumMidnight.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .padding(16.dp)
                            .border(1.5.dp, ChampionshipGold, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (match.homeGoals > match.awayGoals) "انتصار مستحق!" else if (match.homeGoals == match.awayGoals) "تعادل مثير!" else "نهاية المباراة",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${match.homeClub} ${match.homeGoals} - ${match.awayGoals} ${match.awayClub}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            StatCompareRow("الاستحواذ", "${match.stats.homePossessionPct}%", "${100 - match.stats.homePossessionPct}%")
                            StatCompareRow("التسديدات (على المرمى)", "${match.stats.homeShots} (${match.stats.homeShotsOnTarget})", "${match.stats.awayShots}")
                            StatCompareRow("التمريرات / المهارات", "${match.stats.passesCompleted} / ${match.stats.skillsPerformed}", "-")
                            StatCompareRow("الافتكاكات الناجحة", "${match.stats.tacklesWon}", "-")
                            StatCompareRow("خبرة UFL / السمعة", "XP +${match.xpEarned}", "RP +${match.rpEarned}")
                            StatCompareRow("تكتيك FC IQ", match.fcIqTactic.titleAr, match.fcIqTactic.badgeEn)

                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onCloseMatch,
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("match_finish_close_button")
                            ) {
                                Text("استلام المكافآت وحفظ النتيجة", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularActionButton(
    spot: ButtonSpot,
    label: String,
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    contentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .offset(x = spot.x, y = spot.y)
            .size(spot.size)
            .border(1.8.dp, borderColor, CircleShape)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun StatCompareRow(label: String, homeVal: String, awayVal: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(StadiumMidnight)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(homeVal, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = PitchEmerald)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(awayVal, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = ElectricCyan)
    }
}
