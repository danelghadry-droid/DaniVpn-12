package com.example.ui.components
import com.aistudio.turbovpn.kxmp.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.model.ConnectionStatus
import com.example.model.SpeedTestState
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMetallicPalette
import com.example.ui.theme.MetallicSlate
import com.example.ui.theme.MutedSteelText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumHighlight
import com.example.ui.theme.SilverEdgeBorder
import com.example.ui.theme.SteelCardSurface
import com.example.ui.theme.SteelPulseRing
import com.example.ui.theme.SubtleSteelBorder
import com.example.viewmodel.formatDurationHms

@Composable
fun AnnouncementBar(
    isVisible: Boolean,
    message: String,
    onDismiss: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("announcement_bar"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = GunmetalSurface.copy(alpha = 0.94f)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(SilverEdgeBorder, SubtleSteelBorder, SilverEdgeBorder)
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(BrushedSteelElevated)
                            .border(1.dp, SilverEdgeBorder.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = ChromeSilver,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.announcement_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChromeSilver,
                            fontSize = 12.sp
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrushedAluminum,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("announcement_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.announcement_close_desc),
                            tint = MutedSteelText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onRestore)
                        .testTag("announcement_reopen_chip"),
                    shape = RoundedCornerShape(50),
                    color = GunmetalSurface,
                    border = BorderStroke(1.dp, SubtleSteelBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = BrushedAluminum,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.announcement_reopen),
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 11.sp,
                            color = BrushedAluminum
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedServerCard(
    server: VpnServer,
    connectionStatus: ConnectionStatus,
    lastUpdatedLabel: String = "امروز",
    syncStatusMessage: String = "در حال نمایش لیست ذخیره شده",
    isRefreshingServers: Boolean = false,
    isTestingPing: Boolean = false,
    onClick: () -> Unit,
    onQuickSelectBestServer: (() -> Unit)? = null,
    onQuickTestPing: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val pingColor = when {
        server.pingMs < 60 -> EmeraldSteel
        server.pingMs < 100 -> AmberSteel
        else -> CoralSteel
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("selected_server_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SteelCardSurface),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    ChromeSilver.copy(alpha = 0.65f),
                    SubtleSteelBorder,
                    SilverEdgeBorder.copy(alpha = 0.75f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            BrushedSteelElevated.copy(alpha = 0.65f),
                            SteelCardSurface,
                            GunmetalSurface
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Metallic Flag Container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(MetallicSlate, CarbonBlack)
                            )
                        )
                        .border(1.dp, SilverEdgeBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = server.flagEmoji,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.selected_server_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 11.sp
                        )
                        // Prominent "رایگان / Free" badge on the Home card
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (server.isFree) {
                                ChromeSilver.copy(alpha = 0.18f)
                            } else {
                                CarbonBlack.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                width = 0.9.dp,
                                color = if (server.isFree) PlatinumHighlight else SubtleSteelBorder
                            )
                        ) {
                            Text(
                                text = server.tierLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = PlatinumHighlight,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    // Country & Location
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${server.countryNameFa} • ${server.cityNameFa}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PlatinumHighlight,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${server.countryNameEn})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Server Name & Protocol
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = server.serverName,
                                style = MaterialTheme.typography.labelMedium,
                                color = ChromeSilver,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "  •  ${server.protocol}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSteelText,
                            fontSize = 10.sp
                        )
                    }
                }

                // Ping Badge + Open Server Sheet
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CarbonBlack,
                            border = BorderStroke(1.dp, pingColor.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isTestingPing) AmberSteel else pingColor)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isTestingPing) "Testing..." else "${server.pingMs} ms",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PlatinumHighlight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "لیست سرورها",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChromeSilver,
                            fontSize = 11.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = ChromeSilver,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Strip: Last Updated Time + Quick Select Server + Test Connection Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CarbonBlack.copy(alpha = 0.72f))
                    .border(0.8.dp, SubtleSteelBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("last_updated_label_home")
                ) {
                    Text(
                        text = if (isRefreshingServers) {
                            "در حال بروزرسانی لیست سرورهای رایگان..."
                        } else {
                            syncStatusMessage
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = ChromeSilver,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "آخرین بروزرسانی: $lastUpdatedLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteelText,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onQuickSelectBestServer != null) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onQuickSelectBestServer)
                                .testTag("quick_select_server_button"),
                            shape = RoundedCornerShape(8.dp),
                            color = BrushedSteelElevated,
                            border = BorderStroke(0.8.dp, SilverEdgeBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = ChromeSilver,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "انتخاب سریع",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PlatinumHighlight,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    if (onQuickTestPing != null) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isTestingPing, onClick = onQuickTestPing)
                                .testTag("home_test_connection_button"),
                            shape = RoundedCornerShape(8.dp),
                            color = GunmetalSurface,
                            border = BorderStroke(0.8.dp, ChromeSilver.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NetworkCheck,
                                    contentDescription = null,
                                    tint = if (isTestingPing) AmberSteel else EmeraldSteel,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isTestingPing) "تست..." else "تست اتصال",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PlatinumHighlight,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetallicConnectOrb(
    connectionStatus: ConnectionStatus,
    connectedSeconds: Long,
    onToggleConnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "metallic_wave_rings")

    val waveDuration = if (connectionStatus == ConnectionStatus.CONNECTING) 1500 else 2400

    val waveProgress1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = waveDuration,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave1"
    )

    val waveProgress2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = waveDuration,
                delayMillis = waveDuration / 3,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave2"
    )

    val waveProgress3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = waveDuration,
                delayMillis = (waveDuration * 2) / 3,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave3"
    )

    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "connecting_sweep"
    )

    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "soft_glow_pulse"
    )

    val statusDotColor by animateColorAsState(
        targetValue = when (connectionStatus) {
            ConnectionStatus.DISCONNECTED -> BrushedAluminum
            ConnectionStatus.CONNECTING -> AmberSteel
            ConnectionStatus.CONNECTED -> EmeraldSteel
        },
        animationSpec = tween(400),
        label = "status_dot"
    )

    // Metallic White & Active Theme Accent Silver Palette for Button & Waves
    val palette = LocalMetallicPalette.current
    val matteWhite = Color(0xFFF8FAFC)
    val brightMetallicSilver = palette.orbGlow
    val chromeHighlight = palette.primaryAccent
    val steelGreyMid = Color(0xFF525E72)
    val steelGreyDark = Color(0xFF2B3342)
    val graphiteBlack = Color(0xFF131720)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Central Circular Metallic Button with Bright Silver-White Wave Rings & Soft Glow
        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val buttonRadius = size.minDimension * 0.33f
                val maxExpandRadius = size.minDimension * 0.495f

                // 1. Soft Silver-Grey Ambient Glow around the button to separate from dark background
                val glowRadius = buttonRadius * (if (connectionStatus == ConnectionStatus.DISCONNECTED) 1.28f else 1.42f * glowPulse.coerceIn(0.92f, 1.08f))
                val glowAlpha = when (connectionStatus) {
                    ConnectionStatus.DISCONNECTED -> 0.24f
                    ConnectionStatus.CONNECTING -> 0.38f
                    ConnectionStatus.CONNECTED -> 0.44f
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            brightMetallicSilver.copy(alpha = glowAlpha),
                            chromeHighlight.copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )

                // 2. Disconnected State: Subtle static silver rings
                if (connectionStatus == ConnectionStatus.DISCONNECTED) {
                    drawCircle(
                        color = chromeHighlight.copy(alpha = 0.22f),
                        radius = size.minDimension * 0.39f,
                        center = center,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        color = brightMetallicSilver.copy(alpha = 0.12f),
                        radius = size.minDimension * 0.45f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                } else {
                    // 3. Connecting / Connected State: Bright Silver-Grey to Metallic White Wave Rings
                    val waves = listOf(waveProgress1, waveProgress2, waveProgress3)
                    waves.forEach { progress ->
                        val currentRadius =
                            buttonRadius + (maxExpandRadius - buttonRadius) * progress
                        // Smooth fade-out curve with strong initial brightness
                        val fadeOut = (1f - progress).coerceIn(0f, 1f)
                        val crispAlpha = (fadeOut * fadeOut * 0.92f).coerceIn(0f, 0.92f)
                        val softHaloAlpha = (fadeOut * 0.35f).coerceIn(0f, 0.35f)

                        // Soft outer glow halo on each wave ring for metallic luminosity
                        drawCircle(
                            color = chromeHighlight.copy(alpha = softHaloAlpha),
                            radius = currentRadius,
                            center = center,
                            style = Stroke(width = (8.5f * (1f - progress * 0.35f)).dp.toPx())
                        )

                        // Crisp, thicker metallic white-silver wave ring edge
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    matteWhite.copy(alpha = crispAlpha),
                                    brightMetallicSilver.copy(alpha = crispAlpha * 0.9f),
                                    chromeHighlight.copy(alpha = crispAlpha * 0.8f)
                                )
                            ),
                            radius = currentRadius,
                            center = center,
                            style = Stroke(width = (4.2f * (1f - progress * 0.35f)).dp.toPx())
                        )
                    }
                }

                // 4. High-visibility silver-white radar sweep arc during CONNECTING
                if (connectionStatus == ConnectionStatus.CONNECTING) {
                    drawArc(
                        color = matteWhite,
                        startAngle = sweepAngle,
                        sweepAngle = 115f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            // Outer Metallic Housing with Bright Top Silver Highlight & Chrome Rim
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .shadow(
                        elevation = if (connectionStatus == ConnectionStatus.CONNECTED) 28.dp else 18.dp,
                        shape = CircleShape,
                        ambientColor = brightMetallicSilver,
                        spotColor = matteWhite
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                chromeHighlight.copy(alpha = 0.75f), // Top silver highlight
                                steelGreyMid,                        // Steel grey upper-mid
                                steelGreyDark,                       // Dark steel
                                graphiteBlack                        // Graphite metallic black base
                            )
                        )
                    )
                    .border(
                        width = 2.2.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                matteWhite,
                                brightMetallicSilver,
                                chromeHighlight.copy(alpha = 0.65f),
                                brightMetallicSilver.copy(alpha = 0.85f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable(onClick = onToggleConnect)
                    .testTag("vpn_connect_button"),
                contentAlignment = Alignment.Center
            ) {
                // Inner Brushed Metallic Core with Top-Edge Silver Specular Highlight
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = when (connectionStatus) {
                                    ConnectionStatus.CONNECTED -> listOf(
                                        Color(0xFF7B879B), // Bright brushed steel top highlight
                                        Color(0xFF3E4859), // Mid steel grey
                                        Color(0xFF1F2531), // Dark metallic slate
                                        Color(0xFF12161F)  // Graphite black bottom
                                    )
                                    ConnectionStatus.CONNECTING -> listOf(
                                        Color(0xFF687488),
                                        Color(0xFF353E4D),
                                        Color(0xFF1B202B),
                                        Color(0xFF10141C)
                                    )
                                    ConnectionStatus.DISCONNECTED -> listOf(
                                        Color(0xFF5A6578), // Clear silver-steel top sheen
                                        Color(0xFF2D3544), // Steel grey body
                                        Color(0xFF181D27), // Deep graphite
                                        Color(0xFF0E1218)  // Metallic black base
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.6.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    matteWhite.copy(alpha = 0.95f), // Crisp top chrome edge
                                    brightMetallicSilver.copy(alpha = 0.55f),
                                    steelGreyMid.copy(alpha = 0.45f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (connectionStatus == ConnectionStatus.CONNECTED) {
                                Icons.Default.VerifiedUser
                            } else {
                                Icons.Default.PowerSettingsNew
                            },
                            contentDescription = connectionStatus.englishLabel,
                            tint = matteWhite,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (connectionStatus) {
                                ConnectionStatus.DISCONNECTED -> "CONNECT"
                                ConnectionStatus.CONNECTING -> "WAIT..."
                                ConnectionStatus.CONNECTED -> "ACTIVE"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = matteWhite,
                            fontSize = 13.sp,
                            letterSpacing = 2.2.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Connection Status Pill (Disconnected / Connecting / Connected)
        Surface(
            modifier = Modifier.testTag("connection_status_badge"),
            shape = RoundedCornerShape(50),
            color = SteelCardSurface,
            border = BorderStroke(
                width = 1.dp,
                color = if (connectionStatus == ConnectionStatus.CONNECTED) {
                    ChromeSilver.copy(alpha = 0.7f)
                } else {
                    SubtleSteelBorder
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(statusDotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = connectionStatus.englishLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlatinumHighlight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "  •  ${connectionStatus.persianLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrushedAluminum,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Connection Duration Timer (00:00:00)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = formatDurationHms(connectedSeconds),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 34.sp
                ),
                color = if (connectionStatus == ConnectionStatus.CONNECTED) {
                    PlatinumHighlight
                } else {
                    MutedSteelText.copy(alpha = 0.65f)
                },
                modifier = Modifier.testTag("connection_timer_text")
            )
        }

        Text(
            text = connectionStatus.subHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSteelText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun QuickSpeedTestCard(
    speedTestState: SpeedTestState,
    onRunSpeedTest: () -> Unit,
    onOpenDashboard: () -> Unit = onRunSpeedTest,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = speedTestState.progress,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "speed_test_progress"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDashboard)
            .testTag("quick_speed_test_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = GunmetalSurface),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(SubtleSteelBorder, SilverEdgeBorder, SubtleSteelBorder)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrushedSteelElevated)
                            .border(1.dp, SilverEdgeBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = ChromeSilver,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.quick_test_button),
                            style = MaterialTheme.typography.titleMedium,
                            color = PlatinumHighlight,
                            fontSize = 14.sp
                        )
                        Text(
                            text = speedTestState.stageLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSteelText,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = onRunSpeedTest,
                    enabled = !speedTestState.isRunning,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrushedSteelElevated,
                        contentColor = PlatinumHighlight,
                        disabledContainerColor = SteelCardSurface,
                        disabledContentColor = MutedSteelText
                    ),
                    border = BorderStroke(1.dp, SilverEdgeBorder),
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("quick_speed_test_button")
                ) {
                    Icon(
                        imageVector = if (speedTestState.isRunning) Icons.Default.Refresh else Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (speedTestState.isRunning) "در حال تست..." else "شروع تست",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp
                    )
                }
            }

            if (speedTestState.isRunning) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ChromeSilver,
                    trackColor = CarbonBlack
                )
            }

            AnimatedVisibility(
                visible = speedTestState.pingMs != null || speedTestState.downloadMbps != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpeedMetricTile(
                            label = stringResource(R.string.latency_label),
                            value = speedTestState.pingMs?.let { "$it ms" } ?: "--",
                            modifier = Modifier.weight(1f)
                        )
                        SpeedMetricTile(
                            label = stringResource(R.string.jitter_label),
                            value = speedTestState.jitterMs?.let { "$it ms" } ?: "--",
                            modifier = Modifier.weight(1f)
                        )
                        SpeedMetricTile(
                            label = stringResource(R.string.download_speed_label),
                            value = speedTestState.downloadMbps?.let { "$it Mbps" } ?: "--",
                            modifier = Modifier.weight(1f)
                        )
                        SpeedMetricTile(
                            label = stringResource(R.string.upload_speed_label),
                            value = speedTestState.uploadMbps?.let { "$it Mbps" } ?: "--",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CarbonBlack.copy(alpha = 0.85f),
        border = BorderStroke(0.8.dp, SubtleSteelBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteelText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = PlatinumHighlight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}
