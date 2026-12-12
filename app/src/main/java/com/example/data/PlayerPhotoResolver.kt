package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

data class PlayerIdentity(
    val eaId: Int?,
    val englishName: String,
    val wikiSlug: String
)

object PlayerPhotoResolver {

    private val identityMap: Map<String, PlayerIdentity> = mapOf(
        // Active World Icons & FC 27 Stars
        "كريستيانو رونالدو" to PlayerIdentity(20801, "Cristiano Ronaldo", "Cristiano_Ronaldo"),
        "ليونيل ميسي" to PlayerIdentity(158023, "Lionel Messi", "Lionel_Messi"),
        "كيليان مبابي" to PlayerIdentity(231747, "Kylian Mbappé", "Kylian_Mbapp%C3%A9"),
        "إيرلينغ هالاند" to PlayerIdentity(239085, "Erling Haaland", "Erling_Haaland"),
        "فينيسيوس جونيور" to PlayerIdentity(238794, "Vinícius Júnior", "Vin%C3%ADcius_J%C3%BAnior"),
        "جود بيلينجهام" to PlayerIdentity(252371, "Jude Bellingham", "Jude_Bellingham"),
        "محمد صلاح" to PlayerIdentity(209331, "Mohamed Salah", "Mohamed_Salah"),
        "لامين يامال" to PlayerIdentity(277643, "Lamine Yamal", "Lamine_Yamal"),
        "بيدري" to PlayerIdentity(251854, "Pedri", "Pedri"),
        "رودري" to PlayerIdentity(231866, "Rodri", "Rodri_(footballer,_born_1996)"),
        "عمر مرموش" to PlayerIdentity(256675, "Omar Marmoush", "Omar_Marmoush"),
        "أشرف حكيمي" to PlayerIdentity(235212, "Achraf Hakimi", "Achraf_Hakimi"),
        "فيرجيل فان دايك" to PlayerIdentity(203376, "Virgil van Dijk", "Virgil_van_Dijk"),
        "ويليام ساليبا" to PlayerIdentity(243715, "William Saliba", "William_Saliba"),
        "بوكايو ساكا" to PlayerIdentity(246669, "Bukayo Saka", "Bukayo_Saka"),
        "فلوريان فيرتز" to PlayerIdentity(256630, "Florian Wirtz", "Florian_Wirtz"),
        "جمال موسيالا" to PlayerIdentity(256790, "Jamal Musiala", "Jamal_Musiala"),
        "تيبو كورتوا" to PlayerIdentity(192119, "Thibaut Courtois", "Thibaut_Courtois"),
        "أليسون بيكر" to PlayerIdentity(212831, "Alisson Becker", "Alisson_Becker"),
        "جيانلويجي دوناروما" to PlayerIdentity(230621, "Gianluigi Donnarumma", "Gianluigi_Donnarumma"),
        "ألفونسو ديفيز" to PlayerIdentity(234396, "Alphonso Davies", "Alphonso_Davies"),
        "ثيو هيرنانديز" to PlayerIdentity(232656, "Theo Hernández", "Theo_Hern%C3%A1ndez"),
        "فيديريكو فالفيردي" to PlayerIdentity(239053, "Federico Valverde", "Federico_Valverde"),
        "ديكلان رايس" to PlayerIdentity(234378, "Declan Rice", "Declan_Rice"),
        "كول بالمر" to PlayerIdentity(257534, "Cole Palmer", "Cole_Palmer"),
        "لاوتارو مارتينيز" to PlayerIdentity(231478, "Lautaro Martínez", "Lautaro_Mart%C3%ADnez"),
        "جوشكو غفارديول" to PlayerIdentity(251517, "Joško Gvardiol", "Jo%C5%A1ko_Gvardiol"),
        "تيرينت ألكسندر أرنولد" to PlayerIdentity(231281, "Trent Alexander-Arnold", "Trent_Alexander-Arnold"),
        "هاري كين" to PlayerIdentity(202126, "Harry Kane", "Harry_Kane"),
        "عثمان ديمبيلي" to PlayerIdentity(231443, "Ousmane Dembélé", "Ousmane_Demb%C3%A9l%C3%A9"),
        "كيفين دي بروين" to PlayerIdentity(192985, "Kevin De Bruyne", "Kevin_De_Bruyne"),
        "لوكا مودريتش" to PlayerIdentity(177003, "Luka Modrić", "Luka_Modri%C4%87"),
        "روبرت ليفاندوفسكي" to PlayerIdentity(188545, "Robert Lewandowski", "Robert_Lewandowski"),
        "كريم بنزيما" to PlayerIdentity(165153, "Karim Benzema", "Karim_Benzema"),
        "ياسين بونو" to PlayerIdentity(209981, "Yassine Bounou", "Yassine_Bounou"),
        "سالم الدوسري" to PlayerIdentity(210602, "Salem Al-Dawsari", "Salem_Al-Dawsari"),
        "أليكسيا بوتياس" to PlayerIdentity(227203, "Alexia Putellas", "Alexia_Putellas"),
        "أيتانا بونماتي" to PlayerIdentity(241667, "Aitana Bonmatí", "Aitana_Bonmat%C3%AD"),
        "محمد عبد المنعم" to PlayerIdentity(269164, "Mohamed Abdelmonem", "Mohamed_Abdelmonem"),
        "مصطفى محمد" to PlayerIdentity(254247, "Mostafa Mohamed", "Mostafa_Mohamed_(footballer)"),
        "إبراهيم دياز" to PlayerIdentity(231410, "Brahim Díaz", "Brahim_D%C3%ADaz"),
        "سفيان أمرابط" to PlayerIdentity(224158, "Sofyan Amrabat", "Sofyan_Amrabat"),
        "كريم أدييمي" to PlayerIdentity(251852, "Karim Adeyemi", "Karim_Adeyemi"),
        "باو كوبارسي" to PlayerIdentity(278046, "Pau Cubarsí", "Pau_Cubars%C3%AD"),
        "كوبي ماينو" to PlayerIdentity(269136, "Kobbie Mainoo", "Kobbie_Mainoo"),
        "إندريك" to PlayerIdentity(272505, "Endrick", "Endrick_(footballer,_born_2006)"),
        "غويليرمو فيكاريو" to PlayerIdentity(240091, "Guglielmo Vicario", "Guglielmo_Vicario"),
        "كريم كوناتي" to PlayerIdentity(274445, "Karim Konaté", "Karim_Konat%C3%A9"),
        "جوريل هاتو" to PlayerIdentity(272978, "Jorrel Hato", "Jorrel_Hato"),
        "سافيو" to PlayerIdentity(270409, "Savinho", "S%C3%A1vio_(footballer,_born_2004)"),
        "لويس هول" to PlayerIdentity(266127, "Lewis Hall", "Lewis_Hall"),
        "بلال الخنوس" to PlayerIdentity(257504, "Bilal El Khannouss", "Bilal_El_Khannouss"),
        // Egyptian League Stars (Resolved via TheSportsDB / Wikipedia real portraits)
        "إمام عاشور" to PlayerIdentity(null, "Emam Ashour", "Emam_Ashour"),
        "أحمد سيد زيزو" to PlayerIdentity(null, "Zizo", "Zizo_(Egyptian_footballer)"),
        "وسام أبو علي" to PlayerIdentity(null, "Wessam Abou Ali", "Wessam_Abou_Ali"),
        "أحمد نبيل كوكا" to PlayerIdentity(null, "Ahmed Nabil Koka", "Ahmed_Nabil_Koka"),
        // Retired FIFA Icons (Real portraits from Wikipedia / TheSportsDB)
        "بيليه" to PlayerIdentity(null, "Pele", "Pel%C3%A9"),
        "دييغو مارادونا" to PlayerIdentity(null, "Diego Maradona", "Diego_Maradona"),
        "الظاهرة رونالدو" to PlayerIdentity(null, "Ronaldo Nazario", "Ronaldo_(Brazilian_footballer)"),
        "زين الدين زيدان" to PlayerIdentity(null, "Zinedine Zidane", "Zinedine_Zidane"),
        "رونالدينيو" to PlayerIdentity(null, "Ronaldinho", "Ronaldinho"),
        "يوهان كرويف" to PlayerIdentity(null, "Johan Cruyff", "Johan_Cruyff"),
        "باولو مالديني" to PlayerIdentity(null, "Paolo Maldini", "Paolo_Maldini"),
        "تييري هنري" to PlayerIdentity(null, "Thierry Henry", "Thierry_Henry"),
        "فرانز بيكنباور" to PlayerIdentity(null, "Franz Beckenbauer", "Franz_Beckenbauer"),
        "كاكا" to PlayerIdentity(null, "Kaka", "Kak%C3%A1"),
        "أندريس إنييستا" to PlayerIdentity(null, "Andres Iniesta", "Andr%C3%A9s_Iniesta"),
        "جيانلويجي بوفون" to PlayerIdentity(null, "Gianluigi Buffon", "Gianluigi_Buffon"),
        "روبرتو كارلوس" to PlayerIdentity(null, "Roberto Carlos", "Roberto_Carlos_(footballer)"),
        "توني كروس" to PlayerIdentity(null, "Toni Kroos", "Toni_Kroos"),
        "زلاتان إبراهيموفيتش" to PlayerIdentity(null, "Zlatan Ibrahimovic", "Zlatan_Ibrahimovi%C4%87"),
        "مسعود أوزيل" to PlayerIdentity(null, "Mesut Ozil", "Mesut_%C3%96zil")
    )

    private val fallbackCache = ConcurrentHashMap<String, String>()
    private val failedLookups = ConcurrentHashMap.newKeySet<String>()

    fun eaIdForName(playerName: String): Int? {
        val clean = playerName.trim()
        identityMap[clean]?.eaId?.let { return it }
        return null
    }

    fun matchingEaIdsForArabicQuery(query: String): Set<Int> {
        val q = query.trim()
        if (q.isEmpty()) return emptySet()
        return identityMap.entries
            .filter { (arName, idObj) ->
                arName.contains(q, ignoreCase = true) || idObj.englishName.contains(q, ignoreCase = true)
            }
            .mapNotNull { it.value.eaId }
            .toSet()
    }

    fun primaryPortraitUrl(playerName: String): String? {
        val clean = playerName.trim()
        fallbackCache[clean]?.let { return it }
        val eaId = identityMap[clean]?.eaId ?: Fc27Database.findByName(clean)?.id
        return eaId?.let { "https://ratings-images-prod.pulse.ea.com/FC27/components/players/p$it.webp" }
    }

    suspend fun resolveFallbackPortraitUrl(playerName: String): String? {
        val clean = playerName.trim()
        if (clean.isEmpty()) return null
        fallbackCache[clean]?.let { return it }
        if (clean in failedLookups) return null

        return withContext(Dispatchers.IO) {
            fallbackCache[clean]?.let { return@withContext it }
            val identity = identityMap[clean]
            val fcPlayer = Fc27Database.findByName(clean)
            val englishQuery = identity?.englishName ?: fcPlayer?.name ?: clean
            val wikiSlug = identity?.wikiSlug ?: englishQuery.replace(' ', '_')

            // 1. Try TheSportsDB real player cutout / portrait
            val sportsDbUrl = fetchTheSportsDbPortrait(englishQuery)
            if (!sportsDbUrl.isNullOrBlank()) {
                fallbackCache[clean] = sportsDbUrl
                return@withContext sportsDbUrl
            }

            // 2. Fallback to Wikipedia REST Summary thumbnail (Wikimedia real portrait)
            val wikiUrl = fetchWikipediaThumbnail(wikiSlug)
            if (!wikiUrl.isNullOrBlank()) {
                fallbackCache[clean] = wikiUrl
                return@withContext wikiUrl
            }

            // 3. Second Wikipedia try using normalized ASCII/simple search
            if (wikiSlug != englishQuery.replace(' ', '_')) {
                val altWiki = fetchWikipediaThumbnail(englishQuery.replace(' ', '_'))
                if (!altWiki.isNullOrBlank()) {
                    fallbackCache[clean] = altWiki
                    return@withContext altWiki
                }
            }

            failedLookups.add(clean)
            null
        }
    }

    private fun fetchTheSportsDbPortrait(englishName: String): String? = runCatching {
        val encoded = URLEncoder.encode(englishName, "UTF-8")
        val url = URL("https://www.thesportsdb.com/api/v1/json/3/searchplayers.php?p=$encoded")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            setRequestProperty("User-Agent", "LegendFC-Android/1.0")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val players = root.optJSONArray("player") ?: return@runCatching null
            for (i in 0 until players.length()) {
                val obj = players.optJSONObject(i) ?: continue
                val sport = obj.optString("strSport", "")
                if (sport.isNotBlank() && !sport.equals("Soccer", ignoreCase = true)) continue
                val cutout = obj.optString("strCutout", "").trim()
                if (cutout.startsWith("http")) return@runCatching cutout
                val thumb = obj.optString("strThumb", "").trim()
                if (thumb.startsWith("http")) return@runCatching thumb
                val render = obj.optString("strRender", "").trim()
                if (render.startsWith("http")) return@runCatching render
            }
            null
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun fetchWikipediaThumbnail(slug: String): String? = runCatching {
        val safeSlug = URLEncoder.encode(slug, "UTF-8")
            .replace("%2F", "/")
            .replace("%25", "%")
            .replace("+", "_")
        val url = URL("https://en.wikipedia.org/api/rest_v1/page/summary/$safeSlug")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            setRequestProperty("User-Agent", "LegendFC-Android/1.0 (https://legendfc.app)")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val thumb = root.optJSONObject("thumbnail")?.optString("source", "")?.trim()
            if (!thumb.isNullOrBlank() && thumb.startsWith("http")) return@runCatching thumb
            val orig = root.optJSONObject("originalimage")?.optString("source", "")?.trim()
            if (!orig.isNullOrBlank() && orig.startsWith("http")) return@runCatching orig
            null
        } finally {
            conn.disconnect()
        }
    }.getOrNull()
}
