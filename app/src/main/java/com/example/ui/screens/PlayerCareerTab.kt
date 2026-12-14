package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CareerDilemma
import com.example.data.CareerState
import com.example.data.Fc27Database
import com.example.data.PersonalityType
import com.example.data.formatEuroValue
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HeartbeatEmerald
import com.example.ui.theme.MaverickFlame
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VirtuosoCyan

@Composable
fun PlayerCareerTab(
    career: CareerState,
    dilemma: CareerDilemma,
    onPlayProMatch: () -> Unit,
    onMakeChoice: (PersonalityType) -> Unit,
    onUpdatePro: (String, String, Int, String) -> Unit,
    onAcceptTransfer: (String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val totalPts = career.totalPersonalityPoints.toFloat()
    val mavRatio = (career.maverickPoints / totalPts).coerceIn(0f, 1f)
    val virRatio = (career.virtuosoPoints / totalPts).coerceIn(0f, 1f)
    val heartRatio = (career.heartbeatPoints / totalPts).coerceIn(0f, 1f)
    val dominant = career.dominantPersonality

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Pro Player Tunnel Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, StadiumBorder, RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_career_tunnel),
                    contentDescription = "ممر اللاعبين في الكارير مود",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, StadiumMidnight.copy(alpha = 0.94f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StadiumMidnight.copy(alpha = 0.8f))
                                .border(1.dp, ChampionshipGold, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "OVR ${career.playerOvr} • #${career.playerNumber} ${career.playerPosition}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampionshipGold
                            )
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "تعديل اللاعب", tint = ElectricCyan)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayerPortraitAvatar(
                            playerName = career.playerName,
                            clubName = career.playerClub,
                            size = 56.dp,
                            borderColor = ChampionshipGold
                        )
                        Column {
                            Text(career.playerName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                text = "${career.playerClub} • القيمة السوقية: ${formatEuroValue(career.playerMarketValueEur)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PitchEmerald
                            )
                            Text(
                                text = "المباريات: ${career.playerMatches} • الأهداف: ${career.playerGoals} • التمريرات الحاسمة: ${career.playerAssists}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Launch Real-Time Playable Pro Match
        item {
            Button(
                onClick = onPlayProMatch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PitchEmerald,
                    contentColor = StadiumMidnight
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("play_pro_career_match")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "العب مباراة كلاعبك المحترف (اكسب Maverick / Virtuoso / Heartbeat)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }

        // Personality System: Maverick / Virtuoso / Heartbeat
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("نظام الشخصية (Personality)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                text = "الأسلوب السائد: ${dominant.titleAr} (${dominant.titleEn}) • المستوى ${career.personalityTier}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChampionshipGold
                            )
                        }
                    }

                    PersonalityBarRow(
                        type = PersonalityType.MAVERICK,
                        points = career.maverickPoints,
                        ratio = mavRatio,
                        accent = MaverickFlame
                    )
                    PersonalityBarRow(
                        type = PersonalityType.VIRTUOSO,
                        points = career.virtuosoPoints,
                        ratio = virRatio,
                        accent = VirtuosoCyan
                    )
                    PersonalityBarRow(
                        type = PersonalityType.HEARTBEAT,
                        points = career.heartbeatPoints,
                        ratio = heartRatio,
                        accent = HeartbeatEmerald
                    )

                    // Unlocked PlayStyles summary
                    val perkText = when (dominant) {
                        PersonalityType.MAVERICK -> "المهارات المفتوحة: تسديدة تريفيلا • مراوغة سريعة • مكافآت عقود الرعاية"
                        PersonalityType.VIRTUOSO -> "المهارات المفتوحة: التمريرة القاتلة • الكرات الثابتة • رؤية الملعب +5"
                        PersonalityType.HEARTBEAT -> "المهارات المفتوحة: شارة القيادة • لياقة لا تنفد • الضغط العالي الجماعي"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumCardElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = perkText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Interactive Match & Media Decision Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, PitchEmerald.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "موقف تفاعلي: ${dilemma.categoryAr}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionshipGold
                    )
                    Text(
                        text = dilemma.promptAr,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )

                    DecisionButton(
                        badge = "Maverick • مافريك",
                        text = dilemma.maverickOptionAr,
                        color = MaverickFlame,
                        tag = "choice_maverick",
                        onClick = { onMakeChoice(PersonalityType.MAVERICK) }
                    )
                    DecisionButton(
                        badge = "Virtuoso • فيرتشوزو",
                        text = dilemma.virtuosoOptionAr,
                        color = VirtuosoCyan,
                        tag = "choice_virtuoso",
                        onClick = { onMakeChoice(PersonalityType.VIRTUOSO) }
                    )
                    DecisionButton(
                        badge = "Heartbeat • هارت بيت",
                        text = dilemma.heartbeatOptionAr,
                        color = HeartbeatEmerald,
                        tag = "choice_heartbeat",
                        onClick = { onMakeChoice(PersonalityType.HEARTBEAT) }
                    )
                }
            }
        }

        // Player Career Transfer Offers
        item {
            val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("عروض الانتقال المتاحة لمسيرتك (FC 27)", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    val offers = remember(career.playerOvr, career.playerClub, fc27Clubs) {
                        if (fc27Clubs.isNotEmpty()) {
                            val range = when {
                                career.playerOvr >= 84 -> 82..95
                                career.playerOvr >= 78 -> 77..84
                                else -> 70..78
                            }
                            fc27Clubs.filter { it.ovr in range && !it.name.equals(career.playerClub, ignoreCase = true) }
                                .take(6)
                                .map { it.name }
                                .ifEmpty { fc27Clubs.take(4).map { it.name } }
                        } else {
                            when {
                                career.playerOvr >= 84 -> listOf("ريال مدريد", "مانشستر سيتي", "ليفربول")
                                career.playerOvr >= 78 -> listOf("أرسنال", "إنتر ميلان", "بوروسيا دورتموند")
                                else -> listOf("الأهلي", "نيس", "أياكس")
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(offers) { target ->
                            OutlinedButton(
                                onClick = { onAcceptTransfer(target) },
                                enabled = target != career.playerClub
                            ) {
                                Text(target, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(career.playerName) }
        var clubInput by remember { mutableStateOf(career.playerClub) }
        var posInput by remember { mutableStateOf(career.playerPosition) }
        val matchingClubs = remember(clubInput) {
            Fc27Database.searchClubs(query = clubInput, limit = 12)
        }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = StadiumCard,
            title = { Text("تعديل بيانات لاعب الكارير", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("اسم اللاعب") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = clubInput,
                        onValueChange = { clubInput = it },
                        label = { Text("النادي الحالي (ابحث من 754 نادٍ)") },
                        singleLine = true
                    )
                    if (matchingClubs.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(matchingClubs, key = { it.name }) { c ->
                                FilterChip(
                                    selected = clubInput.equals(c.name, ignoreCase = true),
                                    onClick = { clubInput = c.name },
                                    label = { Text("${c.name} (${c.ovr})", fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ST", "CAM", "LW", "CM", "CB").forEach { pos ->
                            FilterChip(
                                selected = posInput == pos,
                                onClick = { posInput = pos },
                                label = { Text(pos, fontFamily = OutfitFontFamily) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePro(nameInput, posInput, career.playerNumber, clubInput)
                        showEditDialog = false
                    }
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun PersonalityBarRow(
    type: PersonalityType,
    points: Int,
    ratio: Float,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${type.titleAr} (${type.titleEn})",
                fontWeight = FontWeight.Bold,
                color = accent,
                fontSize = 13.sp
            )
            Text(
                text = "$points نقطة (${(ratio * 100).toInt()}%)",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontSize = 12.sp
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            color = accent,
            trackColor = StadiumCardElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = type.descriptionAr,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun DecisionButton(
    badge: String,
    text: String,
    color: Color,
    tag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.16f),
            contentColor = TextPrimary
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}
