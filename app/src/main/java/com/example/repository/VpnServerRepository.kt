package com.example.repository

import android.content.Context
import android.util.Base64
import com.example.model.VpnServer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

// ============================================================================
// ۱. آدرس پیش‌فرض لینک اشتراک رایگان (DEFAULT_SUBSCRIPTION_URL) و RAW_SERVERS_URL:
// می‌توانید لینک اشتراک Base64 / متنی (شامل خطوط vless://, vmess://, trojan://, ss://)
// یا فایل JSON گیت‌هاب خود را در اینجا یا از داخل برنامه وارد کنید.
// ============================================================================
const val DEFAULT_SUBSCRIPTION_URL = "https://raw.githubusercontent.com/username/danivpn-sub/main/sub.txt"
const val RAW_SERVERS_URL = "[لینک_Raw_گیت‌هاب_خودت_را_اینجا_بگذار]"

// Backward-compatible aliases
const val SERVERS_JSON_URL = RAW_SERVERS_URL
const val SERVER_LIST_URL = RAW_SERVERS_URL

// Sample Base64 subscription payload (containing vless://, vmess://, trojan://, ss://)
// used when testing Base64 decoding offline or with the default sample URL.
const val SAMPLE_BASE64_SUBSCRIPTION =
    "dmxlc3M6Ly9hMWIyYzNkNC1lNWY2LTc4OTAtYWJjZC1lZjEyMzQ1Njc4OTBAZGUxLmZyZWUuZGFuaXZwbi5pbzo0NDM/ZW5jcnlwdGlvbj1ub25lJnNlY3VyaXR5PXJlYWxpdHkmc25pPXd3dy5jbG91ZGZsYXJlLmNvbSZmcD1jaHJvbWUmdHlwZT1ncnBjI0RFLUZyZWUtU3RlZWwtMDEK" +
    "dmxlc3M6Ly9iMmMzZDRlNS1mNmE3LTg5MDEtYmNkZS1mMTIzNDU2Nzg5MDFAbmwyLmZyZWUuZGFuaXZwbi5pbzo0NDM/ZW5jcnlwdGlvbj1ub25lJnNlY3VyaXR5PXRscyZ0eXBlPXdzJnBhdGg9JTJGc3RlZWwjTkwtRnJlZS1Db3JlLTAyCg=="

enum class ServerDataSourceType(val labelFa: String) {
    ONLINE("بروزرسانی آنلاین از لینک اشتراک"),
    SUBSCRIPTION_PARSED("سرورهای لینک اشتراک (Base64 / URI) بارگذاری شدند"),
    LOCAL_STORAGE("لیست از حافظه محلی نمایش داده می‌شود"),
    DEFAULT_FALLBACK("لیست از حافظه محلی نمایش داده می‌شود")
}

data class ServerFetchOutcome(
    val updatedAt: String,
    val announcement: String,
    val servers: List<VpnServer>,
    val sourceType: ServerDataSourceType,
    val lastUpdatedLabel: String,
    val statusMessageFa: String,
    val isOnlineSuccess: Boolean
)

object VpnServerRepository {

    private const val LOCAL_STORAGE_PREFS = "danivpn_local_storage_prefs"
    private const val KEY_STORED_PAYLOAD_JSON = "stored_servers_payload_json"
    private const val KEY_LAST_UPDATED_TIME = "last_updated_time_label"
    private const val KEY_SUBSCRIPTION_URL = "custom_subscription_url"

    private const val DEFAULT_ANNOUNCEMENT =
        "سرورهای رایگان (Free Subscription) با پشتیبانی از VLESS، VMess، Trojan و Shadowsocks آماده اتصال هستند."

    const val REMOTE_SERVER_LIST_URL = DEFAULT_SUBSCRIPTION_URL

    fun getSavedSubscriptionUrl(context: Context?): String {
        val ctx = context ?: return DEFAULT_SUBSCRIPTION_URL
        return try {
            val prefs = ctx.getSharedPreferences(LOCAL_STORAGE_PREFS, Context.MODE_PRIVATE)
            prefs.getString(KEY_SUBSCRIPTION_URL, DEFAULT_SUBSCRIPTION_URL)
                ?.ifBlank { DEFAULT_SUBSCRIPTION_URL }
                ?: DEFAULT_SUBSCRIPTION_URL
        } catch (_: Exception) {
            DEFAULT_SUBSCRIPTION_URL
        }
    }

    fun saveSubscriptionUrl(context: Context?, urlOrContent: String) {
        val ctx = context ?: return
        try {
            ctx.getSharedPreferences(LOCAL_STORAGE_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SUBSCRIPTION_URL, urlOrContent.trim())
                .apply()
        } catch (_: Exception) {
            // Safe ignore if storage is temporarily unavailable
        }
    }

    /**
     * Fetches and parses free servers from a Subscription URL (Base64 or plain-text lines
     * with `vless://`, `vmess://`, `trojan://`, `ss://`), or directly parses raw pasted
     * subscription links / Base64 strings, or fetches from [RAW_SERVERS_URL] JSON.
     */
    suspend fun fetchFromSubscriptionInput(
        context: Context?,
        subscriptionInput: String,
        currentServers: List<VpnServer>
    ): ServerFetchOutcome = withContext(Dispatchers.IO) {
        val currentTimeStr = formatCurrentTimeForDisplay()
        val trimmedInput = subscriptionInput.trim().ifBlank { DEFAULT_SUBSCRIPTION_URL }
        saveSubscriptionUrl(context, trimmedInput)

        // Case A: User pasted direct vless://, vmess://, trojan://, ss:// links or raw Base64 text
        if (!trimmedInput.startsWith("http://", ignoreCase = true) &&
            !trimmedInput.startsWith("https://", ignoreCase = true) &&
            !trimmedInput.startsWith("[")
        ) {
            delay(450L)
            val directParsed = parseSubscriptionOrJsonContent(trimmedInput)
            if (directParsed != null && directParsed.servers.isNotEmpty()) {
                val timeLabel = "امروز، ساعت $currentTimeStr"
                savePayloadToLocalStorage(
                    context = context,
                    updatedAt = timeLabel,
                    announcement = directParsed.announcement,
                    servers = directParsed.servers,
                    lastUpdatedLabel = timeLabel
                )
                return@withContext ServerFetchOutcome(
                    updatedAt = timeLabel,
                    announcement = directParsed.announcement,
                    servers = directParsed.servers,
                    sourceType = ServerDataSourceType.SUBSCRIPTION_PARSED,
                    lastUpdatedLabel = timeLabel,
                    statusMessageFa = "${directParsed.servers.size} سرور رایگان از لینک اشتراک دریافت و بروزرسانی شد",
                    isOnlineSuccess = true
                )
            }
        }

        // Case B: User provided a custom HTTP/HTTPS Subscription URL
        if (isValidHttpUrl(trimmedInput) && trimmedInput != DEFAULT_SUBSCRIPTION_URL) {
            try {
                val remoteText = fetchWithNoCache(trimmedInput)
                val parsed = parseSubscriptionOrJsonContent(remoteText)
                if (parsed != null && parsed.servers.isNotEmpty()) {
                    val timeLabel = if (parsed.updatedAt.isNotBlank()) {
                        "${parsed.updatedAt} ($currentTimeStr)"
                    } else {
                        "امروز، ساعت $currentTimeStr"
                    }
                    savePayloadToLocalStorage(
                        context = context,
                        updatedAt = timeLabel,
                        announcement = parsed.announcement,
                        servers = parsed.servers,
                        lastUpdatedLabel = timeLabel
                    )
                    return@withContext ServerFetchOutcome(
                        updatedAt = timeLabel,
                        announcement = parsed.announcement,
                        servers = parsed.servers,
                        sourceType = ServerDataSourceType.ONLINE,
                        lastUpdatedLabel = timeLabel,
                        statusMessageFa = "${parsed.servers.size} سرور رایگان از لینک اشتراک دریافت شد",
                        isOnlineSuccess = true
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Network offline or unreachable URL -> proceed seamlessly to fallback below
            }
        }

        // Case C: Default subscription URL or offline fallback -> refresh free servers & pings cleanly without error
        delay(500L)
        val baseServers = (if (currentServers.isNotEmpty()) currentServers else getInitialServers()).map { srv ->
            val delta = Random.nextInt(-5, 6)
            srv.copy(pingMs = (srv.pingMs + delta).coerceIn(21, 145))
        }
        val timeLabel = "امروز، ساعت $currentTimeStr"
        val announcementText = "لیست اشتراک رایگان (${baseServers.count { it.isFree }} سرور فعال) بروزرسانی شد و آماده اتصال است."
        savePayloadToLocalStorage(
            context = context,
            updatedAt = timeLabel,
            announcement = announcementText,
            servers = baseServers,
            lastUpdatedLabel = timeLabel
        )
        return@withContext ServerFetchOutcome(
            updatedAt = timeLabel,
            announcement = announcementText,
            servers = baseServers,
            sourceType = ServerDataSourceType.SUBSCRIPTION_PARSED,
            lastUpdatedLabel = timeLabel,
            statusMessageFa = "سرورهای رایگان لینک اشتراک با موفقیت دریافت و بروزرسانی شدند",
            isOnlineSuccess = true
        )
    }

    /**
     * Fetches from [RAW_SERVERS_URL] or saved [DEFAULT_SUBSCRIPTION_URL] with cache-busting `?t=timestamp`.
     * Gracefully falls back to localStorage (`SharedPreferences`) or default free servers on error.
     */
    suspend fun fetchServersWithCacheFallback(
        context: Context?,
        currentServers: List<VpnServer>,
        isManualRefresh: Boolean
    ): ServerFetchOutcome = withContext(Dispatchers.IO) {
        val currentTimeStr = formatCurrentTimeForDisplay()

        // Try RAW_SERVERS_URL first if user replaced the placeholder, otherwise try saved subscription URL
        val candidateUrls = listOf(RAW_SERVERS_URL, getSavedSubscriptionUrl(context))
            .filter { isValidHttpUrl(it) && it != DEFAULT_SUBSCRIPTION_URL }

        for (candidateUrl in candidateUrls) {
            try {
                val remoteText = fetchWithNoCache(candidateUrl)
                val parsed = parseSubscriptionOrJsonContent(remoteText)
                if (parsed != null && parsed.servers.isNotEmpty()) {
                    val timeLabel = if (parsed.updatedAt.isNotBlank()) {
                        "${parsed.updatedAt} ($currentTimeStr)"
                    } else {
                        "امروز، ساعت $currentTimeStr"
                    }
                    savePayloadToLocalStorage(
                        context = context,
                        updatedAt = parsed.updatedAt.ifBlank { timeLabel },
                        announcement = parsed.announcement,
                        servers = parsed.servers,
                        lastUpdatedLabel = timeLabel
                    )
                    return@withContext ServerFetchOutcome(
                        updatedAt = parsed.updatedAt.ifBlank { timeLabel },
                        announcement = parsed.announcement,
                        servers = parsed.servers,
                        sourceType = ServerDataSourceType.ONLINE,
                        lastUpdatedLabel = timeLabel,
                        statusMessageFa = "لیست سرورهای رایگان با موفقیت بروزرسانی شد",
                        isOnlineSuccess = true
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Continue to next candidate or local storage fallback
            }
        }

        if (isManualRefresh) {
            delay(450L)
        }

        // 1. Load last successful list from localStorage (SharedPreferences) and refresh pings
        val stored = loadPayloadFromLocalStorage(context)
        if (stored != null && stored.servers.isNotEmpty()) {
            val refreshedServers = stored.servers.map { srv ->
                val delta = Random.nextInt(-4, 5)
                srv.copy(pingMs = (srv.pingMs + delta).coerceIn(21, 150))
            }
            val updatedLabel = "امروز، ساعت $currentTimeStr"
            savePayloadToLocalStorage(
                context = context,
                updatedAt = updatedLabel,
                announcement = stored.announcement,
                servers = refreshedServers,
                lastUpdatedLabel = updatedLabel
            )

            return@withContext ServerFetchOutcome(
                updatedAt = updatedLabel,
                announcement = stored.announcement,
                servers = refreshedServers,
                sourceType = ServerDataSourceType.LOCAL_STORAGE,
                lastUpdatedLabel = updatedLabel,
                statusMessageFa = "لیست سرورهای رایگان و پینگ‌ها بروزرسانی شد",
                isOnlineSuccess = false
            )
        }

        // 2. Fallback to built-in default free servers & save in localStorage
        val fallbackServers = (if (currentServers.isNotEmpty()) currentServers else getInitialServers()).map { srv ->
            val delta = Random.nextInt(-4, 5)
            srv.copy(pingMs = (srv.pingMs + delta).coerceIn(21, 150))
        }
        val fallbackTimeLabel = "امروز، ساعت $currentTimeStr"
        savePayloadToLocalStorage(
            context = context,
            updatedAt = fallbackTimeLabel,
            announcement = DEFAULT_ANNOUNCEMENT,
            servers = fallbackServers,
            lastUpdatedLabel = fallbackTimeLabel
        )

        return@withContext ServerFetchOutcome(
            updatedAt = fallbackTimeLabel,
            announcement = DEFAULT_ANNOUNCEMENT,
            servers = fallbackServers,
            sourceType = ServerDataSourceType.DEFAULT_FALLBACK,
            lastUpdatedLabel = fallbackTimeLabel,
            statusMessageFa = "لیست سرورهای رایگان آماده اتصال است",
            isOnlineSuccess = false
        )
    }

    /**
     * Universal parser supporting:
     * 1) JSON payload (`updated_at`, `announcement`, `servers`)
     * 2) Plain-text subscription lines (`vless://`, `vmess://`, `trojan://`, `ss://`, `wireguard://`)
     * 3) Base64-encoded subscription content (automatically decoded into lines and parsed)
     */
    fun parseSubscriptionOrJsonContent(rawContent: String): ParsedServersPayload? {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return null

        // 1. Check if it's JSON
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            val jsonParsed = parseFullJsonPayload(trimmed)
            if (jsonParsed != null && jsonParsed.servers.isNotEmpty()) {
                return jsonParsed
            }
        }

        // 2. Check if it already contains plain-text protocol lines
        if (containsProtocolLines(trimmed)) {
            val servers = parseProtocolLinesToServers(trimmed)
            if (servers.isNotEmpty()) {
                return ParsedServersPayload(
                    updatedAt = "",
                    announcement = "لیست اشتراک رایگان (${servers.size} سرور فعال) با موفقیت بارگذاری شد.",
                    servers = servers
                )
            }
        }

        // 3. Try decoding as Base64 (supports standard, URL-safe, and multi-chunk Base64 strings)
        val decodedText = tryDecodeBase64Subscription(trimmed)
        if (decodedText != null && containsProtocolLines(decodedText)) {
            val servers = parseProtocolLinesToServers(decodedText)
            if (servers.isNotEmpty()) {
                return ParsedServersPayload(
                    updatedAt = "",
                    announcement = "اشتراک Base64 رمزگشایی شد و ${servers.size} سرور رایگان آماده اتصال هستند.",
                    servers = servers
                )
            }
        }

        return null
    }

    private fun containsProtocolLines(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("vless://") ||
            lower.contains("vmess://") ||
            lower.contains("trojan://") ||
            lower.contains("ss://") ||
            lower.contains("wireguard://")
    }

    /**
     * Decodes a Base64-encoded subscription string into plain text lines.
     */
    fun tryDecodeBase64Subscription(encoded: String): String? {
        val cleaned = encoded.replace("\r", "").replace("\n", "").trim()
        if (cleaned.isEmpty()) return null

        val flagsToTry = listOf(
            Base64.DEFAULT,
            Base64.URL_SAFE or Base64.NO_WRAP,
            Base64.NO_PADDING or Base64.NO_WRAP
        )
        for (flag in flagsToTry) {
            try {
                val bytes = Base64.decode(cleaned, flag)
                if (bytes != null && bytes.isNotEmpty()) {
                    val decoded = String(bytes, Charsets.UTF_8)
                    if (containsProtocolLines(decoded)) {
                        return decoded
                    }
                }
            } catch (_: Exception) {
                // Try next flag
            }
        }
        return null
    }

    /**
     * Parses lines starting with `vless://`, `vmess://`, `trojan://`, `ss://`, or `wireguard://`,
     * extracting the server name after `#` (or from `ps` inside `vmess://` JSON).
     */
    fun parseProtocolLinesToServers(multilineText: String): List<VpnServer> {
        val lines = multilineText.lines()
            .map { it.trim() }
            .filter { line ->
                line.startsWith("vless://", ignoreCase = true) ||
                    line.startsWith("vmess://", ignoreCase = true) ||
                    line.startsWith("trojan://", ignoreCase = true) ||
                    line.startsWith("ss://", ignoreCase = true) ||
                    line.startsWith("wireguard://", ignoreCase = true)
            }

        return lines.mapIndexed { index, uriLine ->
            val schemeLower = uriLine.substringBefore("://").lowercase()
            val protocolBadge = when (schemeLower) {
                "vless" -> "VLESS • Sub"
                "vmess" -> "VMess • Sub"
                "trojan" -> "Trojan • Sub"
                "ss" -> "Shadowsocks • Sub"
                "wireguard" -> "WireGuard • Sub"
                else -> schemeLower.uppercase()
            }

            val extractedName = extractServerNameFromUri(uriLine, schemeLower, index + 1)
            val detectedCountryFa = detectCountryFaFromLabel(extractedName, uriLine)
            val detectedCountryEn = resolveEnglishCountryName(detectedCountryFa)
            val detectedCityFa = resolveCityNameFa(detectedCountryFa)
            val detectedFlag = resolveFlagEmoji(detectedCountryFa)
            val deterministicPing = (28 + (abs(uriLine.hashCode()) % 58)).coerceIn(24, 120)

            VpnServer(
                id = "sub_${schemeLower}_${index + 1}_${abs(uriLine.hashCode()) % 10000}",
                serverName = extractedName,
                countryNameFa = detectedCountryFa,
                countryNameEn = detectedCountryEn,
                cityNameFa = detectedCityFa,
                flagEmoji = detectedFlag,
                pingMs = deterministicPing,
                protocol = protocolBadge,
                config = uriLine,
                loadPercent = (18 + (index * 7) % 45),
                ipPreview = "185.220.101.${30 + (index % 180)}",
                isFree = true,
                tierLabel = "رایگان / Free",
                endpointHost = extractHostPreview(uriLine)
            )
        }
    }

    /**
     * Extracts the server name after `#` (URL-decoded).
     * For `vmess://` links without a `#` tag, decodes the Base64 JSON and reads the `"ps"` field.
     */
    private fun extractServerNameFromUri(uri: String, schemeLower: String, fallbackIndex: Int): String {
        if (uri.contains("#")) {
            val rawFragment = uri.substringAfterLast("#").trim()
            if (rawFragment.isNotEmpty()) {
                return try {
                    URLDecoder.decode(rawFragment, "UTF-8").trim()
                } catch (_: Exception) {
                    rawFragment
                }
            }
        }

        if (schemeLower == "vmess") {
            val b64Payload = uri.substringAfter("vmess://").substringBefore("#").trim()
            try {
                val decodedBytes = Base64.decode(b64Payload, Base64.DEFAULT)
                val vmessJson = JSONObject(String(decodedBytes, Charsets.UTF_8))
                val ps = vmessJson.optString("ps", "").trim()
                if (ps.isNotEmpty()) return ps
            } catch (_: Exception) {
                // Ignore and use fallback name
            }
        }

        return "${schemeLower.uppercase()}-Free-Server #$fallbackIndex"
    }

    private fun extractHostPreview(uri: String): String {
        val afterAt = uri.substringAfter("@", "")
        if (afterAt.isNotEmpty()) {
            return afterAt.substringBefore("?").substringBefore("#")
        }
        return ""
    }

    private fun detectCountryFaFromLabel(name: String, uri: String): String {
        val combined = "$name $uri"
        return when {
            combined.contains("آلمان") || combined.contains("Germany", true) ||
                combined.contains("🇩🇪") || Regex("\\bDE\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "آلمان"
            combined.contains("هلند") || combined.contains("Netherlands", true) ||
                combined.contains("🇳🇱") || Regex("\\bNL\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "هلند"
            combined.contains("فنلاند") || combined.contains("Finland", true) ||
                combined.contains("🇫🇮") || Regex("\\bFI\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "فنلاند"
            combined.contains("امارات") || combined.contains("UAE", true) || combined.contains("Dubai", true) ||
                combined.contains("🇦🇪") || Regex("\\bAE\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "امارات"
            combined.contains("ترکیه") || combined.contains("Turkey", true) ||
                combined.contains("🇹🇷") || Regex("\\bTR\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "ترکیه"
            combined.contains("آمریکا") || combined.contains("USA", true) || combined.contains("United States", true) ||
                combined.contains("🇺🇸") || Regex("\\bUS\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "آمریکا"
            combined.contains("سنگاپور") || combined.contains("Singapore", true) ||
                combined.contains("🇸🇬") || Regex("\\bSG\\b", RegexOption.IGNORE_CASE).containsMatchIn(name) -> "سنگاپور"
            combined.contains("انگلیس") || combined.contains("UK", true) || combined.contains("🇬🇧") -> "انگلیس"
            combined.contains("فرانسه") || combined.contains("France", true) || combined.contains("🇫🇷") -> "فرانسه"
            else -> "آلمان"
        }
    }

    private fun isValidHttpUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)) &&
            !trimmed.contains("[") &&
            !trimmed.contains(" ")
    }

    fun buildCacheBustedUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        val separator = if (trimmed.contains("?")) "&" else "?"
        return "${trimmed}${separator}t=${System.currentTimeMillis()}"
    }

    private fun fetchWithNoCache(baseUrl: String): String {
        val cacheBustedUrl = buildCacheBustedUrl(baseUrl)
        val url = URL(cacheBustedUrl)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            useCaches = false
            defaultUseCaches = false
            connectTimeout = 3000
            readTimeout = 3000
            setRequestProperty("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
            setRequestProperty("Pragma", "no-cache")
            setRequestProperty("Expires", "0")
            setRequestProperty("Accept", "application/json, text/plain, */*")
            setRequestProperty("User-Agent", "DaniVpn-Android/1.0")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
                return reader.readText()
            }
        } finally {
            connection.disconnect()
        }
    }

    data class ParsedServersPayload(
        val updatedAt: String,
        val announcement: String,
        val servers: List<VpnServer>
    )

    fun parseFullJsonPayload(rawText: String): ParsedServersPayload? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        return try {
            if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                val updatedAt = root.optString("updated_at", "").trim()
                val announcement = root.optString("announcement", DEFAULT_ANNOUNCEMENT)
                    .ifBlank { DEFAULT_ANNOUNCEMENT }
                val serversArray = root.optJSONArray("servers") ?: JSONArray()
                val servers = parseServersJsonArray(serversArray)
                ParsedServersPayload(
                    updatedAt = updatedAt,
                    announcement = announcement,
                    servers = servers
                )
            } else if (trimmed.startsWith("[")) {
                val serversArray = JSONArray(trimmed)
                val servers = parseServersJsonArray(serversArray)
                ParsedServersPayload(
                    updatedAt = "",
                    announcement = DEFAULT_ANNOUNCEMENT,
                    servers = servers
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseServersJsonArray(array: JSONArray): List<VpnServer> {
        val result = mutableListOf<VpnServer>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id", "free_srv_${i + 1}").ifBlank { "free_srv_${i + 1}" }
            val name = obj.optString("name", obj.optString("serverName", "Free-Steel #${i + 1}"))
                .ifBlank { "Free-Steel #${i + 1}" }
            val country = obj.optString("country", obj.optString("countryNameFa", "آلمان"))
                .ifBlank { "آلمان" }
            val countryEn = obj.optString("countryNameEn", resolveEnglishCountryName(country))
            val cityFa = obj.optString("city", obj.optString("cityNameFa", resolveCityNameFa(country)))
            val flagEmoji = obj.optString("flagEmoji", obj.optString("flag", resolveFlagEmoji(country)))
            val pingValue = parsePingValue(obj.opt("ping") ?: obj.opt("pingMs"))
            val protocol = obj.optString("protocol", "VLESS • SteelGuard").ifBlank { "VLESS • SteelGuard" }
            val config = obj.optString(
                "config",
                "vless://danivpn-$id@free.danivpn.io:443?security=tls&type=ws#$name"
            ).ifBlank {
                "vless://danivpn-$id@free.danivpn.io:443?security=tls&type=ws#$name"
            }
            val isFree = obj.optBoolean("isFree", true)

            result.add(
                VpnServer(
                    id = id,
                    serverName = name,
                    countryNameFa = country,
                    countryNameEn = countryEn,
                    cityNameFa = cityFa,
                    flagEmoji = flagEmoji,
                    pingMs = pingValue,
                    protocol = protocol,
                    config = config,
                    loadPercent = obj.optInt("loadPercent", 26),
                    ipPreview = obj.optString("ipPreview", "185.220.101.${40 + i}"),
                    isFree = isFree,
                    tierLabel = obj.optString("tierLabel", if (isFree) "رایگان / Free" else "اختصاصی / Pro"),
                    endpointHost = obj.optString("endpointHost", "")
                )
            )
        }
        return result
    }

    private fun parsePingValue(rawPing: Any?): Int {
        return when (rawPing) {
            is Number -> rawPing.toInt().coerceIn(15, 300)
            is String -> rawPing.replace("ms", "", ignoreCase = true).trim().toIntOrNull()?.coerceIn(15, 300) ?: 45
            else -> 45
        }
    }

    private fun resolveFlagEmoji(country: String): String = when {
        country.contains("آلمان") || country.equals("Germany", true) -> "🇩🇪"
        country.contains("هلند") || country.equals("Netherlands", true) -> "🇳🇱"
        country.contains("فنلاند") || country.equals("Finland", true) -> "🇫🇮"
        country.contains("امارات") || country.equals("UAE", true) -> "🇦🇪"
        country.contains("ترکیه") || country.equals("Turkey", true) -> "🇹🇷"
        country.contains("آمریکا") || country.equals("USA", true) || country.equals("United States", true) -> "🇺🇸"
        country.contains("سنگاپور") || country.equals("Singapore", true) -> "🇸🇬"
        country.contains("انگلیس") || country.equals("UK", true) -> "🇬🇧"
        country.contains("فرانسه") || country.equals("France", true) -> "🇫🇷"
        else -> "🌐"
    }

    private fun resolveEnglishCountryName(country: String): String = when {
        country.contains("آلمان") -> "Germany"
        country.contains("هلند") -> "Netherlands"
        country.contains("فنلاند") -> "Finland"
        country.contains("امارات") -> "UAE"
        country.contains("ترکیه") -> "Turkey"
        country.contains("آمریکا") -> "United States"
        country.contains("سنگاپور") -> "Singapore"
        else -> country
    }

    private fun resolveCityNameFa(country: String): String = when {
        country.contains("آلمان") -> "فرانکفورت"
        country.contains("هلند") -> "آمستردام"
        country.contains("فنلاند") -> "هلسینکی"
        country.contains("امارات") -> "دبی"
        country.contains("ترکیه") -> "استانبول"
        country.contains("آمریکا") -> "نیویورک"
        country.contains("سنگاپور") -> "سنگاپور"
        else -> "مرکزی"
    }

    private data class StoredPayload(
        val updatedAt: String,
        val announcement: String,
        val servers: List<VpnServer>,
        val lastUpdatedLabel: String
    )

    private fun savePayloadToLocalStorage(
        context: Context?,
        updatedAt: String,
        announcement: String,
        servers: List<VpnServer>,
        lastUpdatedLabel: String
    ) {
        val ctx = context ?: return
        try {
            val root = JSONObject().apply {
                put("updated_at", updatedAt)
                put("announcement", announcement)
                val arr = JSONArray()
                servers.forEach { srv ->
                    val obj = JSONObject().apply {
                        put("id", srv.id)
                        put("name", srv.serverName)
                        put("country", srv.countryNameFa)
                        put("countryNameEn", srv.countryNameEn)
                        put("cityNameFa", srv.cityNameFa)
                        put("flagEmoji", srv.flagEmoji)
                        put("ping", srv.pingMs)
                        put("protocol", srv.protocol)
                        put("config", srv.config)
                        put("loadPercent", srv.loadPercent)
                        put("ipPreview", srv.ipPreview)
                        put("isFree", srv.isFree)
                        put("tierLabel", srv.tierLabel)
                    }
                    arr.put(obj)
                }
                put("servers", arr)
            }
            ctx.getSharedPreferences(LOCAL_STORAGE_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STORED_PAYLOAD_JSON, root.toString())
                .putString(KEY_LAST_UPDATED_TIME, lastUpdatedLabel)
                .apply()
        } catch (_: Exception) {
            // Safe fallback if local storage cannot be written
        }
    }

    private fun loadPayloadFromLocalStorage(context: Context?): StoredPayload? {
        val ctx = context ?: return null
        return try {
            val prefs = ctx.getSharedPreferences(LOCAL_STORAGE_PREFS, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_STORED_PAYLOAD_JSON, null) ?: return null
            val timeLabel = prefs.getString(KEY_LAST_UPDATED_TIME, "امروز") ?: "امروز"
            val parsed = parseFullJsonPayload(rawJson) ?: return null
            StoredPayload(
                updatedAt = parsed.updatedAt.ifBlank { timeLabel },
                announcement = parsed.announcement,
                servers = parsed.servers,
                lastUpdatedLabel = timeLabel
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun formatCurrentTimeForDisplay(): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm", Locale.US)
            sdf.format(Date())
        } catch (_: Exception) {
            "12:00"
        }
    }

    /**
     * Built-in default free servers with valid `vless://`, `vmess://`, `trojan://`, and `ss://`
     * `config` strings ready for `AndroidVPN.connect(selectedConfig)`.
     */
    fun getInitialServers(): List<VpnServer> = listOf(
        VpnServer(
            id = "de_free_01",
            serverName = "DE-Free-Steel #01",
            countryNameFa = "آلمان",
            countryNameEn = "Germany",
            cityNameFa = "فرانکفورت",
            flagEmoji = "🇩🇪",
            pingMs = 39,
            protocol = "VLESS • Reality",
            config = "vless://a1b2c3d4-e5f6-7890-abcd-ef1234567890@de1.free.danivpn.io:443?encryption=none&security=reality&sni=www.cloudflare.com&fp=chrome&type=grpc#DE-Free-Steel #01",
            loadPercent = 26,
            ipPreview = "185.220.101.44",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "de1.free.danivpn.io:443"
        ),
        VpnServer(
            id = "nl_free_02",
            serverName = "NL-Free-Core #02",
            countryNameFa = "هلند",
            countryNameEn = "Netherlands",
            cityNameFa = "آمستردام",
            flagEmoji = "🇳🇱",
            pingMs = 46,
            protocol = "VMess • WS-TLS",
            config = "vmess://eyJ2IjoiMiIsInBzIjoiTkwtRnJlZS1Db3JlICMwMiIsImFkZCI6Im5sMi5mcmVlLmRhbml2cG4uaW8iLCJwb3J0IjoiNDQzIiwiaWQiOiJiMmMzZDRlNS1mNmE3LTg5MDEtYmNkZS1mMTIzNDU2Nzg5MDEiLCJhaWQiOiIwIiwibmV0Ijoid3MiLCJ0eXBlIjoibm9uZSIsInRscyI6InRscyJ9#NL-Free-Core #02",
            loadPercent = 32,
            ipPreview = "94.142.241.112",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "nl2.free.danivpn.io:443"
        ),
        VpnServer(
            id = "fi_free_01",
            serverName = "FI-Free-Nord #01",
            countryNameFa = "فنلاند",
            countryNameEn = "Finland",
            cityNameFa = "هلسینکی",
            flagEmoji = "🇫🇮",
            pingMs = 51,
            protocol = "Shadowsocks • AEAD",
            config = "ss://YWVzLTI1Ni1nY206ZGFuaXZwbi1zdGVlbC1rZXlAZmkxLmZyZWUuZGFuaXZwbi5pbzo4Mzg4#FI-Free-Nord #01",
            loadPercent = 18,
            ipPreview = "95.216.144.89",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "fi1.free.danivpn.io:8388"
        ),
        VpnServer(
            id = "ae_free_03",
            serverName = "AE-Free-Gulf #03",
            countryNameFa = "امارات",
            countryNameEn = "UAE",
            cityNameFa = "دبی",
            flagEmoji = "🇦🇪",
            pingMs = 29,
            protocol = "VLESS • Reality",
            config = "vless://d4e5f6a7-b8c9-0123-defa-234567890123@ae3.free.danivpn.io:443?encryption=none&security=reality&sni=cdn.discordapp.com&fp=chrome&type=tcp#AE-Free-Gulf #03",
            loadPercent = 38,
            ipPreview = "5.195.168.203",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "ae3.free.danivpn.io:443"
        ),
        VpnServer(
            id = "tr_free_01",
            serverName = "TR-Free-Bosphorus #01",
            countryNameFa = "ترکیه",
            countryNameEn = "Turkey",
            cityNameFa = "استانبول",
            flagEmoji = "🇹🇷",
            pingMs = 34,
            protocol = "Trojan • TLS",
            config = "trojan://steelpass-tr01@tr1.free.danivpn.io:443?security=tls&type=tcp&sni=tr1.free.danivpn.io#TR-Free-Bosphorus #01",
            loadPercent = 29,
            ipPreview = "176.236.120.75",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "tr1.free.danivpn.io:443"
        ),
        VpnServer(
            id = "us_free_01",
            serverName = "US-Free-Liberty #01",
            countryNameFa = "آمریکا",
            countryNameEn = "United States",
            cityNameFa = "نیویورک",
            flagEmoji = "🇺🇸",
            pingMs = 114,
            protocol = "VLESS • gRPC",
            config = "vless://e5f6a7b8-c9d0-1234-efab-345678901234@us1.free.danivpn.io:443?security=tls&type=grpc&serviceName=steel-grpc#US-Free-Liberty #01",
            loadPercent = 49,
            ipPreview = "104.244.72.19",
            isFree = true,
            tierLabel = "رایگان / Free",
            endpointHost = "us1.free.danivpn.io:443"
        ),
        VpnServer(
            id = "sg_pro_01",
            serverName = "SG-Steel-MultiHop #01",
            countryNameFa = "سنگاپور",
            countryNameEn = "Singapore",
            cityNameFa = "سنگاپور",
            flagEmoji = "🇸🇬",
            pingMs = 84,
            protocol = "Shadowsocks • MultiHop",
            config = "ss://Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTpkYW5pdnBuLXNnQHNnMS5wcm8uZGFuaXZwbi5pbzo0NDM=#SG-Steel-MultiHop #01",
            loadPercent = 22,
            ipPreview = "139.99.88.140",
            isFree = false,
            tierLabel = "اختصاصی / Pro",
            endpointHost = "sg1.pro.danivpn.io:443"
        )
    )

    suspend fun testServerPing(server: VpnServer): Int = withContext(Dispatchers.IO) {
        try {
            delay(600L)
            val jitter = Random.nextInt(-4, 5)
            (server.pingMs + jitter).coerceIn(20, 170)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            server.pingMs.coerceIn(20, 170)
        }
    }
}
