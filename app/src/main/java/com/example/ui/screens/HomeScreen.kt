package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppThemePreset
import com.example.model.ConnectionStatus
import com.example.model.ServerFilterTab
import com.example.model.TrafficGraphFilter
import com.example.ui.components.QuickCustomizationSheet
import com.example.ui.components.ServerSelectionSheet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.metallicPaletteFor
import com.example.viewmodel.DaniVpnUiState
import kotlinx.coroutines.delay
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
    val palette = remember(uiState.selectedThemePreset) {
        metallicPaletteFor(uiState.selectedThemePreset)
    }
    val isLight = uiState.selectedThemePreset == AppThemePreset.CLEAN_WHITE

    var announcementDismissedLocal by rememberSaveable { mutableStateOf(false) }
    val showAnnouncement = !announcementDismissedLocal

    val stateSecondsLong: Long = uiState.connectedSeconds.toLong()
    var localElapsedSeconds by rememberSaveable(uiState.connectionStatus) {
        mutableLongStateOf(stateSecondsLong)
    }

    LaunchedEffect(uiState.connectionStatus, stateSecondsLong) {
        if (stateSecondsLong > localElapsedSeconds) {
            localElapsedSeconds = stateSecondsLong
        }
        if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
            while (true) {
                delay(1000L)
                localElapsedSeconds = maxOf(localElapsedSeconds + 1L, stateSecondsLong)
            }
        } else if (uiState.connectionStatus == ConnectionStatus.DISCONNECTED) {
            localElapsedSeconds = 0L
        }
    }

    val displaySeconds = maxOf(stateSecondsLong, localElapsedSeconds)
    val hours = displaySeconds / 3600L
    val minutes = (displaySeconds % 3600L) / 60L
    val seconds = displaySeconds % 60L
    val formattedTimer = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

    val bgTop = palette.backgroundTop
    val bgMid = palette.backgroundMid
    val bgBottom = palette.backgroundBottom
    val cardBg = palette.surfaceCard.copy(alpha = 0.96f)
    val borderCol = palette.borderHighlight.copy(alpha = if (isLight) 0.65f else 0.5f)
    val titleColor = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val subTextColor = if (isLight) Color(0xFF334155) else palette.secondaryAccent
    val accentCol = palette.primaryAccent

    val selectedServer = uiState.selectedServer
    val serverTitle = "${selectedServer.countryNameFa} (${selectedServer.countryNameEn})"
    val serverSubInfo = "${selectedServer.id.uppercase(Locale.US)} • VLESS • Reality"
    val serverBadgeCode = selectedServer.countryNameEn
        .take(2)
        .uppercase(Locale.US)
        .ifBlank { "VPN" }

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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ۱. هدر اصلی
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
                            tint = palette.downloadAccent,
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentCol.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accentCol.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = uiState.selectedThemePreset.name.substringBefore("_"),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = accentCol,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = subTextColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (uiState.killSwitchEnabled) {
                                    "Kill Switch فعال"
                                } else {
                                    "Kill Switch غیرفعال"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = subTextColor
                            )
                        }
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

            // ۲. باکس اطلاعیه قابل بستن
            AnimatedVisibility(
                visible = showAnnouncement,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(accentCol.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = titleColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اطلاعیه",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = subTextColor
                            )
                            Text(
                                text = "سرورهای رایگان با (Free Subscription) آماده است؛ پشتیبانی از VLESS، VMess، Trojan و SS.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = titleColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                announcementDismissedLocal = true
                                onDismissAnnouncement()
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "بستن اطلاعیه",
                                tint = subTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // ۳. کارت سرور انتخابی + دکمه‌های تست اتصال و انتخاب سریع
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.1.dp, borderCol)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenServerList),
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
                                    .clip(CircleShape)
                                    .background(accentCol.copy(alpha = 0.16f))
                                    .border(1.dp, borderCol, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = serverBadgeCode,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    ),
                                    color = titleColor
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "سرور انتخابی",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 11.sp
                                        ),
                                        color = subTextColor
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accentCol.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, accentCol.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = if (selectedServer.isFree) "Free / رایگان" else "VIP",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            ),
                                            color = accentCol,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = serverTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    ),
                                    color = titleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = serverSubInfo,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp
                                    ),
                                    color = subTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = CircleShape,
                                color = palette.downloadAccent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, palette.downloadAccent.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(palette.downloadAccent)
                                    )
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = "${selectedServer.pingMs} ms",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = palette.downloadAccent
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "لیست سرورها",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = subTextColor
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = subTextColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.serverSyncStatusMessage.ifBlank {
                                    "لیست از حافظه محلی نمایش داده می‌شود"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp
                                ),
                                color = subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "آخرین بروزرسانی: ${uiState.lastUpdatedLabel.ifBlank { "امروز" }}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp
                                ),
                                color = subTextColor.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { onTestServerPing(selectedServer.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, borderCol),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = null,
                                tint = palette.downloadAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "تست اتصال",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = titleColor
                            )
                        }

                        OutlinedButton(
                            onClick = onQuickSelectBestServer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, borderCol),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = accentCol,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "انتخاب سریع",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = titleColor
                            )
                        }
                    }
                }
            }

            // ۴. دکمه اتصال مرکزی + کپسول وضعیت + تایمر
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val ringColor = when (uiState.connectionStatus) {
                    ConnectionStatus.DISCONNECTED -> accentCol
                    ConnectionStatus.CONNECTING -> accentCol
                    ConnectionStatus.CONNECTED -> palette.downloadAccent
                }

                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ringColor.copy(alpha = 0.22f),
                                    cardBg.copy(alpha = 0.92f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(2.dp, ringColor.copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onToggleConnect)
                        .testTag("connect_main_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(154.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        cardBg,
                                        ringColor.copy(alpha = 0.16f)
                                    )
                                )
                            )
                            .border(1.5.dp, borderCol, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "اتصال",
                                tint = ringColor,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = when (uiState.connectionStatus) {
                                    ConnectionStatus.DISCONNECTED -> "CONNECT"
                                    ConnectionStatus.CONNECTING -> "CONNECTING"
                                    ConnectionStatus.CONNECTED -> "CONNECTED"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.sp
                                ),
                                color = titleColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = CircleShape,
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol)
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
                                        subTextColor
                                    }
                                )
                        )
                        Text(
                            text = when (uiState.connectionStatus) {
                                ConnectionStatus.DISCONNECTED -> "Disconnected • اتصال برقرار نیست"
                                ConnectionStatus.CONNECTING -> "Connecting • در حال اتصال..."
                                ConnectionStatus.CONNECTED -> "Connected • اتصال برقرار است"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = titleColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formattedTimer,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = titleColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "برای اتصال امن به سرور انتخابی روی دکمه لمس کنید",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp
                    ),
                    color = subTextColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                val pingText = uiState.serverPingTestResult.toString().trim()
                val statusBannerText = if (pingText.isNotEmpty() && pingText != "null") {
                    pingText
                } else {
                    "سرور انتخاب‌شده: ${selectedServer.id.uppercase(Locale.US)} (${selectedServer.countryNameFa}) • پینگ تقریبی: ${selectedServer.pingMs} ms"
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, borderCol.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = statusBannerText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = subTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // ۵. کارت نمودار ترافیک با فیلتر واقعی (هر دو / دانلود / آپلود)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.1.dp, borderCol)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accentCol.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShowChart,
                                    contentDescription = null,
                                    tint = palette.downloadAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "نمودار ترافیک زنده",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    ),
                                    color = titleColor
                                )
                                Text(
                                    text = if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
                                        "↓ ${uiState.liveDownloadKbPerSec} KB/s  •  ↑ ${uiState.liveUploadKbPerSec} KB/s"
                                    } else {
                                        "در انتظار برقراری اتصال برای ثبت ترافیک"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp
                                    ),
                                    color = subTextColor
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val filters = listOf(
                                TrafficGraphFilter.BOTH to "هر دو",
                                TrafficGraphFilter.DOWNLOAD to "دانلود",
                                TrafficGraphFilter.UPLOAD to "آپلود"
                            )
                            filters.forEach { (filter, label) ->
                                val selected = uiState.trafficGraphFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { onTrafficFilterChange(filter) },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accentCol.copy(alpha = 0.22f),
                                        selectedLabelColor = titleColor,
                                        containerColor = Color.Transparent,
                                        labelColor = subTextColor
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = borderCol,
                                        selectedBorderColor = accentCol
                                    )
                                )
                            }
                        }
                    }

                    val samples = remember(uiState.trafficHistory, uiState.trafficGraphFilter) {
                        uiState.trafficHistory.map { item ->
                            when (uiState.trafficGraphFilter) {
                                TrafficGraphFilter.BOTH -> (item.downloadKbPerSec + item.uploadKbPerSec).toFloat()
                                TrafficGraphFilter.DOWNLOAD -> item.downloadKbPerSec.toFloat()
                                TrafficGraphFilter.UPLOAD -> item.uploadKbPerSec.toFloat()
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgTop.copy(alpha = 0.55f))
                            .border(1.dp, borderCol.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (samples.size >= 2 && samples.any { it > 0f }) {
                            val lineColor = when (uiState.trafficGraphFilter) {
                                TrafficGraphFilter.UPLOAD -> palette.uploadAccent
                                else -> palette.downloadAccent
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val maxVal = (samples.maxOrNull() ?: 1f).coerceAtLeast(1f)
                                val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
                                val path = Path()
                                samples.forEachIndexed { index, value ->
                                    val x = index * stepX
                                    val norm = (value / maxVal).coerceIn(0f, 1f)
                                    val y = size.height - (norm * (size.height - 12f)) - 6f
                                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(
                                        width = 2.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        } else {
                            Text(
                                text = "هنوز داده‌ای برای نمایش در نمودار ثبت نشده است",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp
                                ),
                                color = subTextColor,
                                textAlign = TextAlign.Center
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
