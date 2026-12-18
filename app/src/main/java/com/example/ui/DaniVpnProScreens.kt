package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DnsLeakResult
import com.example.model.MtrHopResult
import com.example.model.ServerFilterTab
import com.example.model.UserReview
import com.example.model.VpnServer
import com.example.model.VpnStatus
import com.example.ui.theme.AppThemeConfig
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.AppThemes
import com.example.ui.theme.ConnectingAmber
import com.example.ui.theme.DaniConnectedEmerald
import com.example.ui.theme.DaniSilverChrome
import com.example.ui.theme.DanileGlassCard
import com.example.ui.theme.DanileGlassInput
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightBorderGrey
import com.example.ui.theme.MutedTextGrey
import com.example.ui.theme.PureDarkTextOnNeon
import com.example.ui.theme.PureWhite
import com.example.viewmodel.VpnUiState
import java.util.Locale

// ============================================================================
// تب ۲: مدیریت سرورها و کانفیگ‌ها (Servers & Config Manager)
// ============================================================================
@Composable
fun ServersAndConfigTabContent(
    uiState: VpnUiState,
    themeConfig: AppThemeConfig,
    onSearchQueryChange: (String) -> Unit,
    onFilterTabSelect: (ServerFilterTab) -> Unit,
    onSelectServer: (VpnServer) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenImportConfig: () -> Unit,
    onAutoSelectFastest: () -> Unit,
    onRefreshPings: () -> Unit
) {
    val servers = uiState.filteredClientServers

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("servers_tab_content"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.servers_screen_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DarkTextPrimary
                )
                IconButton(
                    onClick = onRefreshPings,
                    modifier = Modifier.testTag("servers_refresh_pings_btn")
                ) {
                    if (uiState.isTestingPings) {
                        CircularProgressIndicator(
                            color = themeConfig.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.ping_test_btn),
                            tint = themeConfig.primary
                        )
                    }
                }
            }

            // نوار جستجو
            OutlinedTextField(
                value = uiState.serverSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.servers_search_hint),
                        color = MutedTextGrey
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MutedTextGrey
                    )
                },
                trailingIcon = {
                    if (uiState.serverSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.close_action),
                                tint = MutedTextGrey
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeConfig.primary,
                    unfocusedBorderColor = LightBorderGrey,
                    focusedContainerColor = DanileGlassInput,
                    unfocusedContainerColor = DanileGlassInput,
                    focusedTextColor = DarkTextPrimary,
                    unfocusedTextColor = DarkTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("servers_search_input")
            )

            // دکمه‌های اسکن QR و ورود کانفیگ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenQrScanner,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DanileGlassCard,
                        contentColor = DarkTextPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("servers_scan_qr_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = themeConfig.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.scan_qr_btn),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onOpenImportConfig,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DanileGlassCard,
                        contentColor = DarkTextPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("servers_import_config_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = themeConfig.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.import_config_btn),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // فیلترهای دسته‌بندی سرورها
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    ServerFilterTab.ALL to R.string.filter_all_servers,
                    ServerFilterTab.FAVORITE to R.string.filter_favorite_servers,
                    ServerFilterTab.LOW_PING to R.string.filter_low_ping_servers,
                    ServerFilterTab.SPECIAL to R.string.filter_special_servers
                )
                tabs.forEach { (tab, labelRes) ->
                    val selected = uiState.serverFilterTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterTabSelect(tab) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = themeConfig.primary,
                            selectedLabelColor = PureDarkTextOnNeon,
                            containerColor = DanileGlassCard,
                            labelColor = MutedTextGrey
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = LightBorderGrey,
                            selectedBorderColor = themeConfig.primary
                        )
                    )
                }
            }

            // لیست سرورها
            if (servers.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DanileGlassCard,
                    border = BorderStroke(1.dp, LightBorderGrey),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.servers_empty_filter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedTextGrey,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                servers.forEach { srv ->
                    val isSelected = srv.id == uiState.selectedServer.id
                    val pingColor = when {
                        srv.ping < 45 -> DaniConnectedEmerald
                        srv.ping < 95 -> ConnectingAmber
                        else -> ErrorRed
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) themeConfig.softBg else DanileGlassCard,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) themeConfig.primary else LightBorderGrey
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectServer(srv) }
                            .testTag("server_manager_item_${srv.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(DanileGlassInput),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = srv.flag, fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${srv.country} - ${srv.city}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DarkTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (srv.isVip) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = ConnectingAmber.copy(alpha = 0.2f),
                                            border = BorderStroke(0.8.dp, ConnectingAmber.copy(alpha = 0.7f))
                                        ) {
                                            Text(
                                                text = stringResource(R.string.pro_badge_label),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.sp
                                                ),
                                                color = ConnectingAmber,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = DaniConnectedEmerald.copy(alpha = 0.16f),
                                            border = BorderStroke(0.8.dp, DaniConnectedEmerald.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = stringResource(R.string.free_server_badge),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.sp
                                                ),
                                                color = DaniConnectedEmerald,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = srv.protocol,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = themeConfig.primary
                                    )
                                    Text(text = "•", color = MutedTextGrey)
                                    Text(
                                        text = "${srv.ping} ms",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = pingColor
                                    )
                                    Text(text = "•", color = MutedTextGrey)
                                    Text(
                                        text = "بار ${srv.loadPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedTextGrey
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onToggleFavorite(srv.id) },
                                modifier = Modifier.testTag("favorite_server_btn_${srv.id}")
                            ) {
                                Icon(
                                    imageVector = if (srv.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = stringResource(R.string.filter_favorite_servers),
                                    tint = if (srv.isFavorite) ConnectingAmber else MutedTextGrey
                                )
                            }

                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.ChevronLeft,
                                contentDescription = null,
                                tint = if (isSelected) themeConfig.primary else MutedTextGrey,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // دکمه‌های سریع پایین لیست سرورها
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAutoSelectFastest,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeConfig.primary,
                        contentColor = PureDarkTextOnNeon
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auto_select_fastest_node_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.auto_select_fastest_node),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenQrScanner,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DanileGlassCard,
                        contentColor = DarkTextPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.weight(0.85f)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = themeConfig.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.scan_qr_config_btn),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ============================================================================
// تب ۳: تست سرعت، عیب‌یابی شبکه، تاریخچه اتصالات و نظرات کاربران
// ============================================================================
@Composable
fun SpeedDiagnosticsTabContent(
    uiState: VpnUiState,
    themeConfig: AppThemeConfig,
    formatTrafficMb: (Double) -> String,
    onRunFullSpeedTest: () -> Unit,
    onPingAllNodes: () -> Unit,
    onRunMtrDiagnostics: () -> Unit,
    onRunDnsLeakTest: () -> Unit,
    onOpenGrillMe: () -> Unit = {},
    onOpenLuckyWheel: () -> Unit = {},
    onSimulateUnexpectedDrop: () -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    val speedLabel = when {
        uiState.isRunningSpeedTest -> stringResource(R.string.speed_testing_label)
        uiState.downloadSpeedMbps >= 100.0 -> stringResource(R.string.speed_excellent_label)
        else -> stringResource(R.string.speed_good_label)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("diagnostics_tab_content"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.diagnostics_screen_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DarkTextPrimary
                )
                IconButton(onClick = onRunFullSpeedTest) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.run_full_speed_test_btn),
                        tint = themeConfig.primary
                    )
                }
            }

            // کارت سرعت‌سنج دایره‌ای مرکزی
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DanileGlassCard,
                border = BorderStroke(1.dp, LightBorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DaniVpnSpeedometerGauge(
                        speedMbps = if (uiState.isRunningSpeedTest) uiState.speedTestGaugeMbps else uiState.downloadSpeedMbps,
                        isTesting = uiState.isRunningSpeedTest,
                        primaryColor = themeConfig.primary,
                        secondaryColor = themeConfig.secondaryAccent,
                        statusLabel = speedLabel
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // دانلود و آپلود
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DiagnosticValueBox(
                            title = stringResource(R.string.download_label),
                            value = String.format(Locale.US, "%.1f Mbps", uiState.downloadSpeedMbps),
                            accentColor = themeConfig.secondaryAccent,
                            icon = Icons.Default.ArrowDownward,
                            modifier = Modifier.weight(1f)
                        )
                        DiagnosticValueBox(
                            title = stringResource(R.string.upload_label),
                            value = String.format(Locale.US, "%.1f Mbps", uiState.uploadSpeedMbps),
                            accentColor = themeConfig.primary,
                            icon = Icons.Default.ArrowUpward,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // پینگ، جیتر و اتلاف بسته
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmallMetricBox(
                            label = stringResource(R.string.metric_ping_label),
                            value = "${uiState.selectedServer.ping} ms",
                            modifier = Modifier.weight(1f)
                        )
                        SmallMetricBox(
                            label = stringResource(R.string.metric_jitter_label),
                            value = "${uiState.jitterMs} ms",
                            modifier = Modifier.weight(1f)
                        )
                        SmallMetricBox(
                            label = stringResource(R.string.metric_packet_loss_label),
                            value = String.format(Locale.US, "%.1f%%", uiState.packetLossPercent),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // نمودار دوتایی دانلود و آپلود
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DanileGlassInput,
                        border = BorderStroke(1.dp, LightBorderGrey.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDotLabel(color = themeConfig.secondaryAccent, label = "دانلود (Download)")
                                LegendDotLabel(color = themeConfig.primary, label = "آپلود (Upload)")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CombinedDualSpeedChart(
                                downloadSamples = uiState.downloadHistoryPoints,
                                uploadSamples = uiState.uploadHistoryPoints,
                                downloadColor = themeConfig.secondaryAccent,
                                uploadColor = themeConfig.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onRunFullSpeedTest,
                        enabled = !uiState.isRunningSpeedTest,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeConfig.primary,
                            contentColor = PureDarkTextOnNeon
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_full_speed_test_button")
                    ) {
                        if (uiState.isRunningSpeedTest) {
                            CircularProgressIndicator(
                                color = PureDarkTextOnNeon,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = stringResource(R.string.run_full_speed_test_btn),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            // ۴ دکمه عیب‌یابی سریع پایین صفحه تست سرعت
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagnosticQuickTile(
                    icon = Icons.Default.Speed,
                    label = stringResource(R.string.speed_test_btn),
                    accentColor = themeConfig.primary,
                    onClick = onRunFullSpeedTest,
                    modifier = Modifier.weight(1f)
                )
                DiagnosticQuickTile(
                    icon = Icons.Default.NetworkCheck,
                    label = stringResource(R.string.diag_ping_all_nodes),
                    accentColor = themeConfig.primary,
                    onClick = onPingAllNodes,
                    modifier = Modifier.weight(1f)
                )
                DiagnosticQuickTile(
                    icon = Icons.Default.Router,
                    label = stringResource(R.string.diag_mtr_diagnostics),
                    accentColor = themeConfig.primary,
                    onClick = onRunMtrDiagnostics,
                    modifier = Modifier.weight(1f)
                )
                DiagnosticQuickTile(
                    icon = Icons.Default.Dns,
                    label = stringResource(R.string.diag_dns_leak_test),
                    accentColor = DaniConnectedEmerald,
                    onClick = onRunDnsLeakTest,
                    modifier = Modifier.weight(1f)
                )
            }

            // کارت‌های اختصاصی Grill Me Security Audit و Lucky Spin Wheel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DanileGlassCard,
                    border = BorderStroke(1.dp, themeConfig.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenGrillMe)
                        .testTag("tools_open_grill_me_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = stringResource(R.string.grill_me_title),
                            tint = themeConfig.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.grill_me_short_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DarkTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.grill_me_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedTextGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DanileGlassCard,
                    border = BorderStroke(1.dp, ConnectingAmber.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenLuckyWheel)
                        .testTag("tools_open_lucky_wheel_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = stringResource(R.string.lucky_spin_wheel_open_btn),
                            tint = ConnectingAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.lucky_spin_wheel_open_btn),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DarkTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.lucky_box_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedTextGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // گزارش مصرف ترافیک و تاریخچه آخرین اتصالات
            TrafficReportAndConnectionHistoryCard(
                sessionTrafficFormatted = formatTrafficMb(uiState.sessionDownloadMb + uiState.sessionUploadMb),
                totalDownloadFormatted = formatTrafficMb(uiState.totalDownloadMb),
                totalUploadFormatted = formatTrafficMb(uiState.totalUploadMb),
                connectionHistory = uiState.connectionHistory,
                themeConfig = themeConfig,
                onSimulateUnexpectedDrop = onSimulateUnexpectedDrop
            )

            // بخش نظرات کاربران
            ReviewsInlineSection(
                reviews = uiState.reviews,
                themeConfig = themeConfig,
                onSubmitReview = onSubmitReview
            )
        }
    }
}

@Composable
private fun DiagnosticValueBox(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DanileGlassInput,
        border = BorderStroke(1.dp, LightBorderGrey.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedTextGrey
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = DarkTextPrimary
                )
            }
        }
    }
}

@Composable
private fun SmallMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DanileGlassInput,
        border = BorderStroke(1.dp, LightBorderGrey.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedTextGrey,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = DarkTextPrimary
            )
        }
    }
}

@Composable
private fun LegendDotLabel(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedTextGrey
        )
    }
}

@Composable
private fun DiagnosticQuickTile(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DanileGlassCard,
        border = BorderStroke(1.dp, LightBorderGrey),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = DarkTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReviewsInlineSection(
    reviews: List<UserReview>,
    themeConfig: AppThemeConfig,
    onSubmitReview: (Int, String) -> Unit
) {
    var selectedRating by rememberSaveable { mutableStateOf(5) }
    var commentText by rememberSaveable { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = DanileGlassCard,
        border = BorderStroke(1.dp, LightBorderGrey),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.reviews_screen_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DarkTextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { star ->
                    IconButton(onClick = { selectedRating = star }) {
                        Icon(
                            imageVector = if (star <= selectedRating) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = if (star <= selectedRating) ConnectingAmber else MutedTextGrey
                        )
                    }
                }
            }
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = { Text(stringResource(R.string.reviews_comment_placeholder), color = MutedTextGrey) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeConfig.primary,
                    unfocusedBorderColor = LightBorderGrey,
                    focusedContainerColor = DanileGlassInput,
                    unfocusedContainerColor = DanileGlassInput,
                    focusedTextColor = DarkTextPrimary,
                    unfocusedTextColor = DarkTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val trimmed = commentText.trim()
                    if (trimmed.isNotEmpty()) {
                        onSubmitReview(selectedRating, trimmed)
                        commentText = ""
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeConfig.primary,
                    contentColor = PureDarkTextOnNeon
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.reviews_submit_button),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            reviews.take(4).forEach { rev ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DanileGlassInput,
                    border = BorderStroke(1.dp, LightBorderGrey.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = rev.authorName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DarkTextPrimary
                            )
                            Text(
                                text = "★ ${rev.rating}/5",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ConnectingAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rev.comment,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedTextGrey
                        )
                    }
                }
            }
        }
    }
}
