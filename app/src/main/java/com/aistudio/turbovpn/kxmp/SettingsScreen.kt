package com.aistudio.turbovpn.kxmp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val PREFS_NAME = "danivpn_settings_prefs"

data class VpnSettingsState(
    val killSwitch: Boolean = true,
    val splitTunneling: Boolean = false,
    val doubleVpn: Boolean = true,
    val doubleVpnHop: String = "Zurich",
    val adBlock: Boolean = true,
    val dnsLeakProtection: Boolean = true,
    val protocol: String = "WireGuard Ultra",
    val stealthObfuscation: Boolean = false,
    val autoConnect: Boolean = false,
    val darkMode: Boolean = true,
    val neonTheme: Boolean = true,
    val pinEnabled: Boolean = false,
    val pinCode: String = "1234",
    val biometricEnabled: Boolean = true,
    val disconnectAlert: Boolean = true,
    val accountName: String = "danivpn_guest",
    val referralCode: String = "DNL8K4",
    val isPro: Boolean = false
)

fun loadSettings(context: Context): VpnSettingsState {
    val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return VpnSettingsState(
        killSwitch = p.getBoolean("kill_switch", true),
        splitTunneling = p.getBoolean("split_tunneling", false),
        doubleVpn = p.getBoolean("double_vpn", true),
        doubleVpnHop = p.getString("double_vpn_hop", "Zurich") ?: "Zurich",
        adBlock = p.getBoolean("ad_block", true),
        dnsLeakProtection = p.getBoolean("dns_leak", true),
        protocol = p.getString("protocol", "WireGuard Ultra") ?: "WireGuard Ultra",
        stealthObfuscation = p.getBoolean("stealth", false),
        autoConnect = p.getBoolean("auto_connect", false),
        darkMode = p.getBoolean("dark_mode", true),
        neonTheme = p.getBoolean("neon_theme", true),
        pinEnabled = p.getBoolean("pin_enabled", false),
        pinCode = p.getString("pin_code", "1234") ?: "1234",
        biometricEnabled = p.getBoolean("biometric", true),
        disconnectAlert = p.getBoolean("disconnect_alert", true),
        accountName = p.getString("account_name", "danivpn_guest") ?: "danivpn_guest",
        referralCode = p.getString("referral_code", "DNL8K4") ?: "DNL8K4",
        isPro = p.getBoolean("is_pro", false)
    )
}

fun saveSettings(context: Context, s: VpnSettingsState) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        .putBoolean("kill_switch", s.killSwitch)
        .putBoolean("split_tunneling", s.splitTunneling)
        .putBoolean("double_vpn", s.doubleVpn)
        .putString("double_vpn_hop", s.doubleVpnHop)
        .putBoolean("ad_block", s.adBlock)
        .putBoolean("dns_leak", s.dnsLeakProtection)
        .putString("protocol", s.protocol)
        .putBoolean("stealth", s.stealthObfuscation)
        .putBoolean("auto_connect", s.autoConnect)
        .putBoolean("dark_mode", s.darkMode)
        .putBoolean("neon_theme", s.neonTheme)
        .putBoolean("pin_enabled", s.pinEnabled)
        .putString("pin_code", s.pinCode)
        .putBoolean("biometric", s.biometricEnabled)
        .putBoolean("disconnect_alert", s.disconnectAlert)
        .putString("account_name", s.accountName)
        .putString("referral_code", s.referralCode)
        .putBoolean("is_pro", s.isPro)
        .apply()
}

@Composable
fun PinLockOverlay(
    expectedPin: String,
    accent: Color,
    onUnlocked: () -> Unit
) {
    var input by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A12))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xFF131829),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(8.dp))
                Text("قفل امنیتی DaniVpn", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("کد PIN چهار رقمی را وارد کنید", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            input = it
                            error = false
                        }
                    },
                    singleLine = true,
                    label = { Text("PIN") }
                )
                if (error) {
                    Text("کد اشتباه است", color = Color(0xFFFF6B6B), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (input == expectedPin) onUnlocked() else error = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("باز کردن برنامه") }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: VpnSettingsState,
    onStateChange: (VpnSettingsState) -> Unit,
    onLockNow: () -> Unit,
    onImportConfigClick: () -> Unit,
    onOpenAdminDialog: () -> Unit
) {
    val context = LocalContext.current
    val accent = if (state.neonTheme) Color(0xFF00FF88) else Color(0xFF38BDF8)
    val cardBg = if (state.darkMode) Color(0xFF121626) else Color(0xFFF1F5F9)
    val textMain = if (state.darkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSub = if (state.darkMode) Color(0xFF94A3B8) else Color(0xFF475569)

    var voucherInput by rememberSaveable { mutableStateOf("") }
    var pinDraft by rememberSaveable(state.pinCode) { mutableStateOf(state.pinCode) }

    fun update(block: (VpnSettingsState) -> VpnSettingsState) {
        val next = block(state)
        saveSettings(context, next)
        onStateChange(next)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("تنظیمات و مدیریت پیشرفته", color = textMain, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("امنیت و حریم خصوصی (SECURITY & PRIVACY)", color = accent, fontSize = 11.sp)
            }

            item {
                SettingsCard(cardBg, accent) {
                    SwitchRow("Kill Switch", "قطع خودکار اینترنت در صورت قطعی ناگهانی VPN", state.killSwitch, accent, textMain, textSub) { v ->
                        update { it.copy(killSwitch = v) }
                    }
                    HorizontalDivider(color = textSub.copy(alpha = 0.15f))
                    SwitchRow("Split Tunneling", "انتخاب برنامه‌ها برای عبور مستقیم بدون فیلترشکن", state.splitTunneling, accent, textMain, textSub) { v ->
                        update { it.copy(splitTunneling = v) }
                    }
                    HorizontalDivider(color = textSub.copy(alpha = 0.15f))
                    SwitchRow("Double VPN", "مسیر دوگانه فعال: ایران ← آلمان ← سوئیس", state.doubleVpn, accent, textMain, textSub) { v ->
                        update { it.copy(doubleVpn = v) }
                    }
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Zurich", "Amsterdam", "Frankfurt", "Singapore").forEach { hop ->
                            FilterChip(
                                selected = state.doubleVpnHop == hop,
                                onClick = { update { it.copy(doubleVpnHop = hop) } },
                                label = { Text(hop, fontSize = 11.sp) }
                            )
                        }
                    }
                    HorizontalDivider(color = textSub.copy(alpha = 0.15f))
                    SwitchRow("Ad Block", "مسدودسازی تبلیغات، بدافزار و ردیاب‌ها", state.adBlock, accent, textMain, textSub) { v ->
                        update { it.copy(adBlock = v) }
                    }
                    HorizontalDivider(color = textSub.copy(alpha = 0.15f))
                    SwitchRow("DNS Leak Protection", "استفاده از DNS اختصاصی رمزگذاری‌شده", state.dnsLeakProtection, accent, textMain, textSub) { v ->
                        update { it.copy(dnsLeakProtection = v) }
                    }
                }
            }

            item {
                Text("پروتکل‌ها و کانفیگ (PROTOCOLS & CONFIG)", color = accent, fontSize = 11.sp)
                SettingsCard(cardBg, accent) {
                    Text("انتخاب پروتکل اتصال", color = textMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(bottom = 6.dp))
                    listOf("WireGuard Ultra", "VLESS / Xray", "Trojan", "Automatic (هوشمند)").forEach { proto ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { update { it.copy(protocol = proto) } }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = state.protocol == proto, onClick = { update { it.copy(protocol = proto) } })
                            Spacer(Modifier.width(6.dp))
                            Text(proto, color = textMain, fontSize = 13.sp)
                        }
                    }
                    OutlinedButton(onClick = onImportConfigClick, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("افزودن کانفیگ (کلیپ‌بورد / دستی)")
                    }
                    SwitchRow("Stealth Obfuscation", "عبور از سیستم‌های بازرسی عمیق بسته (DPI Bypass)", state.stealthObfuscation, accent, textMain, textSub) { v ->
                        update { it.copy(stealthObfuscation = v) }
                    }
                }
            }

            item {
                Text("تنظیمات برنامه و اشتراک (APP SETTINGS)", color = accent, fontSize = 11.sp)
                SettingsCard(cardBg, accent) {
                    Text("حساب کاربری: ${state.accountName} • کد معرف: ${state.referralCode}", color = textMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (state.isPro) "وضعیت: اشتراک PRO فعال" else "وضعیت: اشتراک رایگان", color = if (state.isPro) accent else textSub, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        OutlinedTextField(
                            value = voucherInput,
                            onValueChange = { voucherInput = it },
                            placeholder = { Text("کد هدیه / ووچر", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (voucherInput.trim().equals("DANI-PRO", true)) {
                                update { it.copy(isPro = true) }
                                Toast.makeText(context, "اشتراک PRO فعال شد", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "کد نامعتبر است", Toast.LENGTH_SHORT).show()
                            }
                        }) { Text("اعمال") }
                    }
                    SwitchRow("اتصال خودکار (Auto Connect)", "برقراری خودکار اتصال به سریع‌ترین سرور هنگام ورود", state.autoConnect, accent, textMain, textSub) { v ->
                        update { it.copy(autoConnect = v) }
                    }
                    SwitchRow("حالت تیره (Dark Mode)", "غیرفعال کردن به حالت روشن تغییر می‌دهد", state.darkMode, accent, textMain, textSub) { v ->
                        update { it.copy(darkMode = v) }
                    }
                    SwitchRow("تم نئونی (مشکی و سبز نئونی)", "تغییر بین تم نئونی و فیروزه‌ای متالیک", state.neonTheme, accent, textMain, textSub) { v ->
                        update { it.copy(neonTheme = v) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/DaniVpn_Channel"))) },
                            modifier = Modifier.weight(1f)
                        ) { Text("تلگرام", fontSize = 11.sp) }
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Instagram", "danilevpn.official"))
                                Toast.makeText(context, "آیدی اینستاگرام کپی شد", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("اینستاگرام", fontSize = 11.sp) }
                        OutlinedButton(onClick = onOpenAdminDialog, modifier = Modifier.weight(1f)) {
                            Text("Admin Panel", fontSize = 11.sp)
                        }
                    }
                }
            }

            item {
                SettingsCard(cardBg, accent) {
                    Text("قفل امنیتی ورود به برنامه (PIN و اثرانگشت)", color = textMain, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    SwitchRow("فعال‌سازی قفل PIN ۴ رقمی", "کد فعلی: ${state.pinCode}", state.pinEnabled, accent, textMain, textSub) { v ->
                        update { it.copy(pinEnabled = v) }
                    }
                    SwitchRow("بازگشایی با اثرانگشت (Biometric)", "نیازمند ماژول Biometric در بیلد نهایی", state.biometricEnabled, accent, textMain, textSub) { v ->
                        update { it.copy(biometricEnabled = v) }
                    }
                    SwitchRow("هشدار در صورت قطعی ناگهانی", "نمایش اعلان فوری در صورت قطعی تونل", state.disconnectAlert, accent, textMain, textSub) { v ->
                        update { it.copy(disconnectAlert = v) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                            label = { Text("کد PIN ۴ رقمی", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(onClick = {
                            if (pinDraft.length == 4) {
                                update { it.copy(pinCode = pinDraft) }
                                Toast.makeText(context, "PIN ذخیره شد", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "باید ۴ رقم باشد", Toast.LENGTH_SHORT).show()
                            }
                        }) { Text("ذخیره PIN") }
                        Button(onClick = onLockNow) { Text("قفل فوری") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        OutlinedButton(
                            onClick = { update { it.copy(accountName = "guest_signed_out", isPro = false) } },
                            modifier = Modifier.weight(1f)
                        ) { Text("خروج از حساب", fontSize = 11.sp) }
                        OutlinedButton(
                            onClick = {
                                val next = VpnSettingsState()
                                saveSettings(context, next)
                                onStateChange(next)
                                Toast.makeText(context, "تنظیمات ریست شد", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("ریست تنظیمات", fontSize = 11.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(bg: Color, accent: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    textMain: Color,
    textSub: Color,
    onChecked: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = textMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = textSub, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = Color.Black)
        )
    }
}
