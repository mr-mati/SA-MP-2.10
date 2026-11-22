package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.mr_mati.samp.launcher.util.MacroItem

fun isRtlText(text: String): Boolean {
    if (text.isEmpty()) return true
    for (char in text) {
        val type = Character.getDirectionality(char).toInt()
        if (type == Character.DIRECTIONALITY_RIGHT_TO_LEFT.toInt() ||
            type == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC.toInt()
        ) {
            return true
        }
        if (type == Character.DIRECTIONALITY_LEFT_TO_RIGHT.toInt()) {
            return false
        }
    }
    return true
}

@Composable
fun GlassmorphismChatInputBox(
    isVisible: Boolean,
    inputText: String,
    onValueChange: (String) -> Unit,
    onSend: (String) -> Unit,
    onHistoryPrev: () -> Unit,
    onHistoryNext: () -> Unit,
    onSlashClick: () -> Unit,
    macros: List<MacroItem> = emptyList(),
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isCommand = remember(inputText) { inputText.startsWith("/") }
    val isRtl = remember(inputText) { if (isCommand) false else isRtlText(inputText) }

    LaunchedEffect(isVisible) {
        if (isVisible) {
            focusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Macro Buttons Row attached to keyboard / input box
        if (macros.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(macros, key = { it.id }) { item ->
                    GlassHudButton(
                        text = item.label,
                        onClick = {
                            keyboardController?.hide()
                            onSend(item.command)
                        },
                        modifier = Modifier
                            .height(34.dp)
                            .widthIn(min = 58.dp),
                        backgroundColor = Color(0xF5F8FAFC)
                    )
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp),
            backgroundColor = Color(0xF5F8FAFC),
            borderColor = Color(0xFF4ADE80)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // History Nav
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassHudButton(
                        text = "▲",
                        onClick = onHistoryPrev,
                        modifier = Modifier.size(width = 38.dp, height = 36.dp),
                        backgroundColor = Color(0xFFE2E8F0)
                    )
                    GlassHudButton(
                        text = "▼",
                        onClick = onHistoryNext,
                        modifier = Modifier.size(width = 38.dp, height = 36.dp),
                        backgroundColor = Color(0xFFE2E8F0)
                    )
                }

                // Input Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .padding(horizontal = 6.dp),
                    contentAlignment = if (isCommand) Alignment.CenterStart else if (isRtl) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_input_hint),
                            color = Color(0xFF64748B),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { newText ->
                            if (newText.contains("\n") || newText.contains("\r")) {
                                val cleaned = newText.replace("\n", "").replace("\r", "")
                                if (cleaned.isNotBlank()) {
                                    keyboardController?.hide()
                                    onSend(cleaned)
                                }
                            } else {
                                onValueChange(newText)
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = if (isCommand) TextAlign.Left else if (isRtl) TextAlign.Right else TextAlign.Left,
                            textDirection = if (isCommand) TextDirection.Ltr else if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                        ),
                        cursorBrush = SolidColor(Color(0xFF15803D)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank()) {
                                    keyboardController?.hide()
                                    onSend(inputText)
                                }
                            },
                            onDone = {
                                if (inputText.isNotBlank()) {
                                    keyboardController?.hide()
                                    onSend(inputText)
                                }
                            },
                            onGo = {
                                if (inputText.isNotBlank()) {
                                    keyboardController?.hide()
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
                        backgroundColor = Color(0xFFDCFCE7)
                    )
                    GlassHudButton(
                        text = stringResource(R.string.chat_send),
                        onClick = {
                            if (inputText.isNotBlank()) {
                                keyboardController?.hide()
                                onSend(inputText)
                            }
                        },
                        modifier = Modifier.size(width = 66.dp, height = 36.dp),
                        backgroundColor = Color(0xFF4ADE80)
                    )
                }
            }
        }
    }
}
