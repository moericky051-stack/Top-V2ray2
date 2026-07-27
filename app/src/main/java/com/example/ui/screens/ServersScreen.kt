package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ServerEntity
import com.example.model.VlessConfig
import com.example.parser.VlessParser
import com.example.ui.components.CountryFlagView
import com.example.ui.components.GlassCard
import com.example.ui.components.LatencyBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.VpnViewModel
import com.example.util.QrCodeUtils

@Composable
fun ServersScreen(
    viewModel: VpnViewModel,
    allServers: List<ServerEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedProtocolFilter by remember { mutableStateOf("ALL") }

    var showAddDialog by remember { mutableStateOf(false) }
    var qrDialogServer by remember { mutableStateOf<ServerEntity?>(null) }

    val filteredServers = remember(allServers, searchQuery, selectedProtocolFilter) {
        allServers.filter { server ->
            val matchesSearch = server.name.contains(searchQuery, ignoreCase = true) ||
                    server.vlessUrl.contains(searchQuery, ignoreCase = true)

            val parsed = VlessParser.parse(server.vlessUrl)
            val transport = parsed?.transport?.uppercase() ?: "TCP"

            val matchesProtocol = when (selectedProtocolFilter) {
                "WS" -> transport == "WS"
                "GRPC" -> transport == "GRPC"
                "TCP" -> transport == "TCP"
                else -> true
            }

            matchesSearch && matchesProtocol
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VpnCanvas)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            text = "VLESS Servers",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Ping All Button
                        IconButton(
                            onClick = { viewModel.pingAllServers() },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(VpnSurface)
                                .testTag("ping_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Ping All",
                                tint = CyanNeon
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Add Server Button
                        IconButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CyanNeon)
                                .testTag("add_server_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Server",
                                tint = VpnCanvas
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search servers...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = VpnSurface,
                        unfocusedContainerColor = VpnSurface,
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = VpnBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Protocol Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "WS", "GRPC", "TCP").forEach { filter ->
                        val isSelected = selectedProtocolFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) CyanNeon else VpnSurface)
                                .border(1.dp, if (isSelected) CyanNeon else VpnBorder, RoundedCornerShape(16.dp))
                                .clickable { selectedProtocolFilter = filter }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = filter,
                                color = if (isSelected) VpnCanvas else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        },
        containerColor = VpnCanvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredServers, key = { it.id }) { server ->
                ServerListItem(
                    server = server,
                    onSelect = { viewModel.selectDefaultServer(server.id) },
                    onPing = { viewModel.pingServer(server) },
                    onCopyUrl = {
                        clipboardManager.setText(AnnotatedString(server.vlessUrl))
                        Toast.makeText(context, "VLESS URL copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onShowQr = { qrDialogServer = server },
                    onDelete = { viewModel.deleteServer(server.id) }
                )
            }
        }
    }

    // Add Server Dialog Modal
    if (showAddDialog) {
        AddServerDialog(
            onDismiss = { showAddDialog = false },
            onImportUrl = { url ->
                val success = viewModel.importVlessUrl(url)
                if (success) {
                    Toast.makeText(context, "Server imported successfully!", Toast.LENGTH_SHORT).show()
                    showAddDialog = false
                } else {
                    Toast.makeText(context, "Invalid VLESS URL format", Toast.LENGTH_SHORT).show()
                }
            },
            onSaveManual = { config ->
                val success = viewModel.addManualConfig(config)
                if (success) {
                    Toast.makeText(context, "Server created successfully!", Toast.LENGTH_SHORT).show()
                    showAddDialog = false
                } else {
                    Toast.makeText(context, "Error saving manual configuration", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // QR Code Share Dialog
    qrDialogServer?.let { server ->
        QrShareDialog(
            server = server,
            onDismiss = { qrDialogServer = null }
        )
    }
}

@Composable
private fun ServerListItem(
    server: ServerEntity,
    onSelect: () -> Unit,
    onPing: () -> Unit,
    onCopyUrl: () -> Unit,
    onShowQr: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val parsed = remember(server.vlessUrl) { VlessParser.parse(server.vlessUrl) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = server.isDefault,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = CyanNeon,
                        unselectedColor = TextMuted
                    )
                )

                Spacer(modifier = Modifier.width(6.dp))

                CountryFlagView(countryCode = server.countryCode, size = 36.dp)

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = server.name,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${parsed?.address ?: "Server"}:${parsed?.port ?: 443}",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BlueElectric.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = (parsed?.transport ?: "TCP").uppercase(),
                                color = BlueElectric,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                LatencyBadge(
                    pingMs = server.pingMs,
                    onRefresh = onPing
                )

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = TextSecondary
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(VpnSurface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Copy VLESS Link", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, tint = CyanNeon) },
                            onClick = {
                                showMenu = false
                                onCopyUrl()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("View QR Code", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null, tint = BlueElectric) },
                            onClick = {
                                showMenu = false
                                onShowQr()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Server", color = RedDisconnect) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RedDisconnect) },
                            onClick = {
                                showMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddServerDialog(
    onDismiss: () -> Unit,
    onImportUrl: (String) -> Unit,
    onSaveManual: (VlessConfig) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var vlessInput by remember { mutableStateOf("") }

    // Manual Form states
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("443") }
    var uuid by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("ws") }
    var security by remember { mutableStateOf("tls") }
    var path by remember { mutableStateOf("/vless") }
    var sni by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VpnSurface,
        title = {
            Text("Add VLESS Server", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = VpnSurfaceVariant,
                    contentColor = CyanNeon
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Import URL", color = if (selectedTab == 0) CyanNeon else TextSecondary) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Manual", color = if (selectedTab == 1) CyanNeon else TextSecondary) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedTab == 0) {
                    OutlinedTextField(
                        value = vlessInput,
                        onValueChange = { vlessInput = it },
                        label = { Text("VLESS Link (vless://...)") },
                        placeholder = { Text("vless://uuid@host:443?type=ws&security=tls...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = VpnBorder
                        ),
                        maxLines = 4
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Server Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Host / IP Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = port,
                                onValueChange = { port = it },
                                label = { Text("Port") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = transport,
                                onValueChange = { transport = it },
                                label = { Text("Transport (ws/grpc/tcp)") },
                                modifier = Modifier.weight(1.5f),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = uuid,
                            onValueChange = { uuid = it },
                            label = { Text("UUID") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = path,
                            onValueChange = { path = it },
                            label = { Text("Path / ServiceName") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = sni,
                            onValueChange = { sni = it },
                            label = { Text("SNI / Host Header") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedTab == 0) {
                        if (vlessInput.isNotBlank()) onImportUrl(vlessInput.trim())
                    } else {
                        if (address.isNotBlank() && uuid.isNotBlank()) {
                            val config = VlessConfig(
                                id = uuid.trim(),
                                remark = if (name.isNotBlank()) name.trim() else address.trim(),
                                address = address.trim(),
                                port = port.toIntOrNull() ?: 443,
                                transport = transport.trim().lowercase(),
                                security = security.trim().lowercase(),
                                path = path.trim(),
                                serviceName = path.trim(),
                                sni = sni.trim(),
                                host = sni.trim()
                            )
                            onSaveManual(config)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = VpnCanvas)
            ) {
                Text("Save Server", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun QrShareDialog(
    server: ServerEntity,
    onDismiss: () -> Unit
) {
    val bitmap = remember(server.vlessUrl) {
        QrCodeUtils.generateQrCodeBitmap(server.vlessUrl, 400, 400)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VpnSurface,
        title = {
            Text(server.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(com.example.ui.theme.TextPrimary)
                        .padding(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Scan this QR Code to import VLESS server", color = TextSecondary, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanNeon, contentColor = VpnCanvas)
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}
