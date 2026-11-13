package xyz.mr_mati.MegaCity.launcher.ui.launcherScreen

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.MegaCity.R
import xyz.mr_mati.MegaCity.launcher.config.Config
import xyz.mr_mati.MegaCity.launcher.ui.theme.AccentDanger
import xyz.mr_mati.MegaCity.launcher.ui.theme.AccentWarning
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaDarkBg
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaDarkBorder
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaDarkSurface
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaDarkSurfaceVariant
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaGreenDark
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaGreenLightBg
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaGreenPrimary
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaGreenSecondary
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaTextMuted
import xyz.mr_mati.MegaCity.launcher.ui.theme.MegaTextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLauncherScreen(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    onPlayClicked: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToSupport: () -> Unit,
    onRequestPermissions: () -> Unit,
    isPermissionsGranted: Boolean = true,
    isOnline: Boolean = true,
) {
    var showNicknameDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var tempNickname by remember { mutableStateOf(nickname) }

    val context = LocalContext.current

    // Pulsing animation for online server status dot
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

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MegaDarkBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Banner Section (Edge to Edge)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                ) {
                    // GTA Header Background Image
                    Image(
                        painter = painterResource(id = R.drawable.bg_loading),
                        contentDescription = "Mega City Header",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Subtle Dark Overlay over the banner image
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x3B000000))
                    )

                    // Smooth Transition Overlay at the Bottom of the Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0x400B1216),
                                        Color(0x990B1216),
                                        Color(0xEC0B1216),
                                        MegaDarkBg
                                    )
                                )
                            )
                    )

                    // Top Bar Content Overlay with Settings button on top
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Top Right Settings Button
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0x77000000))
                                .border(1.dp, MegaGreenPrimary.copy(alpha = 0.6f), CircleShape)
                                .clickable { onNavigateToSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "تنظیمات",
                                tint = MegaGreenPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Top Left Online / Offline Badge Chip
                        val badgeBgColor = if (isOnline) Color(0xCC0D281E) else Color(0xCC2A1010)
                        val badgeBorderColor =
                            if (isOnline) MegaGreenPrimary.copy(alpha = 0.6f) else AccentDanger.copy(
                                alpha = 0.6f
                            )
                        val badgeTextColor = if (isOnline) MegaGreenPrimary else AccentDanger

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = badgeBgColor,
                            border = BorderStroke(1.dp, badgeBorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isOnline) MegaGreenPrimary.copy(alpha = alphaAnim) else AccentDanger)
                                )
                                Text(
                                    text = if (isOnline) "Online" else "Offline",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeTextColor
                                )
                                Icon(
                                    imageVector = Icons.Default.Group,
                                    contentDescription = null,
                                    tint = badgeTextColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Banner Center Text Title (No Red S Logo as requested)
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "MEGA CITY",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MegaTextWhite,
                            letterSpacing = 2.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "SAMP MOBILE ROLEPLAY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MegaGreenPrimary,
                            letterSpacing = 1.8.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Main Content Body Sheet overlapping slightly with top rounded corners
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-16).dp)
                        .shadow(
                            16.dp,
                            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            spotColor = Color.Black
                        ),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MegaDarkBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // Greeting / Player Nickname Card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    tempNickname = nickname
                                    showNicknameDialog = true
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = MegaDarkSurface,
                            border = BorderStroke(1.dp, MegaDarkBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MegaGreenLightBg)
                                            .border(
                                                1.dp,
                                                MegaGreenPrimary.copy(alpha = 0.4f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MegaGreenPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = stringResource(R.string.launcher_welcome_greeting, if (nickname.isNotBlank()) nickname else stringResource(R.string.launcher_default_player)),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MegaTextWhite,
                                            textAlign = TextAlign.Right
                                        )
                                        Text(
                                            text = stringResource(R.string.launcher_welcome_sub),
                                            fontSize = 11.sp,
                                            color = MegaTextMuted,
                                            textAlign = TextAlign.Right
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.launcher_edit_nickname),
                                    tint = MegaGreenPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Permissions Banner Card (If permissions missing)
                        if (!isPermissionsGranted) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MegaDarkSurfaceVariant,
                                border = BorderStroke(1.dp, AccentWarning)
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
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = null,
                                            tint = AccentWarning,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column {
                                            Text(
                                                text = stringResource(R.string.launcher_perm_title),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MegaTextWhite
                                            )
                                            Text(
                                                text = stringResource(R.string.launcher_perm_desc),
                                                fontSize = 10.sp,
                                                color = MegaTextMuted
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = onRequestPermissions,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentWarning)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.launcher_perm_grant),
                                            color = Color.Black,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Prominent Action Button: ورود به سرور (Start Game)
                        Button(
                            onClick = onPlayClicked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .shadow(
                                    12.dp,
                                    RoundedCornerShape(18.dp),
                                    spotColor = MegaGreenPrimary
                                ),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MegaGreenPrimary,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                MegaGreenPrimary,
                                                MegaGreenSecondary,
                                                MegaGreenDark
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.launcher_enter_server),
                                        tint = Color.Black,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.launcher_enter_server),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }

                        // 2x2 Quick Action Grid Cards (Downloads replacing Settings)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickMenuCard(
                                    icon = Icons.Default.FileDownload,
                                    title = stringResource(R.string.launcher_menu_downloads),
                                    subtitle = stringResource(R.string.launcher_menu_downloads_sub),
                                    onClick = onNavigateToDownloads,
                                    modifier = Modifier.weight(1f)
                                )
                                QuickMenuCard(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    title = stringResource(R.string.launcher_menu_guide),
                                    subtitle = stringResource(R.string.launcher_menu_guide_sub),
                                    onClick = { showHelpDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickMenuCard(
                                    icon = Icons.Default.Groups,
                                    title = stringResource(R.string.launcher_menu_about),
                                    subtitle = stringResource(R.string.launcher_menu_about_sub),
                                    onClick = { showAboutDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickMenuCard(
                                    icon = Icons.AutoMirrored.Filled.Send,
                                    title = stringResource(R.string.launcher_menu_contact),
                                    subtitle = stringResource(R.string.launcher_menu_contact_sub),
                                    onClick = {
                                        try {
                                            val intent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://t.me/MegaCity_Mobile")
                                            )
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }

            // Edit Nickname Dialog
            if (showNicknameDialog) {
                AlertDialog(
                    onDismissRequest = { showNicknameDialog = false },
                    title = {
                        Text(
                            text = "تغییر نام کاربری",
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            textAlign = TextAlign.Right
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "نام کاربری شما در سرور مگا سیتی:",
                                fontSize = 12.sp,
                                color = MegaTextMuted,
                                textAlign = TextAlign.Right
                            )
                            OutlinedTextField(
                                value = tempNickname,
                                onValueChange = { tempNickname = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MegaGreenPrimary,
                                    unfocusedBorderColor = MegaDarkBorder,
                                    focusedTextColor = MegaTextWhite,
                                    unfocusedTextColor = MegaTextWhite,
                                    focusedContainerColor = MegaDarkSurfaceVariant,
                                    unfocusedContainerColor = MegaDarkSurfaceVariant
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onNicknameChange(tempNickname)
                                showNicknameDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "ذخیره", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showNicknameDialog = false }) {
                            Text(text = "انصراف", color = MegaTextMuted)
                        }
                    },
                    containerColor = MegaDarkSurface,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // Help Dialog
            if (showHelpDialog) {
                AlertDialog(
                    onDismissRequest = { showHelpDialog = false },
                    title = {
                        Text(
                            text = "راهنمای سرور مگا سیتی",
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            textAlign = TextAlign.Right
                        )
                    },
                    text = {
                        Text(
                            text = "به سرور نقش آفرینی مگا سیتی خوش آمدید!\n\n" +
                                    "1. نام کاربری خود را به صورت Firstname_Lastname تنظیم کنید.\n" +
                                    "2. برای عملکرد بهتر، ویس چت و فریم ریت را در بخش تنظیمات فعال نمایید.\n" +
                                    "3. دیتای بازی را از بخش دانلودها نصب فرمایید.",
                            fontSize = 13.sp,
                            color = MegaTextMuted,
                            textAlign = TextAlign.Right
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { showHelpDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "متوجه شدم",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    containerColor = MegaDarkSurface,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            // About Dialog
            if (showAboutDialog) {
                AlertDialog(
                    onDismissRequest = { showAboutDialog = false },
                    title = {
                        Text(
                            text = "درباره Mega City Roleplay",
                            fontWeight = FontWeight.Bold,
                            color = MegaTextWhite,
                            textAlign = TextAlign.Right
                        )
                    },
                    text = {
                        Text(
                            text = "Mega City Mobile SAMP Server\n" +
                                    "ورژن: ${Config.CLIENT_VERSION_NAME}\n\n" +
                                    "بهترین تجربه بازی سمپ اندروید با گرافیک بهینه‌شده و سیستم Voice Chat اختصاصی.",
                            fontSize = 13.sp,
                            color = MegaTextMuted,
                            textAlign = TextAlign.Right
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { showAboutDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MegaGreenPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "تایید", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = MegaDarkSurface,
                    shape = RoundedCornerShape(18.dp)
                )
            }

            Text(
                text = "V ${Config.CLIENT_VERSION_NAME}",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp),
                style = TextStyle(
                    color = MegaGreenPrimary.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )
            )

        }
    }
}

@Composable
private fun QuickMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MegaGreenLightBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MegaGreenPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite,
                    textAlign = TextAlign.Right
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MegaTextMuted,
                    textAlign = TextAlign.Right
                )
            }
        }
    }
}
