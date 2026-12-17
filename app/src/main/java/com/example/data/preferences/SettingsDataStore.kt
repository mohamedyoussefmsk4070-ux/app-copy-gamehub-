package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ControllerLayoutPreset
import com.example.data.model.PerformanceProfile
import com.example.data.model.PerformanceSettings
import com.example.data.model.PsCloudTier
import com.example.data.model.PsConsoleType
import com.example.data.model.PsnRegion
import com.example.data.model.SteamCloudTier
import com.example.data.model.SteamProfileInfo
import com.example.data.model.VideoCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cloudPlayDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cloudplay_hub_prefs",
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass_enabled")
        val SHOW_FPS_OVERLAY = booleanPreferencesKey("show_fps_overlay")
        val PERF_PROFILE = stringPreferencesKey("performance_profile")
        val TARGET_FPS = intPreferencesKey("target_fps")
        val RESOLUTION = stringPreferencesKey("resolution_label")
        val BITRATE_MBPS = intPreferencesKey("bitrate_mbps")
        val VIDEO_CODEC = stringPreferencesKey("video_codec")
        val LOW_LATENCY_BOOST = booleanPreferencesKey("low_latency_boost")
        val HARDWARE_DECODER = booleanPreferencesKey("hardware_decoder")
        val VIBRATION_HAPTICS = booleanPreferencesKey("vibration_haptics")
        val CONTROLLER_LAYOUT = stringPreferencesKey("controller_layout")
        val PS_CLOUD_TIER = stringPreferencesKey("ps_cloud_tier")
        val STEAM_CLOUD_TIER = stringPreferencesKey("steam_cloud_tier")
        val STEAM_HANDLE = stringPreferencesKey("steam_account_handle")
        val STEAM_DISPLAY_NAME = stringPreferencesKey("steam_display_name")
        val STEAM_ID64 = stringPreferencesKey("steam_id64")
        val STEAM_AVATAR_URL = stringPreferencesKey("steam_avatar_url")
        val STEAM_ONLINE_STATE = stringPreferencesKey("steam_online_state")
        val PSN_HANDLE = stringPreferencesKey("psn_handle")
        val PSN_REGION = stringPreferencesKey("psn_region")
        val PS_CONSOLE_TYPE = stringPreferencesKey("ps_console_type")
        val REMOTE_HOST_IP = stringPreferencesKey("remote_host_ip")
        val FAVORITE_GAME_IDS = stringSetPreferencesKey("favorite_game_ids")
    }

    val settingsFlow: Flow<PerformanceSettings> = context.cloudPlayDataStore.data.map { prefs ->
        val profile = prefs[Keys.PERF_PROFILE]?.let { raw ->
            PerformanceProfile.entries.firstOrNull { it.name == raw }
        } ?: PerformanceProfile.BALANCED

        val codec = prefs[Keys.VIDEO_CODEC]?.let { raw ->
            VideoCodec.entries.firstOrNull { it.name == raw }
        } ?: VideoCodec.HEVC

        val layout = prefs[Keys.CONTROLLER_LAYOUT]?.let { raw ->
            ControllerLayoutPreset.entries.firstOrNull { it.name == raw }
        } ?: ControllerLayoutPreset.STANDARD

        val psTier = prefs[Keys.PS_CLOUD_TIER]?.let { raw ->
            PsCloudTier.entries.firstOrNull { it.name == raw }
        } ?: PsCloudTier.PS_PLUS_PREMIUM

        val steamTier = prefs[Keys.STEAM_CLOUD_TIER]?.let { raw ->
            SteamCloudTier.entries.firstOrNull { it.name == raw }
        } ?: SteamCloudTier.STEAM_LINK_FREE

        val psnRegion = prefs[Keys.PSN_REGION]?.let { raw ->
            PsnRegion.entries.firstOrNull { it.name == raw }
        } ?: PsnRegion.EU

        val psConsole = prefs[Keys.PS_CONSOLE_TYPE]?.let { raw ->
            PsConsoleType.entries.firstOrNull { it.name == raw }
        } ?: PsConsoleType.PS5

        PerformanceSettings(
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS] ?: true,
            showFpsOverlay = prefs[Keys.SHOW_FPS_OVERLAY] ?: true,
            performanceProfile = profile,
            targetFps = prefs[Keys.TARGET_FPS] ?: profile.recommendedFps,
            resolutionLabel = prefs[Keys.RESOLUTION] ?: profile.recommendedResolution,
            bitrateMbps = prefs[Keys.BITRATE_MBPS] ?: profile.recommendedBitrate,
            videoCodec = codec,
            lowLatencyBoost = prefs[Keys.LOW_LATENCY_BOOST] ?: true,
            hardwareDecoder = prefs[Keys.HARDWARE_DECODER] ?: true,
            vibrationHaptics = prefs[Keys.VIBRATION_HAPTICS] ?: true,
            controllerLayout = layout,
            psCloudTier = psTier,
            steamCloudTier = steamTier,
            steamAccountHandle = prefs[Keys.STEAM_HANDLE] ?: "",
            steamDisplayName = prefs[Keys.STEAM_DISPLAY_NAME] ?: "",
            steamId64 = prefs[Keys.STEAM_ID64] ?: "",
            steamAvatarUrl = prefs[Keys.STEAM_AVATAR_URL] ?: "",
            steamOnlineState = prefs[Keys.STEAM_ONLINE_STATE] ?: "",
            psnHandle = prefs[Keys.PSN_HANDLE] ?: "",
            psnRegion = psnRegion,
            psConsoleType = psConsole,
            remoteHostIp = prefs[Keys.REMOTE_HOST_IP] ?: "",
        )
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.cloudPlayDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_GAME_IDS] ?: setOf("ps_spiderman_2", "steam_1091500")
    }

    suspend fun setLiquidGlass(enabled: Boolean) {
        context.cloudPlayDataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
    }

    suspend fun setShowFpsOverlay(enabled: Boolean) {
        context.cloudPlayDataStore.edit { it[Keys.SHOW_FPS_OVERLAY] = enabled }
    }

    suspend fun applyPerformanceProfile(profile: PerformanceProfile) {
        context.cloudPlayDataStore.edit {
            it[Keys.PERF_PROFILE] = profile.name
            it[Keys.TARGET_FPS] = profile.recommendedFps
            it[Keys.RESOLUTION] = profile.recommendedResolution
            it[Keys.BITRATE_MBPS] = profile.recommendedBitrate
        }
    }

    suspend fun setTargetFps(fps: Int) {
        context.cloudPlayDataStore.edit { it[Keys.TARGET_FPS] = fps }
    }

    suspend fun setResolution(resolution: String) {
        context.cloudPlayDataStore.edit { it[Keys.RESOLUTION] = resolution }
    }

    suspend fun setBitrateMbps(bitrate: Int) {
        context.cloudPlayDataStore.edit { it[Keys.BITRATE_MBPS] = bitrate }
    }

    suspend fun setVideoCodec(codec: VideoCodec) {
        context.cloudPlayDataStore.edit { it[Keys.VIDEO_CODEC] = codec.name }
    }

    suspend fun setLowLatencyBoost(enabled: Boolean) {
        context.cloudPlayDataStore.edit { it[Keys.LOW_LATENCY_BOOST] = enabled }
    }

    suspend fun setHardwareDecoder(enabled: Boolean) {
        context.cloudPlayDataStore.edit { it[Keys.HARDWARE_DECODER] = enabled }
    }

    suspend fun setVibrationHaptics(enabled: Boolean) {
        context.cloudPlayDataStore.edit { it[Keys.VIBRATION_HAPTICS] = enabled }
    }

    suspend fun setControllerLayout(layout: ControllerLayoutPreset) {
        context.cloudPlayDataStore.edit { it[Keys.CONTROLLER_LAYOUT] = layout.name }
    }

    suspend fun setPsCloudTier(tier: PsCloudTier) {
        context.cloudPlayDataStore.edit { it[Keys.PS_CLOUD_TIER] = tier.name }
    }

    suspend fun setSteamCloudTier(tier: SteamCloudTier) {
        context.cloudPlayDataStore.edit { it[Keys.STEAM_CLOUD_TIER] = tier.name }
    }

    suspend fun saveSteamProfile(handle: String, info: SteamProfileInfo?) {
        context.cloudPlayDataStore.edit {
            it[Keys.STEAM_HANDLE] = handle.trim()
            it[Keys.STEAM_DISPLAY_NAME] = info?.personaName ?: handle.trim()
            it[Keys.STEAM_ID64] = info?.steamId64 ?: ""
            it[Keys.STEAM_AVATAR_URL] = info?.avatarUrl ?: ""
            it[Keys.STEAM_ONLINE_STATE] = info?.onlineState ?: ""
        }
    }

    suspend fun disconnectSteamAccount() {
        context.cloudPlayDataStore.edit {
            it[Keys.STEAM_HANDLE] = ""
            it[Keys.STEAM_DISPLAY_NAME] = ""
            it[Keys.STEAM_ID64] = ""
            it[Keys.STEAM_AVATAR_URL] = ""
            it[Keys.STEAM_ONLINE_STATE] = ""
        }
    }

    suspend fun savePsnAccount(
        onlineId: String,
        region: PsnRegion,
        consoleType: PsConsoleType,
        remoteHostIp: String,
    ) {
        context.cloudPlayDataStore.edit {
            it[Keys.PSN_HANDLE] = onlineId.trim()
            it[Keys.PSN_REGION] = region.name
            it[Keys.PS_CONSOLE_TYPE] = consoleType.name
            it[Keys.REMOTE_HOST_IP] = remoteHostIp.trim()
        }
    }

    suspend fun disconnectPsnAccount() {
        context.cloudPlayDataStore.edit {
            it[Keys.PSN_HANDLE] = ""
            it[Keys.REMOTE_HOST_IP] = ""
        }
    }

    suspend fun updateAccountLinks(steamHandle: String, psnHandle: String, remoteHostIp: String) {
        context.cloudPlayDataStore.edit {
            it[Keys.STEAM_HANDLE] = steamHandle.trim()
            if (steamHandle.trim().isEmpty()) {
                it[Keys.STEAM_DISPLAY_NAME] = ""
                it[Keys.STEAM_ID64] = ""
                it[Keys.STEAM_AVATAR_URL] = ""
                it[Keys.STEAM_ONLINE_STATE] = ""
            } else if ((it[Keys.STEAM_DISPLAY_NAME] ?: "").isBlank()) {
                it[Keys.STEAM_DISPLAY_NAME] = steamHandle.trim()
            }
            it[Keys.PSN_HANDLE] = psnHandle.trim()
            it[Keys.REMOTE_HOST_IP] = remoteHostIp.trim()
        }
    }

    suspend fun toggleFavorite(gameId: String) {
        context.cloudPlayDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_GAME_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(gameId)) {
                current.remove(gameId)
            }
            prefs[Keys.FAVORITE_GAME_IDS] = current
        }
    }
}
