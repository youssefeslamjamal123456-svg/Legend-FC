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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.example.data.PersonalityType
import com.example.data.formatEuroValue
import com.example.data.monthNameAr
import com.example.data.transferWindowForMonth
import com.example.ui.GameDashboardData
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.FutPlayerCard
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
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
fun HomeHubScreen(
    data: GameDashboardData,
    onQuickMatch: () -> Unit,
    onKickOffCustomMatch: (String, String, Int, Int) -> Unit,
    onNavigateSquad: () -> Unit,
    onNavigatePacks: () -> Unit,
    onNavigateEvents: () -> Unit,
    onNavigateCareer: () -> Unit
) {
    val context = LocalContext.current
    val windowState = transferWindowForMonth(data.career.currentMonth)
    val dominant = data.career.dominantPersonality
    val personalityColor = when (dominant) {
        PersonalityType.MAVERICK -> MaverickFlame
        PersonalityType.VIRTUOSO -> VirtuosoCyan
        PersonalityType.HEARTBEAT -> HeartbeatEmerald
    }

    var showKickOffDialog by remember { mutableStateOf(false) }
    var showFriendsDuelDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Cover Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_legend_cover),
                    contentDescription = "غلاف لعبة Legend FC",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    StadiumMidnight.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    StadiumMidnight.copy(alpha = 0.74f),
                                    StadiumMidnight.copy(alpha = 0.96f)
                                )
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(StadiumMidnight.copy(alpha = 0.85f))
                                    .border(1.dp, ChampionshipGold, RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "LEGEND FC",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = ChampionshipGold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(StadiumMidnight.copy(alpha = 0.78f))
                                    .border(1.dp, PitchEmerald, RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "موسم ${data.career.seasonYear} • ${monthNameAr(data.career.currentMonth)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PitchEmerald
                                )
                            }
                        }
                        Text(
                            text = "OVR ${data.clubOvr}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = ChampionshipGold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "أهلاً كابتن ${data.club.managerName}!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "الانتصارات: ${data.club.clubWins} من ${data.club.clubMatchesPlayed} مباراة • ${data.squad.size} لاعب بالنادي",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onQuickMatch,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmerald,
                                    contentColor = StadiumMidnight
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_match_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("مباراة 3D سريعة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { showKickOffDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("custom_kickoff_button")
                            ) {
                                Text("اختر الفريقين", color = ChampionshipGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Play vs Friends Banner (1v1 Local Shootout + Share Challenge)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable { showFriendsDuelDialog = true }
                    .testTag("play_vs_friends_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Group, contentDescription = null, tint = ElectricCyan)
                        }
                        Column {
                            Text("اللعب ضد الأصدقاء (1 ضد 1)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "تحدي ركلات الترجيح مع صديقك على نفس الجهاز أو إرسال دعوة تحدي",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text("تحدَّ الآن", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Quick Mode Grid
        item {
            Text(
                text = "أوضاع اللعب الرسمية",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubQuickCard(
                    title = "السوق والباكات",
                    subtitle = "أساطير معتزلين + عقود وباكات",
                    icon = Icons.Filled.AutoAwesome,
                    accent = ChampionshipGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_packs_card"),
                    onClick = onNavigatePacks
                )
                HubQuickCard(
                    title = "البطولات والرايفلز",
                    subtitle = "كأس العالم، الأبطال، رايفلز، درافت",
                    icon = Icons.Filled.EmojiEvents,
                    accent = ElectricCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_events_card"),
                    onClick = onNavigateEvents
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubQuickCard(
                    title = "التشكيلة والتطوير",
                    subtitle = "خطة ${data.club.formation} • تدريب الطاقات",
                    icon = Icons.Filled.Groups,
                    accent = PitchEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_squad_card"),
                    onClick = onNavigateSquad
                )
                HubQuickCard(
                    title = "الكارير ووكيل اللاعب",
                    subtitle = "شخصية ${dominant.titleAr} + مدير أعمال",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accent = personalityColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_career_card"),
                    onClick = onNavigateCareer
                )
            }
        }

        // Manager Career & Youth Academy Live Status Strip
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(18.dp))
                    .clickable(onClick = onNavigateCareer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ClubCrestBadge(clubName = data.career.managedClub, size = 44.dp)
                        Column {
                            Text(
                                text = "مود المدرب والأكاديمية (${data.career.managedClub})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = windowState.titleAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (windowState.open) PitchEmerald else ChampionshipGold
                            )
                            Text(
                                text = "الميزانية: ${formatEuroValue(data.career.transferBudgetEur)} • المعتزلين: ${data.retiredPlayers.size}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(Icons.Filled.SportsSoccer, contentDescription = null, tint = ChampionshipGold)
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
                shape = RoundedCornerShape(22.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, PitchEmerald, RoundedCornerShape(22.dp))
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
private fun HubQuickCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StadiumCard,
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
