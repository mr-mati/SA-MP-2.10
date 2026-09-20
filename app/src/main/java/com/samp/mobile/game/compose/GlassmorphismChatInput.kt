package com.samp.mobile.game.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassmorphismChatInputBox(
    isVisible: Boolean,
    inputText: String,
    onValueChange: (String) -> Unit,
    onSend: (String) -> Unit,
    onHistoryPrev: () -> Unit,
    onHistoryNext: () -> Unit,
    onSlashClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            focusRequester.requestFocus()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp),
            backgroundColor = Color(0xEE0F172A), 
            borderColor = Color(0x60FFFFFF)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // History Nav
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassHudButton(
                        text = "▲",
                        onClick = onHistoryPrev,
                        modifier = Modifier.size(width = 38.dp, height = 36.dp),
                        backgroundColor = Color(0x25FFFFFF)
                    )
                    GlassHudButton(
                        text = "▼",
                        onClick = onHistoryNext,
                        modifier = Modifier.size(width = 38.dp, height = 36.dp),
                        backgroundColor = Color(0x25FFFFFF)
                    )
                }

                // Input Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "برای نوشتن ضربه بزنید...",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif
                        ),
                        cursorBrush = SolidColor(Color(0xFF38BDF8)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank()) {
                                    onSend(inputText)
                                }
                            },
                            onDone = {
                                if (inputText.isNotBlank()) {
                                    onSend(inputText)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }

                // Action Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassHudButton(
                        text = "/",
                        onClick = onSlashClick,
                        modifier = Modifier.size(36.dp),
                        backgroundColor = Color(0x3510B981)
                    )
                    GlassHudButton(
                        text = "SEND",
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSend(inputText)
                            }
                        },
                        modifier = Modifier.size(width = 66.dp, height = 36.dp),
                        backgroundColor = Color(0x9010B981)
                    )
                }
            }
        }
    }
}
