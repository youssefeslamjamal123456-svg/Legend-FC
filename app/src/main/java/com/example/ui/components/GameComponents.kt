package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.ClubProfile
import com.example.data.CrestPattern
import com.example.data.Fc27Database
import com.example.data.FootballCatalog
import com.example.data.PlayerPhotoResolver
import com.example.data.PlayerRarity
import com.example.data.SquadPlayer
import com.example.data.formatCoins
import com.example.data.formatEuroValue
import kotlinx.coroutines.launch
import com.example.ui.theme.CardBronzeBg
import com.example.ui.theme.CardGoldBg
import com.example.ui.theme.CardHeroPurple
import com.example.ui.theme.CardIconBorder
import com.example.ui.theme.CardIconGold
import com.example.ui.theme.CardSilverBg
import com.example.ui.theme.CardTotwBg
import com.example.ui.theme.CardTotwGold
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumCardElevated
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ClubCrestBadge(
    clubName: String,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val style = FootballCatalog.crestForClub(clubName)
    val primary = Color(style.primaryHex)
    val secondary = Color(style.secondaryHex)
    val accent = Color(style.accentHex)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.16f)
                cubicTo(w * 0.92f, h * 0.58f, w * 0.78f, h * 0.84f, w * 0.5f, h * 0.97f)
                cubicTo(w * 0.22f, h * 0.84f, w * 0.08f, h * 0.58f, w * 0.08f, h * 0.16f)
                close()
            }

            clipPath(shield) {
                drawRect(color = secondary)
                when (style.pattern) {
                    CrestPattern.STRIPES_VERT -> {
                        val stripeW = w / 5f
                        drawRect(color = primary, topLeft = Offset(stripeW * 0.5f, 0f), size = androidx.compose.ui.geometry.Size(stripeW, h))
                        drawRect(color = primary, topLeft = Offset(stripeW * 2.5f, 0f), size = androidx.compose.ui.geometry.Size(stripeW, h))
                    }
                    CrestPattern.STRIPES_DIAG -> {
                        val sash = Path().apply {
                            moveTo(0f, h * 0.68f)
                            lineTo(w * 0.68f, 0f)
                            lineTo(w, 0f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(sash, color = primary)
                    }
                    CrestPattern.HALVES -> {
                        drawRect(color = primary, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w * 0.5f, h))
                    }
                    CrestPattern.CHEVRON -> {
                        val chev = Path().apply {
                            moveTo(0f, h * 0.34f)
                            lineTo(w * 0.5f, h * 0.60f)
                            lineTo(w, h * 0.34f)
                            lineTo(w, h * 0.54f)
                            lineTo(w * 0.5f, h * 0.80f)
                            lineTo(0f, h * 0.54f)
                            close()
                        }
                        drawPath(chev, color = primary)
                    }
                    CrestPattern.CROWN -> {
                        drawCircle(color = primary.copy(alpha = 0.24f), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f))
                        val crown = Path().apply {
                            moveTo(w * 0.28f, h * 0.28f)
                            lineTo(w * 0.36f, h * 0.14f)
                            lineTo(w * 0.50f, h * 0.24f)
                            lineTo(w * 0.64f, h * 0.14f)
                            lineTo(w * 0.72f, h * 0.28f)
                            close()
                        }
                        drawPath(crown, color = accent)
                    }
                    CrestPattern.EAGLE, CrestPattern.STAR -> {
                        drawCircle(color = primary.copy(alpha = 0.26f), radius = w * 0.33f, center = Offset(w * 0.5f, h * 0.52f))
                        drawCircle(color = accent.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.20f))
                    }
                }
                // Dark scrim band for crisp monogram readability
                drawRect(
                    color = Color.Black.copy(alpha = 0.44f),
                    topLeft = Offset(0f, h * 0.36f),
                    size = androidx.compose.ui.geometry.Size(w, h * 0.28f)
                )
            }
            drawPath(shield, color = accent, style = Stroke(width = (size.value * 0.055f).coerceAtLeast(1.8f)))
        }

        Text(
            text = style.monogram.take(4),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.26f).coerceIn(7f, 15f).sp,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun PlayerPortraitAvatar(
    playerName: String,
    clubName: String,
    size: Dp = 54.dp,
    borderColor: Color = ChampionshipGold,
    showClubBadge: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val primaryUrl = remember(playerName) { PlayerPhotoResolver.primaryPortraitUrl(playerName) }
    var activeUrl by remember(playerName, primaryUrl) { mutableStateOf(primaryUrl) }
    var triedFallback by remember(playerName) { mutableStateOf(false) }
    var isLoaded by remember(playerName) { mutableStateOf(false) }

    LaunchedEffect(playerName, activeUrl, triedFallback) {
        if (activeUrl == null && !triedFallback) {
            triedFallback = true
            PlayerPhotoResolver.resolveFallbackPortraitUrl(playerName)?.let { resolved ->
                activeUrl = resolved
                isLoaded = false
            }
        }
    }

    val initials = remember(playerName) {
        playerName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1) }
            .uppercase()
            .ifEmpty { "FC" }
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(StadiumCardElevated, StadiumSurface)
                    )
                )
                .border(1.5.dp, borderColor.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!isLoaded) {
                Text(
                    text = initials,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.30f).coerceIn(10f, 22f).sp,
                    color = borderColor.copy(alpha = 0.9f),
                    maxLines = 1
                )
            }
            val currentUrl = activeUrl
            if (!currentUrl.isNullOrBlank()) {
                val request = remember(currentUrl) {
                    ImageRequest.Builder(context)
                        .data(currentUrl)
                        .addHeader("User-Agent", "LegendFC-Android/1.0 (https://legendfc.app)")
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = playerName,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    onSuccess = { isLoaded = true },
                    onError = {
                        isLoaded = false
                        if (!triedFallback) {
                            triedFallback = true
                            scope.launch {
                                val fallback = PlayerPhotoResolver.resolveFallbackPortraitUrl(playerName)
                                if (!fallback.isNullOrBlank() && fallback != currentUrl) {
                                    activeUrl = fallback
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showClubBadge) {
            ClubCrestBadge(
                clubName = clubName,
                size = (size.value * 0.38f).coerceIn(16f, 26f).dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
            )
        }
    }
}

@Composable
fun TopClubBar(
    club: ClubProfile,
    clubOvr: Int,
    showSignOut: Boolean = true,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = StadiumSurface.copy(alpha = 0.98f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Signature UFL sharp volt-lime left bar
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 34.dp)
                            .background(PitchEmerald)
                    )
                    ClubCrestBadge(clubName = club.clubName, size = 34.dp)
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = club.clubName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(PitchEmerald.copy(alpha = 0.14f))
                                    .border(1.dp, PitchEmerald.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "OVR $clubOvr",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = PitchEmerald
                                )
                            }
                        }
                        Text(
                            text = "FAIR TO PLAY • ${club.formation} • ${club.clubWins}W",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            letterSpacing = 0.5.sp,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CurrencyPill(
                        icon = Icons.Filled.MonetizationOn,
                        label = "CP",
                        value = formatCoins(club.coins),
                        tint = PitchEmerald
                    )
                    CurrencyPill(
                        icon = Icons.Filled.Diamond,
                        label = "LP",
                        value = formatCoins(club.gems),
                        tint = ElectricCyan
                    )
                    if (showSignOut) {
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "تسجيل الخروج",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            // Razor-thin UFL hairline divider with subtle volt-lime edge glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PitchEmerald.copy(alpha = 0.7f),
                                StadiumBorder,
                                StadiumBorder
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun CurrencyPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    label: String = ""
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(StadiumCardElevated)
            .border(1.dp, StadiumBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp,
                color = tint
            )
        }
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = TextPrimary
        )
    }
}

@Composable
fun FutPlayerCard(
    player: SquadPlayer,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val rarity = PlayerRarity.fromRaw(player.rarity)
    val bio = FootballCatalog.getBio(player.name)
    val (bgBrush, accentColor, textColor) = when (rarity) {
        PlayerRarity.ICON -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF282210), Color(0xFF0E1012))),
            CardIconBorder,
            TextPrimary
        )
        PlayerRarity.TOTW -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF1A2506), Color(0xFF0B0E11))),
            CardTotwGold,
            TextPrimary
        )
        PlayerRarity.HERO -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF1D1633), Color(0xFF0B0E12))),
            ElectricCyan,
            TextPrimary
        )
        PlayerRarity.GOLD -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF1B2127), Color(0xFF0D1014))),
            PitchEmerald,
            TextPrimary
        )
        PlayerRarity.SILVER -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF1E242B), Color(0xFF0F1317))),
            Color(0xFFD5DDE5),
            TextPrimary
        )
        PlayerRarity.BRONZE -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF241B15), Color(0xFF100E0C))),
            Color(0xFFE59D6B),
            TextPrimary
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgBrush)
            .border(1.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        // Signature UFL sharp top accent strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accentColor)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = player.ovr.toString(),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = accentColor,
                        lineHeight = 25.sp
                    )
                    Text(
                        text = player.position,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        letterSpacing = 0.6.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(0.8.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (bio.retiredYear != null) "ICON ${bio.retiredYear}" else rarity.labelAr,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PlayerPortraitAvatar(
                playerName = player.name,
                clubName = player.club,
                size = 58.dp,
                borderColor = accentColor,
                showClubBadge = true
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = player.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${player.nation} • ${player.club}",
                fontSize = 9.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(accentColor.copy(alpha = 0.30f))
            )
            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("PAC", player.pac, textColor)
                MiniStat("SHO", player.sho, textColor)
                MiniStat("PAS", player.pas, textColor)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("DRI", player.dri, textColor)
                MiniStat("DEF", player.def, textColor)
                MiniStat("PHY", player.phy, textColor)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.42f))
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CP ${formatEuroValue(player.marketValueEur)}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = accentColor,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = value.toString(),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = color
        )
        Text(
            text = label,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = TextSecondary
        )
    }
}
