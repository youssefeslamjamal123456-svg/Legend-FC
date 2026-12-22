package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.FutChampionsRankDef
import com.example.data.LeagueClub
import com.example.data.LiveEventDef
import com.example.data.RealLeagueDef
import com.example.data.RivalsDivisionDef
import com.example.data.formatCoins
import com.example.data.formatEuroValue
import com.example.ui.GameDashboardData
import com.example.ui.components.ClubCrestBadge
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EventsAndLeaguesScreen(
    data: GameDashboardData,
    onPlayRivalsMatch: (RivalsDivisionDef, String) -> Unit,
    onClaimRivalsReward: (RivalsDivisionDef) -> Unit,
    onPlayChampionsMatch: (Int, String) -> Unit,
    onClaimChampionsReward: (FutChampionsRankDef) -> Unit,
    onPlayEventMatch: (LiveEventDef, Int, String?) -> Unit,
    onPlayLeagueMatch: (LeagueClub) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Rivals, 1 = FUT Champs, 2 = World Cup/UCL/Draft, 3 = Real Leagues

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight)
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = StadiumSurface,
            contentColor = PitchEmerald,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = PitchEmerald
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("الدوري المصنف", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) },
                modifier = Modifier.testTag("tab_rivals")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("مواجهة الأسبوع (Showdown)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) },
                modifier = Modifier.testTag("tab_champions")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("البطولات العالمية", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) },
                modifier = Modifier.testTag("tab_live_events")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("الدوريات (63)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) },
                modifier = Modifier.testTag("tab_leagues")
            )
        }

        when (selectedTab) {
            0 -> DivisionRivalsTab(data, onPlayRivalsMatch, onClaimRivalsReward)
            1 -> FutChampionsTab(data, onPlayChampionsMatch, onClaimChampionsReward)
            2 -> LiveEventsTab(data, onPlayEventMatch)
            else -> LeaguesTab(data, onPlayLeagueMatch)
        }
    }
}

@Composable
private fun DivisionRivalsTab(
    data: GameDashboardData,
    onPlayRivalsMatch: (RivalsDivisionDef, String) -> Unit,
    onClaimRivalsReward: (RivalsDivisionDef) -> Unit
) {
    val divNum = (data.eventProgress.firstOrNull { it.eventKey == "rivals_division" }?.stage ?: 1).coerceIn(1, 10)
    val pts = (data.eventProgress.firstOrNull { it.eventKey == "rivals_points" }?.stage ?: 0).coerceIn(0, 20)
    val curDiv = FootballCatalog.rivalsDivisions.first { it.divisionLevel == divNum }
    val rewardReady = pts >= curDiv.targetPoints
    val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
    val rivalClub = remember(divNum, pts, fc27Clubs) {
        if (fc27Clubs.isNotEmpty()) {
            val pool = fc27Clubs.take(40)
            pool[(divNum * 3 + pts) % pool.size].name
        } else {
            FootballCatalog.licensedClubs[(divNum + pts) % FootballCatalog.licensedClubs.size]
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PitchEmerald.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("RANKED LEAGUE • FAIR TO PLAY", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, color = PitchEmerald, letterSpacing = 0.6.sp)
                            Text(curDiv.titleAr, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        }
                        ClubCrestBadge(clubName = data.club.clubName, size = 44.dp)
                    }

                    Text(
                        text = "نقاط الأسبوع: $pts / ${curDiv.targetPoints} (الفوز +3 • التعادل +1)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    LinearProgressIndicator(
                        progress = { (pts.toFloat() / curDiv.targetPoints.toFloat()).coerceIn(0f, 1f) },
                        color = if (rewardReady) PitchEmerald else ElectricCyan,
                        trackColor = StadiumCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "جائزة القسم: ${formatEuroValue(curDiv.weeklyCoinsReward)} + ${curDiv.weeklyGemsReward} جوهرة",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PitchEmerald
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlayRivalsMatch(curDiv, rivalClub) },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("play_rivals_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("العب ضد $rivalClub", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        if (rewardReady) {
                            Button(
                                onClick = { onClaimRivalsReward(curDiv) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = StadiumMidnight),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("claim_rivals_reward")
                            ) {
                                Text("استلام الجائزة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("سلم أقسام Division Rivals (من القسم 10 إلى النخبة Elite)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        items(FootballCatalog.rivalsDivisions.reversed(), key = { it.divisionLevel }) { div ->
            val current = div.divisionLevel == divNum
            val passed = div.divisionLevel < divNum
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (current) PitchEmerald.copy(alpha = 0.14f) else StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        when {
                            current -> PitchEmerald
                            passed -> ChampionshipGold.copy(alpha = 0.5f)
                            else -> StadiumBorder
                        },
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(div.titleAr, fontWeight = FontWeight.Bold, color = if (current) PitchEmerald else TextPrimary)
                        Text(
                            text = "الهدف: ${div.targetPoints} نقطة • خصم OVR ${div.opponentOvr}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = "${formatEuroValue(div.weeklyCoinsReward)} + ${div.weeklyGemsReward}💎",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = ChampionshipGold
                    )
                }
            }
        }
    }
}

@Composable
private fun FutChampionsTab(
    data: GameDashboardData,
    onPlayChampionsMatch: (Int, String) -> Unit,
    onClaimChampionsReward: (FutChampionsRankDef) -> Unit
) {
    val wins = (data.eventProgress.firstOrNull { it.eventKey == "fut_champions" }?.stage ?: 0).coerceIn(0, 15)
    val played = (data.eventProgress.firstOrNull { it.eventKey == "fut_champions_played" }?.stage ?: 0).coerceIn(0, 15)
    val currentRank = FootballCatalog.futChampionsRanks.firstOrNull { wins >= it.minWins }
        ?: FootballCatalog.futChampionsRanks.last()
    val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
    val rivalClub = remember(played, fc27Clubs) {
        if (fc27Clubs.isNotEmpty()) {
            val pool = fc27Clubs.take(28)
            pool[(played * 3 + 1) % pool.size].name
        } else {
            FootballCatalog.licensedClubs[(played * 3 + 1) % FootballCatalog.licensedClubs.size]
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("FUT Champions Finals", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                            Text("الانتصارات: $wins • المباريات: $played / 15", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        }
                        Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(38.dp))
                    }

                    Text("رتبتك الحالية: ${currentRank.rankTitleAr}", color = PitchEmerald, fontWeight = FontWeight.Bold)

                    LinearProgressIndicator(
                        progress = { (played / 15f).coerceIn(0f, 1f) },
                        color = ChampionshipGold,
                        trackColor = StadiumCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (played < 15) {
                            Button(
                                onClick = { onPlayChampionsMatch(played + 1, rivalClub) },
                                colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("play_champions_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("مواجهة ${played + 1}/15 ضد $rivalClub", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (played >= 15 || wins >= 1) {
                            Button(
                                onClick = { onClaimChampionsReward(currentRank) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = StadiumMidnight),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("claim_champions_reward")
                            ) {
                                Text(
                                    text = if (played >= 15) "استلام جائزة الرتبة" else "إنهاء واستلام (${formatEuroValue(currentRank.coinsReward)})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("مراتب وجوائز FUT Champions", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
        }

        items(FootballCatalog.futChampionsRanks, key = { it.minWins }) { rank ->
            val reached = wins >= rank.minWins
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (reached) ChampionshipGold.copy(alpha = 0.14f) else StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (reached) ChampionshipGold else StadiumBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(rank.rankTitleAr, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("مطلوب ${rank.minWins}+ انتصار من 15 مباراة", fontSize = 11.sp, color = TextSecondary)
                    }
                    Text(
                        text = "${formatEuroValue(rank.coinsReward)} + ${rank.gemsReward}💎",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (reached) PitchEmerald else ChampionshipGold
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveEventsTab(
    data: GameDashboardData,
    onPlayEventMatch: (LiveEventDef, Int, String?) -> Unit
) {
    var selectedNation by remember { mutableStateOf("منتخب مصر") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // World Cup National Team Selector Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = ChampionshipGold)
                        Text("اختر منتخبك لبطولة كأس العالم (FIFA World Cup):", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FootballCatalog.nationalTeams, key = { it.name }) { nt ->
                            val selected = selectedNation == nt.name
                            FilterChip(
                                selected = selected,
                                onClick = { selectedNation = nt.name },
                                leadingIcon = { ClubCrestBadge(clubName = nt.name, size = 20.dp) },
                                label = { Text(nt.name.removePrefix("منتخب "), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PitchEmerald,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }
                }
            }
        }

        items(FootballCatalog.liveEvents, key = { it.key }) { event ->
            val progress = data.eventProgress.firstOrNull { it.eventKey == event.key }
            val currentStage = progress?.stage ?: 0
            val completed = progress?.completed == true
            val canEnter = data.clubOvr >= event.minClubOvr
            val chosenHomeOverride = if (event.key == "fifa_world_cup") selectedNation else null

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (completed) PitchEmerald else StadiumBorder,
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElectricCyan.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = event.badgeText,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = ElectricCyan
                            )
                        }

                        Text(
                            text = "المكافأة: ${formatCoins(event.coinsReward)} + ${event.gemsReward} جوهرة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(event.titleAr, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(event.subtitleAr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

                    LinearProgressIndicator(
                        progress = { (currentStage.toFloat() / event.maxStages.toFloat()).coerceIn(0f, 1f) },
                        color = if (completed) PitchEmerald else ChampionshipGold,
                        trackColor = StadiumCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المرحلة $currentStage / ${event.maxStages} • حد أدنى OVR ${event.minClubOvr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (canEnter) TextSecondary else MaterialTheme.colorScheme.error
                        )

                        if (completed) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PitchEmerald)
                                Text("مكتمل", color = PitchEmerald, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onPlayEventMatch(event, currentStage + 1, chosenHomeOverride) },
                                enabled = canEnter,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmerald,
                                    contentColor = StadiumMidnight
                                ),
                                modifier = Modifier.testTag("play_event_${event.key}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("العب جولة ${currentStage + 1}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaguesTab(
    data: GameDashboardData,
    onPlayLeagueMatch: (LeagueClub) -> Unit
) {
    val fc27Leagues by Fc27Database.leagues.collectAsStateWithLifecycle()
    var leagueSearch by remember { mutableStateOf("") }
    var selectedLeagueId by remember { mutableStateOf("premier_league") }
    var manualOpponentName by remember { mutableStateOf<String?>(null) }

    val allLeagues: List<RealLeagueDef> = remember(fc27Leagues) {
        if (fc27Leagues.isNotEmpty()) {
            fc27Leagues.map { lg ->
                val maxOvr = lg.clubs.maxOfOrNull { it.ovr } ?: 85
                RealLeagueDef(
                    id = lg.id,
                    titleAr = lg.titleAr,
                    subtitleEn = lg.name,
                    badgeCode = lg.badgeCode,
                    clubs = lg.clubs.mapIndexed { idx, c ->
                        val pts = (26 - idx + ((c.ovr - (maxOvr - 12)).coerceAtLeast(0) / 2)).coerceIn(4, 34)
                        val gd = (pts - 15) + (c.ovr - 75) / 2
                        LeagueClub(
                            name = c.name,
                            ovr = c.ovr,
                            basePoints = pts,
                            baseGd = gd
                        )
                    }
                )
            }
        } else {
            FootballCatalog.realLeagues
        }
    }

    val filteredLeagues = remember(allLeagues, leagueSearch) {
        val q = leagueSearch.trim()
        if (q.isEmpty()) {
            allLeagues
        } else {
            val alias = FootballCatalog.clubEnglishAlias(q)
            allLeagues.filter { lg ->
                lg.titleAr.contains(q, ignoreCase = true) ||
                    lg.subtitleEn.contains(q, ignoreCase = true) ||
                    lg.badgeCode.contains(q, ignoreCase = true) ||
                    lg.clubs.any { c ->
                        c.name.contains(q, ignoreCase = true) ||
                            (alias != null && c.name.contains(alias, ignoreCase = true))
                    }
            }.ifEmpty { allLeagues }
        }
    }

    val activeLeague = remember(filteredLeagues, selectedLeagueId) {
        filteredLeagues.firstOrNull { it.id == selectedLeagueId } ?: filteredLeagues.first()
    }

    val userRow = LeagueClub(
        name = data.career.managedClub,
        ovr = data.clubOvr,
        basePoints = data.career.leaguePoints,
        baseGd = data.career.goalsFor - data.career.goalsAgainst
    )
    val leagueClubs = if (activeLeague.clubs.any { it.name.equals(data.career.managedClub, ignoreCase = true) }) {
        activeLeague.clubs.map { if (it.name.equals(data.career.managedClub, ignoreCase = true)) userRow else it }
    } else {
        activeLeague.clubs + userRow
    }
    val table = leagueClubs.sortedWith(compareByDescending<LeagueClub> { it.basePoints }.thenByDescending { it.baseGd })

    val opponents = activeLeague.clubs.filter { !it.name.equals(data.career.managedClub, ignoreCase = true) }
        .ifEmpty { activeLeague.clubs }
    val defaultOpponent = opponents[(data.career.leagueWins + data.career.leagueDraws + data.career.leagueLosses) % opponents.size]
    val nextOpponent = opponents.firstOrNull { it.name == manualOpponentName } ?: defaultOpponent
    val opponentClubInfo = remember(nextOpponent.name) { Fc27Database.clubInfo(nextOpponent.name) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = leagueSearch,
                onValueChange = { leagueSearch = it },
                placeholder = { Text("ابحث عن دوري أو نادٍ من 63 دوري FC 27 (Premier League, Hilal, Real Madrid...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ChampionshipGold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leagues_search_input")
            )
        }

        // Real League Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "الدوريات الحقيقية (${filteredLeagues.size} دوري • ${filteredLeagues.sumOf { it.clubs.size }} نادٍ)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredLeagues, key = { it.id }) { lg ->
                        FilterChip(
                            selected = activeLeague.id == lg.id,
                            onClick = {
                                selectedLeagueId = lg.id
                                manualOpponentName = null
                            },
                            label = {
                                Text(
                                    text = "${lg.badgeCode} • ${lg.titleAr} (${lg.clubs.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold,
                                selectedLabelColor = StadiumMidnight
                            )
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ChampionshipGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("${activeLeague.titleAr} (${activeLeague.subtitleEn})", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ClubCrestBadge(clubName = data.career.managedClub, size = 32.dp)
                            Text("VS", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = ElectricCyan)
                            ClubCrestBadge(clubName = nextOpponent.name, size = 32.dp)
                            Column {
                                Text(nextOpponent.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                if (opponentClubInfo != null && opponentClubInfo.topPlayers.isNotEmpty()) {
                                    Text(
                                        text = "أبرز النجوم: " + opponentClubInfo.topPlayers.take(3).joinToString(" • ") { "${it.name} (${it.ovr})" },
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        Text("OVR ${nextOpponent.ovr}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = ElectricCyan)
                    }
                    Button(
                        onClick = { onPlayLeagueMatch(nextOpponent) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_league_match_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بدء مباراة ضد ${nextOpponent.name} (${activeLeague.subtitleEn})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StadiumBorder, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "جدول ترتيب ${activeLeague.titleAr}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                        Text("اضغط على أي نادٍ لتحديه", fontSize = 11.sp, color = ElectricCyan)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text("#", fontFamily = OutfitFontFamily, color = TextSecondary, modifier = Modifier.width(24.dp))
                        Text("النادي", color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("OVR", fontFamily = OutfitFontFamily, color = TextSecondary, modifier = Modifier.width(40.dp), textAlign = TextAlign.Center)
                        Text("فارق", color = TextSecondary, modifier = Modifier.width(40.dp), textAlign = TextAlign.Center)
                        Text("نقاط", color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp), textAlign = TextAlign.Center)
                    }
                    HorizontalDivider(color = StadiumBorder)

                    table.forEachIndexed { index, club ->
                        val isUser = club.name.equals(data.career.managedClub, ignoreCase = true)
                        val isSelectedOpponent = club.name == nextOpponent.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        isUser -> PitchEmerald.copy(alpha = 0.14f)
                                        isSelectedOpponent -> ElectricCyan.copy(alpha = 0.12f)
                                        else -> StadiumCard
                                    }
                                )
                                .clickable(enabled = !isUser) { manualOpponentName = club.name }
                                .padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (index == 0) ChampionshipGold else TextSecondary,
                                modifier = Modifier.width(24.dp)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ClubCrestBadge(clubName = club.name, size = 24.dp)
                                Text(
                                    text = club.name,
                                    fontWeight = if (isUser || isSelectedOpponent) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isUser -> PitchEmerald
                                        isSelectedOpponent -> ElectricCyan
                                        else -> TextPrimary
                                    },
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = club.ovr.toString(),
                                fontFamily = OutfitFontFamily,
                                color = TextSecondary,
                                modifier = Modifier.width(40.dp),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (club.baseGd >= 0) "+${club.baseGd}" else "${club.baseGd}",
                                fontFamily = OutfitFontFamily,
                                color = TextSecondary,
                                modifier = Modifier.width(40.dp),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = club.basePoints.toString(),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampionshipGold,
                                modifier = Modifier.width(42.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                        if (index < table.lastIndex) {
                            HorizontalDivider(color = StadiumBorder.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }
}
