package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ServerEntity
import com.example.model.VpnState
import com.example.ui.components.AdBannerView
import com.example.ui.components.CountryFlagView
import com.example.ui.components.GlassCard
import com.example.ui.components.LatencyBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.VpnViewModel
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: VpnViewModel,
    allServers: List<ServerEntity>,
    onNavigateToServers: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val vpnState by viewModel.vpnState.collectAsState()
    val trafficStats by viewModel.trafficStats.collectAsState()
    val activeServerName by viewModel.activeServerName.collectAsState()

    val selectedServer = remember(allServers) {
        allServers.firstOrNull { it.isDefault } ?: allServers.firstOrNull()
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VpnCanvas)
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(CyanNeon, BlueElectric)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Logo",
                        tint = VpnCanvas,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Top V2Ray",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "VLESS Ultra Engine",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // VIP Subscription Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GoldPing.copy(alpha = 0.15f))
                        .border(1.dp, GoldPing.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "VIP",
                            tint = GoldPing,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "VIP PRO",
                            color = GoldPing,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(VpnSurface)
                        .testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Connection State Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(
                    when (vpnState) {
                        VpnState.CONNECTED -> GreenEmerald.copy(alpha = 0.15f)
                        VpnState.CONNECTING -> CyanNeon.copy(alpha = 0.15f)
                        VpnState.ERROR -> RedDisconnect.copy(alpha = 0.15f)
                        else -> VpnSurface
                    }
                )
                .border(
                    1.dp,
                    when (vpnState) {
                        VpnState.CONNECTED -> GreenEmerald
                        VpnState.CONNECTING -> CyanNeon
                        VpnState.ERROR -> RedDisconnect
                        else -> VpnBorder
                    },
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (vpnState) {
                                VpnState.CONNECTED -> GreenEmerald
                                VpnState.CONNECTING -> CyanNeon
                                VpnState.ERROR -> RedDisconnect
                                else -> TextMuted
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (vpnState) {
                        VpnState.CONNECTED -> "CONNECTED • SECURE TUNNEL"
                        VpnState.CONNECTING -> "CONNECTING TO VLESS..."
                        VpnState.DISCONNECTING -> "DISCONNECTING..."
                        VpnState.ERROR -> "CONNECTION FAILED"
                        else -> "DISCONNECTED"
                    },
                    color = when (vpnState) {
                        VpnState.CONNECTED -> GreenEmerald
                        VpnState.CONNECTING -> CyanNeon
                        VpnState.ERROR -> RedDisconnect
                        else -> TextSecondary
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Big Animated Glowing Connect Button
        ConnectPowerButton(
            vpnState = vpnState,
            onClick = {
                val activity = context as? com.example.MainActivity
                if (activity != null) {
                    activity.prepareAndStartVpn(selectedServer)
                } else {
                    viewModel.toggleVpn(context, selectedServer)
                }
            }
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Live Upload / Download Speed Gauge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyanNeon.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Download",
                            tint = CyanNeon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Download",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = formatSpeed(trafficStats.downloadSpeedBps),
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            GlassCard(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BlueElectric.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Upload",
                            tint = BlueElectric,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Upload",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = formatSpeed(trafficStats.uploadSpeedBps),
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Current Server Selector Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("server_select_card"),
            onClick = onNavigateToServers
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CountryFlagView(
                        countryCode = selectedServer?.countryCode ?: "US",
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = selectedServer?.name ?: "No Server Selected",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "VLESS • TLS",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LatencyBadge(
                                pingMs = selectedServer?.pingMs ?: -1,
                                onRefresh = {
                                    if (selectedServer != null) {
                                        viewModel.pingServer(selectedServer)
                                    }
                                }
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select Server",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Session Traffic Stats
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Session Usage",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatBytes(trafficStats.totalRxBytes + trafficStats.totalTxBytes),
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(VpnBorder)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Duration",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDuration(trafficStats.durationSeconds),
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Ad Banner
        AdBannerView()

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ConnectPowerButton(
    vpnState: VpnState,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scalePulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (vpnState == VpnState.CONNECTED) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scalePulse"
    )

    val buttonColor = when (vpnState) {
        VpnState.CONNECTED -> GreenEmerald
        VpnState.CONNECTING -> CyanNeon
        VpnState.ERROR -> RedDisconnect
        else -> VpnSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.testTag("connect_button_container")
    ) {
        // Outer Glowing Pulse Ring
        Box(
            modifier = Modifier
                .size(170.dp)
                .scale(scalePulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            buttonColor.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Middle Border Ring
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .border(2.dp, buttonColor, CircleShape)
                .background(VpnSurface),
            contentAlignment = Alignment.Center
        ) {
            // Main Power Button
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (vpnState == VpnState.CONNECTED) {
                                listOf(GreenEmerald, Color(0xFF00B0FF))
                            } else if (vpnState == VpnState.CONNECTING) {
                                listOf(CyanNeon, BlueElectric)
                            } else {
                                listOf(VpnSurfaceVariant, VpnBorder)
                            }
                        )
                    )
                    .clickable { onClick() }
                    .testTag("connect_power_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Connect Toggle",
                    tint = if (vpnState == VpnState.CONNECTED || vpnState == VpnState.CONNECTING) VpnCanvas else TextPrimary,
                    modifier = Modifier.size(52.dp)
                )
            }
        }
    }
}

private fun formatSpeed(bytesPerSec: Long): String {
    if (bytesPerSec <= 0) return "0 B/s"
    val kbs = bytesPerSec / 1024.0
    val mbs = kbs / 1024.0
    return if (mbs >= 1.0) {
        String.format(Locale.US, "%.1f MB/s", mbs)
    } else {
        String.format(Locale.US, "%.0f KB/s", kbs)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 MB"
    val mbs = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mbs)
}

private fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
