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
fun GlassmorphismKeyboardBox(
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
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            backgroundColor = Color(0xB30F172A), 
            borderColor = Color(0x60FFFFFF)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // History Nav
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassHudButton(
                        text = "UP",
                        onClick = onHistoryPrev,
                        modifier = Modifier.size(width = 46.dp, height = 38.dp),
                        backgroundColor = Color(0x20FFFFFF)
                    )
                    GlassHudButton(
                        text = "DN",
                        onClick = onHistoryNext,
                        modifier = Modifier.size(width = 46.dp, height = 38.dp),
                        backgroundColor = Color(0x20FFFFFF)
                    )
                }

                // Input Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "برای نوشتن ضربه بزنید...",
                            color = Color.White.copy(alpha = 0.4f),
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
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif
                        ),
                        cursorBrush = SolidColor(Color(0xFF38BDF8)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            onSend(inputText)
                        }),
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
                        modifier = Modifier.size(38.dp),
                        backgroundColor = Color(0x3010B981)
                    )
                    GlassHudButton(
                        text = "SEND",
                        onClick = { onSend(inputText) },
                        modifier = Modifier.size(width = 68.dp, height = 38.dp),
                        backgroundColor = Color(0x8010B981)
                    )
                }
            }
        }
    }
}
