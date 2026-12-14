package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class Fc27Player(
    val id: Int,
    val name: String,
    val ovr: Int,
    val position: String,
    val club: String,
    val league: String,
    val nationality: String,
    val birthdate: String,
    val pac: Int,
    val sho: Int,
    val pas: Int,
    val dri: Int,
    val def: Int,
    val phy: Int,
    val skillMoves: Int,
    val weakFoot: Int,
    val preferredFoot: String,
    val playstyles: List<String>
) {
    val eaHeadshotUrl: String
        get() = "https://ratings-images-prod.pulse.ea.com/FC27/components/players/p$id.webp"

    val normalizedPosition: String
        get() = when (position.uppercase()) {
            "GK" -> "GK"
            "LB", "LWB" -> "LB"
            "CB" -> "CB"
            "RB", "RWB" -> "RB"
            "CDM" -> "CDM"
            "CM" -> "CM"
            "CAM" -> "CAM"
            "LW", "LM" -> "LW"
            "RW", "RM" -> "RW"
            "ST", "CF" -> "ST"
            else -> "CM"
        }

    val age: Int
        get() = birthdate.take(4).toIntOrNull()?.let { (2026 - it).coerceIn(16, 44) } ?: 24

    val rarity: PlayerRarity
        get() = when {
            ovr >= 89 -> PlayerRarity.TOTW
            ovr >= 85 -> PlayerRarity.HERO
            ovr >= 76 -> PlayerRarity.GOLD
            ovr >= 68 -> PlayerRarity.SILVER
            else -> PlayerRarity.BRONZE
        }

    val marketValueEur: Long
        get() {
            val base = when {
                ovr >= 91 -> 175_000_000L
                ovr == 90 -> 145_000_000L
                ovr == 89 -> 118_000_000L
                ovr == 88 -> 94_000_000L
                ovr == 87 -> 76_000_000L
                ovr == 86 -> 62_000_000L
                ovr == 85 -> 48_000_000L
                ovr == 84 -> 36_000_000L
                ovr == 83 -> 28_000_000L
                ovr == 82 -> 22_000_000L
                ovr >= 80 -> 15_000_000L
                ovr >= 78 -> 9_500_000L
                ovr >= 75 -> 5_500_000L
                else -> 2_800_000L
            }
            val ageFactor = when {
                age <= 22 -> 1.15
                age >= 36 -> 0.42
                age >= 33 -> 0.62
                else -> 1.0
            }
            return ((base * ageFactor) / 500_000.0).roundToLong().coerceAtLeast(2L) * 500_000L
        }

    val wageEur: Long
        get() = ((marketValueEur / 480L) / 5_000L * 5_000L).coerceIn(15_000L, 450_000L)

    fun toPlayerTemplate(): PlayerTemplate {
        val safePot = (ovr + when {
            age <= 20 -> 7
            age <= 23 -> 4
            age <= 26 -> 2
            else -> 0
        }).coerceIn(ovr, 99)
        return PlayerTemplate(
            name = name.take(50).ifEmpty { "FC27 Star" },
            position = normalizedPosition,
            nation = nationality.take(40).ifEmpty { "دولي" },
            club = club.take(40).ifEmpty { "Free Agents" },
            age = age,
            ovr = ovr.coerceIn(40, 99),
            pot = safePot,
            pac = pac.coerceIn(1, 99),
            sho = sho.coerceIn(1, 99),
            pas = pas.coerceIn(1, 99),
            dri = dri.coerceIn(1, 99),
            def = def.coerceIn(1, 99),
            phy = phy.coerceIn(1, 99),
            rarity = rarity,
            marketValueEur = marketValueEur,
            wageEur = wageEur
        )
    }
}

data class Fc27ClubSummary(
    val name: String,
    val league: String,
    val ovr: Int,
    val topOvr: Int,
    val playerCount: Int,
    val topPlayers: List<Fc27Player>
)

data class Fc27LeagueSummary(
    val id: String,
    val name: String,
    val titleAr: String,
    val badgeCode: String,
    val clubs: List<Fc27ClubSummary>,
    val playerCount: Int,
    val topOvr: Int
)

object Fc27Database {
    private val _players = MutableStateFlow<List<Fc27Player>>(emptyList())
    val players: StateFlow<List<Fc27Player>> = _players.asStateFlow()

    private val _leagues = MutableStateFlow<List<Fc27LeagueSummary>>(emptyList())
    val leagues: StateFlow<List<Fc27LeagueSummary>> = _leagues.asStateFlow()

    private val _clubs = MutableStateFlow<List<Fc27ClubSummary>>(emptyList())
    val clubs: StateFlow<List<Fc27ClubSummary>> = _clubs.asStateFlow()

    @Volatile
    private var byIdMap: Map<Int, Fc27Player> = emptyMap()

    @Volatile
    private var byLowerNameMap: Map<String, Fc27Player> = emptyMap()

    @Volatile
    private var clubByLowerNameMap: Map<String, Fc27ClubSummary> = emptyMap()

    @Volatile
    private var initialized = false

    private val leaguePriorityOrder = listOf(
        "Premier League",
        "LALIGA EA SPORTS",
        "Bundesliga",
        "Serie A Enilive",
        "Ligue 1 McDonald's",
        "ROSHN Saudi League",
        "MLS",
        "Eredivisie",
        "Liga Portugal",
        "Trendyol Süper Lig",
        "EFL Championship",
        "CONMEBOL Libertadores",
        "CONMEBOL Sudamericana",
        "LPF",
        "Liga BBVA MX",
        "1A Pro League",
        "Scottish Premiership",
        "Barclays WSL",
        "Liga F Moeve",
        "GPFBL",
        "Arkema PL",
        "NWSL",
        "United Emirates League",
        "LALIGA HYPERMOTION",
        "Bundesliga 2",
        "Serie BKT",
        "Ligue 2 BKT",
        "Ö. Bundesliga",
        "Brack Super League",
        "SUPERLIGA",
        "Ekstraklasa",
        "K League 1",
        "CSL",
        "Allsvenskan",
        "Eliteserien",
        "Hellas Liga"
    )

    fun init(context: Context) {
        if (initialized && _players.value.isNotEmpty()) return
        val loaded = mutableListOf<Fc27Player>()
        runCatching {
            context.assets.open("fc27_players.tsv").use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.forEachLine { line ->
                        if (line.isBlank()) return@forEachLine
                        val cols = line.split('\t')
                        if (cols.size < 18) return@forEachLine
                        val id = cols[0].trim().toIntOrNull() ?: return@forEachLine
                        val name = cols[1].trim()
                        val ovr = cols[2].trim().toIntOrNull() ?: return@forEachLine
                        val pos = cols[3].trim()
                        val club = cols[4].trim()
                        val league = cols[5].trim()
                        val nation = cols[6].trim()
                        val birthdate = cols[7].trim()
                        val pac = cols[8].trim().toIntOrNull() ?: 70
                        val sho = cols[9].trim().toIntOrNull() ?: 70
                        val pas = cols[10].trim().toIntOrNull() ?: 70
                        val dri = cols[11].trim().toIntOrNull() ?: 70
                        val def = cols[12].trim().toIntOrNull() ?: 55
                        val phy = cols[13].trim().toIntOrNull() ?: 70
                        val skillMoves = cols[14].trim().toIntOrNull() ?: 3
                        val weakFoot = cols[15].trim().toIntOrNull() ?: 3
                        val preferredFoot = cols[16].trim().ifEmpty { "Right" }
                        val playstyles = cols[17].split(',')
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }

                        loaded.add(
                            Fc27Player(
                                id = id,
                                name = name,
                                ovr = ovr,
                                position = pos,
                                club = club,
                                league = league,
                                nationality = nation,
                                birthdate = birthdate,
                                pac = pac,
                                sho = sho,
                                pas = pas,
                                dri = dri,
                                def = def,
                                phy = phy,
                                skillMoves = skillMoves,
                                weakFoot = weakFoot,
                                preferredFoot = preferredFoot,
                                playstyles = playstyles
                            )
                        )
                    }
                }
            }
        }
        if (loaded.isNotEmpty()) {
            byIdMap = loaded.associateBy { it.id }

            // Preserve highest-OVR player if two players share the same name
            val lowerNames = HashMap<String, Fc27Player>(loaded.size)
            for (p in loaded) {
                lowerNames.putIfAbsent(p.name.lowercase(), p)
            }
            byLowerNameMap = lowerNames

            // Group players into Leagues and Clubs
            val groupedByLeague = loaded
                .filter { it.league.isNotBlank() && it.club.isNotBlank() }
                .groupBy { it.league }

            val allClubSummaries = mutableListOf<Fc27ClubSummary>()
            val clubLookup = HashMap<String, Fc27ClubSummary>(800)

            val builtLeagues = groupedByLeague.map { (leagueName, leaguePlayers) ->
                val leagueClubs = leaguePlayers
                    .groupBy { it.club }
                    .map { (clubName, clubPlayers) ->
                        val sorted = clubPlayers.sortedByDescending { it.ovr }
                        val starterSlice = sorted.take(11)
                        val avgOvr = if (starterSlice.isNotEmpty()) {
                            starterSlice.map { it.ovr }.average().roundToInt().coerceIn(55, 92)
                        } else {
                            70
                        }
                        val summary = Fc27ClubSummary(
                            name = clubName,
                            league = leagueName,
                            ovr = avgOvr,
                            topOvr = sorted.firstOrNull()?.ovr ?: avgOvr,
                            playerCount = sorted.size,
                            topPlayers = sorted.take(5)
                        )
                        allClubSummaries.add(summary)
                        // Keep highest-rated entry if same club name exists in Men & Women leagues
                        val key = clubName.lowercase()
                        val existing = clubLookup[key]
                        if (existing == null || summary.ovr > existing.ovr) {
                            clubLookup[key] = summary
                        }
                        summary
                    }
                    .sortedWith(
                        compareByDescending<Fc27ClubSummary> { it.ovr }
                            .thenByDescending { it.topOvr }
                            .thenBy { it.name }
                    )

                val display = FootballCatalog.leagueDisplayInfo(leagueName)
                Fc27LeagueSummary(
                    id = leagueName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_'),
                    name = leagueName,
                    titleAr = display.titleAr,
                    badgeCode = display.badgeCode,
                    clubs = leagueClubs,
                    playerCount = leaguePlayers.size,
                    topOvr = leagueClubs.maxOfOrNull { it.topOvr } ?: 75
                )
            }.sortedWith(
                compareBy<Fc27LeagueSummary> { lg ->
                    val idx = leaguePriorityOrder.indexOfFirst { it.equals(lg.name, ignoreCase = true) }
                    if (idx >= 0) idx else 1000
                }
                    .thenByDescending { it.topOvr }
                    .thenByDescending { it.clubs.size }
            )

            allClubSummaries.sortWith(
                compareByDescending<Fc27ClubSummary> { it.ovr }
                    .thenByDescending { it.topOvr }
                    .thenBy { it.name }
            )

            clubByLowerNameMap = clubLookup
            _clubs.value = allClubSummaries
            _leagues.value = builtLeagues
            _players.value = loaded
            initialized = true
        }
    }

    fun byId(id: Int): Fc27Player? = byIdMap[id]

    fun clubInfo(clubName: String): Fc27ClubSummary? {
        val clean = clubName.trim()
        if (clean.isEmpty()) return null
        val alias = FootballCatalog.clubEnglishAlias(clean)
        return clubByLowerNameMap[clean.lowercase()]
            ?: alias?.let { clubByLowerNameMap[it.lowercase()] }
    }

    fun findByName(name: String): Fc27Player? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        val mappedId = PlayerPhotoResolver.eaIdForName(clean)
        if (mappedId != null) {
            byIdMap[mappedId]?.let { return it }
        }
        val lower = clean.lowercase()
        byLowerNameMap[lower]?.let { return it }
        return _players.value.firstOrNull {
            it.name.equals(clean, ignoreCase = true) ||
                it.name.contains(clean, ignoreCase = true)
        }
    }

    fun playersForClub(clubName: String, limit: Int = 30): List<Fc27Player> {
        val clean = clubName.trim()
        if (clean.isEmpty()) return emptyList()
        val alias = FootballCatalog.clubEnglishAlias(clean)
        return _players.value.asSequence()
            .filter { p ->
                p.club.equals(clean, ignoreCase = true) ||
                    (alias != null && p.club.equals(alias, ignoreCase = true))
            }
            .take(limit)
            .toList()
    }

    fun searchClubs(
        query: String = "",
        league: String? = null,
        limit: Int = 150
    ): List<Fc27ClubSummary> {
        val source = if (league.isNullOrBlank()) {
            _clubs.value
        } else {
            _leagues.value.firstOrNull { it.name.equals(league, ignoreCase = true) }?.clubs ?: emptyList()
        }
        val q = query.trim()
        val alias = if (q.isNotEmpty()) FootballCatalog.clubEnglishAlias(q) else null
        return source.asSequence()
            .filter { c ->
                q.isEmpty() ||
                    c.name.contains(q, ignoreCase = true) ||
                    c.league.contains(q, ignoreCase = true) ||
                    (alias != null && c.name.contains(alias, ignoreCase = true))
            }
            .take(limit)
            .toList()
    }

    fun search(
        query: String,
        positions: Set<String> = emptySet(),
        league: String? = null,
        club: String? = null,
        limit: Int = 80
    ): List<Fc27Player> {
        val list = _players.value
        if (list.isEmpty()) return emptyList()
        val q = query.trim()
        val arabicAliasMatchIds = if (q.isNotEmpty()) {
            PlayerPhotoResolver.matchingEaIdsForArabicQuery(q)
        } else {
            emptySet()
        }
        val clubAlias = club?.let { FootballCatalog.clubEnglishAlias(it) }
        val queryClubAlias = if (q.isNotEmpty()) FootballCatalog.clubEnglishAlias(q) else null

        return list.asSequence()
            .filter { p ->
                val matchesPos = positions.isEmpty() || p.normalizedPosition in positions || p.position in positions
                val matchesLeague = league.isNullOrBlank() || p.league.equals(league, ignoreCase = true)
                val matchesClub = club.isNullOrBlank() ||
                    p.club.equals(club, ignoreCase = true) ||
                    (clubAlias != null && p.club.equals(clubAlias, ignoreCase = true))
                val matchesQ = q.isEmpty() ||
                    p.id in arabicAliasMatchIds ||
                    p.name.contains(q, ignoreCase = true) ||
                    p.club.contains(q, ignoreCase = true) ||
                    (queryClubAlias != null && p.club.contains(queryClubAlias, ignoreCase = true)) ||
                    p.league.contains(q, ignoreCase = true) ||
                    p.nationality.contains(q, ignoreCase = true) ||
                    p.playstyles.any { ps -> ps.contains(q, ignoreCase = true) }
                matchesPos && matchesLeague && matchesClub && matchesQ
            }
            .take(limit)
            .toList()
    }
}
