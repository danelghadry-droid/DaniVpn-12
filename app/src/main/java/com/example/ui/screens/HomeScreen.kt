package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.components.QuickCustomizationSheet
import com.example.ui.components.ServerSelectionSheet
import com.example.ui.components.SpeedStabilitySparkline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.metallicPaletteFor
import com.example.viewmodel.DaniVpnUiState
import kotlinx.coroutines.delay
import java.util.Locale

private enum class HomeLang(val code: String) {
    FA("fa"),
    EN("en"),
    AR("ar"),
    KU("ku");

    companion object {
        fun fromCode(code: String?): HomeLang =
            entries.firstOrNull { it.code == code } ?: FA
    }
}

private data class HomeStringPack(
    val tagline: String,
    val ready: String,
    val analyzingServer: String,
    val connecting: String,
    val connected: String,
    val statusReady: String,
    val statusAnalyzing: String,
    val statusConnecting: String,
    val statusConnected: String,
    val tapToConnect: String,
    val connectingHint: String,
    val connectedPrefix: String,
    val timerLabel: String,
    val activeServerLabel: String,
    val changeServerHint: String
)

private fun packForLang(lang: HomeLang): HomeStringPack = when (lang) {
    HomeLang.FA -> HomeStringPack(
        tagline = "اتصال سریع و ایمن",
        ready = "آماده اتصال",
        analyzingServer = "در حال تحلیل سرور...",
        connecting = "در حال اتصال...",
        connected = "متصل شد",
        statusReady = "آماده برای اتصال امن",
        statusAnalyzing = "تحلیل کیفیت و پینگ سرور",
        statusConnecting = "برقراری تونل امن",
        statusConnected = "متصل و ایمن‌شده",
        tapToConnect = "برای شروع اتصال روی دکمه بیضی بزنید",
        connectingHint = "در حال بررسی مسیر و برقراری ارتباط...",
        connectedPrefix = "متصل به",
        timerLabel = "زمان اتصال",
        activeServerLabel = "سرور فعال",
        changeServerHint = "تغییر سرور"
    )
    HomeLang.EN -> HomeStringPack(
        tagline = "Fast & Secure Link",
        ready = "Ready to Connect",
        analyzingServer = "Analyzing Server...",
        connecting = "Connecting...",
        connected = "Connected",
        statusReady = "Ready for Secure Link",
        statusAnalyzing = "Analyzing Server Latency",
        statusConnecting = "Building Secure Tunnel",
        statusConnected = "Connected & Secured",
        tapToConnect = "Tap the oval button to connect",
        connectingHint = "Testing route & establishing link...",
        connectedPrefix = "Connected to",
        timerLabel = "Connection Time",
        activeServerLabel = "Active Server",
        changeServerHint = "Change server"
    )
    HomeLang.AR -> HomeStringPack(
        tagline = "اتصال سريع وآمن",
        ready = "جاهز للاتصال",
        analyzingServer = "جارٍ تحليل الخادم...",
        connecting = "جارٍ الاتصال...",
        connected = "متصل",
        statusReady = "جاهز للاتصال الآمن",
        statusAnalyzing = "تحليل سرعة واستقرار الخادم",
        statusConnecting = "إنشاء النفق الآمن",
        statusConnected = "متصل ومؤمّن",
        tapToConnect = "اضغط على الزر البيضاوي للاتصال",
        connectingHint = "فحص المسار وإنشاء الاتصال...",
        connectedPrefix = "متصل بـ",
        timerLabel = "مدة الاتصال",
        activeServerLabel = "الخادم النشط",
        changeServerHint = "تغيير الخادم"
    )
    HomeLang.KU -> HomeStringPack(
        tagline = "پەیوەندی خێرا و پارێزراو",
        ready = "ئامادەیە بۆ پەیوەندی",
        analyzingServer = "لە حاڵی شیکردنەوەی سێرڤەر...",
        connecting = "لە حاڵی پەیوەندیکردن...",
        connected = "پەیوەست بوو",
        statusReady = "ئامادە بۆ هێڵی پارێزراو",
        statusAnalyzing = "پشکنینی خێرایی و پینگی سێرڤەر",
        statusConnecting = "دروستکردنی هێڵی پارێزراو",
        statusConnected = "پەیوەست و پارێزراو",
        tapToConnect = "بۆ پەیوەندی دوگمەی هێلکەیی دابگرە",
        connectingHint = "پشکنینی هێڵ و دروستکردنی پەیوەندی...",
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
        mutableStateOf(HomeLang.fromCode(prefs.getString("app_lang", "fa")))
    }

    DisposableEffect(lifecycleOwner, prefs) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentLang = HomeLang.fromCode(prefs.getString("app_lang", "fa"))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val texts = remember(currentLang) { packForLang(currentLang) }
    val palette = remember(uiState.selectedThemePreset) {
        metallicPaletteFor(uiState.selectedThemePreset)
    }
    val isLight = uiState.selectedThemePreset == AppThemePreset.CLEAN_WHITE

    val bgTop = palette.backgroundTop
    val bgMid = palette.backgroundMid
    val bgBottom = palette.backgroundBottom
    val cardBg = palette.surfaceCard.copy(alpha = 0.96f)
    val borderCol = palette.borderHighlight.copy(alpha = if (isLight) 0.75f else 0.65f)
    val titleColor = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val subTextColor = if (isLight) Color(0xFF334155) else palette.secondaryAccent
    val accentCol = palette.primaryAccent

    // پیشرفت ۰ تا ۱۰۰ برای تحلیل سرور و اتصال
    var progressPercent by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.connectionStatus) {
        when (uiState.connectionStatus) {
            ConnectionStatus.DISCONNECTED -> {
                progressPercent = 0
            }
            ConnectionStatus.CONNECTING -> {
                progressPercent = 8
                while (progressPercent < 94) {
                    delay(90L)
                    progressPercent = (progressPercent + 6).coerceAtMost(94)
                }
            }
            ConnectionStatus.CONNECTED -> {
                while (progressPercent < 100) {
                    delay(25L)
                    progressPercent = (progressPercent + 5).coerceAtMost(100)
                }
                progressPercent = 100
            }
        }
    }

    val hours = uiState.connectedSeconds / 3600
    val minutes = (uiState.connectedSeconds % 3600) / 60
    val seconds = uiState.connectedSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val statusTitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.ready
        ConnectionStatus.CONNECTING -> {
            if (progressPercent < 50) texts.analyzingServer else texts.connecting
        }
        ConnectionStatus.CONNECTED -> texts.connected
    }

    val statusBadgeText = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.statusReady
        ConnectionStatus.CONNECTING -> {
            if (progressPercent < 50) texts.statusAnalyzing else texts.statusConnecting
        }
        ConnectionStatus.CONNECTED -> texts.statusConnected
    }

    val serverName = if (currentLang == HomeLang.EN) {
        uiState.selectedServer.countryNameEn.ifBlank { uiState.selectedServer.countryNameFa }
    } else {
        uiState.selectedServer.countryNameFa
    }

    val statusSubtitle = when (uiState.connectionStatus) {
        ConnectionStatus.DISCONNECTED -> texts.tapToConnect
        ConnectionStatus.CONNECTING -> texts.connectingHint
        ConnectionStatus.CONNECTED -> "${texts.connectedPrefix} $serverName"
    }

    val glossyButtonBrush = remember(cardBg, accentCol, isLight) {
        Brush.verticalGradient(
            colors = if (isLight) {
                listOf(
                    Color.White,
                    cardBg,
                    accentCol.copy(alpha = 0.14f)
                )
            } else {
                listOf(
                    cardBg.copy(alpha = 1f),
                    accentCol.copy(alpha = 0.22f),
                    cardBg.copy(alpha = 0.9f)
                )
            }
        )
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
            // هدر با آیکون نصب‌شده برنامه کنار DaniVpn و دکمه‌های براق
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
                            .size(48.dp)
                            .shadow(6.dp, RoundedCornerShape(15.dp))
                            .clip(RoundedCornerShape(15.dp))
                            .background(glossyButtonBrush)
                            .border(1.4.dp, borderCol, RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.mipmap.ic_launcher),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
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
                            .shadow(4.dp, RoundedCornerShape(13.dp))
                            .clip(RoundedCornerShape(13.dp))
                            .background(glossyButtonBrush)
                            .border(1.2.dp, borderCol, RoundedCornerShape(13.dp))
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
                            .shadow(4.dp, RoundedCornerShape(13.dp))
                            .clip(RoundedCornerShape(13.dp))
                            .background(glossyButtonBrush)
                            .border(1.2.dp, borderCol, RoundedCornerShape(13.dp))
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
                            .shadow(4.dp, RoundedCornerShape(13.dp))
                            .clip(RoundedCornerShape(13.dp))
                            .background(glossyButtonBrush)
                            .border(1.2.dp, borderCol, RoundedCornerShape(13.dp))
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

            // آیکون شفاف اینستاگرام با انیمیشن نرم بالای دکمه اتصال
            InstagramTransparentAction(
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

            // کپسول درصد ۰ تا ۱۰۰ + وضعیت، و دکمه بیضی براق اتصال
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ProgressStatusCapsule(
                    percent = progressPercent,
                    statusText = statusBadgeText,
                    accentColor = accentCol,
                    cardBrush = glossyButtonBrush,
                    borderColor = borderCol,
                    textColor = titleColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                GlossyOvalConnectButton(
                    connectionStatus = uiState.connectionStatus,
                    progressPercent = progressPercent,
                    accentColor = accentCol,
                    borderColor = borderCol,
                    surfaceColor = cardBg,
                    isLight = isLight,
                    onClick = onToggleConnect
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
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

            // دو باکس براق پایین: زمان اتصال و سرور فعال
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(162.dp)
                        .shadow(6.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.3.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(glossyButtonBrush)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(accentCol.copy(alpha = 0.2f)),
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
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenServerList),
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.3.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(glossyButtonBrush)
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
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(accentCol.copy(alpha = 0.2f)),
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
                                text = serverName,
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
private fun ProgressStatusCapsule(
    percent: Int,
    statusText: String,
    accentColor: Color,
    cardBrush: Brush,
    borderColor: Color,
    textColor: Color
) {
    val sweepAngle by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "percent_sweep"
    )

    Surface(
        modifier = Modifier.shadow(6.dp, CircleShape),
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .background(cardBrush)
                .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 3.dp.toPx()
                    drawCircle(
                        color = accentColor.copy(alpha = 0.2f),
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = "$percent",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = textColor
                    )
                }
            }

            Text(
                text = statusText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                ),
                color = textColor
            )
        }
    }
}

@Composable
private fun GlossyOvalConnectButton(
    connectionStatus: ConnectionStatus,
    progressPercent: Int,
    accentColor: Color,
    borderColor: Color,
    surfaceColor: Color,
    isLight: Boolean,
    onClick: () -> Unit
) {
    val fillFraction by animateFloatAsState(
        targetValue = when (connectionStatus) {
            ConnectionStatus.DISCONNECTED -> 0f
            ConnectionStatus.CONNECTING -> (progressPercent / 100f).coerceIn(0.12f, 0.94f)
            ConnectionStatus.CONNECTED -> 1f
        },
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "oval_fill_fraction"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SideTickMarks(tint = accentColor.copy(alpha = 0.7f))

        Box(
            modifier = Modifier
                .width(126.dp)
                .height(214.dp)
                .shadow(12.dp, RoundedCornerShape(63.dp))
                .clip(RoundedCornerShape(63.dp))
                .background(if (isLight) Color(0xFFF1F5F9) else surfaceColor)
                .border(2.dp, borderColor, RoundedCornerShape(63.dp))
                .clickable(onClick = onClick)
                .testTag("oval_connect_button"),
            contentAlignment = Alignment.Center
        ) {
            // لایه پرشونده براق از پایین به بالا بر اساس درصد ۰ تا ۱۰۰
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height * fillFraction
                if (h > 0f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.75f),
                                accentColor
                            ),
                            startY = size.height - h,
                            endY = size.height
                        ),
                        topLeft = Offset(0f, size.height - h),
                        size = Size(size.width, h)
                    )
                }
                // انعکاس براق شیشه‌ای در نیمه بالایی
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLight) 0.55f else 0.18f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
                    size = Size(size.width - 16.dp.toPx(), size.height * 0.42f),
                    cornerRadius = CornerRadius(52.dp.toPx(), 52.dp.toPx())
                )
            }

            // دکمه مرکزی پاور
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = if (isLight) {
                                listOf(Color.White, Color(0xFFE2E8F0))
                            } else {
                                listOf(surfaceColor, accentColor.copy(alpha = 0.25f))
                            }
                        )
                    )
                    .border(1.5.dp, accentColor.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = null,
                    tint = if (connectionStatus == ConnectionStatus.CONNECTED) {
                        accentColor
                    } else if (isLight) {
                        Color(0xFF0F172A)
                    } else {
                        Color.White
                    },
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        SideTickMarks(tint = accentColor.copy(alpha = 0.7f))
    }
}

@Composable
private fun SideTickMarks(tint: Color) {
    Canvas(modifier = Modifier.size(width = 8.dp, height = 132.dp)) {
        val count = 9
        val step = size.height / (count - 1)
        for (i in 0 until count) {
            val y = i * step
            drawLine(
                color = tint,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

@Composable
private fun InstagramTransparentAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ig_soft_motion")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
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
                scaleX = scale
                scaleY = scale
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
