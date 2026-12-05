package com.zenyx.launcher

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.widget.Toast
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
                "Versions" -> FeatureScreen("Versions", "Install and manage separate Minecraft versions.", onUnavailable, Modifier.padding(innerPadding))
                "Downloads" -> FeatureScreen("Downloads", "Your download queue and progress will appear here.", onUnavailable, Modifier.padding(innerPadding))
                "Mods" -> FeatureScreen("Mod Manager", "Manage compatible mods, loaders and dependencies.", onUnavailable, Modifier.padding(innerPadding))
                "Settings" -> FeatureScreen("Settings", "Launcher, graphics, controls and account preferences.", onUnavailable, Modifier.padding(innerPadding))
                "Accounts" -> AccountsScreen(onUnavailable, Modifier.padding(innerPadding))
                "Pocket Edition" -> PocketEditionScreen(Modifier.padding(innerPadding))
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
            MetricCard("PROFILES", "0", Modifier.weight(1f))
            MetricCard("DOWNLOADS", "0", Modifier.weight(1f))
            MetricCard("MODS", "0", Modifier.weight(1f))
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
                Text("No game profiles yet", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Installed versions and profiles will appear here when the Java engine is connected.", color = Muted, fontSize = 11.sp)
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
