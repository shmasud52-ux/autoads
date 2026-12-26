package com.shmasud52.autoads

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SB_URL = "https://ikdkrezogaejgkozptbp.supabase.co"
private const val SB_KEY = "sb_publishable_tHDooJXknsttf9RTcm5E-w_l4A9bgIf"
private val Bg = Color(0xFF0B1218)
private val Panel = Color(0xFF17232D)
private val Mint = Color(0xFF74E0C1)
private val Muted = Color(0xFF9EAFB9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoAdsApp() }
    }
}
private data class AdLog(val title: String, val time: String, val status: String)
private enum class Tab { HOME, ADS, HISTORY, SETTINGS, ACCOUNT }

@Composable
private fun AutoAdsApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("auto_ads_private", 0) }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.HOME) }
    var provider by remember { mutableStateOf(prefs.getString("provider", "Giga.pub") ?: "Giga.pub") }
    var slot by remember { mutableStateOf(prefs.getString("slot", "") ?: "") }
    var projectId by remember { mutableStateOf(prefs.getString("project_id", "") ?: "") }
    var siteOrigin by remember { mutableStateOf(prefs.getString("site_origin", "") ?: "") }
    var dailyLimit by remember { mutableIntStateOf(prefs.getInt("daily_limit", 20)) }
    var reward by remember { mutableIntStateOf(prefs.getInt("reward", 10)) }
    var points by remember { mutableIntStateOf(prefs.getInt("points", 0)) }
    var watched by remember { mutableIntStateOf(prefs.getInt("watched_" + todayKey(), 0)) }
    var autoEnabled by remember { mutableStateOf(prefs.getBoolean("auto_enabled", false)) }
    var logs by remember { mutableStateOf(loadLogs(prefs)) }
    var showAd by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf(prefs.getString("email", "") ?: "") }
    var password by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf("") }
    var accountMessage by remember { mutableStateOf(if (accessToken.isBlank()) "Not connected" else "Account connected") }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    fun save() {
        prefs.edit().putString("provider", provider).putString("slot", slot).putString("project_id", projectId)
            .putString("site_origin", siteOrigin).putInt("daily_limit", dailyLimit).putInt("reward", reward)
            .putInt("points", points).putInt("watched_" + todayKey(), watched).putBoolean("auto_enabled", autoEnabled).apply()
    }
    fun addLog(status: String) {
        val item = AdLog("Giga.pub ad", SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date()), status)
        logs = (listOf(item) + logs).take(100)
        prefs.edit().putString("history", JSONArray().apply {
            logs.forEach { put(JSONObject().put("title", it.title).put("time", it.time).put("status", it.status)) }
        }.toString()).apply()
    }
    fun finishAd() {
        if (watched >= dailyLimit) { notice = "Daily limit reached"; return }
        watched += 1; points += reward
        prefs.edit().putInt("watched_" + todayKey(), watched).putInt("points", points).apply()
        addLog("Completed • +" + reward + " local points")
        save(); showAd = false; notice = "Ad session ended. +" + reward + " local points"
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Mint, secondary = Color(0xFF9AC7FF), background = Bg, surface = Panel, onSurface = Color.White)) {
        if (showAd) {
            AdPlayer(slot, siteOrigin, { finishAd() }, { msg -> showAd = false; addLog("Failed • " + msg); notice = msg })
        } else {
            Scaffold(containerColor = Bg, bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf(Tab.HOME to "Home", Tab.ADS to "Watch", Tab.HISTORY to "History", Tab.SETTINGS to "Settings", Tab.ACCOUNT to "Account").forEach { pair ->
                        val t = pair.first
                        NavigationBarItem(selected = tab == t, onClick = { tab = t },
                            icon = { Text(when (t) { Tab.HOME -> "⌂"; Tab.ADS -> "▶"; Tab.HISTORY -> "◷"; Tab.SETTINGS -> "⚙"; Tab.ACCOUNT -> "◎" }) },
                            label = { Text(pair.second, fontSize = 10.sp) })
                    }
                }
            }) { padding ->
                LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)) {
                    when (tab) {
                        Tab.HOME -> {
                            item { Text("AUTO ADS MANAGER", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("Your ad workspace", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold); Text("Manage ads, limits and activity in one place.", color = Muted) }
                            item { Stats(points, watched, dailyLimit) }
                            item { PanelCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { Text("Auto workflow", fontSize = 18.sp, fontWeight = FontWeight.SemiBold); Text("Foreground only • no hidden ads", color = Muted, fontSize = 12.sp) }
                                    Switch(checked = autoEnabled, onCheckedChange = { autoEnabled = it; save() })
                                }
                                Text(if (autoEnabled) "Enabled for user-initiated sessions" else "Paused", color = if (autoEnabled) Mint else Muted)
                            } }
                            item { PanelCard { Text("Ad network", fontWeight = FontWeight.SemiBold, fontSize = 18.sp); Text("Giga.pub • " + if (slot.isBlank()) "Not configured" else "Slot saved", color = Muted); Button(onClick = { tab = Tab.SETTINGS }, modifier = Modifier.fillMaxWidth()) { Text("Configure ad code") } } }
                            item { Button(onClick = { tab = Tab.ADS }, enabled = slot.isNotBlank() && siteOrigin.isNotBlank() && watched < dailyLimit, modifier = Modifier.fillMaxWidth()) { Text("▶  Watch an ad") } }
                        }
                        Tab.ADS -> {
                            item { PageTitle("Watch ads", "Start an ad session and earn local points.") }
                            item { Stats(points, watched, dailyLimit) }
                            item { PanelCard {
                                Text("Giga.pub", color = Mint, fontWeight = FontWeight.Bold)
                                Text(if (slot.isBlank()) "Add your Website Ad Slot Hash in Settings first." else "Ad slot is saved.")
                                Text("Today: " + watched + " / " + dailyLimit, color = Muted)
                                Button(onClick = { showAd = true }, enabled = slot.isNotBlank() && siteOrigin.startsWith("https://") && watched < dailyLimit, modifier = Modifier.fillMaxWidth()) { Text("Start ad") }
                            } }
                            item { Text("Points are local demo points, not cash or withdrawable rewards. The ad callback is not server-side reward verification.", color = Muted, fontSize = 12.sp) }
                        }
                        Tab.HISTORY -> {
                            item { PageTitle("Ad history", "Recent ad activity saved on this device.") }
                            if (logs.isEmpty()) item { PanelCard { Text("No activity yet", color = Muted) } }
                            items(logs) { log -> PanelCard { Text(log.title, fontWeight = FontWeight.SemiBold); Text(log.time, color = Muted, fontSize = 12.sp); Text(log.status, color = if (log.status.startsWith("Completed")) Mint else Muted, fontSize = 13.sp) } }
                        }
                        Tab.SETTINGS -> {
                            item { PageTitle("Settings", "Add or change your ad network code here.") }
                            item { PanelCard {
                                Text("Ad network configuration", fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("Network name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = slot, onValueChange = { slot = it.trim() }, label = { Text("Giga.pub Website Ad Slot Hash") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = projectId, onValueChange = { projectId = it.trim() }, label = { Text("Optional Project ID (TMA only)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = siteOrigin, onValueChange = { siteOrigin = it.trim() }, label = { Text("Approved website origin (https://...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Text("Use the Website Monetization slot hash for this Android WebView flow. A Telegram Mini App Project ID is not a replacement. Your website/domain must be approved by Giga.pub.", color = Muted, fontSize = 12.sp)
                                Button(onClick = {
                                    save()
                                    if (accessToken.isNotBlank()) {
                                        busy = true
                                        scope.launch {
                                            val ok = withContext(Dispatchers.IO) { syncProvider(accessToken, provider, slot) }
                                            busy = false
                                            notice = if (ok) "Settings saved and synced" else "Saved on this device; backend sync failed"
                                        }
                                    } else notice = "Ad settings saved on this device"
                                }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
                            } }
                            item { PanelCard {
                                Text("Daily controls", fontWeight = FontWeight.SemiBold)
                                Text("Daily ad limit: " + dailyLimit); Slider(value = dailyLimit.toFloat(), onValueChange = { dailyLimit = it.toInt() }, valueRange = 1f..100f, steps = 98)
                                Text("Points per ad: " + reward); Slider(value = reward.toFloat(), onValueChange = { reward = it.toInt() }, valueRange = 1f..100f, steps = 98)
                                Button(onClick = { save(); notice = "Controls saved" }, modifier = Modifier.fillMaxWidth()) { Text("Save controls") }
                            } }
                            item { PanelCard { Text("Local data", fontWeight = FontWeight.SemiBold); Text("Clear local history and points. Does not delete your backend account.", color = Muted, fontSize = 12.sp); OutlinedButton(onClick = { points = 0; logs = emptyList(); prefs.edit().putInt("points", 0).remove("history").apply(); notice = "Local data cleared" }, modifier = Modifier.fillMaxWidth()) { Text("Clear local data") } } }
                        }
                        Tab.ACCOUNT -> {
                            item { PageTitle("Account & sync", "Connect to the isolated Auto Ads Manager database.") }
                            item { PanelCard {
                                Text(accountMessage, color = Mint, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                                Button(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                                    busy = true
                                    scope.launch {
                                        val result = withContext(Dispatchers.IO) { authRequest(email, password, false) }
                                        busy = false
                                        if (result.first.isNotBlank()) {
                                            accessToken = result.first; prefs.edit().putString("email", email).apply()
                                            accountMessage = "Signed in"
                                            val ok = withContext(Dispatchers.IO) { syncProvider(accessToken, provider, slot) }
                                            accountMessage = if (ok) "Connected • provider saved" else "Connected • remote provider save failed"
                                        } else accountMessage = result.second
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Please wait…" else "Sign in") }
                                OutlinedButton(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                                    busy = true
                                    scope.launch {
                                        val result = withContext(Dispatchers.IO) { authRequest(email, password, true) }
                                        busy = false
                                        if (result.first.isNotBlank()) { accessToken = result.first; prefs.edit().putString("access_token", accessToken).putString("email", email).apply(); accountMessage = "Account created. Email confirmation may be required." }
                                        else accountMessage = result.second
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text("Create account") }
                                if (accessToken.isNotBlank()) OutlinedButton(onClick = { accessToken = ""; Unit; accountMessage = "Signed out" }, modifier = Modifier.fillMaxWidth()) { Text("Sign out") }
                                Text("Password is sent to Supabase Auth over HTTPS and is not stored by this app. Database: Auto Ads Manager only.", color = Muted, fontSize = 11.sp)
                            } }
                        }
                    }
                }
            }
            if (notice != null) AlertDialog(onDismissRequest = { notice = null }, confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } }, text = { Text(notice ?: "") })
        }
    }
}

@Composable private fun PageTitle(title: String, subtitle: String) {
    Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = Muted)
}
@Composable private fun Stats(points: Int, watched: Int, limit: Int) {
    PanelCard {
        Text("YOUR OVERVIEW", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(points.toString(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold); Text("Points", color = Muted) }
            Column(horizontalAlignment = Alignment.End) { Text("$watched / $limit", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text("Ads today", color = Muted) }
        }
        LinearProgressIndicator(progress = { (watched.toFloat() / limit.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Bg)
    }
}
@Composable private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable private fun AdPlayer(slot: String, siteOrigin: String, onFinished: () -> Unit, onFailed: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Giga.pub ad", color = Mint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Keep the ad open until the provider closes it.", color = Muted)
        AndroidView(modifier = Modifier.weight(1f).fillMaxWidth(), factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webChromeClient = WebChromeClient()
                addJavascriptInterface(object {
                    @JavascriptInterface fun completed() { post { onFinished() } }
                    @JavascriptInterface fun failed(message: String) { post { onFailed(message.take(100)) } }
                }, "AndroidBridge")
                val safeSlot = slot.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
                val html = """<!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1"><style>body{background:#101820;color:white;font-family:Arial;text-align:center;padding:24px}button{background:#74e0c1;color:#101820;border:0;border-radius:14px;padding:16px 28px;font-size:17px;font-weight:bold}p{color:#b8c7cf}</style><script src="https://w.gigapub.tech/sdk/$safeSlot.js"></script></head><body><h2>Giga.pub</h2><p>Tap below to request the ad.</p><button onclick="runAd()">Show ad</button><p id="status"></p><script>function runAd(){if(!window.showGigaWeb){document.getElementById('status').innerText='SDK did not load. Check slot hash and approved domain.';return;}document.getElementById('status').innerText='Loading…';window.showGigaWeb().then(function(){document.getElementById('status').innerText='Ad session finished';AndroidBridge.completed();}).catch(function(e){document.getElementById('status').innerText='Ad unavailable';AndroidBridge.failed('Ad request failed');});}</script></body></html>"""
                loadDataWithBaseURL(siteOrigin, html, "text/html", "UTF-8", null)
            }
        })
        OutlinedButton(onClick = { onFailed("Ad closed before completion") }, modifier = Modifier.fillMaxWidth()) { Text("Close") }
    }
}
private fun todayKey() = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
private fun loadLogs(prefs: android.content.SharedPreferences): List<AdLog> = try {
    val a = JSONArray(prefs.getString("history", "[]"))
    (0 until a.length()).map { val o = a.getJSONObject(it); AdLog(o.optString("title"), o.optString("time"), o.optString("status")) }
} catch (_: Exception) { emptyList() }

private fun authRequest(email: String, password: String, signup: Boolean): Pair<String, String> = try {
    val path = if (signup) "/auth/v1/signup" else "/auth/v1/token?grant_type=password"
    val c = (URL(SB_URL + path).openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"; doOutput = true; connectTimeout = 15000; readTimeout = 15000
        setRequestProperty("apikey", SB_KEY); setRequestProperty("Content-Type", "application/json")
    }
    c.outputStream.use { it.write(JSONObject().put("email", email).put("password", password).toString().toByteArray()) }
    val body = (if (c.responseCode in 200..299) c.inputStream else c.errorStream).bufferedReader().use { it.readText() }
    val json = JSONObject(body)
    Pair(json.optString("access_token"), json.optString("msg", json.optString("message", "Check email confirmation settings.")))
} catch (e: Exception) { Pair("", e.message ?: "Network error") }

private fun syncProvider(token: String, provider: String, slot: String): Boolean {
    return try {
        val encoded = token.split(".").getOrNull(1) ?: ""
        val decoded = if (encoded.isBlank()) "" else String(android.util.Base64.decode(encoded, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING))
        val userId = JSONObject(decoded).optString("sub")
        if (userId.isBlank()) false else {
            fun request(path: String, method: String, body: JSONObject? = null): Pair<Int, String> {
                val connection = (URL(SB_URL + path).openConnection() as HttpURLConnection).apply {
                    requestMethod = method; connectTimeout = 15000; readTimeout = 15000
                    setRequestProperty("apikey", SB_KEY); setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json"); setRequestProperty("Prefer", "return=minimal")
                    if (body != null) doOutput = true
                }
                if (body != null) connection.outputStream.use { it.write(body.toString().toByteArray()) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                return Pair(code, stream?.bufferedReader()?.use { it.readText() } ?: "")
            }
            val providerPath = "/rest/v1/ad_providers?select=id&provider_key=eq.gigapub&user_id=eq.$userId"
            val providerRows = JSONArray(request(providerPath, "GET").second)
            val providerBody = JSONObject().put("user_id", userId).put("provider_key", "gigapub")
                .put("display_name", provider).put("account_label", if (slot.isBlank()) "Not configured" else "Website slot configured")
                .put("is_enabled", slot.isNotBlank())
            val providerWrite = if (providerRows.length() > 0) {
                request("/rest/v1/ad_providers?id=eq." + providerRows.getJSONObject(0).getString("id"), "PATCH", providerBody)
            } else request("/rest/v1/ad_providers", "POST", providerBody)
            if (providerWrite.first !in 200..299) false else {
                val currentProvider = JSONArray(request(providerPath, "GET").second)
                val providerId = currentProvider.getJSONObject(0).getString("id")
                val unitPath = "/rest/v1/ad_units?select=id&provider_id=eq.$providerId&user_id=eq.$userId"
                val units = JSONArray(request(unitPath, "GET").second)
                val unitBody = JSONObject().put("user_id", userId).put("provider_id", providerId)
                    .put("unit_name", "Giga.pub Website Ad").put("ad_format", "interstitial")
                    .put("placement_id", slot).put("is_enabled", slot.isNotBlank())
                val unitWrite = if (units.length() > 0) {
                    request("/rest/v1/ad_units?id=eq." + units.getJSONObject(0).getString("id"), "PATCH", unitBody)
                } else request("/rest/v1/ad_units", "POST", unitBody)
                unitWrite.first in 200..299
            }
        }
    } catch (_: Exception) { false }
}
