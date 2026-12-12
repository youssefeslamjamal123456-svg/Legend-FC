package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class PlayerRarity(val labelAr: String) {
    ICON("أيقونة معتزل"),
    TOTW("فريق الأسبوع"),
    HERO("بطل"),
    GOLD("ذهبي نادر"),
    SILVER("فضي"),
    BRONZE("برونزي");

    companion object {
        fun fromRaw(raw: String): PlayerRarity =
            entries.firstOrNull { it.name == raw } ?: GOLD
    }
}

enum class Formation(val code: String, val slots: List<String>) {
    F433("4-3-3", listOf("GK", "LB", "CB", "CB", "RB", "CDM", "CM", "CAM", "LW", "ST", "RW")),
    F442("4-4-2", listOf("GK", "LB", "CB", "CB", "RB", "LW", "CM", "CM", "RW", "ST", "ST")),
    F4231("4-2-3-1", listOf("GK", "LB", "CB", "CB", "RB", "CDM", "CDM", "LW", "CAM", "RW", "ST"));

    companion object {
        fun fromCode(code: String): Formation =
            entries.firstOrNull { it.code == code } ?: F433
    }
}

enum class PersonalityType(val titleAr: String, val titleEn: String, val descriptionAr: String) {
    MAVERICK("مافريك", "Maverick", "الجرأة، المهارة الفردية، التسديدات الحاسمة، والجاذبية الإعلامية"),
    VIRTUOSO("فيرتشوزو", "Virtuoso", "الذكاء التكتيكي، التمريرات الساحرة، الرؤية، والتحكم بالكرة"),
    HEARTBEAT("هارت بيت", "Heartbeat", "الروح القيادية، اللياقة البدنية، الالتزام الجماعي، والدفاع المستميت")
}

enum class TransferWindowState(val titleAr: String, val open: Boolean) {
    SUMMER_OPEN("سوق الانتقالات الصيفية مفتوح (يوليو - أغسطس)", true),
    WINTER_OPEN("سوق الانتقالات الشتوية مفتوح (يناير)", true),
    CLOSED("سوق الانتقالات مغلق حالياً", false)
}

enum class SquadTrainingFocus(
    val titleAr: String,
    val subtitleAr: String,
    val coinsCost: Long,
    val gemsCost: Long
) {
    ATTACK("تطوير هجومي", "+2 سرعة، +2 تسديد، +1 مراوغة", 4_000_000L, 0L),
    TACTICAL("تطوير تكتيكي", "+2 تمرير، +2 دفاع، +1 بدني", 4_000_000L, 0L),
    EVOLUTION("تطوير خارق Evolution", "+2 جميع الطاقات و+2 OVR", 0L, 250L)
}

data class PlayerBio(
    val birthDateAr: String,
    val retiredYear: Int? = null
)

fun transferWindowForMonth(month: Int): TransferWindowState = when (month) {
    7, 8 -> TransferWindowState.SUMMER_OPEN
    1 -> TransferWindowState.WINTER_OPEN
    else -> TransferWindowState.CLOSED
}

fun monthNameAr(month: Int): String = when (month) {
    1 -> "يناير"
    2 -> "فبراير"
    3 -> "مارس"
    4 -> "أبريل"
    5 -> "مايو"
    6 -> "يونيو"
    7 -> "يوليو"
    8 -> "أغسطس"
    9 -> "سبتمبر"
    10 -> "أكتوبر"
    11 -> "نوفمبر"
    12 -> "ديسمبر"
    else -> "يوليو"
}

fun formatEuroValue(valueEur: Long): String {
    return when {
        valueEur >= 1_000_000L -> String.format(Locale.US, "€%.1fM", valueEur / 1_000_000.0)
        valueEur >= 1_000L -> String.format(Locale.US, "€%dK", valueEur / 1_000L)
        else -> "€$valueEur"
    }
}

fun formatCoins(coins: Long): String {
    return when {
        coins >= 1_000_000L -> {
            val m = coins / 1_000_000.0
            if (coins % 1_000_000L == 0L) String.format(Locale.US, "€%dM", coins / 1_000_000L)
            else String.format(Locale.US, "€%.1fM", m)
        }
        coins >= 1_000L -> String.format(Locale.US, "€%dK", coins / 1_000L)
        else -> "€$coins"
    }
}

@Keep
@IgnoreExtraProperties
data class ClubProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clubName: String = "ريال مدريد",
    val managerName: String = "المدرب",
    val coins: Long = 250_000_000L,
    val gems: Long = 1_500L,
    val formation: String = "4-3-3",
    val clubMatchesPlayed: Int = 0,
    val clubWins: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SquadPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val position: String = "CM",
    val nation: String = "",
    val club: String = "",
    val ovr: Int = 75,
    val pot: Int = 80,
    val pac: Int = 75,
    val sho: Int = 72,
    val pas: Int = 74,
    val dri: Int = 75,
    val def: Int = 60,
    val phy: Int = 72,
    val rarity: String = "GOLD",
    val marketValueEur: Long = 10_000_000L,
    val starter: Boolean = false,
    val slotIndex: Int = -1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CareerState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "يوسف النجم",
    val playerPosition: String = "ST",
    val playerNumber: Int = 10,
    val playerClub: String = "ريال مدريد",
    val playerOvr: Int = 74,
    val playerMarketValueEur: Long = 8_500_000L,
    val maverickPoints: Int = 120,
    val virtuosoPoints: Int = 100,
    val heartbeatPoints: Int = 110,
    val playerMatches: Int = 0,
    val playerGoals: Int = 0,
    val playerAssists: Int = 0,
    val managedClub: String = "ريال مدريد",
    val transferBudgetEur: Long = 85_000_000L,
    val wageBudgetEur: Long = 1_200_000L,
    val currentMonth: Int = 7, // Starts in Summer Transfer Window
    val seasonYear: Int = 2026,
    val leagueWins: Int = 0,
    val leagueDraws: Int = 0,
    val leagueLosses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val leaguePoints: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val dominantPersonality: PersonalityType
        get() = when {
            maverickPoints >= virtuosoPoints && maverickPoints >= heartbeatPoints -> PersonalityType.MAVERICK
            virtuosoPoints >= maverickPoints && virtuosoPoints >= heartbeatPoints -> PersonalityType.VIRTUOSO
            else -> PersonalityType.HEARTBEAT
        }

    val totalPersonalityPoints: Int
        get() = (maverickPoints + virtuosoPoints + heartbeatPoints).coerceAtLeast(1)

    val personalityTier: Int
        get() = (totalPersonalityPoints / 250 + 1).coerceIn(1, 7)
}

@Keep
@IgnoreExtraProperties
data class ManagerPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val age: Int = 22,
    val position: String = "CM",
    val nation: String = "",
    val ovr: Int = 75,
    val pot: Int = 82,
    val marketValueEur: Long = 15_000_000L,
    val wageEur: Long = 45_000L,
    val youthGraduate: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class YouthProspect(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val age: Int = 16,
    val position: String = "CAM",
    val nation: String = "",
    val scoutRegion: String = "مصر وشمال أفريقيا",
    val ovr: Int = 62,
    val potMin: Int = 78,
    val potMax: Int = 92,
    val marketValueEur: Long = 1_400_000L,
    val promoted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EventProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventKey: String = "",
    val stage: Int = 0,
    val completed: Boolean = false,
    val rewardClaimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RetiredPlayer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val position: String = "CM",
    val nation: String = "",
    val ageAtRetirement: Int = 36,
    val finalOvr: Int = 80,
    val retiredYear: Int = 2026,
    val legacyNote: String = "أسطورة معتزل",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
