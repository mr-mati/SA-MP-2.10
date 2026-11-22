package xyz.mr_mati.samp.launcher.ui.supportScreen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.R
import xyz.mr_mati.samp.launcher.ui.theme.*

@Composable
fun SupportScreen() {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MegaDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.support_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MegaTextWhite,
                textAlign = TextAlign.Right
            )

            Text(
                text = stringResource(R.string.support_sub),
                fontSize = 13.sp,
                color = MegaTextMuted,
                textAlign = TextAlign.Right
            )

            SupportItemCard(
                icon = Icons.Default.Forum,
                title = stringResource(R.string.support_discord),
                subtitle = "https://discord.gg/jvKM7HR3Dc",
                onClick = {
                    openUrl(context, "https://discord.gg/jvKM7HR3Dc")
                }
            )

            SupportItemCard(
                icon = Icons.Default.Send,
                title = stringResource(R.string.support_telegram),
                subtitle = "t.me/mr_mati",
                onClick = {
                    openUrl(context, "https://t.me/mr_mati")
                }
            )

            SupportItemCard(
                icon = Icons.Default.Language,
                title = stringResource(R.string.support_website),
                subtitle = "https://samp-mobile.shop",
                onClick = {
                    openUrl(context, "https://samp-mobile.shop")
                }
            )
        }
    }
}

@Composable
private fun SupportItemCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MegaDarkSurface,
        border = BorderStroke(1.dp, MegaDarkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MegaGreenLightBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MegaGreenDark,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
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

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
