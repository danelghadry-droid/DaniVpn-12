package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.metallicPaletteFor
import com.example.viewmodel.DaniVpnUiState
import java.util.Locale

private enum class HomeUiLang(val label: String) {
    FA("فارسی"),
    EN("English"),
    AR("العربية"),
    KU("کوردی")
}

private data class HomeLocalizedTexts(
    val tagline: String,
    val ready: String,
    val connecting: String,
    val connected: String,
    val tapToConnect: String,
    val connectingHint: String,
    val connectedPrefix: String,
    val timerLabel: String,
    val activeServerLabel: String,
    val changeServerHint: String,
    val igSubtitle: String
)

private fun textsForLang(lang: HomeUiLang): HomeLocalizedTexts = when (lang) {
    HomeUiLang.FA -> HomeLocalizedTexts(
        tagline = "اتصال سریع و ایمن",
        ready = "آماده اتصال",
        connecting = "در حال اتصال...",
        connected = "متصل شد",
        tapToConnect = "برای اتصال روی دکمه وسط بزنید",
        connectingHint = "در حال برقراری تونل امن...",
        connectedPrefix = "متصل به",
        timerLabel = "زمان اتصال",
        activeServerLabel = "سرور فعال",
        changeServerHint = "تغییر سرور",
        igSubtitle = "صفحه رسمی اینستاگرام • موشن‌گرافیک زنده"
    )
    HomeUiLang.EN -> HomeLocalizedTexts(
        tagline = "Fast & Secure Link",
        ready = "Ready to connect",
        connecting = "Connecting...",
        connected = "Connected",
        tapToConnect = "Tap the center button to connect",
        connectingHint = "Establishing secure tunnel...",
        connectedPrefix = "Connected to",
        timerLabel = "Connection time",
        activeServerLabel = "Active server",
        changeServerHint = "Change server",
        igSubtitle = "Official Instagram • Live motion badge"
    )
    HomeUiLang.AR -> HomeLocalizedTexts(
        tagline = "اتصال سريع وآمن",
        ready = "جاهز للاتصال",
        connecting = "جاري الاتصال...",
        connected = "متصل",
        tapToConnect = "اضغط على الزر الأوسط للاتصال",
        connectingHint = "جاري إنشاء نفق آمن...",
        connectedPrefix = "متصل بـ",
        timerLabel = "مدة الاتصال",
        activeServerLabel = "الخادم النشط",
        changeServerHint = "تغيير الخادم",
        igSubtitle = "حساب إنستغرام الرسمي • حركة مباشرة"
    )
    HomeUiLang.KU -> HomeLocalizedTexts(
        tagline = "پەیوەندی خێرا و پارێزراو",
        ready = "ئامادەیە بۆ پەیوەندی",
        connecting = "لە حاڵی پەیوەندیکردن...",
        connected = "پەیوەست بوو",
        tapToConnect = "بۆ پەیوەندی دوگمەی ناوەڕاست دابگرە",
        connectingHint = "دروستکردنی هێڵی پارێزراو...",
        connectedPrefix = "پەیوەست بە",
        timerLabel = "کاتی پەیوەندی",
        activeServerLabel = "سێرڤەری چالاک",
        changeServerHint = "گۆڕینی سێرڤەر",
        igSubtitle = "پەیجی فەرمی ئینستاگرام • جوڵەی زیندوو"
    )
}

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
    val context = LocalContext.current
    val palette = metallicPaletteFor(uiState.selectedThemePreset)
    val isLight = uiState.selectedThemePreset == AppThemePreset.CLEAN_WHITE

    var selectedLang by remember { mutableStateOf(HomeUiLang.FA) }
    val texts = remember(selectedLang) { textsForLang(selectedLang) }

    val bgTop = palette.backgroundTop
    val bgMid = palette.backgroundMid
    val bgBottom = palette.backgroundBottom
    val cardBg = palette.surfaceCard.copy(alpha = 0.96f)
    val borderCol = palette.borderHighlight.copy(alpha = if (isLight) 0.6f else 0.5f)
    val titleColor = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val subTextColor = if (isLight) Color(0xFF334155) else palette.secondaryAccent
    val accentCol = palette.primaryAccent

    val hours = uiState.connectedSeconds / 3600
    val minutes = (uiState.connectedSeconds % 3600) / 60
    val seconds = uiState.connectedSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val statusTitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.ready
        ConnectionStatus.CONNECTING -> texts.connecting
        ConnectionStatus.CONNECTED -> texts.connected
    }
    val statusSubtitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.tapToConnect
        ConnectionStatus.CONNECTING -> texts.connectingHint
        ConnectionStatus.CONNECTED -> "${texts.connectedPrefix} ${uiState.selectedServer.countryNameFa}"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgMid, bgBottom)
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
            // هدر اصلی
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
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cardBg)
                            .border(1.2.dp, borderCol, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = stringResource(R.string.app_name),
                            tint = accentCol,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                ),
                                color = titleColor
                            )
                            if (uiState.killSwitchEnabled) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = palette.downloadAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = texts.tagline,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = subTextColor,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenSpeedTestDashboard,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_speed_test_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = stringResource(R.string.speed_test_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.share_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cardBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .testTag("header_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_button_desc),
                            tint = titleColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // انتخابگر چندزبانه سریع
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = accentCol,
                    modifier = Modifier.size(18.dp)
                )
                HomeUiLang.entries.forEach { lang ->
                    val active = lang == selectedLang
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedLang = lang },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) accentCol else cardBg,
                        border = BorderStroke(
                            1.dp,
                            if (active) accentCol else borderCol
                        )
                    ) {
                        Text(
                            text = lang.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = if (active) Color.White else titleColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // موشن‌گرافیک متحرک اینستاگرام (@x3zirk) بالای رادار اتصال
            InstagramMotionBanner(
                handle = "@x3zirk",
                subtitle = texts.igSubtitle,
                cardBg = cardBg,
                borderCol = borderCol,
                titleColor = titleColor,
                subTextColor = subTextColor,
                onClick = {
                    try {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.instagram.com/x3zirk/")
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // رادار اتصال مرکزی + وضعیت
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MetallicConnectOrb(
                    connectionStatus = uiState.connectionStatus,
                    connectedSeconds = uiState.connectedSeconds,
                    onToggleConnect = onToggleConnect
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp
                    ),
                    color = accentCol
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = subTextColor
                )

                AnimatedVisibility(
                    visible = uiState.connectionStatus == ConnectionStatus.CONNECTED,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "↓ ${uiState.liveDownloadKbPerSec} KB/s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.downloadAccent
                            )
                            Text(
                                text = "↑ ${uiState.liveUploadKbPerSec} KB/s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.uploadAccent
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // دو باکس پایین: زمان اتصال و سرور فعال با فونت ضخیم و واضح
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(162.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.2.dp, borderCol)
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accentCol.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = accentCol,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = texts.timerLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = subTextColor
                            )
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = formattedTimer,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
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
                        .height(162.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenServerList),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.2.dp, borderCol)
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accentCol.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = accentCol,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = texts.activeServerLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = subTextColor
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = uiState.selectedServer.countryNameFa,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                ),
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.selectedServer.pingMs} ms • ${texts.changeServerHint}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = accentCol,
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

@Composable
private fun InstagramMotionBanner(
    handle: String,
    subtitle: String,
    cardBg: Color,
    borderCol: Color,
    titleColor: Color,
    subTextColor: Color,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ig_motion_transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ig_pulse_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ig_glow_alpha"
    )

    val igGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFFF58529),
            Color(0xFFDD2A7B),
            Color(0xFF8134AF),
            Color(0xFF515BD4)
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("instagram_motion_banner_x3zirk"),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFF58529).copy(alpha = glowAlpha),
                    Color(0xFFDD2A7B).copy(alpha = glowAlpha),
                    borderCol
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .scale(pulseScale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(igGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val sw = 2.dp.toPx()
                        drawRoundRect(
                            color = Color.White,
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = Stroke(width = sw)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = size.minDimension * 0.24f,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = sw)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 1.6.dp.toPx(),
                            center = Offset(size.width * 0.76f, size.height * 0.24f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = handle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            ),
                            color = titleColor
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = subTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDD2A7B).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = null,
                    tint = Color(0xFFDD2A7B),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
