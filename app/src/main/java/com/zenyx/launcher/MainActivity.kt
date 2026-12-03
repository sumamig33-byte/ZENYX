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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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

private val Background = Color(0xFF0B0A10)
private val Panel = Color(0xFF15131D)
private val Purple = Color(0xFFA184FF)
private val Muted = Color(0xFF9994A8)
private val White = Color(0xFFF7F5FC)
private val Border = Color(0xFF302C3B)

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
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Purple, RoundedCornerShape(13.dp))
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text("Z", color = Background, fontSize = 25.sp, fontWeight = FontWeight.Black)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("ZENYX", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("MINECRAFT LAUNCHER", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                }
            }

            Spacer(Modifier.height(38.dp))
            Text("CHOOSE YOUR", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text("EDITION.", color = Purple, fontSize = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))
            Text("One place for your Minecraft worlds.", color = Muted, fontSize = 13.sp)

            Spacer(Modifier.height(26.dp))
            EditionCard(
                title = "Java Edition",
                subtitle = "Play the desktop edition on Android",
                tag = "JAVA",
                selected = selected == "Java Edition",
                onClick = { selected = "Java Edition" }
            )
            Spacer(Modifier.height(12.dp))
            EditionCard(
                title = "Pocket / Bedrock",
                subtitle = "Open the official Minecraft app",
                tag = "BEDROCK",
                selected = selected == "Pocket / Bedrock",
                onClick = { selected = "Pocket / Bedrock" }
            )

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Purple, RoundedCornerShape(14.dp))
                    .padding(vertical = 17.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("COMING SOON", color = Background, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                "Game launching is still in development.",
                modifier = Modifier.fillMaxWidth(),
                color = Muted,
                fontSize = 11.sp
            )

            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ZENYX", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Text("PREVIEW BUILD", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun EditionCard(
    title: String,
    subtitle: String,
    tag: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val stroke = if (selected) Purple else Border
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(15.dp))
            .border(1.dp, stroke, RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            tag,
            color = if (selected) Purple else Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}
