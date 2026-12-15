package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.ServerFilterTab
import com.example.model.TrafficGraphFilter
import com.example.ui.components.AnnouncementBar
import com.example.ui.components.MetallicConnectOrb
import com.example.ui.components.QuickCustomizationSheet
import com.example.ui.components.QuickSpeedTestCard
import com.example.ui.components.QuickThemeAndSoundStrip
import com.example.ui.components.SelectedServerCard
import com.example.ui.components.ServerSelectionSheet
import com.example.ui.components.TrafficGraphCard
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DeepNavyBlack
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMetallicPalette
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SubtleSteelBorder
import com.example.viewmodel.DaniVpnUiState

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
    val palette = LocalMetallicPalette.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.backgroundTop,
                        palette.backgroundMid,
                        palette.backgroundBottom,
                        palette.backgroundTop
                    )
                )
            )
    ) {
        // Subtle metallic world map mesh backdrop
        Image(
            painter = painterResource(id = R.drawable.img_metallic_world_mesh_1796799880156),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.TopCenter)
                .alpha(0.18f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Header Bar (DaniVpn Title, Speed Test Button, Share Button, Settings Button)
            HomeHeaderBar(
                killSwitchEnabled = uiState.killSwitchEnabled,
                onOpenSpeedTest = onOpenSpeedTestDashboard,
                onShareClick = onShareClick,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Short Dismissible Announcement Bar
            AnnouncementBar(
                isVisible = uiState.isAnnouncementVisible,
                message = uiState.announcementMessage,
                onDismiss = onDismissAnnouncement,
                onRestore = onRestoreAnnouncement
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Selected Server Card
            SelectedServerCard(
                server = uiState.selectedServer,
                connectionStatus = uiState.connectionStatus,
                lastUpdatedLabel = uiState.lastUpdatedLabel,
                syncStatusMessage = uiState.serverSyncStatusMessage,
                isRefreshingServers = uiState.isRefreshingServers,
                isTestingPing = uiState.serverPingTestResult.isTesting,
                onClick = onOpenServerList,
                onQuickSelectBestServer = onQuickSelectBestServer,
                onQuickTestPing = { onTestServerPing(uiState.selectedServerId) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Central Circular Metallic Connect Button with Wave Rings & Timer
            MetallicConnectOrb(
                connectionStatus = uiState.connectionStatus,
                connectedSeconds = uiState.connectedSeconds,
                onToggleConnect = onToggleConnect
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Short 1-line status under connection button showing active server & ping
            ActiveConfigReadyLine(
                serverName = uiState.selectedServer.serverName,
                countryNameFa = uiState.selectedServer.countryNameFa,
                pingMs = uiState.selectedServer.pingMs,
                connectionStatus = uiState.connectionStatus
            )

            // Live Downlink / Uplink telemetry pill when Connected
            AnimatedVisibility(
                visible = uiState.connectionStatus == ConnectionStatus.CONNECTED,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveTrafficStrip(
                        downloadKbPerSec = uiState.liveDownloadKbPerSec,
                        uploadKbPerSec = uiState.liveUploadKbPerSec,
                        serverIp = uiState.selectedServer.ipPreview
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Real-Time Live Traffic Graph (Download / Upload dual-curve chart)
            TrafficGraphCard(
                samples = uiState.trafficHistory,
                connectionStatus = uiState.connectionStatus,
                liveDownloadKbPerSec = uiState.liveDownloadKbPerSec,
                liveUploadKbPerSec = uiState.liveUploadKbPerSec,
                totalDownloadedKb = uiState.totalDownloadedKb,
                totalUploadedKb = uiState.totalUploadedKb,
                peakDownloadKbPerSec = uiState.peakDownloadKbPerSec,
                activeFilter = uiState.trafficGraphFilter,
                onFilterChange = onTrafficFilterChange
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 6. Quick Speed / Connection Test Card (opens full animated speedometer dashboard)
            QuickSpeedTestCard(
                speedTestState = uiState.speedTestState,
                onRunSpeedTest = onRunQuickSpeedTest,
                onOpenDashboard = onOpenSpeedTestDashboard
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 7. Quick Theme Customizer & Sound Effects Control Strip
            QuickThemeAndSoundStrip(
                selectedPreset = uiState.selectedThemePreset,
                soundEnabled = uiState.soundEffectsEnabled,
                onOpenThemeCustomizer = onOpenThemeCustomizer,
                onToggleSound = onToggleSoundEffects
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 8. Clean, static Instagram Icon in the corner (opens https://www.instagram.com/x3zirk/ on tap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                InstagramCornerIconButton()
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Server Selection Bottom Sheet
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

        // Quick Theme Customizer & Sound Effects Bottom Sheet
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

@Composable
private fun InstagramCornerIconButton(
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val interactionSource = androidx.compose.runtime.remember {
        MutableInteractionSource()
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 110),
        label = "ig_press_scale"
    )

    Surface(
        modifier = modifier
            .size(38.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(11.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    val igUrl = "https://www.instagram.com/x3zirk/"
                    try {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(igUrl)
                        ).apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        // Ignore if no browser/handler is available in preview environment
                    }
                }
            )
            .testTag("instagram_badge_x3zirk"),
        shape = RoundedCornerShape(11.dp),
        color = GunmetalSurface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, SilverEdgeBorder.copy(alpha = 0.7f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier.size(18.dp)
            ) {
                val strokeW = 1.5.dp.toPx()
                val iconColor = PlatinumHighlight
                // Outer rounded camera body
                drawRoundRect(
                    color = iconColor,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                )
                // Center lens ring
                drawCircle(
                    color = iconColor,
                    radius = size.minDimension * 0.24f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                )
                // Top-right flash dot
                drawCircle(
                    color = iconColor,
                    radius = 1.3.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.76f, size.height * 0.24f)
                )
            }
        }
    }
}

@Composable
private fun ActiveConfigReadyLine(
    serverName: String,
    countryNameFa: String,
    pingMs: Int,
    connectionStatus: ConnectionStatus
) {
    val statusLine = when (connectionStatus) {
        ConnectionStatus.DISCONNECTED -> "سرور انتخاب‌شده: $serverName ($countryNameFa) • پینگ تقریبی: $pingMs ms"
        ConnectionStatus.CONNECTING -> "در حال برقراری اتصال امن به $serverName ($countryNameFa)..."
        ConnectionStatus.CONNECTED -> "متصل به $serverName ($countryNameFa) • پینگ: $pingMs ms"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_config_ready_line"),
        shape = RoundedCornerShape(10.dp),
        color = SteelCardSurface.copy(alpha = 0.72f),
        border = BorderStroke(0.8.dp, SubtleSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        if (connectionStatus == ConnectionStatus.CONNECTED) EmeraldSteel else ChromeSilver
                    )
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = statusLine,
                style = MaterialTheme.typography.bodyMedium,
                color = PlatinumHighlight,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeHeaderBar(
    killSwitchEnabled: Boolean,
    onOpenSpeedTest: () -> Unit,
    onShareClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_header_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand Logo & Name (DaniVpn)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CarbonBlack)
                    .border(
                        width = 1.2.dp,
                        color = SilverEdgeBorder,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_danivpn_shield),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = PlatinumHighlight
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrushedSteelElevated,
                        border = BorderStroke(0.8.dp, SilverEdgeBorder)
                    ) {
                        Text(
                            text = "STEEL",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChromeSilver,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (killSwitchEnabled) EmeraldSteel else MutedSteelText,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (killSwitchEnabled) "Kill Switch فعال" else "حالت استاندارد",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteelText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Action Buttons: Speed Test, Share & Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onOpenSpeedTest,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteelCardSurface)
                    .border(1.dp, EmeraldSteel.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .testTag("header_speed_test_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = stringResource(R.string.speed_test_button_desc),
                    tint = EmeraldSteel,
                    modifier = Modifier.size(21.dp)
                )
            }

            IconButton(
                onClick = onShareClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteelCardSurface)
                    .border(1.dp, SubtleSteelBorder, RoundedCornerShape(12.dp))
                    .testTag("header_share_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.share_button_desc),
                    tint = ChromeSilver,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteelCardSurface)
                    .border(1.dp, SilverEdgeBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .testTag("header_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_button_desc),
                    tint = PlatinumHighlight,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveTrafficStrip(
    downloadKbPerSec: Int,
    uploadKbPerSec: Int,
    serverIp: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SteelCardSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SubtleSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(CarbonBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = EmeraldSteel,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$downloadKbPerSec KB/s",
                        style = MaterialTheme.typography.labelMedium,
                        color = PlatinumHighlight
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = "IP: $serverIp",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrushedAluminum,
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(CarbonBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = ChromeSilver,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$uploadKbPerSec KB/s",
                        style = MaterialTheme.typography.labelMedium,
                        color = PlatinumHighlight
                    )
                }
            }
        }
    }
}
