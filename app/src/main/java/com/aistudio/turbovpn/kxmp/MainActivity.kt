package com.aistudio.turbovpn.kxmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.ServerFilterTab
import com.example.model.TrafficGraphFilter
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.DaniVpnTheme
import com.example.viewmodel.DaniVpnUiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var uiState by remember { mutableStateOf(DaniVpnUiState()) }

            DaniVpnTheme(themePreset = uiState.selectedThemePreset) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        uiState = uiState,
                        onToggleConnect = {
                            val nextStatus = when (uiState.connectionStatus) {
                                ConnectionStatus.DISCONNECTED -> ConnectionStatus.CONNECTED
                                ConnectionStatus.CONNECTING -> ConnectionStatus.CONNECTED
                                ConnectionStatus.CONNECTED -> ConnectionStatus.DISCONNECTED
                            }
                            uiState = uiState.copy(connectionStatus = nextStatus)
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
                        onFetchSubscriptionServers = {},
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
                            uiState = uiState.copy(
                                selectedServerId = fastest.id,
                                activeServerConfig = fastest.config,
                                connectionStatus = ConnectionStatus.CONNECTED,
                                isServerSheetVisible = false
                            )
                        },
                        onQuickSelectBestServer = {
                            val fastest = uiState.fastestFreeServer
                            uiState = uiState.copy(
                                selectedServerId = fastest.id,
                                activeServerConfig = fastest.config
                            )
                        },
                        onRefreshServers = {},
                        onTestServerPing = { _ -> },
                        onDismissAnnouncement = {
                            uiState = uiState.copy(isAnnouncementVisible = false)
                        },
                        onRestoreAnnouncement = {
                            uiState = uiState.copy(isAnnouncementVisible = true)
                        },
                        onRunQuickSpeedTest = {},
                        onOpenSpeedTestDashboard = {},
                        onShareClick = {},
                        onOpenSettings = {},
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
                            uiState = uiState.copy(soundEffectsEnabled = enabled)
                        },
                        onSoundVolumeChange = { vol ->
                            uiState = uiState.copy(soundVolume = vol)
                        },
                        onTestSoundEffect = {}
                    )
                }
            }
        }
    }
}
