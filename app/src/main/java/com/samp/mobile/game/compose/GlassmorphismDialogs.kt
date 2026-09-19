package com.samp.mobile.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassmorphismDialog(
    isVisible: Boolean,
    title: String,
    content: String,
    leftButtonText: String,
    rightButtonText: String?,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    onDismiss: () -> Unit,
    showInput: Boolean = false,
    onInputChange: (String) -> Unit = {},
    inputValue: String = ""
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .wrapContentHeight()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(24.dp),
                backgroundColor = Color(0xEE0F172A),
                borderColor = Color(0x40FFFFFF)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0x20FFFFFF), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = content,
                        color = Color(0xFFE2E8F0),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    if (showInput) {
                        Spacer(modifier = Modifier.height(20.dp))
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            backgroundColor = Color(0x33FFFFFF),
                            borderColor = Color(0x30FFFFFF)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = inputValue,
                                    onValueChange = onInputChange,
                                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left Button (Primary)
                        GlassHudButton(
                            text = leftButtonText,
                            onClick = onLeftClick,
                            modifier = Modifier.weight(1f).height(46.dp),
                            backgroundColor = Color(0x8010B981)
                        )

                        if (!rightButtonText.isNullOrBlank()) {
                            // Right Button (Secondary)
                            GlassHudButton(
                                text = rightButtonText,
                                onClick = onRightClick,
                                modifier = Modifier.weight(1f).height(46.dp),
                                backgroundColor = Color(0x30FFFFFF)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
fun PreviewDialog() {
    GlassmorphismDialog(
        isVisible = true,
        title = "تایید خروج",
        content = "آیا مطمئن هستید که می‌خواهید از سرور خارج شوید؟ تمام پیشرفت‌های ذخیره نشده پاک خواهند شد.",
        leftButtonText = "بله، خارج شو",
        rightButtonText = "انصراف",
        onLeftClick = {},
        onRightClick = {},
        onDismiss = {}
    )
}
