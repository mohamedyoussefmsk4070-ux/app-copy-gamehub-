package com.example.data.repository

import com.example.R
import com.example.data.model.CloudGame
import com.example.data.model.CloudProvider
import com.example.data.model.GamePlatform
import com.example.data.model.SteamProfileInfo
import com.example.data.remote.SteamFeaturedItem
import com.example.data.remote.SteamSearchItem
import com.example.data.remote.SteamStoreApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.StringReader
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class CloudGameRepository {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val steamApi: SteamStoreApi = Retrofit.Builder()
        .baseUrl("https://store.steampowered.com/api/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(SteamStoreApi::class.java)

    fun getPlayStationCatalog(): List<CloudGame> = listOf(
        CloudGame(
            id = "ps_spiderman_2",
            title = "Marvel's Spider-Man 2",
            platform = GamePlatform.PLAYSTATION,
            genre = "Action Adventure",
            subtitle = "PS5 Remote Play & PS Plus Cloud • DualSense Adaptive Triggers",
            cloudProviders = listOf(CloudProvider.PS_CLOUD, CloudProvider.PS_REMOTE_PLAY),
            localDrawableRes = R.drawable.img_ps_cloud_banner_1797495030416,
            ratingLabel = "97%",
            controllerSupport = "DualSense Haptics & Adaptive Triggers",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "PS5 Cloud",
        ),
        CloudGame(
            id = "ps_gow_ragnarok",
            title = "God of War Ragnarök",
            platform = GamePlatform.PLAYSTATION,
            genre = "Action RPG",
            subtitle = "PS5 4K Cloud Stream & Steam Cloud Cross-Save",
            cloudProviders = listOf(
                CloudProvider.PS_CLOUD,
                CloudProvider.PS_REMOTE_PLAY,
                CloudProvider.STEAM_LINK,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2322010/header.jpg",
            localDrawableRes = R.drawable.img_ps_cloud_banner_1797495030416,
            steamAppId = 2322010,
            ratingLabel = "96%",
            controllerSupport = "DualSense Full Support",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "PS Plus / Steam",
        ),
        CloudGame(
            id = "ps_tlou_part1",
            title = "The Last of Us Part I",
            platform = GamePlatform.PLAYSTATION,
            genre = "Survival Story",
            subtitle = "PS Plus Premium Cloud & PS Remote Play",
            cloudProviders = listOf(
                CloudProvider.PS_CLOUD,
                CloudProvider.PS_REMOTE_PLAY,
                CloudProvider.GEFORCE_NOW,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1888930/header.jpg",
            localDrawableRes = R.drawable.img_ps_cloud_banner_1797495030416,
            steamAppId = 1888930,
            ratingLabel = "95%",
            controllerSupport = "DualSense + Touchpad",
            hdrSupported = true,
            maxFps = 60,
            priceLabel = "PS Cloud",
        ),
        CloudGame(
            id = "ps_ghost_tsushima",
            title = "Ghost of Tsushima",
            platform = GamePlatform.PLAYSTATION,
            genre = "Open World Action",
            subtitle = "Director's Cut • 60 FPS Remote Play & Steam Cloud",
            cloudProviders = listOf(
                CloudProvider.PS_CLOUD,
                CloudProvider.PS_REMOTE_PLAY,
                CloudProvider.STEAM_LINK,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2215430/header.jpg",
            localDrawableRes = R.drawable.img_ps_cloud_banner_1797495030416,
            steamAppId = 2215430,
            ratingLabel = "96%",
            controllerSupport = "DualSense Motion & Haptics",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "PS5 / Steam",
        ),
        CloudGame(
            id = "ps_gt7",
            title = "Gran Turismo 7",
            platform = GamePlatform.PLAYSTATION,
            genre = "Sim Racing",
            subtitle = "PS5 120Hz Cloud Telemetry • Gyro Steering Ready",
            cloudProviders = listOf(CloudProvider.PS_REMOTE_PLAY, CloudProvider.PS_CLOUD),
            localDrawableRes = R.drawable.img_hero_cloud_hub_1797495029701,
            ratingLabel = "93%",
            controllerSupport = "DualSense Triggers & Gyro",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "PS5 Remote",
        ),
        CloudGame(
            id = "ps_helldivers_2",
            title = "HELLDIVERS 2",
            platform = GamePlatform.PLAYSTATION,
            genre = "Co-op Shooter",
            subtitle = "Cross-Play PS5 & Steam Cloud Squad Action",
            cloudProviders = listOf(
                CloudProvider.PS_REMOTE_PLAY,
                CloudProvider.STEAM_LINK,
                CloudProvider.MOONLIGHT,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/553850/header.jpg",
            localDrawableRes = R.drawable.img_ps_cloud_banner_1797495030416,
            steamAppId = 553850,
            ratingLabel = "92%",
            controllerSupport = "Full Controller + Aim Assist",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "Cross-Cloud",
        ),
    )

    fun getFallbackSteamCatalog(): List<CloudGame> = listOf(
        CloudGame(
            id = "steam_1091500",
            title = "Cyberpunk 2077",
            platform = GamePlatform.STEAM,
            genre = "Cyberpunk RPG",
            subtitle = "GeForce NOW RTX Cloud • Steam Link 120 FPS",
            cloudProviders = listOf(
                CloudProvider.GEFORCE_NOW,
                CloudProvider.STEAM_LINK,
                CloudProvider.MOONLIGHT,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = 1091500,
            ratingLabel = "95%",
            controllerSupport = "Full Steam & DualSense",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "Steam Cloud",
        ),
        CloudGame(
            id = "steam_1245620",
            title = "ELDEN RING",
            platform = GamePlatform.STEAM,
            genre = "Dark Fantasy RPG",
            subtitle = "Steam Cloud Saves • Low-Latency Moonlight & Link",
            cloudProviders = listOf(CloudProvider.STEAM_LINK, CloudProvider.MOONLIGHT),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = 1245620,
            ratingLabel = "96%",
            controllerSupport = "Full Gamepad Support",
            hdrSupported = true,
            maxFps = 60,
            priceLabel = "Steam Cloud",
        ),
        CloudGame(
            id = "steam_1086940",
            title = "Baldur's Gate 3",
            platform = GamePlatform.STEAM,
            genre = "Tactical RPG",
            subtitle = "GeForce NOW Ultimate • Cross-Save PS5 & Steam",
            cloudProviders = listOf(
                CloudProvider.GEFORCE_NOW,
                CloudProvider.STEAM_LINK,
                CloudProvider.PS_REMOTE_PLAY,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1086940/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = 1086940,
            ratingLabel = "98%",
            controllerSupport = "Dynamic Controller HUD",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "Steam + PS5",
        ),
        CloudGame(
            id = "steam_2358720",
            title = "Black Myth: Wukong",
            platform = GamePlatform.STEAM,
            genre = "Action Mythology",
            subtitle = "GeForce NOW RTX 4080 Cloud • Steam Link HDR",
            cloudProviders = listOf(
                CloudProvider.GEFORCE_NOW,
                CloudProvider.STEAM_LINK,
                CloudProvider.MOONLIGHT,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/2358720/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = 2358720,
            ratingLabel = "96%",
            controllerSupport = "Full DualSense & Xbox",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "GeForce NOW",
        ),
        CloudGame(
            id = "steam_1174180",
            title = "Red Dead Redemption 2",
            platform = GamePlatform.STEAM,
            genre = "Open World Western",
            subtitle = "Steam Link 4K60 • Moonlight Ultra Bitrate",
            cloudProviders = listOf(CloudProvider.STEAM_LINK, CloudProvider.MOONLIGHT),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1174180/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = 1174180,
            ratingLabel = "97%",
            controllerSupport = "Full Controller Support",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = "Steam Cloud",
        ),
    )

    suspend fun fetchLiveSteamFeatured(): Result<List<CloudGame>> = runCatching {
        val response = steamApi.getFeatured()
        val combined = buildList {
            addAll(response.featuredWin)
            response.topSellers?.items?.let { addAll(it) }
            response.newReleases?.items?.let { addAll(it) }
        }
            .filter { it.id > 0 && it.name.isNotBlank() }
            .distinctBy { it.id }
            .take(18)

        if (combined.isEmpty()) {
            getFallbackSteamCatalog()
        } else {
            combined.map { it.toCloudGame() }
        }
    }

    suspend fun searchLiveSteamStore(query: String): Result<List<CloudGame>> = runCatching {
        val clean = query.trim()
        if (clean.isEmpty()) return@runCatching emptyList()
        val response = steamApi.searchStore(term = clean)
        response.items
            .filter { it.id > 0 && it.name.isNotBlank() }
            .distinctBy { it.id }
            .take(20)
            .map { it.toCloudGame() }
    }

    private fun SteamFeaturedItem.toCloudGame(): CloudGame {
        val priceText = when {
            finalPrice <= 0 -> "Free to Play"
            discountPercent > 0 -> "-$discountPercent% • $${"%.2f".format(finalPrice / 100.0)}"
            else -> "$${"%.2f".format(finalPrice / 100.0)}"
        }
        val ctrlText = when (controllerSupport?.lowercase()) {
            "full" -> "Full Controller Support"
            "partial" -> "Partial Controller"
            else -> "Steam Input & Overlay"
        }
        return CloudGame(
            id = "steam_$id",
            title = name,
            platform = GamePlatform.STEAM,
            genre = "Steam Cloud Store",
            subtitle = "Live Steam Catalog • Steam Link & GeForce NOW",
            cloudProviders = listOf(
                CloudProvider.STEAM_LINK,
                CloudProvider.GEFORCE_NOW,
                CloudProvider.MOONLIGHT,
            ),
            imageUrl = headerImage ?: largeCapsuleImage
                ?: "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$id/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = id,
            ratingLabel = if (discountPercent > 0) "-$discountPercent%" else "Steam",
            controllerSupport = ctrlText,
            hdrSupported = true,
            maxFps = 120,
            priceLabel = priceText,
        )
    }

    private fun SteamSearchItem.toCloudGame(): CloudGame {
        val priceText = when {
            price == null || price.final <= 0 -> "Free / Steam"
            else -> "$${"%.2f".format(price.final / 100.0)}"
        }
        return CloudGame(
            id = "steam_$id",
            title = name,
            platform = GamePlatform.STEAM,
            genre = "Steam Store Search",
            subtitle = "Steam App #$id • Ready for Cloud Stream",
            cloudProviders = listOf(
                CloudProvider.STEAM_LINK,
                CloudProvider.GEFORCE_NOW,
                CloudProvider.MOONLIGHT,
            ),
            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$id/header.jpg",
            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
            steamAppId = id,
            ratingLabel = metascore?.takeIf { it.isNotBlank() }?.let { "$it MC" } ?: "Steam",
            controllerSupport = "Steam Input & Gamepad",
            hdrSupported = true,
            maxFps = 120,
            priceLabel = priceText,
        )
    }

    private fun buildSteamCommunityBaseUrl(input: String): String {
        val trimmed = input.trim().trimEnd('/')
        val extracted = when {
            trimmed.contains("/profiles/") -> trimmed.substringAfter("/profiles/").substringBefore("/")
            trimmed.contains("/id/") -> trimmed.substringAfter("/id/").substringBefore("/")
            else -> trimmed
        }
        val isNumericId64 = extracted.length >= 15 && extracted.all { it.isDigit() }
        return if (isNumericId64) {
            "https://steamcommunity.com/profiles/$extracted"
        } else {
            "https://steamcommunity.com/id/$extracted"
        }
    }

    suspend fun fetchSteamCommunityProfile(handleOrId: String): Result<SteamProfileInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = buildSteamCommunityBaseUrl(handleOrId)
                val req = Request.Builder().url("$base/?xml=1").build()
                val xml = okHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    resp.body?.string().orEmpty()
                }
                if (xml.isBlank()) error("Empty Steam profile response")

                val parser = XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(StringReader(xml))
                }

                var currentTag = ""
                var steamId64 = ""
                var personaName = ""
                var avatarUrl = ""
                var onlineState = ""
                var privacyState = ""
                var errorMessage = ""
                val mostPlayed = mutableListOf<String>()

                var eventType = parser.eventType
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> currentTag = parser.name
                        XmlPullParser.TEXT -> {
                            val text = parser.text?.trim().orEmpty()
                            if (text.isNotEmpty()) {
                                when (currentTag) {
                                    "error" -> errorMessage = text
                                    "steamID64" -> if (steamId64.isEmpty()) steamId64 = text
                                    "steamID" -> if (personaName.isEmpty()) personaName = text
                                    "avatarFull" -> if (avatarUrl.isEmpty()) avatarUrl = text
                                    "onlineState" -> if (onlineState.isEmpty()) onlineState = text
                                    "privacyState" -> if (privacyState.isEmpty()) privacyState = text
                                    "gameName" -> mostPlayed.add(text)
                                }
                            }
                        }
                        XmlPullParser.END_TAG -> currentTag = ""
                    }
                    eventType = parser.next()
                }

                if (errorMessage.isNotBlank() && steamId64.isEmpty()) {
                    error(errorMessage)
                }
                if (steamId64.isEmpty() && personaName.isEmpty()) {
                    error("Steam profile not found")
                }

                SteamProfileInfo(
                    steamId64 = steamId64,
                    personaName = personaName.ifBlank { handleOrId.trim() },
                    avatarUrl = avatarUrl,
                    onlineState = onlineState.ifBlank { "online" },
                    privacyState = privacyState.ifBlank { "public" },
                    mostPlayedGames = mostPlayed.distinct(),
                )
            }
        }

    suspend fun fetchSteamAccountGames(handleOrId: String): Result<List<CloudGame>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = buildSteamCommunityBaseUrl(handleOrId)
                val req = Request.Builder().url("$base/games?tab=all&xml=1").build()
                val xml = okHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    resp.body?.string().orEmpty()
                }
                if (xml.isBlank()) return@runCatching emptyList()

                val parser = XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(StringReader(xml))
                }

                val games = mutableListOf<CloudGame>()
                var inGame = false
                var currentTag = ""
                var appId = 0
                var gameName = ""
                var hoursOnRecord = ""
                var hoursLast2Weeks = ""

                var eventType = parser.eventType
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            currentTag = parser.name
                            if (currentTag == "game") {
                                inGame = true
                                appId = 0
                                gameName = ""
                                hoursOnRecord = ""
                                hoursLast2Weeks = ""
                            }
                        }
                        XmlPullParser.TEXT -> {
                            if (inGame) {
                                val text = parser.text?.trim().orEmpty()
                                if (text.isNotEmpty()) {
                                    when (currentTag) {
                                        "appID" -> appId = text.toIntOrNull() ?: 0
                                        "name" -> gameName = text
                                        "hoursOnRecord" -> hoursOnRecord = text
                                        "hoursLast2Weeks" -> hoursLast2Weeks = text
                                    }
                                }
                            }
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name == "game" && inGame) {
                                inGame = false
                                if (appId > 0 && gameName.isNotBlank()) {
                                    val hoursLabel = when {
                                        hoursOnRecord.isNotBlank() -> "${hoursOnRecord}h played"
                                        hoursLast2Weeks.isNotBlank() -> "${hoursLast2Weeks}h recent"
                                        else -> "Owned on Steam"
                                    }
                                    games.add(
                                        CloudGame(
                                            id = "my_steam_$appId",
                                            title = gameName,
                                            platform = GamePlatform.STEAM,
                                            genre = "My Steam Library",
                                            subtitle = "Synced from Steam Account • $hoursLabel",
                                            cloudProviders = listOf(
                                                CloudProvider.STEAM_LINK,
                                                CloudProvider.GEFORCE_NOW,
                                                CloudProvider.MOONLIGHT,
                                            ),
                                            imageUrl = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/header.jpg",
                                            localDrawableRes = R.drawable.img_steam_cloud_banner_1797495029761,
                                            steamAppId = appId,
                                            ratingLabel = hoursLabel,
                                            controllerSupport = "Steam Input & Cloud Saves",
                                            hdrSupported = true,
                                            maxFps = 120,
                                            priceLabel = hoursLabel,
                                        ),
                                    )
                                }
                            }
                            currentTag = ""
                        }
                    }
                    eventType = parser.next()
                }
                games.distinctBy { it.steamAppId }.take(60)
            }
        }
}
