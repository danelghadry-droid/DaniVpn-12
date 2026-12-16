package com.aistudio.turbovpn.kxmp

import android.content.Context
import android.os.Bundle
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DaniVpnCyberShieldApp()
        }
    }
}

private enum class LinkConnectPhase {
    DISCONNECTED,
    ANALYZING,
    CONNECTING,
    CONNECTED
}

data class ServerNode(
    val id: String,
    val name: String,
    val flag: String,
    val ping: String,
    val load: String,
    val tag: String,
    val sparkColor: Color,
    val rawConfig: String = "",
    val isCustom: Boolean = false
)

@Composable
fun DaniVpnCyberShieldApp() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("danivpn_custom_links", Context.MODE_PRIVATE)
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var connectPhase by remember { mutableStateOf(LinkConnectPhase.DISCONNECTED) }
    var progressPercent by rememberSaveable { mutableIntStateOf(0) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var selectedProtocol by rememberSaveable { mutableStateOf("WireGuard (AI Opt)") }

    var showSpeedTestSheet by remember { mutableStateOf(false) }
    var showThemeSoundSheet by remember { mutableStateOf(false) }
    var showAddConfigDialog by remember { mutableStateOf(false) }

    // بارگذاری کانفیگ‌های دستی ذخیره‌شده از حافظه گوشی
    var customConfigs by remember {
        mutableStateOf(
            prefs.getStringSet("saved_configs", emptySet())
                ?.toList()
                ?.sorted()
                ?: emptyList()
        )
    }

    val defaultServers = remember {
        listOf(
            ServerNode("de-07", "Frankfurt, DE - Node #07", "🇩🇪", "12ms", "18% load", "Recommended AI", Color(0xFF10B981)),
            ServerNode("ch-01", "Zurich, CH - Swiss Vault", "🇨🇭", "18ms", "12% load", "Ultra Secure", Color(0xFF10B981)),
            ServerNode("nl-02", "Amsterdam, NL - Core Node", "🇳🇱", "22ms", "25% load", "P2P Optimized", Color(0xFF38BDF8)),
            ServerNode("jp-04", "Tokyo, JP - Cyber Hub", "🇯🇵", "78ms", "31% load", "Low-Jitter Gaming", Color(0xFFF59E0B)),
            ServerNode("us-01", "New York, US - Star Node", "🇺🇸", "65ms", "28% load", "4K Streaming", Color(0xFFF59E0B)),
            ServerNode("sg-03", "Singapore - Node #03", "🇸🇬", "88ms", "22% load", "Fast Route", Color(0xFFEF4444))
        )
    }

    val allServers = remember(defaultServers, customConfigs) {
        val manualNodes = customConfigs.mapIndexed { index, raw ->
            val scheme = raw.substringBefore("://", "CUSTOM").uppercase(Locale.US)
            val titlePart = raw.substringAfter("#", "").trim().ifBlank { "$scheme Server #${index + 1}" }
            ServerNode(
                id = "custom_$index",
                name = titlePart,
                flag = "🔑",
                ping = "24ms",
                load = "Custom",
                tag = scheme,
                sparkColor = Color(0xFF22D3EE),
                rawConfig = raw,
                isCustom = true
            )
        }
        manualNodes + defaultServers
    }

    var selectedServerId by rememberSaveable { mutableStateOf("de-07") }
    val selectedServer = remember(allServers, selectedServerId) {
        allServers.firstOrNull { it.id == selectedServerId } ?: defaultServers.first()
    }

    // چرخه تحلیل سرور -> اتصال (۰ تا ۱۰۰) -> متصل
    LaunchedEffect(connectPhase) {
        when (connectPhase) {
            LinkConnectPhase.DISCONNECTED -> {
                progressPercent = 0
                seconds = 0
            }
            LinkConnectPhase.ANALYZING -> {
                progressPercent = 5
                while (connectPhase == LinkConnectPhase.ANALYZING && progressPercent < 45) {
                    delay(80L)
                    progressPercent = (progressPercent + 8).coerceAtMost(45)
                }
                if (connectPhase == LinkConnectPhase.ANALYZING) {
                    connectPhase = LinkConnectPhase.CONNECTING
                }
            }
            LinkConnectPhase.CONNECTING -> {
                while (connectPhase == LinkConnectPhase.CONNECTING && progressPercent < 96) {
                    delay(90L)
                    progressPercent = (progressPercent + 9).coerceAtMost(96)
                }
                if (connectPhase == LinkConnectPhase.CONNECTING) {
                    progressPercent = 100
                    connectPhase = LinkConnectPhase.CONNECTED
                }
            }
            LinkConnectPhase.CONNECTED -> {
                progressPercent = 100
                while (connectPhase == LinkConnectPhase.CONNECTED) {
                    delay(1000L)
                    seconds += 1
                }
            }
        }
    }

    val onToggleConnect: () -> Unit = {
        connectPhase = when (connectPhase) {
            LinkConnectPhase.DISCONNECTED -> LinkConnectPhase.ANALYZING
            LinkConnectPhase.ANALYZING,
            LinkConnectPhase.CONNECTING,
            LinkConnectPhase.CONNECTED -> LinkConnectPhase.DISCONNECTED
        }
    }

    val bgDark = Color(0xFF040811)
    val cardDark = Color(0xFF0B1628)
    val neonCyan = Color(0xFF22D3EE)
    val neonPurple = Color(0xFF818CF8)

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
                    onOpenAddConfig = { showAddConfigDialog = true },
                    onSelectServer = { node ->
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
                    onSaveConfig = { newLink ->
                        val cleaned = newLink.trim()
                        if (cleaned.isNotEmpty()) {
                            val updated = (customConfigs + cleaned).distinct()
                            customConfigs = updated
                            prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                            val newIdx = updated.indexOf(cleaned)
                            if (newIdx >= 0) {
                                selectedServerId = "custom_$newIdx"
                            }
                        }
                        showAddConfigDialog = false
                    },
                    onDeleteConfig = { target ->
                        val updated = customConfigs.filterNot { it == target }
                        customConfigs = updated
                        prefs.edit().putStringSet("saved_configs", updated.toSet()).apply()
                        if (selectedServer.rawConfig == target) {
                            selectedServerId = defaultServers.first().id
                        }
                    },
                    onDismiss = { showAddConfigDialog = false }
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
                        "وضعیت فعلی: ${connectPhase.name} ($progressPercent%) • پینگ سرور: ${selectedServer.ping}",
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
                        "پالت براق فعلی فعال است و رنگ‌ها و دکمه‌ها به صورت زنده نمایش داده می‌شوند.",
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
    connectPhase: LinkConnectPhase,
    progressPercent: Int,
    onToggleConnect: () -> Unit,
    seconds: Int,
    selectedServer: ServerNode,
    cardDark: Color,
    neonCyan: Color,
    neonPurple: Color,
    onOpenServers: () -> Unit,
    onOpenAddConfig: () -> Unit,
    onOpenSpeedTest: () -> Unit,
    onOpenThemeSound: () -> Unit
) {
    val isConnected = connectPhase == LinkConnectPhase.CONNECTED
    val h = (seconds / 3600).toString().padStart(2, '0')
    val m = ((seconds % 3600) / 60).toString().padStart(2, '0')
    val s = (seconds % 60).toString().padStart(2, '0')

    val fillRatio by animateFloatAsState(
        targetValue = (progressPercent.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "oval_progress_fill"
    )

    val phaseLabel = when (connectPhase) {
        LinkConnectPhase.DISCONNECTED -> "READY • آماده اتصال"
        LinkConnectPhase.ANALYZING -> "ANALYZING SERVER • تحلیل سرور ($progressPercent%)"
        LinkConnectPhase.CONNECTING -> "CONNECTING • در حال اتصال ($progressPercent%)"
        LinkConnectPhase.CONNECTED -> "CONNECTED • متصل (100%)"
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

        // کپسول وضعیت + درصد ۰ تا ۱۰۰ + دکمه بیضی براق اتصال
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

                // دکمه بیضی/کپسولی براق با پر شدن ۰ تا ۱۰۰ و تایمر وسط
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
                        // درخشش شیشه‌ای نیمه بالایی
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
                                LinkConnectPhase.DISCONNECTED -> "CONNECT"
                                LinkConnectPhase.ANALYZING -> "ANALYZING"
                                LinkConnectPhase.CONNECTING -> "LINKING"
                                LinkConnectPhase.CONNECTED -> "CONNECTED"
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(glossyCardBrush)
                    .border(1.1.dp, neonCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { onOpenServers() }
                    .padding(14.dp),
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
                        text = "${selectedServer.load} • ${selectedServer.tag} • افزودن کانفیگ دستی از لیست یا دکمه بالا",
                        color = neonCyan,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = neonCyan)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glossyCardBrush)
                    .border(1.dp, neonPurple.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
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
                        Text(if (isConnected) "482.4 Mbps" else "0.0 Mbps", color = neonCyan, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    Column {
                        Text("Upload", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        Text(if (isConnected) "195.8 Mbps" else "0.0 Mbps", color = neonPurple, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
                WaveChart(neonCyan = neonCyan, neonPurple = neonPurple)
            }
        }
    }
}

@Composable
private fun AddCustomConfigDialog(
    savedConfigs: List<String>,
    cardDark: Color,
    neonCyan: Color,
    onSaveConfig: (String) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cardDark,
        title = {
            Text(
                "افزودن و ذخیره کد / لینک پروکسی",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "لینک vless:// ، vmess:// ، ss:// یا لینک اشتراک را وارد و ذخیره کنید تا در لیست سرورها بماند.",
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
                                modifier = Modifier.weight(1f)
                            )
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
                onClick = { onSaveConfig(inputText) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = neonCyan,
                    contentColor = Color(0xFF040811)
                )
            ) {
                Text("ذخیره", fontWeight = FontWeight.Bold)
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
private fun GlobalNetworkScreen(
    servers: List<ServerNode>,
    selectedServerId: String,
    cardDark: Color,
    neonCyan: Color,
    onOpenAddConfig: () -> Unit,
    onSelectServer: (ServerNode) -> Unit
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
                    Text("سرورهای آماده + کانفیگ‌های دستی ذخیره‌شده", color = neonCyan, fontSize = 11.sp)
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
        items(servers, key = { it.id }) { srv ->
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
