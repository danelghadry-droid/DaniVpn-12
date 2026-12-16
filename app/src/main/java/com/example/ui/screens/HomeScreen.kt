package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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

private enum class SavedAppLang(val code: String) {
    FA("fa"),
    EN("en"),
    AR("ar"),
    KU("ku");

    companion object {
        fun fromCode(code: String?): SavedAppLang =
            entries.firstOrNull { it.code == code } ?: FA
    }
}

private data class HomeTexts(
    val tagline: String,
    val ready: String,
    val connecting: String,
    val connected: String,
    val statusPillDisconnected: String,
    val statusPillConnecting: String,
    val statusPillConnected: String,
    val tapToConnect: String,
    val connectingHint: String,
    val connectedPrefix: String,
    val timerLabel: String,
    val activeServerLabel: String,
    val changeServerHint: String
)

private fun getHomeTexts(lang: SavedAppLang): HomeTexts = when (lang) {
    SavedAppLang.FA -> HomeTexts(
        tagline = "اتصال سریع و ایمن",
        ready = "آماده اتصال",
        connecting = "در حال اتصال...",
        connected = "متصل شد",
        statusPillDisconnected = "آماده برای اتصال امن",
        statusPillConnecting = "در حال رمزنگاری...",
        statusPillConnected = "متصل و ایمن‌شده",
        tapToConnect = "برای اتصال روی دکمه وسط بزنید",
        connectingHint = "در حال برقراری تونل امن...",
        connectedPrefix = "متصل به",
        timerLabel = "زمان اتصال",
        activeServerLabel = "سرور فعال",
        changeServerHint = "تغییر سرور"
    )
    SavedAppLang.EN -> HomeTexts(
        tagline = "Fast & Secure Link",
        ready = "Ready to Connect",
        connecting = "Connecting...",
        connected = "Connected",
        statusPillDisconnected = "Ready for Secure Link",
        statusPillConnecting = "Encrypting Tunnel...",
        statusPillConnected = "Connected & Secured",
        tapToConnect = "Tap the center button to connect",
        connectingHint = "Establishing secure tunnel...",
        connectedPrefix = "Connected to",
        timerLabel = "Connection Time",
        activeServerLabel = "Active Server",
        changeServerHint = "Change server"
    )
    SavedAppLang.AR -> HomeTexts(
        tagline = "اتصال سريع وآمن",
        ready = "جاهز للاتصال",
        connecting = "جاري الاتصال...",
        connected = "متصل",
        statusPillDisconnected = "جاهز للاتصال الآمن",
        statusPillConnecting = "جاري التشفير...",
        statusPillConnected = "متصل ومؤمّن",
        tapToConnect = "اضغط على الزر الأوسط للاتصال",
        connectingHint = "جاري إنشاء نفق آمن...",
        connectedPrefix = "متصل بـ",
        timerLabel = "مدة الاتصال",
        activeServerLabel = "الخادم النشط",
        changeServerHint = "تغيير الخادم"
    )
    SavedAppLang.KU -> HomeTexts(
        tagline = "پەیوەندی خێرا و پارێزراو",
        ready = "ئامادەیە بۆ پەیوەندی",
        connecting = "لە حاڵی پەیوەندیکردن...",
        connected = "پەیوەست بوو",
        statusPillDisconnected = "ئامادە بۆ هێڵی پارێزراو",
        statusPillConnecting = "لە حاڵی کۆدکردن...",
        statusPillConnected = "پەیوەست و پارێزراو",
        tapToConnect = "بۆ پەیوەندی دوگمەی ناوەڕاست دابگرە",
        connectingHint = "دروستکردنی هێڵی پارێزراو...",
        connectedPrefix = "پەیوەست بە",
        timerLabel = "کاتی پەیوەندی",
        activeServerLabel = "سێرڤەری چالاک",
        changeServerHint = "گۆڕینی سێرڤەر"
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember(context) {
        context.getSharedPreferences("danivpn_prefs", Context.MODE_PRIVATE)
    }

    var currentLang by remember {
        mutableStateOf(SavedAppLang.fromCode(prefs.getString("app_lang", "fa")))
    }

    // بازخوانی خودکار زبان ذخیره شده هنگام بازگشت از صفحه تنظیمات یا باز کردن مجدد برنامه
    DisposableEffect(lifecycleOwner, prefs) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentLang = SavedAppLang.fromCode(prefs.getString("app_lang", "fa"))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val texts = remember(currentLang) { getHomeTexts(currentLang) }
    val palette = remember(uiState.selectedThemePreset) {
        metallicPaletteFor(uiState.selectedThemePreset)
    }
    val isLight = uiState.selectedThemePreset == AppThemePreset.CLEAN_WHITE

    val bgTop = palette.backgroundTop
    val bgMid = palette.backgroundMid
    val bgBottom = palette.backgroundBottom
    val cardBg = palette.surfaceCard.copy(alpha = 0.96f)
    val borderCol = palette.borderHighlight.copy(alpha = if (isLight) 0.65f else 0.55f)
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
    val statusPillText = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.statusPillDisconnected
        ConnectionStatus.CONNECTING -> texts.statusPillConnecting
        ConnectionStatus.CONNECTED -> texts.statusPillConnected
    }
    val serverDisplayName = if (currentLang == SavedAppLang.EN) {
        uiState.selectedServer.countryNameEn.ifBlank { uiState.selectedServer.countryNameFa }
    } else {
        uiState.selectedServer.countryNameFa
    }
    val statusSubtitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.tapToConnect
        ConnectionStatus.CONNECTING -> texts.connectingHint
        ConnectionStatus.CONNECTED -> "${texts.connectedPrefix} $serverDisplayName"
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

            // بخش شماره ۲: فقط آیکون اینستاگرام با پس‌زمینه کاملاً شفاف بالای رادار اتصال
            TransparentInstagramIcon(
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

            Spacer(modifier = Modifier.height(8.dp))

            // رادار اتصال مرکزی + بخش شماره ۱ (کپسول وضعیت هماهنگ با رنگ تم) + وضعیت
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MetallicConnectOrb(
                    connectionStatus = uiState.connectionStatus,
                    connectedSeconds = uiState.connectedSeconds,
                    onToggleConnect = onToggleConnect
                )

                Spacer(modifier = Modifier.height(12.dp))

                // بخش شماره ۱: کادر وضعیت که با تغییر رنگ تم، رنگش عوض می‌شود
                Surface(
                    shape = CircleShape,
                    color = cardBg,
                    border = BorderStroke(1.3.dp, accentCol.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                                        palette.downloadAccent
                                    } else {
                                        accentCol
                                    }
                                )
                        )
                        Text(
                            text = statusPillText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = titleColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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

            // دو باکس پایین: زمان اتصال و سرور فعال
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
                                text = serverDisplayName,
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
private fun TransparentInstagramIcon(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ig_transparent_motion")
    val pulseScale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ig_scale"
    )

    val igBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFF58529),
                Color(0xFFDD2A7B),
                Color(0xFF8134AF),
                Color(0xFF515BD4)
            )
        )
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(CircleShape)
            .background(Color.Transparent)
            .clickable(onClick = onClick)
            .testTag("instagram_icon_x3zirk"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val stroke = 2.3.dp.toPx()
            drawRoundRect(
                brush = igBrush,
                cornerRadius = CornerRadius(6.5.dp.toPx(), 6.5.dp.toPx()),
                style = Stroke(width = stroke)
            )
            drawCircle(
                brush = igBrush,
                radius = size.minDimension * 0.24f,
                center = Offset(size.width / 2f, size.height / 2f),
                style = Stroke(width = stroke)
            )
            drawCircle(
                brush = igBrush,
                radius = 1.8.dp.toPx(),
                center = Offset(size.width * 0.76f, size.height * 0.24f)
            )
        }
    }
}
