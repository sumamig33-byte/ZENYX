package com.zenyx.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.widget.Toast
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenyx.launcher.engine.EngineCoordinator
import com.zenyx.launcher.engine.EngineSnapshot
import com.zenyx.launcher.engine.UnavailableGameEngine
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val Background = Color(0xFF1B1C20)
private val Panel = Color(0xFF292B30)
private val PanelRaised = Color(0xFF33363C)
private val Accent = Color(0xFFF5F5F5)
private val Muted = Color(0xFFB3B5BB)
private val White = Color(0xFFF2F2F2)
private val Silver = Color(0xFFC7C9CE)
private val Border = Color(0xFF41444B)

private data class Destination(val label: String, val icon: ImageVector)

private val bottomDestinations = listOf(
    Destination("Home", Icons.Default.Home),
    Destination("Versions", Icons.Default.Storage),
    Destination("Downloads", Icons.Default.Download),
    Destination("Mods", Icons.Default.Extension),
    Destination("Settings", Icons.Default.Settings)
)

private val drawerDestinations = listOf(
    "Accounts", "Pocket Edition", "Servers", "Skins", "Screenshots & Replays",
    "Cloud Sync", "Performance Center", "Community Hub", "Diagnostics", "About"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ZenyxApp(
                    onUnavailable = { feature ->
                        Toast.makeText(
                            this,
                            "$feature is planned but not connected in this preview.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}

@Composable
private fun ZenyxApp(onUnavailable: (String) -> Unit) {
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedDrawerItem by remember { mutableStateOf("") }
    val drawerState = rememberDrawerState(initialValue = androidx.compose.material3.DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val engineCoordinator = remember { EngineCoordinator(UnavailableGameEngine()) }
    val engineState by engineCoordinator.state.collectAsState()

    LaunchedEffect(engineCoordinator) {
        engineCoordinator.refresh()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Panel,
                drawerContentColor = White
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("ZENYX", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("LAUNCHER MENU", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                drawerDestinations.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item) },
                        selected = selectedDrawerItem == item,
                        onClick = {
                            selectedDrawerItem = item
                            selectedTab = item
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 10.dp),
                        colors = androidx.compose.material3.NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Color(0xFF383B42),
                            selectedTextColor = Accent,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        },
        scrimColor = Color.Black.copy(alpha = 0.68f)
    ) {
        Scaffold(
            containerColor = Background,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Background)
                        .padding(horizontal = 20.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(Accent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Z", color = Background, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text("ZENYX", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("MINECRAFT LAUNCHER", color = Muted, fontSize = 9.sp, letterSpacing = 1.8.sp)
                    }
                    Surface(
                        color = Panel,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp).clickable { scope.launch { drawerState.open() } },
                        border = BorderStroke(1.dp, Border),
                        shadowElevation = 1.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu", tint = White)
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = White) {
                    bottomDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = selectedTab == destination.label,
                            onClick = {
                                selectedTab = destination.label
                                selectedDrawerItem = ""
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label, fontSize = 10.sp) },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent,
                                selectedTextColor = Accent,
                                indicatorColor = Color(0xFF383B42),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            when (selectedTab) {
                "Home" -> HomeScreen(
                    modifier = Modifier.padding(innerPadding),
                    engineState = engineState,
                    onRefreshEngine = { scope.launch { engineCoordinator.refresh() } },
                    onUnavailable = onUnavailable,
                    onNavigate = { selectedTab = it }
                )
                "Versions" -> VersionProfilesScreen(Modifier.padding(innerPadding))
                "Downloads" -> FeatureScreen("Downloads", "Your download queue and progress will appear here.", onUnavailable, Modifier.padding(innerPadding))
                "Mods" -> FeatureScreen("Mod Manager", "Manage compatible mods, loaders and dependencies.", onUnavailable, Modifier.padding(innerPadding))
                "Settings" -> SettingsScreen(Modifier.padding(innerPadding))
                "Accounts" -> AccountsScreen(onUnavailable, Modifier.padding(innerPadding))
                "Pocket Edition" -> PocketEditionScreen(Modifier.padding(innerPadding))
                "Servers" -> ServersScreen(Modifier.padding(innerPadding))
                "Diagnostics" -> DiagnosticsScreen(Modifier.padding(innerPadding))
                "Performance Center" -> PerformanceCenterScreen(Modifier.padding(innerPadding))
                "About" -> AboutScreen(Modifier.padding(innerPadding))
                else -> FeatureScreen(selectedTab, "This section is part of the ZENYX roadmap.", onUnavailable, Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    engineState: EngineSnapshot,
    onRefreshEngine: () -> Unit,
    onUnavailable: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val savedProfileCount = remember(context) {
        runCatching {
            val raw = context.getSharedPreferences("zenyx_version_profiles", Context.MODE_PRIVATE)
                .getString("profiles", "[]") ?: "[]"
            org.json.JSONArray(raw).length()
        }.getOrDefault(0)
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        Text("YOUR GAME, YOUR WAY.", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp)
        Text("Your Minecraft setup, all in one place.", color = Muted, fontSize = 13.sp)

        Surface(
            color = Panel,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("JAVA EDITION", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Spacer(Modifier.height(5.dp))
                        Text("Ready for your next world?", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("Game engine integration is in progress.", color = Muted, fontSize = 11.sp)
                    }
                    Box(Modifier.size(44.dp).background(PanelRaised, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Accent, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier.fillMaxWidth().background(PanelRaised, RoundedCornerShape(12.dp))
                        .border(1.dp, Silver, RoundedCornerShape(12.dp))
                        .clickable { onUnavailable("Java game launch") }.padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("PLAY  ·  ENGINE INTEGRATION PENDING", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                }
            }
        }

        EngineStatusCard(snapshot = engineState, onRefresh = onRefreshEngine)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("PROFILES", savedProfileCount.toString(), Modifier.weight(1f))
            MetricCard("DOWNLOADS", "—", Modifier.weight(1f))
            MetricCard("MODS", "—", Modifier.weight(1f))
        }

        Text("QUICK ACCESS", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("Versions", Icons.Default.Storage, Modifier.weight(1f)) { onNavigate("Versions") }
            QuickCard("Downloads", Icons.Default.Download, Modifier.weight(1f)) { onNavigate("Downloads") }
            QuickCard("Mods", Icons.Default.Extension, Modifier.weight(1f)) { onNavigate("Mods") }
        }

        Text("YOUR LIBRARY", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Java game engine not connected", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Your saved launcher configurations are counted above. Installed game versions will appear here after engine integration.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Text("OPEN VERSION MANAGER  →", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigate("Versions") })
            }
        }

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Cloud, contentDescription = null, tint = Accent)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("ZENYX CLOUD", color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Account and sync services are not connected yet.", color = Muted, fontSize = 10.sp)
                }
                Text("SOON", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun EngineStatusCard(snapshot: EngineSnapshot, onRefresh: () -> Unit) {
    Surface(
        color = Panel,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Border),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("JAVA ENGINE STATUS", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text(snapshot.phase.name.replace('_', ' '), color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Surface(
                    color = PanelRaised,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.clickable(onClick = onRefresh),
                    border = BorderStroke(1.dp, Silver)
                ) {
                    Row(
                        Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh engine status", tint = White, modifier = Modifier.size(15.dp))
                        Text("REFRESH", color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(snapshot.message, color = Muted, fontSize = 11.sp)
            Text(
                "Installed game versions: ${snapshot.installedGameVersions.size}",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
            color = Panel,
            shape = RoundedCornerShape(14.dp),
            modifier = modifier,
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
        Column(Modifier.padding(12.dp)) {
            Text(value, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun QuickCard(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
            color = Panel,
            shape = RoundedCornerShape(14.dp),
            modifier = modifier.clickable(onClick = onClick),
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
        Column(Modifier.padding(vertical = 15.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, color = White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PerformanceCenterScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val stats = remember(context, refreshKey) {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val systemMemory = ActivityManager.MemoryInfo().also(manager::getMemoryInfo)
        val runtime = Runtime.getRuntime()
        val appUsed = MemoryMetrics.usedHeapBytes(runtime.totalMemory(), runtime.freeMemory())
        PerformanceStats(
            totalRam = MemoryMetrics.formatMegabytes(systemMemory.totalMem),
            availableRam = MemoryMetrics.formatMegabytes(systemMemory.availMem),
            ramUsagePercent = "${MemoryMetrics.usagePercent(systemMemory.totalMem, systemMemory.availMem)}%",
            appHeapUsed = MemoryMetrics.formatMegabytes(appUsed),
            appHeapLimit = MemoryMetrics.formatMegabytes(runtime.maxMemory()),
            lowMemory = systemMemory.lowMemory
        )
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PERFORMANCE CENTER", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Live memory information for this device and the ZENYX app.", color = Muted, fontSize = 12.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DiagnosticRow("DEVICE TOTAL RAM", stats.totalRam)
                DiagnosticRow("DEVICE AVAILABLE RAM", stats.availableRam)
                DiagnosticRow("DEVICE RAM IN USE", stats.ramUsagePercent)
                DiagnosticRow("ZENYX APP HEAP IN USE", stats.appHeapUsed)
                DiagnosticRow("ZENYX APP HEAP LIMIT", stats.appHeapLimit)
                DiagnosticRow("ANDROID LOW-MEMORY SIGNAL", if (stats.lowMemory) "ACTIVE" else "NOT ACTIVE")
                Surface(
                    color = PanelRaised,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { refreshKey++ },
                    border = BorderStroke(1.dp, Silver)
                ) {
                    Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text("REFRESH MEMORY DATA", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text(
            "This screen only reports memory values. It does not overclock the device, clear other apps, or guarantee a particular Minecraft FPS. Actual game performance depends on the device, graphics driver, renderer, game version and settings.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

private data class PerformanceStats(
    val totalRam: String,
    val availableRam: String,
    val ramUsagePercent: String,
    val appHeapUsed: String,
    val appHeapLimit: String,
    val lowMemory: Boolean
)


@Composable
private fun AccountsScreen(
    onUnavailable: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("zenyx_local_profile", Context.MODE_PRIVATE)
    }
    var profileName by remember(preferences) {
        mutableStateOf(preferences.getString("profile_name", "").orEmpty())
    }
    var nameInput by remember(profileName) { mutableStateOf(profileName) }
    var validationMessage by remember { mutableStateOf("") }
    val validName = LocalProfileRules.isValidName(nameInput)

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ACCOUNTS", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Choose how you want to identify your launcher profile.", color = Muted, fontSize = 12.sp)

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("MICROSOFT ACCOUNT", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("Official Java Edition account", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Secure Microsoft sign-in is planned. ZENYX will use the supported sign-in flow and will never ask you to type your Microsoft password into the launcher.",
                    color = Muted,
                    fontSize = 11.sp
                )
                Surface(
                    color = PanelRaised,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onUnavailable("Microsoft sign-in") },
                    border = BorderStroke(1.dp, Silver)
                ) {
                    Box(Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                        Text("MICROSOFT SIGN-IN · NOT CONNECTED", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LOCAL PROFILE", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("Offline launcher identity", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (profileName.isNotBlank()) {
                    Text("CURRENT PROFILE", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(profileName, color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Saved on this device only.", color = Muted, fontSize = 11.sp)
                    Button(
                        onClick = {
                            preferences.edit().remove("profile_name").apply()
                            profileName = ""
                            nameInput = ""
                            validationMessage = ""
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PanelRaised,
                            contentColor = White
                        )
                    ) {
                        Text("REMOVE LOCAL PROFILE")
                    }
                } else {
                    Text(
                        "Create a local name for this launcher. It is stored on this device and does not sign in to Minecraft.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = LocalProfileRules.sanitizeInput(it)
                            validationMessage = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Profile name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            keyboardType = KeyboardType.Ascii
                        )
                    )
                    if (validationMessage.isNotBlank()) {
                        Text(validationMessage, color = Color(0xFFFFB4AB), fontSize = 11.sp)
                    } else {
                        Text("Use 3–16 letters, numbers or underscores.", color = Muted, fontSize = 10.sp)
                    }
                    Button(
                        onClick = {
                            if (validName) {
                                preferences.edit().putString("profile_name", nameInput).apply()
                                profileName = nameInput
                                validationMessage = ""
                            } else {
                                validationMessage = "Enter 3–16 letters, numbers or underscores."
                            }
                        },
                        enabled = validName,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor = Background,
                            disabledContainerColor = PanelRaised,
                            disabledContentColor = Muted
                        )
                    ) {
                        Text("SAVE LOCAL PROFILE")
                    }
                }
            }
        }
        Text(
            "A local profile does not prove Minecraft ownership or provide official multiplayer authentication. Microsoft sign-in is not connected in this preview.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

private data class ServerBookmark(val host: String, val port: Int)

private fun loadServerBookmarks(context: Context): List<ServerBookmark> {
    val raw = context.getSharedPreferences("zenyx_servers", Context.MODE_PRIVATE)
        .getString("bookmarks", "[]") ?: "[]"
    return runCatching {
        val json = org.json.JSONArray(raw)
        List(json.length()) { index ->
            val item = json.getJSONObject(index)
            ServerBookmark(item.getString("host"), item.getInt("port"))
        }
    }.getOrDefault(emptyList())
}

private fun saveServerBookmarks(context: Context, bookmarks: List<ServerBookmark>) {
    val json = org.json.JSONArray()
    bookmarks.forEach { bookmark ->
        json.put(
            org.json.JSONObject()
                .put("host", bookmark.host)
                .put("port", bookmark.port)
        )
    }
    context.getSharedPreferences("zenyx_servers", Context.MODE_PRIVATE)
        .edit()
        .putString("bookmarks", json.toString())
        .apply()
}

@Composable
private fun ServersScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bookmarks by remember(context) { mutableStateOf(loadServerBookmarks(context)) }
    var hostInput by remember { mutableStateOf("") }
    var portInput by remember { mutableStateOf("25565") }
    var validationMessage by remember { mutableStateOf("") }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("SERVER BOOKMARKS", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Save Minecraft server addresses on this device.", color = Muted, fontSize = 12.sp)

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ADD SERVER", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                OutlinedTextField(
                    value = hostInput,
                    onValueChange = { hostInput = it.take(253); validationMessage = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Server address") },
                    placeholder = { Text("play.example.net") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        keyboardType = KeyboardType.Uri
                    )
                )
                OutlinedTextField(
                    value = portInput,
                    onValueChange = { portInput = it.filter(Char::isDigit).take(5); validationMessage = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Port") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (validationMessage.isNotBlank()) {
                    Text(validationMessage, color = Color(0xFFFFB4AB), fontSize = 11.sp)
                } else {
                    Text("Default Java server port: 25565", color = Muted, fontSize = 10.sp)
                }
                Button(
                    onClick = {
                        val host = ServerBookmarkRules.normalizedHost(hostInput)
                        val port = portInput.toIntOrNull()
                        when {
                            !ServerBookmarkRules.isValidHost(hostInput) ->
                                validationMessage = "Enter a valid hostname or IPv4 address."
                            !ServerBookmarkRules.isValidPort(portInput) ->
                                validationMessage = "Port must be between 1 and 65535."
                            bookmarks.any { it.host == host && it.port == port } ->
                                validationMessage = "This server is already saved."
                            else -> {
                                bookmarks = bookmarks + ServerBookmark(host, port!!)
                                saveServerBookmarks(context, bookmarks)
                                hostInput = ""
                                portInput = "25565"
                                validationMessage = ""
                            }
                        }
                    },
                    enabled = hostInput.isNotBlank() && portInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        contentColor = Background,
                        disabledContainerColor = PanelRaised,
                        disabledContentColor = Muted
                    )
                ) {
                    Text("SAVE SERVER")
                }
            }
        }

        Text("SAVED SERVERS  ·  ${bookmarks.size}", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (bookmarks.isEmpty()) {
            Text("No saved servers yet. Add an address above to keep it here.", color = Muted, fontSize = 12.sp)
        } else {
            bookmarks.forEach { bookmark ->
                Surface(
                    color = Panel,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(bookmark.host, color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("PORT  ${bookmark.port}", color = Muted, fontSize = 10.sp)
                        }
                        Button(
                            onClick = {
                                bookmarks = bookmarks.filterNot { it == bookmark }
                                saveServerBookmarks(context, bookmarks)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PanelRaised,
                                contentColor = White
                            )
                        ) {
                            Text("REMOVE")
                        }
                    }
                }
            }
        }
        Text(
            "Bookmarks are stored locally. Server joining, status checks and multiplayer authentication are not connected yet.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun PocketEditionScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val packageName = "com.mojang.minecraftpe"
    val isInstalled = remember(context) {
        context.packageManager.getLaunchIntentForPackage(packageName) != null
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("POCKET EDITION", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Open the official Minecraft app from ZENYX.", color = Muted, fontSize = 12.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("MINECRAFT FOR ANDROID", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(
                    if (isInstalled) "Official Minecraft app detected" else "Minecraft app not detected",
                    color = White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (isInstalled) {
                        "ZENYX can hand off to the official Android app. Your game, worlds and purchases remain managed by Minecraft."
                    } else {
                        "Install Minecraft from the official Google Play Store using your device, then return here. ZENYX does not download or include Minecraft game files."
                    },
                    color = Muted,
                    fontSize = 12.sp
                )
                if (isInstalled) {
                    Button(
                        onClick = {
                            context.packageManager.getLaunchIntentForPackage(packageName)?.let(context::startActivity)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor = Background
                        )
                    ) {
                        Text("OPEN MINECRAFT")
                    }
                }
            }
        }
        Text(
            "This is an app handoff only. It does not merge Java and Bedrock accounts, transfer worlds, or provide Minecraft ownership.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "Unknown"
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ABOUT ZENYX", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Launcher information and project status.", color = Muted, fontSize = 12.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ZENYX", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text("Android Minecraft launcher", color = Muted, fontSize = 12.sp)
                DiagnosticRow("APP VERSION", versionName)
                DiagnosticRow("ANDROID API", Build.VERSION.SDK_INT.toString())
                DiagnosticRow("INTERFACE", "Landscape / Horizontal")
                DiagnosticRow("ENGINE STATUS", "Not connected")
            }
        }
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("DEVELOPMENT STATUS", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("The launcher interface, device diagnostics, performance information and engine integration foundation are present.", color = Muted, fontSize = 11.sp)
                Text("Minecraft Java installation, Microsoft sign-in and game launching are not connected yet. This preview does not include Minecraft game files.", color = Muted, fontSize = 11.sp)
            }
        }
        Text("ZENYX is an independent project and is not affiliated with or endorsed by Mojang or Microsoft.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun DiagnosticsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val deviceStats = remember(context, refreshKey) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
        val storage = StatFs(Environment.getDataDirectory().path)
        val gib = 1024.0 * 1024.0 * 1024.0
        DeviceDiagnostics(
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(),
            totalRam = "${"%.1f".format(memoryInfo.totalMem / gib)} GB",
            availableRam = "${"%.1f".format(memoryInfo.availMem / gib)} GB",
            freeStorage = "${"%.1f".format(storage.availableBytes / gib)} GB"
        )
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("DEVICE DIAGNOSTICS", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Read-only device information to help assess launcher compatibility.", color = Muted, fontSize = 12.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DiagnosticRow("ANDROID VERSION", deviceStats.androidVersion)
                DiagnosticRow("SUPPORTED CPU ABIs", deviceStats.supportedAbis)
                DiagnosticRow("TOTAL RAM", deviceStats.totalRam)
                DiagnosticRow("AVAILABLE RAM", deviceStats.availableRam)
                DiagnosticRow("FREE INTERNAL STORAGE", deviceStats.freeStorage)
                Surface(
                    color = PanelRaised,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { refreshKey++ },
                    border = BorderStroke(1.dp, Silver)
                ) {
                    Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text("REFRESH DEVICE DATA", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Text(
            "These values describe the device at the time this screen was last refreshed. Available memory and storage can change while apps are running.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

private data class DeviceDiagnostics(
    val androidVersion: String,
    val supportedAbis: String,
    val totalRam: String,
    val availableRam: String,
    val freeStorage: String
)

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(value, color = White, fontSize = 13.sp)
    }
}

private data class VersionProfile(val name: String, val version: String, val loader: String)

private fun loadVersionProfiles(context: Context): List<VersionProfile> {
    val raw = context.getSharedPreferences("zenyx_version_profiles", Context.MODE_PRIVATE)
        .getString("profiles", "[]") ?: "[]"
    return runCatching {
        val json = org.json.JSONArray(raw)
        List(json.length()) { index ->
            val item = json.getJSONObject(index)
            VersionProfile(item.getString("name"), item.getString("version"), item.getString("loader"))
        }
    }.getOrDefault(emptyList())
}

private fun saveVersionProfiles(context: Context, profiles: List<VersionProfile>, selected: String) {
    val json = org.json.JSONArray()
    profiles.forEach { profile ->
        json.put(org.json.JSONObject().put("name", profile.name).put("version", profile.version).put("loader", profile.loader))
    }
    context.getSharedPreferences("zenyx_version_profiles", Context.MODE_PRIVATE).edit()
        .putString("profiles", json.toString())
        .putString("selected", selected)
        .apply()
}

@Composable
private fun VersionProfilesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("zenyx_version_profiles", Context.MODE_PRIVATE)
    }
    var profiles by remember(context) { mutableStateOf(loadVersionProfiles(context)) }
    var selected by remember(preferences) { mutableStateOf(preferences.getString("selected", "").orEmpty()) }
    var name by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("1.21.4") }
    var loader by remember { mutableStateOf("Vanilla") }
    var message by remember { mutableStateOf("") }

    var versionOptions by remember { mutableStateOf(listOf("1.21.4", "1.21.1", "1.20.6", "1.20.4", "1.20.1", "1.19.4", "1.18.2", "1.16.5")) }
    var versionStatus by remember { mutableStateOf("Loading official Minecraft version list…") }
    var refreshVersions by remember { mutableStateOf(0) }
    val loaderOptions = listOf("Vanilla", "Fabric", "Forge", "NeoForge", "Quilt")

    LaunchedEffect(refreshVersions) {
        versionStatus = "Loading official Minecraft version list…"
        runCatching { fetchMinecraftVersionOptions() }
            .onSuccess { versions ->
                if (versions.isNotEmpty()) {
                    versionOptions = versions
                    if (version !in versions) version = versions.first()
                    versionStatus = "Official version list updated · ${versions.size} versions shown"
                } else {
                    versionStatus = "Official list was empty. Using saved presets."
                }
            }
            .onFailure {
                versionStatus = "Couldn't reach Mojang right now. Saved version presets are available."
            }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("VERSION PROFILES", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Enter a profile name, then choose a Minecraft version and loader.", color = Muted, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("NEW PROFILE", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                OutlinedTextField(value = name, onValueChange = { name = it.take(24); message = "" },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Profile name") }, singleLine = true)
                OptionDropdown(
                    label = "MINECRAFT VERSION",
                    selected = version,
                    options = versionOptions,
                    onSelect = { version = it; message = "" }
                )
                Text(versionStatus, color = Muted, fontSize = 10.sp)
                Text(
                    "REFRESH OFFICIAL VERSION LIST",
                    color = Accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { refreshVersions++ }.padding(vertical = 6.dp)
                )
                OptionDropdown(
                    label = "MOD LOADER",
                    selected = loader,
                    options = loaderOptions,
                    onSelect = { loader = it; message = "" }
                )
                if (message.isNotBlank()) Text(message, color = Color(0xFFFFB4AB), fontSize = 11.sp)
                Button(onClick = {
                    when {
                        !VersionProfileRules.isValidName(name) -> message = "Use 3–24 letters, numbers, spaces, _ or -."
                        profiles.any { it.name.equals(name.trim(), ignoreCase = true) } -> message = "A profile with this name already exists."
                        else -> {
                            val profile = VersionProfile(name.trim(), version, loader)
                            profiles = profiles + profile
                            selected = profile.name
                            saveVersionProfiles(context, profiles, selected)
                            name = ""
                            message = ""
                        }
                    }
                }, enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background,
                        disabledContainerColor = PanelRaised, disabledContentColor = Muted)) {
                    Text("SAVE PROFILE")
                }
            }
        }
        Text("SAVED CONFIGURATIONS · ${profiles.size}", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (profiles.isEmpty()) Text("No version profiles saved yet.", color = Muted, fontSize = 12.sp)
        profiles.forEach { profile ->
            Surface(color = if (selected == profile.name) PanelRaised else Panel,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, if (selected == profile.name) Silver else Border)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(profile.name, color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Minecraft ${profile.version}  ·  ${profile.loader}", color = Muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            selected = profile.name
                            saveVersionProfiles(context, profiles, selected)
                        }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background)) {
                            Text(if (selected == profile.name) "SELECTED" else "SELECT")
                        }
                        Button(onClick = {
                            profiles = profiles.filterNot { it.name == profile.name }
                            if (selected == profile.name) selected = profiles.firstOrNull()?.name.orEmpty()
                            saveVersionProfiles(context, profiles, selected)
                        }, colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)) {
                            Text("REMOVE")
                        }
                    }
                }
            }
        }
        Text("Version and loader are selectable presets. These are saved launcher configurations only; downloads, loader installation, game directories and launching are not connected yet.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun OptionDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Surface(
            color = PanelRaised,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            border = BorderStroke(1.dp, Border)
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(selected, color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Default.Tune, contentDescription = "Choose ${label.lowercase()}", tint = Muted)
            }
        }
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable

private suspend fun fetchMinecraftVersionOptions(): List<String> = withContext(Dispatchers.IO) {
    val connection = (URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
        .openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 10000
        setRequestProperty("Accept", "application/json")
    }
    try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val manifest = org.json.JSONObject(body)
        val versions = manifest.getJSONArray("versions")
        val releases = mutableListOf<String>()
        val snapshots = mutableListOf<String>()
        for (index in 0 until versions.length()) {
            val item = versions.getJSONObject(index)
            val id = item.getString("id")
            when (item.getString("type")) {
                "release" -> if (releases.size < 30) releases += id
                "snapshot" -> if (snapshots.size < 10) snapshots += id
            }
            if (releases.size >= 30 && snapshots.size >= 10) break
        }
        (releases + snapshots).distinct()
    } finally {
        connection.disconnect()
    }
}


@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity
    val window = activity?.window
    val preferences = remember(context) {
        context.getSharedPreferences("zenyx_settings", Context.MODE_PRIVATE)
    }
    var keepScreenAwake by remember(preferences) {
        mutableStateOf(preferences.getBoolean("keep_screen_awake", false))
    }
    var showClearDataDialog by remember { mutableStateOf(false) }

    androidx.compose.runtime.DisposableEffect(window, keepScreenAwake) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        val wasEnabled = window?.let { it.attributes.flags and flag != 0 } ?: false
        if (keepScreenAwake) window?.addFlags(flag) else window?.clearFlags(flag)
        onDispose {
            if (wasEnabled) window?.addFlags(flag) else window?.clearFlags(flag)
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("SETTINGS", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Control launcher behavior on this device.", color = Muted, fontSize = 12.sp)

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Row(
                Modifier.fillMaxWidth().clickable {
                    keepScreenAwake = !keepScreenAwake
                    preferences.edit().putBoolean("keep_screen_awake", keepScreenAwake).apply()
                }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("KEEP SCREEN AWAKE", color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Prevent the display from sleeping while ZENYX is open.", color = Muted, fontSize = 11.sp)
                }
                Switch(
                    checked = keepScreenAwake,
                    onCheckedChange = {
                        keepScreenAwake = it
                        preferences.edit().putBoolean("keep_screen_awake", it).apply()
                    }
                )
            }
        }

        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LOCAL DATA", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("Remove saved launcher profiles and server bookmarks from this device.", color = Muted, fontSize = 11.sp)
                Button(
                    onClick = { showClearDataDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PanelRaised, contentColor = White)
                ) {
                    Text("CLEAR LOCAL LAUNCHER DATA")
                }
                Text("This does not uninstall ZENYX or delete Minecraft worlds and files owned by the official Minecraft app.", color = Muted, fontSize = 10.sp)
            }
        }

        Text("More graphics, controls, account and game settings will become available when the Java engine is integrated.", color = Muted, fontSize = 11.sp)
    }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text("Clear local launcher data?") },
            text = { Text("This removes the local profile, saved version configurations and server bookmarks from ZENYX on this device. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    listOf("zenyx_local_profile", "zenyx_version_profiles", "zenyx_server_bookmarks")
                        .forEach { name -> context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply() }
                    showClearDataDialog = false
                    android.widget.Toast.makeText(context, "Local launcher data cleared.", Toast.LENGTH_SHORT).show()
                }) { Text("CLEAR DATA") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) { Text("CANCEL") }
            }
        )
    }
}

@Composable
private fun FeatureScreen(
    title: String,
    description: String,
    onUnavailable: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title.uppercase(), color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, fontSize = 13.sp)
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, Border),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("FOUNDATION SCREEN", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(8.dp))
                Text("This section has navigation in place. Its game and cloud services still need implementation.", color = White, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Text("VIEW DEVELOPMENT STATUS  →", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onUnavailable(title) })
            }
        }
    }
}
