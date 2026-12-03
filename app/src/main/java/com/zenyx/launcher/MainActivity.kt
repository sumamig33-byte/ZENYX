package com.zenyx.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF09090F)
private val Panel = Color(0xFF151420)
private val Purple = Color(0xFF9B7BFF)
private val Muted = Color(0xFFAAA6BC)
private val White = Color(0xFFF7F5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ZenyxHome()
            }
        }
    }
}

@Composable
private fun ZenyxHome() {
    var selected by remember { mutableStateOf("Java Edition") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Purple, RoundedCornerShape(12.dp))
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Text("Z", color = Background, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    }
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("ZENYX", color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("MINECRAFT LAUNCHER", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                }

                Spacer(Modifier.height(42.dp))
                Text("YOUR WORLD.", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("YOUR WAY.", color = Purple, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Choose an edition to continue.",
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(28.dp))
                EditionCard(
                    title = "Java Edition",
                    subtitle = "Desktop Minecraft on Android",
                    selected = selected == "Java Edition",
                    onClick = { selected = "Java Edition" }
                )
                Spacer(Modifier.height(12.dp))
                EditionCard(
                    title = "Pocket / Bedrock",
                    subtitle = "Open the official Minecraft app",
                    selected = selected == "Pocket / Bedrock",
                    onClick = { selected = "Pocket / Bedrock" }
                )
            }

            Column {
                Text(
                    "STARTER BUILD · GAME LAUNCHING NOT CONNECTED",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Purple, RoundedCornerShape(14.dp))
                        .clickable { }
                        .padding(vertical = 17.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("CONTINUE  ·  $selected", color = Background, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "ZENYX is an independent launcher project.",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun EditionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val stroke = if (selected) Purple else Color(0xFF302D3C)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .border(1.dp, stroke, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text(if (selected) "SELECTED" else "SELECT", color = if (selected) Purple else Muted, fontSize = 10.sp)
    }
}
