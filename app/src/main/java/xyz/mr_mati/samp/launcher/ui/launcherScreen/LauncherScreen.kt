package xyz.mr_mati.samp.launcher.ui.launcherScreen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.launcher.data.db.ServerEntity
import xyz.mr_mati.samp.launcher.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLauncherScreen(
    nickname: String,
    pinnedServer: ServerEntity?,
    allServers: List<ServerEntity>,
    onNicknameChange: (String) -> Unit,
    onJoinServer: (ServerEntity) -> Unit,
    onPinServerToggle: (serverId: Long, isPinned: Boolean) -> Unit,
    onNavigateToServers: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToSupport: () -> Unit,
    isOnline: Boolean = true
) {
    var showNicknameDialog by remember { mutableStateOf(false) }
    var tempNickname by remember { mutableStateOf(nickname) }

    val pinnedServersList = remember(allServers) { allServers.filter { it.isPinned } }
    val featuredServersList = remember(allServers) { allServers.filter { it.isDefaultPreset } }

    val infiniteTransition = rememberInfiniteTransition(label = "onlinePulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MegaDarkBg)
    ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 90.dp)
            ) {
                // Header Banner Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_loading),
                        contentDescription = "Persian SA-MP Header",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55000000))
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0x99F8FAFC),
                                        MegaDarkBg
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Persian SA-MP",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaGreenDark
                            )
                            Text(
                                text = stringResource(R.string.launcher_subtitle),
                                fontSize = 11.sp,
                                color = MegaTextMuted
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xF0FFFFFF))
                                .border(1.dp, MegaGreenPrimary, CircleShape)
                                .clickable { onNavigateToSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = MegaGreenDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Body Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Pinned Server Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.launcher_pinned_servers_title),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite
                        )
                        TextButton(onClick = onNavigateToServers) {
                            Text(stringResource(R.string.launcher_view_all_servers), color = MegaGreenDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (pinnedServersList.isEmpty() && pinnedServer == null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToServers() },
                            shape = RoundedCornerShape(16.dp),
                            color = MegaDarkSurface,
                            border = BorderStroke(1.dp, MegaDarkBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.launcher_no_pinned_title),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MegaTextWhite
                                )
                                Text(
                                    text = stringResource(R.string.launcher_no_pinned_desc),
                                    fontSize = 12.sp,
                                    color = MegaTextMuted,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = onNavigateToServers,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MegaGreenDark)
                                ) {
                                    Text(stringResource(R.string.launcher_go_to_servers), color = MegaGreenDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        val activePinned = pinnedServer ?: pinnedServersList.first()
                        PinnedServerHeroCard(
                            server = activePinned,
                            isOnline = isOnline,
                            alphaAnim = alphaAnim,
                            onJoinClick = { onJoinServer(activePinned) },
                            onPinToggle = { onPinServerToggle(activePinned.id, !activePinned.isPinned) },
                            onNavigateToServers = onNavigateToServers
                        )
                    }

                    // Featured Servers Section
                    if (featuredServersList.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.launcher_featured_servers),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaTextWhite
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(end = 8.dp)
                            ) {
                                items(featuredServersList, key = { it.id }) { server ->
                                    FeaturedServerCard(
                                        server = server,
                                        onJoinClick = { onJoinServer(server) },
                                        onPinToggle = { onPinServerToggle(server.id, !server.isPinned) }
                                    )
                                }
                            }
                        }
                    }

                    // Nickname Profile Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                tempNickname = nickname
                                showNicknameDialog = true
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = MegaDarkSurface,
                        border = BorderStroke(1.dp, MegaDarkBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MegaGreenLightBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MegaGreenDark,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = if (nickname.isBlank()) stringResource(R.string.launcher_default_player) else nickname,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MegaTextWhite
                                    )
                                    Text(
                                        text = stringResource(R.string.launcher_edit_nickname_sub),
                                        fontSize = 11.sp,
                                        color = MegaTextMuted
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Nickname",
                                tint = MegaGreenDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Quick Shortcuts Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShortcutGridCard(
                            title = stringResource(R.string.nav_servers),
                            subtitle = stringResource(R.string.launcher_menu_servers_sub),
                            icon = Icons.Default.Dns,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToServers
                        )

                        ShortcutGridCard(
                            title = stringResource(R.string.nav_downloads),
                            subtitle = stringResource(R.string.launcher_menu_downloads_sub),
                            icon = Icons.Default.Download,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToDownloads
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShortcutGridCard(
                            title = stringResource(R.string.nav_settings),
                            subtitle = stringResource(R.string.launcher_menu_settings_sub),
                            icon = Icons.Default.Settings,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSettings
                        )

                        ShortcutGridCard(
                            title = stringResource(R.string.support_title),
                            subtitle = stringResource(R.string.launcher_menu_contact_sub),
                            icon = Icons.Default.Send,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSupport
                        )
                    }
                }
            }

            // Edit Nickname Dialog
            if (showNicknameDialog) {
                AlertDialog(
                    onDismissRequest = { showNicknameDialog = false },
                    title = {
                        Text(
                            text = stringResource(R.string.launcher_edit_nickname_title),
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            fontSize = 16.sp
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.launcher_edit_nickname_hint),
                                fontSize = 12.sp,
                                color = MegaTextMuted
                            )
                            OutlinedTextField(
                                value = tempNickname,
                                onValueChange = { tempNickname = it },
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
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (tempNickname.isNotBlank()) {
                                    onNicknameChange(tempNickname.trim())
                                }
                                showNicknameDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary)
                        ) {
                            Text(stringResource(R.string.settings_save), color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showNicknameDialog = false }) {
                            Text(stringResource(R.string.dialog_btn_cancel), color = MegaTextWhite)
                        }
                    },
                    containerColor = MegaDarkSurface,
                    shape = RoundedCornerShape(18.dp)
                )
            }
        }
}

@Composable
fun PinnedServerHeroCard(
    server: ServerEntity,
    isOnline: Boolean,
    alphaAnim: Float,
    onJoinClick: () -> Unit,
    onPinToggle: () -> Unit,
    onNavigateToServers: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = MegaGreenPrimary),
        shape = RoundedCornerShape(20.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaGreenPrimary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MegaGreenPrimary.copy(alpha = if (isOnline) alphaAnim else 0.4f))
                    )
                    Text(
                        text = if (isOnline) stringResource(R.string.launcher_server_active) else stringResource(R.string.launcher_server_offline),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) MegaGreenDark else AccentWarning
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onPinToggle, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (server.isPinned) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Pin Toggle",
                            tint = if (server.isPinned) MegaGreenDark else MegaTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MegaGreenLightBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wifi,
                                contentDescription = null,
                                tint = MegaGreenDark,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${if (server.cachedPing > 0) server.cachedPing else 28} ms",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MegaGreenDark
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = server.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MegaTextWhite,
                        textAlign = TextAlign.Right,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (server.password.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Protected",
                            tint = AccentWarning,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "IP: ${server.ip} : ${server.port}",
                    fontSize = 12.sp,
                    color = MegaTextMuted,
                    textAlign = TextAlign.Right
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.launcher_online_players),
                    fontSize = 12.sp,
                    color = MegaTextMuted
                )
                Text(
                    text = "${server.cachedPlayers} / ${server.cachedMaxPlayers}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite
                )
            }

            LinearProgressIndicator(
                progress = { (server.cachedPlayers.toFloat() / server.cachedMaxPlayers.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MegaGreenPrimary,
                trackColor = MegaDarkSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onJoinClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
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
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.launcher_enter_server),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                OutlinedButton(
                    onClick = onNavigateToServers,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MegaGreenDark)
                ) {
                    Text(stringResource(R.string.launcher_change_server), color = MegaGreenDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FeaturedServerCard(
    server: ServerEntity,
    onJoinClick: () -> Unit,
    onPinToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(240.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = server.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onPinToggle, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (server.isPinned) Icons.Default.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Pin",
                        tint = if (server.isPinned) MegaGreenDark else MegaTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "${server.ip}:${server.port}",
                fontSize = 11.sp,
                color = MegaTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${server.cachedPlayers}/${server.cachedMaxPlayers}",
                    fontSize = 11.sp,
                    color = MegaGreenPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${if (server.cachedPing > 0) server.cachedPing else 32}ms",
                    fontSize = 11.sp,
                    color = MegaTextMuted
                )
            }

            Button(
                onClick = onJoinClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(stringResource(R.string.launcher_enter_server), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ShortcutGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(84.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MegaGreenLightBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MegaGreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = MegaTextMuted
                )
            }
        }
    }
}
