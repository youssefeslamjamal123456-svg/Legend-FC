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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CareerState
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.ManagerPlayer
import com.example.data.PlayerTemplate
import com.example.data.RetiredPlayer
import com.example.data.YouthProspect
import com.example.data.formatEuroValue
import com.example.data.monthNameAr
import com.example.data.transferWindowForMonth
import com.example.ui.NegotiationStage
import com.example.ui.NegotiationState
import com.example.ui.SquadRole
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.PlayerPortraitAvatar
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
fun ManagerCareerTab(
    career: CareerState,
    managerSquad: List<ManagerPlayer>,
    youthProspects: List<YouthProspect>,
    retiredPlayers: List<RetiredPlayer>,
    negotiation: NegotiationState?,
    onSelectClub: (String) -> Unit,
    onAdvanceMonth: () -> Unit,
    onStartNegotiation: (PlayerTemplate) -> Unit,
    onToggleSellOnClause: () -> Unit,
    onAdjustOffer: (Long) -> Unit,
    onUpdateContractTerms: (SquadRole?, Int?, Long, Long) -> Unit,
    onSubmitOffer: () -> Unit,
    onDismissNegotiation: () -> Unit,
    onTrainManagerPlayer: (ManagerPlayer) -> Unit,
    onRetireManagerPlayer: (ManagerPlayer) -> Unit,
    onSellManagerPlayer: (ManagerPlayer) -> Unit,
    onScoutYouth: (String) -> Unit,
    onTrainYouth: (YouthProspect) -> Unit,
    onPromoteYouth: (YouthProspect) -> Unit
) {
    var subSection by remember { mutableIntStateOf(0) } // 0 = Transfers, 1 = Youth, 2 = First Team, 3 = Retired
    val windowState = transferWindowForMonth(career.currentMonth)
    val fc27Leagues by Fc27Database.leagues.collectAsStateWithLifecycle()
    val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
    val fc27Players by Fc27Database.players.collectAsStateWithLifecycle()
    var showClubPickerDialog by remember { mutableStateOf(false) }
    var transferSearchQuery by remember { mutableStateOf("") }
    var transferLeagueFilter by remember { mutableStateOf<String?>(null) }

    val quickClubs = remember(fc27Clubs, career.managedClub) {
        val base = if (fc27Clubs.isNotEmpty()) fc27Clubs.take(18).map { it.name } else FootballCatalog.licensedClubs
        (listOf(career.managedClub) + base).distinct()
    }
    val fc27TransferResults = remember(fc27Players, transferSearchQuery, transferLeagueFilter) {
        if (transferSearchQuery.isBlank() && transferLeagueFilter == null) {
            emptyList()
        } else {
            Fc27Database.search(
                query = transferSearchQuery,
                league = transferLeagueFilter,
                limit = 40
            ).map { it.toPlayerTemplate() }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Manager Header: Club Crest + Budget + Transfer Window + Season Aging Info
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (windowState.open) PitchEmerald else ChampionshipGold,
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ClubCrestBadge(clubName = career.managedClub, size = 44.dp)
                            Column {
                                Text(career.managedClub, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(
                                    text = "${monthNameAr(career.currentMonth)} ${career.seasonYear}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ElectricCyan
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ميزانية الانتقالات", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                text = formatEuroValue(career.transferBudgetEur),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = ChampionshipGold
                            )
                        }
                    }

                    // Quick Licensed & FC 27 Club Switcher + Full 754-Club Picker Trigger
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ChampionshipGold.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .border(1.dp, ChampionshipGold, RoundedCornerShape(10.dp))
                                    .clickable { showClubPickerDialog = true }
                                    .testTag("open_all_clubs_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.Public, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "كل الأندية والدوريات (${fc27Clubs.size.coerceAtLeast(19)})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampionshipGold
                                    )
                                }
                            }
                        }
                        items(quickClubs) { clubName ->
                            val selected = clubName == career.managedClub
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PitchEmerald.copy(alpha = 0.22f) else StadiumCardElevated,
                                modifier = Modifier
                                    .border(1.dp, if (selected) PitchEmerald else StadiumBorder, RoundedCornerShape(10.dp))
                                    .clickable { onSelectClub(clubName) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ClubCrestBadge(clubName = clubName, size = 20.dp)
                                    Text(
                                        text = clubName,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) PitchEmerald else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (windowState.open) PitchEmerald.copy(alpha = 0.14f)
                                else ErrorCrimson.copy(alpha = 0.14f)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = windowState.titleAr,
                            fontWeight = FontWeight.Bold,
                            color = if (windowState.open) PitchEmerald else ChampionshipGold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = onAdvanceMonth,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StadiumCardElevated,
                            contentColor = ElectricCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("advance_month_button")
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (career.currentMonth == 12) "دخول سنة جديدة (زيادة السن +1 وتقاعد الكبار)" else "الشهر التالي (فترة الانتقالات +€4.5M)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 4 Sub-section Switcher
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ManagerSectionChip("سوق الانتقالات", subSection == 0, Modifier.testTag("mgr_tab_transfers")) { subSection = 0 }
                }
                item {
                    ManagerSectionChip("فريق الشباب", subSection == 1, Modifier.testTag("mgr_tab_youth")) { subSection = 1 }
                }
                item {
                    ManagerSectionChip("الفريق الأول (${managerSquad.size})", subSection == 2, Modifier.testTag("mgr_tab_squad")) { subSection = 2 }
                }
                item {
                    ManagerSectionChip("المعتزلين (${retiredPlayers.size})", subSection == 3, Modifier.testTag("mgr_tab_retired")) { subSection = 3 }
                }
            }
        }

        when (subSection) {
            0 -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (windowState.open) "لاعبو السوق والأساطير المتاحون (${fc27Players.size} نجم FC 27)" else "السوق مغلق حالياً — تقدّم إلى يناير (شتوية) أو يوليو (صيفية) للتفاوض",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (windowState.open) PitchEmerald else ChampionshipGold
                        )
                        OutlinedTextField(
                            value = transferSearchQuery,
                            onValueChange = { transferSearchQuery = it },
                            placeholder = { Text("ابحث عن أي لاعب للتعاقد (Haaland, Salah, Al Hilal...)") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (fc27Leagues.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = transferLeagueFilter == null,
                                        onClick = { transferLeagueFilter = null },
                                        label = { Text("النجوم والأساطير", fontSize = 11.sp) }
                                    )
                                }
                                items(fc27Leagues.take(20), key = { "mgr_tr_${it.id}" }) { lg ->
                                    FilterChip(
                                        selected = transferLeagueFilter == lg.name,
                                        onClick = { transferLeagueFilter = lg.name },
                                        label = { Text("${lg.badgeCode} • ${lg.titleAr}", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                val transferTargets = if (fc27TransferResults.isNotEmpty()) fc27TransferResults else FootballCatalog.playerPool
                items(transferTargets, key = { "${it.name}_${it.club}_${it.ovr}" }) { target ->
                    val bio = FootballCatalog.getBio(target.name, target.age, career.seasonYear)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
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
                                    playerName = target.name,
                                    clubName = target.club,
                                    size = 44.dp,
                                    borderColor = ChampionshipGold
                                )
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ChampionshipGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = target.ovr.toString(),
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = ChampionshipGold
                                    )
                                }
                                Column {
                                    Text(target.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        text = "${target.position} • ${target.age} سنة (${bio.birthDateAr}) • ${target.club}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "القيمة: ${formatEuroValue(target.marketValueEur)} • راتب ${formatEuroValue(target.wageEur)}/أسبوع",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 11.sp,
                                        color = ElectricCyan
                                    )
                                }
                            }

                            Button(
                                onClick = { onStartNegotiation(target) },
                                enabled = windowState.open,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmerald,
                                    contentColor = StadiumMidnight
                                ),
                                modifier = Modifier.testTag("negotiate_${target.name}")
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تفاوض", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = ElectricCyan)
                                Text("كشافة أكاديمية الشباب (€1.5M للمهمة)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            var selectedRegion by remember { mutableStateOf(FootballCatalog.scoutRegions.first().first) }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FootballCatalog.scoutRegions) { (region, _) ->
                                    FilterChip(
                                        selected = selectedRegion == region,
                                        onClick = { selectedRegion = region },
                                        label = { Text(region, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = StadiumMidnight
                                        )
                                    )
                                }
                            }
                            Button(
                                onClick = { onScoutYouth(selectedRegion) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StadiumMidnight),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scout_youth_button")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إرسال كشاف المواهب إلى $selectedRegion", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                val activeProspects = youthProspects.filter { !it.promoted }
                if (activeProspects.isEmpty()) {
                    item {
                        Text(
                            text = "لا يوجد لاعبون في فريق الشباب حالياً — أرسل كشافاً لاكتشاف مواهب جديدة!",
                            color = TextSecondary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                } else {
                    items(activeProspects, key = { it.id }) { prospect ->
                        val bio = FootballCatalog.getBio(prospect.name, prospect.age, career.seasonYear)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StadiumCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(prospect.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            text = "${prospect.position} • ${prospect.age} سنة (${bio.birthDateAr}) • ${prospect.nation}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "OVR ${prospect.ovr}",
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PitchEmerald
                                        )
                                        Text(
                                            text = "POT ${prospect.potMin}-${prospect.potMax}",
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = ChampionshipGold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onTrainYouth(prospect) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("تدريب (+2 OVR)", color = ElectricCyan, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onPromoteYouth(prospect) },
                                        enabled = prospect.age >= 16,
                                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("promote_youth_${prospect.id}")
                                    ) {
                                        Text(
                                            text = if (prospect.age >= 16) "ترقية للفريق الأول" else "العمر < 16",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Manager Senior Squad with Age, Birth Date, Training (+1 OVR), Retirement & Sale
                items(managerSquad, key = { it.id }) { player ->
                    val bio = FootballCatalog.getBio(player.name, player.age, career.seasonYear)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StadiumBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlayerPortraitAvatar(
                                    playerName = player.name,
                                    clubName = career.managedClub,
                                    size = 42.dp,
                                    borderColor = PitchEmerald
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(player.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        if (player.youthGraduate) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(ElectricCyan.copy(alpha = 0.16f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("خريج الشباب", fontSize = 10.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (player.age >= 33) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(ChampionshipGold.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("قريب من الاعتزال", fontSize = 10.sp, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${player.position} • OVR ${player.ovr} (POT ${player.pot}) • ${player.age} سنة (${bio.birthDateAr})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "القيمة: ${formatEuroValue(player.marketValueEur)} • راتب ${formatEuroValue(player.wageEur)}",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 11.sp,
                                        color = ChampionshipGold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onTrainManagerPlayer(player) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تطوير (+1)", color = PitchEmerald, fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { onRetireManagerPlayer(player) },
                                    enabled = player.age >= 28,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("اعتزال", color = if (player.age >= 28) ChampionshipGold else TextSecondary, fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { onSellManagerPlayer(player) },
                                    enabled = windowState.open,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("بيع", color = if (windowState.open) ElectricCyan else TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Retired Players Hall (Club Archive + World Retired Legends)
                item {
                    Text(
                        text = "قاعة المعتزلين من ناديك (${retiredPlayers.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampionshipGold
                    )
                }

                if (retiredPlayers.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StadiumCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "لم يعتزل أي لاعب في مسيرتك بعد. يمكنك إعلان اعتزال اللاعبين فوق سن 28 أو التقدم بمواسم الكارير لسن 36!",
                                color = TextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(retiredPlayers, key = { it.id }) { rp ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StadiumCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(28.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rp.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        text = "${rp.position} • ${rp.nation} • اعتزل عام ${rp.retiredYear} بعمر ${rp.ageAtRetirement}",
                                        fontSize = 12.sp,
                                        color = ElectricCyan
                                    )
                                    Text(rp.legacyNote, fontSize = 11.sp, color = TextSecondary)
                                }
                                Text(
                                    text = "OVR ${rp.finalOvr}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ChampionshipGold
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "أساطير كرة القدم المعتزلون (FIFA Icons)",
                        style = MaterialTheme.typography.titleLarge,
                        color = ElectricCyan,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(FootballCatalog.retiredLegends, key = { "legend_${it.name}" }) { legend ->
                    val bio = FootballCatalog.getBio(legend.name, legend.age)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ChampionshipGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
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
                                    playerName = legend.name,
                                    clubName = legend.club,
                                    size = 44.dp,
                                    borderColor = ChampionshipGold
                                )
                                Column {
                                    Text(legend.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        text = "${legend.position} • مواليد ${bio.birthDateAr} • اعتزل ${bio.retiredYear}",
                                        fontSize = 11.sp,
                                        color = ChampionshipGold
                                    )
                                    Text(
                                        text = "${legend.nation} • ${legend.club}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "ICON ${legend.ovr}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = ChampionshipGold
                            )
                        }
                    }
                }
            }
        }
    }

    // 2-Stage FIFA PC Transfer Negotiation Modal
    if (negotiation != null) {
        val isStage1 = negotiation.stage == NegotiationStage.CLUB_TALKS
        Dialog(onDismissRequest = onDismissNegotiation) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, ChampionshipGold, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isStage1) ChampionshipGold else PitchEmerald.copy(alpha = 0.25f))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isStage1) "1. التفاوض مع النادي" else "1. وافق النادي ✓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isStage1) StadiumMidnight else PitchEmerald
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isStage1) PitchEmerald else StadiumCardElevated)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "2. عقد اللاعب",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isStage1) StadiumMidnight else TextSecondary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlayerPortraitAvatar(
                            playerName = negotiation.target.name,
                            clubName = negotiation.target.club,
                            size = 46.dp,
                            borderColor = ChampionshipGold
                        )
                        Column {
                            Text(
                                text = "مفاوضات: ${negotiation.target.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampionshipGold
                            )
                            Text(
                                text = "${negotiation.target.position} • OVR ${negotiation.target.ovr} • ${negotiation.target.club}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StadiumMidnight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isStage1) {
                                    "عرض رسوم الانتقال: ${formatEuroValue(negotiation.currentOfferEur)}"
                                } else {
                                    "رسوم النادي المتفق عليها: ${formatEuroValue(negotiation.currentOfferEur)}"
                                },
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PitchEmerald
                            )
                            Text(
                                text = negotiation.statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (negotiation.collapsed) ErrorCrimson else ElectricCyan
                            )
                        }
                    }

                    if (!negotiation.accepted && !negotiation.collapsed) {
                        if (isStage1) {
                            val bigStep = if (negotiation.target.marketValueEur >= 30_000_000L) 10_000_000L else 2_000_000L
                            val smallStep = if (negotiation.target.marketValueEur >= 30_000_000L) 2_000_000L else 500_000L

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(onClick = { onAdjustOffer(-bigStep) }, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.weight(1f)) {
                                    Text("-${formatEuroValue(bigStep)}", fontFamily = OutfitFontFamily, fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { onAdjustOffer(-smallStep) }, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.weight(1f)) {
                                    Text("-${formatEuroValue(smallStep)}", fontFamily = OutfitFontFamily, fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { onAdjustOffer(smallStep) }, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.weight(1f)) {
                                    Text("+${formatEuroValue(smallStep)}", fontFamily = OutfitFontFamily, fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { onAdjustOffer(bigStep) }, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.weight(1f)) {
                                    Text("+${formatEuroValue(bigStep)}", fontFamily = OutfitFontFamily, fontSize = 11.sp)
                                }
                            }

                            FilterChip(
                                selected = negotiation.sellOnClause,
                                onClick = onToggleSellOnClause,
                                label = { Text("إضافة بند 10% من إعادة البيع (-8% من السعر)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        } else {
                            Text("دور اللاعب في الفريق:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SquadRole.entries.forEach { role ->
                                    FilterChip(
                                        selected = negotiation.squadRole == role,
                                        onClick = { onUpdateContractTerms(role, null, 0L, 0L) },
                                        label = { Text(role.titleAr, fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ChampionshipGold,
                                            selectedLabelColor = StadiumMidnight
                                        )
                                    )
                                }
                            }

                            Text("مدة العقد:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(3, 4, 5).forEach { yrs ->
                                    FilterChip(
                                        selected = negotiation.contractYears == yrs,
                                        onClick = { onUpdateContractTerms(null, yrs, 0L, 0L) },
                                        label = { Text("$yrs سنوات", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PitchEmerald,
                                            selectedLabelColor = StadiumMidnight
                                        )
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الراتب: ${formatEuroValue(negotiation.offeredWageEur)}/أسبوع",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ElectricCyan
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onUpdateContractTerms(null, null, -25_000L, 0L) }) { Text("-€25K", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { onUpdateContractTerms(null, null, 25_000L, 0L) }) { Text("+€25K", fontSize = 11.sp) }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مكافأة توقيع: ${formatEuroValue(negotiation.signingBonusEur)}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ChampionshipGold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onUpdateContractTerms(null, null, 0L, -1_000_000L) }) { Text("-€1M", fontSize = 11.sp) }
                                    OutlinedButton(onClick = { onUpdateContractTerms(null, null, 0L, 1_000_000L) }) { Text("+€1M", fontSize = 11.sp) }
                                }
                            }
                        }

                        Button(
                            onClick = onSubmitOffer,
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_transfer_offer")
                        ) {
                            Text(
                                text = if (isStage1) "تقديم العرض للنادي" else "تقديم عرض العقد للاعب",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = onDismissNegotiation,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = StadiumMidnight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("إغلاق", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showClubPickerDialog) {
        var clubSearch by remember { mutableStateOf("") }
        var pickerLeague by remember { mutableStateOf<String?>(null) }
        val matchingClubs = remember(clubSearch, pickerLeague, fc27Clubs) {
            Fc27Database.searchClubs(query = clubSearch, league = pickerLeague, limit = 80)
        }
        Dialog(onDismissRequest = { showClubPickerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, ChampionshipGold, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اختر ناديك من ${fc27Leagues.size} دوري و ${fc27Clubs.size} نادٍ",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampionshipGold
                    )
                    OutlinedTextField(
                        value = clubSearch,
                        onValueChange = { clubSearch = it },
                        placeholder = { Text("ابحث باسم النادي أو الدوري...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = pickerLeague == null,
                                onClick = { pickerLeague = null },
                                label = { Text("الكل", fontSize = 11.sp) }
                            )
                        }
                        items(fc27Leagues, key = { "pk_lg_${it.id}" }) { lg ->
                            FilterChip(
                                selected = pickerLeague == lg.name,
                                onClick = { pickerLeague = lg.name },
                                label = { Text("${lg.badgeCode} • ${lg.titleAr}", fontSize = 11.sp) }
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(matchingClubs, key = { "${it.league}_${it.name}" }) { club ->
                            val isSelected = club.name.equals(career.managedClub, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PitchEmerald.copy(alpha = 0.18f) else StadiumCardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (isSelected) PitchEmerald else StadiumBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectClub(club.name)
                                        showClubPickerDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        ClubCrestBadge(clubName = club.name, size = 28.dp)
                                        Column {
                                            Text(club.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                            Text("${club.league} • ${club.playerCount} لاعب", fontSize = 11.sp, color = TextSecondary)
                                        }
                                    }
                                    Text(
                                        text = "OVR ${club.ovr}",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ChampionshipGold
                                    )
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showClubPickerDialog = false },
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
private fun ManagerSectionChip(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PitchEmerald else StadiumCard,
        modifier = modifier.border(1.dp, if (selected) PitchEmerald else StadiumBorder, RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) StadiumMidnight else TextPrimary
            )
        }
    }
}
