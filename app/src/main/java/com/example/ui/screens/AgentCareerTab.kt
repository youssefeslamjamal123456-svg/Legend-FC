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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CareerState
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.formatEuroValue
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.PlayerPortraitAvatar
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCard
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class SponsorDeal(
    val brand: String,
    val titleAr: String,
    val clientValueBoostEur: Long,
    val agentCommissionEur: Long,
    val minOvr: Int
)

private val sponsorDeals = listOf(
    SponsorDeal("Nike Football", "عقد الحذاء الذهبي من نايكي", 5_000_000L, 4_000_000L, 72),
    SponsorDeal("Adidas Predator", "حملة أديداس للأبطال", 8_000_000L, 6_500_000L, 78),
    SponsorDeal("Emirates Fly Better", "سفير طيران الإمارات العالمي", 14_000_000L, 10_000_000L, 84),
    SponsorDeal("EA Sports FC Cover", "نجم غلاف EA Sports FC", 22_000_000L, 18_000_000L, 88)
)

@Composable
fun AgentCareerTab(
    career: CareerState,
    onSelectClientStar: (String, String, Int, Long) -> Unit,
    onSignSponsorDeal: (String, Long, Long) -> Unit,
    onBookPrivateCamp: () -> Unit,
    onBrokerTransfer: (String, Long) -> Unit,
    onPlayClientMatch: () -> Unit
) {
    val featuredClients = FootballCatalog.playerPool.filter {
        it.name in listOf(
            "كريستيانو رونالدو",
            "ليونيل ميسي",
            "لامين يامال",
            "جود بيلينجهام",
            "عمر مرموش",
            "محمد صلاح",
            "كيليان مبابي",
            "إندريك"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Agent Header Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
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
                            PlayerPortraitAvatar(
                                playerName = career.playerName,
                                clubName = career.playerClub,
                                size = 54.dp,
                                borderColor = ElectricCyan
                            )
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.BusinessCenter, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                    Text("مكتب إدارة أعمال النجم الواحد", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                }
                                Text(career.playerName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(
                                    text = "${career.playerPosition} • ${career.playerClub}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PitchEmerald
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("OVR ${career.playerOvr}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = ChampionshipGold)
                            Text(
                                text = formatEuroValue(career.playerMarketValueEur),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PitchEmerald
                            )
                        }
                    }

                    Button(
                        onClick = onPlayClientMatch,
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = StadiumMidnight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("agent_play_client_match")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مباراة استعراضية لنجمك (${career.playerName})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Switch Managed Star Client
        item {
            Text("اختر النجم الذي تدير أعماله أو استمر بلاعبك:", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(featuredClients, key = { "agent_${it.name}" }) { star ->
                    val active = career.playerName == star.name
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) PitchEmerald.copy(alpha = 0.16f) else StadiumCard,
                        modifier = Modifier
                            .width(152.dp)
                            .border(1.dp, if (active) PitchEmerald else StadiumBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectClientStar(star.name, star.club, star.ovr, star.marketValueEur)
                            }
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PlayerPortraitAvatar(
                                    playerName = star.name,
                                    clubName = star.club,
                                    size = 38.dp,
                                    borderColor = ChampionshipGold
                                )
                                Text("OVR ${star.ovr}", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = ChampionshipGold)
                            }
                            Text(star.name, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                            Text(star.club, fontSize = 11.sp, color = TextSecondary, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Private Training Camp & PR
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PitchEmerald.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("معسكر تدريب فردي خاص", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("ارفع طاقة موكلك (+1 OVR) وزد قيمته السوقية +€3.5M", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Button(
                        onClick = onBookPrivateCamp,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = StadiumMidnight),
                        modifier = Modifier.testTag("agent_private_camp")
                    ) {
                        Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تطوير (€2M)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Sponsorship & Endorsement Deals
        item {
            Text("عقود الرعاية والإعلانات (عمولة الوكيل لخزينة ناديك)", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
        }
        items(sponsorDeals, key = { it.brand }) { deal ->
            val unlocked = career.playerOvr >= deal.minOvr
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StadiumCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (unlocked) ChampionshipGold.copy(alpha = 0.5f) else StadiumBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(deal.titleAr, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            text = "${deal.brand} • عمولتك ${formatEuroValue(deal.agentCommissionEur)} • مطلوب OVR ${deal.minOvr}",
                            fontSize = 11.sp,
                            color = if (unlocked) PitchEmerald else TextSecondary
                        )
                    }
                    Button(
                        onClick = { onSignSponsorDeal(deal.brand, deal.clientValueBoostEur, deal.agentCommissionEur) },
                        enabled = unlocked,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = StadiumMidnight)
                    ) {
                        Icon(Icons.Filled.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("توقيع", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Mega Club Transfer Brokerage
        item {
            val fc27Leagues by Fc27Database.leagues.collectAsStateWithLifecycle()
            val fc27Clubs by Fc27Database.clubs.collectAsStateWithLifecycle()
            var selectedLeague by remember { mutableStateOf<String?>(null) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تفاوض على نقل موكلك لنادٍ جديد (عمولة انتقال 12%)", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                if (fc27Leagues.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedLeague == null,
                                onClick = { selectedLeague = null },
                                label = { Text("كبار العالم", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                        items(fc27Leagues.take(15), key = { "ag_lg_${it.id}" }) { lg ->
                            FilterChip(
                                selected = selectedLeague == lg.name,
                                onClick = { selectedLeague = lg.name },
                                label = { Text("${lg.badgeCode} • ${lg.titleAr}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = StadiumMidnight
                                )
                            )
                        }
                    }
                }
                val targets = remember(selectedLeague, career.playerClub, fc27Clubs) {
                    val pool = if (selectedLeague != null) {
                        Fc27Database.searchClubs(league = selectedLeague, limit = 12).map { it.name }
                    } else if (fc27Clubs.isNotEmpty()) {
                        fc27Clubs.take(12).map { it.name }
                    } else {
                        listOf("ريال مدريد", "مانشستر سيتي", "برشلونة", "ليفربول", "بايرن ميونخ", "الأهلي المصري")
                    }
                    pool.filter { !it.equals(career.playerClub, ignoreCase = true) }.take(8)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    targets.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { clubName ->
                                val commission = (career.playerMarketValueEur * 0.12).toLong().coerceIn(2_000_000L, 25_000_000L)
                                OutlinedButton(
                                    onClick = { onBrokerTransfer(clubName, commission) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    ClubCrestBadge(clubName = clubName, size = 20.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(clubName, fontSize = 11.sp, color = TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
