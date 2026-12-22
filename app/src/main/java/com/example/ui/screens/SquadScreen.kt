package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.Formation
import com.example.data.SquadPlayer
import com.example.data.SquadTrainingFocus
import com.example.data.UflFcHybridSystems
import com.example.data.fairPotentialCap
import com.example.data.fairTrainingCoinsCost
import com.example.data.formatEuroValue
import com.example.ui.GameDashboardData
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.FutPlayerCard
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchTurfDark
import com.example.ui.theme.PitchTurfLight
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SquadScreen(
    data: GameDashboardData,
    onChangeFormation: (String) -> Unit,
    onSwapStarter: (SquadPlayer, Int) -> Unit,
    onQuickSell: (SquadPlayer) -> Unit,
    onTrainPlayer: (SquadPlayer, SquadTrainingFocus) -> Unit
) {
    val formation = Formation.fromCode(data.club.formation)
    val startersBySlot = data.starters.associateBy { it.slotIndex }
    val reserves = data.squad.filter { !it.starter }

    var selectedSlotForSwap by remember { mutableIntStateOf(-1) }
    var inspectedPlayerId by remember { mutableStateOf<String?>(null) }
    var inspectedSlotIndex by remember { mutableIntStateOf(-1) }
    val inspectedPlayer = remember(data.squad, inspectedPlayerId) {
        data.squad.firstOrNull { it.id == inspectedPlayerId }
    }

    val clubValuation = data.squad.sumOf { it.marketValueEur }
    val repReport = remember(data.club, data.starters) {
        UflFcHybridSystems.calculateReputation(data.club, data.starters)
    }
    val chemReport = remember(data.starters) {
        UflFcHybridSystems.calculateChemistry(data.starters)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 560.dp
                val pitchComposable: @Composable (Modifier) -> Unit = { pitchModifier ->
                    Box(
                        modifier = pitchModifier
                            .height(if (isWide) 304.dp else 360.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(PitchTurfLight, PitchTurfDark)))
                            .border(1.5.dp, PitchEmerald.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stripes = 8
                            val sh = size.height / stripes
                            for (i in 0 until stripes) {
                                if (i % 2 == 0) {
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.03f),
                                        topLeft = Offset(0f, i * sh),
                                        size = Size(size.width, sh)
                                    )
                                }
                            }
                            val lineColor = Color.White.copy(alpha = 0.28f)
                            val stroke = Stroke(width = 2.5f)
                            drawRect(color = lineColor, topLeft = Offset(20f, 20f), size = Size(size.width - 40f, size.height - 40f), style = stroke)
                            drawLine(color = lineColor, start = Offset(20f, size.height / 2f), end = Offset(size.width - 20f, size.height / 2f), strokeWidth = 2.5f)
                            drawCircle(color = lineColor, radius = 52f, center = Offset(size.width / 2f, size.height / 2f), style = stroke)
                            drawRect(color = lineColor, topLeft = Offset(size.width * 0.24f, 20f), size = Size(size.width * 0.52f, 56f), style = stroke)
                            drawRect(color = lineColor, topLeft = Offset(size.width * 0.24f, size.height - 76f), size = Size(size.width * 0.52f, 56f), style = stroke)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf(8, 9, 10).forEach { slot ->
                                    val starter = startersBySlot[slot]
                                    PitchPlayerNode(
                                        expectedPos = formation.slots.getOrElse(slot) { "ST" },
                                        player = starter,
                                        onClick = {
                                            if (starter != null) {
                                                inspectedPlayerId = starter.id
                                                inspectedSlotIndex = slot
                                            } else {
                                                selectedSlotForSwap = slot
                                            }
                                        }
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf(5, 6, 7).forEach { slot ->
                                    val starter = startersBySlot[slot]
                                    PitchPlayerNode(
                                        expectedPos = formation.slots.getOrElse(slot) { "CM" },
                                        player = starter,
                                        onClick = {
                                            if (starter != null) {
                                                inspectedPlayerId = starter.id
                                                inspectedSlotIndex = slot
                                            } else {
                                                selectedSlotForSwap = slot
                                            }
                                        }
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf(1, 2, 3, 4).forEach { slot ->
                                    val starter = startersBySlot[slot]
                                    PitchPlayerNode(
                                        expectedPos = formation.slots.getOrElse(slot) { "CB" },
                                        player = starter,
                                        onClick = {
                                            if (starter != null) {
                                                inspectedPlayerId = starter.id
                                                inspectedSlotIndex = slot
                                            } else {
                                                selectedSlotForSwap = slot
                                            }
                                        }
                                    )
                                }
                            }

                            val gk = startersBySlot[0]
                            PitchPlayerNode(
                                expectedPos = "GK",
                                player = gk,
                                onClick = {
                                    if (gk != null) {
                                        inspectedPlayerId = gk.id
                                        inspectedSlotIndex = 0
                                    } else {
                                        selectedSlotForSwap = 0
                                    }
                                }
                            )
                        }
                    }
                }

                val controlsComposable: @Composable (Modifier) -> Unit = { ctrlModifier ->
                    Column(
                        modifier = ctrlModifier,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إدارة النادي والتشكيلة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text("قيمة النادي: CP ${formatEuroValue(clubValuation)}", style = MaterialTheme.typography.bodyMedium, color = PitchEmerald)
                            }
                            Text(
                                text = "OVR ${data.clubOvr}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = PitchEmerald
                            )
                        }

                        // UFL Fair-Cap RP + FC 27 Chemistry 0..33 Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StadiumCard,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .border(
                                        1.dp,
                                        if (repReport.withinFairCap) PitchEmerald.copy(alpha = 0.55f) else ChampionshipGold.copy(alpha = 0.7f),
                                        RoundedCornerShape(8.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "UFL RP • ${repReport.divisionTitleAr}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${repReport.rpUsed / 1000}K / ${repReport.rpCap / 1000}K RP",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = if (repReport.withinFairCap) PitchEmerald else ChampionshipGold
                                    )
                                    LinearProgressIndicator(
                                        progress = { (repReport.rpUsed.toFloat() / repReport.rpCap.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                        color = if (repReport.withinFairCap) PitchEmerald else ChampionshipGold,
                                        trackColor = StadiumCardElevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StadiumCard,
                                modifier = Modifier
                                    .weight(0.95f)
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "تناغم FC 27",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "${chemReport.totalChemistry}/33 (+${chemReport.ovrBoost} OVR)",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = "نادي ${chemReport.clubLinks} • جنسية ${chemReport.nationLinks}",
                                        fontSize = 9.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StadiumCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("خطة اللعب الحالية", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Formation.entries.forEach { form ->
                                        val selected = form.code == data.club.formation
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onChangeFormation(form.code) },
                                            label = { Text(form.code, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PitchEmerald,
                                                selectedLabelColor = StadiumMidnight
                                            ),
                                            modifier = Modifier.testTag("formation_${form.code}")
                                        )
                                    }
                                }
                                Text(
                                    text = "اضغط على أي لاعب في الملعب لعرض بطاقته وتاريخه وتطوير طاقاته أو تبديله.",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        controlsComposable(Modifier.weight(0.92f))
                        pitchComposable(Modifier.weight(1.38f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        controlsComposable(Modifier.fillMaxWidth())
                        pitchComposable(Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Reserves / Club Bench
        item {
            Text(
                text = "دكة البدلاء والنادي (${reserves.size})",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        if (reserves.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StadiumCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "افتح باكات أو اشترِ نجوماً من السوق لضم لاعبين جدد!",
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(reserves, key = { it.id }) { player ->
                val bio = FootballCatalog.getBio(player.name)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            inspectedPlayerId = player.id
                            inspectedSlotIndex = -1
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerPortraitAvatar(
                                playerName = player.name,
                                clubName = player.club,
                                size = 44.dp,
                                borderColor = ChampionshipGold
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ChampionshipGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = player.ovr.toString(),
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = ChampionshipGold
                                )
                            }
                            Column {
                                Text(player.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    text = "${player.position} • ${player.club} • مواليد ${bio.birthDateAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = if (bio.retiredYear != null) "أسطورة معتزل (${bio.retiredYear}) • ${formatEuroValue(player.marketValueEur)}" else formatEuroValue(player.marketValueEur),
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 11.sp,
                                    color = if (bio.retiredYear != null) ChampionshipGold else PitchEmerald
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onQuickSell(player) }
                        ) {
                            Text("بيع سريع", color = ElectricCyan, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Swap BottomSheet when user chooses to swap a slot
    if (selectedSlotForSwap in 0..10) {
        ModalBottomSheet(
            onDismissRequest = { selectedSlotForSwap = -1 },
            containerColor = StadiumCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر لاعباً للمركز ${formation.slots.getOrElse(selectedSlotForSwap) { "" }}",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampionshipGold
                )
                val candidates = data.squad.filter { it.slotIndex != selectedSlotForSwap }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(candidates, key = { it.id }) { candidate ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StadiumMidnight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSwapStarter(candidate, selectedSlotForSwap)
                                    selectedSlotForSwap = -1
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PlayerPortraitAvatar(
                                        playerName = candidate.name,
                                        clubName = candidate.club,
                                        size = 38.dp,
                                        borderColor = PitchEmerald
                                    )
                                    Text(
                                        text = candidate.ovr.toString(),
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = PitchEmerald
                                    )
                                    Column {
                                        Text(candidate.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text("${candidate.position} • ${candidate.nation}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                                Text(
                                    text = if (candidate.starter) "أساسي" else "بديل",
                                    color = ElectricCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Player Inspection + Stats Training / Evolution Sheet
    inspectedPlayer?.let { p ->
        val bio = FootballCatalog.getBio(p.name)
        val templateAge = FootballCatalog.playerPool.firstOrNull { it.name == p.name }?.age
        ModalBottomSheet(
            onDismissRequest = { inspectedPlayerId = null },
            containerColor = StadiumCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FutPlayerCard(player = p, modifier = Modifier.width(200.dp))

                val xpLevel = remember(p, data.club.clubMatchesPlayed) {
                    UflFcHybridSystems.playerXpLevel(p, data.club.clubMatchesPlayed)
                }
                val rpCost = remember(p) { UflFcHybridSystems.playerRpCost(p) }
                val perkLabel = remember(p) { UflFcHybridSystems.playerPerkLabel(p) }
                val potCap = remember(p) { fairPotentialCap(p) }

                // UFL/FC Player Progression Header Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProgressionMiniBadge("المستوى", "LV $xpLevel", PitchEmerald, Modifier.weight(1f))
                    ProgressionMiniBadge("سقف التطور", "POT $potCap", ElectricCyan, Modifier.weight(1f))
                    ProgressionMiniBadge("التكلفة", "${rpCost / 1000}K RP", ChampionshipGold, Modifier.weight(1f))
                    ProgressionMiniBadge("الميزة", perkLabel, PitchEmerald, Modifier.weight(1.1f))
                }

                // Birth Date, Age, Retirement Status & Real FC 27 PlayStyles
                val fc27Meta = remember(p.name) { Fc27Database.findByName(p.name) }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StadiumMidnight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "تاريخ الميلاد: ${fc27Meta?.birthdate?.replace('-', '/') ?: bio.birthDateAr}" + (templateAge?.let { " • السن: $it سنة" } ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (bio.retiredYear != null) "حالة المسيرة: أسطورة معتزل عام ${bio.retiredYear}" else "حالة المسيرة: لاعب نشط في ${p.club}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (bio.retiredYear != null) ChampionshipGold else PitchEmerald
                        )
                        if (fc27Meta != null) {
                            val footAr = if (fc27Meta.preferredFoot.equals("Left", ignoreCase = true)) "اليسرى" else "اليمنى"
                            Text(
                                text = "المهارات: ${fc27Meta.skillMoves}★ • القدم الضعيفة: ${fc27Meta.weakFoot}★ • القدم المفضلة: $footAr",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            if (fc27Meta.playstyles.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    fc27Meta.playstyles.take(6).forEach { styleName ->
                                        val isPlus = styleName.endsWith("+")
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isPlus) ChampionshipGold.copy(alpha = 0.22f)
                                                    else ElectricCyan.copy(alpha = 0.14f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isPlus) ChampionshipGold.copy(alpha = 0.65f) else ElectricCyan.copy(alpha = 0.35f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = styleName,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPlus) ChampionshipGold else ElectricCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Detailed 6 Stat Bars
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("الطاقات التفصيلية", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    StatProgressBar("السرعة (PAC)", p.pac, ElectricCyan)
                    StatProgressBar("التسديد (SHO)", p.sho, ChampionshipGold)
                    StatProgressBar("التمرير (PAS)", p.pas, PitchEmerald)
                    StatProgressBar("المراوغة (DRI)", p.dri, ElectricCyan)
                    StatProgressBar("الدفاع (DEF)", p.def, Color(0xFFFF7043))
                    StatProgressBar("القوة البدنية (PHY)", p.phy, ChampionshipGold)
                }

                // Realistic & Fair 5-Program Player Development Panel
                val capLimit = fairPotentialCap(p)
                val atBaseCap = p.ovr >= capLimit
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("التطوير الواقعي والعادل (5 برامج)", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                        Text(
                            text = if (atBaseCap) "بلغ السقف — Evolution متاح" else "${p.ovr} / $capLimit",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (atBaseCap) ElectricCyan else PitchEmerald
                        )
                    }
                    SquadTrainingFocus.entries.forEach { focus ->
                        val dynamicCoins = fairTrainingCoinsCost(p, focus)
                        val isEvo = focus == SquadTrainingFocus.EVOLUTION
                        val costLabel = if (dynamicCoins > 0) "CP ${formatEuroValue(dynamicCoins)}" else "${focus.gemsCost} LP"
                        val enabled = if (isEvo) p.ovr < 99 else p.ovr < capLimit
                        Button(
                            onClick = { onTrainPlayer(p, focus) },
                            enabled = enabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEvo) ElectricCyan else StadiumCardElevated,
                                contentColor = if (isEvo) StadiumMidnight else TextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("train_squad_${focus.name}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(focus.titleAr, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(focus.subtitleAr, fontSize = 10.sp)
                                }
                                Text(costLabel, fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                if (inspectedSlotIndex in 0..10) {
                    Button(
                        onClick = {
                            val slot = inspectedSlotIndex
                            inspectedPlayerId = null
                            selectedSlotForSwap = slot
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تبديل اللاعب في هذا المركز", fontWeight = FontWeight.Bold)
                    }
                } else {
                    val sellValue = (p.marketValueEur * 0.85).toLong().coerceAtLeast(1_000_000L)
                    OutlinedButton(
                        onClick = {
                            onQuickSell(p)
                            inspectedPlayerId = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("بيع سريع مقابل ${formatEuroValue(sellValue)}", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ProgressionMiniBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = StadiumMidnight,
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 8.sp, color = TextSecondary, maxLines = 1)
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatProgressBar(label: String, value: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.width(126.dp)
        )
        LinearProgressIndicator(
            progress = { (value / 99f).coerceIn(0f, 1f) },
            color = color,
            trackColor = StadiumCardElevated,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text(
            text = value.toString(),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            color = color,
            modifier = Modifier.width(26.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun PitchPlayerNode(
    expectedPos: String,
    player: SquadPlayer?,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        if (player != null) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                PlayerPortraitAvatar(
                    playerName = player.name,
                    clubName = player.club,
                    size = 44.dp,
                    borderColor = ChampionshipGold,
                    showClubBadge = false
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StadiumMidnight.copy(alpha = 0.92f))
                        .border(1.dp, ChampionshipGold.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "${player.ovr} ${player.position}",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        color = ChampionshipGold,
                        maxLines = 1
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(StadiumMidnight.copy(alpha = 0.88f))
                    .border(1.5.dp, TextSecondary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = expectedPos,
                    fontFamily = OutfitFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = player?.name?.substringBefore(" ") ?: expectedPos,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(StadiumMidnight.copy(alpha = 0.72f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}
