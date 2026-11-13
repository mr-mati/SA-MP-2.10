package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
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
 * Handles {RRGGBB} format correctly and applies SpanStyle colors.
 */
fun parseSampMessage(text: String, defaultColor: Color): AnnotatedString {
    return buildAnnotatedString {
        val regex = Regex("\\{([A-Fa-f0-9]{6})\\}")
        var lastIndex = 0
        var currentColor = defaultColor

        for (match in regex.findAll(text)) {
            val start = match.range.first
            if (start > lastIndex) {
                val textPart = text.substring(lastIndex, start)
                withStyle(SpanStyle(color = currentColor)) {
                    append(textPart)
                }
            }

            try {
                val hexColor = match.groupValues[1]
                val colorInt = android.graphics.Color.parseColor("#$hexColor")
                currentColor = Color(colorInt)
            } catch (_: Exception) {
                // Keep currentColor if parse fails
            }

            lastIndex = match.range.last + 1
        }

        if (lastIndex < text.length) {
            val remainingText = text.substring(lastIndex)
            withStyle(SpanStyle(color = currentColor)) {
                append(remainingText)
            }
        }
    }
}

@Composable
fun GlassmorphismChatBox(
    messages: List<ChatMessageItem>,
    onChatClick: () -> Unit,
    isChatBackground: Boolean = true,
    chatFontWeight: Int = 1, // 0 = Normal, 1 = Medium, 2 = Bold
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val targetFontWeight = when (chatFontWeight) {
        0 -> FontWeight.Normal
        2 -> FontWeight.Bold
        else -> FontWeight.Medium
    }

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
        backgroundColor = if (isChatBackground) Color(0x750B0F19) else Color.Transparent, 
        borderColor = if (isChatBackground) Color(0x25FFFFFF) else Color.Transparent
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            itemsIndexed(messages, key = { index, chatMsg -> "${chatMsg.id}_$index" }) { index, chatMsg ->
                val msgText = buildAnnotatedString {
                    if (!chatMsg.sender.isNullOrBlank()) {
                        withStyle(
                            style = SpanStyle(
                                color = chatMsg.senderColor,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append("${chatMsg.sender}: ")
                        }
                    }
                    append(parseSampMessage(chatMsg.message, chatMsg.textColor))
                }

                Text(
                    text = msgText,
                    color = Color.Unspecified,
                    fontSize = 12.sp,
                    fontWeight = targetFontWeight,
                    fontFamily = FontFamily.SansSerif,
                    lineHeight = 16.sp,
                    style = TextStyle(
                        textDirection = TextDirection.ContentOrLtr,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(1.5f, 1.5f),
                            blurRadius = 2f
                        )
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

