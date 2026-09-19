package com.samp.mobile.game.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ChatMessageItem(
    val id: Long,
    val sender: String? = null,
    val senderColor: Color = Color.Yellow,
    val message: String,
    val textColor: Color = Color.White
)

/**
 * Advanced SAMP color code parser.
 * Handles {RRGGBB} format and nested punctuation/brackets correctly.
 */
fun parseSampMessage(text: String, defaultColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var currentIndex = 0
        val regex = Regex("\\{([A-Fa-f0-9]{6})\\}")
        val matches = regex.findAll(text).toList()

        if (matches.isEmpty()) {
            append(text)
            addStyle(SpanStyle(color = defaultColor), 0, text.length)
            return@buildAnnotatedString
        }

        var lastColor = defaultColor

        matches.forEach { match ->
            val start = match.range.first
            if (start > currentIndex) {
                val segment = text.substring(currentIndex, start)
                val startStyle = length
                append(segment)
                addStyle(SpanStyle(color = lastColor), startStyle, length)
            }

            try {
                val hexColor = match.groupValues[1]
                val colorInt = android.graphics.Color.parseColor("#$hexColor")
                lastColor = Color(colorInt)
            } catch (e: Exception) {
                // Keep lastColor if parse fails
            }
            currentIndex = match.range.last + 1
        }

        if (currentIndex < text.length) {
            val remaining = text.substring(currentIndex)
            val startStyle = length
            append(remaining)
            addStyle(SpanStyle(color = lastColor), startStyle, length)
        }
    }
}

@Composable
fun GlassmorphismChatBox(
    messages: List<ChatMessageItem>,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    GlassCard(
        modifier = modifier
            .width(460.dp)
            .height(150.dp)
            .clickable { onChatClick() },
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
        backgroundColor = Color(0x1A0F172A), 
        borderColor = Color(0x15FFFFFF)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(messages, key = { it.id }) { chatMsg ->
                val msgText = buildAnnotatedString {
                    if (!chatMsg.sender.isNullOrBlank()) {
                        val senderTag = "${chatMsg.sender}: "
                        val start = length
                        append(senderTag)
                        addStyle(
                            style = SpanStyle(
                                color = chatMsg.senderColor,
                                fontWeight = FontWeight.Bold
                            ),
                            start = start,
                            end = length
                        )
                    }
                    append(parseSampMessage(chatMsg.message, chatMsg.textColor))
                }

                Text(
                    text = msgText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    lineHeight = 15.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        // ContentOrLtr handles RTL (Persian) inside LTR flow better
                        textDirection = TextDirection.ContentOrLtr 
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111111, widthDp = 500, heightDp = 200)
@Composable
fun PreviewChatBox() {
    val sampleMessages = listOf(
        ChatMessageItem(1, "System", Color.Yellow, "Welcome to {00FF00}SAMP Mobile {FFFFFF}v2.10!"),
        ChatMessageItem(2, "Mati", Color.Cyan, "سلام {FFFFFF}چطوری؟ (این یک تست است)"),
        ChatMessageItem(3, null, Color.White, "{FF0000}Warning: {FFFFFF}Stay safe in the world!")
    )
    Box(modifier = Modifier.padding(10.dp)) {
        GlassmorphismChatBox(messages = sampleMessages, onChatClick = {})
    }
}
