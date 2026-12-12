package com.example.ui.gameplay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.hypot

@Composable
fun PlayableMatchOverlay(
    match: PlayableMatchState,
    onJoystickInput: (Float, Float, Boolean) -> Unit,
    onPass: (Boolean) -> Unit,
    onShoot: (Float, Float) -> Unit,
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
    var sprinting by remember { mutableStateOf(false) }

    var chargingShot by remember { mutableStateOf(false) }
    var shotPower by remember { mutableFloatStateOf(0f) }

    // Forward joystick state smoothly every frame while active
    LaunchedEffect(joyX, joyY, sprinting) {
        onJoystickInput(joyX, joyY, sprinting)
    }

    // Charge shot power bar while user holds the SHOOT button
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StadiumMidnight)
                .systemBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Scoreboard Broadcast Bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.titleAr,
                            fontSize = 11.sp,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${match.homeClub} ${match.homeGoals} - ${match.awayGoals} ${match.awayClub}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PitchEmerald.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (match.finished) "FT" else "${match.displayMinute}'",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = PitchEmerald
                            )
                        }

                        Surface(
                            onClick = onCycleCamera,
                            shape = RoundedCornerShape(8.dp),
                            color = ElectricCyan.copy(alpha = 0.16f),
                            modifier = Modifier
                                .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .testTag("btn_camera_3d")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Videocam,
                                    contentDescription = "تبديل الكاميرا 3D",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = match.cameraMode.titleAr,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan
                                )
                            }
                        }

                        IconButton(onClick = onTogglePause, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = if (match.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = "إيقاف مؤقت",
                                tint = TextPrimary
                            )
                        }
                        if (match.finished || match.paused) {
                            IconButton(onClick = onCloseMatch, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "خروج", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }

            // Live Tactical Stance + Commentary Ticker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatchStance.entries.forEach { stance ->
                    val selected = match.stance == stance
                    Surface(
                        onClick = { onSetStance(stance) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) PitchEmerald else StadiumCard,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stance.titleAr,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) StadiumMidnight else TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = match.commentaryBanner,
                style = MaterialTheme.typography.bodyMedium,
                color = ElectricCyan,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // 3D Interactive Football Stadium Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, PitchEmerald.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawStadium3DMatch(state = match, textMeasurer = textMeasurer)
                }

                // Compact Tactical Mini-Radar (FIFA-style bottom-right radar)
                if (!match.finished && !match.penalty.active) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(width = 64.dp, height = 92.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StadiumMidnight.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val rw = size.width
                            val rh = size.height
                            drawLine(Color.White.copy(alpha = 0.3f), Offset(0f, rh / 2f), Offset(rw, rh / 2f), 1.5f)
                            match.players.forEachIndexed { idx, p ->
                                val c = when {
                                    p.isHome && idx == match.controlledHomeIndex -> ChampionshipGold
                                    p.isHome -> ElectricCyan
                                    else -> ErrorCrimson
                                }
                                drawCircle(c, radius = if (idx == match.controlledHomeIndex) 4.2f else 3f, center = Offset(p.x * rw, p.y * rh))
                            }
                            drawCircle(Color.White, radius = 3.2f, center = Offset(match.ball.x * rw, match.ball.y * rh))
                        }
                    }
                }

                // Goal Celebration Overlay
                androidx.compose.animation.AnimatedVisibility(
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

                // Full-Time Summary Card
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
                                .fillMaxWidth()
                                .padding(18.dp)
                                .border(1.5.dp, ChampionshipGold, RoundedCornerShape(22.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (match.homeGoals > match.awayGoals) "انتصار مستحق!" else if (match.homeGoals == match.awayGoals) "تعادل مثير!" else "نهاية المباراة",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ChampionshipGold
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

                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onCloseMatch,
                                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("match_finish_close_button")
                                ) {
                                    Text("استلام المكافآت وحفظ النتيجة", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Shot Power Meter when charging
            if (chargingShot) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "قوة التسديدة: ${(shotPower * 100).toInt()}%",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (shotPower > 0.92f) ErrorCrimson else PitchEmerald
                    )
                    LinearProgressIndicator(
                        progress = { shotPower },
                        color = if (shotPower > 0.92f) ErrorCrimson else if (shotPower > 0.55f) ChampionshipGold else PitchEmerald,
                        trackColor = StadiumCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            // Bottom Dual-Thumb Controls (Joystick Left + FIFA Action Buttons Right)
            if (!match.finished) {
                val homeHasBall = match.ball.ownerTeam == 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Virtual Analog Joystick
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .background(StadiumCard)
                            .border(2.dp, ElectricCyan.copy(alpha = 0.45f), CircleShape)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = { joyX = 0f; joyY = 0f },
                                    onDragCancel = { joyX = 0f; joyY = 0f }
                                ) { change, dragAmount ->
                                    change.consume()
                                    val maxR = size.width / 2f
                                    val rawX = joyX * maxR + dragAmount.x
                                    val rawY = joyY * maxR + dragAmount.y
                                    val dist = hypot(rawX, rawY).coerceAtLeast(1f)
                                    val clamped = dist.coerceAtMost(maxR)
                                    joyX = (rawX / dist) * (clamped / maxR)
                                    joyY = (rawY / dist) * (clamped / maxR)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val knobX = cx + joyX * (size.width * 0.34f)
                            val knobY = cy + joyY * (size.height * 0.34f)
                            drawCircle(
                                color = ElectricCyan.copy(alpha = 0.25f),
                                radius = 32f,
                                center = Offset(knobX, knobY)
                            )
                            drawCircle(
                                color = ElectricCyan,
                                radius = 22f,
                                center = Offset(knobX, knobY)
                            )
                        }
                    }

                    // Right Action Pad
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Skill / Sprint OR Switch Player
                            if (homeHasBall) {
                                Surface(
                                    onClick = onSkill,
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaverickFlame.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 52.dp)
                                        .border(1.5.dp, MaverickFlame, RoundedCornerShape(14.dp))
                                        .testTag("btn_skill")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.Bolt, contentDescription = "مهارة", tint = MaverickFlame, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("مهارة", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                    }
                                }
                            } else {
                                Surface(
                                    onClick = { onTackleOrSwitch(true) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = ElectricCyan.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 52.dp)
                                        .border(1.5.dp, ElectricCyan, RoundedCornerShape(14.dp))
                                        .testTag("btn_switch")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = "تبديل", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("تبديل", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                    }
                                }
                            }

                            // Sprint Toggle OR Through Pass
                            if (homeHasBall) {
                                Surface(
                                    onClick = { onPass(true) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = ChampionshipGold.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 52.dp)
                                        .border(1.5.dp, ChampionshipGold, RoundedCornerShape(14.dp))
                                        .testTag("btn_through")
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("بينية", fontWeight = FontWeight.Bold, color = ChampionshipGold, fontSize = 13.sp)
                                    }
                                }
                            } else {
                                Surface(
                                    onClick = { sprinting = !sprinting },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (sprinting) ChampionshipGold else StadiumCard,
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 52.dp)
                                        .border(1.5.dp, ChampionshipGold, RoundedCornerShape(14.dp))
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (sprinting) "سرعة ON" else "سبرينت",
                                            fontWeight = FontWeight.Bold,
                                            color = if (sprinting) StadiumMidnight else ChampionshipGold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // PASS or TACKLE
                            Surface(
                                onClick = {
                                    if (homeHasBall) onPass(false) else onTackleOrSwitch(false)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = ElectricCyan,
                                modifier = Modifier
                                    .size(width = 96.dp, height = 56.dp)
                                    .testTag("btn_pass_tackle")
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (homeHasBall) "تمرير" else "افتكاك",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = StadiumMidnight,
                                        fontSize = 15.sp
                                    )
                                }
                            }

                            // Hold-to-charge SHOOT button!
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(PitchEmerald, Color(0xFF00C853))
                                        )
                                    )
                                    .pointerInput(homeHasBall) {
                                        detectTapGestures(
                                            onPress = {
                                                if (homeHasBall) {
                                                    chargingShot = true
                                                    tryAwaitRelease()
                                                    val finalPower = shotPower.coerceAtLeast(0.45f)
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.SportsSoccer, contentDescription = "تسديد", tint = StadiumMidnight, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (homeHasBall) "تسديد" else "ضغط",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = StadiumMidnight,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(homeVal, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = PitchEmerald)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(awayVal, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = ElectricCyan)
    }
}
