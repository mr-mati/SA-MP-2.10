package xyz.mr_mati.MegaCity.launcher.ui.supportScreen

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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.MegaCity.launcher.ui.theme.*

@Composable
fun SupportScreen() {
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                    text = "پشتیبانی و ارتباط با سرور",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MegaTextWhite,
                    textAlign = TextAlign.Right
                )

                Text(
                    text = "جهت دریافت پشتیبانی، گزارش باگ، ثبت تیکت و اطلاع از اخبار سرور می‌توانید از راه‌های زیر استفاده کنید:",
                    fontSize = 13.sp,
                    color = MegaTextMuted,
                    textAlign = TextAlign.Right
                )

                SupportItemCard(
                    icon = Icons.Default.Forum,
                    title = "سرور دیسکورد (Discord)",
                    subtitle = "گفتگو با اعضا، پشتیبانی آنلاین و دریافت نقش‌ها",
                    onClick = {
                        openUrl(context, "https://discord.gg/jvKM7HR3Dc")
                    }
                )

                SupportItemCard(
                    icon = Icons.Default.Send,
                    title = "کانال تلگرام (Telegram)",
                    subtitle = "دریافت آخرین اخبار، آپدیت‌ها و کدهای هدیه",
                    onClick = {
                        openUrl(context, "https://t.me/MegaCity_Mobile")
                    }
                )

                SupportItemCard(
                    icon = Icons.Default.Language,
                    title = "وبسایت رسمی سرور",
                    subtitle = "خرید اکانت، جدول رده‌بندی و ثبت‌نام در قوانین",
                    onClick = {
                        openUrl(context, "https://samp-mobile.shop")
                    }
                )
            }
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
                    tint = MegaGreenPrimary,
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

private fun openUrl(context: android.content.Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
