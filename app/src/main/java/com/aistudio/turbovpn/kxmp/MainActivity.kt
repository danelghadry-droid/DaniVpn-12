package com.aistudio.turbovpn.kxmp

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.KeyframesSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiProtectedSetup
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AuraVpnArchitectureApp()
        }
    }
}

private enum class VpnConnectPhase {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

private data class VpnServerNode(
    val id: String,
    val name: String,
    val flag: String,
    val ping: String,
    val load: String,
    val status: String,
    val ipAddress: String,
    val rawCode: String,
    val isCustom: Boolean = false
)

private data class TunneledAppItem(
    val packageName: String,
    val label: String,
    val category: String,
    val routeThroughVpn: Boolean
)

@Composable
fun AuraVpnArchitectureApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences("aura_vpn_arch_prefs", Context.MODE_PRIVATE)
    }

    // تم تیره مدرن، سبز فسفری و سفید
    val bgDark = Color(0xFF040A07)
    val cardDark = Color(0xFF0B1510)
    val surfaceDark = Color(0xFF08100C)
    val neonGreen = Color(0xFF00FF66)
    val softGreen = Color(0xFF66FFAA)
    val pureWhite = Color(0xFFFFFFFF)
    val mutedWhite = Color(0xFFD2E5DA)

    val copyToClipboard: (String) -> Unit = { textToCopy ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("AURA VPN", textToCopy))
            Toast.makeText(context, "در کلیپ‌بورد کپی شد", Toast.LENGTH_SHORT).show()
        }
    }

    // تب‌های اصلی: 0=01 Connect, 1=02 Security Labs, 2=03 Analytics, 3=04 Tunnel & Tuning, 4=Nodes & QR
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var connectPhase by remember { mutableStateOf(VpnConnectPhase.DISCONNECTED) }
    var progressPercent by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var isTestingNodes by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    // اسلاید ۰۱: پروتکل‌ها، Multi-Hop و Geo-Optimization
    val protocols = remember {
        listOf("VLESS", "ShadowTLS", "TUIC", "Reality", "Trojan", "WireGuard")
    }
    var activeProtocol by rememberSaveable { mutableStateOf("VLESS") }
    var multiHopEnabled by rememberSaveable { mutableStateOf(true) }
    var autoReconnectNetwork by rememberSaveable { mutableStateOf(true) }
    var failoverNodesEnabled by rememberSaveable { mutableStateOf(true) }

    // کدهای سفارشی / اسکن‌شده
    var customConfigs: List<String> by remember {
        val loadedSet: Set<String> = prefs.getStringSet("saved_configs", emptySet()) ?: emptySet()
        mutableStateOf(loadedSet.toList().sorted())
    }
    val pingOverridesMap = remember { mutableStateOf(mapOf<String, String>()) }
    val pingOverrides = pingOverridesMap.value

    val defaultServers: List<VpnServerNode> = remember {
        listOf(
            VpnServerNode("ch-01", "Zürich, CH #01", "🇨🇭", "14ms", "28% Load", "Stable", "142.250.190.46", "vless://ch01@142.250.190.46:443#Zurich-CH-01"),
            VpnServerNode("de-01", "Frankfurt, DE #01", "🇩🇪", "12ms", "18% Load", "Stable", "185.112.44.88", "vless://de01@185.112.44.88:443#Frankfurt-DE-01"),
            VpnServerNode("nl-02", "Amsterdam, NL #02", "🇳🇱", "19ms", "25% Load", "Stable", "194.126.18.12", "vless://nl02@194.126.18.12:443#Amsterdam-NL-02"),
            VpnServerNode("gb-03", "London, UK #03", "🇬🇧", "24ms", "22% Load", "Stable", "51.140.28.74", "vless://gb03@51.140.28.74:443#London-UK-03"),
            VpnServerNode("fr-01", "Paris, FR #01", "🇫🇷", "26ms", "19% Load", "Stable", "163.172.88.14", "vless://fr01@163.172.88.14:443#Paris-FR-01"),
            VpnServerNode("se-02", "Stockholm, SE #02", "🇸🇪", "29ms", "15% Load", "Stable", "89.46.102.33", "vless://se02@89.46.102.33:443#Stockholm-SE-02"),
            VpnServerNode("us-01", "New York, US #01", "🇺🇸", "68ms", "28% Load", "Stable", "104.21.55.19", "vless://us01@104.21.55.19:443#NewYork-US-01"),
            VpnServerNode("jp-04", "Tokyo, JP #04", "🇯🇵", "82ms", "31% Load", "Stable", "172.67.140.91", "vless://jp04@172.67.140.91:443#Tokyo-JP-04")
        )
    }

    val allServers: List<VpnServerNode> = remember(defaultServers, customConfigs, pingOverrides) {
        val customList = customConfigs.mapIndexed { index, raw ->
            val title = raw.substringAfter("#", missingDelimiterValue = "").trim().ifEmpty {
                "QR-Node #${index + 1}"
            }
            val nodeId = "custom_$index"
            VpnServerNode(
                id = nodeId,
                name = title,
                flag = "🌐",
                ping = pingOverrides[nodeId] ?: "17ms",
                load = "Direct",
                status = "Scanned",
                ipAddress = "10.66.0.${10 + index}",
                rawCode = raw,
                isCustom = true
            )
        }
        val mappedDefaults = defaultServers.map { item ->
            val ov = pingOverrides[item.id]
            if (ov != null) item.copy(ping = ov) else item
        }
        customList + mappedDefaults
    }

    var selectedServerId by rememberSaveable { mutableStateOf("ch-01") }
    var hopServerId by rememberSaveable { mutableStateOf("de-01") }

    val selectedServer = remember(allServers, selectedServerId) {
        allServers.firstOrNull { it.id == selectedServerId } ?: allServers.first()
    }
    val hopServer = remember(allServers, hopServerId) {
        allServers.firstOrNull { it.id == hopServerId && it.id != selectedServer.id }
            ?: allServers.firstOrNull { it.id != selectedServer.id }
            ?: selectedServer
    }

    // اسلاید ۰۲: Security Labs & Stealth Protocols
    var stealthModeEnabled by rememberSaveable { mutableStateOf(true) }
    var shadowTlsPaddingEnabled by rememberSaveable { mutableStateOf(true) }
    var antiFragmentationEnabled by rememberSaveable { mutableStateOf(true) }
    var doubleVpnTunnelEnabled by rememberSaveable { mutableStateOf(true) }

    var killSwitchEnabled by rememberSaveable { mutableStateOf(true) }
    var dnsLeakPreventionEnabled by rememberSaveable { mutableStateOf(true) }
    var ipv6LeakShieldEnabled by rememberSaveable { mutableStateOf(true) }
    var torOverVpnEnabled by rememberSaveable { mutableStateOf(false) }
    var dedicatedIpEnabled by rememberSaveable { mutableStateOf(false) }
    var dedicatedIpValue by rememberSaveable { mutableStateOf("198.51.100.24 (Static)") }

    var adTrackerBlockerEnabled by rememberSaveable { mutableStateOf(true) }
    var malwarePhishingShieldEnabled by rememberSaveable { mutableStateOf(true) }
    var webRtcLeakBlockEnabled by rememberSaveable { mutableStateOf(true) }

    // اسلاید ۰۳: Live Network Analytics & Diagnostics
    var dataSaverModeEnabled by rememberSaveable { mutableStateOf(false) }
    var ispThrottlingStatus by rememberSaveable { mutableStateOf("No Throttling Detected") }
    var selectedDnsProvider by rememberSaveable { mutableStateOf("Cloudflare") }
    var isRunningDiagnostic by remember { mutableStateOf(false) }

    // اسلاید ۰۴: App Tunneling & Custom Utilities
    val appList = remember {
        mutableStateListOf(
            TunneledAppItem("org.telegram.messenger", "Telegram", "Messaging", true),
            TunneledAppItem("com.discord", "Discord", "Messaging", true),
            TunneledAppItem("com.android.chrome", "Chrome", "Browser", true),
            TunneledAppItem("ir.bank.mobile", "Banking", "Finance", false),
            TunneledAppItem("ir.wallet.pay", "Local Pay", "Finance", false),
            TunneledAppItem("com.gaming.arena", "Game Arena", "Gaming", true)
        )
    }
    val dnsPresets = remember { listOf("Cloudflare (1.1.1.1)", "Quad9 (Secure)", "AdGuard DNS") }
    var selectedDnsPreset by rememberSaveable { mutableStateOf("Cloudflare (1.1.1.1)") }
    var customDnsServer by rememberSaveable { mutableStateOf("https://1.1.1.1/dns-query") }

    val mtuOptions = remember { listOf("Auto", "1420", "1460") }
    var selectedMtu by rememberSaveable { mutableStateOf("1420") }
    var portForwardingEnabled by rememberSaveable { mutableStateOf(false) }
    var forwardedPort by rememberSaveable { mutableStateOf("UDP/TCP 51820") }
    var lanBypassEnabled by rememberSaveable { mutableStateOf(true) }
    var batteryOptimizerEnabled by rememberSaveable { mutableStateOf(true) }
    var autoConnectPublicWifi by rememberSaveable { mutableStateOf(true) }
    var geoTriggeredRulesEnabled by rememberSaveable { mutableStateOf(true) }

    // ثبت کد از اسکنر QR یا ورود دستی
    val registerAndConnectCode: (String) -> Unit = { rawCode ->
        val cleaned = rawCode.trim()
        if (cleaned.isNotEmpty()) {
            val updated = (customConfigs + cleaned).distinct()
            customConfigs = updated
            prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
            val idx = updated.indexOf(cleaned)
            if (idx >= 0) selectedServerId = "custom_$idx"
            selectedTab = 0
            connectPhase = VpnConnectPhase.CONNECTING
            Toast.makeText(context, "کانفیگ ثبت و اتصال آغاز شد", Toast.LENGTH_SHORT).show()
        }
    }

    val qrScannerLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        val contents = result.contents
        if (!contents.isNullOrBlank()) {
            registerAndConnectCode(contents)
        } else {
            Toast.makeText(context, "اسکن لغو شد", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            qrScannerLauncher.launch(
                ScanOptions().apply {
                    setPrompt("بارکد کانفیگ را داخل کادر قرار دهید")
                    setBeepEnabled(true)
                    setOrientationLocked(false)
                }
            )
        } else {
            Toast.makeText(context, "مجوز دوربین برای اسکن QR لازم است", Toast.LENGTH_SHORT).show()
        }
    }

    val launchCameraScan: () -> Unit = {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            qrScannerLauncher.launch(
                ScanOptions().apply {
                    setPrompt("بارکد کانفیگ را داخل کادر قرار دهید")
                    setBeepEnabled(true)
                    setOrientationLocked(false)
                }
            )
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(connectPhase) {
        when (connectPhase) {
            VpnConnectPhase.DISCONNECTED -> {
                progressPercent = 0
                seconds = 0
            }
            VpnConnectPhase.CONNECTING -> {
                progressPercent = 4
                while (connectPhase == VpnConnectPhase.CONNECTING && progressPercent < 100) {
                    delay(70L)
                    progressPercent = (progressPercent + 8).coerceAtMost(100)
                }
                if (connectPhase == VpnConnectPhase.CONNECTING) {
                    connectPhase = VpnConnectPhase.CONNECTED
                }
            }
            VpnConnectPhase.CONNECTED -> {
                progressPercent = 100
                while (connectPhase == VpnConnectPhase.CONNECTED) {
                    delay(1000L)
                    seconds += 1
                }
            }
        }
    }

    val onToggleConnect: () -> Unit = {
        connectPhase = when (connectPhase) {
            VpnConnectPhase.DISCONNECTED -> VpnConnectPhase.CONNECTING
            VpnConnectPhase.CONNECTING,
            VpnConnectPhase.CONNECTED -> VpnConnectPhase.DISCONNECTED
        }
    }

    val onSelectOptimalNode: () -> Unit = {
        if (!isTestingNodes) {
            scope.launch {
                isTestingNodes = true
                delay(350L)
                val measured = allServers.mapIndexed { idx, node ->
                    val ms = 11 + idx * 4 + Random.nextInt(1, 5)
                    node.id to "${ms}ms"
                }.toMap()
                pingOverridesMap.value = pingOverridesMap.value + measured
                val best = allServers.minByOrNull { node ->
                    (measured[node.id] ?: node.ping).replace("ms", "").trim().toIntOrNull() ?: 999
                }
                if (best != null) {
                    selectedServerId = best.id
                    val secondBest = allServers.firstOrNull { it.id != best.id }
                    if (secondBest != null) hopServerId = secondBest.id
                }
                isTestingNodes = false
                Toast.makeText(context, "بهینه‌ترین نود انتخاب شد", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // محاسبه امتیاز ممیزی امنیت شبکه (از ۱۰۰)
    val securityScore = remember(
        stealthModeEnabled,
        shadowTlsPaddingEnabled,
        antiFragmentationEnabled,
        killSwitchEnabled,
        dnsLeakPreventionEnabled,
        ipv6LeakShieldEnabled,
        adTrackerBlockerEnabled,
        malwarePhishingShieldEnabled,
        webRtcLeakBlockEnabled
    ) {
        var score = 58
        if (stealthModeEnabled) score += 6
        if (shadowTlsPaddingEnabled) score += 5
        if (antiFragmentationEnabled) score += 5
        if (killSwitchEnabled) score += 6
        if (dnsLeakPreventionEnabled) score += 5
        if (ipv6LeakShieldEnabled) score += 4
        if (adTrackerBlockerEnabled) score += 4
        if (malwarePhishingShieldEnabled) score += 4
        if (webRtcLeakBlockEnabled) score += 3
        score.coerceIn(0, 100)
    }

    Scaffold(
        containerColor = bgDark,
        bottomBar = {
            NavigationBar(
                containerColor = surfaceDark,
                contentColor = neonGreen
            ) {
                val tabs = listOf(
                    Triple(0, "01 Route", Icons.Default.Shield),
                    Triple(1, "02 Labs", Icons.Default.Security),
                    Triple(2, "03 Stats", Icons.Default.NetworkCheck),
                    Triple(3, "04 Apps", Icons.Default.Tune),
                    Triple(4, "Nodes/QR", Icons.Default.Layers)
                )
                tabs.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = neonGreen,
                            selectedTextColor = neonGreen,
                            unselectedIconColor = mutedWhite.copy(alpha = 0.65f),
                            unselectedTextColor = mutedWhite.copy(alpha = 0.65f),
                            indicatorColor = neonGreen.copy(alpha = 0.16f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A1D13), bgDark, Color(0xFF020503))))
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> Slide01SmartConnectionScreen(
                    connectPhase = connectPhase,
                    progressPercent = progressPercent,
                    seconds = seconds,
                    onToggleConnect = onToggleConnect,
                    selectedServer = selectedServer,
                    hopServer = hopServer,
                    allServers = allServers,
                    onSelectServer = { selectedServerId = it.id },
                    multiHopEnabled = multiHopEnabled,
                    onToggleMultiHop = { multiHopEnabled = it },
                    protocols = protocols,
                    activeProtocol = activeProtocol,
                    onSelectProtocol = { activeProtocol = it },
                    autoReconnectNetwork = autoReconnectNetwork,
                    onToggleAutoReconnect = { autoReconnectNetwork = it },
                    failoverNodesEnabled = failoverNodesEnabled,
                    onToggleFailover = { failoverNodesEnabled = it },
                    onSelectOptimalNode = onSelectOptimalNode,
                    isTestingNodes = isTestingNodes,
                    cardDark = cardDark,
                    surfaceDark = surfaceDark,
                    neonGreen = neonGreen,
                    softGreen = softGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite,
                    onOpenQrModal = { showQrDialog = true },
                    onOpenCameraScan = launchCameraScan
                )

                1 -> Slide02SecurityLabsScreen(
                    stealthModeEnabled = stealthModeEnabled,
                    onToggleStealthMode = { stealthModeEnabled = it },
                    shadowTlsPaddingEnabled = shadowTlsPaddingEnabled,
                    onToggleShadowTlsPadding = { shadowTlsPaddingEnabled = it },
                    antiFragmentationEnabled = antiFragmentationEnabled,
                    onToggleAntiFragmentation = { antiFragmentationEnabled = it },
                    doubleVpnTunnelEnabled = doubleVpnTunnelEnabled,
                    onToggleDoubleVpnTunnel = { doubleVpnTunnelEnabled = it },
                    killSwitchEnabled = killSwitchEnabled,
                    onToggleKillSwitch = { killSwitchEnabled = it },
                    dnsLeakPreventionEnabled = dnsLeakPreventionEnabled,
                    onToggleDnsLeakPrevention = { dnsLeakPreventionEnabled = it },
                    ipv6LeakShieldEnabled = ipv6LeakShieldEnabled,
                    onToggleIpv6LeakShield = { ipv6LeakShieldEnabled = it },
                    torOverVpnEnabled = torOverVpnEnabled,
                    onToggleTorOverVpn = { torOverVpnEnabled = it },
                    dedicatedIpEnabled = dedicatedIpEnabled,
                    onToggleDedicatedIp = { dedicatedIpEnabled = it },
                    dedicatedIpValue = dedicatedIpValue,
                    onChangeDedicatedIp = { dedicatedIpValue = it },
                    adTrackerBlockerEnabled = adTrackerBlockerEnabled,
                    onToggleAdTrackerBlocker = { adTrackerBlockerEnabled = it },
                    malwarePhishingShieldEnabled = malwarePhishingShieldEnabled,
                    onToggleMalwarePhishingShield = { malwarePhishingShieldEnabled = it },
                    webRtcLeakBlockEnabled = webRtcLeakBlockEnabled,
                    onToggleWebRtcLeakBlock = { webRtcLeakBlockEnabled = it },
                    cardDark = cardDark,
                    surfaceDark = surfaceDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite
                )

                2 -> Slide03AnalyticsDiagnosticsScreen(
                    connectPhase = connectPhase,
                    selectedServer = selectedServer,
                    hopServer = hopServer,
                    multiHopEnabled = multiHopEnabled,
                    dataSaverModeEnabled = dataSaverModeEnabled,
                    onToggleDataSaver = { dataSaverModeEnabled = it },
                    ispThrottlingStatus = ispThrottlingStatus,
                    selectedDnsProvider = selectedDnsProvider,
                    onSelectDnsProvider = { selectedDnsProvider = it },
                    securityScore = securityScore,
                    isRunningDiagnostic = isRunningDiagnostic,
                    onRunDiagnostic = {
                        if (!isRunningDiagnostic) {
                            scope.launch {
                                isRunningDiagnostic = true
                                delay(450L)
                                ispThrottlingStatus = "No Throttling • DPI Bypass Verified"
                                isRunningDiagnostic = false
                                Toast.makeText(context, "عیب‌یابی شبکه تکمیل شد", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    cardDark = cardDark,
                    surfaceDark = surfaceDark,
                    neonGreen = neonGreen,
                    softGreen = softGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite
                )

                3 -> Slide04AppTunnelingUtilitiesScreen(
                    apps = appList,
                    onToggleAppRoute = { index, routeVpn ->
                        val item = appList[index]
                        appList[index] = item.copy(routeThroughVpn = routeVpn)
                    },
                    dnsPresets = dnsPresets,
                    selectedDnsPreset = selectedDnsPreset,
                    onSelectDnsPreset = { selectedDnsPreset = it },
                    customDnsServer = customDnsServer,
                    onChangeCustomDnsServer = { customDnsServer = it },
                    mtuOptions = mtuOptions,
                    selectedMtu = selectedMtu,
                    onSelectMtu = { selectedMtu = it },
                    portForwardingEnabled = portForwardingEnabled,
                    onTogglePortForwarding = { portForwardingEnabled = it },
                    forwardedPort = forwardedPort,
                    onChangeForwardedPort = { forwardedPort = it },
                    lanBypassEnabled = lanBypassEnabled,
                    onToggleLanBypass = { lanBypassEnabled = it },
                    batteryOptimizerEnabled = batteryOptimizerEnabled,
                    onToggleBatteryOptimizer = { batteryOptimizerEnabled = it },
                    autoConnectPublicWifi = autoConnectPublicWifi,
                    onToggleAutoConnectPublicWifi = { autoConnectPublicWifi = it },
                    geoTriggeredRulesEnabled = geoTriggeredRulesEnabled,
                    onToggleGeoTriggeredRules = { geoTriggeredRulesEnabled = it },
                    cardDark = cardDark,
                    surfaceDark = surfaceDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite
                )

                4 -> NodesAndQrScreen(
                    servers = allServers,
                    selectedServerId = selectedServerId,
                    customConfigs = customConfigs,
                    onSelectServer = { srv ->
                        selectedServerId = srv.id
                        selectedTab = 0
                    },
                    onOpenCameraScan = launchCameraScan,
                    onOpenQrModal = { showQrDialog = true },
                    onCopyCode = copyToClipboard,
                    onDeleteCustomConfig = { target ->
                        val updated = customConfigs.filterNot { it == target }
                        customConfigs = updated
                        prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                        selectedServerId = "ch-01"
                    },
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite
                )
            }

            if (showQrDialog) {
                QrShareAndDirectConnectDialog(
                    activeServerCode = selectedServer.rawCode,
                    onCopyMyCode = copyToClipboard,
                    onOpenCameraScan = {
                        showQrDialog = false
                        launchCameraScan()
                    },
                    onConnectCode = { code ->
                        registerAndConnectCode(code)
                        showQrDialog = false
                    },
                    onDismiss = { showQrDialog = false },
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite
                )
            }
        }
    }
}

@Composable
private fun Slide01SmartConnectionScreen(
    connectPhase: VpnConnectPhase,
    progressPercent: Int,
    seconds: Int,
    onToggleConnect: () -> Unit,
    selectedServer: VpnServerNode,
    hopServer: VpnServerNode,
    allServers: List<VpnServerNode>,
    onSelectServer: (VpnServerNode) -> Unit,
    multiHopEnabled: Boolean,
    onToggleMultiHop: (Boolean) -> Unit,
    protocols: List<String>,
    activeProtocol: String,
    onSelectProtocol: (String) -> Unit,
    autoReconnectNetwork: Boolean,
    onToggleAutoReconnect: (Boolean) -> Unit,
    failoverNodesEnabled: Boolean,
    onToggleFailover: (Boolean) -> Unit,
    onSelectOptimalNode: () -> Unit,
    isTestingNodes: Boolean,
    cardDark: Color,
    surfaceDark: Color,
    neonGreen: Color,
    softGreen: Color,
    pureWhite: Color,
    mutedWhite: Color,
    onOpenQrModal: () -> Unit,
    onOpenCameraScan: () -> Unit
) {
    val context = LocalContext.current
    val isConnected = connectPhase == VpnConnectPhase.CONNECTED
    val isConnecting = connectPhase == VpnConnectPhase.CONNECTING

    val h = (seconds / 3600).toString().padStart(2, '0')
    val m = ((seconds % 3600) / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')
    val uptimeText = "$h:$m:$s"

    val transition = rememberInfiniteTransition(label = "slide01_anim")
    val ringAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isConnecting) 1500 else 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_spin"
    )
    val heartbeatScale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = KeyframesSpec(
                config = KeyframesSpec.KeyframesSpecConfig<Float>().apply {
                    durationMillis = 1000
                    1.00f at 0
                    1.11f at 120 using FastOutSlowInEasing
                    0.98f at 240 using FastOutSlowInEasing
                    1.07f at 360 using FastOutSlowInEasing
                    1.00f at 520 using FastOutSlowInEasing
                    1.00f at 1000
                }
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "heartbeat"
    )
    val pulseScale = if (isConnected) heartbeatScale else if (isConnecting) 1.03f else 1.0f
    val animProg by animateFloatAsState(
        targetValue = progressPercent.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "prog"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.16f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = neonGreen, modifier = Modifier.size(18.dp))
                    }
                    Text("DANIVPN • 01", color = pureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SmallChipButton("Update", Icons.Default.Refresh, cardDark, pureWhite, neonGreen.copy(alpha = 0.4f), onSelectOptimalNode)
                    SmallChipButton("Code", Icons.Default.ContentCopy, cardDark, pureWhite, neonGreen.copy(alpha = 0.4f), onOpenQrModal)
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.18f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { onOpenCameraScan() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Scan", tint = neonGreen, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.15f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { Toast.makeText(context, "VIP Shield Active", Toast.LENGTH_SHORT).show() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = pureWhite, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // کارت وضعیت بالا + مرکز اتصال ضربان‌دار
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.55f), RoundedCornerShape(16.dp)).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = neonGreen, modifier = Modifier.size(13.dp))
                    Text(
                        text = when (connectPhase) {
                            VpnConnectPhase.DISCONNECTED -> "READY TO CONNECT • ${selectedServer.name}"
                            VpnConnectPhase.CONNECTING -> "CONNECTING • $progressPercent%"
                            VpnConnectPhase.CONNECTED -> "ENCRYPTED • CONNECTED • $uptimeText"
                        },
                        color = neonGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                Box(modifier = Modifier.size(188.dp).clickable { onToggleConnect() }, contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.42f * (if (isConnected) (0.98f + (pulseScale - 1f) * 0.6f) else 1f)
                        drawCircle(
                            brush = Brush.radialGradient(listOf(neonGreen.copy(alpha = 0.28f), Color.Transparent), c, r * 1.35f),
                            radius = r * 1.35f,
                            center = c
                        )
                        rotate(degrees = ringAngle, pivot = c) {
                            drawArc(
                                brush = Brush.sweepGradient(listOf(neonGreen, pureWhite, softGreen.copy(alpha = 0.2f), neonGreen)),
                                startAngle = 0f,
                                sweepAngle = 300f,
                                useCenter = false,
                                topLeft = Offset(c.x - r, c.y - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        if (isConnecting) {
                            drawArc(
                                color = pureWhite,
                                startAngle = -90f,
                                sweepAngle = 360f * animProg,
                                useCenter = false,
                                topLeft = Offset(c.x - r * 1.14f, c.y - r * 1.14f),
                                size = Size(r * 2.28f, r * 2.28f),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.size(96.dp).scale(pulseScale).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF153021), Color(0xFF060E09)))).border(2.4.dp, Brush.linearGradient(listOf(neonGreen, pureWhite)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", tint = neonGreen, modifier = Modifier.size(26.dp))
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "CONNECT"
                                    VpnConnectPhase.CONNECTING -> "$progressPercent%"
                                    VpnConnectPhase.CONNECTED -> "DISCONNECT"
                                },
                                color = pureWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MetricMini("Uptime", uptimeText, pureWhite, mutedWhite)
                    MetricMini("Latency", selectedServer.ping, neonGreen, mutedWhite)
                    MetricMini("Speed", if (isConnected) "142.8 Mbps" else "0.0 Mbps", pureWhite, mutedWhite)
                }
            }
        }

        // ماژول Multi-Hop (Double VPN)
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("MULTI-HOP (DOUBLE VPN)", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    Switch(checked = multiHopEnabled, onCheckedChange = onToggleMultiHop, colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f)))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedServer.name, color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(" → ", color = neonGreen, fontWeight = FontWeight.ExtraBold)
                    Text(if (multiHopEnabled) hopServer.name else "Direct", color = softGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(" → ", color = neonGreen, fontWeight = FontWeight.ExtraBold)
                    Text("Secure Tunnel", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Protocol Selector
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, pureWhite.copy(alpha = 0.14f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("PROTOCOL SELECTOR", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    protocols.forEach { proto ->
                        val active = proto == activeProtocol
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onSelectProtocol(proto) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) neonGreen.copy(alpha = 0.24f) else surfaceDark,
                            border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.16f))
                        ) {
                            Text(proto, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = if (active) pureWhite else mutedWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Geo-Optimization
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, pureWhite.copy(alpha = 0.14f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("GEO-OPTIMIZATION", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-reconnect on network switch", color = pureWhite, fontSize = 11.sp)
                    Switch(checked = autoReconnectNetwork, onCheckedChange = onToggleAutoReconnect, colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f)))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Failover backup nodes", color = pureWhite, fontSize = 11.sp)
                    Switch(checked = failoverNodesEnabled, onCheckedChange = onToggleFailover, colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f)))
                }
            }
        }

        // Server Node Matrix + Auto-Select Optimal Node
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SERVER NODE MATRIX", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                allServers.take(5).forEach { srv ->
                    val active = srv.id == selectedServer.id
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(surfaceDark).border(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).clickable { onSelectServer(srv) }.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${srv.flag} ${srv.name}", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(srv.load, color = mutedWhite, fontSize = 10.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(srv.ping, color = neonGreen, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Button(
                    onClick = onSelectOptimalNode,
                    enabled = !isTestingNodes,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isTestingNodes) "SELECTING OPTIMAL NODE..." else "AUTO-SELECT OPTIMAL NODE", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun Slide02SecurityLabsScreen(
    stealthModeEnabled: Boolean,
    onToggleStealthMode: (Boolean) -> Unit,
    shadowTlsPaddingEnabled: Boolean,
    onToggleShadowTlsPadding: (Boolean) -> Unit,
    antiFragmentationEnabled: Boolean,
    onToggleAntiFragmentation: (Boolean) -> Unit,
    doubleVpnTunnelEnabled: Boolean,
    onToggleDoubleVpnTunnel: (Boolean) -> Unit,
    killSwitchEnabled: Boolean,
    onToggleKillSwitch: (Boolean) -> Unit,
    dnsLeakPreventionEnabled: Boolean,
    onToggleDnsLeakPrevention: (Boolean) -> Unit,
    ipv6LeakShieldEnabled: Boolean,
    onToggleIpv6LeakShield: (Boolean) -> Unit,
    torOverVpnEnabled: Boolean,
    onToggleTorOverVpn: (Boolean) -> Unit,
    dedicatedIpEnabled: Boolean,
    onToggleDedicatedIp: (Boolean) -> Unit,
    dedicatedIpValue: String,
    onChangeDedicatedIp: (String) -> Unit,
    adTrackerBlockerEnabled: Boolean,
    onToggleAdTrackerBlocker: (Boolean) -> Unit,
    malwarePhishingShieldEnabled: Boolean,
    onToggleMalwarePhishingShield: (Boolean) -> Unit,
    webRtcLeakBlockEnabled: Boolean,
    onToggleWebRtcLeakBlock: (Boolean) -> Unit,
    cardDark: Color,
    surfaceDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
    ) {
        item {
            Text("02 • SECURITY LABS & STEALTH PROTOCOLS", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }

        item {
            SectionCard("STEALTH & OBFUSCATION", cardDark, neonGreen, pureWhite) {
                ToggleRow("Stealth Mode", "Anti-DPI / Deep Packet Inspection Bypass", stealthModeEnabled, onToggleStealthMode, neonGreen, pureWhite, mutedWhite)
                ToggleRow("ShadowTLS / TLS Padding", "Random TLS padding & traffic masking", shadowTlsPaddingEnabled, onToggleShadowTlsPadding, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Anti-Fragmentation", "Packet Splitting for ClientHello", antiFragmentationEnabled, onToggleAntiFragmentation, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Double VPN Encrypted Tunnel", "Dual-layer encrypted routing", doubleVpnTunnelEnabled, onToggleDoubleVpnTunnel, neonGreen, pureWhite, mutedWhite)
            }
        }

        item {
            SectionCard("PRIVACY & PROTECTION LABS", cardDark, neonGreen, pureWhite) {
                ToggleRow("Kill Switch", "System-wide & app-specific leak block", killSwitchEnabled, onToggleKillSwitch, neonGreen, pureWhite, mutedWhite)
                ToggleRow("DNS Leak Prevention", "Private encrypted DNS resolution", dnsLeakPreventionEnabled, onToggleDnsLeakPrevention, neonGreen, pureWhite, mutedWhite)
                ToggleRow("IPv6 Leak Shield", "Block or tunnel IPv6 exposure", ipv6LeakShieldEnabled, onToggleIpv6LeakShield, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Tor Over VPN", "Onion Routing through VPN tunnel", torOverVpnEnabled, onToggleTorOverVpn, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Dedicated IP Manager", "Static non-shared IP assignment", dedicatedIpEnabled, onToggleDedicatedIp, neonGreen, pureWhite, mutedWhite)
                if (dedicatedIpEnabled) {
                    OutlinedTextField(
                        value = dedicatedIpValue,
                        onValueChange = onChangeDedicatedIp,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(10.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = neonGreen,
                            unfocusedBorderColor = pureWhite.copy(alpha = 0.25f),
                            focusedTextColor = pureWhite,
                            unfocusedTextColor = pureWhite
                        )
                    )
                }
            }
        }

        item {
            SectionCard("THREAT PREVENTION", cardDark, neonGreen, pureWhite) {
                ToggleRow("Ad & Tracker Blocker", "DNS-level ad & behavioral tracker block", adTrackerBlockerEnabled, onToggleAdTrackerBlocker, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Malware & Phishing Shield", "Block malicious & phishing domains", malwarePhishingShieldEnabled, onToggleMalwarePhishingShield, neonGreen, pureWhite, mutedWhite)
                ToggleRow("WebRTC Leak Block", "Prevent browser WebRTC IP leaks", webRtcLeakBlockEnabled, onToggleWebRtcLeakBlock, neonGreen, pureWhite, mutedWhite)
            }
        }
    }
}

@Composable
private fun Slide03AnalyticsDiagnosticsScreen(
    connectPhase: VpnConnectPhase,
    selectedServer: VpnServerNode,
    hopServer: VpnServerNode,
    multiHopEnabled: Boolean,
    dataSaverModeEnabled: Boolean,
    onToggleDataSaver: (Boolean) -> Unit,
    ispThrottlingStatus: String,
    selectedDnsProvider: String,
    onSelectDnsProvider: (String) -> Unit,
    securityScore: Int,
    isRunningDiagnostic: Boolean,
    onRunDiagnostic: () -> Unit,
    cardDark: Color,
    surfaceDark: Color,
    neonGreen: Color,
    softGreen: Color,
    pureWhite: Color,
    mutedWhite: Color
) {
    val isConnected = connectPhase == VpnConnectPhase.CONNECTED
    val dlSpeed = if (isConnected) (if (dataSaverModeEnabled) "74.2 Mbps" else "142.8 Mbps") else "0.0 Mbps"
    val ulSpeed = if (isConnected) (if (dataSaverModeEnabled) "28.6 Mbps" else "56.4 Mbps") else "0.0 Mbps"
    val jitterText = if (isConnected) "1.2 ms" else "0.0 ms"
    val lossText = if (isConnected) "0.0%" else "0.0%"

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
    ) {
        item {
            Text("03 • LIVE ANALYTICS & DIAGNOSTICS", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }

        // Real-Time Bandwidth Monitor
        item {
            SectionCard("REAL-TIME BANDWIDTH MONITOR", cardDark, neonGreen, pureWhite) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("DOWNLOAD", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(dlSpeed, color = neonGreen, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("JITTER: $jitterText", color = mutedWhite, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("UPLOAD", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(ulSpeed, color = pureWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("PACKET LOSS: $lossText", color = mutedWhite, fontSize = 10.sp)
                    }
                }
                LiveWaveGraph(neonGreen, softGreen)
            }
        }

        // Speedtest & Latency Heatmap + Data Usage Analytics
        item {
            SectionCard("SPEEDTEST, LATENCY & DATA ANALYTICS", cardDark, neonGreen, pureWhite) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("24h Latency Heatmap", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Avg: ${selectedServer.ping}", color = neonGreen, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                LiveWaveGraph(softGreen, neonGreen)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricMini("Total", "3.82 GB", pureWhite, mutedWhite)
                    MetricMini("Inbound", "2.94 GB", neonGreen, mutedWhite)
                    MetricMini("Outbound", "894 MB", pureWhite, mutedWhite)
                }
                LinearProgressIndicator(
                    progress = 0.47f,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp)),
                    color = neonGreen,
                    trackColor = pureWhite.copy(alpha = 0.14f)
                )
                Text("Monthly Cap: 118.4 GB / 250 GB", color = mutedWhite, fontSize = 10.sp)
                ToggleRow("Data Saver Mode", "Reduce background bandwidth usage", dataSaverModeEnabled, onToggleDataSaver, neonGreen, pureWhite, mutedWhite)
            }
        }

        // Network Diagnostic Toolkit
        item {
            SectionCard("NETWORK DIAGNOSTIC TOOLKIT", cardDark, neonGreen, pureWhite) {
                Text("ISP Throttling: $ispThrottlingStatus", color = softGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Cloudflare", "Google", "Custom").forEach { dns ->
                        val active = selectedDnsProvider == dns
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { onSelectDnsProvider(dns) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) neonGreen.copy(alpha = 0.22f) else surfaceDark,
                            border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.15f))
                        ) {
                            Text(
                                text = dns,
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = pureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Text(
                    text = "Routing Hop Visualizer: Device → ${selectedServer.name}${if (multiHopEnabled) " → ${hopServer.name}" else ""} → Target",
                    color = mutedWhite,
                    fontSize = 10.sp
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Network Security Audit Score", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$securityScore / 100", color = neonGreen, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }

                Button(
                    onClick = onRunDiagnostic,
                    enabled = !isRunningDiagnostic,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                ) {
                    Text(if (isRunningDiagnostic) "RUNNING DIAGNOSTIC..." else "RUN DIAGNOSTIC & AUDIT", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun Slide04AppTunnelingUtilitiesScreen(
    apps: List<TunneledAppItem>,
    onToggleAppRoute: (Int, Boolean) -> Unit,
    dnsPresets: List<String>,
    selectedDnsPreset: String,
    onSelectDnsPreset: (String) -> Unit,
    customDnsServer: String,
    onChangeCustomDnsServer: (String) -> Unit,
    mtuOptions: List<String>,
    selectedMtu: String,
    onSelectMtu: (String) -> Unit,
    portForwardingEnabled: Boolean,
    onTogglePortForwarding: (Boolean) -> Unit,
    forwardedPort: String,
    onChangeForwardedPort: (String) -> Unit,
    lanBypassEnabled: Boolean,
    onToggleLanBypass: (Boolean) -> Unit,
    batteryOptimizerEnabled: Boolean,
    onToggleBatteryOptimizer: (Boolean) -> Unit,
    autoConnectPublicWifi: Boolean,
    onToggleAutoConnectPublicWifi: (Boolean) -> Unit,
    geoTriggeredRulesEnabled: Boolean,
    onToggleGeoTriggeredRules: (Boolean) -> Unit,
    cardDark: Color,
    surfaceDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color
) {
    var filterVpnOnly by rememberSaveable { mutableStateOf(true) }
    val filteredIndices = apps.indices.filter { idx -> apps[idx].routeThroughVpn == filterVpnOnly }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
    ) {
        item {
            Text("04 • APP TUNNELING & CUSTOM UTILITIES", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }

        // Per-App Split Tunneling
        item {
            SectionCard("PER-APP SPLIT TUNNELING", cardDark, neonGreen, pureWhite) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { filterVpnOnly = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (filterVpnOnly) neonGreen else surfaceDark,
                            contentColor = if (filterVpnOnly) Color(0xFF040A07) else pureWhite
                        )
                    ) {
                        Text("VPN Routed (${apps.count { it.routeThroughVpn }})", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { filterVpnOnly = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!filterVpnOnly) neonGreen else surfaceDark,
                            contentColor = if (!filterVpnOnly) Color(0xFF040A07) else pureWhite
                        )
                    ) {
                        Text("Bypassed (${apps.count { !it.routeThroughVpn }})", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                filteredIndices.forEach { idx ->
                    val appItem = apps[idx]
                    ToggleRow(
                        title = appItem.label,
                        subtitle = appItem.category,
                        checked = appItem.routeThroughVpn,
                        onCheckedChange = { checked -> onToggleAppRoute(idx, checked) },
                        accent = neonGreen,
                        titleColor = pureWhite,
                        subtitleColor = mutedWhite
                    )
                }
            }
        }

        // Custom DNS & DoH / DoT
        item {
            SectionCard("CUSTOM DNS & DOH / DOT", cardDark, neonGreen, pureWhite) {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dnsPresets.forEach { preset ->
                        val active = preset == selectedDnsPreset
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onSelectDnsPreset(preset) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) neonGreen.copy(alpha = 0.22f) else surfaceDark,
                            border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.15f))
                        ) {
                            Text(preset, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = pureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedTextField(
                    value = customDnsServer,
                    onValueChange = onChangeCustomDnsServer,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(10.dp)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = neonGreen,
                        unfocusedBorderColor = pureWhite.copy(alpha = 0.25f),
                        focusedTextColor = pureWhite,
                        unfocusedTextColor = pureWhite
                    )
                )
            }
        }

        // Advanced Network Tuning
        item {
            SectionCard("ADVANCED NETWORK TUNING", cardDark, neonGreen, pureWhite) {
                Text("MTU Size Optimizer", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    mtuOptions.forEach { mtu ->
                        val active = mtu == selectedMtu
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { onSelectMtu(mtu) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) neonGreen.copy(alpha = 0.22f) else surfaceDark,
                            border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.15f))
                        ) {
                            Text(mtu, modifier = Modifier.padding(vertical = 6.dp), color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                ToggleRow("UDP/TCP Port Forwarding", "Custom port mapping", portForwardingEnabled, onTogglePortForwarding, neonGreen, pureWhite, mutedWhite)
                if (portForwardingEnabled) {
                    OutlinedTextField(
                        value = forwardedPort,
                        onValueChange = onChangeForwardedPort,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().background(surfaceDark, RoundedCornerShape(10.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = neonGreen,
                            unfocusedBorderColor = pureWhite.copy(alpha = 0.25f),
                            focusedTextColor = pureWhite,
                            unfocusedTextColor = pureWhite
                        )
                    )
                }
                ToggleRow("LAN Bypass", "Local network devices access", lanBypassEnabled, onToggleLanBypass, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Battery & Background Optimizer", "Keep background tunnel alive", batteryOptimizerEnabled, onToggleBatteryOptimizer, neonGreen, pureWhite, mutedWhite)
            }
        }

        // Automation & Triggers
        item {
            SectionCard("AUTOMATION & TRIGGERS", cardDark, neonGreen, pureWhite) {
                ToggleRow("Auto-Connect on Public Wi-Fi", "Protect on untrusted Wi-Fi", autoConnectPublicWifi, onToggleAutoConnectPublicWifi, neonGreen, pureWhite, mutedWhite)
                ToggleRow("Geo-Triggered Connect Rules", "Location-based VPN rules", geoTriggeredRulesEnabled, onToggleGeoTriggeredRules, neonGreen, pureWhite, mutedWhite)
            }
        }
    }
}

@Composable
private fun NodesAndQrScreen(
    servers: List<VpnServerNode>,
    selectedServerId: String,
    customConfigs: List<String>,
    onSelectServer: (VpnServerNode) -> Unit,
    onOpenCameraScan: () -> Unit,
    onOpenQrModal: () -> Unit,
    onCopyCode: (String) -> Unit,
    onDeleteCustomConfig: (String) -> Unit,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("SERVERS & QR SCANNER", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = onOpenQrModal, colors = ButtonDefaults.buttonColors(containerColor = cardDark, contentColor = pureWhite)) {
                        Text("کد / اشتراک", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onOpenCameraScan, colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("دوربین QR", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        items(servers, key = { it.id }) { srv ->
            val selected = srv.id == selectedServerId
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cardDark).border(1.dp, if (selected) neonGreen else pureWhite.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).clickable { onSelectServer(srv) }.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${srv.flag} ${srv.name}", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${srv.load} • ${srv.status} • ${srv.ipAddress}", color = mutedWhite, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { onCopyCode(srv.rawCode) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = neonGreen, modifier = Modifier.size(15.dp))
                    }
                    if (srv.isCustom && customConfigs.contains(srv.rawCode)) {
                        IconButton(onClick = { onDeleteCustomConfig(srv.rawCode) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = pureWhite, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text(srv.ping, color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = pureWhite)
                }
            }
        }
    }
}

@Composable
private fun QrShareAndDirectConnectDialog(
    activeServerCode: String,
    onCopyMyCode: (String) -> Unit,
    onOpenCameraScan: () -> Unit,
    onConnectCode: (String) -> Unit,
    onDismiss: () -> Unit,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color
) {
    val context = LocalContext.current
    var codeInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = neonGreen)
                Text("اسکن بارکد و اشتراک کد", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenCameraScan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("باز کردن دوربین برای اسکن QR", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }

                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.08f)).border(1.dp, neonGreen.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("کد اشتراک مستقیم این سرور:", color = neonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(activeServerCode, color = pureWhite, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    TextButton(onClick = { onCopyMyCode(activeServerCode) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = neonGreen, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کپی کد اشتراک", color = pureWhite, fontSize = 10.sp)
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    placeholder = { Text("کد یا لینک کانفیگ را بچسبانید", fontSize = 11.sp) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = neonGreen,
                        unfocusedBorderColor = pureWhite.copy(alpha = 0.3f),
                        focusedTextColor = pureWhite,
                        unfocusedTextColor = pureWhite
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clip = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clip.isNotBlank()) codeInput = clip
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = pureWhite.copy(alpha = 0.1f), contentColor = pureWhite)
                    ) {
                        Text("کلیپ‌بورد", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onConnectCode(codeInput) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                    ) {
                        Text("ثبت و اتصال", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = mutedWhite)
            }
        }
    )
}

@Composable
private fun SectionCard(
    title: String,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.45f), RoundedCornerShape(14.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color,
    titleColor: Color,
    subtitleColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = titleColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = subtitleColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = titleColor,
                checkedTrackColor = accent.copy(alpha = 0.6f)
            )
        )
    }
}

@Composable
private fun MetricMini(label: String, value: String, valueColor: Color, labelColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = labelColor, fontSize = 10.sp)
        Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun SmallChipButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
            Text(text, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiveWaveGraph(primaryColor: Color, secondaryColor: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(38.dp)) {
        val w = size.width
        val h = size.height
        val p1 = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.25f, h * 0.18f, w * 0.52f, h * 0.86f, w * 0.78f, h * 0.32f)
            cubicTo(w * 0.9f, h * 0.12f, w * 0.96f, h * 0.58f, w, h * 0.24f)
        }
        val p2 = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.3f, h * 0.52f, w * 0.65f, h * 0.84f, w, h * 0.42f)
        }
        drawPath(p2, color = secondaryColor.copy(alpha = 0.65f), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
        drawPath(p1, color = primaryColor, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    }
}
