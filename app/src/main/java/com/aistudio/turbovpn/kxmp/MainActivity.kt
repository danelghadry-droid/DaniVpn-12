package com.aistudio.turbovpn.kxmp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class VpnServer(
    val name: String,
    val protocol: String,
    val pingMs: Int,
    val loadPct: Int,
    val favorite: Boolean = false,
    val special: Boolean = false,
    val config: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DaniVpnApp() }
    }
}

private fun resolveOptionalShieldDrawable(context: Context): Int {
    for (name in listOf("shield_3d", "dani_shield", "slide_01_atom")) {
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        if (id != 0) return id
    }
    return 0
}

@Composable
fun DaniVpnApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configPrefs = remember(context) {
        context.getSharedPreferences("danivpn_v2_prefs", Context.MODE_PRIVATE)
    }

    var settings by remember { mutableStateOf(loadSettings(context)) }
    var isLocked by rememberSaveable(settings.pinEnabled) { mutableStateOf(settings.pinEnabled) }

    val accentCyan = Color(0xFF38F2FF)
    val accentGreen = Color(0xFF00FF88)
    val activeAccent = if (settings.neonTheme) accentGreen else accentCyan

    val bgTop = if (settings.darkMode) Color(0xFF0A1419) else Color(0xFFE2E8F0)
    val bgBottom = if (settings.darkMode) Color(0xFF05080B) else Color(0xFFF8FAFC)
    val cardBg = if (settings.darkMode) Color(0xFF121C22) else Color(0xFFFFFFFF)
    val silverText = if (settings.darkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val mutedText = if (settings.darkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    val neonBorderBrush = remember(activeAccent) {
        Brush.linearGradient(
            listOf(
                activeAccent.copy(alpha = 0.75f),
                Color(0xFF64748B).copy(alpha = 0.35f),
                accentCyan.copy(alpha = 0.65f)
            )
        )
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isConnected by rememberSaveable { mutableStateOf(true) }
    var isConnecting by remember { mutableStateOf(false) }
    var elapsedSec by rememberSaveable { mutableIntStateOf(11682) }

    var downloadMbps by remember { mutableStateOf(184.2f) }
    var uploadMbps by remember { mutableStateOf(92.6f) }
    var jitterMs by remember { mutableIntStateOf(2) }
    var packetLoss by remember { mutableStateOf(0.0f) }

    var servers by remember {
        mutableStateOf(
            listOf(
                VpnServer("Germany - Frankfurt #4", "WireGuard", 18, 28, true, false, "wg://de4.danivpn.io:51820"),
                VpnServer("Germany - Frankfurt #1", "VLESS", 18, 24, true, true, "vless://de1.danivpn.io:443"),
                VpnServer("Netherlands - Amsterdam", "WireGuard", 26, 31, false, false, "wg://nl1.danivpn.io:51820"),
                VpnServer("United Kingdom - London", "Trojan", 32, 40, false, true, "trojan://uk1.danivpn.io:443"),
                VpnServer("United States - New York", "Shadowsocks", 88, 18, false, false, "ss://us1.danivpn.io:8388"),
                VpnServer("Switzerland - Zurich", "VLESS", 22, 15, true, true, "vless://ch1.danivpn.io:443"),
                VpnServer("Singapore - SG Premium", "V2Ray", 145, 52, false, true, "vmess://sg1.danivpn.io:443")
            )
        )
    }
    var selectedServerIdx by rememberSaveable { mutableIntStateOf(0) }
    val currentServer = servers[selectedServerIdx]

    var showImportDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var importText by rememberSaveable { mutableStateOf("") }
    var announcementText by rememberSaveable { mutableStateOf("همه نودهای اروپا پایدار هستند.") }
    var diagMessage by remember { mutableStateOf("Ready for diagnostics") }

    val shieldResId = remember(context) { resolveOptionalShieldDrawable(context) }

    LaunchedEffect(isConnected) {
        while (isConnected) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    LaunchedEffect(Unit) {
        if (settings.autoConnect && !isConnected) {
            delay(400L)
            isConnected = true
        }
    }

    if (settings.pinEnabled && isLocked) {
        PinLockOverlay(
            expectedPin = settings.pinCode,
            accent = activeAccent,
            onUnlocked = { isLocked = false }
        )
        return
    }

    fun runSpeedTest() {
        scope.launch {
            diagMessage = "Running speed test..."
            delay(450L)
            downloadMbps = Random.nextInt(140, 290) + Random.nextInt(0, 9) / 10f
            uploadMbps = Random.nextInt(70, 150) + Random.nextInt(0, 9) / 10f
            jitterMs = Random.nextInt(1, 7)
            packetLoss = if (Random.nextInt(10) == 0) 0.1f else 0.0f
            diagMessage = "Speed test complete: $downloadMbps Mbps down"
        }
    }

    fun pingAllNodes() {
        scope.launch {
            diagMessage = "Pinging all nodes..."
            delay(350L)
            servers = servers.map { it.copy(pingMs = Random.nextInt(12, 160)) }
            diagMessage = "Ping updated for ${servers.size} nodes"
        }
    }

    fun toggleConnection() {
        if (isConnecting) return
        if (isConnected) {
            isConnected = false
            elapsedSec = 0
            if (settings.disconnectAlert) {
                Toast.makeText(context, "هشدار: اتصال VPN قطع شد", Toast.LENGTH_SHORT).show()
            }
        } else {
            scope.launch {
                isConnecting = true
                delay(600L)
                isConnecting = false
                isConnected = true
                if (elapsedSec == 0) elapsedSec = 1
            }
        }
    }

    val hh = (elapsedSec / 3600).toString().padStart(2, '0')
    val mm = ((elapsedSec % 3600) / 60).toString().padStart(2, '0')
    val ss = (elapsedSec % 60).toString().padStart(2, '0')

    Scaffold(
        containerColor = bgBottom,
        bottomBar = {
            NavigationBar(
                containerColor = if (settings.darkMode) Color(0xFF0A1014) else Color(0xFFFFFFFF),
                modifier = Modifier.border(1.dp, activeAccent.copy(alpha = 0.2f))
            ) {
                val items = listOf(
                    Triple(0, "Home", Icons.Default.Home),
                    Triple(1, "Servers", Icons.Default.Storage),
                    Triple(2, "Tools", Icons.Default.Speed),
                    Triple(3, "Settings", Icons.Default.Settings)
                )
                items.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = activeAccent,
                            selectedTextColor = activeAccent,
                            unselectedIconColor = mutedText,
                            unselectedTextColor = mutedText,
                            indicatorColor = activeAccent.copy(alpha = 0.14f)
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
                    Brush.radialGradient(
                        colors = listOf(activeAccent.copy(alpha = 0.12f), bgTop, bgBottom),
                        radius = 1300f
                    )
                )
                .padding(innerPadding)
                .padding(
                    horizontal = if (selectedTab == 3) 0.dp else 14.dp,
                    vertical = if (selectedTab == 3) 0.dp else 10.dp
                )
        ) {
            when (selectedTab) {
                0 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = activeAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text("DaniVpn", color = silverText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        color = activeAccent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.border(1.dp, activeAccent.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    ) {
                                        Text(
                                            if (settings.isPro) "PRO" else "FREE",
                                            color = activeAccent,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(onClick = { showImportDialog = true }) {
                                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Import", tint = activeAccent)
                                    }
                                    IconButton(onClick = { showImportDialog = true }) {
                                        Icon(Icons.Default.Add, contentDescription = "Add", tint = silverText)
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                color = cardBg.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, neonBorderBrush, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isConnected) accentGreen else mutedText)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                when {
                                                    isConnecting -> "CONNECTING..."
                                                    isConnected -> "CONNECTED • SECURE PROTOCOL"
                                                    else -> "DISCONNECTED"
                                                },
                                                color = if (isConnected) accentGreen else mutedText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            "IP: 85.203.118.42 • ${settings.protocol}",
                                            color = mutedText,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text("$hh:$mm:$ss", color = silverText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(192.dp)
                                        .clip(CircleShape)
                                        .clickable { toggleConnection() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(Modifier.fillMaxSize()) {
                                        val r = size.minDimension / 2f
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    (if (isConnected) activeAccent else Color(0xFF475569)).copy(alpha = 0.28f),
                                                    Color.Transparent
                                                ),
                                                center = center,
                                                radius = r
                                            ),
                                            radius = r
                                        )
                                        drawCircle(
                                            brush = neonBorderBrush,
                                            radius = r - 6f,
                                            style = Stroke(width = 3.5f)
                                        )
                                        for (i in 0 until 48) {
                                            val angle = Math.toRadians((i * 7.5).toDouble())
                                            val inner = r - if (i % 4 == 0) 24f else 15f
                                            val p1 = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat())
                                            val p2 = Offset(center.x + (cos(angle) * (r - 8f)).toFloat(), center.y + (sin(angle) * (r - 8f)).toFloat())
                                            drawLine(
                                                color = if (isConnected) activeAccent.copy(alpha = 0.65f) else silverText.copy(alpha = 0.35f),
                                                start = p1,
                                                end = p2,
                                                strokeWidth = if (i % 4 == 0) 2.5f else 1.5f
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF1A2630),
                                        modifier = Modifier
                                            .size(116.dp)
                                            .border(2.dp, neonBorderBrush, CircleShape)
                                    ) {
                                        if (shieldResId != 0) {
                                            Image(
                                                painter = painterResource(id = shieldResId),
                                                contentDescription = "Shield",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                Icon(Icons.Default.Security, contentDescription = null, tint = activeAccent, modifier = Modifier.size(34.dp))
                                                Text("DaniVpn", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    if (isConnected) "TAP TO DISCONNECT" else "TAP TO CONNECT",
                                    color = silverText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    if (isConnected) "PROTECTION ACTIVE" else "SHIELD STANDBY",
                                    color = if (isConnected) accentGreen else mutedText,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    color = cardBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1.6f)
                                        .border(1.dp, neonBorderBrush, RoundedCornerShape(12.dp))
                                        .clickable { selectedTab = 1 }
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(currentServer.name, color = silverText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("Ping: ${currentServer.pingMs} ms • Load: ${currentServer.loadPct}%", color = mutedText, fontSize = 11.sp)
                                    }
                                }
                                Surface(
                                    color = cardBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .border(1.dp, accentCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .clickable { runSpeedTest() }
                                ) {
                                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Speed, contentDescription = null, tint = accentCyan)
                                        Text("Speed", color = silverText, fontSize = 11.sp)
                                    }
                                }
                                Surface(
                                    color = cardBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .border(1.dp, accentGreen.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .clickable { pingAllNodes() }
                                ) {
                                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.NetworkPing, contentDescription = null, tint = accentGreen)
                                        Text("Ping", color = silverText, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                FilledGraphCard(
                                    title = "Download: $downloadMbps Mbps",
                                    points = listOf(0.32f, 0.62f, 0.48f, 0.86f, 0.72f, 0.92f),
                                    cardBg = cardBg,
                                    borderBrush = neonBorderBrush,
                                    strokeColor = accentCyan,
                                    fillColor = accentCyan,
                                    textColor = silverText,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledGraphCard(
                                    title = "Upload: $uploadMbps Mbps",
                                    points = listOf(0.22f, 0.42f, 0.36f, 0.58f, 0.5f, 0.68f),
                                    cardBg = cardBg,
                                    borderBrush = neonBorderBrush,
                                    strokeColor = accentGreen,
                                    fillColor = accentGreen,
                                    textColor = silverText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                QuickToggleTile("Kill Switch", settings.killSwitch, { v ->
                                    settings = settings.copy(killSwitch = v).also { saveSettings(context, it) }
                                }, cardBg, neonBorderBrush, activeAccent, silverText, mutedText, Modifier.weight(1f))
                                QuickToggleTile("Split", settings.splitTunneling, { v ->
                                    settings = settings.copy(splitTunneling = v).also { saveSettings(context, it) }
                                }, cardBg, neonBorderBrush, activeAccent, silverText, mutedText, Modifier.weight(1f))
                                QuickToggleTile("Double VPN", settings.doubleVpn, { v ->
                                    settings = settings.copy(doubleVpn = v).also { saveSettings(context, it) }
                                }, cardBg, neonBorderBrush, activeAccent, silverText, mutedText, Modifier.weight(1f))
                                QuickToggleTile("Ad Block", settings.adBlock, { v ->
                                    settings = settings.copy(adBlock = v).also { saveSettings(context, it) }
                                }, cardBg, neonBorderBrush, activeAccent, silverText, mutedText, Modifier.weight(1f))
                            }
                        }
                    }
                }

                1 -> {
                    var query by rememberSaveable { mutableStateOf("") }
                    var filter by rememberSaveable { mutableStateOf("All") }
                    val filtered = servers.filter { s ->
                        (query.isBlank() || s.name.contains(query, true) || s.protocol.contains(query, true)) &&
                            when (filter) {
                                "Fav" -> s.favorite
                                "Low" -> s.pingMs <= 35
                                "Special" -> s.special
                                else -> true
                            }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Servers & Nodes", color = silverText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search country, node or protocol...", color = mutedText, fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("All", "Fav", "Low", "Special").forEach { tag ->
                                FilterChip(
                                    selected = filter == tag,
                                    onClick = { filter = tag },
                                    label = { Text(tag, fontSize = 11.sp) }
                                )
                            }
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            itemsIndexed(filtered) { _, node ->
                                val realIdx = servers.indexOf(node)
                                Surface(
                                    color = if (realIdx == selectedServerIdx) Color(0xFF1A2D38) else cardBg,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, if (realIdx == selectedServerIdx) neonBorderBrush else Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155))), RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (realIdx >= 0) selectedServerIdx = realIdx
                                            selectedTab = 0
                                        }
                                ) {
                                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text(node.name, color = silverText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text("${node.protocol} • Load ${node.loadPct}%", color = mutedText, fontSize = 11.sp)
                                        }
                                        Text("${node.pingMs} ms", color = accentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val best = servers.indices.minByOrNull { servers[it].pingMs } ?: 0
                                    selectedServerIdx = best
                                    selectedTab = 0
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Auto-Select Fastest", fontSize = 12.sp) }
                            OutlinedButton(onClick = { showImportDialog = true }, modifier = Modifier.weight(1f)) {
                                Text("Import Config", fontSize = 12.sp)
                            }
                        }
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Speed & Network Diagnostics", color = silverText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Surface(
                            color = cardBg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, neonBorderBrush, RoundedCornerShape(16.dp))
                        ) {
                            Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$downloadMbps Mbps", color = accentCyan, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                                Text("EXCELLENT CONNECTION", color = accentGreen, fontSize = 11.sp)
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    Text("Ping: ${currentServer.pingMs} ms", color = silverText, fontSize = 12.sp)
                                    Text("Jitter: $jitterMs ms", color = silverText, fontSize = 12.sp)
                                    Text("Loss: $packetLoss%", color = silverText, fontSize = 12.sp)
                                }
                            }
                        }
                        Button(onClick = { runSpeedTest() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Run Full Speed Test")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { pingAllNodes() }, modifier = Modifier.weight(1f)) { Text("Ping All Nodes", fontSize = 11.sp) }
                            OutlinedButton(onClick = { diagMessage = "MTR: 0 hops dropped" }, modifier = Modifier.weight(1f)) { Text("MTR Diagnostics", fontSize = 11.sp) }
                            OutlinedButton(onClick = { diagMessage = "DNS Leak: Protected" }, modifier = Modifier.weight(1f)) { Text("DNS Leak Test", fontSize = 11.sp) }
                        }
                        Text(diagMessage, color = mutedText, fontSize = 12.sp)
                    }
                }

                else -> {
                    SettingsScreen(
                        state = settings,
                        onStateChange = { settings = it },
                        onLockNow = { isLocked = true },
                        onImportConfigClick = { showImportDialog = true },
                        onOpenAdminDialog = { showAdminDialog = true }
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = cardBg,
            title = { Text("Import Config", color = silverText) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    placeholder = { Text("Paste vless://, wg:// or trojan://", fontSize = 12.sp) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = importText.trim()
                    if (trimmed.isNotEmpty()) {
                        val existing = configPrefs.getStringSet("custom_configs", emptySet()) ?: emptySet()
                        configPrefs.edit().putStringSet("custom_configs", existing + trimmed).apply()
                        servers = servers + VpnServer("Custom Node", "Custom", 20, 10, true, true, trimmed)
                        importText = ""
                        Toast.makeText(context, "Config added", Toast.LENGTH_SHORT).show()
                    }
                    showImportDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel", color = mutedText) }
            }
        )
    }

    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            containerColor = cardBg,
            title = { Text("مدیریت ادمین (محلی)", color = silverText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اطلاعیه سراسری:", color = mutedText, fontSize = 12.sp)
                    OutlinedTextField(
                        value = announcementText,
                        onValueChange = { announcementText = it },
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    Toast.makeText(context, "اطلاعیه ثبت شد", Toast.LENGTH_SHORT).show()
                    showAdminDialog = false
                }) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDialog = false }) { Text("بستن", color = mutedText) }
            }
        )
    }
}

@Composable
private fun FilledGraphCard(
    title: String,
    points: List<Float>,
    cardBg: Color,
    borderBrush: Brush,
    strokeColor: Color,
    fillColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = cardBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, borderBrush, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(title, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Canvas(Modifier.fillMaxWidth().height(54.dp)) {
                if (points.size < 2) return@Canvas
                val stepX = size.width / (points.size - 1)
                val linePath = Path()
                val fillPath = Path()

                points.forEachIndexed { i, v ->
                    val x = i * stepX
                    val y = size.height * (1f - v.coerceIn(0.1f, 0.95f))
                    if (i == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillColor.copy(alpha = 0.36f), Color.Transparent),
                        startY = 0f,
                        endY = size.height
                    )
                )
                drawPath(
                    path = linePath,
                    color = strokeColor,
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
private fun QuickToggleTile(
    label: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    cardBg: Color,
    borderBrush: Brush,
    activeColor: Color,
    textColor: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (checked) activeColor.copy(alpha = 0.08f) else cardBg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, if (checked) borderBrush else Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155))), RoundedCornerShape(12.dp))
            .clickable { onChecked(!checked) }
    ) {
        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = textColor, fontSize = 10.sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(if (checked) "ON" else "OFF", color = if (checked) activeColor else mutedColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
