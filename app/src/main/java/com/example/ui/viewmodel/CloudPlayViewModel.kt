package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CloudGame
import com.example.data.model.CloudProvider
import com.example.data.model.ControllerLayoutPreset
import com.example.data.model.GamePlatform
import com.example.data.model.LiveTelemetry
import com.example.data.model.PerformanceProfile
import com.example.data.model.PerformanceSettings
import com.example.data.model.PsConsoleType
import com.example.data.model.PsnRegion
import com.example.data.model.VideoCodec
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.CloudGameRepository
import com.example.data.telemetry.CloudLauncherHelper
import com.example.data.telemetry.SystemTelemetryMonitor
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CloudPlayUiState(
    val settings: PerformanceSettings = PerformanceSettings(),
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val selectedPlatform: GamePlatform = GamePlatform.ALL,
    val searchQuery: String = "",
    val playStationGames: List<CloudGame> = emptyList(),
    val steamGames: List<CloudGame> = emptyList(),
    val mySteamGames: List<CloudGame> = emptyList(),
    val searchResults: List<CloudGame> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoadingCatalog: Boolean = true,
    val isSearchingSteam: Boolean = false,
    val isSyncingSteamAccount: Boolean = false,
    val steamAccountError: String? = null,
    val isAccountsSheetVisible: Boolean = false,
    val steamCatalogSourceLabel: String = "Syncing Steam Store...",
    val selectedGameForDetail: CloudGame? = null,
    val activeStreamGame: CloudGame? = null,
    val activeStreamProvider: CloudProvider? = null,
    val statusBannerMessage: String? = null,
) {
    val allGames: List<CloudGame>
        get() = (playStationGames + mySteamGames + steamGames)
            .distinctBy { it.steamAppId ?: it.id }
            .map { game ->
                game.copy(isFavorite = favoriteIds.contains(game.id))
            }

    val filteredGames: List<CloudGame>
        get() {
            val base = if (searchQuery.isNotBlank() && searchResults.isNotEmpty()) {
                val psMatches = playStationGames.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                        it.genre.contains(searchQuery, ignoreCase = true)
                }
                (psMatches + searchResults).distinctBy { it.id }.map {
                    it.copy(isFavorite = favoriteIds.contains(it.id))
                }
            } else if (searchQuery.isNotBlank()) {
                allGames.filter {
                    it.title.contains(searchQuery, ignoreCase = true) ||
                        it.genre.contains(searchQuery, ignoreCase = true)
                }
            } else {
                allGames
            }

            return when (selectedPlatform) {
                GamePlatform.ALL -> base
                GamePlatform.PLAYSTATION -> base.filter { it.platform == GamePlatform.PLAYSTATION }
                GamePlatform.STEAM -> base.filter { it.platform == GamePlatform.STEAM }
            }
        }

    val featuredHeroGames: List<CloudGame>
        get() = when (selectedPlatform) {
            GamePlatform.ALL -> (playStationGames.take(3) + steamGames.take(3))
            GamePlatform.PLAYSTATION -> playStationGames.take(5)
            GamePlatform.STEAM -> steamGames.take(5)
        }.map { it.copy(isFavorite = favoriteIds.contains(it.id)) }
}

class CloudPlayViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsDataStore(application)
    private val repository = CloudGameRepository()
    private val telemetryMonitor = SystemTelemetryMonitor(application)

    private val _telemetry = MutableStateFlow(LiveTelemetry())
    private val _selectedPlatform = MutableStateFlow(GamePlatform.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _playStationGames = MutableStateFlow(repository.getPlayStationCatalog())
    private val _steamGames = MutableStateFlow(repository.getFallbackSteamCatalog())
    private val _mySteamGames = MutableStateFlow<List<CloudGame>>(emptyList())
    private val _searchResults = MutableStateFlow<List<CloudGame>>(emptyList())
    private val _isLoadingCatalog = MutableStateFlow(true)
    private val _isSearchingSteam = MutableStateFlow(false)
    private val _isSyncingSteamAccount = MutableStateFlow(false)
    private val _steamAccountError = MutableStateFlow<String?>(null)
    private val _isAccountsSheetVisible = MutableStateFlow(false)
    private val _steamSourceLabel = MutableStateFlow("Syncing Steam Store...")
    private val _selectedGameForDetail = MutableStateFlow<CloudGame?>(null)
    private val _activeStreamGame = MutableStateFlow<CloudGame?>(null)
    private val _activeStreamProvider = MutableStateFlow<CloudProvider?>(null)
    private val _statusBanner = MutableStateFlow<String?>(null)

    private var searchJob: Job? = null

    val uiState: StateFlow<CloudPlayUiState> = combine(
        settingsStore.settingsFlow,
        settingsStore.favoriteIdsFlow,
        _telemetry,
        _selectedPlatform,
        _searchQuery,
        _playStationGames,
        _steamGames,
        _mySteamGames,
        _searchResults,
        _isLoadingCatalog,
        _isSearchingSteam,
        _isSyncingSteamAccount,
        _steamAccountError,
        _isAccountsSheetVisible,
        _steamSourceLabel,
        _selectedGameForDetail,
        _activeStreamGame,
        _activeStreamProvider,
        _statusBanner,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CloudPlayUiState(
            settings = values[0] as PerformanceSettings,
            favoriteIds = values[1] as Set<String>,
            telemetry = values[2] as LiveTelemetry,
            selectedPlatform = values[3] as GamePlatform,
            searchQuery = values[4] as String,
            playStationGames = values[5] as List<CloudGame>,
            steamGames = values[6] as List<CloudGame>,
            mySteamGames = values[7] as List<CloudGame>,
            searchResults = values[8] as List<CloudGame>,
            isLoadingCatalog = values[9] as Boolean,
            isSearchingSteam = values[10] as Boolean,
            isSyncingSteamAccount = values[11] as Boolean,
            steamAccountError = values[12] as String?,
            isAccountsSheetVisible = values[13] as Boolean,
            steamCatalogSourceLabel = values[14] as String,
            selectedGameForDetail = values[15] as CloudGame?,
            activeStreamGame = values[16] as CloudGame?,
            activeStreamProvider = values[17] as CloudProvider?,
            statusBannerMessage = values[18] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CloudPlayUiState(
            playStationGames = repository.getPlayStationCatalog(),
            steamGames = repository.getFallbackSteamCatalog(),
        ),
    )

    init {
        startTelemetryStreams()
        refreshSteamCatalog()
        runLatencyProbe()
        viewModelScope.launch {
            val saved = settingsStore.settingsFlow.first()
            if (saved.steamAccountHandle.isNotBlank()) {
                syncSteamAccountGamesInternal(saved.steamAccountHandle, showBanner = false)
            }
        }
    }

    private fun startTelemetryStreams() {
        viewModelScope.launch {
            telemetryMonitor.observeFrameRate().collect { (fps, frameMs) ->
                _telemetry.update { it.copy(liveFps = fps, frameTimeMs = frameMs) }
            }
        }

        viewModelScope.launch {
            telemetryMonitor.observeConnectedGamepads().collect { pads ->
                _telemetry.update { it.copy(connectedGamepads = pads) }
            }
        }

        viewModelScope.launch {
            while (true) {
                _telemetry.update { current -> telemetryMonitor.readSnapshotTelemetry(current) }
                delay(4_000)
            }
        }
    }

    fun refreshSteamCatalog() {
        viewModelScope.launch {
            _isLoadingCatalog.value = true
            repository.fetchLiveSteamFeatured()
                .onSuccess { liveGames ->
                    _steamGames.value = liveGames
                    _steamSourceLabel.value = "Live Steam Store (${liveGames.size})"
                }
                .onFailure {
                    _steamGames.value = repository.getFallbackSteamCatalog()
                    _steamSourceLabel.value = "Cached Steam Cloud"
                }
            _isLoadingCatalog.value = false
        }
    }

    fun runLatencyProbe() {
        viewModelScope.launch {
            _telemetry.update { it.copy(isProbingLatency = true) }
            val hostIp = uiState.value.settings.remoteHostIp
            val psnDeferred = async { telemetryMonitor.probeTcpLatencyMs("www.playstation.com", 443) }
            val steamDeferred = async { telemetryMonitor.probeTcpLatencyMs("store.steampowered.com", 443) }
            val gfnDeferred = async { telemetryMonitor.probeTcpLatencyMs("play.geforcenow.com", 443) }
            val customDeferred = async {
                if (hostIp.isNotBlank()) {
                    telemetryMonitor.probeTcpLatencyMs(hostIp, 9295)
                        ?: telemetryMonitor.probeTcpLatencyMs(hostIp, 47989)
                        ?: telemetryMonitor.probeTcpLatencyMs(hostIp, 80)
                } else {
                    null
                }
            }

            _telemetry.update { current ->
                telemetryMonitor.readSnapshotTelemetry(current).copy(
                    psnPingMs = psnDeferred.await(),
                    steamPingMs = steamDeferred.await(),
                    geforcePingMs = gfnDeferred.await(),
                    customHostPingMs = customDeferred.await(),
                    isProbingLatency = false,
                )
            }
        }
    }

    fun selectPlatform(platform: GamePlatform) {
        _selectedPlatform.value = platform
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearchingSteam.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(380)
            _isSearchingSteam.value = true
            repository.searchLiveSteamStore(query)
                .onSuccess { results -> _searchResults.value = results }
                .onFailure { _searchResults.value = emptyList() }
            _isSearchingSteam.value = false
        }
    }

    fun toggleLiquidGlass() {
        viewModelScope.launch {
            val next = !uiState.value.settings.liquidGlassEnabled
            settingsStore.setLiquidGlass(next)
            if (uiState.value.settings.vibrationHaptics) {
                CloudLauncherHelper.triggerHapticPulse(getApplication(), strong = false)
            }
        }
    }

    fun setShowFpsOverlay(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setShowFpsOverlay(enabled) }
    }

    fun applyPerformanceProfile(profile: PerformanceProfile) {
        viewModelScope.launch {
            settingsStore.applyPerformanceProfile(profile)
            if (uiState.value.settings.vibrationHaptics) {
                CloudLauncherHelper.triggerHapticPulse(getApplication(), strong = true)
            }
        }
    }

    fun setTargetFps(fps: Int) {
        viewModelScope.launch { settingsStore.setTargetFps(fps) }
    }

    fun setResolution(resolution: String) {
        viewModelScope.launch { settingsStore.setResolution(resolution) }
    }

    fun setBitrateMbps(bitrate: Int) {
        viewModelScope.launch { settingsStore.setBitrateMbps(bitrate) }
    }

    fun setVideoCodec(codec: VideoCodec) {
        viewModelScope.launch { settingsStore.setVideoCodec(codec) }
    }

    fun setLowLatencyBoost(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setLowLatencyBoost(enabled) }
    }

    fun setHardwareDecoder(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setHardwareDecoder(enabled) }
    }

    fun setVibrationHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setVibrationHaptics(enabled) }
    }

    fun setControllerLayout(layout: ControllerLayoutPreset) {
        viewModelScope.launch { settingsStore.setControllerLayout(layout) }
    }

    fun setPsCloudTier(tier: com.example.data.model.PsCloudTier) {
        viewModelScope.launch {
            settingsStore.setPsCloudTier(tier)
            _statusBanner.value = "Active PS Cloud Pass: ${tier.title}"
        }
    }

    fun setSteamCloudTier(tier: com.example.data.model.SteamCloudTier) {
        viewModelScope.launch {
            settingsStore.setSteamCloudTier(tier)
            _statusBanner.value = "Active Steam Cloud Rig: ${tier.title}"
        }
    }

    fun openAccountsSheet() {
        _steamAccountError.value = null
        _isAccountsSheetVisible.value = true
    }

    fun dismissAccountsSheet() {
        _isAccountsSheetVisible.value = false
    }

    fun connectSteamAccount(handleOrId: String) {
        val clean = handleOrId.trim()
        if (clean.isEmpty()) {
            _steamAccountError.value = "Enter a Steam Vanity ID, SteamID64, or profile URL"
            return
        }
        viewModelScope.launch {
            syncSteamAccountGamesInternal(clean, showBanner = true)
        }
    }

    private suspend fun syncSteamAccountGamesInternal(handleOrId: String, showBanner: Boolean) {
        _isSyncingSteamAccount.value = true
        _steamAccountError.value = null
        val profileResult = repository.fetchSteamCommunityProfile(handleOrId)
        val gamesResult = repository.fetchSteamAccountGames(handleOrId)

        profileResult.onSuccess { profile ->
            settingsStore.saveSteamProfile(handleOrId, profile)
            val owned = gamesResult.getOrDefault(emptyList())
            _mySteamGames.value = owned
            if (showBanner) {
                _statusBanner.value = if (owned.isNotEmpty()) {
                    "Steam linked: ${profile.personaName} • ${owned.size} games synced"
                } else {
                    "Steam linked: ${profile.personaName} (Set Steam Game Details to Public to sync full library)"
                }
            }
        }.onFailure { err ->
            val owned = gamesResult.getOrDefault(emptyList())
            if (owned.isNotEmpty()) {
                settingsStore.saveSteamProfile(handleOrId, null)
                _mySteamGames.value = owned
                if (showBanner) {
                    _statusBanner.value = "Synced ${owned.size} games from Steam account"
                }
            } else {
                _steamAccountError.value = err.message ?: "Could not find Steam profile"
            }
        }
        _isSyncingSteamAccount.value = false
    }

    fun disconnectSteamAccount() {
        viewModelScope.launch {
            settingsStore.disconnectSteamAccount()
            _mySteamGames.value = emptyList()
            _steamAccountError.value = null
            _statusBanner.value = "Steam account disconnected"
        }
    }

    fun connectPsnAccount(
        onlineId: String,
        region: PsnRegion,
        consoleType: PsConsoleType,
        remoteHostIp: String,
    ) {
        val clean = onlineId.trim()
        if (clean.isEmpty()) {
            _statusBanner.value = "Enter your PlayStation Online ID (PSN)"
            return
        }
        viewModelScope.launch {
            settingsStore.savePsnAccount(clean, region, consoleType, remoteHostIp)
            _statusBanner.value = "PlayStation linked: $clean (${consoleType.label})"
            if (remoteHostIp.isNotBlank()) {
                runLatencyProbe()
            }
        }
    }

    fun disconnectPsnAccount() {
        viewModelScope.launch {
            settingsStore.disconnectPsnAccount()
            _statusBanner.value = "PlayStation account disconnected"
        }
    }

    fun saveAccountLinks(steamHandle: String, psnHandle: String, remoteHostIp: String) {
        viewModelScope.launch {
            settingsStore.updateAccountLinks(steamHandle, psnHandle, remoteHostIp)
            if (steamHandle.isNotBlank()) {
                syncSteamAccountGamesInternal(steamHandle, showBanner = true)
            } else {
                _mySteamGames.value = emptyList()
                _statusBanner.value = "Saved PlayStation & Steam rig configuration"
            }
            runLatencyProbe()
        }
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch { settingsStore.toggleFavorite(gameId) }
    }

    fun openGameDetail(game: CloudGame) {
        _selectedGameForDetail.value = game
    }

    fun dismissGameDetail() {
        _selectedGameForDetail.value = null
    }

    fun launchExternalProvider(game: CloudGame, provider: CloudProvider) {
        val message = CloudLauncherHelper.launchProviderOrWeb(
            context = getApplication(),
            provider = provider,
            steamAppId = game.steamAppId,
        )
        _statusBanner.value = message
    }

    fun startInAppCloudDeck(game: CloudGame, provider: CloudProvider) {
        _selectedGameForDetail.value = null
        _activeStreamGame.value = game
        _activeStreamProvider.value = provider
    }

    fun stopInAppCloudDeck() {
        _activeStreamGame.value = null
        _activeStreamProvider.value = null
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }
}
