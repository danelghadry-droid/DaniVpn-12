package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.ServerFilterTab
import com.example.model.TrafficGraphFilter
import com.example.ui.components.MetallicConnectOrb
import com.example.ui.components.QuickCustomizationSheet
import com.example.ui.components.ServerSelectionSheet
import com.example.ui.components.SpeedStabilitySparkline
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlatinumHighlight
import com.example.viewmodel.DaniVpnUiState
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: DaniVpnUiState,
    onToggleConnect: () -> Unit,
    onOpenServerList: () -> Unit,
    onCloseServerList: () -> Unit,
    onSubscriptionUrlChange: (String) -> Unit,
    onFetchSubscriptionServers: () -> Unit,
    onFilterTabChange: (ServerFilterTab) -> Unit,
    onSelectServer: (String) -> Unit,
    onAutoConnectFastestServer: () -> Unit,
    onQuickSelectBestServer: () -> Unit,
    onRefreshServers: () -> Unit,
    onTestServerPing: (String) -> Unit,
    onDismissAnnouncement: () -> Unit,
    onRestoreAnnouncement: () -> Unit,
    onRunQuickSpeedTest: () -> Unit,
    onOpenSpeedTestDashboard: () -> Unit,
    onShareClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onTrafficFilterChange: (TrafficGraphFilter) -> Unit,
    onOpenThemeCustomizer: () -> Unit,
    onCloseThemeCustomizer: () -> Unit,
    onSelectThemePreset: (AppThemePreset) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onTestSoundEffect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isLight = uiState.selectedThemePreset.name.contains("WHITE", ignoreCase = true) ||
        uiState.selectedThemePreset.name.contains("LIGHT", ignoreCase = true)

    val bgTop = if (isLight) Color(0xFFF8FAFC) else Color(0xFF10132B)
    val bgBottom = if (isLight) Color(0xFFE2E8F0) else Color(0xFF070814)
    val cardBg = if (isLight) Color(0xFFFFFFFF).copy(alpha = 0.96f) else Color(0xFF171B38).copy(alpha = 0.92f)
    val borderCol = if (isLight) Color(0xFFCBD5E1) else Color(0xFF6366F1).copy(alpha = 0.45f)
    val titleColor = if (isLight) Color(0xFF0F172A) else PlatinumHighlight
    val subTextColor = if (isLight) Color(0xFF475569) else Color(0xFFA5B4FC)
    val accentCol = if (isLight) Color(0xFF2563EB) else Color(0xFF818CF8)

    val hours = uiState.connectedSeconds / 3600
    val minutes = (uiState.connectedSeconds % 3600) / 60
    val seconds = uiState.connectedSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val statusTitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> "Ready to connect"
        ConnectionStatus.CONNECTING -> "Connecting..."
        ConnectionStatus.CONNECTED -> "Connected"
    }
    val statusSubtitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> "برای اتصال روی دکمه وسط بزنید"
        ConnectionStatus.CONNECTING -> "در حال برقراری تونل امن..."
        ConnectionStatus.CONNECTED -> "متصل به ${uiState.selectedServer.countryNameFa}"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_header_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = stringResource(R.string.app_name),
                            tint = accentCol,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = titleColor
                            )
                            if (uiState.killSwitchEnabled) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = EmeraldSteel,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "اتصال سریع و پایدار",
                            style = MaterialTheme.typography.bodyMedium,
                            color = subTextColor,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenSpeedTestDashboard,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_speed_test_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = stringResource(R.string.speed_test_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.share_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MetallicConnectOrb(
                    connectionStatus = uiState.connectionStatus,
                    connectedSeconds = uiState.connectedSeconds,
                    onToggleConnect = onToggleConnect
                )

                Spacer(modifier = Modifier.height(18.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentCol
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subTextColor,
                    fontSize = 12.sp
                )

                AnimatedVisibility(
                    visible = uiState.connectionStatus == ConnectionStatus.CONNECTED,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "↓ ${uiState.liveDownloadKbPerSec} KB/s",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSteel
                            )
                            Text(
                                text = "↑ ${uiState.liveUploadKbPerSec} KB/s",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentCol
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(156.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(accentCol.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = accentCol,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "زمان اتصال",
                                style = MaterialTheme.typography.labelMedium,
                                color = subTextColor,
                                fontSize = 11.sp
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formattedTimer,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = titleColor,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }

                        SpeedStabilitySparkline(
                            samples = uiState.trafficHistory.map { it.downloadKbPerSec.toFloat() },
                            accentColor = accentCol
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(156.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenServerList),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(accentCol.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = accentCol,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "سرور فعال",
                                style = MaterialTheme.typography.labelMedium,
                                color = subTextColor,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.selectedServer.countryNameFa,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.selectedServer.pingMs} ms • تغییر سرور",
                                style = MaterialTheme.typography.bodyMedium,
                                color = accentCol,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isServerSheetVisible) {
            ServerSelectionSheet(
                servers = uiState.filteredServers,
                fastestFreeServer = uiState.fastestFreeServer,
                freeServersCount = uiState.freeServersCount,
                allServersCount = uiState.servers.size,
                selectedServer = uiState.selectedServer,
                selectedServerId = uiState.selectedServerId,
                subscriptionUrlInput = uiState.subscriptionUrlInput,
                activeFilterTab = uiState.serverFilterTab,
                isRefreshingServers = uiState.isRefreshingServers,
                lastUpdatedLabel = uiState.lastUpdatedLabel,
                syncStatusMessage = uiState.serverSyncStatusMessage,
                pingTestResult = uiState.serverPingTestResult,
                onSubscriptionUrlChange = onSubscriptionUrlChange,
                onFetchSubscriptionServers = onFetchSubscriptionServers,
                onFilterTabChange = onFilterTabChange,
                onSelectServer = onSelectServer,
                onAutoConnectFastestServer = onAutoConnectFastestServer,
                onQuickSelectBestServer = onQuickSelectBestServer,
                onRefreshServers = onRefreshServers,
                onTestServerPing = onTestServerPing,
                onDismiss = onCloseServerList
            )
        }

        if (uiState.isThemeSheetVisible) {
            QuickCustomizationSheet(
                selectedPreset = uiState.selectedThemePreset,
                soundEnabled = uiState.soundEffectsEnabled,
                soundVolume = uiState.soundVolume,
                onSelectPreset = onSelectThemePreset,
                onToggleSound = onToggleSoundEffects,
                onVolumeChange = onSoundVolumeChange,
                onTestSound = onTestSoundEffect,
                onDismiss = onCloseThemeCustomizer
            )
        }
    }
}
