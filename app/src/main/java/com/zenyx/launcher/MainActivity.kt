package com.zenyx.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080D0A)
private val Surface = Color(0xFF111A14)
private val Accent = Color(0xFF75E39A)
private val Muted = Color(0xFF9BA99F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ZenyxApp() }
    }
}

@Composable
private fun ZenyxApp() {
    var selected by remember { mutableStateOf("Home") }
    val tabs = listOf("Home", "Versions", "Downloads", "Settings")
    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = Surface, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(containerColor = Surface, contentColor = Accent) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Text(when (tab) { "Home" -> "⌂"; "Versions" -> "▤"; "Downloads" -> "↓"; else -> "⚙" }, fontSize = 20.sp) },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Background).padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("ZENYX", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(when (selected) {
                        "Home" -> "Your Minecraft,\nyour way."
                        "Versions" -> "Game versions"
                        "Downloads" -> "Download manager"
                        else -> "Launcher settings"
                    }, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp)
                    Text("ANDROID JAVA LAUNCHER", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(if (selected == "Home") "READY FOR SETUP" else selected.uppercase(), color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                when (selected) {
                                    "Home" -> "Your launcher workspace is ready. Minecraft runtime integration is the next development milestone."
                                    "Versions" -> "Version browsing and installation are coming in a later milestone."
                                    "Downloads" -> "Your download queue will appear here once the download engine is connected."
                                    else -> "Device options and launcher preferences will live here."
                                }, color = Muted, fontSize = 14.sp, lineHeight = 21.sp
                            )
                            if (selected == "Home") {
                                Button(onClick = { selected = "Versions" }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Background), modifier = Modifier.fillMaxWidth()) {
                                    Text("EXPLORE VERSIONS", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("PROJECT STATUS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    StatusRow("Launcher interface", "Included")
                    StatusRow("Minecraft runtime", "Not integrated yet")
                    StatusRow("Microsoft sign-in", "Not integrated yet")
                }
                item {
                    Text("ZENYX is an independent launcher project. Minecraft assets and account services are not bundled.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(name: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = Color.White, fontSize = 13.sp)
        Text(status, color = Muted, fontSize = 11.sp)
    }
}
