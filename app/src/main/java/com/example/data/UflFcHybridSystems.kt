package com.example.data

import kotlin.math.min

/**
 * Unified hybrid mechanics bridging:
 * - UFL (Reputation RP budget, Fair-to-Play Match Rating, Player Perk/XP Leveling)
 * - FC Mobile (Rank-Up / Training Level, VS Attack Chance Tiers)
 * - FC 27 (Squad Chemistry 0..33, FC IQ Tactical Roles, Active PlayStyles+)
 */
enum class FcIqTactic(
    val titleAr: String,
    val badgeEn: String,
    val lineShiftY: Float,
    val attackPushBonus: Float,
    val aiPressMultiplier: Float
) {
    BUILD_UP("بناء لعب", "BUILD UP", 0.00f, -0.14f, 1.00f),
    COUNTER("مرتدة سريعة", "COUNTER", 0.06f, -0.24f, 0.90f),
    HIGH_PRESS("ضغط عالي", "HIGH PRESS", -0.10f, -0.22f, 1.32f),
    LOW_BLOCK("تكتل دفاعي", "LOW BLOCK", 0.12f, -0.06f, 1.10f)
}

enum class VsaChanceType(val titleAr: String, val spawnY: Float, val spawnXRange: ClosedFloatingPointRange<Float>) {
    GREAT("فرصة ذهبية 🔥", 0.25f, 0.34f..0.66f),
    GOOD("فرصة جيدة ⚡", 0.35f, 0.24f..0.76f),
    COUNTER("مرتدة سريعة 🚀", 0.44f, 0.20f..0.80f)
}

data class SquadChemistryReport(
    val totalChemistry: Int, // 0..33
    val clubLinks: Int,
    val nationLinks: Int,
    val ovrBoost: Int // 0..+3 active in-match bonus
)

data class UflReputationReport(
    val rpCap: Int,
    val rpUsed: Int,
    val divisionTitleAr: String
) {
    val withinFairCap: Boolean get() = rpUsed <= rpCap
}

object UflFcHybridSystems {

    fun playerRpCost(player: SquadPlayer): Int {
        val base = when {
            player.ovr >= 92 -> 24_000
            player.ovr >= 88 -> 17_500
            player.ovr >= 84 -> 12_500
            player.ovr >= 80 -> 8_500
            player.ovr >= 75 -> 5_500
            else -> 3_000
        }
        val rarityBonus = when (PlayerRarity.fromRaw(player.rarity)) {
            PlayerRarity.ICON -> 4_500
            PlayerRarity.HERO -> 2_500
            PlayerRarity.TOTW -> 1_500
            else -> 0
        }
        return base + rarityBonus
    }

    fun calculateReputation(club: ClubProfile, starters: List<SquadPlayer>): UflReputationReport {
        val rpCap = 120_000 + (club.clubWins * 8_500) + (club.clubMatchesPlayed * 2_000)
        val rpUsed = starters.sumOf { playerRpCost(it) }
        val divTitle = when {
            club.clubWins >= 25 -> "دوري النخبة • Premier"
            club.clubWins >= 18 -> "الماسي • Ruby"
            club.clubWins >= 12 -> "البلاتيني • Platinum"
            club.clubWins >= 7 -> "الذهبي • Gold"
            club.clubWins >= 3 -> "الفضي • Silver"
            else -> "البرونزي • Bronze"
        }
        return UflReputationReport(
            rpCap = rpCap,
            rpUsed = rpUsed,
            divisionTitleAr = divTitle
        )
    }

    fun calculateChemistry(starters: List<SquadPlayer>): SquadChemistryReport {
        if (starters.isEmpty()) return SquadChemistryReport(0, 0, 0, 0)
        val clubCounts = starters.groupingBy { it.club.lowercase() }.eachCount()
        val nationCounts = starters.groupingBy { it.nation.lowercase() }.eachCount()

        var total = 0
        var clubLinks = 0
        var nationLinks = 0
        for (p in starters) {
            val sameClub = (clubCounts[p.club.lowercase()] ?: 1) - 1
            val sameNation = (nationCounts[p.nation.lowercase()] ?: 1) - 1
            val isIcon = PlayerRarity.fromRaw(p.rarity) == PlayerRarity.ICON
            val cPts = if (isIcon) 3 else min(3, (if (sameClub >= 2) 2 else if (sameClub >= 1) 1 else 0) + (if (sameNation >= 2) 2 else if (sameNation >= 1) 1 else 0))
            if (sameClub >= 1) clubLinks++
            if (sameNation >= 1) nationLinks++
            total += cPts
        }
        val clamped = total.coerceIn(0, 33)
        val boost = when {
            clamped >= 28 -> 3
            clamped >= 18 -> 2
            clamped >= 9 -> 1
            else -> 0
        }
        return SquadChemistryReport(clamped, clubLinks, nationLinks, boost)
    }

    fun playerPerkLabel(player: SquadPlayer): String = when {
        player.sho >= 86 -> "Finesse+"
        player.pac >= 88 -> "Quick Step+"
        player.pas >= 86 -> "Incisive+"
        player.def >= 84 -> "Anticipate+"
        player.dri >= 87 -> "Trickster+"
        else -> "Power+"
    }

    fun playerXpLevel(player: SquadPlayer, clubMatches: Int): Int {
        val base = ((player.ovr - 62) / 3).coerceAtLeast(1)
        val bonus = (clubMatches / 4).coerceAtMost(8)
        return (base + bonus).coerceIn(1, 30)
    }
}
