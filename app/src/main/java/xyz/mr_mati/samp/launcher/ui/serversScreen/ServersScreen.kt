package xyz.mr_mati.samp.launcher.ui.serversScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import xyz.mr_mati.samp.launcher.data.db.ServerEntity
import xyz.mr_mati.samp.launcher.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServersScreen(
    serversList: List<ServerEntity>,
    pinnedServer: ServerEntity?,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onAddServer: (name: String, ip: String, port: Int, password: String) -> Unit,
    onUpdateServer: (id: Long, name: String, ip: String, port: Int, password: String) -> Unit,
    onDeleteServer: (ServerEntity) -> Unit,
    onPinServerToggle: (serverId: Long, isPinned: Boolean) -> Unit,
    onJoinServer: (ServerEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingServer by remember { mutableStateOf<ServerEntity?>(null) }
    var deletingServer by remember { mutableStateOf<ServerEntity?>(null) }

    val pullToRefreshState = rememberPullToRefreshState()
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            onRefresh()
        }
    }
    LaunchedEffect(isRefreshing) {
        if (!isRefreshing) {
            pullToRefreshState.endRefresh()
        }
    }

    val filteredServers = remember(searchQuery, serversList) {
        if (searchQuery.isBlank()) serversList
        else serversList.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.ip.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MegaDarkBg)
            .statusBarsPadding()
            .nestedScroll(pullToRefreshState.nestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Screen Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.servers_title),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextWhite
                    )
                    Text(
                        text = stringResource(R.string.servers_subtitle),
                        fontSize = 11.sp,
                        color = MegaTextMuted
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.servers_add_button),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.servers_search_placeholder), color = MegaTextMuted, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MegaTextMuted
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MegaTextWhite,
                        unfocusedTextColor = MegaTextWhite,
                        focusedBorderColor = MegaGreenPrimary,
                        unfocusedBorderColor = MegaDarkBorder,
                        focusedContainerColor = MegaDarkSurface,
                        unfocusedContainerColor = MegaDarkSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredServers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) stringResource(R.string.servers_no_search_results)
                            else stringResource(R.string.servers_empty_list),
                            color = MegaTextMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        items(filteredServers, key = { it.id }) { server ->
                            ServerItemCard(
                                server = server,
                                isPinned = server.isPinned || server.id == pinnedServer?.id,
                                onPinToggle = { onPinServerToggle(server.id, !server.isPinned) },
                                onEditClick = { editingServer = server },
                                onDeleteClick = { deletingServer = server },
                                onJoinClick = { onJoinServer(server) }
                            )
                        }
                    }
                }
            }

            // Dialog: Add Server
            if (showAddDialog) {
                ServerInputDialog(
                    title = stringResource(R.string.servers_dialog_add_title),
                    initialName = "",
                    initialIp = "",
                    initialPort = "7777",
                    initialPassword = "",
                    onDismiss = { showAddDialog = false },
                    onConfirm = { name, ip, port, password ->
                        showAddDialog = false
                        onAddServer(name, ip, port, password)
                    }
                )
            }

            // Dialog: Edit Server
            editingServer?.let { server ->
                ServerInputDialog(
                    title = stringResource(R.string.servers_dialog_edit_title),
                    initialName = server.name,
                    initialIp = server.ip,
                    initialPort = server.port.toString(),
                    initialPassword = server.password,
                    onDismiss = { editingServer = null },
                    onConfirm = { name, ip, port, password ->
                        onUpdateServer(server.id, name, ip, port, password)
                        editingServer = null
                    }
                )
            }

            // Dialog: Confirm Delete
            deletingServer?.let { server ->
                AlertDialog(
                    onDismissRequest = { deletingServer = null },
                    title = {
                        Text(
                            text = stringResource(R.string.servers_dialog_delete_title),
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            fontSize = 16.sp
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.servers_dialog_delete_desc, server.name),
                            color = MegaTextMuted,
                            fontSize = 13.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onDeleteServer(server)
                                deletingServer = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentDanger)
                        ) {
                            Text(stringResource(R.string.servers_dialog_delete_confirm), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deletingServer = null }) {
                            Text(stringResource(R.string.dialog_btn_cancel), color = MegaTextWhite)
                        }
                    },
                    containerColor = MegaDarkSurface,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                containerColor = Color.White,
                contentColor = MegaGreenPrimary,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
}

@Composable
fun ServerItemCard(
    server: ServerEntity,
    isPinned: Boolean,
    onPinToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onJoinClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = if (isPinned) MegaGreenPrimary else Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(
            1.dp,
            if (isPinned) MegaGreenPrimary.copy(alpha = 0.6f) else MegaDarkBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MegaGreenPrimary)
                    )

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = server.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (server.password.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Password Protected",
                                    tint = AccentWarning,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Text(
                            text = "${server.ip} : ${server.port}",
                            fontSize = 12.sp,
                            color = MegaTextMuted
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onPinToggle,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Pin Server",
                            tint = if (isPinned) MegaGreenDark else MegaTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (!server.isDefaultPreset) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Server",
                                tint = MegaTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Server",
                                tint = AccentDanger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MegaGreenLightBg
                        ) {
                            Text(
                                text = stringResource(R.string.servers_official_tag),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaGreenDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = MegaGreenDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${if (server.cachedPing > 0) server.cachedPing else 28} ms",
                        fontSize = 11.sp,
                        color = MegaGreenDark,
                        fontWeight = FontWeight.Bold
                    )
                    if (server.cachedGamemode.isNotBlank()) {
                        Text(
                            text = "| ${server.cachedGamemode}",
                            fontSize = 11.sp,
                            color = MegaTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.servers_player_count, server.cachedPlayers, server.cachedMaxPlayers),
                    fontSize = 11.sp,
                    color = MegaTextMuted
                )
            }

            Button(
                onClick = onJoinClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.servers_join_connect),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerInputDialog(
    title: String,
    initialName: String,
    initialIp: String,
    initialPort: String,
    initialPassword: String = "",
    onDismiss: () -> Unit,
    onConfirm: (name: String, ip: String, port: Int, password: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var rawIpPortInput by remember { mutableStateOf(if (initialPort == "7777" || initialPort.isBlank()) initialIp else "$initialIp:$initialPort") }
    var password by remember { mutableStateOf(initialPassword) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = MegaTextWhite,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = rawIpPortInput,
                    onValueChange = {
                        rawIpPortInput = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.servers_dialog_ip_hint), color = MegaTextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MegaTextWhite,
                        unfocusedTextColor = MegaTextWhite,
                        focusedBorderColor = MegaGreenPrimary,
                        unfocusedBorderColor = MegaDarkBorder,
                        focusedContainerColor = MegaDarkSurfaceVariant,
                        unfocusedContainerColor = MegaDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.servers_dialog_name_hint), color = MegaTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MegaTextWhite,
                        unfocusedTextColor = MegaTextWhite,
                        focusedBorderColor = MegaGreenPrimary,
                        unfocusedBorderColor = MegaDarkBorder,
                        focusedContainerColor = MegaDarkSurfaceVariant,
                        unfocusedContainerColor = MegaDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.servers_dialog_pass_hint), color = MegaTextMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MegaTextWhite,
                        unfocusedTextColor = MegaTextWhite,
                        focusedBorderColor = MegaGreenPrimary,
                        unfocusedBorderColor = MegaDarkBorder,
                        focusedContainerColor = MegaDarkSurfaceVariant,
                        unfocusedContainerColor = MegaDarkSurfaceVariant
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                errorMessage?.let { err ->
                    Text(
                        text = err,
                        color = AccentDanger,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            val ipRequiredErr = stringResource(R.string.servers_err_ip_required)
            val ipInvalidErr = stringResource(R.string.servers_err_ip_invalid)
            Button(
                onClick = {
                    val cleanInput = rawIpPortInput.trim()
                    if (cleanInput.isBlank()) {
                        errorMessage = ipRequiredErr
                        return@Button
                    }

                    var parsedIp = cleanInput
                    var parsedPort = 7777

                    if (cleanInput.contains(":")) {
                        val parts = cleanInput.split(":")
                        parsedIp = parts[0].trim()
                        if (parts.size > 1) {
                            parsedPort = parts[1].trim().toIntOrNull() ?: 7777
                        }
                    }

                    if (parsedIp.isBlank()) {
                        errorMessage = ipInvalidErr
                        return@Button
                    }

                    val displayName = if (name.isBlank()) parsedIp else name.trim()
                    onConfirm(displayName, parsedIp, parsedPort, password.trim())
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
            ) {
                Text(stringResource(R.string.servers_dialog_save), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_btn_cancel), color = MegaTextWhite)
            }
        },
        containerColor = MegaDarkSurface,
        shape = RoundedCornerShape(18.dp)
    )
}
