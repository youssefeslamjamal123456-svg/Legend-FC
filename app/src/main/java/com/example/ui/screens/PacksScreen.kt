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
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ClubProfile
import com.example.data.Fc27Database
import com.example.data.Fc27Player
import com.example.data.FootballCatalog
import com.example.data.PackDefinition
import com.example.data.PlayerRarity
import com.example.data.PlayerTemplate
import com.example.data.SquadPlayer
import com.example.data.formatCoins
import com.example.data.formatEuroValue
import com.example.ui.PackRevealState
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.FutPlayerCard
import com.example.ui.components.PlayerPortraitAvatar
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

private enum class MarketPosFilter(val labelAr: String, val positions: Set<String>) {
    ALL("الكل", emptySet()),
    ATT("مهاجمين", setOf("ST", "LW", "RW")),
    MID("وسط", setOf("CAM", "CM", "CDM")),
    DEF("دفاع", setOf("CB", "LB", "RB")),
    GK("حراس", setOf("GK"))
}

@Composable
fun PacksScreen(
    club: ClubProfile,
    packReveal: PackRevealState?,
    onOpenPack: (PackDefinition, Boolean) -> Unit,
    onBuyMarketPlayer: (PlayerTemplate) -> Unit,
    onSignNominating: (PlayerTemplate, Long) -> Unit,
    onDismissReveal: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Transfer Market (DLS/FIFA), 1 = Packs & Contracts (FC/eFootball)
    var searchQuery by remember { mutableStateOf("") }
    var posFilter by remember { mutableStateOf(MarketPosFilter.ALL) }
    var selectedLeague by remember { mutableStateOf<String?>(null) }
    var marketSeed by remember { mutableIntStateOf(0) }
    var showFc27Catalog by remember { mutableStateOf(false) }

    val fc27AllPlayers by Fc27Database.players.collectAsStateWithLifecycle()
    val fc27Leagues by Fc27Database.leagues.collectAsStateWithLifecycle()

    val marketListings = remember(marketSeed, searchQuery, posFilter) {
        val base = if (searchQuery.isBlank() && posFilter == MarketPosFilter.ALL) {
            // Dream League / FIFA PC style rotating live market window of featured stars + Ronaldo/Messi always visible
            val pinned = FootballCatalog.playerPool.filter {
                it.name in listOf("كريستيانو رونالدو", "ليونيل ميسي", "كيليان مبابي", "محمد صلاح")
            }
            val rest = FootballCatalog.playerPool
                .filterNot { it in pinned }
                .shuffled(kotlin.random.Random(marketSeed + 42))
                .take(16)
            (pinned + rest).distinctBy { it.name }.sortedByDescending { it.ovr }
        } else {
            FootballCatalog.playerPool.filter { p ->
                val matchesPos = posFilter == MarketPosFilter.ALL || p.position in posFilter.positions
                val q = searchQuery.trim()
                val matchesQ = q.isEmpty() || p.name.contains(q, ignoreCase = true) ||
                    p.club.contains(q, ignoreCase = true) || p.nation.contains(q, ignoreCase = true)
                matchesPos && matchesQ
            }.sortedByDescending { it.ovr }
        }
        base
    }

    val fc27SearchResults: List<Fc27Player> = remember(fc27AllPlayers, searchQuery, posFilter, selectedLeague, showFc27Catalog) {
        if (!showFc27Catalog && searchQuery.isBlank() && selectedLeague == null) {
            emptyList()
        } else {
            Fc27Database.search(
                query = searchQuery,
                positions = posFilter.positions,
                league = selectedLeague,
                limit = 80
            )
        }
    }

    val nominatingStars = remember {
        FootballCatalog.playerPool.filter {
            it.rarity == PlayerRarity.ICON || it.rarity == PlayerRarity.TOTW || it.rarity == PlayerRarity.HERO
        }.take(8)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumMidnight)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = StadiumSurface,
            contentColor = ChampionshipGold,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ChampionshipGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("سوق الانتقالات (DLS / FIFA)", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                modifier = Modifier.testTag("store_tab_market")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("الباكات وعقود eFootball", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                modifier = Modifier.testTag("store_tab_packs")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("سوق شراء اللاعبين المباشر", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold)
                            Text(
                                text = "اشترِ أي نجم فوراً من ${fc27Leagues.size.coerceAtLeast(1)} دوري و ${fc27AllPlayers.size} لاعب FC 27",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { marketSeed++ },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StadiumCardElevated)
                                .testTag("refresh_market_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "تحديث السوق", tint = ElectricCyan)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث بالاسم أو النادي أو الدوري (مبابي، Real Madrid، Al Hilal...)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ElectricCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("market_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = showFc27Catalog,
                                onClick = { showFc27Catalog = !showFc27Catalog },
                                label = {
                                    Text(
                                        text = "قاعدة FC 27 (${fc27AllPlayers.size} نجم)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold,
                                    selectedLabelColor = StadiumMidnight
                                ),
                                modifier = Modifier.testTag("toggle_fc27_catalog")
                            )
                        }
                        items(MarketPosFilter.entries) { filter ->
                            FilterChip(
                                selected = posFilter == filter,
                                onClick = { posFilter = filter },
                                label = { Text(filter.labelAr, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PitchEmerald,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }
                }

                if (fc27Leagues.isNotEmpty()) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedLeague == null,
                                    onClick = { selectedLeague = null },
                                    label = { Text("كل الدوريات (${fc27Leagues.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan,
                                        selectedLabelColor = StadiumMidnight
                                    )
                                )
                            }
                            items(fc27Leagues, key = { "mkt_lg_${it.id}" }) { lg ->
                                FilterChip(
                                    selected = selectedLeague == lg.name,
                                    onClick = {
                                        selectedLeague = if (selectedLeague == lg.name) null else lg.name
                                        if (selectedLeague != null) showFc27Catalog = true
                                    },
                                    label = { Text("${lg.badgeCode} • ${lg.titleAr}", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan,
                                        selectedLabelColor = StadiumMidnight
                                    )
                                )
                            }
                        }
                    }
                }

                if (!showFc27Catalog && selectedLeague == null) {
                    items(marketListings, key = { "${it.name}_${it.club}" }) { player ->
                        val canAfford = club.coins >= player.marketValueEur
                        val bio = FootballCatalog.getBio(player.name, player.age)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StadiumCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (player.rarity == PlayerRarity.ICON) ChampionshipGold.copy(alpha = 0.6f) else StadiumBorder,
                                    RoundedCornerShape(18.dp)
                                )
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
                                        size = 46.dp,
                                        borderColor = if (player.rarity == PlayerRarity.ICON) ChampionshipGold else ElectricCyan
                                    )
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ChampionshipGold.copy(alpha = 0.16f))
                                        .border(1.dp, ChampionshipGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = player.ovr.toString(),
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = ChampionshipGold,
                                            lineHeight = 16.sp
                                        )
                                        Text(
                                            text = player.position,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 9.sp,
                                            color = ElectricCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(player.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (bio.retiredYear != null) ChampionshipGold.copy(alpha = 0.18f)
                                                    else ElectricCyan.copy(alpha = 0.14f)
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (bio.retiredYear != null) "معتزل ${bio.retiredYear}" else "${player.age} سنة",
                                                fontSize = 9.sp,
                                                color = if (bio.retiredYear != null) ChampionshipGold else ElectricCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${player.club} • مواليد ${bio.birthDateAr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "السعر: ${formatEuroValue(player.marketValueEur)}",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = if (canAfford) PitchEmerald else ChampionshipGold
                                    )
                                }
                            }

                                Button(
                                    onClick = { onBuyMarketPlayer(player) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canAfford) PitchEmerald else StadiumCardElevated,
                                        contentColor = if (canAfford) StadiumMidnight else TextSecondary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("buy_market_${player.name}")
                                ) {
                                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("شراء", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                if (fc27SearchResults.isNotEmpty()) {
                    item {
                        Text(
                            text = "نتائج قاعدة بيانات EA SPORTS FC 27 (${fc27SearchResults.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(fc27SearchResults, key = { "fc27_${it.id}" }) { fcPlayer ->
                        val tpl = remember(fcPlayer.id) { fcPlayer.toPlayerTemplate() }
                        val canAfford = club.coins >= tpl.marketValueEur
                        val topStyle = fcPlayer.playstyles.firstOrNull { it.endsWith("+") } ?: fcPlayer.playstyles.firstOrNull()
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StadiumCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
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
                                        playerName = fcPlayer.name,
                                        clubName = fcPlayer.club,
                                        size = 46.dp,
                                        borderColor = ChampionshipGold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ChampionshipGold.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = fcPlayer.ovr.toString(),
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = ChampionshipGold,
                                                lineHeight = 15.sp
                                            )
                                            Text(
                                                text = fcPlayer.position,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 9.sp,
                                                color = ElectricCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column {
                                        Text(fcPlayer.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            text = "${fcPlayer.club} • ${fcPlayer.league} • ${fcPlayer.birthdate}",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "السعر: ${formatEuroValue(tpl.marketValueEur)}" + (topStyle?.let { " • $it" } ?: ""),
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (canAfford) PitchEmerald else ChampionshipGold
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onBuyMarketPlayer(tpl) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canAfford) PitchEmerald else StadiumCardElevated,
                                        contentColor = if (canAfford) StadiumMidnight else TextSecondary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("buy_fc27_${fcPlayer.id}")
                                ) {
                                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("شراء", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column {
                        Text("متجر الباكات وعقود الترشيح", style = MaterialTheme.typography.headlineMedium, color = ChampionshipGold)
                        Text("نظام باكات FC Mobile + عقود ترشيح النجوم المضمونة من eFootball", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                // eFootball Nominating Contracts Strip
                item {
                    Text(
                        text = "عقود الترشيح الخاصة (eFootball ShowTime)",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(nominatingStars, key = { "nom_${it.name}" }) { star ->
                            val gemCost = ((star.ovr - 75) * 45L).coerceAtLeast(350L)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = StadiumCard,
                                modifier = Modifier
                                    .width(172.dp)
                                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PlayerPortraitAvatar(
                                                playerName = star.name,
                                                clubName = star.club,
                                                size = 38.dp,
                                                borderColor = ElectricCyan
                                            )
                                            Text(
                                                text = "OVR ${star.ovr}",
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ChampionshipGold
                                            )
                                        }
                                        Icon(Icons.Filled.Verified, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                    }
                                    val starBio = FootballCatalog.getBio(star.name, star.age)
                                    Text(star.name, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                                    Text(
                                        text = if (starBio.retiredYear != null) "${star.position} • معتزل ${starBio.retiredYear}" else "${star.position} • ${star.club}",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                    Text("القيمة: ${formatEuroValue(star.marketValueEur)}", fontFamily = OutfitFontFamily, fontSize = 11.sp, color = PitchEmerald)

                                    Button(
                                        onClick = { onSignNominating(star, gemCost) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StadiumMidnight),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تعاقد $gemCost", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "باكات اللاعبين بالملايين",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionshipGold
                    )
                }

                items(FootballCatalog.packs, key = { it.id }) { pack ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = StadiumCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StadiumBorder, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pack_elite),
                                contentDescription = pack.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(116.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.5.dp, ChampionshipGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = pack.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = pack.subtitleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ElectricCyan
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenPack(pack, false) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ChampionshipGold,
                                            contentColor = StadiumMidnight
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("open_pack_coins_${pack.id}")
                                    ) {
                                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(formatCoins(pack.coinsCost), fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { onOpenPack(pack, true) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("open_pack_gems_${pack.id}")
                                    ) {
                                        Icon(Icons.Filled.Diamond, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(pack.gemsCost.toString(), color = ElectricCyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (packReveal != null) {
        Dialog(
            onDismissRequest = onDismissReveal,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = StadiumCard,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(2.dp, ChampionshipGold, RoundedCornerShape(24.dp))
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(ChampionshipGold.copy(alpha = 0.2f), StadiumMidnight)
                            )
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ChampionshipGold)
                            Text(
                                text = "ووك آوت! ${packReveal.pack.titleAr}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampionshipGold
                            )
                        }

                        Text(
                            text = "تمت إضافة جميع اللاعبين إلى ناديك بنجاح!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PitchEmerald,
                            textAlign = TextAlign.Center
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(packReveal.players) { t ->
                                val cardModel = SquadPlayer(
                                    name = t.name,
                                    position = t.position,
                                    nation = t.nation,
                                    club = t.club,
                                    ovr = t.ovr,
                                    pot = t.pot,
                                    pac = t.pac,
                                    sho = t.sho,
                                    pas = t.pas,
                                    dri = t.dri,
                                    def = t.def,
                                    phy = t.phy,
                                    rarity = t.rarity.name,
                                    marketValueEur = t.marketValueEur
                                )
                                FutPlayerCard(player = cardModel, modifier = Modifier.width(154.dp))
                            }
                        }

                        Button(
                            onClick = onDismissReveal,
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pack_reveal_collect_button")
                        ) {
                            Text("رائع! إغلاق واستعراض النادي", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
