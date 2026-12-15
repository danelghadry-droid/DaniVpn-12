package com.aistudio.turbovpn.kxmp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.audio.SoundEffectManager
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.InfoDialogType
import com.example.model.ScreenDestination
import com.example.model.ServerFilterTab
import com.example.model.SoundEffectType
import com.example.model.SpeedTestPhase
import com.example.model.TrafficGraphFilter
import com.example.model.TrafficSample
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.DaniVpnTheme
import com.example.viewmodel.DaniVpnUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var uiState by remember {
                mutableStateOf(
                    DaniVpnUiState(
                        currentScreen = ScreenDestination.SPLASH,
                        splashProgress = 0f,
                        splashStatusLabel = "در حال دریافت لیست سرورهای رایگان..."
                    )
                )
            }
            val scope = rememberCoroutineScope()
            var speedTestJob by remember { mutableStateOf<Job?>(null) }

            fun playSound(type: SoundEffectType, forcePlay: Boolean = false) {
                try {
                    SoundEffectManager.isEnabled = uiState.soundEffectsEnabled
                    SoundEffectManager.volume = uiState.soundVolume
                    SoundEffectManager.play(type, forcePlay = forcePlay)
                } catch (_: Exception) {
                }
            }

            fun stopSpeedTestFlow() {
                speedTestJob?.cancel()
                speedTestJob = null
                uiState = uiState.copy(
                    speedTestState = uiState.speedTestState.copy(
                        isRunning = false,
                        phase = SpeedTestPhase.IDLE,
                        liveSpeedMbps = 0f,
                        stageLabel = "تست متوقف شد"
                    )
                )
            }

            fun startSpeedTestFlow() {
                speedTestJob?.cancel()
                val basePing = uiState.selectedServer.pingMs.coerceAtLeast(15)
                val edgeLabel = "${uiState.selectedServer.serverName} • ${uiState.selectedServer.countryCode}"

                speedTestJob = scope.launch {
                    val samples = mutableListOf<Float>()
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            isRunning = true,
                            phase = SpeedTestPhase.PING,
                            progress = 0.15f,
                            liveSpeedMbps = 0f,
                            peakSpeedMbps = 0f,
                            pingMs = null,
                            jitterMs = null,
                            downloadMbps = null,
                            uploadMbps = null,
                            errorMessage = null,
                            testedServerLabel = edgeLabel,
                            stageLabel = "در حال سنجش پینگ و جیتر سرور...",
                            speedSamples = emptyList()
                        )
                    )
                    delay(650L)

                    val jitter = Random.nextInt(4, 18)
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            phase = SpeedTestPhase.DOWNLOAD,
                            progress = 0.35f,
                            pingMs = basePing,
                            jitterMs = jitter,
                            stageLabel = "در حال سنجش سرعت دانلود..."
                        )
                    )

                    var peak = 0f
                    for (i in 1..6) {
                        delay(260L)
                        val dlInstant = (22f + Random.nextFloat() * 38f)
                        peak = maxOf(peak, dlInstant)
                        samples.add(dlInstant)
                        uiState = uiState.copy(
                            speedTestState = uiState.speedTestState.copy(
                                progress = 0.35f + (i / 6f) * 0.35f,
                                liveSpeedMbps = dlInstant,
                                peakSpeedMbps = peak,
                                downloadMbps = dlInstant,
                                speedSamples = samples.toList()
                            )
                        )
                    }

                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            phase = SpeedTestPhase.UPLOAD,
                            progress = 0.72f,
                            stageLabel = "در حال سنجش سرعت آپلود..."
                        )
                    )

                    var finalUp = 0f
                    for (i in 1..5) {
                        delay(250L)
                        val ulInstant = (12f + Random.nextFloat() * 24f)
                        finalUp = ulInstant
                        peak = maxOf(peak, ulInstant)
                        samples.add(ulInstant)
                        uiState = uiState.copy(
                            speedTestState = uiState.speedTestState.copy(
                                progress = 0.72f + (i / 5f) * 0.28f,
                                liveSpeedMbps = ulInstant,
                                peakSpeedMbps = peak,
                                uploadMbps = ulInstant,
                                speedSamples = samples.toList()
                            )
                        )
                    }

                    playSound(SoundEffectType.SPEED_TEST_COMPLETE)
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            isRunning = false,
                            phase = SpeedTestPhase.COMPLETED,
                            progress = 1f,
                            liveSpeedMbps = 0f,
                            peakSpeedMbps = peak,
                            pingMs = basePing,
                            jitterMs = jitter,
                            uploadMbps = finalUp,
                            stageLabel = "تست سرعت با موفقیت تکمیل شد",
                            speedSamples = samples.toList()
                        )
                    )
                }
            }

            // Splash motion sequence
            LaunchedEffect(Unit) {
                if (uiState.currentScreen == ScreenDestination.SPLASH) {
                    val totalSteps = 45
                    for (step in 1..totalSteps) {
                        delay(100L)
                        val p = step / totalSteps.toFloat()
                        uiState = uiState.copy(
                            splashProgress = p,
                            splashStatusLabel = when {
                                p < 0.35f -> "در حال اتصال به منبع و دریافت سرورهای رایگان..."
                                p < 0.75f -> "سنجش پینگ سرورها (سریع‌ترین: ${uiState.fastestFreeServer.pingMs} ms)..."
                                else -> "آماده‌سازی محیط امن DaniVpn..."
                            }
                        )
                    }
                    uiState = uiState.copy(
                        splashProgress = 1f,
                        currentScreen = ScreenDestination.HOME
                    )
                }
            }

            // Live traffic telemetry & graph updater when connected
            LaunchedEffect(uiState.connectionStatus) {
                if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                    var dl = if (uiState.liveDownloadKbPerSec > 0) uiState.liveDownloadKbPerSec else 480
                    var ul = if (uiState.liveUploadKbPerSec > 0) uiState.liveUploadKbPerSec else 110
                    while (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                        delay(1000L)
                        dl = (dl + Random.nextInt(-160, 260)).coerceIn(140, 1250)
                        ul = (ul + Random.nextInt(-50, 85)).coerceIn(40, 360)
                        val nextSec = uiState.connectedSeconds + 1L
                        val sample = TrafficSample(
                            timestampSec = nextSec,
                            downloadKbPerSec = dl,
                            uploadKbPerSec = ul
                        )
                        val nextHistory = (uiState.trafficHistory + sample).takeLast(30)
                        val nextPeak = maxOf(uiState.peakDownloadKbPerSec, dl)
                        uiState = uiState.copy(
                            connectedSeconds = nextSec,
                            liveDownloadKbPerSec = dl,
                            liveUploadKbPerSec = ul,
                            trafficHistory = nextHistory,
                            totalDownloadedKb = uiState.totalDownloadedKb + dl,
                            totalUploadedKb = uiState.totalUploadedKb + ul,
                            peakDownloadKbPerSec = nextPeak
                        )
                    }
                }
            }

            DaniVpnTheme(themePreset = uiState.selectedThemePreset) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (uiState.currentScreen) {
                        ScreenDestination.SPLASH -> {
                            SplashScreen(
                                progress = uiState.splashProgress,
                                statusLabel = uiState.splashStatusLabel
                            )
                        }

                        ScreenDestination.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onToggleConnect = {
                                    when (uiState.connectionStatus) {
                                        ConnectionStatus.DISCONNECTED -> {
                                            playSound(SoundEffectType.CONNECT_START)
                                            uiState = uiState.copy(
                                                connectionStatus = ConnectionStatus.CONNECTING
                                            )
                                            scope.launch {
                                                delay(750L)
                                                playSound(SoundEffectType.CONNECTED)
                                                val firstSample = TrafficSample(0L, 480, 110)
                                                uiState = uiState.copy(
                                                    connectionStatus = ConnectionStatus.CONNECTED,
                                                    connectedSeconds = 0L,
                                                    liveDownloadKbPerSec = 480,
                                                    liveUploadKbPerSec = 110,
                                                    trafficHistory = listOf(firstSample),
                                                    totalDownloadedKb = 480L,
                                                    totalUploadedKb = 110L,
                                                    peakDownloadKbPerSec = 480
                                                )
                                            }
                                        }
                                        ConnectionStatus.CONNECTING,
                                        ConnectionStatus.CONNECTED -> {
                                            playSound(SoundEffectType.DISCONNECTED)
                                            uiState = uiState.copy(
                                                connectionStatus = ConnectionStatus.DISCONNECTED,
                                                connectedSeconds = 0L,
                                                liveDownloadKbPerSec = 0,
                                                liveUploadKbPerSec = 0
                                            )
                                        }
                                    }
                                },
                                onOpenServerList = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(isServerSheetVisible = true)
                                },
                                onCloseServerList = {
                                    uiState = uiState.copy(isServerSheetVisible = false)
                                },
                                onSubscriptionUrlChange = { newUrl ->
                                    uiState = uiState.copy(subscriptionUrlInput = newUrl)
                                },
                                onFetchSubscriptionServers = {
                                    playSound(SoundEffectType.SERVER_SELECT)
                                    uiState = uiState.copy(
                                        serverSyncStatusMessage = "لینک اشتراک بررسی شد (${uiState.servers.size} سرور فعال)"
                                    )
                                },
                                onFilterTabChange = { tab: ServerFilterTab ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(serverFilterTab = tab)
                                },
                                onSelectServer = { serverId ->
                                    val chosen = uiState.servers.find { it.id == serverId }
                                    if (chosen != null) {
                                        playSound(SoundEffectType.SERVER_SELECT)
                                        uiState = uiState.copy(
                                            selectedServerId = chosen.id,
                                            activeServerConfig = chosen.config,
                                            isServerSheetVisible = false
                                        )
                                    }
                                },
                                onAutoConnectFastestServer = {
                                    val fastest = uiState.fastestFreeServer
                                    playSound(SoundEffectType.CONNECT_START)
                                    uiState = uiState.copy(
                                        selectedServerId = fastest.id,
                                        activeServerConfig = fastest.config,
                                        connectionStatus = ConnectionStatus.CONNECTED,
                                        isServerSheetVisible = false
                                    )
                                    playSound(SoundEffectType.CONNECTED)
                                },
                                onQuickSelectBestServer = {
                                    val fastest = uiState.fastestFreeServer
                                    playSound(SoundEffectType.SERVER_SELECT)
                                    uiState = uiState.copy(
                                        selectedServerId = fastest.id,
                                        activeServerConfig = fastest.config
                                    )
                                },
                                onRefreshServers = {
                                    playSound(SoundEffectType.SERVER_SELECT)
                                    uiState = uiState.copy(
                                        serverSyncStatusMessage = "لیست سرورها به‌روزرسانی شد"
                                    )
                                },
                                onTestServerPing = { _ ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(
                                        announcementMessage = "پینگ سرور ${uiState.selectedServer.serverName}: ${uiState.selectedServer.pingMs} ms"
                                    )
                                },
                                onDismissAnnouncement = {
                                    uiState = uiState.copy(isAnnouncementVisible = false)
                                },
                                onRestoreAnnouncement = {
                                    uiState = uiState.copy(isAnnouncementVisible = true)
                                },
                                onRunQuickSpeedTest = {
                                    uiState = uiState.copy(currentScreen = ScreenDestination.SPEED_TEST)
                                    startSpeedTestFlow()
                                },
                                onOpenSpeedTestDashboard = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(currentScreen = ScreenDestination.SPEED_TEST)
                                },
                                onShareClick = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "DaniVpn - سرور انتخاب‌شده: ${uiState.selectedServer.serverName} (${uiState.selectedServer.pingMs} ms)"
                                        )
                                    }
                                    startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری DaniVpn"))
                                },
                                onOpenSettings = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(currentScreen = ScreenDestination.SETTINGS)
                                },
                                onTrafficFilterChange = { filter: TrafficGraphFilter ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(trafficGraphFilter = filter)
                                },
                                onOpenThemeCustomizer = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(isThemeSheetVisible = true)
                                },
                                onCloseThemeCustomizer = {
                                    uiState = uiState.copy(isThemeSheetVisible = false)
                                },
                                onSelectThemePreset = { preset: AppThemePreset ->
                                    playSound(SoundEffectType.THEME_SWITCH)
                                    uiState = uiState.copy(selectedThemePreset = preset)
                                },
                                onToggleSoundEffects = { enabled ->
                                    SoundEffectManager.isEnabled = enabled
                                    uiState = uiState.copy(soundEffectsEnabled = enabled)
                                    if (enabled) playSound(SoundEffectType.UI_CLICK, forcePlay = true)
                                },
                                onSoundVolumeChange = { vol ->
                                    SoundEffectManager.volume = vol
                                    uiState = uiState.copy(soundVolume = vol)
                                },
                                onTestSoundEffect = {
                                    playSound(SoundEffectType.CONNECTED, forcePlay = true)
                                }
                            )
                        }

                        ScreenDestination.SPEED_TEST -> {
                            SpeedTestScreen(
                                uiState = uiState,
                                onBackToHome = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(currentScreen = ScreenDestination.HOME)
                                },
                                onStartSpeedTest = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    startSpeedTestFlow()
                                },
                                onStopSpeedTest = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    stopSpeedTestFlow()
                                }
                            )
                        }

                        ScreenDestination.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onBackToHome = {
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(currentScreen = ScreenDestination.HOME)
                                },
                                onSubscriptionUrlChange = { newUrl ->
                                    uiState = uiState.copy(subscriptionUrlInput = newUrl)
                                },
                                onFetchSubscriptionServers = {
                                    playSound(SoundEffectType.SERVER_SELECT)
                                    uiState = uiState.copy(
                                        serverSyncStatusMessage = "لینک اشتراک بررسی شد (${uiState.servers.size} سرور فعال)"
                                    )
                                },
                                onSelectThemePreset = { preset: AppThemePreset ->
                                    playSound(SoundEffectType.THEME_SWITCH)
                                    uiState = uiState.copy(selectedThemePreset = preset)
                                },
                                onToggleSoundEffects = { enabled ->
                                    SoundEffectManager.isEnabled = enabled
                                    uiState = uiState.copy(soundEffectsEnabled = enabled)
                                    if (enabled) playSound(SoundEffectType.UI_CLICK, forcePlay = true)
                                },
                                onSoundVolumeChange = { vol ->
                                    SoundEffectManager.volume = vol
                                    uiState = uiState.copy(soundVolume = vol)
                                },
                                onTestSoundEffect = {
                                    playSound(SoundEffectType.CONNECTED, forcePlay = true)
                                },
                                onToggleKillSwitch = { enabled ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(killSwitchEnabled = enabled)
                                },
                                onToggleSplitTunneling = { enabled ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(splitTunnelingEnabled = enabled)
                                },
                                onToggleTunnelApp = { appId ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    val updatedApps = uiState.tunnelApps.map { app ->
                                        if (app.id == appId) app.copy(isSelected = !app.isSelected) else app
                                    }
                                    uiState = uiState.copy(tunnelApps = updatedApps)
                                },
                                onSetAllTunnelApps = { selectAll ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    val updatedApps = uiState.tunnelApps.map { app ->
                                        app.copy(isSelected = selectAll)
                                    }
                                    uiState = uiState.copy(tunnelApps = updatedApps)
                                },
                                onOpenInfoDialog = { dialogType: InfoDialogType ->
                                    playSound(SoundEffectType.UI_CLICK)
                                    uiState = uiState.copy(activeInfoDialog = dialogType)
                                },
                                onCloseInfoDialog = {
                                    uiState = uiState.copy(activeInfoDialog = null)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
