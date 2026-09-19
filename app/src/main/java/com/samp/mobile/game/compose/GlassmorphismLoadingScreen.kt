package com.samp.mobile.game.ui.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samp.mobile.R
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(
    progress: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    statusText: String = "در حال بارگذاری دیتای بازی...",
    serverName: String = "MEGA CITY ROLEPLAY",
    subStatusText: String? = null
) {
    val percentageInt = (progress.coerceIn(0f, 1f) * 100).toInt()

    // Rotating Game Tips
    val tips = remember {
        listOf(
            "💡 نکته: برای خرید وسایل نقلیه و خانه به شعبه اصلی بانک مگا سیتی سر بزنید.",
            "💡 نکته: قوانین سرور و چت را همیشه رعایت کنید تا تجربه بهتری داشته باشید.",
            "💡 نکته: جهت دیدن لیست بازیکنان آنلاین و پینگ، دکمه TAB را فشار دهید.",
            "💡 نکته: برای ارتباط با تیم پشتیبانی سرور از دستور /report استفاده کنید.",
            "💡 نکته: تنظیمات گرافیک و FPS بازی در منوی تنظیمات لانچر قابل تغییر است."
        )
    }
    var currentTipIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentTipIndex = (currentTipIndex + 1) % tips.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060913),
                        Color(0xFF0F172A),
                        Color(0xFF0A0F1D)
                    )
                )
            )
    ) {
        // Main Content Container (Landscape Horizontal Layout)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Server Name Badge & Server Status Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Server Badge
                GlassCard(
                    shape = RoundedCornerShape(12.dp),
                    backgroundColor = Color(0x33000000),
                    borderColor = Color(0x4006B6D4),
                    elevation = 4.dp,
                    modifier = Modifier.padding(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = serverName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Status info pill
                GlassCard(
                    shape = RoundedCornerShape(12.dp),
                    backgroundColor = Color(0x33000000),
                    borderColor = Color(0x30FFFFFF),
                    elevation = 4.dp
                ) {
                    Text(
                        text = "SAMP Mobile v2.10 x64 | 54.37.206.216:7777",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Center Area: Logo + Server Branding & Rotating Game Tip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Side: Glowing Logo & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(110.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.mipmap.ic_launcher_foreground),
                            contentDescription = "Logo",
                            modifier = Modifier.size(100.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "MEGA CITY",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "OFFICIAL ROLEPLAY CLIENT",
                            color = Color(0xFF06B6D4),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                // Right Side: Tips Card
                GlassCard(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = Color(0x22000000),
                    borderColor = Color(0x25FFFFFF),
                    elevation = 6.dp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = tips[currentTipIndex],
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom Area: Progress Card with Percentage
            GlassCard(
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color(0x440B132B),
                borderColor = Color(0x3506B6D4),
                elevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Header inside progress card: Status text & Percentage Counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subStatusText ?: statusText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "$percentageInt%",
                            color = Color(0xFF38BDF8),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Bar Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0x66000000))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0x30FFFFFF), Color(0x10FFFFFF))
                                ),
                                shape = RoundedCornerShape(7.dp)
                            )
                    ) {
                        if (progress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF00F2FE),
                                                Color(0xFF4FACFE),
                                                Color(0xFF10B981)
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassmorphismLoadingScreen(
    progress: Float,
    modifier: Modifier = Modifier,
    statusText: String = "در حال بارگذاری دیتای بازی...",
    serverName: String = "MEGA CITY ROLEPLAY",
    subStatusText: String? = null
) {
    LoadingScreen(
        progress = progress,
        modifier = modifier,
        statusText = statusText,
        serverName = serverName,
        subStatusText = subStatusText
    )
}
