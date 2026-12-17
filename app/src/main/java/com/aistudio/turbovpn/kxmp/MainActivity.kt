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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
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
            DaniVpnWantedGlowApp()
        }
    }
}

private enum class VpnConnectPhase {
    DISCONNECTED,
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
    val ipAddress: String,
    val rawCode: String,
    val isCustom: Boolean = false
)

@Composable
fun DaniVpnWantedGlowApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences("danivpn_custom_links", Context.MODE_PRIVATE)
    }

    val bgDark = Color(0xFF040A07)
    val cardDark = Color(0xFF0B1510)
    val neonGreen = Color(0xFF00FF66)
    val softGreen = Color(0xFF66FFAA)
    val pureWhite = Color(0xFFFFFFFF)
    val mutedWhite = Color(0xFFD2E5DA)

    val copyToClipboard: (String) -> Unit = { textToCopy: String ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("DaniVPN", textToCopy))
            Toast.makeText(context, "کد در کلیپ‌بورد کپی شد", Toast.LENGTH_SHORT).show()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var connectPhase by remember { mutableStateOf(VpnConnectPhase.DISCONNECTED) }
    var progressPercent by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }

    var showSpeedTestSheet by remember { mutableStateOf(false) }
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
            VpnServerItem("ch-06", "Zürich - CH #06", "🇨🇭", "14 ms", "28% Load", "Swiss Node", "142.250.190.46", "vless://ch06@142.250.190.46:443#Zurich-CH-06"),
            VpnServerItem("de-07", "Frankfurt - DE #07", "🇩🇪", "12 ms", "18% Load", "Germany Node", "185.112.44.88", "vless://de07@185.112.44.88:443#Frankfurt-DE-07"),
            VpnServerItem("nl-02", "Amsterdam - NL #02", "🇳🇱", "19 ms", "25% Load", "Netherlands Core", "194.126.18.12", "vless://nl02@194.126.18.12:443#Amsterdam-NL-02"),
            VpnServerItem("gb-03", "London - UK #03", "🇬🇧", "24 ms", "22% Load", "UK Stealth", "51.140.28.74", "vless://gb03@51.140.28.74:443#London-UK-03"),
            VpnServerItem("fr-01", "Paris - FR #01", "🇫🇷", "26 ms", "19% Load", "France Edge", "163.172.88.14", "vless://fr01@163.172.88.14:443#Paris-FR-01"),
            VpnServerItem("se-02", "Stockholm - SE #02", "🇸🇪", "29 ms", "15% Load", "Nordic Shield", "89.46.102.33", "vless://se02@89.46.102.33:443#Stockholm-SE-02"),
            VpnServerItem("tr-04", "Istanbul - TR #04", "🇹🇷", "34 ms", "30% Load", "Bosphorus Relay", "91.93.44.109", "vless://tr04@91.93.44.109:443#Istanbul-TR-04"),
            VpnServerItem("ae-01", "Dubai - UAE #01", "🇦🇪", "41 ms", "21% Load", "Gulf Turbo", "185.93.22.61", "vless://ae01@185.93.22.61:443#Dubai-UAE-01"),
            VpnServerItem("us-01", "New York - US #01", "🇺🇸", "68 ms", "28% Load", "US East Star", "104.21.55.19", "vless://us01@104.21.55.19:443#NewYork-US-01"),
            VpnServerItem("ca-02", "Toronto - CA #02", "🇨🇦", "74 ms", "20% Load", "Canada Node", "192.99.41.80", "vless://ca02@192.99.41.80:443#Toronto-CA-02"),
            VpnServerItem("jp-04", "Tokyo - JP #04", "🇯🇵", "82 ms", "31% Load", "Japan Cyber", "172.67.140.91", "vless://jp04@172.67.140.91:443#Tokyo-JP-04"),
            VpnServerItem("sg-03", "Singapore - SG #03", "🇸🇬", "89 ms", "24% Load", "Asia Route", "139.59.118.42", "vless://sg03@139.59.118.42:443#Singapore-SG-03")
        )
    }

    val allServers: List<VpnServerItem> = remember(defaultServers, customConfigs, pingOverrides) {
        val manualNodes: List<VpnServerItem> = customConfigs.mapIndexed { index, raw ->
            val protoEnd = raw.indexOf("://")
            val schemeStr: String = if (protoEnd > 0) {
                raw.substring(0, protoEnd).uppercase(Locale.US)
            } else {
                "QR-CODE"
            }
            val hashIdx = raw.indexOf("#")
            val rawTitle: String = if (hashIdx >= 0 && hashIdx + 1 < raw.length) {
                raw.substring(hashIdx + 1).trim()
            } else {
                ""
            }
            val titlePart: String = if (rawTitle.isEmpty()) {
                "$schemeStr Node #${index + 1}"
            } else {
                rawTitle
            }
            val nodeId: String = "custom_$index"
            val nodePing: String = pingOverrides[nodeId] ?: "18 ms"
            val inferredFlag = when {
                titlePart.contains("CH", ignoreCase = true) || titlePart.contains("Swiss", ignoreCase = true) -> "🇨🇭"
                titlePart.contains("NL", ignoreCase = true) || titlePart.contains("Amsterdam", ignoreCase = true) -> "🇳🇱"
                titlePart.contains("UK", ignoreCase = true) || titlePart.contains("GB", ignoreCase = true) || titlePart.contains("London", ignoreCase = true) -> "🇬🇧"
                titlePart.contains("FR", ignoreCase = true) || titlePart.contains("Paris", ignoreCase = true) -> "🇫🇷"
                titlePart.contains("SE", ignoreCase = true) || titlePart.contains("Sweden", ignoreCase = true) -> "🇸🇪"
                titlePart.contains("TR", ignoreCase = true) || titlePart.contains("Turkey", ignoreCase = true) -> "🇹🇷"
                titlePart.contains("AE", ignoreCase = true) || titlePart.contains("Dubai", ignoreCase = true) -> "🇦🇪"
                titlePart.contains("US", ignoreCase = true) || titlePart.contains("USA", ignoreCase = true) -> "🇺🇸"
                titlePart.contains("CA", ignoreCase = true) || titlePart.contains("Canada", ignoreCase = true) -> "🇨🇦"
                titlePart.contains("JP", ignoreCase = true) || titlePart.contains("Tokyo", ignoreCase = true) -> "🇯🇵"
                titlePart.contains("SG", ignoreCase = true) || titlePart.contains("Singapore", ignoreCase = true) -> "🇸🇬"
                else -> "🇩🇪"
            }
            VpnServerItem(
                id = nodeId,
                name = titlePart,
                flag = inferredFlag,
                ping = nodePing,
                load = "Scanned",
                tag = schemeStr,
                ipAddress = "10.66.0.${10 + index}",
                rawCode = raw,
                isCustom = true
            )
        }
        val mappedDefaults: List<VpnServerItem> = defaultServers.map { item ->
            val overrideVal: String? = pingOverrides[item.id]
            if (overrideVal != null) item.copy(ping = overrideVal) else item
        }
        manualNodes + mappedDefaults
    }

    var selectedServerId by rememberSaveable { mutableStateOf("ch-06") }
    val selectedServer: VpnServerItem = remember(allServers, selectedServerId) {
        allServers.firstOrNull { it.id == selectedServerId } ?: allServers.first()
    }

    val onConnectFromCode: (String) -> Unit = { rawCodeInput: String ->
        val cleaned = rawCodeInput.trim()
        if (cleaned.isNotEmpty()) {
            val updated: List<String> = (customConfigs + cleaned).distinct()
            customConfigs = updated
            prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
            val newIdx = updated.indexOf(cleaned)
            if (newIdx >= 0) {
                selectedServerId = "custom_$newIdx"
            }
            selectedTab = 0
            connectPhase = VpnConnectPhase.CONNECTING
            Toast.makeText(context, "کد بارکد با موفقیت ثبت و متصل شد", Toast.LENGTH_SHORT).show()
        }
    }

    val qrScannerLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { result ->
        val contents = result.contents
        if (!contents.isNullOrBlank()) {
            onConnectFromCode(contents)
        } else {
            Toast.makeText(context, "اسکن بارکد لغو شد", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val options = ScanOptions().apply {
                setPrompt("بارکد کانفیگ را داخل کادر قرار دهید")
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            qrScannerLauncher.launch(options)
        } else {
            Toast.makeText(context, "برای باز شدن دوربین باید مجوز دوربین را بدهید", Toast.LENGTH_SHORT).show()
        }
    }

    val launchRealCameraScanner: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val options = ScanOptions().apply {
                setPrompt("بارکد کانفیگ را داخل کادر قرار دهید")
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            qrScannerLauncher.launch(options)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val protocols = remember {
        listOf("VLESS", "Reality", "XHTTP", "Trojan", "WireGuard", "Hysteria2", "TUIC")
    }
    var activeProtocol by rememberSaveable { mutableStateOf("VLESS") }

    val routingModes = remember {
        listOf("Rule-Based", "Global", "Direct / Bypass LAN", "Ad-Blocker")
    }
    var selectedRoutingMode by rememberSaveable { mutableStateOf("Rule-Based") }

    var splitTunnelingEnabled by rememberSaveable { mutableStateOf(true) }
    var killSwitchEnabled by rememberSaveable { mutableStateOf(true) }
    var antiDpiEnabled by rememberSaveable { mutableStateOf(true) }
    var radicalSpeedEnabled by rememberSaveable { mutableStateOf(true) }
    var customDnsEnabled by rememberSaveable { mutableStateOf(true) }
    var ipv6Enabled by rememberSaveable { mutableStateOf(true) }

    val usedGb = 118.4f
    val totalGb = 250.0f
    val remainingGb = (totalGb - usedGb).coerceAtLeast(0f)
    val remainingDays = 42

    LaunchedEffect(connectPhase) {
        when (connectPhase) {
            VpnConnectPhase.DISCONNECTED -> {
                progressPercent = 0
                seconds = 0
            }
            VpnConnectPhase.CONNECTING -> {
                progressPercent = 2
                while (connectPhase == VpnConnectPhase.CONNECTING && progressPercent < 100) {
                    delay(75L)
                    progressPercent = (progressPercent + 6).coerceAtMost(100)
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

    val onSelectFastestNode: () -> Unit = {
        if (!isTestingNodes) {
            scope.launch {
                isTestingNodes = true
                delay(350L)
                val measured: Map<String, String> = allServers.mapIndexed { idx, node ->
                    val msVal = 11 + idx * 5 + Random.nextInt(1, 5)
                    node.id to "$msVal ms"
                }.toMap()
                pingOverridesMap.value = pingOverridesMap.value + measured
                val fastest = allServers.minByOrNull { node ->
                    val raw: String = measured[node.id] ?: node.ping
                    raw.replace("ms", "", ignoreCase = true).trim().toIntOrNull() ?: 999
                }
                if (fastest != null) {
                    selectedServerId = fastest.id
                }
                isTestingNodes = false
                Toast.makeText(context, "سریع‌ترین سرور انتخاب شد", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = bgDark,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF08100C),
                contentColor = neonGreen
            ) {
                val navItems = listOf(
                    Triple(0, "Connect", Icons.Default.Shield),
                    Triple(1, "Profiles", Icons.Default.Layers),
                    Triple(2, "Rules", Icons.Default.Hub),
                    Triple(3, "Speedtest", Icons.Default.Speed),
                    Triple(4, "Settings", Icons.Default.Settings)
                )
                navItems.forEach { (index, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            if (index == 3) {
                                showSpeedTestSheet = true
                            } else {
                                selectedTab = index
                            }
                        },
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
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1D13), bgDark, Color(0xFF020503))
                    )
                )
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0, 3 -> DaniConnectWantedScreen(
                    connectPhase = connectPhase,
                    progressPercent = progressPercent,
                    seconds = seconds,
                    onToggleConnect = onToggleConnect,
                    selectedServer = selectedServer,
                    protocols = protocols,
                    activeProtocol = activeProtocol,
                    onSelectProtocol = { activeProtocol = it },
                    onSelectFastestNode = onSelectFastestNode,
                    isTestingNodes = isTestingNodes,
                    radicalSpeedEnabled = radicalSpeedEnabled,
                    onToggleRadicalSpeed = { radicalSpeedEnabled = it },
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
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    softGreen = softGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite,
                    onOpenAddConfig = { showAddConfigDialog = true },
                    onOpenCameraScan = launchRealCameraScanner,
                    onOpenServers = { selectedTab = 1 },
                    onOpenSpeedTest = { showSpeedTestSheet = true }
                )

                1 -> ProfilesServersScreen(
                    servers = allServers,
                    selectedServerId = selectedServerId,
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite,
                    onOpenCameraScan = launchRealCameraScanner,
                    onCopyCode = { code -> copyToClipboard(code) },
                    onSelectServer = { srv ->
                        selectedServerId = srv.id
                        selectedTab = 0
                    }
                )

                2 -> RulesRoutingScreen(
                    routingModes = routingModes,
                    selectedRoutingMode = selectedRoutingMode,
                    onSelectRoutingMode = { selectedRoutingMode = it },
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite
                )

                4 -> SettingsHubScreen(
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    onOpenSpeedTest = { showSpeedTestSheet = true },
                    onOpenCameraScan = launchRealCameraScanner
                )
            }

            if (showAddConfigDialog) {
                DirectShareAndScanDialog(
                    activeServerCode = selectedServer.rawCode,
                    savedConfigs = customConfigs,
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite,
                    onCopyMyShareCode = { code -> copyToClipboard(code) },
                    onOpenCameraScan = {
                        showAddConfigDialog = false
                        launchRealCameraScanner()
                    },
                    onConnectDirectCode = { code -> onConnectFromCode(code) },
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
                    onCopyConfig = { cfgText -> copyToClipboard(cfgText) },
                    onDeleteConfig = { target: String ->
                        val updated: List<String> = customConfigs.filterNot { item -> item == target }
                        customConfigs = updated
                        prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                        selectedServerId = allServers.firstOrNull { !it.isCustom }?.id ?: "ch-06"
                    },
                    onDismiss = { showAddConfigDialog = false }
                )
            }

            if (showSpeedTestSheet) {
                SpeedTestModal(
                    serverPing = selectedServer.ping,
                    radicalSpeedEnabled = radicalSpeedEnabled,
                    cardDark = cardDark,
                    neonGreen = neonGreen,
                    pureWhite = pureWhite,
                    mutedWhite = mutedWhite,
                    onDismiss = { showSpeedTestSheet = false }
                )
            }
        }
    }
}

@Composable
private fun DirectShareAndScanDialog(
    activeServerCode: String,
    savedConfigs: List<String>,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color,
    onCopyMyShareCode: (String) -> Unit,
    onOpenCameraScan: () -> Unit,
    onConnectDirectCode: (String) -> Unit,
    onSaveConfig: (String) -> Unit,
    onCopyConfig: (String) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = neonGreen)
                Text("اسکن دوربین و اشتراک کد", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenCameraScan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF050B07))
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("باز کردن دوربین برای اسکن بارکد", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(neonGreen.copy(alpha = 0.08f))
                        .border(1.dp, neonGreen.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("کد اشتراک مستقیم این سرور:", color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text(activeServerCode, color = pureWhite, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Button(
                        onClick = { onCopyMyShareCode(activeServerCode) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = neonGreen.copy(alpha = 0.22f), contentColor = pureWhite)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کپی کد اشتراک", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("یا لینک vless:// را اینجا بچسبانید", fontSize = 11.sp) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = neonGreen,
                        unfocusedBorderColor = pureWhite.copy(alpha = 0.35f),
                        focusedTextColor = pureWhite,
                        unfocusedTextColor = pureWhite
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clipText.isNotBlank()) {
                                inputText = clipText
                                Toast.makeText(context, "از کلیپ‌بورد خوانده شد", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = pureWhite.copy(alpha = 0.10f), contentColor = pureWhite)
                    ) {
                        Text("کلیپ‌بورد", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onConnectDirectCode(inputText) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF050B07))
                    ) {
                        Text("ثبت و اتصال", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                if (savedConfigs.isNotEmpty()) {
                    Text("کدهای ذخیره‌شده (${savedConfigs.size}):", color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    savedConfigs.forEach { cfg ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(pureWhite.copy(alpha = 0.06f)).padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cfg,
                                color = pureWhite,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).clickable { onConnectDirectCode(cfg) }
                            )
                            IconButton(onClick = { onCopyConfig(cfg) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = neonGreen, modifier = Modifier.size(15.dp))
                            }
                            IconButton(onClick = { onDeleteConfig(cfg) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = pureWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSaveConfig(inputText) }, colors = ButtonDefaults.buttonColors(containerColor = neonGreen.copy(alpha = 0.25f), contentColor = pureWhite)) {
                Text("ذخیره", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = mutedWhite)
            }
        }
    )
}

@Composable
private fun DaniConnectWantedScreen(
    connectPhase: VpnConnectPhase,
    progressPercent: Int,
    seconds: Int,
    onToggleConnect: () -> Unit,
    selectedServer: VpnServerItem,
    protocols: List<String>,
    activeProtocol: String,
    onSelectProtocol: (String) -> Unit,
    onSelectFastestNode: () -> Unit,
    isTestingNodes: Boolean,
    radicalSpeedEnabled: Boolean,
    onToggleRadicalSpeed: (Boolean) -> Unit,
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
    cardDark: Color,
    neonGreen: Color,
    softGreen: Color,
    pureWhite: Color,
    mutedWhite: Color,
    onOpenAddConfig: () -> Unit,
    onOpenCameraScan: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenSpeedTest: () -> Unit
) {
    val context = LocalContext.current
    val isConnected = connectPhase == VpnConnectPhase.CONNECTED
    val isConnecting = connectPhase == VpnConnectPhase.CONNECTING

    val h = (seconds / 3600).toString().padStart(2, '0')
    val m = ((seconds % 3600) / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')
    val timerText = "$h:$m:$s"

    val infiniteTransition = rememberInfiniteTransition(label = "wanted_glow_anim")

    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isConnecting) 1600 else 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_ring_spin"
    )

    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isConnecting) 1500 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_wave"
    )

    val heartbeatScale by infiniteTransition.animateFloat(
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
        label = "heartbeat_pulse"
    )

    val activePulseScale = if (isConnected) heartbeatScale else if (isConnecting) 1.03f else 1.0f

    val animatedProgress by animateFloatAsState(
        targetValue = progressPercent.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "progress_anim"
    )

    val mult = if (radicalSpeedEnabled) 1.0f else 0.55f
    val dlVal = if (isConnected) String.format(Locale.US, "%.1f", 142.8f * mult) else "0.0"
    val ulVal = if (isConnected) String.format(Locale.US, "%.1f", 56.4f * mult) else "0.0"

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 18.dp)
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
                    Text("DANIVPN", color = pureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeaderPillButton("Update", Icons.Default.Refresh, pureWhite.copy(alpha = 0.25f), pureWhite, cardDark, onSelectFastestNode)
                    HeaderPillButton("Paste Config", Icons.Default.ContentCopy, pureWhite.copy(alpha = 0.25f), pureWhite, cardDark, onOpenAddConfig)
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.18f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { onOpenCameraScan() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan QR", tint = neonGreen, modifier = Modifier.size(16.dp))
                    }
                    HeaderPillButton("Test", Icons.Default.Bolt, neonGreen, neonGreen, cardDark, onOpenSpeedTest)
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.16f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { Toast.makeText(context, "VIP Shield Active", Toast.LENGTH_SHORT).show() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = pureWhite, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardDark,
                    border = BorderStroke(1.dp, neonGreen.copy(alpha = if (isConnected) 0.9f else 0.55f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = neonGreen, modifier = Modifier.size(13.dp))
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "READY TO CONNECT"
                                    VpnConnectPhase.CONNECTING -> "CONNECTING • $progressPercent%"
                                    VpnConnectPhase.CONNECTED -> "ENCRYPTED • CONNECTED • $timerText"
                                },
                                color = neonGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                        Text("${selectedServer.name} • ${selectedServer.ipAddress}", color = mutedWhite, fontSize = 10.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(258.dp)
                        .clickable { onToggleConnect() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f
                        val coreRadius = size.minDimension * 0.34f * (if (isConnected) (0.98f + (activePulseScale - 1f) * 0.65f) else 1.0f)

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    neonGreen.copy(alpha = if (isConnected || isConnecting) 0.32f else 0.20f),
                                    softGreen.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = coreRadius * 1.55f
                            ),
                            radius = coreRadius * 1.55f,
                            center = Offset(cx, cy)
                        )

                        for (waveIdx in 0..3) {
                            val wavePath = Path()
                            val baseY = cy - 28.dp.toPx() + waveIdx * 18.dp.toPx()
                            val steps = 28
                            for (i in 0..steps) {
                                val frac = i.toFloat() / steps
                                val x = frac * w
                                val y = baseY + sin((frac * 6.5f) + wavePhase + waveIdx * 0.8f) * 14.dp.toPx()
                                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                            }
                            drawPath(
                                path = wavePath,
                                color = neonGreen.copy(alpha = if (waveIdx % 2 == 0) 0.22f else 0.12f),
                                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        rotate(degrees = auraRotation, pivot = Offset(cx, cy)) {
                            drawArc(
                                brush = Brush.sweepGradient(listOf(neonGreen, pureWhite, softGreen.copy(alpha = 0.2f), neonGreen)),
                                startAngle = 0f,
                                sweepAngle = 300f,
                                useCenter = false,
                                topLeft = Offset(cx - coreRadius, cy - coreRadius),
                                size = Size(coreRadius * 2f, coreRadius * 2f),
                                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        rotate(degrees = -auraRotation * 0.65f, pivot = Offset(cx, cy)) {
                            drawArc(
                                color = softGreen.copy(alpha = 0.55f),
                                startAngle = 35f,
                                sweepAngle = 210f,
                                useCenter = false,
                                topLeft = Offset(cx - coreRadius * 1.14f, cy - coreRadius * 1.14f),
                                size = Size(coreRadius * 2.28f, coreRadius * 2.28f),
                                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        for (dotIdx in 0..9) {
                            val ang = (dotIdx * 0.628f) + (auraRotation * PI / 180.0)
                            val dist = coreRadius * (1.06f + (dotIdx % 3) * 0.06f)
                            val dx = cx + (dist * cos(ang)).toFloat()
                            val dy = cy + (dist * sin(ang)).toFloat()
                            drawCircle(
                                color = if (dotIdx % 2 == 0) neonGreen else pureWhite,
                                radius = if (dotIdx % 3 == 0) 2.8.dp.toPx() else 1.9.dp.toPx(),
                                center = Offset(dx, dy)
                            )
                        }

                        if (isConnecting) {
                            val progRadius = coreRadius * 1.24f
                            drawArc(
                                color = pureWhite,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(cx - progRadius, cy - progRadius),
                                size = Size(progRadius * 2f, progRadius * 2f),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 6.dp, top = 12.dp)
                    ) {
                        Text("PING:", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(selectedServer.ping, color = neonGreen, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp, top = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("SPEED:", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$dlVal Mbps", color = pureWhite, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .scale(activePulseScale)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(colors = listOf(Color(0xFF153021), Color(0xFF060E09))))
                            .border(
                                width = if (isConnected) 2.8.dp else 2.2.dp,
                                brush = Brush.linearGradient(listOf(neonGreen, pureWhite)),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", tint = neonGreen, modifier = Modifier.size(28.dp))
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
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "TAP TO CONNECT"
                                    VpnConnectPhase.CONNECTING -> "LINKING..."
                                    VpnConnectPhase.CONNECTED -> "PULSE ACTIVE"
                                },
                                color = neonGreen,
                                fontSize = 7.sp
                            )
                        }
                    }

                    Text(
                        text = if (isConnected) timerText else if (isConnecting) "$progressPercent%" else "00:00:00",
                        color = neonGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) neonGreen else mutedWhite.copy(alpha = 0.5f))
                        )
                        Text("ENCRYPTED", color = mutedWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                protocols.forEach { proto ->
                    val active = activeProtocol == proto
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onSelectProtocol(proto) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) neonGreen.copy(alpha = 0.24f) else cardDark,
                        border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.16f))
                    ) {
                        Text(proto, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = if (active) pureWhite else mutedWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.65f), RoundedCornerShape(14.dp)).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().clickable { onOpenServers() }, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Text(selectedServer.flag, fontSize = 18.sp)
                        Text(selectedServer.name, color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(selectedServer.load.substringBefore(" "), color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Server Load", color = mutedWhite, fontSize = 9.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(selectedServer.ping, color = neonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Ping", color = mutedWhite, fontSize = 9.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = pureWhite)
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.12f)).border(1.dp, neonGreen.copy(alpha = 0.7f), RoundedCornerShape(10.dp)).clickable(enabled = !isTestingNodes) { onSelectFastestNode() }.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = neonGreen, modifier = Modifier.size(15.dp))
                        Text(if (isTestingNodes) "TESTING NODES..." else "AUTO-SELECT FASTEST NODE", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, pureWhite.copy(alpha = 0.16f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("↓ DOWNLOAD", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(dlVal, color = pureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Mbps", color = mutedWhite, fontSize = 10.sp)
                        WaveChart(neonGreen, pureWhite)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("↑ UPLOAD", color = mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(ulVal, color = pureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Mbps", color = mutedWhite, fontSize = 10.sp)
                        WaveChart(softGreen, neonGreen)
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(neonGreen.copy(alpha = 0.14f)).padding(vertical = 5.dp), contentAlignment = Alignment.Center) {
                    Text(if (radicalSpeedEnabled) "⚡ RADICAL SPEED: ON (رادیکال سرعت)" else "RADICAL SPEED: OFF", color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
                Text(if (isConnected) "SESSION TOTAL: 3.82 GB (In: 2.94 GB • Out: 894 MB)" else "SESSION TOTAL: 0.00 GB", color = mutedWhite, fontSize = 10.sp)
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, pureWhite.copy(alpha = 0.16f), RoundedCornerShape(14.dp)).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    routingModes.forEach { mode ->
                        val active = mode == selectedRoutingMode
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onSelectRoutingMode(mode) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) neonGreen.copy(alpha = 0.22f) else pureWhite.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.12f))
                        ) {
                            Text(mode, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = if (active) pureWhite else mutedWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard("Split Tunneling", "16 apps", Icons.Default.CallSplit, splitTunnelingEnabled, onToggleSplitTunneling, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                    CompactSwitchCard("Kill Switch", "Block leaks", Icons.Default.Security, killSwitchEnabled, onToggleKillSwitch, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard("Fragmentation / Anti-DPI", "Stealth TLS", Icons.Default.Hub, antiDpiEnabled, onToggleAntiDpi, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                    CompactSwitchCard("Radical Speed", "رادیکال سرعت", Icons.Default.Bolt, radicalSpeedEnabled, onToggleRadicalSpeed, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard("Custom DNS", "Cloudflare 1.1.1.1", Icons.Default.Dns, customDnsEnabled, onToggleCustomDns, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                    CompactSwitchCard("IPv6 Tunneling", "Dual Stack", Icons.Default.Public, ipv6Enabled, onToggleIpv6, neonGreen, pureWhite, mutedWhite, Modifier.weight(1f))
                }
            }
        }

        item {
            val ratio = (remainingGb / totalGb).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("PREMIUM SUBSCRIPTION • VIP ACTIVE", color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Expires in $remainingDays Days", color = mutedWhite, fontSize = 10.sp)
                }
                LinearProgressIndicator(progress = ratio, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp)), color = neonGreen, trackColor = pureWhite.copy(alpha = 0.14f))
                Text(String.format(Locale.US, "%.1f GB / %.0f GB Remaining (52.6%% left)", remainingGb, totalGb), color = pureWhite, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun HeaderPillButton(
    text: String,
    icon: ImageVector,
    borderColor: Color,
    textColor: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    Surface(modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() }, shape = RoundedCornerShape(10.dp), color = containerColor, border = BorderStroke(1.dp, borderColor)) {
        Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
            Text(text, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CompactSwitchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color,
    titleColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF08100C)).border(1.dp, titleColor.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Column {
                Text(title, color = titleColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = subtitleColor, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = titleColor,
                checkedTrackColor = accent.copy(alpha = 0.55f)
            )
        )
    }
}

@Composable
private fun SpeedTestModal(
    serverPing: String,
    radicalSpeedEnabled: Boolean,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color,
    onDismiss: () -> Unit
) {
    var isRunning by remember { mutableStateOf(true) }
    var downloadMbps by remember { mutableStateOf(if (radicalSpeedEnabled) 142.8f else 88.4f) }
    var uploadMbps by remember { mutableStateOf(if (radicalSpeedEnabled) 56.4f else 31.2f) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val dlMax = if (radicalSpeedEnabled) 168f else 105f
        val ulMax = if (radicalSpeedEnabled) 68f else 40f
        for (i in 1..8) {
            delay(160L)
            downloadMbps = (dlMax * (0.55f + Random.nextFloat() * 0.45f)).coerceIn(20f, dlMax)
            uploadMbps = (ulMax * (0.50f + Random.nextFloat() * 0.50f)).coerceIn(8f, ulMax)
        }
        isRunning = false
    }

    val ratio = (downloadMbps / 200f).coerceIn(0f, 1f)

    FeatureModal("Speedtest", cardDark, neonGreen, pureWhite, onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isRunning) "Measuring throughput..." else "Test Completed", color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Download", color = mutedWhite, fontSize = 10.sp)
                    Text(String.format(Locale.US, "%.1f Mbps", downloadMbps), color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Column {
                    Text("Upload", color = mutedWhite, fontSize = 10.sp)
                    Text(String.format(Locale.US, "%.1f Mbps", uploadMbps), color = pureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
            LinearProgressIndicator(progress = ratio, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp)), color = neonGreen, trackColor = pureWhite.copy(alpha = 0.14f))
            Text("Ping: $serverPing • Jitter: 2ms", color = mutedWhite, fontSize = 11.sp)
            Button(onClick = { isRunning = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF050B07))) {
                Text(if (isRunning) "Running..." else "Run Again", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfilesServersScreen(
    servers: List<VpnServerItem>,
    selectedServerId: String,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    mutedWhite: Color,
    onOpenCameraScan: () -> Unit,
    onCopyCode: (String) -> Unit,
    onSelectServer: (VpnServerItem) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Profiles & QR Scanner", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Button(onClick = onOpenCameraScan, colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF050B07))) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("اسکن دوربین", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    Text(srv.flag, fontSize = 20.sp)
                    Column {
                        Text(srv.name, color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${srv.load} • ${srv.tag}", color = mutedWhite, fontSize = 10.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { onCopyCode(srv.rawCode) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share Code", tint = neonGreen, modifier = Modifier.size(15.dp))
                    }
                    Text(srv.ping, color = neonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun RulesRoutingScreen(
    routingModes: List<String>,
    selectedRoutingMode: String,
    onSelectRoutingMode: (String) -> Unit,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)) {
        item { Text("Routing Rules", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        items(routingModes) { mode ->
            val active = mode == selectedRoutingMode
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (active) neonGreen.copy(alpha = 0.18f) else cardDark).border(1.dp, if (active) neonGreen else pureWhite.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).clickable { onSelectRoutingMode(mode) }.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(mode, color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (active) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = neonGreen)
            }
        }
    }
}

@Composable
private fun SettingsHubScreen(
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    onOpenSpeedTest: () -> Unit,
    onOpenCameraScan: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)) {
        item { Text("Settings", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenSpeedTest, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = neonGreen.copy(alpha = 0.22f), contentColor = pureWhite)) {
                    Text("Speedtest", fontWeight = FontWeight.Bold)
                }
                Button(onClick = onOpenCameraScan, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF050B07))) {
                    Text("اسکن بارکد", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FeatureModal(
    title: String,
    cardDark: Color,
    neonGreen: Color,
    pureWhite: Color,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)).clickable { onDismiss() }.padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.55f), RoundedCornerShape(18.dp)).clickable(enabled = false) {}.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = pureWhite) }
            }
            content()
        }
    }
}

@Composable
private fun WaveChart(primaryColor: Color, secondaryColor: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
        val w = size.width
        val h = size.height
        val line1 = Path().apply {
            moveTo(0f, h * 0.75f)
            cubicTo(w * 0.25f, h * 0.2f, w * 0.5f, h * 0.85f, w * 0.75f, h * 0.35f)
            cubicTo(w * 0.88f, h * 0.15f, w * 0.95f, h * 0.55f, w, h * 0.25f)
        }
        val line2 = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.3f, h * 0.5f, w * 0.6f, h * 0.85f, w, h * 0.45f)
        }
        drawPath(line2, color = secondaryColor.copy(alpha = 0.65f), style = Stroke(width = 1.6.dp.toPx()))
        drawPath(line1, color = primaryColor, style = Stroke(width = 2.2.dp.toPx()))
    }
}
