package com.aistudio.turbovpn.kxmp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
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
    val sparkColor: Color,
    val isCustom: Boolean = false
)

@Composable
fun DaniVpnCyberShieldApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences("danivpn_custom_links", Context.MODE_PRIVATE)
    }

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
            VpnServerItem("de-07", "Frankfurt - DE #07", "🇩🇪", "12 ms", "18% Load", "Germany Node", "185.112.44.88", "vless://de07@185.112.44.88:443#Frankfurt-DE-07", Color(0xFF22D3EE)),
            VpnServerItem("ch-06", "Zürich - CH #06", "🇨🇭", "14 ms", "28% Load", "Swiss Vault", "142.250.190.46", "vless://ch06@142.250.190.46:443#Zurich-CH-06", Color(0xFF38BDF8)),
            VpnServerItem("nl-02", "Amsterdam - NL #02", "🇳🇱", "19 ms", "25% Load", "Netherlands Core", "194.126.18.12", "vless://nl02@194.126.18.12:443#Amsterdam-NL-02", Color(0xFF38BDF8)),
            VpnServerItem("gb-03", "London - UK #03", "🇬🇧", "24 ms", "22% Load", "UK Stealth", "51.140.28.74", "vless://gb03@51.140.28.74:443#London-UK-03", Color(0xFF22D3EE)),
            VpnServerItem("fr-01", "Paris - FR #01", "🇫🇷", "26 ms", "19% Load", "France Edge", "163.172.88.14", "vless://fr01@163.172.88.14:443#Paris-FR-01", Color(0xFF38BDF8)),
            VpnServerItem("se-02", "Stockholm - SE #02", "🇸🇪", "29 ms", "15% Load", "Nordic Shield", "89.46.102.33", "vless://se02@89.46.102.33:443#Stockholm-SE-02", Color(0xFF22D3EE)),
            VpnServerItem("tr-04", "Istanbul - TR #04", "🇹🇷", "34 ms", "30% Load", "Bosphorus Relay", "91.93.44.109", "vless://tr04@91.93.44.109:443#Istanbul-TR-04", Color(0xFFFBBF24)),
            VpnServerItem("ae-01", "Dubai - UAE #01", "🇦🇪", "41 ms", "21% Load", "Gulf Turbo", "185.93.22.61", "vless://ae01@185.93.22.61:443#Dubai-UAE-01", Color(0xFFFBBF24)),
            VpnServerItem("us-01", "New York - US #01", "🇺🇸", "68 ms", "28% Load", "US East Star", "104.21.55.19", "vless://us01@104.21.55.19:443#NewYork-US-01", Color(0xFFFBBF24)),
            VpnServerItem("ca-02", "Toronto - CA #02", "🇨🇦", "74 ms", "20% Load", "Canada Node", "192.99.41.80", "vless://ca02@192.99.41.80:443#Toronto-CA-02", Color(0xFFFBBF24)),
            VpnServerItem("jp-04", "Tokyo - JP #04", "🇯🇵", "82 ms", "31% Load", "Japan Cyber", "172.67.140.91", "vless://jp04@172.67.140.91:443#Tokyo-JP-04", Color(0xFFFBBF24)),
            VpnServerItem("sg-03", "Singapore - SG #03", "🇸🇬", "89 ms", "24% Load", "Asia Route", "139.59.118.42", "vless://sg03@139.59.118.42:443#Singapore-SG-03", Color(0xFFEF4444))
        )
    }

    val allServers: List<VpnServerItem> = remember(defaultServers, customConfigs, pingOverrides) {
        val manualNodes: List<VpnServerItem> = customConfigs.mapIndexed { index, raw ->
            val protoEnd = raw.indexOf("://")
            val schemeStr: String = if (protoEnd > 0) {
                raw.substring(0, protoEnd).uppercase(Locale.US)
            } else {
                "DIRECT-CODE"
            }
            val hashIdx = raw.indexOf("#")
            val rawTitle: String = if (hashIdx >= 0 && hashIdx + 1 < raw.length) {
                raw.substring(hashIdx + 1).trim()
            } else {
                ""
            }
            val titlePart: String = if (rawTitle.isEmpty()) {
                "$schemeStr Direct #${index + 1}"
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
                load = "Direct",
                tag = schemeStr,
                ipAddress = "10.66.0.${10 + index}",
                rawCode = raw,
                sparkColor = Color(0xFF22D3EE),
                isCustom = true
            )
        }
        val mappedDefaults: List<VpnServerItem> = defaultServers.map { item ->
            val overrideVal: String? = pingOverrides[item.id]
            if (overrideVal != null) item.copy(ping = overrideVal) else item
        }
        manualNodes + mappedDefaults
    }

    var selectedServerId by rememberSaveable { mutableStateOf("de-07") }
    val selectedServer: VpnServerItem = remember(allServers, selectedServerId) {
        allServers.firstOrNull { it.id == selectedServerId } ?: allServers.first()
    }

    val protocols = remember {
        listOf("VLESS", "Reality", "XHTTP", "Trojan", "WireGuard", "Hysteria2", "TUIC")
    }
    var activeProtocol by rememberSaveable { mutableStateOf("VLESS") }

    val routingModes = remember {
        listOf("Rule-Based", "Global", "Direct / Bypass LAN", "Ad & Tracker Blocker")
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
            showAddConfigDialog = false
            Toast.makeText(context, "اتصال مستقیم با کد آغاز شد", Toast.LENGTH_SHORT).show()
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

    val bgDark = Color(0xFF050811)
    val cardDark = Color(0xFF0C1322)
    val cyanAccent = Color(0xFF22D3EE)
    val goldAccent = Color(0xFFFBBF24)

    Scaffold(
        containerColor = bgDark,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF080E1B),
                contentColor = cyanAccent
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
                            selectedIconColor = cyanAccent,
                            selectedTextColor = cyanAccent,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = cyanAccent.copy(alpha = 0.14f)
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
                        listOf(Color(0xFF091426), bgDark, Color(0xFF03050A))
                    )
                )
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0, 3 -> AuraConnectMainScreen(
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
                    cyanAccent = cyanAccent,
                    goldAccent = goldAccent,
                    onOpenAddConfig = { showAddConfigDialog = true },
                    onOpenServers = { selectedTab = 1 },
                    onOpenSpeedTest = { showSpeedTestSheet = true }
                )

                1 -> ProfilesServersScreen(
                    servers = allServers,
                    selectedServerId = selectedServerId,
                    cardDark = cardDark,
                    cyanAccent = cyanAccent,
                    goldAccent = goldAccent,
                    onOpenAddConfig = { showAddConfigDialog = true },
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
                    cyanAccent = cyanAccent
                )

                4 -> SettingsHubScreen(
                    cardDark = cardDark,
                    cyanAccent = cyanAccent,
                    goldAccent = goldAccent,
                    onOpenSpeedTest = { showSpeedTestSheet = true },
                    onOpenAddConfig = { showAddConfigDialog = true }
                )
            }

            if (showAddConfigDialog) {
                DirectShareAndScanDialog(
                    activeServerCode = selectedServer.rawCode,
                    savedConfigs = customConfigs,
                    cardDark = cardDark,
                    cyanAccent = cyanAccent,
                    goldAccent = goldAccent,
                    onCopyMyShareCode = { code -> copyToClipboard(code) },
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
                        selectedServerId = allServers.firstOrNull { !it.isCustom }?.id ?: "de-07"
                    },
                    onDismiss = { showAddConfigDialog = false }
                )
            }

            if (showSpeedTestSheet) {
                SpeedTestModal(
                    serverPing = selectedServer.ping,
                    radicalSpeedEnabled = radicalSpeedEnabled,
                    cardDark = cardDark,
                    cyanAccent = cyanAccent,
                    goldAccent = goldAccent,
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
    cyanAccent: Color,
    goldAccent: Color,
    onCopyMyShareCode: (String) -> Unit,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = cyanAccent)
                Text("اشتراک کد و اسکن اتصال مستقیم", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // باکس کد اشتراک‌گذاری مستقیم برای کاربر دوم
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(goldAccent.copy(alpha = 0.08f))
                        .border(1.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "کد اشتراک مستقیم این سرور (برای فرستادن به کاربر دیگر):",
                        color = goldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    Text(
                        text = activeServerCode,
                        color = Color.White,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onCopyMyShareCode(activeServerCode) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = goldAccent.copy(alpha = 0.22f),
                                contentColor = goldAccent
                            )
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("کپی کد اشتراک", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ورودی کد یا متن اسکن‌شده QR
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("کد یا لینک QR / vless:// را اینجا بچسبانید", fontSize = 11.sp) },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = cyanAccent,
                        unfocusedBorderColor = Color(0xFF475569),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clipText.isNotBlank()) {
                                inputText = clipText
                                Toast.makeText(context, "متن کد از کلیپ‌بورد خوانده شد", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "چیزی در کلیپ‌بورد نیست", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("خواندن کلیپ‌بورد", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onConnectDirectCode(inputText) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cyanAccent,
                            contentColor = Color(0xFF050811)
                        )
                    ) {
                        Text("اتصال مستقیم با کد", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                if (savedConfigs.isNotEmpty()) {
                    Text("کدهای ذخیره‌شده (${savedConfigs.size}):", color = cyanAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    savedConfigs.forEach { cfg ->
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
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onConnectDirectCode(cfg) }
                            )
                            IconButton(onClick = { onCopyConfig(cfg) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = cyanAccent, modifier = Modifier.size(15.dp))
                            }
                            IconButton(onClick = { onDeleteConfig(cfg) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveConfig(inputText) },
                colors = ButtonDefaults.buttonColors(containerColor = cyanAccent.copy(alpha = 0.25f), contentColor = cyanAccent)
            ) {
                Text("ذخیره کد", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = Color(0xFF94A3B8))
            }
        }
    )
}

@Composable
private fun AuraConnectMainScreen(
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
    cyanAccent: Color,
    goldAccent: Color,
    onOpenAddConfig: () -> Unit,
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

    val infiniteTransition = rememberInfiniteTransition(label = "globe_anim")
    val spinSpeedMillis = if (isConnecting) 2200 else 7500
    val globePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spinSpeedMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globe_rotation"
    )
    val haloAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_sweep"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progressPercent.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "progress_anim"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(goldAccent.copy(alpha = 0.14f))
                            .border(1.dp, goldAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "AURA VPN",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeaderPillButton(
                        text = "Update",
                        icon = Icons.Default.Refresh,
                        borderColor = Color.White.copy(alpha = 0.16f),
                        textColor = Color(0xFFCBD5E1),
                        onClick = { onSelectFastestNode() }
                    )
                    HeaderPillButton(
                        text = "Code / QR",
                        icon = Icons.Default.QrCodeScanner,
                        borderColor = cyanAccent.copy(alpha = 0.5f),
                        textColor = cyanAccent,
                        onClick = onOpenAddConfig
                    )
                    HeaderPillButton(
                        text = "Test",
                        icon = Icons.Default.Bolt,
                        borderColor = goldAccent.copy(alpha = 0.65f),
                        textColor = goldAccent,
                        onClick = onOpenSpeedTest
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(goldAccent.copy(alpha = 0.14f))
                            .border(1.dp, goldAccent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .clickable {
                                Toast.makeText(context, "VIP Shield Active", Toast.LENGTH_SHORT).show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cardDark.copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.dp,
                        if (isConnected) cyanAccent.copy(alpha = 0.65f) else goldAccent.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isConnected) cyanAccent else goldAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "READY TO CONNECT"
                                    VpnConnectPhase.CONNECTING -> "CONNECTING • $progressPercent%"
                                    VpnConnectPhase.CONNECTED -> "ENCRYPTED • CONNECTED $timerText"
                                },
                                color = if (isConnected) cyanAccent else goldAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${selectedServer.flag} ${selectedServer.ipAddress} • ${selectedServer.name}",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(234.dp)
                        .clip(CircleShape)
                        .clickable { onToggleConnect() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val globeRadius = size.minDimension * 0.44f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    if (isConnected || isConnecting) cyanAccent.copy(alpha = 0.25f) else Color(0xFF1E3A8A).copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = globeRadius * 1.18f
                            ),
                            radius = globeRadius * 1.18f,
                            center = center
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF112A4A),
                                    Color(0xFF071121),
                                    Color(0xFF030711)
                                ),
                                center = Offset(center.x - globeRadius * 0.22f, center.y - globeRadius * 0.22f),
                                radius = globeRadius * 1.05f
                            ),
                            radius = globeRadius,
                            center = center
                        )

                        val latFractions = listOf(-0.6f, -0.3f, 0f, 0.3f, 0.6f)
                        latFractions.forEach { lat ->
                            val yOff = center.y + lat * globeRadius
                            val halfWidth = globeRadius * sqrt((1f - lat * lat).coerceAtLeast(0f))
                            drawOval(
                                color = cyanAccent.copy(alpha = 0.22f),
                                topLeft = Offset(center.x - halfWidth, yOff - globeRadius * 0.08f),
                                size = Size(halfWidth * 2f, globeRadius * 0.16f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        for (mIdx in 0..5) {
                            val phaseShift = ((mIdx / 6f) + globePhase) % 1f
                            val lonAngle = (phaseShift * 2.0 * PI)
                            val xRadius = (globeRadius * cos(lonAngle)).toFloat()
                            drawOval(
                                color = if (isConnected || isConnecting) cyanAccent.copy(alpha = 0.35f) else Color(0xFF38BDF8).copy(alpha = 0.22f),
                                topLeft = Offset(center.x - abs(xRadius), center.y - globeRadius),
                                size = Size((abs(xRadius) * 2f).coerceAtLeast(2f), globeRadius * 2f),
                                style = Stroke(width = 1.1.dp.toPx())
                            )
                        }

                        for (nIdx in 0..16) {
                            val theta = ((nIdx * 0.62f) + globePhase * 2f * PI.toFloat())
                            val phi = (((nIdx * 37) % 100) / 100f - 0.5f) * 1.2f
                            val px = center.x + (globeRadius * 0.84f * cos(phi.toDouble()) * cos(theta.toDouble())).toFloat()
                            val py = center.y + (globeRadius * 0.84f * sin(phi.toDouble())).toFloat()
                            drawCircle(
                                color = if (nIdx % 3 == 0) goldAccent else cyanAccent,
                                radius = if (nIdx % 3 == 0) 3.dp.toPx() else 2.2.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }

                        val nodeAngle = (0.42f + globePhase * 0.35f) * 2.0 * PI
                        val nodePos = Offset(
                            x = center.x + (globeRadius * 0.68f * cos(nodeAngle)).toFloat(),
                            y = center.y - globeRadius * 0.38f + (globeRadius * 0.10f * sin(nodeAngle)).toFloat()
                        )
                        drawCircle(
                            color = goldAccent.copy(alpha = if (isConnected || isConnecting) 0.4f else 0.2f),
                            radius = 12.dp.toPx(),
                            center = nodePos
                        )
                        drawCircle(
                            color = goldAccent,
                            radius = 4.dp.toPx(),
                            center = nodePos
                        )

                        rotate(degrees = haloAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        cyanAccent,
                                        goldAccent,
                                        cyanAccent.copy(alpha = 0.1f),
                                        cyanAccent
                                    )
                                ),
                                startAngle = 0f,
                                sweepAngle = 290f,
                                useCenter = false,
                                topLeft = Offset(center.x - globeRadius * 0.62f, center.y - globeRadius * 0.62f),
                                size = Size(globeRadius * 1.24f, globeRadius * 1.24f),
                                style = Stroke(width = 3.5.dp.toPx())
                            )
                        }

                        if (isConnecting) {
                            drawArc(
                                color = goldAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(center.x - globeRadius * 0.72f, center.y - globeRadius * 0.72f),
                                size = Size(globeRadius * 1.44f, globeRadius * 1.44f),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF172740),
                                        Color(0xFF0A1220)
                                    )
                                )
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    listOf(cyanAccent, goldAccent)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Power",
                                tint = if (isConnected) cyanAccent else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "CONNECT"
                                    VpnConnectPhase.CONNECTING -> "$progressPercent%"
                                    VpnConnectPhase.CONNECTED -> "DISCONNECT"
                                },
                                color = if (isConnected) cyanAccent else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = when (connectPhase) {
                                    VpnConnectPhase.DISCONNECTED -> "TAP TO CONNECT"
                                    VpnConnectPhase.CONNECTING -> "LINKING..."
                                    VpnConnectPhase.CONNECTED -> "TAP TO DISCONNECT"
                                },
                                color = Color(0xFF94A3B8),
                                fontSize = 7.sp
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(selectedServer.flag, fontSize = 15.sp)
                    Text(
                        text = if (isConnected) timerText else if (isConnecting) "$progressPercent%" else "00:00:00",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                protocols.forEach { proto ->
                    val active = activeProtocol == proto
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectProtocol(proto) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) cyanAccent.copy(alpha = 0.22f) else cardDark,
                        border = BorderStroke(
                            1.dp,
                            if (active) cyanAccent else Color.White.copy(alpha = 0.12f)
                        )
                    ) {
                        Text(
                            text = proto,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = if (active) Color.White else Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, goldAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenServers() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(selectedServer.flag, fontSize = 18.sp)
                        Text(
                            text = selectedServer.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(selectedServer.load, color = cyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Text(selectedServer.ping, color = Color(0xFF34D399), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(goldAccent.copy(alpha = 0.10f))
                        .border(1.dp, goldAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .clickable(enabled = !isTestingNodes) { onSelectFastestNode() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isTestingNodes) "TESTING NODES..." else "AUTO-SELECT FASTEST NODE",
                            color = goldAccent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            val mult = if (radicalSpeedEnabled) 1.0f else 0.55f
            val dlVal = if (isConnected) String.format(Locale.US, "%.1f", 142.8f * mult) else "0.0"
            val ulVal = if (isConnected) String.format(Locale.US, "%.1f", 56.4f * mult) else "0.0"

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("↓ DOWNLOAD", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(dlVal, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Mbps", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        WaveChart(primaryColor = goldAccent, secondaryColor = cyanAccent)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("↑ UPLOAD", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(ulVal, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Mbps", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        WaveChart(primaryColor = cyanAccent, secondaryColor = goldAccent)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(goldAccent.copy(alpha = 0.12f))
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (radicalSpeedEnabled) "⚡ RADICAL SPEED: ON (رادیکال سرعت)" else "RADICAL SPEED: OFF",
                        color = goldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isConnected) "SESSION TOTAL: 3.82 GB (In: 2.94 GB • Out: 894 MB)" else "SESSION TOTAL: 0.00 GB",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    routingModes.forEach { mode ->
                        val active = mode == selectedRoutingMode
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectRoutingMode(mode) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) cyanAccent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.03f),
                            border = BorderStroke(1.dp, if (active) cyanAccent else Color.White.copy(alpha = 0.08f))
                        ) {
                            Text(
                                text = mode,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = if (active) cyanAccent else Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard(
                        title = "Split Tunneling",
                        subtitle = "16 apps",
                        icon = Icons.Default.CallSplit,
                        checked = splitTunnelingEnabled,
                        onCheckedChange = onToggleSplitTunneling,
                        accent = cyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    CompactSwitchCard(
                        title = "Kill Switch",
                        subtitle = "Block leaks",
                        icon = Icons.Default.Security,
                        checked = killSwitchEnabled,
                        onCheckedChange = onToggleKillSwitch,
                        accent = cyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard(
                        title = "Fragmentation / Anti-DPI",
                        subtitle = "Stealth TLS",
                        icon = Icons.Default.Hub,
                        checked = antiDpiEnabled,
                        onCheckedChange = onToggleAntiDpi,
                        accent = goldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    CompactSwitchCard(
                        title = "Radical Speed",
                        subtitle = "رادیکال سرعت",
                        icon = Icons.Default.Bolt,
                        checked = radicalSpeedEnabled,
                        onCheckedChange = onToggleRadicalSpeed,
                        accent = goldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactSwitchCard(
                        title = "Custom DNS",
                        subtitle = "Cloudflare 1.1.1.1",
                        icon = Icons.Default.Dns,
                        checked = customDnsEnabled,
                        onCheckedChange = onToggleCustomDns,
                        accent = cyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    CompactSwitchCard(
                        title = "IPv6 Tunneling",
                        subtitle = "Dual Stack",
                        icon = Icons.Default.Public,
                        checked = ipv6Enabled,
                        onCheckedChange = onToggleIpv6,
                        accent = cyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            val ratio = (remainingGb / totalGb).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, goldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("PREMIUM SUBSCRIPTION • VIP ACTIVE", color = goldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Expires in $remainingDays Days", color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
                LinearProgressIndicator(
                    progress = ratio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = goldAccent,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                Text(
                    text = String.format(Locale.US, "%.1f GB / %.0f GB Remaining (52.6%% left)", remainingGb, totalGb),
                    color = Color(0xFFCBD5E1),
                    fontSize = 10.sp
                )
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
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0E1729),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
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
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF09101E))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Column {
                Text(title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = Color(0xFF94A3B8), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = accent)
        )
    }
}

@Composable
private fun SpeedTestModal(
    serverPing: String,
    radicalSpeedEnabled: Boolean,
    cardDark: Color,
    cyanAccent: Color,
    goldAccent: Color,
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

    FeatureModal(
        title = "Speedtest",
        cardDark = cardDark,
        cyanAccent = cyanAccent,
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isRunning) "Measuring throughput..." else "Test Completed",
                color = cyanAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Download", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    Text(String.format(Locale.US, "%.1f Mbps", downloadMbps), color = cyanAccent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Column {
                    Text("Upload", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    Text(String.format(Locale.US, "%.1f Mbps", uploadMbps), color = goldAccent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
            LinearProgressIndicator(
                progress = ratio,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = cyanAccent,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            Text("Ping: $serverPing • Jitter: 2ms", color = Color(0xFFCBD5E1), fontSize = 11.sp)
            Button(
                onClick = { isRunning = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = cyanAccent, contentColor = Color(0xFF050811))
            ) {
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
    cyanAccent: Color,
    goldAccent: Color,
    onOpenAddConfig: () -> Unit,
    onCopyCode: (String) -> Unit,
    onSelectServer: (VpnServerItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profiles & Share Codes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Button(
                    onClick = onOpenAddConfig,
                    colors = ButtonDefaults.buttonColors(containerColor = cyanAccent.copy(alpha = 0.2f), contentColor = cyanAccent)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Scan / Add Code", fontSize = 11.sp)
                }
            }
        }
        items(servers, key = { it.id }) { srv ->
            val selected = srv.id == selectedServerId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(cardDark)
                    .border(1.dp, if (selected) cyanAccent else Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .clickable { onSelectServer(srv) }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    Text(srv.flag, fontSize = 20.sp)
                    Column {
                        Text(srv.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${srv.load} • ${srv.tag}", color = Color(0xFF94A3B8), fontSize = 10.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { onCopyCode(srv.rawCode) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share Code", tint = goldAccent, modifier = Modifier.size(15.dp))
                    }
                    Text(srv.ping, color = srv.sparkColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
    cyanAccent: Color
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Text("Routing Rules", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        items(routingModes) { mode ->
            val active = mode == selectedRoutingMode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) cyanAccent.copy(alpha = 0.14f) else cardDark)
                    .border(1.dp, if (active) cyanAccent else Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .clickable { onSelectRoutingMode(mode) }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(mode, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (active) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = cyanAccent)
                }
            }
        }
    }
}

@Composable
private fun SettingsHubScreen(
    cardDark: Color,
    cyanAccent: Color,
    goldAccent: Color,
    onOpenSpeedTest: () -> Unit,
    onOpenAddConfig: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Text("Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenSpeedTest,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = cyanAccent.copy(alpha = 0.2f), contentColor = cyanAccent)
                ) {
                    Text("Speedtest", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onOpenAddConfig,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = goldAccent.copy(alpha = 0.2f), contentColor = goldAccent)
                ) {
                    Text("Share / Scan Code", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FeatureModal(
    title: String,
    cardDark: Color,
    cyanAccent: Color,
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
                .clip(RoundedCornerShape(18.dp))
                .background(cardDark)
                .border(1.dp, cyanAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
private fun WaveChart(primaryColor: Color, secondaryColor: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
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
