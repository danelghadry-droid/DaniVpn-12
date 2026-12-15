package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ServerFilterTab
import com.example.model.ServerPingTestResult
import com.example.model.VpnServer
import com.example.ui.theme.AmberSteel
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CoralSteel
import com.example.ui.theme.DeepNavyBlack
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.MetallicSlate
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SubtleSteelBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSelectionSheet(
    servers: List<VpnServer>,
    fastestFreeServer: VpnServer,
    freeServersCount: Int,
    allServersCount: Int,
    selectedServer: VpnServer,
    selectedServerId: String,
    subscriptionUrlInput: String,
    activeFilterTab: ServerFilterTab,
    isRefreshingServers: Boolean,
    lastUpdatedLabel: String,
    syncStatusMessage: String,
    pingTestResult: ServerPingTestResult,
    onSubscriptionUrlChange: (String) -> Unit,
    onFetchSubscriptionServers: () -> Unit,
    onFilterTabChange: (ServerFilterTab) -> Unit,
    onSelectServer: (String) -> Unit,
    onAutoConnectFastestServer: () -> Unit,
    onQuickSelectBestServer: () -> Unit,
    onRefreshServers: () -> Unit,
    onTestServerPing: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepNavyBlack,
        contentColor = PlatinumHighlight,
        scrimColor = CarbonBlack.copy(alpha = 0.82f)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 22.dp)
                    .testTag("server_selection_sheet")
            ) {
                // Sheet Header + Last Updated Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.server_list_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = PlatinumHighlight
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = ChromeSilver,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "آخرین بروزرسانی: $lastUpdatedLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrushedAluminum,
                                fontSize = 11.sp,
                                modifier = Modifier.testTag("sheet_last_updated_text")
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_server_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.dialog_close_button),
                            tint = BrushedAluminum
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 1. Free Subscription URL / Base64 Input Box + "دریافت سرورهای رایگان" Button
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = GunmetalSurface,
                    border = BorderStroke(1.dp, SubtleSteelBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = ChromeSilver,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "لینک اشتراک رایگان (Base64 / VLESS / VMess / Trojan / SS)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChromeSilver,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(
                                    value = subscriptionUrlInput,
                                    onValueChange = onSubscriptionUrlChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.labelMedium.copy(
                                        color = PlatinumHighlight,
                                        fontSize = 11.sp
                                    ),
                                    placeholder = {
                                        Text(
                                            text = "https://.../sub.txt or vless://...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MutedSteelText,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ChromeSilver,
                                        unfocusedBorderColor = SubtleSteelBorder,
                                        focusedContainerColor = CarbonBlack,
                                        unfocusedContainerColor = CarbonBlack,
                                        cursorColor = PlatinumHighlight
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sheet_subscription_url_input")
                                )
                            }

                            Button(
                                onClick = onFetchSubscriptionServers,
                                enabled = !isRefreshingServers,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrushedSteelElevated,
                                    contentColor = PlatinumHighlight
                                ),
                                border = BorderStroke(1.dp, ChromeSilver),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("fetch_free_servers_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "دریافت سرورهای رایگان",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Filter Tabs: Free Servers (رایگان / Free) vs All Servers (همه سرورها)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CarbonBlack)
                        .border(1.dp, SubtleSteelBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterTabChip(
                        title = "سرورهای رایگان (Free)",
                        countBadge = "$freeServersCount",
                        isSelected = activeFilterTab == ServerFilterTab.FREE_ONLY,
                        onClick = { onFilterTabChange(ServerFilterTab.FREE_ONLY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_tab_free_servers")
                    )
                    FilterTabChip(
                        title = "همه سرورها",
                        countBadge = "$allServersCount",
                        isSelected = activeFilterTab == ServerFilterTab.ALL_SERVERS,
                        onClick = { onFilterTabChange(ServerFilterTab.ALL_SERVERS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_tab_all_servers")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Action Toolbar: "بروزرسانی لیست سرورها" & "تست اتصال"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isRefreshingServers, onClick = onRefreshServers)
                            .testTag("refresh_servers_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = BrushedSteelElevated,
                        border = BorderStroke(1.dp, SilverEdgeBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "بروزرسانی لیست سرورها",
                                tint = PlatinumHighlight,
                                modifier = Modifier
                                    .size(16.dp)
                                    .rotate(if (isRefreshingServers) spinDegrees else 0f)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isRefreshingServers) "در حال بروزرسانی..." else "بروزرسانی لیست سرورها",
                                style = MaterialTheme.typography.labelLarge,
                                color = PlatinumHighlight,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                enabled = !pingTestResult.isTesting,
                                onClick = { onTestServerPing(selectedServerId) }
                            )
                            .testTag("test_selected_server_ping_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = SteelCardSurface,
                        border = BorderStroke(1.dp, ChromeSilver.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = "تست اتصال سرور",
                                tint = EmeraldSteel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (pingTestResult.isTesting) "تست..." else "تست اتصال سرور انتخاب‌شده",
                                style = MaterialTheme.typography.labelLarge,
                                color = PlatinumHighlight,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Loading bar during server refresh or ping test
                AnimatedVisibility(
                    visible = isRefreshingServers || pingTestResult.isTesting,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = PlatinumHighlight,
                            trackColor = CarbonBlack
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4. Prominent "اتصال خودکار به سریع‌ترین سرور رایگان" (Auto Select / Best Ping) at the top of the list
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(onClick = onAutoConnectFastestServer)
                        .testTag("auto_connect_fastest_server_card"),
                    shape = RoundedCornerShape(15.dp),
                    color = BrushedSteelElevated,
                    border = BorderStroke(
                        width = 1.4.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(PlatinumHighlight, SilverEdgeBorder, ChromeSilver)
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MetallicSlate)
                                    .border(1.dp, PlatinumHighlight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = PlatinumHighlight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "اتصال خودکار به سریع‌ترین سرور رایگان",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlatinumHighlight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "پیشنهاد فعلی: ${fastestFreeServer.flagEmoji} ${fastestFreeServer.serverName} (${fastestFreeServer.countryNameFa})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrushedAluminum,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CarbonBlack,
                                border = BorderStroke(1.dp, EmeraldSteel.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "Best: ${fastestFreeServer.pingMs} ms",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSteel,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 5. Server List
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(servers, key = { it.id }) { server ->
                        val isSelected = server.id == selectedServerId
                        ServerListItem(
                            server = server,
                            isSelected = isSelected,
                            onClick = { onSelectServer(server.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Status & Source Footer
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ping_test_result_banner"),
                    shape = RoundedCornerShape(10.dp),
                    color = CarbonBlack.copy(alpha = 0.8f),
                    border = BorderStroke(0.8.dp, SubtleSteelBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = ChromeSilver,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = syncStatusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrushedAluminum,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterTabChip(
    title: String,
    countBadge: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) BrushedSteelElevated else CarbonBlack,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) ChromeSilver else SubtleSteelBorder.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) PlatinumHighlight else MutedSteelText,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) MetallicSlate else GunmetalSurface,
                border = BorderStroke(
                    0.8.dp,
                    if (isSelected) PlatinumHighlight else SubtleSteelBorder
                )
            ) {
                Text(
                    text = countBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) PlatinumHighlight else BrushedAluminum,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun ServerListItem(
    server: VpnServer,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val pingColor = when {
        server.pingMs < 60 -> EmeraldSteel
        server.pingMs < 100 -> AmberSteel
        else -> CoralSteel
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("server_item_${server.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) BrushedSteelElevated else GunmetalSurface,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            brush = if (isSelected) {
                Brush.horizontalGradient(listOf(PlatinumHighlight, SilverEdgeBorder, ChromeSilver))
            } else {
                Brush.horizontalGradient(listOf(SubtleSteelBorder, SubtleSteelBorder))
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MetallicSlate else SteelCardSurface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) PlatinumHighlight else SubtleSteelBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = server.flagEmoji, fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${server.countryNameFa} • ${server.cityNameFa}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatinumHighlight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (server.isFree) {
                            ChromeSilver.copy(alpha = 0.16f)
                        } else {
                            CarbonBlack
                        },
                        border = BorderStroke(
                            width = 0.9.dp,
                            color = if (server.isFree) PlatinumHighlight else SilverEdgeBorder
                        )
                    ) {
                        Text(
                            text = server.tierLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (server.isFree) PlatinumHighlight else BrushedAluminum,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = ChromeSilver,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = server.serverName,
                                style = MaterialTheme.typography.labelMedium,
                                color = ChromeSilver,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (isSelected) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldSteel.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, EmeraldSteel)
                        ) {
                            Text(
                                text = "انتخاب‌شده",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSteel,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = server.protocol,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSteelText,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "بار: ${server.loadPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteelText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonBlack,
                        border = BorderStroke(1.dp, pingColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(pingColor)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${server.pingMs} ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlatinumHighlight,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Icon(
                    imageVector = if (isSelected) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = if (isSelected) "سرور انتخاب‌شده" else "انتخاب سرور",
                    tint = if (isSelected) PlatinumHighlight else SilverEdgeBorder,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
