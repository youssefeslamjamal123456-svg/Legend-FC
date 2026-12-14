package com.example.data

import kotlin.random.Random

data class PlayerTemplate(
    val name: String,
    val position: String,
    val nation: String,
    val club: String,
    val age: Int,
    val ovr: Int,
    val pot: Int,
    val pac: Int,
    val sho: Int,
    val pas: Int,
    val dri: Int,
    val def: Int,
    val phy: Int,
    val rarity: PlayerRarity,
    val marketValueEur: Long,
    val wageEur: Long
)

data class PackDefinition(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val coinsCost: Long,
    val gemsCost: Long,
    val minOvr: Int,
    val maxOvr: Int,
    val guaranteedRarity: PlayerRarity,
    val cardCount: Int
)

data class LiveEventDef(
    val key: String,
    val titleAr: String,
    val subtitleAr: String,
    val maxStages: Int,
    val coinsReward: Long,
    val gemsReward: Long,
    val minClubOvr: Int,
    val opponentBaseOvr: Int,
    val badgeText: String
)

data class LeagueClub(
    val name: String,
    val ovr: Int,
    val basePoints: Int,
    val baseGd: Int
)

data class RealLeagueDef(
    val id: String,
    val titleAr: String,
    val subtitleEn: String,
    val badgeCode: String,
    val clubs: List<LeagueClub>
)

data class RivalsDivisionDef(
    val divisionLevel: Int, // 1..10 (1 = Div 10, 10 = Elite Division)
    val titleAr: String,
    val targetPoints: Int,
    val weeklyCoinsReward: Long,
    val weeklyGemsReward: Long,
    val opponentOvr: Int
)

data class FutChampionsRankDef(
    val minWins: Int,
    val rankTitleAr: String,
    val coinsReward: Long,
    val gemsReward: Long
)

enum class CrestPattern { CROWN, STRIPES_VERT, STRIPES_DIAG, HALVES, CHEVRON, EAGLE, STAR }

data class ClubCrestStyle(
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val monogram: String,
    val pattern: CrestPattern,
    val leagueLabel: String
)

data class CareerDilemma(
    val id: String,
    val categoryAr: String,
    val promptAr: String,
    val maverickOptionAr: String,
    val virtuosoOptionAr: String,
    val heartbeatOptionAr: String
)

object FootballCatalog {

    data class LeagueDisplayInfo(
        val titleAr: String,
        val badgeCode: String
    )

    private val leagueDisplayMap: Map<String, LeagueDisplayInfo> = mapOf(
        "Premier League" to LeagueDisplayInfo("الدوري الإنجليزي الممتاز", "EPL"),
        "LALIGA EA SPORTS" to LeagueDisplayInfo("الدوري الإسباني", "LALIGA"),
        "Bundesliga" to LeagueDisplayInfo("الدوري الألماني", "BUN"),
        "Serie A Enilive" to LeagueDisplayInfo("الدوري الإيطالي", "SERIE A"),
        "Ligue 1 McDonald's" to LeagueDisplayInfo("الدوري الفرنسي", "LIGUE 1"),
        "ROSHN Saudi League" to LeagueDisplayInfo("دوري روشن السعودي", "ROSHN"),
        "MLS" to LeagueDisplayInfo("الدوري الأمريكي", "MLS"),
        "Eredivisie" to LeagueDisplayInfo("الدوري الهولندي", "ERE"),
        "Liga Portugal" to LeagueDisplayInfo("الدوري البرتغالي", "PORT"),
        "Trendyol Süper Lig" to LeagueDisplayInfo("الدوري التركي الممتاز", "TUR"),
        "EFL Championship" to LeagueDisplayInfo("دوري البطولة الإنجليزية", "CHMP"),
        "EFL League One" to LeagueDisplayInfo("الدرجة الأولى الإنجليزية", "LG1"),
        "EFL League Two" to LeagueDisplayInfo("الدرجة الثانية الإنجليزية", "LG2"),
        "LALIGA HYPERMOTION" to LeagueDisplayInfo("الدرجة الثانية الإسبانية", "LALIGA 2"),
        "Bundesliga 2" to LeagueDisplayInfo("البوندسليجا 2", "BUN 2"),
        "3. Liga" to LeagueDisplayInfo("الدوري الألماني الدرجة 3", "3.LIGA"),
        "Serie BKT" to LeagueDisplayInfo("الدوري الإيطالي الدرجة 2", "SERIE B"),
        "Ligue 2 BKT" to LeagueDisplayInfo("الدوري الفرنسي الدرجة 2", "LIGUE 2"),
        "CONMEBOL Libertadores" to LeagueDisplayInfo("كوبا ليبرتادوريس", "LIB"),
        "CONMEBOL Sudamericana" to LeagueDisplayInfo("كوبا سودأمريكانا", "SUD"),
        "LPF" to LeagueDisplayInfo("الدوري الأرجنتيني الممتاز", "ARG"),
        "Liga BBVA MX" to LeagueDisplayInfo("الدوري المكسيكي", "MX"),
        "1A Pro League" to LeagueDisplayInfo("الدوري البلجيكي الممتاز", "BEL"),
        "Scottish Premiership" to LeagueDisplayInfo("الدوري الإسكتلندي", "SCO"),
        "Ö. Bundesliga" to LeagueDisplayInfo("الدوري النمساوي", "AUT"),
        "Brack Super League" to LeagueDisplayInfo("الدوري السويسري", "SUI"),
        "SUPERLIGA" to LeagueDisplayInfo("الدوري الدنماركي", "DEN"),
        "Ekstraklasa" to LeagueDisplayInfo("الدوري البولندي", "POL"),
        "K League 1" to LeagueDisplayInfo("الدوري الكوري الجنوبي", "K1"),
        "CSL" to LeagueDisplayInfo("الدوري الصيني", "CSL"),
        "Allsvenskan" to LeagueDisplayInfo("الدوري السويدي", "SWE"),
        "Eliteserien" to LeagueDisplayInfo("الدوري النرويجي", "NOR"),
        "Hellas Liga" to LeagueDisplayInfo("الدوري اليوناني", "GRE"),
        "United Emirates League" to LeagueDisplayInfo("دوري أدنوك الإماراتي", "UAE"),
        "Barclays WSL" to LeagueDisplayInfo("الدوري الإنجليزي للسيدات", "WSL"),
        "Liga F Moeve" to LeagueDisplayInfo("الدوري الإسباني للسيدات", "LIGA F"),
        "GPFBL" to LeagueDisplayInfo("الدوري الألماني للسيدات", "GPFBL"),
        "Arkema PL" to LeagueDisplayInfo("الدوري الفرنسي للسيدات", "ARK"),
        "NWSL" to LeagueDisplayInfo("الدوري الأمريكي للسيدات", "NWSL"),
        "Calcio A Femminile" to LeagueDisplayInfo("الدوري الإيطالي للسيدات", "ITAW"),
        "Isuzu UTE A League" to LeagueDisplayInfo("الدوري الأسترالي", "AUS"),
        "ISL" to LeagueDisplayInfo("الدوري الهندي", "ISL"),
        "SSE Airtricity Men's Premier Division" to LeagueDisplayInfo("الدوري الأيرلندي", "IRL"),
        "Česká Liga" to LeagueDisplayInfo("الدوري التشيكي", "CZE"),
        "Ukrayina Liha" to LeagueDisplayInfo("الدوري الأوكراني", "UKR"),
        "Liga Hrvatska" to LeagueDisplayInfo("الدوري الكرواتي", "CRO"),
        "Liga Cyprus" to LeagueDisplayInfo("الدوري القبرصي", "CYP"),
        "Liga Colombia" to LeagueDisplayInfo("الدوري الكولومبي", "COL"),
        "Liga do Brasil" to LeagueDisplayInfo("الدوري البرازيلي", "BRA")
    )

    fun leagueDisplayInfo(leagueEn: String): LeagueDisplayInfo {
        leagueDisplayMap[leagueEn]?.let { return it }
        val badge = leagueEn
            .split(" ", ".", "-")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(2) }
            .uppercase()
            .ifEmpty { "FC27" }
        return LeagueDisplayInfo(titleAr = leagueEn, badgeCode = badge)
    }

    private val arabicClubToEnglish: Map<String, String> = mapOf(
        "ريال مدريد" to "Real Madrid",
        "برشلونة" to "FC Barcelona",
        "أتلتيكو مدريد" to "Atlético de Madrid",
        "مانشستر سيتي" to "Manchester City",
        "ليفربول" to "Liverpool",
        "أرسنال" to "Arsenal",
        "تشيلسي" to "Chelsea",
        "مانشستر يونايتد" to "Man Utd",
        "توتنهام" to "Tottenham Hotspur",
        "نيوكاسل" to "Newcastle Utd",
        "بايرن ميونخ" to "FC Bayern München",
        "باير ليفركوزن" to "Bayer 04 Leverkusen",
        "بوروسيا دورتموند" to "Borussia Dortmund",
        "باريس سان جيرمان" to "Paris SG",
        "إنتر ميلان" to "Lombardia FC",
        "ميلان" to "Milano FC",
        "يوفنتوس" to "Juventus",
        "نابولي" to "SSC Napoli",
        "الهلال" to "Al Hilal",
        "النصر" to "Al Nassr",
        "الاتحاد" to "Al Ittihad",
        "الأهلي السعودي" to "Al Ahli",
        "أياكس" to "Ajax",
        "نانت" to "FC Nantes",
        "نيس" to "OGC Nice",
        "ليستر سيتي" to "Leicester City"
    )

    fun clubEnglishAlias(clubName: String): String? {
        val clean = clubName.trim()
        return arabicClubToEnglish[clean]
            ?: arabicClubToEnglish.entries.firstOrNull { (ar, _) -> clean.contains(ar) }?.value
    }

    val licensedClubs: List<String> = listOf(
        "ريال مدريد",
        "برشلونة",
        "مانشستر سيتي",
        "ليفربول",
        "أرسنال",
        "بايرن ميونخ",
        "باريس سان جيرمان",
        "إنتر ميلان",
        "ميلان",
        "يوفنتوس",
        "تشيلسي",
        "مانشستر يونايتد",
        "بوروسيا دورتموند",
        "باير ليفركوزن",
        "أتلتيكو مدريد",
        "الأهلي المصري",
        "الزمالك",
        "الهلال",
        "النصر"
    )

    val clubCrestStyles: Map<String, ClubCrestStyle> = mapOf(
        "ريال مدريد" to ClubCrestStyle(0xFFFFFFFF, 0xFF0F2B5B, 0xFFF5B700, "RMCF", CrestPattern.CROWN, "LALIGA EA SPORTS"),
        "برشلونة" to ClubCrestStyle(0xFFA50044, 0xFF004D98, 0xFFEDBB00, "FCB", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "أتلتيكو مدريد" to ClubCrestStyle(0xFFCB3524, 0xFFFFFFFF, 0xFF1D2C59, "ATM", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "مانشستر سيتي" to ClubCrestStyle(0xFF6CABDD, 0xFF1C2C5B, 0xFFFFC659, "MCFC", CrestPattern.EAGLE, "Premier League"),
        "ليفربول" to ClubCrestStyle(0xFFC8102E, 0xFF00B2A9, 0xFFF6EB61, "LFC", CrestPattern.EAGLE, "Premier League"),
        "أرسنال" to ClubCrestStyle(0xFFEF0107, 0xFFFFFFFF, 0xFF9C824A, "AFC", CrestPattern.CHEVRON, "Premier League"),
        "تشيلسي" to ClubCrestStyle(0xFF034694, 0xFFDBA111, 0xFFFFFFFF, "CFC", CrestPattern.CROWN, "Premier League"),
        "مانشستر يونايتد" to ClubCrestStyle(0xFFDA291C, 0xFFFBE122, 0xFF1A1A1A, "MUFC", CrestPattern.CROWN, "Premier League"),
        "توتنهام" to ClubCrestStyle(0xFFFFFFFF, 0xFF132257, 0xFF9FB4D6, "THFC", CrestPattern.HALVES, "Premier League"),
        "نيوكاسل" to ClubCrestStyle(0xFF181818, 0xFFFFFFFF, 0xFF00B6F0, "NUFC", CrestPattern.STRIPES_VERT, "Premier League"),
        "بايرن ميونخ" to ClubCrestStyle(0xFFDC052D, 0xFF0066B2, 0xFFFFFFFF, "FCB", CrestPattern.STRIPES_DIAG, "Bundesliga"),
        "باير ليفركوزن" to ClubCrestStyle(0xFFE32221, 0xFF111111, 0xFFF2C94C, "B04", CrestPattern.STRIPES_DIAG, "Bundesliga"),
        "بوروسيا دورتموند" to ClubCrestStyle(0xFFFDE100, 0xFF111111, 0xFFFFFFFF, "BVB", CrestPattern.HALVES, "Bundesliga"),
        "باريس سان جيرمان" to ClubCrestStyle(0xFF004170, 0xFFDA291C, 0xFFFFFFFF, "PSG", CrestPattern.CHEVRON, "Ligue 1 McDonald's"),
        "إنتر ميلان" to ClubCrestStyle(0xFF010E80, 0xFF111111, 0xFFF5B700, "IM", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "ميلان" to ClubCrestStyle(0xFFFB090B, 0xFF111111, 0xFFF5B700, "ACM", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "يوفنتوس" to ClubCrestStyle(0xFF111111, 0xFFFFFFFF, 0xFFF5B700, "J", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "نابولي" to ClubCrestStyle(0xFF0082CA, 0xFF003C82, 0xFFFFFFFF, "N", CrestPattern.STAR, "Serie A Enilive"),
        "الأهلي" to ClubCrestStyle(0xFFCE1126, 0xFF1A1A1A, 0xFFF5B700, "ASC", CrestPattern.EAGLE, "CAF • دوري أبطال أفريقيا"),
        "الأهلي المصري" to ClubCrestStyle(0xFFCE1126, 0xFF1A1A1A, 0xFFF5B700, "ASC", CrestPattern.EAGLE, "CAF • دوري أبطال أفريقيا"),
        "الزمالك" to ClubCrestStyle(0xFFFFFFFF, 0xFFD71920, 0xFF111111, "ZSC", CrestPattern.STRIPES_DIAG, "الدوري المصري"),
        "الهلال" to ClubCrestStyle(0xFF0057B8, 0xFF002E6D, 0xFFFFFFFF, "HFC", CrestPattern.STAR, "ROSHN Saudi League"),
        "النصر" to ClubCrestStyle(0xFFFDD000, 0xFF00338D, 0xFFFFFFFF, "NFC", CrestPattern.CROWN, "ROSHN Saudi League"),
        "أياكس" to ClubCrestStyle(0xFFD2122E, 0xFFFFFFFF, 0xFF111111, "AJAX", CrestPattern.STRIPES_VERT, "Eredivisie"),
        "نانت" to ClubCrestStyle(0xFFFDD000, 0xFF00843D, 0xFFFFFFFF, "FCN", CrestPattern.STAR, "Ligue 1 McDonald's"),
        "نيس" to ClubCrestStyle(0xFFCC0000, 0xFF111111, 0xFFF5B700, "OGCN", CrestPattern.EAGLE, "Ligue 1 McDonald's"),
        "ليستر سيتي" to ClubCrestStyle(0xFF003090, 0xFFFDBE11, 0xFFFFFFFF, "LCFC", CrestPattern.CROWN, "EFL Championship"),
        "أساطير الفيفا" to ClubCrestStyle(0xFF1F1808, 0xFFF5B700, 0xFFFFFFFF, "ICON", CrestPattern.CROWN, "FIFA Icons"),
        // FC 27 English Club Name Mappings
        "Real Madrid" to ClubCrestStyle(0xFFFFFFFF, 0xFF0F2B5B, 0xFFF5B700, "RMCF", CrestPattern.CROWN, "LALIGA EA SPORTS"),
        "FC Barcelona" to ClubCrestStyle(0xFFA50044, 0xFF004D98, 0xFFEDBB00, "FCB", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "Atlético de Madrid" to ClubCrestStyle(0xFFCB3524, 0xFFFFFFFF, 0xFF1D2C59, "ATM", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "Athletic Club" to ClubCrestStyle(0xFFEE2523, 0xFFFFFFFF, 0xFF111111, "ATH", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "Villarreal CF" to ClubCrestStyle(0xFFFCE400, 0xFF005187, 0xFFFFFFFF, "VIL", CrestPattern.HALVES, "LALIGA EA SPORTS"),
        "Real Betis" to ClubCrestStyle(0xFF00954C, 0xFFFFFFFF, 0xFFF5B700, "RBB", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "Real Sociedad" to ClubCrestStyle(0xFF0067B1, 0xFFFFFFFF, 0xFFF5B700, "RSO", CrestPattern.STRIPES_VERT, "LALIGA EA SPORTS"),
        "Sevilla FC" to ClubCrestStyle(0xFFFFFFFF, 0xFFD40E14, 0xFFF5B700, "SFC", CrestPattern.STRIPES_DIAG, "LALIGA EA SPORTS"),
        "Manchester City" to ClubCrestStyle(0xFF6CABDD, 0xFF1C2C5B, 0xFFFFC659, "MCFC", CrestPattern.EAGLE, "Premier League"),
        "Liverpool" to ClubCrestStyle(0xFFC8102E, 0xFF00B2A9, 0xFFF6EB61, "LFC", CrestPattern.EAGLE, "Premier League"),
        "Arsenal" to ClubCrestStyle(0xFFEF0107, 0xFFFFFFFF, 0xFF9C824A, "AFC", CrestPattern.CHEVRON, "Premier League"),
        "Chelsea" to ClubCrestStyle(0xFF034694, 0xFFDBA111, 0xFFFFFFFF, "CFC", CrestPattern.CROWN, "Premier League"),
        "Man Utd" to ClubCrestStyle(0xFFDA291C, 0xFFFBE122, 0xFF1A1A1A, "MUFC", CrestPattern.CROWN, "Premier League"),
        "Manchester Utd" to ClubCrestStyle(0xFFDA291C, 0xFFFBE122, 0xFF1A1A1A, "MUFC", CrestPattern.CROWN, "Premier League"),
        "Tottenham Hotspur" to ClubCrestStyle(0xFFFFFFFF, 0xFF132257, 0xFF9FB4D6, "THFC", CrestPattern.HALVES, "Premier League"),
        "Spurs" to ClubCrestStyle(0xFFFFFFFF, 0xFF132257, 0xFF9FB4D6, "THFC", CrestPattern.HALVES, "Premier League"),
        "Newcastle Utd" to ClubCrestStyle(0xFF181818, 0xFFFFFFFF, 0xFF00B6F0, "NUFC", CrestPattern.STRIPES_VERT, "Premier League"),
        "Aston Villa" to ClubCrestStyle(0xFF670E36, 0xFF95BFE5, 0xFFFEE505, "AVFC", CrestPattern.HALVES, "Premier League"),
        "FC Bayern München" to ClubCrestStyle(0xFFDC052D, 0xFF0066B2, 0xFFFFFFFF, "FCB", CrestPattern.STRIPES_DIAG, "Bundesliga"),
        "Bayer 04 Leverkusen" to ClubCrestStyle(0xFFE32221, 0xFF111111, 0xFFF2C94C, "B04", CrestPattern.STRIPES_DIAG, "Bundesliga"),
        "Borussia Dortmund" to ClubCrestStyle(0xFFFDE100, 0xFF111111, 0xFFFFFFFF, "BVB", CrestPattern.HALVES, "Bundesliga"),
        "RB Leipzig" to ClubCrestStyle(0xFFDD0741, 0xFFFFFFFF, 0xFF001F47, "RBL", CrestPattern.CHEVRON, "Bundesliga"),
        "Eintracht Frankfurt" to ClubCrestStyle(0xFFE1000F, 0xFF111111, 0xFFFFFFFF, "SGE", CrestPattern.EAGLE, "Bundesliga"),
        "Paris SG" to ClubCrestStyle(0xFF004170, 0xFFDA291C, 0xFFFFFFFF, "PSG", CrestPattern.CHEVRON, "Ligue 1 McDonald's"),
        "OM" to ClubCrestStyle(0xFFFFFFFF, 0xFF009DDC, 0xFFF5B700, "OM", CrestPattern.STAR, "Ligue 1 McDonald's"),
        "OL" to ClubCrestStyle(0xFFFFFFFF, 0xFF1D418A, 0xFFDA291C, "OL", CrestPattern.CHEVRON, "Ligue 1 McDonald's"),
        "AS Monaco" to ClubCrestStyle(0xFFE51B22, 0xFFFFFFFF, 0xFFF5B700, "ASM", CrestPattern.STRIPES_DIAG, "Ligue 1 McDonald's"),
        "Lombardia FC" to ClubCrestStyle(0xFF010E80, 0xFF111111, 0xFFF5B700, "IM", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "Milano FC" to ClubCrestStyle(0xFFFB090B, 0xFF111111, 0xFFF5B700, "ACM", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "Juventus" to ClubCrestStyle(0xFF111111, 0xFFFFFFFF, 0xFFF5B700, "J", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "SSC Napoli" to ClubCrestStyle(0xFF0082CA, 0xFF003C82, 0xFFFFFFFF, "N", CrestPattern.STAR, "Serie A Enilive"),
        "Roma FC" to ClubCrestStyle(0xFF8E1F2F, 0xFFF0BC42, 0xFFFFFFFF, "ASR", CrestPattern.HALVES, "Serie A Enilive"),
        "AS Roma" to ClubCrestStyle(0xFF8E1F2F, 0xFFF0BC42, 0xFFFFFFFF, "ASR", CrestPattern.HALVES, "Serie A Enilive"),
        "Atalanta" to ClubCrestStyle(0xFF1E71B8, 0xFF111111, 0xFFFFFFFF, "ATA", CrestPattern.STRIPES_VERT, "Serie A Enilive"),
        "Al Hilal" to ClubCrestStyle(0xFF0057B8, 0xFF002E6D, 0xFFFFFFFF, "HFC", CrestPattern.STAR, "ROSHN Saudi League"),
        "Al Nassr" to ClubCrestStyle(0xFFFDD000, 0xFF00338D, 0xFFFFFFFF, "NFC", CrestPattern.CROWN, "ROSHN Saudi League"),
        "Al Ittihad" to ClubCrestStyle(0xFFFDD000, 0xFF111111, 0xFFFFFFFF, "ITT", CrestPattern.STRIPES_VERT, "ROSHN Saudi League"),
        "Al Ahli" to ClubCrestStyle(0xFF006A38, 0xFFFFFFFF, 0xFFF5B700, "AHL", CrestPattern.EAGLE, "ROSHN Saudi League"),
        "Al Qadsiah" to ClubCrestStyle(0xFFE30613, 0xFFFFD100, 0xFFFFFFFF, "QAD", CrestPattern.HALVES, "ROSHN Saudi League"),
        "Inter Miami CF" to ClubCrestStyle(0xFFF7B5CD, 0xFF111111, 0xFFFFFFFF, "IMCF", CrestPattern.EAGLE, "MLS"),
        "LAFC" to ClubCrestStyle(0xFF111111, 0xFFC39E6D, 0xFFFFFFFF, "LAFC", CrestPattern.CROWN, "MLS"),
        "Ajax" to ClubCrestStyle(0xFFD2122E, 0xFFFFFFFF, 0xFF111111, "AJAX", CrestPattern.STRIPES_VERT, "Eredivisie"),
        "PSV" to ClubCrestStyle(0xFFED1C24, 0xFFFFFFFF, 0xFF111111, "PSV", CrestPattern.STRIPES_VERT, "Eredivisie"),
        "Feyenoord" to ClubCrestStyle(0xFFE4032E, 0xFFFFFFFF, 0xFF111111, "FEY", CrestPattern.HALVES, "Eredivisie"),
        "SL Benfica" to ClubCrestStyle(0xFFE83030, 0xFFFFFFFF, 0xFFF5B700, "SLB", CrestPattern.EAGLE, "Liga Portugal"),
        "FC Porto" to ClubCrestStyle(0xFF00428C, 0xFFFFFFFF, 0xFFF5B700, "FCP", CrestPattern.STRIPES_VERT, "Liga Portugal"),
        "Sporting CP" to ClubCrestStyle(0xFF008B45, 0xFFFFFFFF, 0xFFF5B700, "SCP", CrestPattern.CHEVRON, "Liga Portugal"),
        "Galatasaray" to ClubCrestStyle(0xFFA90432, 0xFFFDB912, 0xFFFFFFFF, "GS", CrestPattern.HALVES, "Trendyol Süper Lig"),
        "Fenerbahçe" to ClubCrestStyle(0xFFFFED00, 0xFF002D72, 0xFFFFFFFF, "FB", CrestPattern.STRIPES_VERT, "Trendyol Süper Lig"),
        "Beşiktaş" to ClubCrestStyle(0xFF111111, 0xFFFFFFFF, 0xFFE30A17, "BJK", CrestPattern.STRIPES_VERT, "Trendyol Süper Lig"),
        "Trabzonspor" to ClubCrestStyle(0xFF7B112B, 0xFF38A5E0, 0xFFFFFFFF, "TS", CrestPattern.HALVES, "Trendyol Süper Lig"),
        "Chicago Fire FC" to ClubCrestStyle(0xFFFF0000, 0xFF14193D, 0xFFFFFFFF, "CFFC", CrestPattern.CHEVRON, "MLS"),
        "London City" to ClubCrestStyle(0xFF1B365D, 0xFF5BC2E7, 0xFFFFFFFF, "LC", CrestPattern.STAR, "Barclays WSL"),
        "River Plate" to ClubCrestStyle(0xFFFFFFFF, 0xFFD50032, 0xFF111111, "CARP", CrestPattern.STRIPES_DIAG, "LPF"),
        "Boca Juniors" to ClubCrestStyle(0xFF003884, 0xFFF3B229, 0xFFFFFFFF, "CABJ", CrestPattern.CHEVRON, "LPF"),
        "Flamengo" to ClubCrestStyle(0xFFC8102E, 0xFF111111, 0xFFFFFFFF, "CRF", CrestPattern.CHEVRON, "CONMEBOL Libertadores"),
        "Al Ain" to ClubCrestStyle(0xFF4B286D, 0xFFFFFFFF, 0xFFF5B700, "AIN", CrestPattern.CROWN, "United Emirates League"),
        // National Teams (World Cup)
        "منتخب مصر" to ClubCrestStyle(0xFFCE1126, 0xFF111111, 0xFFC09300, "EGY", CrestPattern.EAGLE, "FIFA World Cup"),
        "منتخب المغرب" to ClubCrestStyle(0xFFC1272D, 0xFF006233, 0xFFF5B700, "MAR", CrestPattern.STAR, "FIFA World Cup"),
        "منتخب السعودية" to ClubCrestStyle(0xFF006C35, 0xFFFFFFFF, 0xFFF5B700, "KSA", CrestPattern.CROWN, "FIFA World Cup"),
        "منتخب البرازيل" to ClubCrestStyle(0xFFFFDF00, 0xFF009C3B, 0xFF002776, "BRA", CrestPattern.STAR, "FIFA World Cup"),
        "منتخب الأرجنتين" to ClubCrestStyle(0xFF75AADB, 0xFFFFFFFF, 0xFFF6B40E, "ARG", CrestPattern.STRIPES_VERT, "FIFA World Cup"),
        "منتخب فرنسا" to ClubCrestStyle(0xFF002395, 0xFFED2939, 0xFFFFFFFF, "FRA", CrestPattern.EAGLE, "FIFA World Cup"),
        "منتخب إسبانيا" to ClubCrestStyle(0xFFAA151B, 0xFFF1BF00, 0xFFFFFFFF, "ESP", CrestPattern.CROWN, "FIFA World Cup"),
        "منتخب إنجلترا" to ClubCrestStyle(0xFFFFFFFF, 0xFFCF081F, 0xFF00247D, "ENG", CrestPattern.CROWN, "FIFA World Cup"),
        "منتخب ألمانيا" to ClubCrestStyle(0xFFFFFFFF, 0xFF111111, 0xFFFFCE00, "GER", CrestPattern.EAGLE, "FIFA World Cup"),
        "منتخب البرتغال" to ClubCrestStyle(0xFFDA291C, 0xFF046A38, 0xFFFFE900, "POR", CrestPattern.CROWN, "FIFA World Cup")
    )

    private val dynamicCrestPalettes: List<Pair<Long, Long>> = listOf(
        0xFF00B4D8L to 0xFF03045EL,
        0xFFE63946L to 0xFF1D3557L,
        0xFFF4A261L to 0xFF264653L,
        0xFF2A9D8FL to 0xFF1B263BL,
        0xFFFFBE0BL to 0xFF3A0CA3L,
        0xFFFB5607L to 0xFF2B2D42L,
        0xFF8338ECL to 0xFF14213DL,
        0xFF06D6A0L to 0xFF073B4CL,
        0xFFEF476FL to 0xFF112A46L,
        0xFF4CC9F0L to 0xFF240046L,
        0xFF90BE6DL to 0xFF22333BL,
        0xFFF9C74FL to 0xFF3D0C11L
    )

    fun crestForClub(clubName: String): ClubCrestStyle {
        val exact = clubCrestStyles[clubName]
        if (exact != null) return exact
        val partial = clubCrestStyles.entries.firstOrNull { (k, _) ->
            clubName.equals(k, ignoreCase = true) ||
                (k.length >= 4 && clubName.contains(k, ignoreCase = true))
        }?.value
        if (partial != null) return partial

        val words = clubName.split(" ", "-").filter { it.isNotBlank() && it.length > 1 }
        val initials = when {
            words.size >= 2 -> words.take(2).joinToString("") { it.take(1) }.uppercase()
            clubName.length >= 3 -> clubName.take(3).uppercase()
            else -> clubName.uppercase().ifEmpty { "FC" }
        }
        val hash = kotlin.math.abs(clubName.hashCode())
        val (primary, secondary) = dynamicCrestPalettes[hash % dynamicCrestPalettes.size]
        val pattern = CrestPattern.entries[hash % CrestPattern.entries.size]
        val leagueLabel = Fc27Database.clubInfo(clubName)?.league ?: "EA FC 27"
        return ClubCrestStyle(primary, secondary, 0xFFF5B700, initials, pattern, leagueLabel)
    }

    val playerPool: List<PlayerTemplate> = listOf(
        // Retired Legends & FIFA Icons (اللاعبون المعتزلون والأساطير بتواريخهم الحقيقية)
        PlayerTemplate("بيليه", "ST", "البرازيل", "أساطير الفيفا", 37, 98, 98, 95, 96, 93, 96, 60, 79, PlayerRarity.ICON, 195_000_000L, 480_000L),
        PlayerTemplate("دييغو مارادونا", "CAM", "الأرجنتين", "أساطير الفيفا", 37, 97, 97, 92, 93, 92, 97, 40, 75, PlayerRarity.ICON, 185_000_000L, 460_000L),
        PlayerTemplate("الظاهرة رونالدو", "ST", "البرازيل", "أساطير الفيفا", 34, 95, 95, 95, 95, 81, 94, 42, 78, PlayerRarity.ICON, 165_000_000L, 400_000L),
        PlayerTemplate("زين الدين زيدان", "CAM", "فرنسا", "ريال مدريد", 34, 94, 94, 83, 89, 95, 94, 72, 84, PlayerRarity.ICON, 140_000_000L, 360_000L),
        PlayerTemplate("رونالدينيو", "LW", "البرازيل", "برشلونة", 35, 94, 94, 92, 86, 91, 96, 38, 79, PlayerRarity.ICON, 135_000_000L, 350_000L),
        PlayerTemplate("يوهان كرويف", "CAM", "هولندا", "برشلونة", 37, 94, 94, 91, 92, 91, 94, 42, 73, PlayerRarity.ICON, 145_000_000L, 370_000L),
        PlayerTemplate("باولو مالديني", "CB", "إيطاليا", "ميلان", 40, 93, 93, 85, 56, 78, 76, 95, 86, PlayerRarity.ICON, 110_000_000L, 280_000L),
        PlayerTemplate("تييري هنري", "ST", "فرنسا", "أرسنال", 37, 93, 93, 94, 91, 83, 90, 53, 80, PlayerRarity.ICON, 125_000_000L, 320_000L),
        PlayerTemplate("فرانز بيكنباور", "CB", "ألمانيا", "بايرن ميونخ", 38, 93, 93, 84, 75, 89, 85, 94, 85, PlayerRarity.ICON, 120_000_000L, 310_000L),
        PlayerTemplate("كاكا", "CAM", "البرازيل", "ميلان", 35, 91, 91, 91, 86, 88, 91, 44, 72, PlayerRarity.ICON, 98_000_000L, 260_000L),
        PlayerTemplate("أندريس إنييستا", "CM", "إسبانيا", "برشلونة", 40, 91, 91, 78, 76, 93, 94, 66, 65, PlayerRarity.ICON, 92_000_000L, 250_000L),
        PlayerTemplate("جيانلويجي بوفون", "GK", "إيطاليا", "يوفنتوس", 45, 91, 91, 88, 88, 74, 89, 50, 90, PlayerRarity.ICON, 78_000_000L, 240_000L),
        PlayerTemplate("روبرتو كارلوس", "LB", "البرازيل", "ريال مدريد", 39, 90, 90, 93, 86, 84, 82, 87, 86, PlayerRarity.ICON, 88_000_000L, 245_000L),
        PlayerTemplate("توني كروس", "CM", "ألمانيا", "ريال مدريد", 34, 90, 90, 62, 81, 93, 84, 74, 72, PlayerRarity.ICON, 85_000_000L, 270_000L),
        PlayerTemplate("زلاتان إبراهيموفيتش", "ST", "السويد", "ميلان", 41, 90, 90, 74, 92, 81, 86, 38, 89, PlayerRarity.ICON, 82_000_000L, 260_000L),
        PlayerTemplate("مسعود أوزيل", "CAM", "ألمانيا", "أرسنال", 34, 88, 88, 76, 77, 90, 88, 32, 58, PlayerRarity.HERO, 68_000_000L, 210_000L),

        // Active World Class Stars & FC 27 Icons (Real Clubs, Birthdates & Multi-Million Euro Valuations)
        PlayerTemplate("كريستيانو رونالدو", "ST", "البرتغال", "النصر", 41, 84, 84, 67, 88, 75, 78, 33, 75, PlayerRarity.HERO, 32_000_000L, 420_000L),
        PlayerTemplate("ليونيل ميسي", "CAM", "الأرجنتين", "Inter Miami CF", 39, 89, 89, 76, 87, 89, 90, 33, 63, PlayerRarity.TOTW, 48_000_000L, 400_000L),
        PlayerTemplate("كيليان مبابي", "ST", "فرنسا", "ريال مدريد", 27, 91, 94, 96, 90, 81, 93, 38, 77, PlayerRarity.TOTW, 180_000_000L, 420_000L),
        PlayerTemplate("فينيسيوس جونيور", "LW", "البرازيل", "ريال مدريد", 26, 89, 94, 95, 84, 82, 92, 32, 70, PlayerRarity.TOTW, 175_000_000L, 340_000L),
        PlayerTemplate("محمد صلاح", "RW", "مصر", "ليفربول", 34, 87, 87, 86, 86, 84, 87, 45, 75, PlayerRarity.TOTW, 65_000_000L, 350_000L),
        PlayerTemplate("جود بيلينجهام", "CAM", "إنجلترا", "ريال مدريد", 23, 90, 94, 82, 87, 86, 90, 78, 85, PlayerRarity.TOTW, 160_000_000L, 310_000L),
        PlayerTemplate("إيرلينغ هالاند", "ST", "النرويج", "مانشستر سيتي", 26, 91, 94, 89, 93, 68, 81, 45, 90, PlayerRarity.GOLD, 170_000_000L, 375_000L),
        PlayerTemplate("رودري", "CDM", "إسبانيا", "مانشستر سيتي", 30, 90, 91, 70, 82, 90, 84, 88, 86, PlayerRarity.GOLD, 120_000_000L, 290_000L),
        PlayerTemplate("لامين يامال", "RW", "إسبانيا", "برشلونة", 19, 90, 96, 89, 82, 86, 92, 28, 62, PlayerRarity.HERO, 155_000_000L, 180_000L),
        PlayerTemplate("بيدري", "CM", "إسبانيا", "برشلونة", 24, 90, 93, 79, 75, 90, 91, 74, 74, PlayerRarity.GOLD, 115_000_000L, 210_000L),
        PlayerTemplate("هاري كين", "ST", "إنجلترا", "بايرن ميونخ", 33, 90, 90, 70, 93, 84, 83, 49, 83, PlayerRarity.GOLD, 95_000_000L, 310_000L),
        PlayerTemplate("عثمان ديمبيلي", "ST", "فرنسا", "باريس سان جيرمان", 29, 90, 91, 93, 84, 85, 90, 38, 66, PlayerRarity.TOTW, 105_000_000L, 270_000L),
        PlayerTemplate("كيفين دي بروين", "CAM", "بلجيكا", "نابولي", 35, 85, 85, 59, 82, 89, 84, 66, 67, PlayerRarity.GOLD, 42_000_000L, 240_000L),
        PlayerTemplate("لوكا مودريتش", "CM", "كرواتيا", "ميلان", 41, 85, 85, 65, 75, 87, 86, 73, 59, PlayerRarity.GOLD, 18_000_000L, 190_000L),
        PlayerTemplate("كريم بنزيما", "ST", "فرنسا", "الهلال", 38, 82, 82, 69, 81, 81, 81, 37, 72, PlayerRarity.GOLD, 22_000_000L, 280_000L),
        PlayerTemplate("روبرت ليفاندوفسكي", "ST", "بولندا", "Chicago Fire FC", 38, 84, 84, 67, 85, 79, 80, 44, 80, PlayerRarity.GOLD, 24_000_000L, 210_000L),
        PlayerTemplate("عمر مرموش", "LW", "مصر", "مانشستر سيتي", 27, 82, 87, 88, 82, 77, 84, 41, 74, PlayerRarity.TOTW, 65_000_000L, 185_000L),
        PlayerTemplate("أشرف حكيمي", "RB", "المغرب", "باريس سان جيرمان", 28, 88, 89, 93, 75, 82, 84, 81, 79, PlayerRarity.GOLD, 72_000_000L, 210_000L),
        PlayerTemplate("ياسين بونو", "GK", "المغرب", "الهلال", 35, 82, 82, 82, 80, 74, 83, 46, 80, PlayerRarity.GOLD, 16_000_000L, 145_000L),
        PlayerTemplate("سالم الدوسري", "LW", "السعودية", "الهلال", 35, 80, 80, 84, 77, 78, 83, 45, 71, PlayerRarity.GOLD, 12_000_000L, 120_000L),
        PlayerTemplate("فيرجيل فان دايك", "CB", "هولندا", "ليفربول", 35, 88, 88, 77, 60, 74, 72, 89, 87, PlayerRarity.GOLD, 35_000_000L, 240_000L),
        PlayerTemplate("ويليام ساليبا", "CB", "فرنسا", "أرسنال", 25, 88, 91, 82, 46, 75, 75, 89, 85, PlayerRarity.GOLD, 85_000_000L, 200_000L),
        PlayerTemplate("بوكايو ساكا", "RW", "إنجلترا", "أرسنال", 25, 87, 91, 86, 84, 85, 89, 60, 74, PlayerRarity.GOLD, 130_000_000L, 230_000L),
        PlayerTemplate("فلوريان فيرتز", "CAM", "ألمانيا", "ليفربول", 23, 86, 92, 82, 80, 86, 89, 54, 67, PlayerRarity.HERO, 135_000_000L, 190_000L),
        PlayerTemplate("جمال موسيالا", "CAM", "ألمانيا", "بايرن ميونخ", 23, 87, 93, 85, 80, 83, 92, 62, 69, PlayerRarity.GOLD, 130_000_000L, 215_000L),
        PlayerTemplate("تيبو كورتوا", "GK", "بلجيكا", "ريال مدريد", 34, 90, 90, 86, 89, 76, 89, 52, 87, PlayerRarity.GOLD, 38_000_000L, 220_000L),
        PlayerTemplate("جيانلويجي دوناروما", "GK", "إيطاليا", "مانشستر سيتي", 27, 89, 91, 89, 85, 78, 89, 52, 86, PlayerRarity.GOLD, 68_000_000L, 230_000L),
        PlayerTemplate("أليسون بيكر", "GK", "البرازيل", "ليفربول", 34, 87, 87, 85, 84, 84, 86, 54, 84, PlayerRarity.GOLD, 30_000_000L, 210_000L),
        PlayerTemplate("ألفونسو ديفيز", "LB", "كندا", "بايرن ميونخ", 26, 84, 87, 94, 68, 78, 85, 78, 77, PlayerRarity.GOLD, 50_000_000L, 165_000L),
        PlayerTemplate("ثيو هيرنانديز", "LB", "فرنسا", "الهلال", 29, 85, 87, 92, 75, 78, 83, 80, 85, PlayerRarity.GOLD, 52_000_000L, 185_000L),
        PlayerTemplate("فيديريكو فالفيردي", "CM", "أوروغواي", "ريال مدريد", 28, 87, 90, 87, 83, 85, 84, 81, 84, PlayerRarity.GOLD, 125_000_000L, 240_000L),
        PlayerTemplate("ديكلان رايس", "CDM", "إنجلترا", "أرسنال", 27, 88, 90, 77, 74, 84, 82, 87, 86, PlayerRarity.GOLD, 115_000_000L, 220_000L),
        PlayerTemplate("كول بالمر", "CAM", "إنجلترا", "تشيلسي", 24, 85, 90, 80, 83, 85, 86, 51, 67, PlayerRarity.TOTW, 110_000_000L, 175_000L),
        PlayerTemplate("لاوتارو مارتينيز", "ST", "الأرجنتين", "إنتر ميلان", 29, 87, 89, 82, 87, 75, 85, 52, 83, PlayerRarity.GOLD, 105_000_000L, 215_000L),
        PlayerTemplate("جوشكو غفارديول", "LB", "كرواتيا", "مانشستر سيتي", 24, 85, 89, 81, 68, 78, 79, 86, 84, PlayerRarity.GOLD, 75_000_000L, 165_000L),
        PlayerTemplate("تيرينت ألكسندر أرنولد", "RB", "إنجلترا", "ريال مدريد", 28, 86, 88, 78, 72, 91, 81, 79, 74, PlayerRarity.GOLD, 72_000_000L, 195_000L),

        // Solid Gold & Rising Prospects
        PlayerTemplate("محمد عبد المنعم", "CB", "مصر", "نيس", 27, 78, 82, 74, 48, 69, 68, 80, 81, PlayerRarity.GOLD, 8_500_000L, 45_000L),
        PlayerTemplate("إمام عاشور", "CM", "مصر", "الأهلي المصري", 28, 77, 80, 78, 76, 77, 79, 69, 77, PlayerRarity.GOLD, 5_500_000L, 32_000L),
        PlayerTemplate("مصطفى محمد", "ST", "مصر", "نانت", 28, 78, 81, 79, 80, 66, 74, 40, 82, PlayerRarity.GOLD, 11_000_000L, 48_000L),
        PlayerTemplate("إبراهيم دياز", "CAM", "المغرب", "ريال مدريد", 27, 82, 85, 84, 77, 80, 87, 45, 62, PlayerRarity.GOLD, 35_000_000L, 110_000L),
        PlayerTemplate("سفيان أمرابط", "CDM", "المغرب", "مانشستر يونايتد", 30, 80, 81, 72, 64, 77, 76, 80, 84, PlayerRarity.GOLD, 20_000_000L, 85_000L),
        PlayerTemplate("كريم أدييمي", "LW", "ألمانيا", "بوروسيا دورتموند", 24, 80, 86, 96, 76, 71, 83, 39, 67, PlayerRarity.GOLD, 32_000_000L, 95_000L),
        PlayerTemplate("باو كوبارسي", "CB", "إسبانيا", "برشلونة", 19, 81, 90, 76, 42, 79, 74, 83, 76, PlayerRarity.GOLD, 45_000_000L, 65_000L),
        PlayerTemplate("كوبي ماينو", "CM", "إنجلترا", "مانشستر يونايتد", 21, 80, 89, 76, 70, 80, 84, 76, 75, PlayerRarity.GOLD, 42_000_000L, 75_000L),
        PlayerTemplate("إندريك", "ST", "البرازيل", "ريال مدريد", 20, 80, 91, 88, 82, 68, 83, 34, 78, PlayerRarity.GOLD, 48_000_000L, 80_000L),
        PlayerTemplate("غويليرمو فيكاريو", "GK", "إيطاليا", "توتنهام", 30, 84, 86, 84, 82, 76, 85, 50, 81, PlayerRarity.GOLD, 35_000_000L, 110_000L),

        // Silver & Bronze
        PlayerTemplate("أحمد نبيل كوكا", "CDM", "مصر", "الأهلي المصري", 25, 74, 81, 72, 62, 73, 74, 73, 74, PlayerRarity.SILVER, 2_400_000L, 18_000L),
        PlayerTemplate("وسام أبو علي", "ST", "فلسطين", "الأهلي المصري", 27, 76, 79, 80, 78, 67, 74, 38, 76, PlayerRarity.SILVER, 4_200_000L, 26_000L),
        PlayerTemplate("كريم كوناتي", "ST", "كوت ديفوار", "أرسنال", 22, 74, 85, 86, 75, 62, 76, 33, 71, PlayerRarity.SILVER, 14_000_000L, 25_000L),
        PlayerTemplate("جوريل هاتو", "LB", "هولندا", "أياكس", 20, 76, 88, 80, 56, 73, 75, 77, 75, PlayerRarity.SILVER, 28_000_000L, 35_000L),
        PlayerTemplate("سافيو", "RW", "البرازيل", "مانشستر سيتي", 22, 82, 89, 89, 74, 78, 87, 36, 63, PlayerRarity.GOLD, 50_000_000L, 115_000L),
        PlayerTemplate("لويس هول", "LB", "إنجلترا", "نيوكاسل", 22, 75, 85, 79, 64, 75, 77, 73, 72, PlayerRarity.SILVER, 18_000_000L, 38_000L),
        PlayerTemplate("أحمد سيد زيزو", "RW", "مصر", "الزمالك", 30, 77, 78, 82, 77, 78, 80, 44, 71, PlayerRarity.GOLD, 5_000_000L, 30_000L),
        PlayerTemplate("بلال الخنوس", "CAM", "المغرب", "ليستر سيتي", 22, 76, 86, 77, 68, 78, 81, 52, 64, PlayerRarity.SILVER, 24_000_000L, 45_000L)
    )

    val bioMap: Map<String, PlayerBio> = mapOf(
        // Retired Legends
        "بيليه" to PlayerBio("1940/10/23", 1977),
        "دييغو مارادونا" to PlayerBio("1960/10/30", 1997),
        "الظاهرة رونالدو" to PlayerBio("1976/09/18", 2011),
        "زين الدين زيدان" to PlayerBio("1972/06/23", 2006),
        "رونالدينيو" to PlayerBio("1980/03/21", 2015),
        "يوهان كرويف" to PlayerBio("1947/04/25", 1984),
        "باولو مالديني" to PlayerBio("1968/06/26", 2009),
        "تييري هنري" to PlayerBio("1977/08/17", 2014),
        "فرانز بيكنباور" to PlayerBio("1945/09/11", 1983),
        "كاكا" to PlayerBio("1982/04/22", 2017),
        "أندريس إنييستا" to PlayerBio("1984/05/11", 2024),
        "جيانلويجي بوفون" to PlayerBio("1978/01/28", 2023),
        "روبرتو كارلوس" to PlayerBio("1973/04/10", 2012),
        "توني كروس" to PlayerBio("1990/01/04", 2024),
        "زلاتان إبراهيموفيتش" to PlayerBio("1981/10/03", 2023),
        "مسعود أوزيل" to PlayerBio("1988/10/15", 2023),
        // Active Stars (Exact FC 27 Birthdates)
        "كريستيانو رونالدو" to PlayerBio("1985/02/05"),
        "ليونيل ميسي" to PlayerBio("1987/06/24"),
        "هاري كين" to PlayerBio("1993/07/28"),
        "عثمان ديمبيلي" to PlayerBio("1997/05/15"),
        "كيفين دي بروين" to PlayerBio("1991/06/28"),
        "لوكا مودريتش" to PlayerBio("1985/09/09"),
        "كريم بنزيما" to PlayerBio("1987/12/19"),
        "روبرت ليفاندوفسكي" to PlayerBio("1988/08/21"),
        "جيانلويجي دوناروما" to PlayerBio("1999/02/25"),
        "ياسين بونو" to PlayerBio("1991/04/05"),
        "سالم الدوسري" to PlayerBio("1991/08/19"),
        "كيليان مبابي" to PlayerBio("1998/12/20"),
        "فينيسيوس جونيور" to PlayerBio("2000/07/12"),
        "محمد صلاح" to PlayerBio("1992/06/15"),
        "جود بيلينجهام" to PlayerBio("2003/06/29"),
        "إيرلينغ هالاند" to PlayerBio("2000/07/21"),
        "رودري" to PlayerBio("1996/06/22"),
        "لامين يامال" to PlayerBio("2007/07/13"),
        "بيدري" to PlayerBio("2002/11/25"),
        "عمر مرموش" to PlayerBio("1999/02/07"),
        "أشرف حكيمي" to PlayerBio("1998/11/04"),
        "فيرجيل فان دايك" to PlayerBio("1991/07/08"),
        "ويليام ساليبا" to PlayerBio("2001/03/24"),
        "بوكايو ساكا" to PlayerBio("2001/09/05"),
        "فلوريان فيرتز" to PlayerBio("2003/05/03"),
        "جمال موسيالا" to PlayerBio("2003/02/26"),
        "تيبو كورتوا" to PlayerBio("1992/05/11"),
        "أليسون بيكر" to PlayerBio("1992/10/02"),
        "ألفونسو ديفيز" to PlayerBio("2000/11/02"),
        "ثيو هيرنانديز" to PlayerBio("1997/10/06"),
        "فيديريكو فالفيردي" to PlayerBio("1998/07/22"),
        "ديكلان رايس" to PlayerBio("1999/01/14"),
        "كول بالمر" to PlayerBio("2002/05/06"),
        "لاوتارو مارتينيز" to PlayerBio("1997/08/22"),
        "جوشكو غفارديول" to PlayerBio("2002/01/23"),
        "تيرينت ألكسندر أرنولد" to PlayerBio("1998/10/07"),
        "محمد عبد المنعم" to PlayerBio("1999/02/01"),
        "إمام عاشور" to PlayerBio("1998/02/20"),
        "مصطفى محمد" to PlayerBio("1997/11/28"),
        "إبراهيم دياز" to PlayerBio("1999/08/03"),
        "سفيان أمرابط" to PlayerBio("1996/08/21"),
        "كريم أدييمي" to PlayerBio("2002/01/18"),
        "باو كوبارسي" to PlayerBio("2007/01/22"),
        "كوبي ماينو" to PlayerBio("2005/04/19"),
        "إندريك" to PlayerBio("2006/07/21"),
        "غويليرمو فيكاريو" to PlayerBio("1996/10/07"),
        "أحمد نبيل كوكا" to PlayerBio("2001/07/04"),
        "وسام أبو علي" to PlayerBio("1999/01/04"),
        "كريم كوناتي" to PlayerBio("2004/03/21"),
        "جوريل هاتو" to PlayerBio("2006/03/07"),
        "سافيو" to PlayerBio("2004/04/10"),
        "لويس هول" to PlayerBio("2004/09/08"),
        "أحمد سيد زيزو" to PlayerBio("1996/01/10"),
        "بلال الخنوس" to PlayerBio("2004/05/10")
    )

    fun getBio(name: String, age: Int = 24, currentSeasonYear: Int = 2026): PlayerBio {
        bioMap[name]?.let { return it }
        val birthYear = (currentSeasonYear - age).coerceIn(1940, 2012)
        val month = ((name.hashCode() and 0x7FFF) % 12) + 1
        val day = ((name.length * 7) % 27) + 1
        return PlayerBio(
            birthDateAr = String.format(java.util.Locale.US, "%04d/%02d/%02d", birthYear, month, day),
            retiredYear = null
        )
    }

    val retiredLegends: List<PlayerTemplate>
        get() = playerPool.filter { bioMap[it.name]?.retiredYear != null }

    val starterSquadTemplates: List<PlayerTemplate> = listOf(
        playerPool.first { it.name == "غويليرمو فيكاريو" },
        playerPool.first { it.name == "ألفونسو ديفيز" },
        playerPool.first { it.name == "محمد عبد المنعم" },
        playerPool.first { it.name == "باو كوبارسي" },
        playerPool.first { it.name == "أشرف حكيمي" },
        playerPool.first { it.name == "أحمد نبيل كوكا" },
        playerPool.first { it.name == "إمام عاشور" },
        playerPool.first { it.name == "إبراهيم دياز" },
        playerPool.first { it.name == "كريم أدييمي" },
        playerPool.first { it.name == "مصطفى محمد" },
        playerPool.first { it.name == "سافيو" },
        // 3 Bench players
        playerPool.first { it.name == "كوبي ماينو" },
        playerPool.first { it.name == "وسام أبو علي" },
        playerPool.first { it.name == "بلال الخنوس" }
    )

    val packs: List<PackDefinition> = listOf(
        PackDefinition(
            id = "starter_pack",
            titleAr = "باك البريميرليج والليجا (EA FC / DLS)",
            subtitleAr = "3 لاعبين • ضمان لاعب +76 بقيمة سوقية حقيقية",
            coinsCost = 5_000_000L,
            gemsCost = 150L,
            minOvr = 70,
            maxOvr = 84,
            guaranteedRarity = PlayerRarity.SILVER,
            cardCount = 3
        ),
        PackDefinition(
            id = "gold_rare_pack",
            titleAr = "باك دوري الأبطال الذهبي (UCL Gold)",
            subtitleAr = "3 لاعبين • ضمان نجم ذهبي +82",
            coinsCost = 22_000_000L,
            gemsCost = 400L,
            minOvr = 78,
            maxOvr = 90,
            guaranteedRarity = PlayerRarity.GOLD,
            cardCount = 3
        ),
        PackDefinition(
            id = "totw_event_pack",
            titleAr = "باك فريق الأسبوع الرسمي (FIFA TOTW)",
            subtitleAr = "4 لاعبين • نجوم +87 من الدوريات الخمس الكبرى",
            coinsCost = 48_000_000L,
            gemsCost = 750L,
            minOvr = 82,
            maxOvr = 93,
            guaranteedRarity = PlayerRarity.TOTW,
            cardCount = 4
        ),
        PackDefinition(
            id = "icon_legend_pack",
            titleAr = "باك الأساطير المعتزلين (FIFA Icons)",
            subtitleAr = "4 لاعبين • ضمان أسطورة معتزلة +89 (بيليه، مارادونا، زيدان...)",
            coinsCost = 95_000_000L,
            gemsCost = 1_400L,
            minOvr = 86,
            maxOvr = 99,
            guaranteedRarity = PlayerRarity.ICON,
            cardCount = 4
        )
    )

    val liveEvents: List<LiveEventDef> = listOf(
        LiveEventDef(
            key = "champions_road",
            titleAr = "دوري أبطال أوروبا (UEFA Champions League)",
            subtitleAr = "واجه أبطال أوروبا في 4 مراحل إقصائية لحصد الكأس ذات الأذنين",
            maxStages = 4,
            coinsReward = 90_000_000L,
            gemsReward = 500L,
            minClubOvr = 75,
            opponentBaseOvr = 82,
            badgeText = "UCL"
        ),
        LiveEventDef(
            key = "el_clasico_clash",
            titleAr = "كلاسيكو الدوري الإسباني (LaLiga EA Sports)",
            subtitleAr = "3 مواجهات ضد عمالقة إسبانيا: ريال مدريد وبرشلونة وأتلتيكو",
            maxStages = 3,
            coinsReward = 65_000_000L,
            gemsReward = 350L,
            minClubOvr = 78,
            opponentBaseOvr = 85,
            badgeText = "LALIGA"
        ),
        LiveEventDef(
            key = "totw_weekly",
            titleAr = "تحدي البريميرليج وفريق الأسبوع (Premier League TOTW)",
            subtitleAr = "3 مباريات أمام نخبة الدوري الإنجليزي الممتاز",
            maxStages = 3,
            coinsReward = 55_000_000L,
            gemsReward = 400L,
            minClubOvr = 74,
            opponentBaseOvr = 83,
            badgeText = "EPL"
        ),
        LiveEventDef(
            key = "arab_super_cup",
            titleAr = "دوري أبطال أفريقيا وكأس النخبة (CAF & Arab Super Cup)",
            subtitleAr = "تحدي الأهلي والزمالك والهلال والنصر في 3 مواجهات قارية",
            maxStages = 3,
            coinsReward = 45_000_000L,
            gemsReward = 300L,
            minClubOvr = 72,
            opponentBaseOvr = 78,
            badgeText = "CAF"
        ),
        LiveEventDef(
            key = "fifa_world_cup",
            titleAr = "كأس العالم للمنتخبات (FIFA World Cup)",
            subtitleAr = "قُد منتخبك في 5 أدوار من المجموعات حتى النهائي العالمي",
            maxStages = 5,
            coinsReward = 150_000_000L,
            gemsReward = 1_100L,
            minClubOvr = 74,
            opponentBaseOvr = 84,
            badgeText = "WORLD CUP"
        ),
        LiveEventDef(
            key = "fifa_draft",
            titleAr = "مود الدرافت / الجراند (FIFA Draft)",
            subtitleAr = "اختر نجمك القائد وتحدّ 4 خصوم للفوز بجائزة الجراند الكبرى",
            maxStages = 4,
            coinsReward = 120_000_000L,
            gemsReward = 800L,
            minClubOvr = 70,
            opponentBaseOvr = 83,
            badgeText = "DRAFT"
        )
    )

    val nationalTeams: List<LeagueClub> = listOf(
        LeagueClub("منتخب الأرجنتين", 90, 0, 0),
        LeagueClub("منتخب فرنسا", 90, 0, 0),
        LeagueClub("منتخب إسبانيا", 89, 0, 0),
        LeagueClub("منتخب البرازيل", 89, 0, 0),
        LeagueClub("منتخب إنجلترا", 88, 0, 0),
        LeagueClub("منتخب ألمانيا", 88, 0, 0),
        LeagueClub("منتخب البرتغال", 87, 0, 0),
        LeagueClub("منتخب المغرب", 84, 0, 0),
        LeagueClub("منتخب مصر", 82, 0, 0),
        LeagueClub("منتخب السعودية", 80, 0, 0)
    )

    val realLeagues: List<RealLeagueDef> = listOf(
        RealLeagueDef(
            id = "epl",
            titleAr = "الدوري الإنجليزي الممتاز",
            subtitleEn = "Premier League",
            badgeCode = "EPL",
            clubs = listOf(
                LeagueClub("مانشستر سيتي", 89, 24, 15),
                LeagueClub("ليفربول", 89, 22, 13),
                LeagueClub("أرسنال", 88, 20, 11),
                LeagueClub("تشيلسي", 86, 17, 7),
                LeagueClub("مانشستر يونايتد", 85, 14, 3),
                LeagueClub("نيوكاسل", 84, 13, 2),
                LeagueClub("توتنهام", 84, 12, 1)
            )
        ),
        RealLeagueDef(
            id = "laliga",
            titleAr = "الدوري الإسباني",
            subtitleEn = "LaLiga EA Sports",
            badgeCode = "LALIGA",
            clubs = listOf(
                LeagueClub("ريال مدريد", 91, 25, 17),
                LeagueClub("برشلونة", 89, 23, 14),
                LeagueClub("أتلتيكو مدريد", 87, 19, 9)
            )
        ),
        RealLeagueDef(
            id = "bundesliga_seriea",
            titleAr = "البوندسليجا والكالتشيو",
            subtitleEn = "Bundesliga & Serie A",
            badgeCode = "EUR",
            clubs = listOf(
                LeagueClub("بايرن ميونخ", 89, 23, 14),
                LeagueClub("إنتر ميلان", 88, 21, 12),
                LeagueClub("باير ليفركوزن", 87, 19, 10),
                LeagueClub("ميلان", 86, 17, 6),
                LeagueClub("يوفنتوس", 86, 16, 5),
                LeagueClub("بوروسيا دورتموند", 85, 14, 3),
                LeagueClub("نابولي", 85, 13, 2)
            )
        ),
        RealLeagueDef(
            id = "caf_arab",
            titleAr = "دوري أبطال أفريقيا والعرب",
            subtitleEn = "CAF Champions & Roshn League",
            badgeCode = "CAF",
            clubs = listOf(
                LeagueClub("الأهلي المصري", 82, 22, 13),
                LeagueClub("الهلال", 84, 21, 12),
                LeagueClub("النصر", 83, 18, 8),
                LeagueClub("الزمالك", 79, 16, 5)
            )
        )
    )

    val leagueStandingsTemplate: List<LeagueClub> = listOf(
        LeagueClub("ريال مدريد", 91, 24, 16),
        LeagueClub("مانشستر سيتي", 89, 22, 14),
        LeagueClub("ليفربول", 89, 21, 12),
        LeagueClub("برشلونة", 89, 20, 11),
        LeagueClub("أرسنال", 88, 18, 9),
        LeagueClub("بايرن ميونخ", 89, 17, 7),
        LeagueClub("باريس سان جيرمان", 88, 16, 6),
        LeagueClub("إنتر ميلان", 88, 15, 5),
        LeagueClub("الأهلي المصري", 82, 13, 2)
    )

    val rivalsDivisions: List<RivalsDivisionDef> = listOf(
        RivalsDivisionDef(1, "القسم 10 (Division 10)", 6, 12_000_000L, 120L, 76),
        RivalsDivisionDef(2, "القسم 9 (Division 9)", 6, 16_000_000L, 150L, 78),
        RivalsDivisionDef(3, "القسم 8 (Division 8)", 9, 20_000_000L, 180L, 80),
        RivalsDivisionDef(4, "القسم 7 (Division 7)", 9, 26_000_000L, 220L, 82),
        RivalsDivisionDef(5, "القسم 6 (Division 6)", 12, 32_000_000L, 280L, 83),
        RivalsDivisionDef(6, "القسم 5 (Division 5)", 12, 40_000_000L, 350L, 85),
        RivalsDivisionDef(7, "القسم 4 (Division 4)", 15, 50_000_000L, 420L, 87),
        RivalsDivisionDef(8, "القسم 3 (Division 3)", 15, 65_000_000L, 520L, 88),
        RivalsDivisionDef(9, "القسم 2 (Division 2)", 18, 80_000_000L, 650L, 90),
        RivalsDivisionDef(10, "قسم النخبة (Elite Division)", 18, 110_000_000L, 900L, 92)
    )

    val futChampionsRanks: List<FutChampionsRankDef> = listOf(
        FutChampionsRankDef(13, "المرتبة الأولى (Rank I - Top 200)", 140_000_000L, 1_200L),
        FutChampionsRankDef(10, "المرتبة الثانية (Rank II)", 100_000_000L, 850L),
        FutChampionsRankDef(7, "المرتبة الثالثة (Rank III)", 70_000_000L, 600L),
        FutChampionsRankDef(4, "المرتبة الرابعة (Rank IV)", 45_000_000L, 380L),
        FutChampionsRankDef(1, "المرتبة الخامسة (Rank V)", 25_000_000L, 200L)
    )

    val careerDilemmas: List<CareerDilemma> = listOf(
        CareerDilemma(
            id = "d1",
            categoryAr = "لحظة حاسمة في دوري الأبطال",
            promptAr = "الدقيقة 88 أمام بايرن ميونخ والنتيجة تعادل! الكرة معك على حدود منطقة الجزاء وزميلك متمركز وحده.",
            maverickOptionAr = "سدد كرة صاروخية مباشرة في الزاوية (جرأة فردية)",
            virtuosoOptionAr = "مرر تمريرة بينية متقنة لزميلك خلف المدافعين",
            heartbeatOptionAr = "احتفظ بالكرة واضغط مع الفريق لتنظيم هجمة جماعية"
        ),
        CareerDilemma(
            id = "d2",
            categoryAr = "المؤتمر الصحفي بعد الكلاسيكو",
            promptAr = "الصحفيون يسألونك عن سر تألقك الأخير وطموحك في الفوز بالكرة الذهبية (Ballon d'Or).",
            maverickOptionAr = "أصرح بثقة: أنا اللاعب الأفضل في الدوري وسأحقق اللقب",
            virtuosoOptionAr = "أتحدث عن قراءتي للملعب وتطوير تمريراتي الحاسمة",
            heartbeatOptionAr = "أهدي الفوز للجماهير وزملائي في غرفة الملابس"
        ),
        CareerDilemma(
            id = "d3",
            categoryAr = "حصة التدريب الإضافية",
            promptAr = "المدرب يمنحك ساعة تدريب إضافية قبل الديربي القادم.",
            maverickOptionAr = "تدريب المراوغات 1 ضد 1 والإنهاء داخل الصندوق",
            virtuosoOptionAr = "تدريب الضربات الحرة والتمريرات الطويلة الدقيقة",
            heartbeatOptionAr = "تدريب التحمل البدني والضغط العالي والافتكاك"
        ),
        CareerDilemma(
            id = "d4",
            categoryAr = "استثمار خارج الملعب",
            promptAr = "لديك عرض استثماري وعائد مالي من أدائك هذا الشهر.",
            maverickOptionAr = "توقيع عقد رعاية فاخرة وعلامة تجارية باسمك",
            virtuosoOptionAr = "بناء مركز تحليل أداء وتقنية كروية متطور",
            heartbeatOptionAr = "تمويل أكاديمية خيرية لاكتشاف المواهب الشابة"
        ),
        CareerDilemma(
            id = "d5",
            categoryAr = "توتر في غرفة الملابس",
            promptAr = "حدث نقاش حاد بين المهاجمين والمدافعين بعد استقبال هدف مبكر.",
            maverickOptionAr = "أعد الجميع أنني سأسجل هدفين لأقلب النتيجة بنفسي",
            virtuosoOptionAr = "أقترح تعديل الرسم التكتيكي والربط بين الخطوط",
            heartbeatOptionAr = "أجمع الفريق وأرفع الروح المعنوية كقائد حقيقي"
        )
    )

    val scoutRegions: List<Pair<String, String>> = listOf(
        "مصر وشمال أفريقيا" to "مصر",
        "البرازيل" to "البرازيل",
        "إسبانيا" to "إسبانيا",
        "فرنسا" to "فرنسا",
        "إنجلترا" to "إنجلترا",
        "ألمانيا" to "ألمانيا"
    )

    private val youthFirstNamesByRegion = mapOf(
        "مصر وشمال أفريقيا" to listOf("أحمد", "عمر", "ياسين", "زياد", "كريم", "حمزة", "مروان", "أنس"),
        "البرازيل" to listOf("كاو", "ماتيوس", "غابرييل", "لوكاس", "رافاييل", "إيغور"),
        "إسبانيا" to listOf("مارك", "باو", "أليكس", "سيرجي", "أوناي", "إيكر"),
        "فرنسا" to listOf("ليني", "تيو", "كيليان", "إنزو", "ريان", "مالو"),
        "إنجلترا" to listOf("جود", "إيثان", "ليو", "هاري", "ألفين", "كول"),
        "ألمانيا" to listOf("توم", "لويس", "يوليان", "فين", "ماكس", "نوح")
    )

    private val youthLastNamesByRegion = mapOf(
        "مصر وشمال أفريقيا" to listOf("السيد", "عادل", "حسام", "الشريف", "الشناوي", "فؤاد", "الجزيري", "بن ناصر"),
        "البرازيل" to listOf("سيلفا", "كوستا", "سانتوس", "أوليفيرا", "باربوزا", "مينديز"),
        "إسبانيا" to listOf("فيرنانديز", "غارسيا", "لوبيز", "نافارو", "كاسادو", "بويج"),
        "فرنسا" to listOf("ديوب", "مارتان", "دوغلاس", "كامارا", "سيسوكو", "لوكلير"),
        "إنجلترا" to listOf("رايت", "بالمر", "كولويل", "واتكينز", "غراي", "سويفت"),
        "ألمانيا" to listOf("مولر", "بيشوف", "فاغنر", "شتيلر", "هوفر", "كلوزه")
    )

    fun generateYouthProspect(userId: String, region: String): YouthProspect {
        val nation = scoutRegions.firstOrNull { it.first == region }?.second ?: "مصر"
        val first = youthFirstNamesByRegion[region]?.random() ?: "كريم"
        val last = youthLastNamesByRegion[region]?.random() ?: "السيد"
        val positions = listOf("GK", "LB", "CB", "RB", "CDM", "CM", "CAM", "LW", "RW", "ST")
        val pos = positions.random()
        val age = Random.nextInt(15, 19)
        val ovr = Random.nextInt(57, 70)
        val potMin = (ovr + Random.nextInt(14, 21)).coerceIn(74, 89)
        val potMax = (potMin + Random.nextInt(4, 10)).coerceIn(potMin, 96)
        val valueEur = (ovr * 35_000L) + (potMax * 25_000L)
        return YouthProspect(
            userId = userId,
            name = "$first $last",
            age = age,
            position = pos,
            nation = nation,
            scoutRegion = region,
            ovr = ovr,
            potMin = potMin,
            potMax = potMax,
            marketValueEur = valueEur,
            promoted = false
        )
    }

    fun rollPackPlayers(pack: PackDefinition): List<PlayerTemplate> {
        val eligible = playerPool.filter { it.ovr in pack.minOvr..pack.maxOvr }
            .ifEmpty { playerPool }
        val guaranteedPool = eligible.filter {
            when (pack.guaranteedRarity) {
                PlayerRarity.ICON -> it.rarity == PlayerRarity.ICON || it.ovr >= 90
                PlayerRarity.TOTW -> it.rarity == PlayerRarity.TOTW || it.rarity == PlayerRarity.HERO || it.ovr >= 86
                PlayerRarity.GOLD -> it.ovr >= 82
                PlayerRarity.SILVER -> it.ovr >= 75
                else -> true
            }
        }.ifEmpty { eligible }

        val result = mutableListOf<PlayerTemplate>()
        result.add(guaranteedPool.random())
        repeat((pack.cardCount - 1).coerceAtLeast(0)) {
            result.add(eligible.random())
        }
        return result.sortedByDescending { it.ovr }
    }

    fun initialManagerSquad(userId: String): List<ManagerPlayer> {
        val starterNames = listOf(
            "غويليرمو فيكاريو", "ألفونسو ديفيز", "محمد عبد المنعم", "باو كوبارسي",
            "أشرف حكيمي", "أحمد نبيل كوكا", "إمام عاشور", "إبراهيم دياز",
            "كريم أدييمي", "مصطفى محمد", "وسام أبو علي", "كوبي ماينو", "فيرجيل فان دايك"
        )
        return starterNames.mapNotNull { target ->
            playerPool.firstOrNull { it.name == target }?.let { t ->
                ManagerPlayer(
                    userId = userId,
                    name = t.name,
                    age = t.age,
                    position = t.position,
                    nation = t.nation,
                    ovr = t.ovr,
                    pot = t.pot,
                    marketValueEur = t.marketValueEur,
                    wageEur = t.wageEur,
                    youthGraduate = false
                )
            }
        }
    }
}
