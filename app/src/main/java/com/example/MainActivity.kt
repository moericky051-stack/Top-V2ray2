package com.example

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplitTunnelingScreen
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TopV2RayVPNTheme
import com.example.ui.theme.VpnBorder
import com.example.ui.theme.VpnCanvas
import com.example.ui.theme.VpnSurface
import com.example.ui.viewmodel.VpnViewModel
import com.example.util.AdMobManager

class MainActivity : ComponentActivity() {

    private val viewModel: VpnViewModel by viewModels()

    private var pendingServerToConnect: com.example.model.ServerEntity? = null

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val servers = viewModel.allServers.value
        val selected = pendingServerToConnect ?: servers.firstOrNull { it.isDefault } ?: servers.firstOrNull()
        viewModel.toggleVpn(this, selected)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AdMobManager.initialize(this)
        requestNotificationPermission()

        setContent {
            TopV2RayVPNTheme {
                val navController = rememberNavController()
                val allServers by viewModel.allServers.collectAsState()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VpnCanvas),
                    bottomBar = {
                        if (currentRoute == "home" || currentRoute == "servers" || currentRoute == "settings") {
                            NavigationBar(
                                containerColor = VpnSurface,
                                tonalElevation = 0.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentRoute == "home",
                                    onClick = {
                                        if (currentRoute != "home") {
                                            navController.navigate("home") {
                                                popUpTo("home") { inclusive = true }
                                            }
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanNeon,
                                        selectedTextColor = CyanNeon,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = VpnSurface
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "servers",
                                    onClick = {
                                        if (currentRoute != "servers") {
                                            navController.navigate("servers")
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Dns, contentDescription = "Servers") },
                                    label = { Text("Servers", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanNeon,
                                        selectedTextColor = CyanNeon,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = VpnSurface
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "settings",
                                    onClick = {
                                        if (currentRoute != "settings") {
                                            navController.navigate("settings")
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CyanNeon,
                                        selectedTextColor = CyanNeon,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = VpnSurface
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                allServers = allServers,
                                onNavigateToServers = { navController.navigate("servers") },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("servers") {
                            ServersScreen(
                                viewModel = viewModel,
                                allServers = allServers,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateToSplitTunneling = { navController.navigate("split_tunneling") }
                            )
                        }

                        composable("split_tunneling") {
                            SplitTunnelingScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    fun prepareAndStartVpn(targetServer: com.example.model.ServerEntity? = null) {
        val servers = viewModel.allServers.value
        val selected = targetServer ?: servers.firstOrNull { it.isDefault } ?: servers.firstOrNull()

        if (viewModel.vpnState.value == com.example.model.VpnState.CONNECTED || viewModel.vpnState.value == com.example.model.VpnState.CONNECTING) {
            viewModel.toggleVpn(this, selected)
            return
        }

        pendingServerToConnect = selected
        val intent = VpnService.prepare(this)
        if (intent != null) {
            try {
                vpnPermissionLauncher.launch(intent)
            } catch (e: Exception) {
                viewModel.toggleVpn(this, selected)
            }
        } else {
            viewModel.toggleVpn(this, selected)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }
    }
}

