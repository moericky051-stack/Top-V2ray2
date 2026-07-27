package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.VpnViewModel
import com.example.util.AdMobManager

@Composable
fun SettingsScreen(
    viewModel: VpnViewModel,
    onBack: () -> Unit,
    onNavigateToSplitTunneling: () -> Unit
) {
    val context = LocalContext.current
    val currentSettings by viewModel.appSettings.collectAsState()

    var autoReconnect by remember(currentSettings) { mutableStateOf(currentSettings.autoReconnect) }
    var startOnBoot by remember(currentSettings) { mutableStateOf(currentSettings.startOnBoot) }
    var primaryDns by remember(currentSettings) { mutableStateOf(currentSettings.primaryDns) }
    var secondaryDns by remember(currentSettings) { mutableStateOf(currentSettings.secondaryDns) }
    var adMobEnabled by remember(currentSettings) { mutableStateOf(currentSettings.adMobEnabled) }

    val scrollState = rememberScrollState()

    fun save() {
        val updated = currentSettings.copy(
            autoReconnect = autoReconnect,
            startOnBoot = startOnBoot,
            primaryDns = primaryDns.trim(),
            secondaryDns = secondaryDns.trim(),
            adMobEnabled = adMobEnabled
        )
        viewModel.updateSettings(updated)
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VpnCanvas)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(VpnSurface)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "VPN Settings",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        containerColor = VpnCanvas
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Section 1: Tunneling & Automation
            Text("TUNNEL & CONNECTION", color = CyanNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Auto Reconnect", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Reconnect automatically if tunnel drops", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = autoReconnect,
                            onCheckedChange = {
                                autoReconnect = it
                                save()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VpnCanvas,
                                checkedTrackColor = CyanNeon
                            ),
                            modifier = Modifier.testTag("auto_reconnect_switch")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = VpnBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Start on Boot", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Start VPN when device reboots", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = startOnBoot,
                            onCheckedChange = {
                                startOnBoot = it
                                save()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VpnCanvas,
                                checkedTrackColor = CyanNeon
                            ),
                            modifier = Modifier.testTag("start_on_boot_switch")
                        )
                    }
                }
            }

            // Section 2: DNS Settings
            Text("DNS RESOLUTION", color = CyanNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = primaryDns,
                        onValueChange = {
                            primaryDns = it
                            save()
                        },
                        label = { Text("Primary DNS") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = VpnBorder
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = secondaryDns,
                        onValueChange = {
                            secondaryDns = it
                            save()
                        },
                        label = { Text("Secondary DNS") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = VpnBorder
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Quick DNS Providers:", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DnsChip("Cloudflare", "1.1.1.1", "1.0.0.1") { p, s ->
                            primaryDns = p
                            secondaryDns = s
                            save()
                        }
                        DnsChip("Google", "8.8.8.8", "8.8.4.4") { p, s ->
                            primaryDns = p
                            secondaryDns = s
                            save()
                        }
                        DnsChip("AdGuard", "94.140.14.14", "94.140.15.15") { p, s ->
                            primaryDns = p
                            secondaryDns = s
                            save()
                        }
                    }
                }
            }

            // Section 3: Split Tunneling
            Text("SPLIT TUNNELING", color = CyanNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("split_tunneling_card"),
                onClick = onNavigateToSplitTunneling
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("App Bypass & Routing", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (currentSettings.splitTunnelEnabled) "Enabled (${currentSettings.selectedPackages.size} apps configured)" else "Disabled (All traffic routed)",
                            color = if (currentSettings.splitTunnelEnabled) CyanNeon else TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Split Tunneling",
                        tint = TextSecondary
                    )
                }
            }

            // Section 4: Local Inbound Proxy
            Text("INBOUND PROXY PORTS", color = CyanNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SOCKS5 Proxy", color = TextSecondary, fontSize = 11.sp)
                        Text("127.0.0.1:10808", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(VpnBorder)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("HTTP Proxy", color = TextSecondary, fontSize = 11.sp)
                        Text("127.0.0.1:10809", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Section 5: AdMob & Account
            Text("ADS & SUBSCRIPTION", color = CyanNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Enable Ads Integration", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("AdMob Banner & Rewarded Ads", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = adMobEnabled,
                            onCheckedChange = {
                                adMobEnabled = it
                                save()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VpnCanvas,
                                checkedTrackColor = CyanNeon
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            AdMobManager.showRewardedAd(
                                context = context,
                                onRewarded = {
                                    Toast.makeText(context, "Ad Reward Granted! VIP Speed Unlocked.", Toast.LENGTH_SHORT).show()
                                },
                                onDismissed = {}
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VpnSurfaceVariant, contentColor = CyanNeon),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Watch Rewarded Ad (Test)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DnsChip(
    label: String,
    primary: String,
    secondary: String,
    onSelect: (String, String) -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(VpnSurfaceVariant)
            .border(1.dp, VpnBorder, RoundedCornerShape(12.dp))
            .clickable { onSelect(primary, secondary) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
