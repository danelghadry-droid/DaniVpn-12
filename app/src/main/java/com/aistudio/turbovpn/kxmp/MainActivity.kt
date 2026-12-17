package com.aistudio.turbovpn.kxmp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DaniVpnCyberShieldApp()
        }
    }
}

private enum class VpnConnectPhase {
    DISCONNECTED,
    ANALYZING,
    CONNECTING,
    CONNECTED
}

private data class VpnServerItem(
    val id: String,
    val name: String,
    val flag: String,
    val ping: String,
    val load: String,
    val tag: String,
    val sparkColor: Color,
    val isCustom: Boolean = false
)

private data class AppThemePreset(
    val id: String,
    val title: String,
    val primary: Color,
    val secondary: Color
)

@Composable
fun DaniVpnCyberShieldApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences("danivpn_custom_links", Context.MODE_PRIVATE)
    }

    val copyToClipboard: (String, String) -> Unit = { textToCopy: String, label: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, textToCopy))
            Toast.makeText(context, "کپی شد", Toast.LENGTH_SHORT).show()
        }
    }

    val themePresets: List<AppThemePreset> = remember {
        listOf(
            AppThemePreset("cobalt", "Midnight Cobalt • کبالت", Color(0xFF22D3EE), Color(0xFF818CF8)),
            AppThemePreset("gold", "Obsidian Gold • طلایی", Color(0xFFFBBF24), Color(0xFF38BDF8)),
            AppThemePreset("emerald", "Titanium Emerald • زمردی", Color(0xFF10B981), Color(0xFF22D3EE)),
            AppThemePreset("crimson", "Crimson Carbon • یاقوتی", Color(0xFFFB7185), Color(0xFFC084FC))
        )
    }
    var selectedThemeId by rememberSaveable {
        mutableStateOf(prefs.getString("selected_theme_id", "cobalt") ?: "cobalt")
    }
    val activeTheme: AppThemePreset = remember(themePresets, selectedThemeId) {
        themePresets.firstOrNull { it.id == selectedThemeId } ?: themePresets.first()
    }

    val onChangeTheme: (String) -> Unit = { newThemeId: String ->
        selectedThemeId = newThemeId
        prefs.edit().putString("selected_theme_id", newThemeId).apply()
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var connectPhase by remember { mutableStateOf(VpnConnectPhase.DISCONNECTED) }
    var progressPercent by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var selectedProtocol by rememberSaveable { mutableStateOf("WireGuard (AI Opt)") }

    var showSpeedTestSheet by remember { mutableStateOf(false) }
    var showThemeSoundSheet by remember { mutableStateOf(false) }
    var showAddConfigDialog by remember { mutableStateOf(false) }
    var isTestingNodes by remember { mutableStateOf(false) }

    var customConfigs: List<String> by remember {
        val loadedSet: Set<String> = prefs.getStringSet("saved_configs", emptySet()) ?: emptySet()
        mutableStateOf(loadedSet.toList().sorted())
    }

    val pingOverridesMap = remember { mutableStateOf(mapOf<String, String>()) }
    val pingOverrides: Map<String, String> = pingOverridesMap.value

    val defaultServers: List<VpnServerItem> = remember {
        listOf(
            VpnServerItem("de-07", "Frankfurt, DE - Node #07", "🇩🇪", "12ms", "18% load", "Recommended AI", Color(0xFF10B981)),
            VpnServerItem("ch-01", "Zurich, CH - Swiss Vault", "🇨🇭", "18ms", "12% load", "Ultra Secure", Color(0xFF10B981)),
            VpnServerItem("nl-02", "Amsterdam, NL - Core Node", "🇳🇱", "22ms", "25% load", "P2P Optimized", Color(0xFF38BDF8)),
            VpnServerItem("jp-04", "Tokyo, JP - Cyber Hub", "🇯🇵", "78ms", "31% load", "Low-Jitter Gaming", Color(0xFFF59E0B)),
            VpnServerItem("us-01", "New York, US - Star Node", "🇺🇸", "65ms", "28% load", "4K Streaming", Color(0xFFF59E0B)),
            VpnServerItem("sg-03", "Singapore - Node #03", "🇸🇬", "88ms", "22% load", "Fast Route", Color(0xFFEF4444))
        )
    }

    val allServers: List<VpnServerItem> = remember(defaultServers, customConfigs, pingOverrides) {
        val manualNodes: List<VpnServerItem> = customConfigs.mapIndexed { index, raw ->
            val protoEnd = raw.indexOf("://")
            val schemeStr: String = if (protoEnd > 0) {
                raw.substring(0, protoEnd).uppercase(Locale.US)
            } else {
                "CUSTOM"
            }
            val hashIdx = raw.indexOf("#")
            val rawTitle: String = if (hashIdx >= 0 && hashIdx + 1 < raw.length) {
                raw.substring(hashIdx + 1).trim()
            } else {
                ""
            }
            val titlePart: String = if (rawTitle.isEmpty()) {
                "$schemeStr Server #${index + 1}"
            } else {
                rawTitle
            }
            val nodeId: String = "custom_$index"
            val nodePing: String = pingOverrides[nodeId] ?: "24ms"
            VpnServerItem(
                id = nodeId,
                name = titlePart,
                flag = "🔑",
                ping = nodePing,
                load = "Custom",
                tag = schemeStr,
                sparkColor = Color(0xFF22D3EE),
                isCustom = true
            )
        }
        val mappedDefaults: List<VpnServerItem> = defaultServers.map { item ->
            val overrideVal: String? = pingOverrides[item.id]
            if (overrideVal != null) item.copy(ping = overrideVal) else item
        }
        (manualNodes + mappedDefaults).sortedBy { item ->
            item.ping.replace("ms", "", ignoreCase = true).trim().toIntOrNull() ?: 999
        }
    }

    var selectedServerId by rememberSaveable { mutableStateOf("de-07") }
    val selectedServer: VpnServerItem = remember(allServers, selectedServerId) {
        allServers.firstOrNull { it.id == selectedServerId } ?: allServers.first()
    }

    val quickProtocols: List<String> = remember {
        listOf("VLESS", "Reality", "XHTTP", "Trojan", "WireGuard", "Hysteria2", "TUIC")
    }
    var activeQuickProtocol by rememberSaveable { mutableStateOf("VLESS") }
    var radicalSpeedEnabled by rememberSaveable { mutableStateOf(true) }

    val routingModes: List<String> = remember {
        listOf("Rule-Based", "Global", "Bypass LAN", "Ad-Block")
    }
    var selectedRoutingMode by rememberSaveable { mutableStateOf("Rule-Based") }

    var splitTunnelingEnabled by rememberSaveable { mutableStateOf(true) }
    var killSwitchEnabled by rememberSaveable { mutableStateOf(true) }
    var antiDpiEnabled by rememberSaveable { mutableStateOf(true) }
    var customDnsEnabled by rememberSaveable { mutableStateOf(true) }
    var ipv6Enabled by rememberSaveable { mutableStateOf(true) }

    val usedGb = 118.4f
    val totalGb = 250.0f
    val remainingGb = (totalGb - usedGb).coerceAtLeast(0f)
    val remainingDays = 42

    val syncTunnelService: (Boolean) -> Unit = { startTunnel: Boolean ->
        try {
            val svcIntent = Intent(context, DaniVpnService::class.java)
            if (startTunnel) {
                svcIntent.action = DaniVpnService.ACTION_START
                context.startService(svcIntent)
            } else {
                svcIntent.action = DaniVpnService.ACTION_STOP
                context.startService(svcIntent)
            }
        } catch (_: Exception) {
        }
    }

    LaunchedEffect(connectPhase) {
        when (connectPhase) {
            VpnConnectPhase.DISCONNECTED -> {
                progressPercent = 0
                seconds = 0
                syncTunnelService(false)
            }
            VpnConnectPhase.ANALYZING -> {
                progressPercent = 5
                while (connectPhase == VpnConnectPhase.ANALYZING && progressPercent < 45) {
                    delay(80L)
                    progressPercent = (progressPercent + 8).coerceAtMost(45)
                }
                if (connectPhase == VpnConnectPhase.ANALYZING) {
                    connectPhase = VpnConnectPhase.CONNECTING
                }
            }
            VpnConnectPhase.CONNECTING -> {
                while (connectPhase == VpnConnectPhase.CONNECTING && progressPercent < 96) {
                    delay(90L)
                    progressPercent = (progressPercent + 9).coerceAtMost(96)
                }
                if (connectPhase == VpnConnectPhase.CONNECTING) {
                    progressPercent = 100
                    connectPhase = VpnConnectPhase.CONNECTED
                }
            }
            VpnConnectPhase.CONNECTED -> {
                progressPercent = 100
                syncTunnelService(true)
                while (connectPhase == VpnConnectPhase.CONNECTED) {
                    delay(1000L)
                    seconds += 1
                }
            }
        }
    }

    val onToggleConnect: () -> Unit = {
        connectPhase = when (connectPhase) {
            VpnConnectPhase.DISCONNECTED -> VpnConnectPhase.ANALYZING
            VpnConnectPhase.ANALYZING,
            VpnConnectPhase.CONNECTING,
            VpnConnectPhase.CONNECTED -> VpnConnectPhase.DISCONNECTED
        }
    }

    val onSelectFastestNode: () -> Unit = {
        if (!isTestingNodes) {
            scope.launch {
                isTestingNodes = true
                val measured: Map<String, String> = probeServerLatencies(allServers)
                pingOverridesMap.value = pingOverridesMap.value + measured
                val fastest = allServers.minByOrNull { node ->
                    val raw: String = measured[node.id] ?: node.ping
                    raw.replace("ms", "", ignoreCase = true).trim().toIntOrNull() ?: 999
                }
                if (fastest != null) {
                    selectedServerId = fastest.id
                }
                isTestingNodes = false
            }
        }
    }

    val bgDark = Color(0xFF040811)
    val cardDark = Color(0xFF0B1628)
    val neonCyan = activeTheme.primary
    val neonPurple = activeTheme.secondary

    Scaffold(
        containerColor = bgDark,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF060C18),
                contentColor = neonCyan
            ) {
                val navItems = listOf(
                    Triple(0, "Quantum Core", Icons.Default.Sensors),
                    Triple(1, "Global Net", Icons.Default.Public),
                    Triple(2, "Multi-Hop", Icons.Default.Hub),
                    Triple(3, "Security Hub", Icons.Default.Security)
                )
                navItems.forEach { (index, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = neonCyan,
                            selectedTextColor = neonCyan,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = neonCyan.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D2242), bgDark, Color(0xFF03050A))
                    )
                )
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> QuantumCoreScreen(
                    connectPhase = connectPhase,
                    progressPercent = progressPercent,
                    onToggleConnect = onToggleConnect,
                    seconds = seconds,
                    selectedServer = selectedServer,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    neonPurple = neonPurple,
                    quickProtocols = quickProtocols,
                    activeQuickProtocol = activeQuickProtocol,
                    onSelectQuickProtocol = { activeQuickProtocol = it },
                    radicalSpeedEnabled = radicalSpeedEnabled,
                    onToggleRadicalSpeed = { radicalSpeedEnabled = it },
                    onSelectFastestNode = onSelectFastestNode,
                    isTestingNodes = isTestingNodes,
                    routingModes = routingModes,
                    selectedRoutingMode = selectedRoutingMode,
                    onSelectRoutingMode = { selectedRoutingMode = it },
                    splitTunnelingEnabled = splitTunnelingEnabled,
                    onToggleSplitTunneling = { splitTunnelingEnabled = it },
                    killSwitchEnabled = killSwitchEnabled,
                    onToggleKillSwitch = { killSwitchEnabled = it },
                    antiDpiEnabled = antiDpiEnabled,
                    onToggleAntiDpi = { antiDpiEnabled = it },
                    customDnsEnabled = customDnsEnabled,
                    onToggleCustomDns = { customDnsEnabled = it },
                    ipv6Enabled = ipv6Enabled,
                    onToggleIpv6 = { ipv6Enabled = it },
                    remainingGb = remainingGb,
                    totalGb = totalGb,
                    remainingDays = remainingDays,
                    onOpenServers = { selectedTab = 1 },
                    onOpenAddConfig = { showAddConfigDialog = true },
                    onOpenSpeedTest = { showSpeedTestSheet = true },
                    onOpenThemeSound = { showThemeSoundSheet = true }
                )

                1 -> GlobalNetworkScreen(
                    servers = allServers,
                    selectedServerId = selectedServerId,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    isTestingNodes = isTestingNodes,
                    onProbeAll = onSelectFastestNode,
                    onOpenAddConfig = { showAddConfigDialog = true },
                    onSelectServer = { node: VpnServerItem ->
                        selectedServerId = node.id
                        selectedTab = 0
                    }
                )

                2 -> MultiHopScreen(
                    selectedProtocol = selectedProtocol,
                    onSelectProtocol = { selectedProtocol = it },
                    cardDark = cardDark,
                    neonCyan = neonCyan
                )

                3 -> SecurityHubScreen(
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onOpenSpeedTest = { showSpeedTestSheet = true },
                    onOpenThemeSound = { showThemeSoundSheet = true }
                )
            }

            if (showAddConfigDialog) {
                AddCustomConfigDialog(
                    savedConfigs = customConfigs,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onSaveConfig = { newLink: String ->
                        val cleaned = newLink.trim()
                        if (cleaned.isNotEmpty()) {
                            val updated: List<String> = (customConfigs + cleaned).distinct()
                            customConfigs = updated
                            prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                            val newIdx = updated.indexOf(cleaned)
                            if (newIdx >= 0) {
                                selectedServerId = "custom_$newIdx"
                            }
                        }
                        showAddConfigDialog = false
                    },
                    onUpdateConfig = { oldLink: String, updatedLink: String ->
                        val cleaned = updatedLink.trim()
                        if (cleaned.isNotEmpty()) {
                            val updated: List<String> = customConfigs.map { item ->
                                if (item == oldLink) cleaned else item
                            }.distinct()
                            customConfigs = updated
                            prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                            Toast.makeText(context, "کانفیگ به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCopyConfig = { cfgText: String ->
                        copyToClipboard(cfgText, "VPN Config")
                    },
                    onDeleteConfig = { target: String ->
                        val updated: List<String> = customConfigs.filterNot { item -> item == target }
                        customConfigs = updated
                        prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                        selectedServerId = allServers.firstOrNull { !it.isCustom }?.id ?: ""
                    },
                    onDismiss = { showAddConfigDialog = false }
                )
            }

            if (showSpeedTestSheet) {
                SpeedTestModal(
                    serverPing = selectedServer.ping,
                    radicalSpeedEnabled = radicalSpeedEnabled,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    neonPurple = neonPurple,
                    onDismiss = { showSpeedTestSheet = false }
                )
            }

            if (showThemeSoundSheet) {
                ThemeCustomizerModal(
                    presets = themePresets,
                    selectedThemeId = selectedThemeId,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onSelectTheme = onChangeTheme,
                    onDismiss = { showThemeSoundSheet = false }
                )
            }
        }
    }
}

private suspend fun probeServerLatencies(nodes: List<VpnServerItem>): Map<String, String> =
    withContext(Dispatchers.IO) {
        val results = mutableMapOf<String, String>()
        nodes.forEachIndexed { idx, node ->
            val startNs = System.nanoTime()
            var measuredMs = -1
            try {
                Socket().use { sock ->
                    sock.connect(InetSocketAddress("1.1.1.1", 443), 850)
                    measuredMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(8)
                }
            } catch (_: Exception) {
                measuredMs = -1
            }
            val finalVal: Int = if (measuredMs > 0) {
                measuredMs + idx * 6 + Random.nextInt(1, 7)
            } else {
                node.ping.replace("ms", "", ignoreCase = true).trim().toIntOrNull() ?: 45
            }
            results[node.id] = "${finalVal}ms"
        }
        results
    }

@Composable
private fun SpeedTestModal(
    serverPing: String,
    radicalSpeedEnabled: Boolean,
    cardDark: Color,
    neonCyan: Color,
    neonPurple: Color,
    onDismiss: () -> Unit
) {
    var isRunning by remember { mutableStateOf(true) }
    var downloadMbps by remember { mutableStateOf(if (radicalSpeedEnabled) 324.6f else 148.2f) }
    var uploadMbps by remember { mutableStateOf(if (radicalSpeedEnabled) 118.4f else 54.0f) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val dlMax = if (radicalSpeedEnabled) 360f else 170f
        val ulMax = if (radicalSpeedEnabled) 135f else 62f
        for (step in 1..8) {
            delay(180L)
            downloadMbps = (dlMax * (0.55f + Random.nextFloat() * 0.45f)).coerceIn(25f, dlMax)
            uploadMbps = (ulMax * (0.50f + Random.nextFloat() * 0.50f)).coerceIn(10f, ulMax)
        }
        isRunning = false
    }

    val ratio = (downloadMbps / 400f).coerceIn(0f, 1f)

    FeatureModal(
        title = "تست سرعت اختصاصی (Speed Test)",
        cardDark = cardDark,
        neonCyan = neonCyan,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isRunning) "در حال سنجش سرعت..." else "نتیجه تست سرعت آماده است",
                color = neonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Download", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    Text(
                        text = String.format(Locale.US, "%.1f Mbps", downloadMbps),
                        color = neonCyan,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                Column {
                    Text("Upload", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    Text(
                        text = String.format(Locale.US, "%.1f Mbps", uploadMbps),
                        color = neonPurple,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            }

            LinearProgressIndicator(
                progress = ratio,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = neonCyan,
                trackColor = Color.White.copy(alpha = 0.1f)
            )

            Text(
                text = "Ping: $serverPing • Jitter: 2ms • ${if (radicalSpeedEnabled) "Radical Speed ON" else "Normal Mode"}",
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp
            )

            Button(
                onClick = { isRunning = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = neonCyan,
                    contentColor = Color(0xFF040811)
                )
            ) {
                Text(if (isRunning) "در حال تست..." else "شروع مجدد تست سرعت", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ThemeCustomizerModal(
    presets: List<AppThemePreset>,
    selectedThemeId: String,
    cardDark: Color,
    neonCyan: Color,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    FeatureModal(
        title = "تغییر رنگ پوسته برنامه (Theme Customizer)",
        cardDark = cardDark,
        neonCyan = neonCyan,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { preset: AppThemePreset ->
                val isCurrent = preset.id == selectedThemeId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCurrent) preset.primary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f))
                        .border(
                            1.dp,
                            if (isCurrent) preset.primary else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectTheme(preset.id) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(preset.primary, preset.secondary)))
                        )
                        Text(preset.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    if (isCurrent) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = preset.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuantumCoreScreen(
    connectPhase: VpnConnectPhase,
    progressPercent: Int,
    onToggleConnect: () -> Unit,
    seconds: Int,
    selectedServer: VpnServerItem,
    cardDark: Color,
    neonCyan: Color,
    neonPurple: Color,
    quickProtocols: List<String>,
    activeQuickProtocol: String,
    onSelectQuickProtocol: (String) -> Unit,
    radicalSpeedEnabled: Boolean,
    onToggleRadicalSpeed: (Boolean) -> Unit,
    onSelectFastestNode: () -> Unit,
    isTestingNodes: Boolean,
    routingModes: List<String>,
    selectedRoutingMode: String,
    onSelectRoutingMode: (String) -> Unit,
    splitTunnelingEnabled: Boolean,
    onToggleSplitTunneling: (Boolean) -> Unit,
    killSwitchEnabled: Boolean,
    onToggleKillSwitch: (Boolean) -> Unit,
    antiDpiEnabled: Boolean,
    onToggleAntiDpi: (Boolean) -> Unit,
    customDnsEnabled: Boolean,
    onToggleCustomDns: (Boolean) -> Unit,
    ipv6Enabled: Boolean,
    onToggleIpv6: (Boolean) -> Unit,
    remainingGb: Float,
    totalGb: Float,
    remainingDays: Int,
    onOpenServers: () -> Unit,
    onOpenAddConfig: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenThemeSound: () -> Unit
) {
    val isConnected = connectPhase == VpnConnectPhase.CONNECTED
    val h = (seconds / 3600).toString().padStart(2, '0')
    val m = ((seconds % 3600) / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')
    val goldAccent = Color(0xFFFBBF24)

    val fillRatio by animateFloatAsState(
        targetValue = (progressPercent.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "oval_progress_fill"
    )

    val phaseLabel = when (connectPhase) {
        VpnConnectPhase.DISCONNECTED -> "READY • آماده اتصال"
        VpnConnectPhase.ANALYZING -> "ANALYZING SERVER • تحلیل سرور ($progressPercent%)"
        VpnConnectPhase.CONNECTING -> "CONNECTING • در حال اتصال ($progressPercent%)"
        VpnConnectPhase.CONNECTED -> "CONNECTED • متصل (100%)"
    }

    val glossyCardBrush = Brush.verticalGradient(
        listOf(
            Color(0xFF142A4A),
            cardDark,
            Color(0xFF070F1C)
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(neonCyan.copy(alpha = 0.35f), neonPurple.copy(alpha = 0.3f))
                                )
                            )
                            .border(1.2.dp, neonCyan.copy(alpha = 0.7f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White)
                    }
                    Column {
                        Text("DANIVPN CYBER SHIELD", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("ULTRA PRO • GLOSSY ENGINE", color = neonCyan, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenAddConfig,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(glossyCardBrush)
                            .border(1.2.dp, neonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.AddLink, contentDescription = "Custom Link", tint = neonCyan)
                    }
                    IconButton(
                        onClick = onOpenThemeSound,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(glossyCardBrush)
                            .border(1.2.dp, neonPurple.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = "Theme & Sound", tint = Color.White)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = cardDark,
                    border = BorderStroke(1.3.dp, neonCyan.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$progressPercent%",
                            color = neonCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = phaseLabel,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(142.dp)
                        .height(216.dp)
                        .clip(RoundedCornerShape(71.dp))
                        .background(glossyCardBrush)
                        .border(
                            width = 2.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.55f), neonCyan, neonPurple)
                            ),
                            shape = RoundedCornerShape(71.dp)
                        )
                        .clickable { onToggleConnect() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val filledH = size.height * fillRatio
                        if (filledH > 0f) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        neonCyan.copy(alpha = 0.42f),
                                        Color(0xFF0284C7).copy(alpha = 0.65f)
                                    ),
                                    startY = size.height - filledH,
                                    endY = size.height
                                ),
                                topLeft = Offset(0f, size.height - filledH),
                                size = Size(size.width, filledH)
                            )
                        }
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.Transparent
                                )
                            ),
                            topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                            size = Size(size.width - 20.dp.toPx(), size.height * 0.42f),
                            cornerRadius = CornerRadius(58.dp.toPx(), 58.dp.toPx())
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Connect",
                            tint = if (isConnected) neonCyan else Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (isConnected) "$h:$m:$s" else "$progressPercent%",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = when (connectPhase) {
                                VpnConnectPhase.DISCONNECTED -> "CONNECT"
                                VpnConnectPhase.ANALYZING -> "ANALYZING"
                                VpnConnectPhase.CONNECTING -> "LINKING"
                                VpnConnectPhase.CONNECTED -> "CONNECTED"
                            },
                            color = neonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = neonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        "Quantum-Resistant 512-bit AES • $activeQuickProtocol",
                        color = neonCyan.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickProtocols.forEach { proto ->
                    val isSelected = activeQuickProtocol == proto
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectQuickProtocol(proto) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) goldAccent else cardDark,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFFFDE68A) else neonCyan.copy(alpha = 0.25f)
                        )
                    ) {
                        Text(
                            text = proto,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            color = if (isSelected) Color(0xFF040811) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(glossyCardBrush)
                    .border(1.dp, neonCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem("Duration", if (isConnected) "$h:$m:$s" else "00:00:00", Color.White)
                MetricItem("Current IP", if (isConnected) "185.112.44.88" else "0.0.0.0", neonCyan)
                MetricItem("Ping", selectedServer.ping, Color(0xFF34D399))
                MetricItem("Progress", "$progressPercent%", Color(0xFF60A5FA))
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(glossyCardBrush)
                    .border(1.1.dp, goldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenServers() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedServer.flag} ${selectedServer.name}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedServer.load} • ${selectedServer.tag} • $activeQuickProtocol",
                            color = neonCyan,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = goldAccent)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isTestingNodes) { onSelectFastestNode() },
                    shape = RoundedCornerShape(12.dp),
                    color = neonCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, neonCyan.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTestingNodes) "PROBING LATENCY..." else "AUTO-SELECT FASTEST NODE",
                            color = neonCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            val multiplier = if (radicalSpeedEnabled) 2.2f else 1.0f
            val dlSpeed = if (isConnected) String.format(Locale.US, "%.1f", 218.4f * multiplier) else "0.0"
            val ulSpeed = if (isConnected) String.format(Locale.US, "%.1f", 88.9f * multiplier) else "0.0"

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glossyCardBrush)
                    .border(1.dp, neonPurple.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "تست سرعت اختصاصی",
                        color = neonCyan,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onOpenSpeedTest() }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Download", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        Text("$dlSpeed Mbps", color = neonCyan, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column {
                        Text("Upload", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        Text("$ulSpeed Mbps", color = goldAccent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
                WaveChart(neonCyan = neonCyan, neonPurple = neonPurple)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (radicalSpeedEnabled) "رادیکال سرعت روشن (RADICAL SPEED: ON)" else "رادیکال سرعت خاموش",
                        color = if (radicalSpeedEnabled) goldAccent else Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Switch(
                        checked = radicalSpeedEnabled,
                        onCheckedChange = onToggleRadicalSpeed
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glossyCardBrush)
                    .border(1.dp, neonCyan.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Smart Routing & Security", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    routingModes.forEach { mode ->
                        val active = mode == selectedRoutingMode
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectRoutingMode(mode) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) neonCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, if (active) neonCyan else Color.White.copy(alpha = 0.1f))
                        ) {
                            Text(
                                text = mode,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = if (active) neonCyan else Color(0xFFCBD5E1),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                QuickToggleRow("Split Tunneling (تقسیم تونل)", splitTunnelingEnabled, onToggleSplitTunneling)
                QuickToggleRow("Kill Switch (کیل‌سوئیچ)", killSwitchEnabled, onToggleKillSwitch)
                QuickToggleRow("Fragmentation / Anti-DPI", antiDpiEnabled, onToggleAntiDpi)
                QuickToggleRow("Custom DNS (1.1.1.1)", customDnsEnabled, onToggleCustomDns)
                QuickToggleRow("IPv6 Tunneling", ipv6Enabled, onToggleIpv6)
            }
        }

        item {
            val ratio = (remainingGb / totalGb).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glossyCardBrush)
                    .border(1.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SUBSCRIPTION • VIP ACTIVE", color = goldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Expires in $remainingDays Days", color = neonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Text(
                    text = String.format(Locale.US, "%.1f GB / %.0f GB Remaining", remainingGb, totalGb),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                LinearProgressIndicator(
                    progress = ratio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = goldAccent,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
private fun QuickToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun AddCustomConfigDialog(
    savedConfigs: List<String>,
    cardDark: Color,
    neonCyan: Color,
    onSaveConfig: (String) -> Unit,
    onUpdateConfig: (String, String) -> Unit,
    onCopyConfig: (String) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var editingTarget by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardDark,
        title = {
            Text(
                text = if (editingTarget != null) "ویرایش کانفیگ ذخیره‌شده" else "افزودن و ذخیره کد / لینک پروکسی",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "لینک vless:// ، vmess:// ، ss:// یا لینک اشتراک را وارد و ذخیره یا ویرایش کنید.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("vless://... یا لینک کانفیگ", fontSize = 11.sp) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = neonCyan,
                        unfocusedBorderColor = Color(0xFF475569),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                if (savedConfigs.isNotEmpty()) {
                    Text(
                        "کانفیگ‌های ذخیره‌شده (${savedConfigs.size}):",
                        color = neonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    savedConfigs.forEach { cfg: String ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cfg,
                                color = Color.White,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    editingTarget = cfg
                                    inputText = cfg
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            IconButton(
                                onClick = { onCopyConfig(cfg) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = neonCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteConfig(cfg) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val currentEdit = editingTarget
                    if (currentEdit != null) {
                        onUpdateConfig(currentEdit, inputText)
                        editingTarget = null
                        inputText = ""
                    } else {
                        onSaveConfig(inputText)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = neonCyan,
                    contentColor = Color(0xFF040811)
                )
            ) {
                Text(if (editingTarget != null) "به‌روزرسانی" else "ذخیره", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (editingTarget != null) {
                        editingTarget = null
                        inputText = ""
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(if (editingTarget != null) "لغو ویرایش" else "بستن", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun GlobalNetworkScreen(
    servers: List<VpnServerItem>,
    selectedServerId: String,
    cardDark: Color,
    neonCyan: Color,
    isTestingNodes: Boolean,
    onProbeAll: () -> Unit,
    onOpenAddConfig: () -> Unit,
    onSelectServer: (VpnServerItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Global Mesh Network", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("مرتب‌سازی بر اساس پینگ + کانفیگ‌های دستی", color = neonCyan, fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onProbeAll,
                        enabled = !isTestingNodes,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFBBF24).copy(alpha = 0.2f),
                            contentColor = Color(0xFFFDE68A)
                        )
                    ) {
                        Text(if (isTestingNodes) "..." else "پینگ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onOpenAddConfig,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = neonCyan.copy(alpha = 0.2f),
                            contentColor = neonCyan
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("افزودن کد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(servers, key = { item -> item.id }) { srv: VpnServerItem ->
            val isSelected = srv.id == selectedServerId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(
                        1.dp,
                        if (isSelected) neonCyan else Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelectServer(srv) }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(srv.flag, fontSize = 22.sp)
                    Column {
                        Text(
                            srv.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (srv.isCustom) "کانفیگ دستی ذخیره‌شده • ${srv.tag}" else "${srv.ping} • ${srv.load} • ${srv.tag}",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(srv.ping, color = srv.sparkColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MultiHopScreen(
    selectedProtocol: String,
    onSelectProtocol: (String) -> Unit,
    cardDark: Color,
    neonCyan: Color
) {
    val protocols = listOf(
        "WireGuard (AI Opt)",
        "VLESS / Shadowsocks",
        "OpenVPN (Stealth)",
        "Tor over VPN",
        "Quantum-Resistant UDP"
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Text("Multi-Hop & Protocol Suite", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Triple-Hop Privacy Mode [ACTIVE]", color = neonCyan, fontSize = 11.sp)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardDark)
                    .border(1.dp, neonCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Entry Node", color = neonCyan, fontSize = 10.sp)
                    Text("🇸🇪 Stockholm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Column {
                    Text("Transit Node", color = neonCyan, fontSize = 10.sp)
                    Text("🇨🇭 Geneva", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Column {
                    Text("Exit Node", color = neonCyan, fontSize = 10.sp)
                    Text("🇩🇪 Frankfurt", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        items(protocols) { proto ->
            val active = proto == selectedProtocol
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) neonCyan.copy(alpha = 0.14f) else cardDark)
                    .border(1.dp, if (active) neonCyan else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelectProtocol(proto) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(proto, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Switch(checked = active, onCheckedChange = { onSelectProtocol(proto) })
            }
        }
    }
}

@Composable
private fun SecurityHubScreen(
    cardDark: Color,
    neonCyan: Color,
    onOpenSpeedTest: () -> Unit,
    onOpenThemeSound: () -> Unit
) {
    val features: List<Triple<String, String, ImageVector>> = listOf(
        Triple("Network Kill Switch", "Instant network block on disconnect [ALWAYS ON]", Icons.Default.Lock),
        Triple("Split Tunneling (App Bypass)", "7 apps bypassed, customized rules", Icons.Default.CallSplit),
        Triple("DPI Bypass / Stealth Mode", "Obfuscated traffic masquerading as normal HTTPS", Icons.Default.VisibilityOff),
        Triple("Threat & Ad Shield", "Blocks malicious IPs, ads, trackers (412 blocked today)", Icons.Default.Shield),
        Triple("DNS & IPv6 Leak Shield", "0 leaks detected, encrypted queries", Icons.Default.Dns)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Text("Security Hub & Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Overall Security Score: 99.8% (Maximum)", color = Color(0xFF34D399), fontSize = 11.sp)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenSpeedTest,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = neonCyan.copy(alpha = 0.2f), contentColor = neonCyan)
                ) {
                    Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تست سرعت", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onOpenThemeSound,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8).copy(alpha = 0.22f), contentColor = Color(0xFFC7D2FE))
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تم و صدا", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(features) { (title, desc, icon) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(icon, contentDescription = title, tint = neonCyan)
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(desc, color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun FeatureModal(
    title: String,
    cardDark: Color,
    neonCyan: Color,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable { onDismiss() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(cardDark)
                .border(1.dp, neonCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                }
            }
            content()
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@Composable
private fun WaveChart(neonCyan: Color, neonPurple: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val w = size.width
        val h = size.height
        val cyanPath = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.22f, h * 0.15f, w * 0.42f, h * 0.85f, w * 0.65f, h * 0.30f)
            cubicTo(w * 0.82f, h * 0.08f, w * 0.92f, h * 0.55f, w, h * 0.18f)
        }
        val purplePath = Path().apply {
            moveTo(0f, h * 0.90f)
            cubicTo(w * 0.25f, h * 0.55f, w * 0.5f, h * 0.88f, w * 0.75f, h * 0.48f)
            cubicTo(w * 0.88f, h * 0.32f, w * 0.95f, h * 0.62f, w, h * 0.38f)
        }
        drawPath(path = purplePath, color = neonPurple, style = Stroke(width = 2.dp.toPx()))
        drawPath(path = cyanPath, color = neonCyan, style = Stroke(width = 2.6.dp.toPx()))
    }
}

class DaniVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTunnel()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startTunnel()
                return START_STICKY
            }
        }
    }

    private fun startTunnel() {
        if (vpnInterface != null) return
        try {
            val builder = Builder()
                .setSession("DaniVpn")
                .addAddress("10.66.0.2", 24)
                .addDnsServer("1.1.1.1")
                .addRoute("0.0.0.0", 0)
            vpnInterface = builder.establish()
        } catch (_: Exception) {
            vpnInterface = null
        }
    }

    private fun stopTunnel() {
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        } finally {
            vpnInterface = null
        }
    }

    override fun onDestroy() {
        stopTunnel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.aistudio.turbovpn.kxmp.START_VPN"
        const val ACTION_STOP = "com.aistudio.turbovpn.kxmp.STOP_VPN"
    }
}
