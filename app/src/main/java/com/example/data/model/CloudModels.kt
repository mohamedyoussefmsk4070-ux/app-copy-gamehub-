package com.example.data.model

import androidx.annotation.DrawableRes

enum class GamePlatform(val label: String) {
    ALL("All"),
    PLAYSTATION("PlayStation"),
    STEAM("Steam"),
}

enum class CloudProvider(
    val displayName: String,
    val packageName: String,
    val webFallbackUrl: String,
) {
    PS_CLOUD(
        displayName = "PS Plus Cloud",
        packageName = "com.playstation.remoteplay",
        webFallbackUrl = "https://www.playstation.com/en-us/ps-plus/games/",
    ),
    PS_REMOTE_PLAY(
        displayName = "PS Remote Play",
        packageName = "com.playstation.remoteplay",
        webFallbackUrl = "https://remoteplay.dl.playstation.net/remoteplay/lang/en/index.html",
    ),
    STEAM_LINK(
        displayName = "Steam Link",
        packageName = "com.valvesoftware.steamlink",
        webFallbackUrl = "https://store.steampowered.com/app/",
    ),
    GEFORCE_NOW(
        displayName = "GeForce NOW",
        packageName = "com.nvidia.geforcenow",
        webFallbackUrl = "https://play.geforcenow.com/",
    ),
    MOONLIGHT(
        displayName = "Moonlight PC",
        packageName = "com.limelight",
        webFallbackUrl = "https://moonlight-stream.org/",
    ),
}

enum class PerformanceProfile(
    val label: String,
    val summary: String,
    val recommendedFps: Int,
    val recommendedResolution: String,
    val recommendedBitrate: Int,
) {
    ECO("Eco", "Battery saver, 30 FPS stream", 30, "720p", 18),
    BALANCED("Balanced", "Crisp 1080p at smooth 60 FPS", 60, "1080p", 45),
    TURBO("Turbo", "Low-latency 90-120 FPS competitive", 120, "1080p", 65),
    ULTRA("Ultra", "4K HDR max bitrate cinema", 120, "4K UHD", 95),
}

enum class VideoCodec(val label: String) {
    HEVC("H.265 HEVC"),
    AV1("AV1 Low-Lat"),
    H264("H.264 Fast"),
}

enum class ControllerLayoutPreset(val label: String, val description: String) {
    STANDARD("DualSense + Deck", "Balanced triggers, twin sticks & face buttons"),
    FPS_PRO("FPS Tactical", "Enlarged triggers, hair-trigger L2/R2 & gyro aim"),
    RACING("Apex Racing", "Precision analog throttle/brake paddles"),
}

enum class PsCloudTier(
    val title: String,
    val badge: String,
    val maxStreamSpec: String,
    val summary: String,
    val officialUrl: String,
) {
    REMOTE_ONLY(
        title = "PS5 Remote Play",
        badge = "Console Link",
        maxStreamSpec = "1080p • 60 FPS (Your PS5)",
        summary = "Stream directly from your own PS5/PS4 console over Wi-Fi or 5G with zero monthly cloud fee.",
        officialUrl = "https://www.playstation.com/en-us/remote-play/",
    ),
    PS_PLUS_ESSENTIAL(
        title = "PS Plus Essential",
        badge = "Online + Saves",
        maxStreamSpec = "Cloud Saves + Remote Play",
        summary = "Cloud save backup, online multiplayer & monthly PS5/PS4 games.",
        officialUrl = "https://www.playstation.com/en-us/ps-plus/",
    ),
    PS_PLUS_EXTRA(
        title = "PS Plus Extra",
        badge = "Game Catalog",
        maxStreamSpec = "400+ Games • Remote Play",
        summary = "Full PlayStation Game Catalog for PS5/PS4 download and Remote Play streaming.",
        officialUrl = "https://www.playstation.com/en-us/ps-plus/games/",
    ),
    PS_PLUS_PREMIUM(
        title = "PS Plus Premium Cloud",
        badge = "4K Cloud Stream",
        maxStreamSpec = "4K HDR • 60 FPS Cloud",
        summary = "Direct PS5 Cloud Streaming without a console, Classics Catalog & game trials.",
        officialUrl = "https://www.playstation.com/en-us/ps-plus/",
    ),
}

enum class SteamCloudTier(
    val title: String,
    val badge: String,
    val maxStreamSpec: String,
    val summary: String,
    val officialUrl: String,
) {
    STEAM_LINK_FREE(
        title = "Steam Link + Cloud",
        badge = "Free PC Link",
        maxStreamSpec = "Up to 4K 120 FPS (PC Host)",
        summary = "Stream your Steam library from your gaming PC or Moonlight/Sunshine host anywhere.",
        officialUrl = "https://store.steampowered.com/app/353380/Steam_Link/",
    ),
    GFN_PERFORMANCE(
        title = "GeForce NOW Performance",
        badge = "RTX Cloud",
        maxStreamSpec = "1440p • 60 FPS RTX ON",
        summary = "Connect your Steam account to NVIDIA cloud rigs with 6-hour priority sessions.",
        officialUrl = "https://www.nvidia.com/en-us/geforce-now/memberships/",
    ),
    GFN_ULTIMATE(
        title = "GeForce NOW Ultimate",
        badge = "RTX 4080 Cloud",
        maxStreamSpec = "4K 120 FPS • Reflex HDR",
        summary = "Dedicated RTX 4080-class Steam cloud rigs, 120 FPS Reflex low-latency & HDR.",
        officialUrl = "https://www.nvidia.com/en-us/geforce-now/memberships/",
    ),
}

enum class PsnRegion(val label: String) {
    EU("Europe"),
    US("North America"),
    JP("Japan"),
    GLOBAL("Global"),
}

enum class PsConsoleType(val label: String) {
    PS5("PS5"),
    PS4_PRO("PS4 Pro"),
    CLOUD_ONLY("Cloud Only"),
}

data class SteamProfileInfo(
    val steamId64: String,
    val personaName: String,
    val avatarUrl: String,
    val onlineState: String,
    val privacyState: String,
    val mostPlayedGames: List<String> = emptyList(),
)

data class CloudGame(
    val id: String,
    val title: String,
    val platform: GamePlatform,
    val genre: String,
    val subtitle: String,
    val cloudProviders: List<CloudProvider>,
    val imageUrl: String? = null,
    @DrawableRes val localDrawableRes: Int? = null,
    val steamAppId: Int? = null,
    val ratingLabel: String = "94%",
    val controllerSupport: String = "Full DualSense & Gamepad",
    val hdrSupported: Boolean = true,
    val maxFps: Int = 120,
    val priceLabel: String = "Cloud Ready",
    val isFavorite: Boolean = false,
)

data class PerformanceSettings(
    val liquidGlassEnabled: Boolean = true,
    val showFpsOverlay: Boolean = true,
    val performanceProfile: PerformanceProfile = PerformanceProfile.BALANCED,
    val targetFps: Int = 60,
    val resolutionLabel: String = "1080p",
    val bitrateMbps: Int = 45,
    val videoCodec: VideoCodec = VideoCodec.HEVC,
    val lowLatencyBoost: Boolean = true,
    val hardwareDecoder: Boolean = true,
    val vibrationHaptics: Boolean = true,
    val controllerLayout: ControllerLayoutPreset = ControllerLayoutPreset.STANDARD,
    val psCloudTier: PsCloudTier = PsCloudTier.PS_PLUS_PREMIUM,
    val steamCloudTier: SteamCloudTier = SteamCloudTier.STEAM_LINK_FREE,
    val steamAccountHandle: String = "",
    val steamDisplayName: String = "",
    val steamId64: String = "",
    val steamAvatarUrl: String = "",
    val steamOnlineState: String = "",
    val psnHandle: String = "",
    val psnRegion: PsnRegion = PsnRegion.EU,
    val psConsoleType: PsConsoleType = PsConsoleType.PS5,
    val remoteHostIp: String = "",
)

data class ConnectedGamepad(
    val deviceId: Int,
    val name: String,
    val isPlayStationStyle: Boolean,
    val hasAnalogTriggers: Boolean,
)

data class LiveTelemetry(
    val liveFps: Int = 60,
    val frameTimeMs: Float = 16.6f,
    val networkType: String = "Checking...",
    val linkSpeedMbps: Int = 0,
    val psnPingMs: Int? = null,
    val steamPingMs: Int? = null,
    val geforcePingMs: Int? = null,
    val customHostPingMs: Int? = null,
    val batteryPercent: Int = 100,
    val batteryTempC: Float = 31.0f,
    val isCharging: Boolean = false,
    val freeRamMb: Int = 0,
    val totalRamMb: Int = 0,
    val connectedGamepads: List<ConnectedGamepad> = emptyList(),
    val isProbingLatency: Boolean = false,
)
