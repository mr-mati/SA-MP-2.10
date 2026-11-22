package xyz.mr_mati.samp.game.ui.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun cleanSampText(text: String): String {
    return text.replace(Regex("\\{[a-fA-F0-9]{6}\\}"), "")
}

@Composable
fun GlassmorphismDialog(
    isVisible: Boolean,
    dialogStyle: Int = 0, // 0: MSGBOX, 1: INPUT, 2: LIST, 3: PASSWORD, 4: TABLIST, 5: TABLIST_HEADERS
    title: String,
    content: String,
    leftButtonText: String,
    rightButtonText: String?,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    onDismiss: () -> Unit,
    showInput: Boolean = false,
    inputValue: String = "",
    onInputChange: (String) -> Unit = {},
    selectedIndex: Int = -1,
    onSelectItem: (Int) -> Unit = {}
) {
    val cleanTitle = remember(title) { cleanSampText(title) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val needsInput = (dialogStyle == 1 || dialogStyle == 3 || showInput)
    val isRtlInput = remember(inputValue) { isRtlText(inputValue) }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(250)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f)),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f, animationSpec = tween(200))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x77000000))
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.90f)
                    .heightIn(max = if (dialogStyle == 2 || dialogStyle == 4 || dialogStyle == 5) 400.dp else 340.dp)
                    .wrapContentHeight()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(20.dp),
                backgroundColor = Color(0xF5F8FAFC),
                borderColor = Color(0xFF4ADE80)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Title
                    Text(
                        text = cleanTitle,
                        color = Color(0xFF15803D),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Content Body based on Style
                    if (dialogStyle == 2 || dialogStyle == 4 || dialogStyle == 5) {
                        // List / TabList Dialog
                        val lines = remember(content) { content.split("\n") }
                        val headers = remember(content, dialogStyle) {
                            if (dialogStyle == 5 && lines.isNotEmpty()) {
                                lines[0].split("\t").map { cleanSampText(it) }
                            } else null
                        }
                        val items = remember(content, dialogStyle) {
                            if (dialogStyle == 5 && lines.isNotEmpty()) {
                                lines.drop(1)
                            } else {
                                lines
                            }
                        }

                        if (headers != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFDCFCE7))
                                    .padding(vertical = 6.dp, horizontal = 10.dp)
                            ) {
                                headers.forEach { header ->
                                    Text(
                                        text = header,
                                        color = Color(0xFF15803D),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(items) { index, rawItem ->
                                val cleanLine = cleanSampText(rawItem)
                                val columns = cleanLine.split("\t")
                                val isSelected = (index == selectedIndex)

                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .clickable {
                                            onSelectItem(index)
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    backgroundColor = if (isSelected) Color(0xFFDCFCE7) else Color(0xFFE2E8F0),
                                    borderColor = if (isSelected) Color(0xFF4ADE80) else Color(0xFFCBD5E1)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        columns.forEach { col ->
                                            Text(
                                                text = col,
                                                color = if (isSelected) Color(0xFF14532D) else Color(0xFF0F172A),
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Message Box / Input Dialog
                        val cleanMessage = remember(content) { cleanSampText(content) }

                        if (cleanMessage.isNotBlank()) {
                            val dialogScrollState = rememberScrollState()
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .heightIn(max = 220.dp)
                                    .verticalScroll(dialogScrollState)
                                    .padding(bottom = 10.dp)
                            ) {
                                Text(
                                    text = cleanMessage,
                                    color = Color(0xFF1E293B),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Start,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (needsInput) {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clickable {
                                        focusRequester.requestFocus()
                                        keyboardController?.show()
                                    },
                                shape = RoundedCornerShape(10.dp),
                                backgroundColor = Color(0xFFE2E8F0),
                                borderColor = Color(0xFF4ADE80)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = if (isRtlInput) Alignment.CenterEnd else Alignment.CenterStart
                                ) {
                                    if (inputValue.isEmpty()) {
                                        Text(
                                            text = if (dialogStyle == 3) stringResource(R.string.dialog_password_hint) else stringResource(R.string.dialog_text_hint),
                                            color = Color(0xFF64748B),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    BasicTextField(
                                        value = inputValue,
                                        onValueChange = onInputChange,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Color(0xFF0F172A),
                                            fontSize = 14.sp,
                                            textAlign = if (isRtlInput) TextAlign.Right else TextAlign.Left,
                                            textDirection = if (isRtlInput) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                        ),
                                        cursorBrush = SolidColor(Color(0xFF15803D)),
                                        visualTransformation = if (dialogStyle == 3) PasswordVisualTransformation() else VisualTransformation.None,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                keyboardController?.hide()
                                                onLeftClick()
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(focusRequester)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dialog Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left Button (Primary / Button 1)
                        GlassHudButton(
                            text = cleanSampText(leftButtonText),
                            onClick = {
                                keyboardController?.hide()
                                onLeftClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            backgroundColor = Color(0xFF4ADE80)
                        )

                        if (!rightButtonText.isNullOrBlank()) {
                            // Right Button (Secondary / Button 0)
                            GlassHudButton(
                                text = cleanSampText(rightButtonText),
                                onClick = {
                                    keyboardController?.hide()
                                    onRightClick()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                backgroundColor = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }
        }
    }
}
