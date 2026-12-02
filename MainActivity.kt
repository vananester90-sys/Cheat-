package com.example.phantomstyledemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF141923)
private val Accent = Color(0xFF8B5CF6)
private val Muted = Color(0xFF8C96A8)
private val Green = Color(0xFF35D49A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("demo_license", MODE_PRIVATE)
        setContent {
            var token by remember { mutableStateOf("") }
            var activeUntil by remember { mutableLongStateOf(prefs.getLong("expires", 0L)) }
            var activeAlias by remember { mutableStateOf(prefs.getString("alias", "") ?: "") }
            var error by remember { mutableStateOf("") }
            var tab by remember { mutableStateOf(0) }
            val now = System.currentTimeMillis()
            val active = activeUntil > now

            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Column(Modifier.fillMaxSize().background(Bg)) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(38.dp).background(Accent, RoundedCornerShape(12.dp)), Alignment.Center) {
                            Text("P", fontSize = 23.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("PHANTOM", fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 2.sp)
                            Text("CONTROL CENTER  •  DEMO", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        }
                        Text("v1.0", color = Muted, fontSize = 12.sp)
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        TabChip("Dashboard", tab == 0) { tab = 0 }
                        Spacer(Modifier.width(8.dp))
                        TabChip("License", tab == 1) { tab = 1 }
                    }
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
                    ) {
                        if (tab == 0) {
                            CardPanel {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("SYSTEM STATUS", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                                        Spacer(Modifier.height(7.dp))
                                        Text(if (active) "LICENSE ACTIVE" else "ACTIVATION REQUIRED",
                                            fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(Modifier.size(12.dp).background(if (active) Green else Accent, RoundedCornerShape(50)))
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(if (active) "Key: $activeAlias" else "Activate a license to unlock this demo dashboard.",
                                    color = Muted, fontSize = 13.sp)
                                if (active) {
                                    val days = ((activeUntil - now) / 86_400_000L).coerceAtLeast(0)
                                    Spacer(Modifier.height(8.dp))
                                    Text("$days days remaining", color = Green, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text("FEATURE MODULES", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(10.dp))
                            FeatureCard("Overlay settings", "Demo controls and interface preferences", Icons.Default.Tune)
                            FeatureCard("Visual settings", "Theme, opacity and layout options", Icons.Default.Palette)
                            FeatureCard("About", "Standalone interface prototype", Icons.Default.Info)
                            Spacer(Modifier.height(10.dp))
                            Text("This is an independent UI demo. It does not connect to a game or modify another app.",
                                color = Muted, fontSize = 11.sp)
                        } else {
                            CardPanel {
                                Text("LICENSE ACTIVATION", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Enter one of your demo license keys.", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(18.dp))
                                BasicTextField(
                                    value = token, onValueChange = { token = it },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                                    modifier = Modifier.fillMaxWidth().background(Bg, RoundedCornerShape(10.dp)).padding(15.dp),
                                    decorationBox = { inner ->
                                        if (token.isEmpty()) Text("Enter activation key", color = Muted)
                                        inner()
                                    }
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val normalized = token.trim()
                                        if (normalized == "@krefaund" || normalized == "#crack") {
                                            val expiry = System.currentTimeMillis() + 999L * 24L * 60L * 60L * 1000L
                                            prefs.edit().putString("alias", normalized).putLong("expires", expiry).apply()
                                            activeAlias = normalized
                                            activeUntil = expiry
                                            error = ""
                                            token = ""
                                        } else error = "Unknown key. Use one of the configured demo keys."
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                                ) { Text("ACTIVATE FOR 999 DAYS", fontWeight = FontWeight.Bold) }
                                if (error.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(error, color = Color(0xFFFF7777), fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            CardPanel {
                                Text("CURRENT LICENSE", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(if (active) "Active • $activeAlias" else "Not activated",
                                    fontWeight = FontWeight.SemiBold)
                                if (active) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Valid until: ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(activeUntil))}",
                                        color = Muted, fontSize = 12.sp)
                                    TextButton(onClick = {
                                        prefs.edit().clear().apply()
                                        activeAlias = ""
                                        activeUntil = 0L
                                    }) { Text("Deactivate", color = Color(0xFFFF7777)) }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Prototype note: these demo keys are stored in the app and are not secure production credentials. For production, issue signed licenses from a server and keep the private signing key off-device.",
                                color = Muted, fontSize = 11.sp)
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().background(Panel).padding(14.dp),
                        horizontalArrangement = Arrangement.Center
                    ) { Text("INDEPENDENT DEMO BUILD  •  NOT THE ORIGINAL PHANTOM APP", color = Muted, fontSize = 9.sp, letterSpacing = 0.6.sp) }
                }
            }
        }
    }
}

@Composable
private fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.background(if (selected) Accent.copy(alpha = 0.22f) else Panel, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 11.dp)
    ) { Text(label, color = if (selected) Color.White else Muted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
}

@Composable
private fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(18.dp),
        content = content
    )
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp)
            .background(Panel, RoundedCornerShape(14.dp)).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).background(Accent.copy(alpha = 0.18f), RoundedCornerShape(11.dp)), Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Accent)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}
