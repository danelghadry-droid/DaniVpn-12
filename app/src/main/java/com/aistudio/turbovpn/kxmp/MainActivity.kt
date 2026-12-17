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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AuraSlide01StandaloneApp()
        }
    }
}

private enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

private data class RouteNode(
    val id: String,
    val name: String,
    val flag: String,
    val load: String,
    val ping: String,
    val ip: String,
    val configUrl: String
)

@Composable
fun AuraSlide01StandaloneApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) {
        context.getSharedPreferences("aura_slide01_standalone_prefs", Context.MODE_PRIVATE)
    }

    val bgDark = Color(0xFF040A07)
    val cardDark = Color(0xFF0B1510)
    val surfaceDark = Color(0xFF08100C)
    val neonGreen = Color(0xFF00FF66)
    val softGreen = Color(0xFF66FFAA)
    val pureWhite = Color(0xFFFFFFFF)
    val mutedWhite = Color(0xFFD2E5DA)

    val defaultNodes = remember {
        listOf(
            RouteNode("ch-01", "Zürich, CH #01", "🇨🇭", "28% Load", "14ms", "142.250.190.46", "vless://ch01@142.250.190.46:443#Zurich-CH-01"),
            RouteNode("de-01", "Frankfurt, DE #01", "🇩🇪", "18% Load", "12ms", "185.112.44.88", "vless://de01@185.112.44.88:443#Frankfurt-DE-01"),
            RouteNode("nl-02", "Amsterdam, NL #02", "🇳🇱", "25% Load", "19ms", "194.126.18.12", "vless://nl02@194.126.18.12:443#Amsterdam-NL-02"),
            RouteNode("gb-03", "London, UK #03", "🇬🇧", "22% Load", "24ms", "51.140.28.74", "vless://gb03@51.140.28.74:443#London-UK-03"),
            RouteNode("fr-01", "Paris, FR #01", "🇫🇷", "19% Load", "26ms", "163.172.88.14", "vless://fr01@163.172.88.14:443#Paris-FR-01")
        )
    }

    var savedConfigs: List<String> by remember {
        val loaded = prefs.getStringSet("configs", emptySet()) ?: emptySet()
        mutableStateOf(loaded.toList().sorted())
    }
    val pingMapState = remember { mutableStateOf(mapOf<String, String>()) }

    val allNodes: List<RouteNode> = remember(defaultNodes, savedConfigs, pingMapState.value) {
        val customNodes = savedConfigs.mapIndexed { idx, raw ->
            val label = raw.substringAfter("#", missingDelimiterValue = "").trim().ifEmpty {
                "QR Node #${idx + 1}"
            }
            val id = "qr_$idx"
            RouteNode(
                id = id,
                name = label,
                flag = "🌐",
                load = "Direct",
                ping = pingMapState.value[id] ?: "17ms",
                ip = "10.66.0.${10 + idx}",
                configUrl = raw
            )
        }
        val baseNodes = defaultNodes.map { node ->
            val p = pingMapState.value[node.id]
            if (p != null) node.copy(ping = p) else node
        }
        customNodes + baseNodes
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedNodeId by rememberSaveable { mutableStateOf("ch-01") }
    val selectedNode = remember(allNodes, selectedNodeId) {
        allNodes.firstOrNull { it.id == selectedNodeId } ?: allNodes.first()
    }
    val hopNode = remember(allNodes, selectedNode) {
        allNodes.firstOrNull { it.id != selectedNode.id } ?: selectedNode
    }

    var connState by remember { mutableStateOf(ConnectionState.DISCONNECTED) }
    var progress by rememberSaveable { mutableIntStateOf(0) }
    var elapsedSec by rememberSaveable { mutableIntStateOf(0) }
    var isTesting by remember { mutableStateOf(false) }

    var multiHopEnabled by rememberSaveable { mutableStateOf(true) }
    var autoReconnectEnabled by rememberSaveable { mutableStateOf(true) }
    var failoverEnabled by rememberSaveable { mutableStateOf(true) }

    val protocols = remember {
        listOf("VLESS", "ShadowTLS", "TUIC", "Reality", "Trojan", "WireGuard")
    }
    var activeProtocol by rememberSaveable { mutableStateOf("VLESS") }
    var showConfigDialog by remember { mutableStateOf(false) }

    val applyScannedConfig: (String) -> Unit = { raw ->
        val cleaned = raw.trim()
        if (cleaned.isNotEmpty()) {
            val next = (savedConfigs + cleaned).distinct()
            savedConfigs = next
            prefs.edit().putStringSet("configs", next.toSet()).apply()
            val newIdx = next.indexOf(cleaned)
            if (newIdx >= 0) selectedNodeId = "qr_$newIdx"
            selectedTab = 0
            connState = ConnectionState.CONNECTING
            Toast.makeText(context, "کانفیگ ثبت و متصل شد", Toast.LENGTH_SHORT).show()
        }
    }

    val qrLauncher = rememberLauncherForActivityResult(contract = ScanContract()) { res ->
        if (!res.contents.isNullOrBlank()) {
            applyScannedConfig(res.contents)
        } else {
            Toast.makeText(context, "اسکن لغو شد", Toast.LENGTH_SHORT).show()
        }
    }

    val camPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            qrLauncher.launch(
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

    val openCameraScanner: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            qrLauncher.launch(
                ScanOptions().apply {
                    setPrompt("بارکد کانفیگ را داخل کادر قرار دهید")
                    setBeepEnabled(true)
                    setOrientationLocked(false)
                }
            )
        } else {
            camPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(connState) {
        when (connState) {
            ConnectionState.DISCONNECTED -> {
                progress = 0
                elapsedSec = 0
            }
            ConnectionState.CONNECTING -> {
                progress = 5
                while (connState == ConnectionState.CONNECTING && progress < 100) {
                    delay(70L)
                    progress = (progress + 8).coerceAtMost(100)
                }
                if (connState == ConnectionState.CONNECTING) {
                    connState = ConnectionState.CONNECTED
                }
            }
            ConnectionState.CONNECTED -> {
                progress = 100
                while (connState == ConnectionState.CONNECTED) {
                    delay(1000L)
                    elapsedSec += 1
                }
            }
        }
    }

    val onSelectOptimal: () -> Unit = {
        if (!isTesting) {
            scope.launch {
                isTesting = true
                delay(350L)
                val updatedMap = allNodes.mapIndexed { idx, node ->
                    node.id to "${11 + idx * 4 + Random.nextInt(1, 5)}ms"
                }.toMap()
                pingMapState.value = pingMapState.value + updatedMap
                val fastest = allNodes.minByOrNull { node ->
                    (updatedMap[node.id] ?: node.ping).replace("ms", "").trim().toIntOrNull() ?: 999
                }
                if (fastest != null) selectedNodeId = fastest.id
                isTesting = false
                Toast.makeText(context, "بهینه‌ترین سرور انتخاب شد", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isConnected = connState == ConnectionState.CONNECTED
    val isConnecting = connState == ConnectionState.CONNECTING

    val hh = (elapsedSec / 3600).toString().padStart(2, '0')
    val mm = ((elapsedSec % 3600) / 60).toString().padStart(2, '0')
    val ss = (elapsedSec % 60).toString().padStart(2, '0')
    val uptimeStr = "$hh:$mm:$ss"

    val animInf = rememberInfiniteTransition(label = "slide01_pulse")
    val spinDeg by animInf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isConnecting) 1500 else 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )
    val heartScale by animInf.animateFloat(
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
        label = "heart"
    )
    val activeScale = if (isConnected) heartScale else if (isConnecting) 1.03f else 1.0f
    val progAnim by animateFloatAsState(
        targetValue = progress.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "prog_anim"
    )

    Scaffold(
        containerColor = bgDark,
        bottomBar = {
            NavigationBar(containerColor = surfaceDark, contentColor = neonGreen) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Slide 01") },
                    label = { Text("01 Connect", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = neonGreen,
                        selectedTextColor = neonGreen,
                        unselectedIconColor = mutedWhite.copy(alpha = 0.65f),
                        unselectedTextColor = mutedWhite.copy(alpha = 0.65f),
                        indicatorColor = neonGreen.copy(alpha = 0.16f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Layers, contentDescription = "Nodes") },
                    label = { Text("Nodes", fontSize = 10.sp) },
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A1D13), bgDark, Color(0xFF020503))))
                .padding(innerPadding)
        ) {
            if (selectedTab == 0) {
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
                                TopActionChip("Update", Icons.Default.Refresh, cardDark, pureWhite, neonGreen.copy(alpha = 0.4f), onSelectOptimal)
                                TopActionChip("Config", Icons.Default.ContentCopy, cardDark, pureWhite, neonGreen.copy(alpha = 0.4f)) { showConfigDialog = true }
                                Box(
                                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.18f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { openCameraScanner() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Scan", tint = neonGreen, modifier = Modifier.size(16.dp))
                                }
                                Box(
                                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(neonGreen.copy(alpha = 0.15f)).border(1.dp, neonGreen, RoundedCornerShape(10.dp)).clickable { Toast.makeText(context, "Smart Routing Active", Toast.LENGTH_SHORT).show() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = pureWhite, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.55f), RoundedCornerShape(16.dp)).padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = neonGreen, modifier = Modifier.size(13.dp))
                                Text(
                                    text = when (connState) {
                                        ConnectionState.DISCONNECTED -> "READY TO CONNECT • ${selectedNode.name}"
                                        ConnectionState.CONNECTING -> "CONNECTING • $progress%"
                                        ConnectionState.CONNECTED -> "ENCRYPTED • CONNECTED • $uptimeStr"
                                    },
                                    color = neonGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }

                            Box(
                                modifier = Modifier.size(186.dp).clickable {
                                    connState = if (connState == ConnectionState.DISCONNECTED) {
                                        ConnectionState.CONNECTING
                                    } else {
                                        ConnectionState.DISCONNECTED
                                    }
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.42f * (if (isConnected) (0.98f + (activeScale - 1f) * 0.6f) else 1f)
                                    drawCircle(
                                        brush = Brush.radialGradient(listOf(neonGreen.copy(alpha = 0.28f), Color.Transparent), c, r * 1.35f),
                                        radius = r * 1.35f,
                                        center = c
                                    )
                                    rotate(degrees = spinDeg, pivot = c) {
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
                                            sweepAngle = 360f * progAnim,
                                            useCenter = false,
                                            topLeft = Offset(c.x - r * 1.14f, c.y - r * 1.14f),
                                            size = Size(r * 2.28f, r * 2.28f),
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier.size(96.dp).scale(activeScale).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF153021), Color(0xFF060E09)))).border(2.4.dp, Brush.linearGradient(listOf(neonGreen, pureWhite)), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", tint = neonGreen, modifier = Modifier.size(26.dp))
                                        Text(
                                            text = when (connState) {
                                                ConnectionState.DISCONNECTED -> "CONNECT"
                                                ConnectionState.CONNECTING -> "$progress%"
                                                ConnectionState.CONNECTED -> "DISCONNECT"
                                            },
                                            color = pureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                StatColumn("Uptime", uptimeStr, pureWhite, mutedWhite)
                                StatColumn("Latency", selectedNode.ping, neonGreen, mutedWhite)
                                StatColumn("Speed", if (isConnected) "142.8 Mbps" else "0.0 Mbps", pureWhite, mutedWhite)
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("MULTI-HOP (DOUBLE VPN)", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                Switch(
                                    checked = multiHopEnabled,
                                    onCheckedChange = { multiHopEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f))
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(selectedNode.name, color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(" → ", color = neonGreen, fontWeight = FontWeight.ExtraBold)
                                Text(if (multiHopEnabled) hopNode.name else "Direct", color = softGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(" → ", color = neonGreen, fontWeight = FontWeight.ExtraBold)
                                Text("Tunnel", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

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
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { activeProtocol = proto },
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

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, neonGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("SERVER NODE MATRIX", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            allNodes.forEach { node ->
                                val selected = node.id == selectedNode.id
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(surfaceDark).border(1.dp, if (selected) neonGreen else pureWhite.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).clickable { selectedNodeId = node.id }.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${node.flag} ${node.name}", color = pureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(node.load, color = mutedWhite, fontSize = 10.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(node.ping, color = neonGreen, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Button(
                                onClick = onSelectOptimal,
                                enabled = !isTesting,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isTesting) "SELECTING OPTIMAL NODE..." else "AUTO-SELECT OPTIMAL NODE", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cardDark).border(1.dp, pureWhite.copy(alpha = 0.14f), RoundedCornerShape(14.dp)).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("GEO-OPTIMIZATION", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Auto-reconnect on network switch", color = pureWhite, fontSize = 11.sp)
                                Switch(checked = autoReconnectEnabled, onCheckedChange = { autoReconnectEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f)))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Failover backup nodes", color = pureWhite, fontSize = 11.sp)
                                Switch(checked = failoverEnabled, onCheckedChange = { failoverEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = pureWhite, checkedTrackColor = neonGreen.copy(alpha = 0.6f)))
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("ALL NODES & QR", color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Button(onClick = openCameraScanner, colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("اسکن QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    items(allNodes, key = { it.id }) { node ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(cardDark).border(1.dp, if (node.id == selectedNode.id) neonGreen else pureWhite.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).clickable {
                                selectedNodeId = node.id
                                selectedTab = 0
                            }.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${node.flag} ${node.name}", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(node.ping, color = neonGreen, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }

            if (showConfigDialog) {
                var codeInput by rememberSaveable { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showConfigDialog = false },
                    containerColor = cardDark,
                    title = { Text("کانفیگ و اسکن QR", color = pureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    showConfigDialog = false
                                    openCameraScanner()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))
                            ) {
                                Text("باز کردن دوربین برای اسکن", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it },
                                placeholder = { Text("لینک کانفیگ را بچسبانید", fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = neonGreen,
                                    unfocusedBorderColor = pureWhite.copy(alpha = 0.3f),
                                    focusedTextColor = pureWhite,
                                    unfocusedTextColor = pureWhite
                                )
                            )
                            TextButton(onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Config", selectedNode.configUrl))
                                Toast.makeText(context, "کد سرور کپی شد", Toast.LENGTH_SHORT).show()
                            }) {
                                Text("کپی لینک سرور فعلی", color = neonGreen, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            applyScannedConfig(codeInput)
                            showConfigDialog = false
                        }, colors = ButtonDefaults.buttonColors(containerColor = neonGreen, contentColor = Color(0xFF040A07))) {
                            Text("ثبت", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfigDialog = false }) {
                            Text("بستن", color = mutedWhite)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TopActionChip(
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
private fun StatColumn(label: String, value: String, valueColor: Color, labelColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = labelColor, fontSize = 10.sp)
        Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}
