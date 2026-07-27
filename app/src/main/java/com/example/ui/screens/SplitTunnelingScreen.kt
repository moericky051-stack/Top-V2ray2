package com.example.ui.screens

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.VpnViewModel

data class AppInfoItem(
    val packageName: String,
    val appName: String
)

@Composable
fun SplitTunnelingScreen(
    viewModel: VpnViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentSettings by viewModel.appSettings.collectAsState()

    var enabled by remember(currentSettings) { mutableStateOf(currentSettings.splitTunnelEnabled) }
    var mode by remember(currentSettings) { mutableStateOf(currentSettings.splitTunnelMode) }
    var selectedPkgs by remember(currentSettings) { mutableStateOf(currentSettings.selectedPackages.toMutableSet()) }

    var searchQuery by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf<List<AppInfoItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || it.packageName.contains("chrome") || it.packageName.contains("youtube") }
            .map {
                AppInfoItem(
                    packageName = it.packageName,
                    appName = pm.getApplicationLabel(it).toString()
                )
            }
            .sortedBy { it.appName }

        installedApps = if (packages.isNotEmpty()) packages else listOf(
            AppInfoItem("com.android.chrome", "Google Chrome"),
            AppInfoItem("com.google.android.youtube", "YouTube"),
            AppInfoItem("com.telegram.messenger", "Telegram"),
            AppInfoItem("com.whatsapp", "WhatsApp"),
            AppInfoItem("com.instagram.android", "Instagram")
        )
    }

    fun save() {
        val updated = currentSettings.copy(
            splitTunnelEnabled = enabled,
            splitTunnelMode = mode,
            selectedPackages = selectedPkgs
        )
        viewModel.updateSettings(updated)
    }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
        }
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
                    text = "Split Tunneling",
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
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Enable Split Tunneling", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Select specific apps for VPN routing", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = {
                                enabled = it
                                save()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VpnCanvas,
                                checkedTrackColor = CyanNeon
                            )
                        )
                    }

                    if (enabled) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = VpnBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = mode == "BYPASS",
                                onClick = {
                                    mode = "BYPASS"
                                    save()
                                },
                                label = { Text("Bypass Selected Apps") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanNeon,
                                    selectedLabelColor = VpnCanvas,
                                    containerColor = VpnSurfaceVariant,
                                    labelColor = TextSecondary
                                )
                            )
                            FilterChip(
                                selected = mode == "ONLY_SELECTED",
                                onClick = {
                                    mode = "ONLY_SELECTED"
                                    save()
                                },
                                label = { Text("Route Only Selected") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanNeon,
                                    selectedLabelColor = VpnCanvas,
                                    containerColor = VpnSurfaceVariant,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (enabled) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search installed apps...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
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

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isChecked = selectedPkgs.contains(app.packageName)
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (isChecked) {
                                    selectedPkgs.remove(app.packageName)
                                } else {
                                    selectedPkgs.add(app.packageName)
                                }
                                save()
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.appName, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(app.packageName, color = TextMuted, fontSize = 11.sp)
                                }
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            selectedPkgs.add(app.packageName)
                                        } else {
                                            selectedPkgs.remove(app.packageName)
                                        }
                                        save()
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CyanNeon,
                                        checkmarkColor = VpnCanvas,
                                        uncheckedColor = TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
