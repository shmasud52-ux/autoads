package com.shmasud52.autoads

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoAdsApp() }
    }
}

private val Ink = Color(0xFF101820)
private val Mint = Color(0xFF74E0C1)
private val Panel = Color(0xFF1B2933)

@Composable
private fun AutoAdsApp() {
    var autoAds by rememberSaveable { mutableStateOf(false) }
    var selectedNetwork by rememberSaveable { mutableStateOf("Not configured") }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint,
        secondary = Color(0xFF8BC8FF),
        background = Ink,
        surface = Panel,
        onPrimary = Ink,
        onBackground = Color(0xFFF2F7F7),
        onSurface = Color(0xFFF2F7F7)
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier.fillMaxSize().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(Modifier.height(10.dp))
                Text("AUTO ADS", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Ads, on your terms.", fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("Manage ad providers and playback rules from one place.", color = Color(0xFFACBBC3))

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("Auto ads workflow", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                                Text("Foreground only", color = Color(0xFFACBBC3), fontSize = 13.sp)
                            }
                            Switch(checked = autoAds, onCheckedChange = { autoAds = it })
                        }
                        Text(
                            if (autoAds) "Workflow enabled for testing. No ad will show until a provider is configured."
                            else "Currently paused. Turn on to enable the workflow after setup.",
                            color = Color(0xFFACBBC3), fontSize = 13.sp
                        )
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ad network", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text(selectedNetwork, color = Color(0xFFACBBC3))
                        OutlinedButton(onClick = { selectedNetwork = "Provider setup coming in Phase 2" }) {
                            Text("Configure provider")
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Workflow preview", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text("App opens → Provider checks → Ad is requested → SDK-controlled close / return", color = Color(0xFFACBBC3), fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("PHASE 1 • APP FOUNDATION", color = Mint, fontSize = 11.sp, letterSpacing = 1.5.sp)
            }
        }
    }
}
