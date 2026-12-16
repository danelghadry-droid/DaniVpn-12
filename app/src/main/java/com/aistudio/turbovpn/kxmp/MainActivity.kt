package com.aistudio.turbovpn.kxmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DaniVpnCyberShieldApp()
        }
    }
}

data class ServerNode(
    val name: String,
    val flag: String,
    val ping: String,
    val load: String,
    val tag: String,
    val sparkColor: Color
)

@Composable
fun DaniVpnCyberShieldApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isConnected by remember { mutableStateOf(true) }
    var seconds by remember { mutableIntStateOf(15138) }
    var selectedProtocol by remember { mutableStateOf("WireGuard (AI Opt)") }

    var showSpeedTestSheet by remember { mutableStateOf(false) }
    var showThemeSoundSheet by remember { mutableStateOf(false) }

    LaunchedEffect(isConnected) {
        while (isConnected) {
            delay(1000L)
            seconds += 1
        }
    }

    val bgDark = Color(0xFF040811)
    val cardDark = Color(0xFF0A1322)
    val neonCyan = Color(0xFF22D3EE)
    val neonBlue = Color(0xFF38BDF8)
    val neonPurple = Color(0xFF818CF8)

    val servers = remember {
        listOf(
            ServerNode("Frankfurt, DE - Node #07", "🇩🇪", "12ms", "18% load", "Recommended AI", Color(0xFF10B981)),
            ServerNode("Zurich, CH - Swiss Vault", "🇨🇭", "18ms", "12% load", "Ultra Secure", Color(0xFF10B981)),
            ServerNode("Amsterdam, NL - Core Node", "🇳🇱", "22ms", "25% load", "P2P Optimized", neonBlue),
            ServerNode("Tokyo, JP - Cyber Hub", "🇯🇵", "78ms", "31% load", "Low-Jitter Gaming", Color(0xFFF59E0B)),
            ServerNode("New York, US - Star Node", "🇺🇸", "65ms", "28% load", "4K Streaming", Color(0xFFF59E0B)),
            ServerNode("Singapore - Node #03", "🇸🇬", "88ms", "22% load", "Fast Route", Color(0xFFEF4444))
        )
    }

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
                        listOf(Color(0xFF0B1A33), bgDark, Color(0xFF03050A))
                    )
                )
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> QuantumCoreScreen(
                    isConnected = isConnected,
                    onToggleConnect = { isConnected = !isConnected },
                    seconds = seconds,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    neonPurple = neonPurple,
                    onOpenServers = { selectedTab = 1 },
                    onOpenSpeedTest = { showSpeedTestSheet = true },
                    onOpenThemeSound = { showThemeSoundSheet = true }
                )

                1 -> GlobalNetworkScreen(
                    servers = servers,
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onSelectServer = { selectedTab = 0 }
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

            if (showSpeedTestSheet) {
                FeatureModal(
                    title = "تست سرعت اختصاصی (Speed Test)",
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onDismiss = { showSpeedTestSheet = false }
                ) {
                    Text(
                        "ماژول تست سرعت (Ping / Download / Upload / نمودار پایداری) — هر زمان خواستی کد تست سرعت را اینجا وصل می‌کنیم.",
                        color = Color(0xFFBAE6FD),
                        fontSize = 12.sp
                    )
                }
            }

            if (showThemeSoundSheet) {
                FeatureModal(
                    title = "شخصی‌سازی تم و افکت صوتی",
                    cardDark = cardDark,
                    neonCyan = neonCyan,
                    onDismiss = { showThemeSoundSheet = false }
                ) {
                    Text(
                        "ماژول تم‌های رنگی و افکت‌های صوتی — هر زمان خواستی کد تم و صدا را اینجا وصل می‌کنیم.",
                        color = Color(0xFFDDD6FE),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantumCoreScreen(
    isConnected: Boolean,
    onToggleConnect: () -> Unit,
    seconds: Int,
    cardDark: Color,
    neonCyan: Color,
    neonPurple: Color,
    onOpenServers: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenThemeSound: () -> Unit
) {
    val h = (seconds / 3600).toString().padStart(2, '0')
    val m = ((seconds % 3600) / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')

    var orbitAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isConnected) {
        while (true) {
            delay(35L)
            orbitAngle = (orbitAngle + if (isConnected) 2.2f else 0.7f) % 360f
        }
    }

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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(neonCyan.copy(alpha = 0.25f), neonPurple.copy(alpha = 0.25f))
                                )
                            )
                            .border(1.dp, neonCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = neonCyan)
                    }
                    Column {
                        Text("DANIVPN CYBER SHIELD", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("ULTRA PRO • AI ROUTING", color = neonCyan, fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }
                IconButton(
                    onClick = onOpenThemeSound,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardDark)
                        .border(1.dp, neonCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.Palette, contentDescription = "Theme & Sound", tint = neonCyan)
                }
            }
        }

        // هسته هولوگرافیک پیشرفته وسط صفحه
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .clickable { onToggleConnect() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f

                        // هاله نورانی مرکزی
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = if (isConnected) {
                                    listOf(
                                        neonCyan.copy(alpha = 0.34f),
                                        Color(0xFF0284C7).copy(alpha = 0.14f),
                                        Color.Transparent
                                    )
                                } else {
                                    listOf(
                                        Color(0xFF475569).copy(alpha = 0.22f),
                                        Color.Transparent
                                    )
                                },
                                center = center,
                                radius = maxR
                            ),
                            radius = maxR,
                            center = center
                        )

                        // حلقه بیرونی و قوس نئونی چرخان
                        drawCircle(
                            color = neonCyan.copy(alpha = 0.22f),
                            radius = maxR * 0.90f,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        rotate(degrees = orbitAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, neonCyan, neonPurple, neonCyan)
                                ),
                                startAngle = 0f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(center.x - maxR * 0.90f, center.y - maxR * 0.90f),
                                size = Size(maxR * 1.80f, maxR * 1.80f),
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // مدار بیضی هولوگرافیک
                        rotate(degrees = -28f, pivot = center) {
                            drawOval(
                                color = neonCyan.copy(alpha = 0.35f),
                                topLeft = Offset(center.x - maxR * 0.86f, center.y - maxR * 0.42f),
                                size = Size(maxR * 1.72f, maxR * 0.84f),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }

                        // نقاط گره‌ای روی مدار
                        for (i in 0..5) {
                            val rad = Math.toRadians((i * 60.0) + orbitAngle)
                            val px = center.x + (maxR * 0.72f * cos(rad)).toFloat()
                            val py = center.y + (maxR * 0.72f * sin(rad)).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) neonCyan else neonPurple,
                                radius = 3.5.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }

                        // حلقه داخلی
                        drawCircle(
                            color = if (isConnected) neonCyan.copy(alpha = 0.55f) else Color.Gray.copy(alpha = 0.4f),
                            radius = maxR * 0.54f,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // دکمه مرکزی درخشان
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isConnected) {
                                        listOf(Color(0xFF0891B2).copy(alpha = 0.85f), Color(0xFF1D4ED8).copy(alpha = 0.85f))
                                    } else {
                                        listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                    }
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(neonCyan, neonPurple)
                                ),
                                shape = RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isConnected) "CONNECTED - ENCRYPTED" else "TAP TO CONNECT",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.6.sp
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
                        "Quantum-Resistant 512-bit AES",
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
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardDark)
                    .border(1.dp, neonCyan.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem("Duration", if (isConnected) "$h:$m:$s" else "00:00:00", Color.White)
                MetricItem("Current IP", "185.112.44.88", neonCyan)
                MetricItem("Ping", "12 ms", Color(0xFF34D399))
                MetricItem("Jitter", "1 ms", Color(0xFF60A5FA))
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(cardDark, Color(0xFF0F1F38))
                        )
                    )
                    .border(1.dp, neonCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .clickable { onOpenServers() }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("🇩🇪 Frankfurt - Cyber Node #07 (AI Optimal)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("18% Load • VLESS / WireGuard v2", color = neonCyan, fontSize = 10.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = neonCyan)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardDark)
                    .border(1.dp, neonPurple.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Analytics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "تست سرعت اختصاصی ›",
                        color = neonCyan,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onOpenSpeedTest() }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Download", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        Text("482.4 Mbps", color = neonCyan, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column {
                        Text("Upload", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        Text("195.8 Mbps", color = neonPurple, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
                WaveChart(neonCyan = neonCyan, neonPurple = neonPurple)
            }
        }
    }
}

@Composable
private fun GlobalNetworkScreen(
    servers: List<ServerNode>,
    cardDark: Color,
    neonCyan: Color,
    onSelectServer: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)
    ) {
        item {
            Text("Global Mesh Network", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Search 12,000+ Nodes • AI Auto / Streaming 4K / Gaming", color = neonCyan, fontSize = 11.sp)
        }
        items(servers) { srv ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelectServer() }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(srv.flag, fontSize = 22.sp)
                    Column {
                        Text(srv.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${srv.ping} • ${srv.load} • ${srv.tag}", color = Color(0xFF94A3B8), fontSize = 10.sp)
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
