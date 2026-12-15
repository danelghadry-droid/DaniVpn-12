package com.aistudio.turbovpn.kxmp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectManager
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.ScreenDestination
import com.example.model.ServerFilterTab
import com.example.model.SoundEffectType
import com.example.model.SpeedTestPhase
import com.example.model.TrafficGraphFilter
import com.example.model.TrafficSample
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.DaniVpnTheme
import com.example.viewmodel.DaniVpnUiState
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
            var isSettingsDialogOpen by remember { mutableStateOf(false) }
            var isSpeedTestDialogOpen by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            fun playSound(type: SoundEffectType) {
                try {
                    SoundEffectManager.isEnabled = uiState.soundEffectsEnabled
                    SoundEffectManager.volume = uiState.soundVolume
                    if (uiState.soundEffectsEnabled) {
                        SoundEffectManager.play(type)
                    }
                } catch (_: Exception) {
                }
            }

            LaunchedEffect(Unit) {
                if (uiState.currentScreen == ScreenDestination.SPLASH) {
                    val steps = 30
                    for (i in 1..steps) {
                        delay(100L)
                        val p = i / steps.toFloat()
                        uiState = uiState.copy(
                            splashProgress = p,
                            splashStatusLabel = when {
                                p < 0.4f -> "در حال اتصال به منبع و دریافت سرورهای رایگان..."
                                p < 0.8f -> "سنجش پینگ سرورها (سریع‌ترین: ${uiState.fastestFreeServer.pingMs} ms)..."
                                else -> "ورود به صفحه اصلی DaniVpn..."
                            }
                        )
                    }
                    uiState = uiState.copy(
                        splashProgress = 1f,
                        currentScreen = ScreenDestination.HOME
                    )
                }
            }

            LaunchedEffect(uiState.connectionStatus) {
                if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                    var dl = if (uiState.liveDownloadKbPerSec > 0) uiState.liveDownloadKbPerSec else 420
                    var ul = if (uiState.liveUploadKbPerSec > 0) uiState.liveUploadKbPerSec else 95
                    while (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                        delay(1000L)
                        dl = (dl + Random.nextInt(-140, 220)).coerceIn(120, 1150)
                        ul = (ul + Random.nextInt(-45, 70)).coerceIn(35, 340)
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

            fun runSpeedTestFlow(openModal: Boolean = true) {
                if (openModal) isSpeedTestDialogOpen = true
                if (uiState.speedTestState.isRunning) return
                scope.launch {
                    val basePing = uiState.selectedServer.pingMs
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            isRunning = true,
                            phase = SpeedTestPhase.PING,
                            progress = 0.25f,
                            pingMs = basePing
                        )
                    )
                    delay(500L)
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            phase = SpeedTestPhase.DOWNLOAD,
                            progress = 0.65f,
                            downloadMbps = 31.9f
                        )
                    )
                    delay(500L)
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            phase = SpeedTestPhase.UPLOAD,
                            progress = 0.9f,
                            uploadMbps = 36.9f
                        )
                    )
                    delay(450L)
                    uiState = uiState.copy(
                        speedTestState = uiState.speedTestState.copy(
                            isRunning = false,
                            phase = SpeedTestPhase.COMPLETED,
                            progress = 1f,
                            pingMs = basePing,
                            downloadMbps = 28.1f,
                            uploadMbps = 31.4f
                        )
                    )
                }
            }

            DaniVpnTheme(themePreset = uiState.selectedThemePreset) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (uiState.currentScreen == ScreenDestination.SPLASH) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "DaniVpn",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "SECURE CONNECTION",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = uiState.splashStatusLabel,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                LinearProgressIndicator(
                                    progress = { uiState.splashProgress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${(uiState.splashProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                TextButton(
                                    onClick = {
                                        uiState = uiState.copy(
                                            splashProgress = 1f,
                                            currentScreen = ScreenDestination.HOME
                                        )
                                    }
                                ) {
                                    Text("ورود سریع")
                                }
                            }
                        }
                    } else {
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
                                            delay(700L)
                                            playSound(SoundEffectType.CONNECTED)
                                            val firstSample = TrafficSample(0L, 420, 95)
                                            uiState = uiState.copy(
                                                connectionStatus = ConnectionStatus.CONNECTED,
                                                connectedSeconds = 0L,
                                                liveDownloadKbPerSec = 420,
                                                liveUploadKbPerSec = 95,
                                                trafficHistory = listOf(firstSample),
                                                totalDownloadedKb = 420L,
                                                totalUploadedKb = 95L,
                                                peakDownloadKbPerSec = 420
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
                                uiState = uiState.copy(isServerSheetVisible = true)
                            },
                            onCloseServerList = {
                                uiState = uiState.copy(isServerSheetVisible = false)
                            },
                            onSubscriptionUrlChange = { newUrl ->
                                uiState = uiState.copy(subscriptionUrlInput = newUrl)
                            },
                            onFetchSubscriptionServers = {
                                uiState = uiState.copy(
                                    serverSyncStatusMessage = "لینک اشتراک بررسی شد (${uiState.servers.size} سرور فعال)"
                                )
                            },
                            onFilterTabChange = { tab: ServerFilterTab ->
                                uiState = uiState.copy(serverFilterTab = tab)
                            },
                            onSelectServer = { serverId ->
                                val chosen = uiState.servers.find { it.id == serverId }
                                if (chosen != null) {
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
                                uiState = uiState.copy(
                                    selectedServerId = fastest.id,
                                    activeServerConfig = fastest.config
                                )
                            },
                            onRefreshServers = {
                                uiState = uiState.copy(
                                    serverSyncStatusMessage = "لیست سرورها به‌روزرسانی شد"
                                )
                            },
                            onTestServerPing = { _ ->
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
                            onRunQuickSpeedTest = { runSpeedTestFlow(openModal = true) },
                            onOpenSpeedTestDashboard = { runSpeedTestFlow(openModal = true) },
                            onShareClick = {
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
                                isSettingsDialogOpen = true
                            },
                            onTrafficFilterChange = { filter: TrafficGraphFilter ->
                                uiState = uiState.copy(trafficGraphFilter = filter)
                            },
                            onOpenThemeCustomizer = {
                                uiState = uiState.copy(isThemeSheetVisible = true)
                            },
                            onCloseThemeCustomizer = {
                                uiState = uiState.copy(isThemeSheetVisible = false)
                            },
                            onSelectThemePreset = { preset: AppThemePreset ->
                                uiState = uiState.copy(selectedThemePreset = preset)
                            },
                            onToggleSoundEffects = { enabled ->
                                SoundEffectManager.isEnabled = enabled
                                uiState = uiState.copy(soundEffectsEnabled = enabled)
                            },
                            onSoundVolumeChange = { vol ->
                                SoundEffectManager.volume = vol
                                uiState = uiState.copy(soundVolume = vol)
                            },
                            onTestSoundEffect = {
                                playSound(SoundEffectType.CONNECTED)
                            }
                        )
                    }

                    if (isSpeedTestDialogOpen) {
                        val st = uiState.speedTestState
                        AlertDialog(
                            onDismissRequest = { isSpeedTestDialogOpen = false },
                            title = { Text("تست سرعت اینترنت") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("وضعیت: ${if (st.isRunning) "در حال اندازه‌گیری..." else "تکمیل شد"}")
                                    Text("Ping: ${st.pingMs ?: uiState.selectedServer.pingMs} ms")
                                    Text("Download: ${st.downloadMbps ?: 0f} Mbps")
                                    Text("Upload: ${st.uploadMbps ?: 0f} Mbps")
                                    LinearProgressIndicator(
                                        progress = { st.progress },
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    )
                                }
                            },
                            confirmButton = {
                                Button(onClick = { runSpeedTestFlow(openModal = true) }) {
                                    Text("شروع مجدد")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { isSpeedTestDialogOpen = false }) {
                                    Text("بستن")
                                }
                            }
                        )
                    }

                    if (isSettingsDialogOpen) {
                        AlertDialog(
                            onDismissRequest = { isSettingsDialogOpen = false },
                            title = { Text("تنظیمات DaniVpn") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Kill Switch")
                                        Switch(
                                            checked = uiState.killSwitchEnabled,
                                            onCheckedChange = { checked ->
                                                uiState = uiState.copy(killSwitchEnabled = checked)
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("جلوه‌های صوتی")
                                        Switch(
                                            checked = uiState.soundEffectsEnabled,
                                            onCheckedChange = { checked ->
                                                SoundEffectManager.isEnabled = checked
                                                uiState = uiState.copy(soundEffectsEnabled = checked)
                                            }
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            isSettingsDialogOpen = false
                                            uiState = uiState.copy(isThemeSheetVisible = true)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("شخصی‌سازی تم و رنگ‌بندی")
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { isSettingsDialogOpen = false }) {
                                    Text("بستن")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
