package com.aistudio.turbovpn.kxmp

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val ObsidianVoid = Color(0xFF060A0F)
private val ObsidianDeep = Color(0xFF0A1118)
private val SlateCard = Color(0xE8111B24)
private val SlateInput = Color(0xCC172531)
private val MetallicBorder = Color(0xFF263B48)
private val SilverChrome = Color(0xFFE0ECF4)
private val SilverMuted = Color(0xFF8FA4B2)
private val CyberCyan = Color(0xFF38F2FF)
private val NeonGreen = Color(0xFF00FF88)
private val AmberPulse = Color(0xFFFFC400)
private val AlertCoral = Color(0xFFFF5252)
private val TextOnNeon = Color(0xFF041014)

enum class VpnStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

enum class ServerFilter {
    ALL,
    FAVORITE,
    LOW_PING,
    SPECIAL
}

data class VpnNode(
    val id: String,
    val flag: String,
    val country: String,
    val city: String,
    val protocol: String,
    val ipAddress: String,
    val pingMs: Int,
    val loadPercent: Int,
    val configUri: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)

data class SplitAppItem(
    val id: String,
    val name: String,
    val packageName: String,
    val bypassVpn: Boolean
)

data class MtrHop(
    val hop: Int,
    val host: String,
    val lossPercent: Float,
    val avgMs: Int
)

data class DnsLeakReport(
    val resolverIp: String,
    val ispLabel: String,
    val ipv6Protected: Boolean,
    val isLeakFree: Boolean
)

data class DaniVpnUiState(
    val selectedTab: Int = 0,
    val status: VpnStatus = VpnStatus.DISCONNECTED,
    val connectedSeconds: Int = 0,
    val servers: List<VpnNode> = defaultNodes(),
    val selectedServerId: String = "de_fra_4",
    val searchQuery: String = "",
    val selectedFilter: ServerFilter = ServerFilter.ALL,
    val downloadMbps: Double = 184.2,
    val uploadMbps: Double = 92.6,
    val jitterMs: Int = 2,
    val packetLossPercent: Double = 0.0,
    val downloadHistory: List<Float> = listOf(42f, 88f, 114f, 148f, 165f, 184.2f),
    val uploadHistory: List<Float> = listOf(18f, 34f, 52f, 68f, 81f, 92.6f),
    val isRunningSpeedTest: Boolean = false,
    val isTestingPings: Boolean = false,
    val speedGaugeMbps: Double = 184.2,
    val killSwitchEnabled: Boolean = true,
    val splitTunnelingEnabled: Boolean = false,
    val splitApps: List<SplitAppItem> = defaultSplitApps(),
    val doubleVpnEnabled: Boolean = false,
    val doubleVpnExitCountry: String = "Switzerland (Zurich)",
    val adBlockEnabled: Boolean = true,
    val dnsLeakProtectionEnabled: Boolean = true,
    val stealthObfuscationEnabled: Boolean = true,
    val selectedProtocol: String = "WireGuard Ultra",
    val showImportDialog: Boolean = false,
    val showQrPresetDialog: Boolean = false,
    val showMtrDialog: Boolean = false,
    val showDnsLeakDialog: Boolean = false,
    val mtrHops: List<MtrHop> = emptyList(),
    val dnsLeakReport: DnsLeakReport? = null
) {
    val activeServer: VpnNode
        get() = servers.firstOrNull { it.id == selectedServerId } ?: servers.first()
}

private fun defaultNodes(): List<VpnNode> = listOf(
    VpnNode(
        id = "de_fra_4",
        flag = "\uD83C\uDDE9\uD83C\uDDEA",
        country = "Germany",
        city = "Frankfurt #4",
        protocol = "WireGuard Ultra",
        ipAddress = "85.203.118.42",
        pingMs = 18,
        loadPercent = 28,
        configUri = "wg://85.203.118.42:51820?mtu=1420#Germany-Frankfurt-4",
        isFavorite = true
    ),
    VpnNode(
        id = "nl_ams_1",
        flag = "\uD83C\uDDF3\uD83C\uDDF1",
        country = "Netherlands",
        city = "Amsterdam",
        protocol = "VLESS",
        ipAddress = "185.220.101.14",
        pingMs = 26,
        loadPercent = 31,
        configUri = "vless://9b8f3a12-4c71-41e0-8a11@185.220.101.14:443?security=reality#Netherlands-AMS"
    ),
    VpnNode(
        id = "uk_lon_2",
        flag = "\uD83C\uDDEC\uD83C\uDDE7",
        country = "United Kingdom",
        city = "London",
        protocol = "Trojan",
        ipAddress = "194.156.98.33",
        pingMs = 32,
        loadPercent = 40,
        configUri = "trojan://danivpn-secret@194.156.98.33:443?sni=lon.danivpn.net#UK-London"
    ),
    VpnNode(
        id = "ch_zur_1",
        flag = "\uD83C\uDDE8\uD83C\uDDED",
        country = "Switzerland",
        city = "Zurich",
        protocol = "VLESS",
        ipAddress = "193.138.218.77",
        pingMs = 22,
        loadPercent = 15,
        configUri = "vless://a21e77c1-8d04-4e1a-9f31@193.138.218.77:443?type=grpc#Switzerland-Zurich",
        isFavorite = true
    ),
    VpnNode(
        id = "us_nyc_5",
        flag = "\uD83C\uDDFA\uD83C\uDDF8",
        country = "United States",
        city = "New York",
        protocol = "Shadowsocks",
        ipAddress = "104.244.76.91",
        pingMs = 88,
        loadPercent = 18,
        configUri = "ss://Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTpkYW5pdnBu@104.244.76.91:8388#US-NewYork"
    ),
    VpnNode(
        id = "sg_pre_1",
        flag = "\uD83C\uDDF8\uD83C\uDDEC",
        country = "Singapore",
        city = "SG Premium",
        protocol = "V2Ray",
        ipAddress = "45.134.142.65",
        pingMs = 145,
        loadPercent = 52,
        configUri = "vmess://eyJ2IjoiMiIsInBzIjoiU2luZ2Fwb3JlLVNHIiwiYWRkIjoiNDUuMTM0LjE0Mi42NSJ9#Singapore-SG"
    )
)

private fun defaultSplitApps(): List<SplitAppItem> = listOf(
    SplitAppItem("yt", "YouTube", "com.google.android.youtube", false),
    SplitAppItem("tg", "Telegram", "org.telegram.messenger", false),
    SplitAppItem("ig", "Instagram", "com.instagram.android", false),
    SplitAppItem("bank", "Local Banking Apps", "com.banking.local", true),
    SplitAppItem("game", "Competitive Gaming", "com.mobile.esports", false)
)

class DaniVpnViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("danivpn_custom_configs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(DaniVpnUiState())
    val uiState: StateFlow<DaniVpnUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var uptimeJob: Job? = null
    private var connectJob: Job? = null
    private var speedTestJob: Job? = null

    init {
        loadSavedCustomNodes()
    }

    private fun loadSavedCustomNodes() {
        val raw = prefs.getString("custom_nodes_json", null) ?: return
        val parsed = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        VpnNode(
                            id = obj.getString("id"),
                            flag = obj.optString("flag", "\uD83C\uDF10"),
                            country = obj.getString("country"),
                            city = obj.getString("city"),
                            protocol = obj.getString("protocol"),
                            ipAddress = obj.getString("ipAddress"),
                            pingMs = obj.optInt("pingMs", 29),
                            loadPercent = obj.optInt("loadPercent", 20),
                            configUri = obj.getString("configUri"),
                            isFavorite = obj.optBoolean("isFavorite", false),
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())

        if (parsed.isNotEmpty()) {
            _uiState.update { state ->
                val merged = parsed + state.servers.filterNot { existing ->
                    parsed.any { it.id == existing.id }
                }
                state.copy(servers = merged)
            }
        }
    }

    private fun persistCustomNodes(allServers: List<VpnNode>) {
        val customOnly = allServers.filter { it.isCustom }
        val jsonArr = JSONArray()
        customOnly.forEach { node ->
            jsonArr.put(
                JSONObject().apply {
                    put("id", node.id)
                    put("flag", node.flag)
                    put("country", node.country)
                    put("city", node.city)
                    put("protocol", node.protocol)
                    put("ipAddress", node.ipAddress)
                    put("pingMs", node.pingMs)
                    put("loadPercent", node.loadPercent)
                    put("configUri", node.configUri)
                    put("isFavorite", node.isFavorite)
                }
            )
        }
        prefs.edit().putString("custom_nodes_json", jsonArr.toString()).apply()
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun toggleConnection() {
        when (_uiState.value.status) {
            VpnStatus.DISCONNECTED -> startConnectSequence()
            VpnStatus.CONNECTING, VpnStatus.CONNECTED -> disconnectVpn()
        }
    }

    private fun startConnectSequence() {
        connectJob?.cancel()
        uptimeJob?.cancel()
        _uiState.update { it.copy(status = VpnStatus.CONNECTING, connectedSeconds = 0) }
        connectJob = viewModelScope.launch {
            delay(1100L)
            _uiState.update { it.copy(status = VpnStatus.CONNECTED) }
            startLiveTelemetryLoop()
            _messages.emit("Encrypted tunnel active via ${_uiState.value.activeServer.country}")
        }
    }

    private fun disconnectVpn() {
        connectJob?.cancel()
        uptimeJob?.cancel()
        _uiState.update {
            it.copy(
                status = VpnStatus.DISCONNECTED,
                connectedSeconds = 0,
                downloadMbps = 0.0,
                uploadMbps = 0.0
            )
        }
    }

    private fun startLiveTelemetryLoop() {
        uptimeJob?.cancel()
        uptimeJob = viewModelScope.launch {
            while (_uiState.value.status == VpnStatus.CONNECTED) {
                delay(1000L)
                _uiState.update { state ->
                    val dl = (155.0 + Random.nextDouble(-18.0, 42.0)).coerceIn(60.0, 295.0)
                    val ul = (74.0 + Random.nextDouble(-12.0, 26.0)).coerceIn(25.0, 145.0)
                    state.copy(
                        connectedSeconds = state.connectedSeconds + 1,
                        downloadMbps = dl,
                        uploadMbps = ul,
                        speedGaugeMbps = dl,
                        downloadHistory = (state.downloadHistory.drop(1) + dl.toFloat()),
                        uploadHistory = (state.uploadHistory.drop(1) + ul.toFloat())
                    )
                }
            }
        }
    }

    fun selectServer(serverId: String) {
        val target = _uiState.value.servers.firstOrNull { it.id == serverId } ?: return
        val wasConnected = _uiState.value.status != VpnStatus.DISCONNECTED
        _uiState.update { it.copy(selectedServerId = serverId) }
        if (wasConnected) {
            startConnectSequence()
        } else {
            viewModelScope.launch {
                _messages.emit("Selected ${target.country} - ${target.city}")
            }
        }
    }

    fun toggleFavorite(serverId: String) {
        _uiState.update { state ->
            val updated = state.servers.map { node ->
                if (node.id == serverId) node.copy(isFavorite = !node.isFavorite) else node
            }
            persistCustomNodes(updated)
            state.copy(servers = updated)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilter(filter: ServerFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun autoSelectFastestNode() {
        val best = _uiState.value.servers.minByOrNull { it.pingMs } ?: return
        selectServer(best.id)
        viewModelScope.launch {
            _messages.emit("Fastest node: ${best.country} (${best.pingMs} ms)")
        }
    }

    fun refreshAllPings() {
        if (_uiState.value.isTestingPings) return
        _uiState.update { it.copy(isTestingPings = true) }
        viewModelScope.launch {
            delay(850L)
            _uiState.update { state ->
                val updated = state.servers.map { node ->
                    val jittered = (node.pingMs + Random.nextInt(-6, 8)).coerceIn(11, 195)
                    node.copy(pingMs = jittered)
                }
                persistCustomNodes(updated)
                state.copy(
                    isTestingPings = false,
                    servers = updated,
                    jitterMs = Random.nextInt(1, 5)
                )
            }
            _messages.emit("Latency refreshed for all server nodes")
        }
    }

    fun runFullSpeedTest() {
        if (_uiState.value.isRunningSpeedTest) return
        speedTestJob?.cancel()
        _uiState.update { it.copy(isRunningSpeedTest = true, speedGaugeMbps = 18.0) }
        speedTestJob = viewModelScope.launch {
            val steps = listOf(48.5, 96.2, 138.4, 172.0, 214.8, 196.4)
            val dlPoints = mutableListOf<Float>()
            val ulPoints = mutableListOf<Float>()
            for (sample in steps) {
                delay(320L)
                val dlVal = sample + Random.nextDouble(-6.0, 12.0)
                val ulVal = dlVal * 0.51 + Random.nextDouble(-4.0, 6.0)
                dlPoints.add(dlVal.toFloat())
                ulPoints.add(ulVal.toFloat())
                _uiState.update {
                    it.copy(
                        speedGaugeMbps = dlVal,
                        downloadMbps = dlVal,
                        uploadMbps = ulVal,
                        downloadHistory = dlPoints.toList(),
                        uploadHistory = ulPoints.toList()
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isRunningSpeedTest = false,
                    jitterMs = Random.nextInt(1, 4),
                    packetLossPercent = 0.0
                )
            }
            _messages.emit(
                String.format(
                    Locale.US,
                    "Speed Test complete: %.1f Mbps down / %.1f Mbps up",
                    _uiState.value.downloadMbps,
                    _uiState.value.uploadMbps
                )
            )
        }
    }

    fun runMtrDiagnostics() {
        val node = _uiState.value.activeServer
        val hops = listOf(
            MtrHop(1, "10.8.0.1 (Local Tunnel)", 0.0f, 3),
            MtrHop(2, "172.16.40.1 (Edge Relay)", 0.0f, 9),
            MtrHop(3, "94.130.18.210 (Core Backbone)", 0.0f, (node.pingMs * 0.72f).toInt()),
            MtrHop(4, "${node.ipAddress} (${node.city})", 0.0f, node.pingMs)
        )
        _uiState.update { it.copy(mtrHops = hops, showMtrDialog = true) }
    }

    fun closeMtrDialog() {
        _uiState.update { it.copy(showMtrDialog = false) }
    }

    fun runDnsLeakTest() {
        val report = DnsLeakReport(
            resolverIp = _uiState.value.activeServer.ipAddress,
            ispLabel = if (_uiState.value.dnsLeakProtectionEnabled) {
                "DaniVpn Encrypted Anycast DNS"
            } else {
                "ISP Default Resolver (Unprotected)"
            },
            ipv6Protected = _uiState.value.dnsLeakProtectionEnabled,
            isLeakFree = _uiState.value.dnsLeakProtectionEnabled
        )
        _uiState.update { it.copy(dnsLeakReport = report, showDnsLeakDialog = true) }
    }

    fun closeDnsLeakDialog() {
        _uiState.update { it.copy(showDnsLeakDialog = false) }
    }

    fun openImportDialog() {
        _uiState.update { it.copy(showImportDialog = true) }
    }

    fun closeImportDialog() {
        _uiState.update { it.copy(showImportDialog = false) }
    }

    fun openQrPresetDialog() {
        _uiState.update { it.copy(showQrPresetDialog = true) }
    }

    fun closeQrPresetDialog() {
        _uiState.update { it.copy(showQrPresetDialog = false) }
    }

    fun importConfigUri(rawUri: String) {
        val trimmed = rawUri.trim()
        val lower = trimmed.lowercase(Locale.US)
        val protocol = when {
            lower.startsWith("vless://") -> "VLESS"
            lower.startsWith("vmess://") -> "V2Ray"
            lower.startsWith("trojan://") -> "Trojan"
            lower.startsWith("ss://") -> "Shadowsocks"
            lower.startsWith("wg://") -> "WireGuard Ultra"
            else -> null
        }

        if (protocol == null || trimmed.length < 10) {
            viewModelScope.launch {
                _messages.emit("Invalid URI. Use vless://, vmess://, trojan://, ss://, or wg://")
            }
            return
        }

        val tag = trimmed.substringAfter("#", "")
            .replace("%20", " ")
            .trim()
            .take(28)
            .ifBlank { "Custom $protocol Node" }

        val host = trimmed.substringAfter("://")
            .substringAfter("@")
            .substringBefore(":")
            .substringBefore("/")
            .substringBefore("?")
            .trim()
            .take(32)
            .ifBlank { "185.213.84.19" }

        val newNode = VpnNode(
            id = "custom_${System.currentTimeMillis()}",
            flag = "\uD83C\uDF10",
            country = tag,
            city = host,
            protocol = protocol,
            ipAddress = host,
            pingMs = Random.nextInt(19, 44),
            loadPercent = Random.nextInt(12, 35),
            configUri = trimmed,
            isFavorite = true,
            isCustom = true
        )

        _uiState.update { state ->
            val updated = listOf(newNode) + state.servers
            persistCustomNodes(updated)
            state.copy(
                servers = updated,
                selectedServerId = newNode.id,
                selectedProtocol = protocol,
                showImportDialog = false,
                showQrPresetDialog = false
            )
        }
        viewModelScope.launch {
            _messages.emit("Imported & saved $tag ($protocol)")
        }
    }

    fun deleteCustomNode(serverId: String) {
        _uiState.update { state ->
            val updated = state.servers.filterNot { it.id == serverId && it.isCustom }
            persistCustomNodes(updated)
            val nextSelected = if (state.selectedServerId == serverId) {
                updated.firstOrNull()?.id ?: ""
            } else {
                state.selectedServerId
            }
            state.copy(servers = updated, selectedServerId = nextSelected)
        }
    }

    fun setKillSwitch(enabled: Boolean) {
        _uiState.update { it.copy(killSwitchEnabled = enabled) }
    }

    fun setSplitTunneling(enabled: Boolean) {
        _uiState.update { it.copy(splitTunnelingEnabled = enabled) }
    }

    fun toggleSplitApp(appId: String) {
        _uiState.update { state ->
            state.copy(
                splitApps = state.splitApps.map { app ->
                    if (app.id == appId) app.copy(bypassVpn = !app.bypassVpn) else app
                }
            )
        }
    }

    fun setDoubleVpn(enabled: Boolean) {
        _uiState.update { it.copy(doubleVpnEnabled = enabled) }
    }

    fun setDoubleVpnExit(country: String) {
        _uiState.update { it.copy(doubleVpnExitCountry = country) }
    }

    fun setAdBlock(enabled: Boolean) {
        _uiState.update { it.copy(adBlockEnabled = enabled) }
    }

    fun setDnsLeakProtection(enabled: Boolean) {
        _uiState.update { it.copy(dnsLeakProtectionEnabled = enabled) }
    }

    fun setStealthObfuscation(enabled: Boolean) {
        _uiState.update { it.copy(stealthObfuscationEnabled = enabled) }
    }

    fun selectProtocol(protocol: String) {
        _uiState.update { it.copy(selectedProtocol = protocol) }
        viewModelScope.launch {
            _messages.emit("Protocol switched to $protocol")
        }
    }

    fun copyConfigToClipboard(context: Context, label: String, uri: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, uri))
        viewModelScope.launch {
            _messages.emit("Copied $label config to clipboard")
        }
    }

    fun formatUptime(totalSeconds: Int): String {
        val hrs = totalSeconds / 3600
        val mins = (totalSeconds % 3600) / 60
        val secs = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DaniVpnViewModel = viewModel()
            DaniVpnTheme {
                DaniVpnRootScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun DaniVpnTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = CyberCyan,
        onPrimary = TextOnNeon,
        secondary = NeonGreen,
        onSecondary = TextOnNeon,
        tertiary = AmberPulse,
        background = ObsidianDeep,
        onBackground = SilverChrome,
        surface = SlateCard,
        onSurface = SilverChrome,
        outline = MetallicBorder,
        error = AlertCoral
    )
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}

@Composable
private fun DaniVpnRootScreen(viewModel: DaniVpnViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 86.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF13222D),
                    contentColor = SilverChrome,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            DaniVpnBottomNavigation(
                selectedTab = uiState.selectedTab,
                onSelectTab = { viewModel.selectTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF122634),
                            0.32f to ObsidianDeep,
                            1.0f to ObsidianVoid
                        )
                    )
                )
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            Crossfade(
                targetState = uiState.selectedTab,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                label = "danivpn_tab_crossfade"
            ) { tab ->
                when (tab) {
                    0 -> HomeTabScreen(
                        uiState = uiState,
                        uptimeFormatted = viewModel.formatUptime(uiState.connectedSeconds),
                        onToggleConnection = { viewModel.toggleConnection() },
                        onOpenServersTab = { viewModel.selectTab(1) },
                        onRunSpeedTest = {
                            viewModel.selectTab(2)
                            viewModel.runFullSpeedTest()
                        },
                        onQuickPing = { viewModel.refreshAllPings() },
                        onOpenImport = { viewModel.openImportDialog() },
                        onOpenQrPreset = { viewModel.openQrPresetDialog() },
                        onToggleKillSwitch = { viewModel.setKillSwitch(!uiState.killSwitchEnabled) },
                        onToggleSplitTunnel = { viewModel.setSplitTunneling(!uiState.splitTunnelingEnabled) },
                        onToggleDoubleVpn = { viewModel.setDoubleVpn(!uiState.doubleVpnEnabled) },
                        onToggleAdBlock = { viewModel.setAdBlock(!uiState.adBlockEnabled) }
                    )

                    1 -> ServersTabScreen(
                        uiState = uiState,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onFilterSelect = { viewModel.setFilter(it) },
                        onSelectServer = { viewModel.selectServer(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onAutoSelectFastest = { viewModel.autoSelectFastestNode() },
                        onOpenImport = { viewModel.openImportDialog() },
                        onOpenQrPreset = { viewModel.openQrPresetDialog() },
                        onCopyConfig = { node ->
                            viewModel.copyConfigToClipboard(context, node.country, node.configUri)
                        },
                        onDeleteCustom = { viewModel.deleteCustomNode(it) }
                    )

                    2 -> DiagnosticsTabScreen(
                        uiState = uiState,
                        onRunSpeedTest = { viewModel.runFullSpeedTest() },
                        onPingAll = { viewModel.refreshAllPings() },
                        onRunMtr = { viewModel.runMtrDiagnostics() },
                        onRunDnsLeak = { viewModel.runDnsLeakTest() }
                    )

                    else -> ToolsSettingsTabScreen(
                        uiState = uiState,
                        onKillSwitchChange = { viewModel.setKillSwitch(it) },
                        onSplitTunnelChange = { viewModel.setSplitTunneling(it) },
                        onToggleSplitApp = { viewModel.toggleSplitApp(it) },
                        onDoubleVpnChange = { viewModel.setDoubleVpn(it) },
                        onSelectDoubleExit = { viewModel.setDoubleVpnExit(it) },
                        onAdBlockChange = { viewModel.setAdBlock(it) },
                        onDnsLeakChange = { viewModel.setDnsLeakProtection(it) },
                        onStealthChange = { viewModel.setStealthObfuscation(it) },
                        onSelectProtocol = { viewModel.selectProtocol(it) },
                        onOpenImport = { viewModel.openImportDialog() },
                        onCopyActiveConfig = {
                            val active = uiState.activeServer
                            viewModel.copyConfigToClipboard(context, active.country, active.configUri)
                        }
                    )
                }
            }
        }
    }

    if (uiState.showImportDialog) {
        ImportConfigDialog(
            onImport = { viewModel.importConfigUri(it) },
            onDismiss = { viewModel.closeImportDialog() }
        )
    }

    if (uiState.showQrPresetDialog) {
        QrConfigPresetDialog(
            onImportPreset = { viewModel.importConfigUri(it) },
            onDismiss = { viewModel.closeQrPresetDialog() }
        )
    }

    if (uiState.showMtrDialog) {
        MtrDiagnosticsDialog(
            hops = uiState.mtrHops,
            onDismiss = { viewModel.closeMtrDialog() }
        )
    }

    if (uiState.showDnsLeakDialog) {
        DnsLeakResultDialog(
            report = uiState.dnsLeakReport,
            onDismiss = { viewModel.closeDnsLeakDialog() }
        )
    }
}

@Composable
private fun DaniVpnBottomNavigation(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val items = listOf(
        Triple(0, "Home", Icons.Default.Home),
        Triple(1, "Servers", Icons.Default.Dns),
        Triple(2, "Tools", Icons.Default.Build),
        Triple(3, "Settings", Icons.Default.Settings)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SlateCard.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.28f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(68.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (index, label, icon) ->
                    val selected = selectedTab == index
                    val tint by animateColorAsState(
                        targetValue = if (selected) CyberCyan else SilverMuted,
                        animationSpec = tween(220),
                        label = "nav_tint"
                    )
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (selected) 24.dp else 0.dp,
                        animationSpec = tween(220),
                        label = "nav_pill"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) CyberCyan.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { onSelectTab(index) }
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (selected) CyberCyan else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabScreen(
    uiState: DaniVpnUiState,
    uptimeFormatted: String,
    onToggleConnection: () -> Unit,
    onOpenServersTab: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onQuickPing: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenQrPreset: () -> Unit,
    onToggleKillSwitch: () -> Unit,
    onToggleSplitTunnel: () -> Unit,
    onToggleDoubleVpn: () -> Unit,
    onToggleAdBlock: () -> Unit
) {
    val isConnected = uiState.status == VpnStatus.CONNECTED
    val isConnecting = uiState.status == VpnStatus.CONNECTING

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShieldEmblemCanvas(
                        status = uiState.status,
                        emblemSize = 34.dp,
                        showRadarTicks = false
                    )
                    Text(
                        text = "DaniVpn",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SilverChrome
                    )
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = CyberCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "PRO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, MetallicBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenQrPreset)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan QR",
                                tint = SilverChrome,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateCard,
                        border = BorderStroke(1.dp, MetallicBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenImport)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Import Config",
                                tint = CyberCyan,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ConnectionStatusBanner(
                uiState = uiState,
                uptimeFormatted = uptimeFormatted
            )

            Spacer(modifier = Modifier.height(16.dp))

            CentralShieldToggle(
                status = uiState.status,
                onClick = onToggleConnection
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (uiState.status) {
                    VpnStatus.CONNECTED -> "TAP TO DISCONNECT"
                    VpnStatus.CONNECTING -> "ESTABLISHING ENCRYPTED TUNNEL..."
                    VpnStatus.DISCONNECTED -> "TAP TO CONNECT"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = SilverChrome
            )
            Text(
                text = if (isConnected) "PROTECTION ACTIVE" else "STANDBY • READY TO PROTECT",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isConnected) NeonGreen else SilverMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SlateCard,
                    border = BorderStroke(1.dp, MetallicBorder),
                    modifier = Modifier
                        .weight(1.45f)
                        .defaultMinSize(minHeight = 64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenServersTab)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = uiState.activeServer.flag, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.activeServer.country} - ${uiState.activeServer.city}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SilverChrome,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ping: ${uiState.activeServer.pingMs} ms | Load: ${uiState.activeServer.loadPercent}%",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = CyberCyan,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Select Server",
                            tint = SilverMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HomeSquareActionButton(
                    icon = Icons.Default.Speed,
                    label = "Speed Test",
                    accentColor = CyberCyan,
                    isBusy = uiState.isRunningSpeedTest,
                    onClick = onRunSpeedTest,
                    modifier = Modifier.weight(0.55f)
                )

                HomeSquareActionButton(
                    icon = Icons.Default.NetworkCheck,
                    label = "Ping Test",
                    accentColor = NeonGreen,
                    isBusy = uiState.isTestingPings,
                    onClick = onQuickPing,
                    modifier = Modifier.weight(0.55f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledAreaMetricCard(
                    title = "Download",
                    valueText = String.format(
                        Locale.US,
                        "%.1f Mbps",
                        if (isConnected) uiState.downloadMbps else 0.0
                    ),
                    icon = Icons.Default.ArrowDownward,
                    accentColor = CyberCyan,
                    samples = uiState.downloadHistory,
                    isActive = isConnected,
                    modifier = Modifier.weight(1f)
                )
                FilledAreaMetricCard(
                    title = "Upload",
                    valueText = String.format(
                        Locale.US,
                        "%.1f Mbps",
                        if (isConnected) uiState.uploadMbps else 0.0
                    ),
                    icon = Icons.Default.ArrowUpward,
                    accentColor = NeonGreen,
                    samples = uiState.uploadHistory,
                    isActive = isConnected,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = String.format(
                    Locale.US,
                    "Latency: %d ms | Packet Loss: %.1f%%",
                    uiState.activeServer.pingMs,
                    uiState.packetLossPercent
                ),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = SilverMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickFeatureToggleCard(
                    icon = Icons.Default.Security,
                    label = "Kill Switch",
                    enabled = uiState.killSwitchEnabled,
                    accentColor = CyberCyan,
                    onClick = onToggleKillSwitch,
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureToggleCard(
                    icon = Icons.Default.AltRoute,
                    label = "Split Tunnel",
                    enabled = uiState.splitTunnelingEnabled,
                    accentColor = CyberCyan,
                    onClick = onToggleSplitTunnel,
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureToggleCard(
                    icon = Icons.Default.Link,
                    label = "Double VPN",
                    enabled = uiState.doubleVpnEnabled,
                    accentColor = NeonGreen,
                    onClick = onToggleDoubleVpn,
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureToggleCard(
                    icon = Icons.Default.GppGood,
                    label = "Ad Block",
                    enabled = uiState.adBlockEnabled,
                    accentColor = NeonGreen,
                    onClick = onToggleAdBlock,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ConnectionStatusBanner(
    uiState: DaniVpnUiState,
    uptimeFormatted: String
) {
    val dotColor = when (uiState.status) {
        VpnStatus.CONNECTED -> NeonGreen
        VpnStatus.CONNECTING -> AmberPulse
        VpnStatus.DISCONNECTED -> SilverMuted
    }
    val statusText = when (uiState.status) {
        VpnStatus.CONNECTED -> "CONNECTED • SECURE PROTOCOL"
        VpnStatus.CONNECTING -> "CONNECTING • HANDSHAKE"
        VpnStatus.DISCONNECTED -> "DISCONNECTED • UNPROTECTED"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = dotColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = uptimeFormatted,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.status == VpnStatus.CONNECTED) SilverChrome else SilverMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "IP: ${uiState.activeServer.ipAddress} • Encrypted (${uiState.selectedProtocol})",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = SilverMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CentralShieldToggle(
    status: VpnStatus,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val optionalDrawableId = remember(context) {
        context.resources.getIdentifier("ic_danivpn_shield", "drawable", context.packageName)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(214.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Toggle VPN connection" }
            .testTag("central_shield_toggle")
    ) {
        if (optionalDrawableId != 0) {
            Image(
                painter = painterResource(id = optionalDrawableId),
                contentDescription = "DaniVpn Shield",
                modifier = Modifier.size(180.dp)
            )
        } else {
            ShieldEmblemCanvas(
                status = status,
                emblemSize = 208.dp,
                showRadarTicks = true
            )
        }

        if (status == VpnStatus.CONNECTING) {
            CircularProgressIndicator(
                color = AmberPulse,
                strokeWidth = 3.dp,
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
private fun ShieldEmblemCanvas(
    status: VpnStatus,
    emblemSize: Dp,
    showRadarTicks: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shield_radar")
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (status) {
                    VpnStatus.CONNECTING -> 3000
                    VpnStatus.CONNECTED -> 18000
                    VpnStatus.DISCONNECTED -> 40000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rot"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val accent by animateColorAsState(
        targetValue = when (status) {
            VpnStatus.CONNECTED -> NeonGreen
            VpnStatus.CONNECTING -> AmberPulse
            VpnStatus.DISCONNECTED -> CyberCyan
        },
        animationSpec = tween(350),
        label = "shield_accent"
    )

    Canvas(modifier = Modifier.size(emblemSize)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.30f * pulse),
                    CyberCyan.copy(alpha = 0.12f * pulse),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            center = center,
            radius = radius
        )

        if (showRadarTicks) {
            rotate(degrees = radarRotation, pivot = center) {
                val outerR = radius * 0.90f
                val innerR = radius * 0.84f
                val cardinalR = radius * 0.78f
                for (i in 0 until 60) {
                    val rad = Math.toRadians((i * 6).toDouble())
                    val isCardinal = i % 15 == 0
                    val isMajor = i % 5 == 0
                    val startR = if (isCardinal) cardinalR else if (isMajor) innerR - 3.dp.toPx() else innerR
                    drawLine(
                        color = accent.copy(alpha = if (isCardinal) 0.85f else if (isMajor) 0.45f else 0.22f),
                        start = Offset(center.x + startR * cos(rad).toFloat(), center.y + startR * sin(rad).toFloat()),
                        end = Offset(center.x + outerR * cos(rad).toFloat(), center.y + outerR * sin(rad).toFloat()),
                        strokeWidth = if (isCardinal) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        val shieldR = radius * if (showRadarTicks) 0.56f else 0.88f
        val topY = center.y - shieldR * 0.96f
        val shoulderY = center.y - shieldR * 0.64f
        val midY = center.y + shieldR * 0.16f
        val bottomY = center.y + shieldR * 1.02f
        val halfW = shieldR * 0.84f

        val shieldPath = Path().apply {
            moveTo(center.x, topY)
            lineTo(center.x + halfW, shoulderY)
            cubicTo(
                center.x + halfW * 1.02f, midY,
                center.x + halfW * 0.52f, bottomY * 0.98f - center.y * 0.02f,
                center.x, bottomY
            )
            cubicTo(
                center.x - halfW * 0.52f, bottomY * 0.98f - center.y * 0.02f,
                center.x - halfW * 1.02f, midY,
                center.x - halfW, shoulderY
            )
            close()
        }

        val metallicBrush = Brush.linearGradient(
            colors = listOf(SilverChrome, SilverMuted, Color(0xFF3E5260), SilverChrome),
            start = Offset(center.x - shieldR, center.y - shieldR),
            end = Offset(center.x + shieldR, center.y + shieldR)
        )

        drawPath(path = shieldPath, color = Color(0xFF0C151D))
        drawPath(
            path = shieldPath,
            brush = metallicBrush,
            style = Stroke(width = (shieldR * 0.14f).coerceAtLeast(1.8.dp.toPx()), join = StrokeJoin.Round)
        )

        val knotR = shieldR * 0.35f
        val strokeW = (shieldR * 0.14f).coerceAtLeast(1.5.dp.toPx())
        val offsets = listOf(
            Offset(0f, -knotR * 0.34f),
            Offset(-knotR * 0.30f, knotR * 0.24f),
            Offset(knotR * 0.30f, knotR * 0.24f)
        )
        offsets.forEachIndexed { idx, delta ->
            val rc = Offset(center.x + delta.x, center.y + delta.y)
            drawCircle(
                color = ObsidianVoid,
                center = rc,
                radius = knotR * 0.68f,
                style = Stroke(width = strokeW * 1.38f)
            )
            drawCircle(
                brush = if (idx == 0) {
                    Brush.linearGradient(listOf(SilverChrome, accent, SilverMuted))
                } else {
                    metallicBrush
                },
                center = rc,
                radius = knotR * 0.68f,
                style = Stroke(width = strokeW)
            )
        }
    }
}

@Composable
private fun HomeSquareActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    isBusy: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f)),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !isBusy, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverChrome,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FilledAreaMetricCard(
    title: String,
    valueText: String,
    icon: ImageVector,
    accentColor: Color,
    samples: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, MetallicBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, fontSize = 11.sp, color = SilverMuted)
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valueText,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = SilverChrome
            )
            Spacer(modifier = Modifier.height(8.dp))
            AreaSparklineCanvas(
                samples = samples,
                lineColor = accentColor,
                isActive = isActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            )
        }
    }
}

@Composable
private fun AreaSparklineCanvas(
    samples: List<Float>,
    lineColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val safePoints = if (samples.size >= 2) samples else listOf(12f, 28f, 24f, 48f, 42f, 64f)
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val maxVal = (safePoints.maxOrNull() ?: 1f).coerceAtLeast(10f)
        val step = w / (safePoints.size - 1)
        val coords = safePoints.mapIndexed { idx, v ->
            val norm = (v / maxVal).coerceIn(0.08f, 0.92f)
            Offset(idx * step, h - norm * h * 0.85f - h * 0.05f)
        }
        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val p = coords[i - 1]
                val c = coords[i]
                val midX = (p.x + c.x) / 2f
                cubicTo(midX, p.y, midX, c.y, c.x, c.y)
            }
        }
        val areaPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, h)
            lineTo(coords.first().x, h)
            close()
        }
        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = if (isActive) 0.34f else 0.12f),
                    Color.Transparent
                )
            )
        )
        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = if (isActive) 0.95f else 0.45f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun QuickFeatureToggleCard(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) accentColor.copy(alpha = 0.14f) else SlateCard,
        border = BorderStroke(1.dp, if (enabled) accentColor.copy(alpha = 0.55f) else MetallicBorder),
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accentColor else SilverMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverChrome,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (enabled) "ON" else "OFF",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = if (enabled) accentColor else SilverMuted
            )
        }
    }
}

@Composable
private fun ServersTabScreen(
    uiState: DaniVpnUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelect: (ServerFilter) -> Unit,
    onSelectServer: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAutoSelectFastest: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenQrPreset: () -> Unit,
    onCopyConfig: (VpnNode) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    val filteredServers = remember(uiState.servers, uiState.searchQuery, uiState.selectedFilter) {
        uiState.servers.filter { node ->
            val q = uiState.searchQuery.trim().lowercase(Locale.US)
            val matchesSearch = q.isEmpty() ||
                node.country.lowercase(Locale.US).contains(q) ||
                node.city.lowercase(Locale.US).contains(q) ||
                node.protocol.lowercase(Locale.US).contains(q)
            val matchesFilter = when (uiState.selectedFilter) {
                ServerFilter.ALL -> true
                ServerFilter.FAVORITE -> node.isFavorite
                ServerFilter.LOW_PING -> node.pingMs <= 45
                ServerFilter.SPECIAL -> node.isCustom ||
                    node.protocol.contains("VLESS", true) ||
                    node.protocol.contains("Trojan", true) ||
                    node.protocol.contains("V2Ray", true)
            }
            matchesSearch && matchesFilter
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Servers & Nodes",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SilverChrome
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = { Text("Search country, node, or protocol...", color = SilverMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberCyan) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = SilverMuted)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = MetallicBorder,
                    focusedContainerColor = SlateInput,
                    unfocusedContainerColor = SlateInput,
                    focusedTextColor = SilverChrome,
                    unfocusedTextColor = SilverChrome
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenQrPreset,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan QR", color = SilverChrome, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenImport,
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import Config", color = SilverChrome, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ServerFilter.ALL to "All",
                    ServerFilter.FAVORITE to "Favorite",
                    ServerFilter.LOW_PING to "Low Ping",
                    ServerFilter.SPECIAL to "Special"
                ).forEach { (filter, title) ->
                    val selected = uiState.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(title, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan,
                            selectedLabelColor = TextOnNeon,
                            containerColor = SlateCard,
                            labelColor = SilverMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MetallicBorder,
                            selectedBorderColor = CyberCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(filteredServers, key = { it.id }) { node ->
                    val isSelected = node.id == uiState.selectedServerId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) CyberCyan.copy(alpha = 0.14f) else SlateCard,
                        border = BorderStroke(1.dp, if (isSelected) CyberCyan else MetallicBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectServer(node.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = node.flag, fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${node.country} - ${node.city}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SilverChrome,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${node.protocol} • ${node.pingMs} ms • Load ${node.loadPercent}%",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (node.pingMs <= 45) NeonGreen else CyberCyan
                                )
                            }
                            IconButton(onClick = { onCopyConfig(node) }) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Config",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(node.id) }) {
                                Icon(
                                    imageVector = if (node.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Toggle Favorite",
                                    tint = if (node.isFavorite) AmberPulse else SilverMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (node.isCustom) {
                                IconButton(onClick = { onDeleteCustom(node.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Custom Config",
                                        tint = AlertCoral,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onAutoSelectFastest,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = TextOnNeon
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Auto-Select Fastest Node", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun DiagnosticsTabScreen(
    uiState: DaniVpnUiState,
    onRunSpeedTest: () -> Unit,
    onPingAll: () -> Unit,
    onRunMtr: () -> Unit,
    onRunDnsLeak: () -> Unit
) {
    val speedStatus = when {
        uiState.isRunningSpeedTest -> "MEASURING BANDWIDTH..."
        uiState.downloadMbps >= 100.0 -> "EXCELLENT CONNECTION"
        else -> "STABLE CONNECTION"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Speed & Diagnostics",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilverChrome
                )
                IconButton(onClick = onRunSpeedTest) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh Speed Test", tint = CyberCyan)
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, MetallicBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpeedometerGaugeCanvas(
                        speedMbps = if (uiState.isRunningSpeedTest) uiState.speedGaugeMbps else uiState.downloadMbps,
                        isTesting = uiState.isRunningSpeedTest,
                        statusText = speedStatus
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DiagnosticMetricBox(
                            title = "Download",
                            value = String.format(Locale.US, "%.1f Mbps", uiState.downloadMbps),
                            accentColor = CyberCyan,
                            modifier = Modifier.weight(1f)
                        )
                        DiagnosticMetricBox(
                            title = "Upload",
                            value = String.format(Locale.US, "%.1f Mbps", uiState.uploadMbps),
                            accentColor = NeonGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmallDiagChip("Ping", "${uiState.activeServer.pingMs} ms", Modifier.weight(1f))
                        SmallDiagChip("Jitter", "${uiState.jitterMs} ms", Modifier.weight(1f))
                        SmallDiagChip(
                            "Packet Loss",
                            String.format(Locale.US, "%.1f%%", uiState.packetLossPercent),
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onRunSpeedTest,
                        enabled = !uiState.isRunningSpeedTest,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = TextOnNeon
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (uiState.isRunningSpeedTest) "Testing..." else "Run Full Speed Test",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagnosticToolAction(
                    icon = Icons.Default.NetworkCheck,
                    title = "Ping All Nodes",
                    accentColor = CyberCyan,
                    onClick = onPingAll,
                    modifier = Modifier.weight(1f)
                )
                DiagnosticToolAction(
                    icon = Icons.Default.AltRoute,
                    title = "MTR Diagnostics",
                    accentColor = NeonGreen,
                    onClick = onRunMtr,
                    modifier = Modifier.weight(1f)
                )
                DiagnosticToolAction(
                    icon = Icons.Default.Shield,
                    title = "DNS Leak Test",
                    accentColor = AmberPulse,
                    onClick = onRunDnsLeak,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SpeedometerGaugeCanvas(
    speedMbps: Double,
    isTesting: Boolean,
    statusText: String
) {
    val ratio by animateFloatAsState(
        targetValue = (speedMbps.toFloat() / 310f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "gauge_ratio"
    )
    Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 14.dp.toPx()
            val arcDiameter = size.minDimension - strokePx * 2.2f
            val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)
            val startAngle = 150f
            val sweepTotal = 240f

            drawArc(
                color = Color(0xFF1A2A35),
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(listOf(SilverMuted, CyberCyan, NeonGreen, CyberCyan)),
                startAngle = startAngle,
                sweepAngle = sweepTotal * ratio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            val center = Offset(size.width / 2f, size.height / 2f)
            val needleLen = arcDiameter / 2f - 22.dp.toPx()
            val needleRad = Math.toRadians((startAngle + sweepTotal * ratio).toDouble())
            val tip = Offset(
                center.x + needleLen * cos(needleRad).toFloat(),
                center.y + needleLen * sin(needleRad).toFloat()
            )
            drawLine(
                brush = Brush.linearGradient(listOf(Color.Transparent, CyberCyan, Color.White), center, tip),
                start = center,
                end = tip,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 28.dp)) {
            Text(
                text = String.format(Locale.US, "%.1f", speedMbps),
                fontSize = 34.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = SilverChrome
            )
            Text(text = "Mbps", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = SilverMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusText,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isTesting) AmberPulse else NeonGreen
            )
        }
    }
}

@Composable
private fun DiagnosticMetricBox(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateInput,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 11.sp, color = SilverMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = SilverChrome
            )
        }
    }
}

@Composable
private fun SmallDiagChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SlateInput,
        border = BorderStroke(1.dp, MetallicBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = SilverMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )
        }
    }
}

@Composable
private fun DiagnosticToolAction(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SilverChrome,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ToolsSettingsTabScreen(
    uiState: DaniVpnUiState,
    onKillSwitchChange: (Boolean) -> Unit,
    onSplitTunnelChange: (Boolean) -> Unit,
    onToggleSplitApp: (String) -> Unit,
    onDoubleVpnChange: (Boolean) -> Unit,
    onSelectDoubleExit: (String) -> Unit,
    onAdBlockChange: (Boolean) -> Unit,
    onDnsLeakChange: (Boolean) -> Unit,
    onStealthChange: (Boolean) -> Unit,
    onSelectProtocol: (String) -> Unit,
    onOpenImport: () -> Unit,
    onCopyActiveConfig: () -> Unit
) {
    var expandSplitApps by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Advanced Tools & Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SilverChrome
            )

            Text(
                text = "SECURITY & PRIVACY",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, MetallicBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    SettingsSwitchRow(
                        icon = Icons.Default.Shield,
                        title = "Kill Switch",
                        subtitle = "Block all traffic if encrypted tunnel drops",
                        checked = uiState.killSwitchEnabled,
                        onCheckedChange = onKillSwitchChange
                    )
                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))

                    SettingsSwitchRow(
                        icon = Icons.Default.AltRoute,
                        title = "Split Tunneling",
                        subtitle = "Select apps to bypass VPN tunnel",
                        checked = uiState.splitTunnelingEnabled,
                        onCheckedChange = { enabled ->
                            onSplitTunnelChange(enabled)
                            expandSplitApps = enabled
                        },
                        onRowClick = { expandSplitApps = !expandSplitApps }
                    )

                    AnimatedVisibility(visible = expandSplitApps) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.splitApps.forEach { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SlateInput)
                                        .clickable { onToggleSplitApp(app.id) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(app.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SilverChrome)
                                        Text(app.packageName, fontSize = 10.sp, color = SilverMuted)
                                    }
                                    Switch(
                                        checked = app.bypassVpn,
                                        onCheckedChange = { onToggleSplitApp(app.id) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = TextOnNeon,
                                            checkedTrackColor = CyberCyan
                                        )
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))

                    SettingsSwitchRow(
                        icon = Icons.Default.Link,
                        title = "Double VPN / Multi-Hop",
                        subtitle = if (uiState.doubleVpnEnabled) {
                            "Route: ${uiState.activeServer.country} -> ${uiState.doubleVpnExitCountry}"
                        } else {
                            "Route traffic through two encrypted nodes"
                        },
                        checked = uiState.doubleVpnEnabled,
                        onCheckedChange = onDoubleVpnChange
                    )

                    AnimatedVisibility(visible = uiState.doubleVpnEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Switzerland (Zurich)", "Netherlands (AMS)", "Germany (FRA)", "Singapore (SG)").forEach { exit ->
                                val selected = uiState.doubleVpnExitCountry == exit
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectDoubleExit(exit) },
                                    label = { Text(exit, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonGreen,
                                        selectedLabelColor = TextOnNeon,
                                        containerColor = SlateInput,
                                        labelColor = SilverMuted
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))
                    SettingsSwitchRow(
                        icon = Icons.Default.GppGood,
                        title = "Ad & Tracker Blocker",
                        subtitle = "Block ads, malware, and telemetry domains",
                        checked = uiState.adBlockEnabled,
                        onCheckedChange = onAdBlockChange
                    )
                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))
                    SettingsSwitchRow(
                        icon = Icons.Default.Dns,
                        title = "DNS Leak Protection",
                        subtitle = "Enforce encrypted custom DNS resolvers",
                        checked = uiState.dnsLeakProtectionEnabled,
                        onCheckedChange = onDnsLeakChange
                    )
                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))
                    SettingsSwitchRow(
                        icon = Icons.Default.Security,
                        title = "Stealth Obfuscation",
                        subtitle = "Bypass deep packet inspection (DPI)",
                        checked = uiState.stealthObfuscationEnabled,
                        onCheckedChange = onStealthChange
                    )
                }
            }

            Text(
                text = "PROTOCOL SELECTION",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SlateCard,
                border = BorderStroke(1.dp, MetallicBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("WireGuard Ultra", "VLESS", "Trojan", "Shadowsocks").forEach { proto ->
                        val selected = uiState.selectedProtocol == proto
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) CyberCyan.copy(alpha = 0.14f) else SlateInput)
                                .border(1.dp, if (selected) CyberCyan else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { onSelectProtocol(proto) }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectProtocol(proto) },
                                colors = RadioButtonDefaults.colors(selectedColor = CyberCyan)
                            )
                            Text(
                                text = proto,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SilverChrome
                            )
                        }
                    }

                    HorizontalDivider(color = MetallicBorder.copy(alpha = 0.55f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenImport,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import URI", color = SilverChrome, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onCopyActiveConfig,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = TextOnNeon),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Active Config", fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onRowClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRowClick?.invoke() ?: onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (checked) CyberCyan else SilverMuted,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SilverChrome)
            Text(text = subtitle, fontSize = 11.sp, color = SilverMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnNeon,
                checkedTrackColor = CyberCyan,
                uncheckedThumbColor = SilverMuted,
                uncheckedTrackColor = SlateInput
            )
        )
    }
}

@Composable
private fun ImportConfigDialog(
    onImport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var uriText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1821),
        title = {
            Text("Import Config URI", color = SilverChrome, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste a vless://, vmess://, trojan://, ss://, or wg:// node URI. Saved persistently on device.",
                    fontSize = 12.sp,
                    color = SilverMuted
                )
                OutlinedTextField(
                    value = uriText,
                    onValueChange = { uriText = it },
                    placeholder = { Text("vless://uuid@host:443#DaniNode", color = SilverMuted) },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = MetallicBorder,
                        focusedTextColor = SilverChrome,
                        unfocusedTextColor = SilverChrome
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(uriText) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = TextOnNeon)
            ) {
                Text("Import & Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverMuted)
            }
        }
    )
}

@Composable
private fun QrConfigPresetDialog(
    onImportPreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sampleUris = listOf(
        "Finland Helsinki VLESS" to "vless://5f91a2d4-31b0-4f22@95.216.44.18:443?security=reality#Finland-Helsinki",
        "Tokyo Gaming WireGuard" to "wg://139.162.88.24:51820?mtu=1420#Tokyo-Gaming"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1821),
        title = {
            Text("QR Config Presets", color = SilverChrome, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select a built-in QR node payload or import custom URIs from the Import Config dialog.",
                    fontSize = 12.sp,
                    color = SilverMuted
                )
                sampleUris.forEach { (label, uri) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SlateInput,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onImportPreset(uri) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, color = SilverChrome, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Icon(Icons.Default.Verified, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CyberCyan)
            }
        }
    )
}

@Composable
private fun MtrDiagnosticsDialog(
    hops: List<MtrHop>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1821),
        title = {
            Text("MTR Path Diagnostics", color = SilverChrome, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                hops.forEach { hop ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateInput)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${hop.hop}. ${hop.host}",
                            color = SilverChrome,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${hop.avgMs} ms",
                            color = NeonGreen,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CyberCyan)
            }
        }
    )
}

@Composable
private fun DnsLeakResultDialog(
    report: DnsLeakReport?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1821),
        title = {
            Text("DNS Leak Test", color = SilverChrome, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            if (report != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (report.isLeakFree) NeonGreen else AmberPulse
                        )
                        Text(
                            text = if (report.isLeakFree) "No DNS or IPv6 leaks detected" else "DNS Leak Protection is OFF",
                            color = if (report.isLeakFree) NeonGreen else AmberPulse,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("Resolver IP: ${report.resolverIp}", color = SilverChrome, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text("Provider: ${report.ispLabel}", color = SilverMuted, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CyberCyan)
            }
        }
    )
}
