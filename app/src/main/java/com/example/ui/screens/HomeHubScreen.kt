package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.UflFcHybridSystems
import com.example.ui.GameDashboardData
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.FutPlayerCard
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeHubScreen(
    data: GameDashboardData,
    onQuickMatch: () -> Unit,
    onStartVsaMatch: () -> Unit,
    onKickOffCustomMatch: (String, String, Int, Int) -> Unit,
    onNavigateSquad: () -> Unit,
    onNavigatePacks: () -> Unit,
    onNavigateEvents: () -> Unit
) {
    val context = LocalContext.current

    var showKickOffDialog by remember { mutableStateOf(false) }
    var showFriendsDuelDialog by remember { mutableStateOf(false) }

    val fc27ClubsCount by Fc27Database.clubs.collectAsStateWithLifecycle()
    val divLevel = (data.eventProgress.firstOrNull { it.eventKey == "rivals_division" }?.stage ?: 1).coerceIn(1, 10)
    val repReport = remember(data.club, data.starters) {
        UflFcHybridSystems.calculateReputation(data.club, data.starters)
    }
    val chemReport = remember(data.starters) {
        UflFcHybridSystems.calculateChemistry(data.starters)
    }
    val rpPoints = (data.club.clubWins * 320 + data.clubOvr * 120).coerceAtLeast(1200)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // UFL Signature Arena Hero Panel
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, PitchEmerald.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ufl_arena_hero_1797959211497),
                    contentDescription = "استاد Legend FC الليلي",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    StadiumMidnight.copy(alpha = 0.35f),
                                    StadiumMidnight.copy(alpha = 0.25f),
                                    StadiumMidnight.copy(alpha = 0.80f),
                                    StadiumMidnight.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                // Signature UFL top volt-lime edge stripe
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(PitchEmerald, PitchEmerald.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(PitchEmerald)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "FAIR TO PLAY",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = StadiumMidnight,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(StadiumMidnight.copy(alpha = 0.85f))
                                    .border(1.dp, StadiumBorder, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "موسم ${data.career.seasonYear} • قسم $divLevel",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(StadiumMidnight.copy(alpha = 0.86f))
                                .border(1.dp, PitchEmerald.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "OVR",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${data.clubOvr}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = PitchEmerald
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "مرحباً كابتن ${data.club.managerName}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "RP $rpPoints • ${data.club.clubWins} فوز من ${data.club.clubMatchesPlayed} • ${fc27ClubsCount.size.coerceAtLeast(19)} نادٍ و63 دورياً جاهزة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onQuickMatch,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmerald,
                                    contentColor = StadiumMidnight
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("quick_match_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "العب الآن • PLAY 3D",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            OutlinedButton(
                                onClick = { showKickOffDialog = true },
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, TextPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .background(StadiumMidnight.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                    .testTag("custom_kickoff_button")
                            ) {
                                Text("اختر الفريقين", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // UFL Club Stats Strip (Reputation / Ranked / Squad / Window)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UflMetricTile(
                    label = "الدوري المصنف",
                    value = "DIV $divLevel",
                    accent = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
                UflMetricTile(
                    label = "السمعة RP",
                    value = "$rpPoints",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                UflMetricTile(
                    label = "لاعبو النادي",
                    value = "${data.squad.size}",
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                UflMetricTile(
                    label = "التناغم",
                    value = "${chemReport.totalChemistry}/33",
                    accent = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Play vs Friends Banner (1v1 Local Showdown + Share Challenge)
        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
                    .clickable { showFriendsDuelDialog = true }
                    .testTag("play_vs_friends_card")
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 64.dp)
                            .background(ElectricCyan)
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ElectricCyan.copy(alpha = 0.14f))
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Group, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("SHOWDOWN 1v1 • تحدي الأصدقاء", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text(
                                    text = "تحدي ركلات الترجيح على نفس الجهاز أو إرسال رابط تحدٍ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ElectricCyan.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("تحدَّ الآن", color = ElectricCyan, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Quick Mode Grid Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(width = 4.dp, height = 18.dp).background(PitchEmerald))
                Text(
                    text = "أوضاع اللعب التنافسية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubQuickCard(
                    title = "المصنف والبطولات",
                    subtitle = "الدوري المصنف • مواجهة الأسبوع • 63 دورياً",
                    icon = Icons.Filled.EmojiEvents,
                    accent = PitchEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_events_card"),
                    onClick = onNavigateEvents
                )
                HubQuickCard(
                    title = "السوق والباكات",
                    subtitle = "انتقالات حرة • أساطير • Boosters",
                    icon = Icons.Filled.AutoAwesome,
                    accent = ChampionshipGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_packs_card"),
                    onClick = onNavigatePacks
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubQuickCard(
                    title = "إدارة النادي والتشكيلة",
                    subtitle = "خطة ${data.club.formation} • تطوير الطاقات والـ RP",
                    icon = Icons.Filled.Groups,
                    accent = ElectricCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_squad_card"),
                    onClick = onNavigateSquad
                )
                HubQuickCard(
                    title = "VS Attack • 45ث",
                    subtitle = "هجمات سريعة متتالية • فرص ذهبية 🔥",
                    icon = Icons.Filled.Bolt,
                    accent = ChampionshipGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_vsa_card"),
                    onClick = onStartVsaMatch
                )
            }
        }

        // Ultimate Team Hybrid Status Strip (UFL Fair-Cap RP + FC 27 Chemistry)
        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PitchEmerald.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onNavigateSquad)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ClubCrestBadge(clubName = data.club.clubName, size = 40.dp)
                        Column {
                            Text(
                                text = "Ultimate Team • ${repReport.divisionTitleAr}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "RP: ${repReport.rpUsed / 1000}K/${repReport.rpCap / 1000}K • تناغم: ${chemReport.totalChemistry}/33 (+${chemReport.ovrBoost} OVR)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (repReport.withinFairCap) PitchEmerald else ChampionshipGold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = PitchEmerald)
                }
            }
        }

        // Top Club Stars Carousel
        item {
            Text(
                text = "أبرز نجوم ناديك والأساطير",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(data.squad.take(8), key = { it.id }) { player ->
                    FutPlayerCard(
                        player = player,
                        modifier = Modifier.width(156.dp),
                        onClick = onNavigateSquad
                    )
                }
            }
        }
    }

    // Kick-Off Custom Match Dialog (All 63 FC 27 Leagues, 754 Real Clubs & National Teams)
    if (showKickOffDialog) {
        val fc27Leagues by Fc27Database.leagues.collectAsStateWithLifecycle()
        val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
        var selectedCategory by remember { mutableStateOf("FEATURED") } // FEATURED, NATIONAL, or league.name
        var clubQuery by remember { mutableStateOf("") }

        val displayedTeams = remember(selectedCategory, clubQuery, fc27Clubs) {
            val q = clubQuery.trim()
            when {
                q.isNotEmpty() -> {
                    val natMatches = FootballCatalog.nationalTeams
                        .filter { it.name.contains(q, ignoreCase = true) }
                        .map { it.name to it.ovr }
                    val fcMatches = Fc27Database.searchClubs(
                        query = q,
                        league = if (selectedCategory in listOf("FEATURED", "NATIONAL")) null else selectedCategory,
                        limit = 40
                    ).map { it.name to it.ovr }
                    (natMatches + fcMatches).distinctBy { it.first }
                }
                selectedCategory == "NATIONAL" -> {
                    FootballCatalog.nationalTeams.map { it.name to it.ovr }
                }
                selectedCategory == "FEATURED" -> {
                    val topFc = fc27Clubs.take(18).map { it.name to it.ovr }
                    if (topFc.isNotEmpty()) {
                        topFc + FootballCatalog.nationalTeams.take(4).map { it.name to it.ovr }
                    } else {
                        FootballCatalog.licensedClubs.map { it to 86 } + FootballCatalog.nationalTeams.map { it.name to it.ovr }
                    }
                }
                else -> {
                    Fc27Database.searchClubs(league = selectedCategory, limit = 40).map { it.name to it.ovr }
                }
            }
        }

        var homePick by remember { mutableStateOf(data.club.clubName) }
        var awayPick by remember {
            mutableStateOf(
                displayedTeams.firstOrNull { it.first != data.club.clubName }?.first ?: "FC Barcelona"
            )
        }

        Dialog(onDismissRequest = { showKickOffDialog = false }) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .border(1.dp, PitchEmerald, RoundedCornerShape(10.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("مباراة سريعة (Kick-Off 3D • ${fc27Clubs.size.coerceAtLeast(19)} نادٍ)", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)

                    OutlinedTextField(
                        value = clubQuery,
                        onValueChange = { clubQuery = it },
                        placeholder = { Text("ابحث عن أي نادٍ أو منتخب (Real Madrid, Al Hilal, Zamalek...)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kickoff_club_search")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == "FEATURED",
                                onClick = { selectedCategory = "FEATURED" },
                                label = { Text("نخبة العالم", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedCategory == "NATIONAL",
                                onClick = { selectedCategory = "NATIONAL" },
                                label = { Text("المنتخبات", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                        items(fc27Leagues, key = { "ko_lg_${it.id}" }) { lg ->
                            FilterChip(
                                selected = selectedCategory == lg.name,
                                onClick = { selectedCategory = lg.name },
                                label = { Text("${lg.badgeCode} • ${lg.titleAr}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }

                    Text("فريقك ($homePick):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PitchEmerald)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(displayedTeams, key = { "h_${it.first}" }) { (name, ovr) ->
                            FilterChip(
                                selected = homePick == name,
                                onClick = { homePick = name },
                                leadingIcon = { ClubCrestBadge(clubName = name, size = 18.dp) },
                                label = { Text("$name ($ovr)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PitchEmerald,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }

                    Text("الخصم ($awayPick):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(displayedTeams.filter { it.first != homePick }, key = { "a_${it.first}" }) { (name, ovr) ->
                            FilterChip(
                                selected = awayPick == name,
                                onClick = { awayPick = name },
                                leadingIcon = { ClubCrestBadge(clubName = name, size = 18.dp) },
                                label = { Text("$name ($ovr)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showKickOffDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = {
                                val hOvr = Fc27Database.clubInfo(homePick)?.ovr
                                    ?: displayedTeams.firstOrNull { it.first == homePick }?.second
                                    ?: data.clubOvr
                                val aOvr = Fc27Database.clubInfo(awayPick)?.ovr
                                    ?: displayedTeams.firstOrNull { it.first == awayPick }?.second
                                    ?: 85
                                showKickOffDialog = false
                                onKickOffCustomMatch(homePick, awayPick, hOvr, aOvr)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("انطلاق 3D!", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Play vs Friends 1v1 Modal (Pass & Play Penalty Duel + System Share Invite)
    if (showFriendsDuelDialog) {
        val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
        val quickDuelClubs = remember(fc27Clubs) {
            if (fc27Clubs.isNotEmpty()) fc27Clubs.take(20).map { it.name } else FootballCatalog.licensedClubs
        }
        var p1Club by remember { mutableStateOf(data.club.clubName) }
        var p2Club by remember { mutableStateOf(quickDuelClubs.firstOrNull { it != data.club.clubName } ?: "FC Barcelona") }
        var p1Score by remember { mutableIntStateOf(0) }
        var p2Score by remember { mutableIntStateOf(0) }
        var round by remember { mutableIntStateOf(1) }
        var turn by remember { mutableIntStateOf(1) } // 1 = Player 1, 2 = Player 2
        var chosenShot by remember { mutableStateOf<Int?>(null) }
        var duelFeedback by remember { mutableStateOf("اللاعب 1: اختر زاوية التسديد ثم يختار اللاعب 2 زاوية الحارس!") }
        val finishedDuel = round > 5 && turn == 1 && p1Score != p2Score || (round > 8)

        Dialog(onDismissRequest = { showFriendsDuelDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, ElectricCyan, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("اللعب ضد الأصدقاء (1 ضد 1)", style = MaterialTheme.typography.titleLarge, color = ElectricCyan)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ClubCrestBadge(clubName = p1Club, size = 38.dp)
                            Text("اللاعب 1 ($p1Score)", fontWeight = FontWeight.Bold, color = PitchEmerald)
                        }
                        Text("الجولة ${round.coerceAtMost(5)}/5", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = ChampionshipGold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ClubCrestBadge(clubName = p2Club, size = 38.dp)
                            Text("اللاعب 2 ($p2Score)", fontWeight = FontWeight.Bold, color = ErrorCrimson)
                        }
                    }

                    Surface(shape = RoundedCornerShape(12.dp), color = StadiumMidnight, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (finishedDuel) {
                                val winner = if (p1Score >= p2Score) "اللاعب 1 ($p1Club)" else "اللاعب 2 ($p2Club)"
                                "انتهى التحدي! الفائز: $winner 🏆"
                            } else duelFeedback,
                            color = ChampionshipGold,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (!finishedDuel) {
                        val isShooterTurn = chosenShot == null
                        Text(
                            text = if (isShooterTurn) {
                                "اللاعب $turn (المسدد): اختر الزاوية سراً"
                            } else {
                                "اللاعب ${if (turn == 1) 2 else 1} (الحارس): اختر جهة القفز!"
                            },
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 12.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "يسار", 1 to "وسط", 2 to "يمين").forEach { (col, label) ->
                                Button(
                                    onClick = {
                                        if (chosenShot == null) {
                                            chosenShot = col
                                            duelFeedback = "تم تثبيت التسديدة! الآن يختار الحارس..."
                                        } else {
                                            val scored = col != chosenShot
                                            if (scored) {
                                                if (turn == 1) p1Score++ else p2Score++
                                                duelFeedback = "جووول للاعب $turn!"
                                            } else {
                                                duelFeedback = "تصدي رائع من الحارس!"
                                            }
                                            chosenShot = null
                                            if (turn == 1) {
                                                turn = 2
                                            } else {
                                                turn = 1
                                                round++
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isShooterTurn) PitchEmerald else ElectricCyan,
                                        contentColor = StadiumMidnight
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                p1Score = 0; p2Score = 0; round = 1; turn = 1; chosenShot = null
                                duelFeedback = "تمت إعادة تحدي الأصدقاء!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("إعادة اللعب ضد صديقك", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "أتحدّاك في مباراة Legend FC 3D! فريقي ${data.club.clubName} بقوة OVR ${data.clubOvr}!"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "إرسال تحدي لصديق"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إرسال دعوة تحدي لصديق عبر الهاتف", color = ElectricCyan, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { showFriendsDuelDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إغلاق")
                    }
                }
            }
        }
    }
}

@Composable
private fun UflMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = StadiumCard,
        modifier = modifier.border(1.dp, StadiumBorder, RoundedCornerShape(6.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HubQuickCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = StadiumCard,
        modifier = modifier
            .border(1.dp, StadiumBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 96.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                }
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}
