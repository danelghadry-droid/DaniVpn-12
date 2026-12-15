package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.AppThemePreset
import com.example.model.InfoDialogType
import com.example.model.TunnelApp
import com.example.ui.components.SoundEffectsCard
import com.example.ui.components.ThemeCustomizerCard
import com.example.ui.theme.BrushedAluminum
import com.example.ui.theme.BrushedSteelElevated
import com.example.ui.theme.CarbonBlack
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DeepNavyBlack
import com.example.ui.theme.EmeraldSteel
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.LocalMetallicPalette
import com.example.ui.theme.MetallicSlate
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SubtleSteelBorder
import com.example.viewmodel.DaniVpnUiState

@Composable
fun SettingsScreen(
    uiState: DaniVpnUiState,
    onBackToHome: () -> Unit,
    onSubscriptionUrlChange: (String) -> Unit,
    onFetchSubscriptionServers: () -> Unit,
    onSelectThemePreset: (AppThemePreset) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onTestSoundEffect: () -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleSplitTunneling: (Boolean) -> Unit,
    onToggleTunnelApp: (String) -> Unit,
    onSetAllTunnelApps: (Boolean) -> Unit,
    onOpenInfoDialog: (InfoDialogType) -> Unit,
    onCloseInfoDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val scrollState = rememberScrollState()
    val selectedAppsCount = uiState.tunnelApps.count { it.isSelected }
    val palette = LocalMetallicPalette.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.backgroundTop, palette.backgroundMid, palette.backgroundBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Top Settings Header with Back Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SteelCardSurface)
                            .border(1.dp, SilverEdgeBorder, RoundedCornerShape(12.dp))
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.back_to_home_desc),
                            tint = PlatinumHighlight
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = PlatinumHighlight
                        )
                        Text(
                            text = "پیکربندی امنیتی، اشتراک رایگان و مسیریابی DaniVpn",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 12.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = GunmetalSurface,
                    border = BorderStroke(1.dp, SubtleSteelBorder)
                ) {
                    Text(
                        text = "v1.0.0",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChromeSilver,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section A: Theme Customizer & Sound Effects
            Text(
                text = stringResource(R.string.appearance_and_audio_section),
                style = MaterialTheme.typography.labelLarge,
                color = palette.primaryAccent,
                modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
            )

            ThemeCustomizerCard(
                selectedPreset = uiState.selectedThemePreset,
                onSelectPreset = onSelectThemePreset
            )

            Spacer(modifier = Modifier.height(14.dp))

            SoundEffectsCard(
                soundEnabled = uiState.soundEffectsEnabled,
                soundVolume = uiState.soundVolume,
                onToggleSound = onToggleSoundEffects,
                onVolumeChange = onSoundVolumeChange,
                onTestSound = onTestSoundEffect
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Section 0: Free Subscription URL (Base64 / VLESS / VMess / Trojan / SS)
            Text(
                text = "لینک اشتراک رایگان (Free Subscription)",
                style = MaterialTheme.typography.labelLarge,
                color = ChromeSilver,
                modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_subscription_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SteelCardSurface),
                border = BorderStroke(1.dp, SilverEdgeBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "آدرس لینک اشتراک یا کانفیگ‌های Base64 / متنی",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatinumHighlight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "پشتیبانی از لینک‌های اشتراک Base64 و خطوط vless://، vmess://، trojan:// و ss:// با استخراج خودکار نام سرور بعد از #",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrushedAluminum,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        androidx.compose.material3.OutlinedTextField(
                            value = uiState.subscriptionUrlInput,
                            onValueChange = onSubscriptionUrlChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                color = PlatinumHighlight,
                                fontSize = 11.sp
                            ),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChromeSilver,
                                unfocusedBorderColor = SubtleSteelBorder,
                                focusedContainerColor = CarbonBlack,
                                unfocusedContainerColor = CarbonBlack,
                                cursorColor = PlatinumHighlight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_subscription_url_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onFetchSubscriptionServers,
                        enabled = !uiState.isRefreshingServers,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrushedSteelElevated,
                            contentColor = PlatinumHighlight
                        ),
                        border = BorderStroke(1.dp, ChromeSilver),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("settings_fetch_subscription_button")
                    ) {
                        Text(
                            text = if (uiState.isRefreshingServers) {
                                "در حال دریافت سرورهای رایگان..."
                            } else {
                                "دریافت سرورهای رایگان"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Section 1: Security & Network Routing
            Text(
                text = stringResource(R.string.security_and_routing_section),
                style = MaterialTheme.typography.labelLarge,
                color = ChromeSilver,
                modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
            )

            // Kill Switch Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kill_switch_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SteelCardSurface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (uiState.killSwitchEnabled) SilverEdgeBorder else SubtleSteelBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleKillSwitch(!uiState.killSwitchEnabled) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrushedSteelElevated)
                            .border(1.dp, SilverEdgeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockPerson,
                            contentDescription = null,
                            tint = if (uiState.killSwitchEnabled) PlatinumHighlight else MutedSteelText,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.kill_switch_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PlatinumHighlight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (uiState.killSwitchEnabled) {
                                    EmeraldSteel.copy(alpha = 0.15f)
                                } else {
                                    CarbonBlack
                                },
                                border = BorderStroke(
                                    0.8.dp,
                                    if (uiState.killSwitchEnabled) EmeraldSteel else SubtleSteelBorder
                                )
                            ) {
                                Text(
                                    text = if (uiState.killSwitchEnabled) "محافظت فعال" else "غیرفعال",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (uiState.killSwitchEnabled) EmeraldSteel else MutedSteelText,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.kill_switch_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrushedAluminum,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Switch(
                        checked = uiState.killSwitchEnabled,
                        onCheckedChange = onToggleKillSwitch,
                        colors = metallicSwitchColors(),
                        modifier = Modifier.testTag("kill_switch_toggle")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Split Tunneling Card + App Checklist
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("split_tunneling_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SteelCardSurface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (uiState.splitTunnelingEnabled) SilverEdgeBorder else SubtleSteelBorder
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSplitTunneling(!uiState.splitTunnelingEnabled) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrushedSteelElevated)
                                .border(1.dp, SilverEdgeBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallSplit,
                                contentDescription = null,
                                tint = if (uiState.splitTunnelingEnabled) PlatinumHighlight else MutedSteelText,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.split_tunneling_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlatinumHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CarbonBlack,
                                    border = BorderStroke(0.8.dp, SubtleSteelBorder)
                                ) {
                                    Text(
                                        text = "$selectedAppsCount/${uiState.tunnelApps.size} برنامه",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChromeSilver,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.split_tunneling_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrushedAluminum,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Switch(
                            checked = uiState.splitTunnelingEnabled,
                            onCheckedChange = onToggleSplitTunneling,
                            colors = metallicSwitchColors(),
                            modifier = Modifier.testTag("split_tunneling_toggle")
                        )
                    }

                    // Expandable Checklist of Sample Applications
                    AnimatedVisibility(
                        visible = uiState.splitTunnelingEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GunmetalSurface.copy(alpha = 0.9f))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            HorizontalDivider(
                                color = SubtleSteelBorder,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.split_tunneling_apps_header),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChromeSilver,
                                    fontSize = 12.sp
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSetAllTunnelApps(true) }
                                            .testTag("select_all_apps_button"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = BrushedSteelElevated,
                                        border = BorderStroke(0.8.dp, SilverEdgeBorder)
                                    ) {
                                        Text(
                                            text = "انتخاب همه",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PlatinumHighlight,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSetAllTunnelApps(false) }
                                            .testTag("deselect_all_apps_button"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = CarbonBlack,
                                        border = BorderStroke(0.8.dp, SubtleSteelBorder)
                                    ) {
                                        Text(
                                            text = "حذف همه",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSteelText,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.tunnelApps.forEach { app ->
                                    TunnelAppRow(
                                        app = app,
                                        onToggle = { onToggleTunnelApp(app.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Guide, About Us, Support
            Text(
                text = stringResource(R.string.info_and_support_section),
                style = MaterialTheme.typography.labelLarge,
                color = ChromeSilver,
                modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsInfoItemCard(
                    title = stringResource(R.string.guide_title),
                    subtitle = stringResource(R.string.guide_subtitle),
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    testTag = "settings_guide_item",
                    onClick = { onOpenInfoDialog(InfoDialogType.GUIDE) }
                )

                SettingsInfoItemCard(
                    title = stringResource(R.string.about_title),
                    subtitle = stringResource(R.string.about_subtitle),
                    icon = Icons.Default.Info,
                    testTag = "settings_about_item",
                    onClick = { onOpenInfoDialog(InfoDialogType.ABOUT) }
                )

                SettingsInfoItemCard(
                    title = stringResource(R.string.support_title),
                    subtitle = stringResource(R.string.support_subtitle),
                    icon = Icons.Default.SupportAgent,
                    testTag = "settings_support_item",
                    onClick = { onOpenInfoDialog(InfoDialogType.SUPPORT) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Info Modal Dialog when Guide / About / Support is clicked
        uiState.activeInfoDialog?.let { dialogType ->
            InfoDialogModal(
                dialogType = dialogType,
                onDismiss = onCloseInfoDialog
            )
        }
    }
}

@Composable
private fun TunnelAppRow(
    app: TunnelApp,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag("tunnel_app_row_${app.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (app.isSelected) BrushedSteelElevated else CarbonBlack.copy(alpha = 0.7f),
        border = BorderStroke(
            width = 1.dp,
            color = if (app.isSelected) SilverEdgeBorder else SubtleSteelBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (app.isSelected) MetallicSlate else SteelCardSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    tint = if (app.isSelected) PlatinumHighlight else MutedSteelText,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PlatinumHighlight,
                    fontSize = 14.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.categoryFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrushedAluminum,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "(${app.packageName})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSteelText,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Checkbox(
                checked = app.isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = ChromeSilver,
                    uncheckedColor = SilverEdgeBorder,
                    checkmarkColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("tunnel_app_checkbox_${app.id}")
            )
        }
    }
}

@Composable
private fun SettingsInfoItemCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SteelCardSurface),
        border = BorderStroke(1.dp, SubtleSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrushedSteelElevated)
                    .border(1.dp, SilverEdgeBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChromeSilver,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PlatinumHighlight,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSteelText,
                    fontSize = 12.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = ChromeSilver
            )
        }
    }
}

@Composable
private fun InfoDialogModal(
    dialogType: InfoDialogType,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("info_dialog_modal"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavyBlack),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(PlatinumHighlight, SilverEdgeBorder, SubtleSteelBorder)
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BrushedSteelElevated,
                            border = BorderStroke(1.dp, SilverEdgeBorder)
                        ) {
                            Text(
                                text = dialogType.badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = PlatinumHighlight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GunmetalSurface)
                                .testTag("info_dialog_close_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.dialog_close_button),
                                tint = ChromeSilver,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = dialogType.titleFa,
                        style = MaterialTheme.typography.titleLarge,
                        color = PlatinumHighlight
                    )
                    Text(
                        text = dialogType.subtitleEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSteelText,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        dialogType.bulletPoints.forEach { point ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SteelCardSurface,
                                border = BorderStroke(0.8.dp, SubtleSteelBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 3.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(BrushedSteelElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = ChromeSilver,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PlatinumHighlight,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = dialogType.footerNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrushedAluminum,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("info_dialog_confirm_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrushedSteelElevated,
                            contentColor = PlatinumHighlight
                        ),
                        border = BorderStroke(1.dp, ChromeSilver)
                    ) {
                        Text(
                            text = "متوجه شدم",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun metallicSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = ObsidianBlack,
    checkedTrackColor = ChromeSilver,
    checkedBorderColor = PlatinumHighlight,
    uncheckedThumbColor = BrushedAluminum,
    uncheckedTrackColor = CarbonBlack,
    uncheckedBorderColor = SilverEdgeBorder
)
