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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.res.stringResource
import xyz.mr_mati.samp.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassmorphismScoreboard(
    isVisible: Boolean,
    serverName: String = "SA-MP Mobile Server",
    players: List<PlayerScoreItem>,
    onClose: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    val filteredPlayers = remember(searchQuery, players) {
        if (searchQuery.isBlank()) players
        else players.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.id.toString().contains(searchQuery)
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(250)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f)),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f, animationSpec = tween(200))
    ) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x77000000))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(24.dp),
            backgroundColor = Color(0xF5F8FAFC),
            borderColor = Color(0xFF4ADE80)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = serverName,
                            color = Color(0xFF15803D),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.scoreboard_online_players, players.size),
                            color = GlassTextMuted,
                            fontSize = 13.sp
                        )
                    }

                    // Search Input
                    GlassCard(
                        modifier = Modifier
                            .width(240.dp)
                            .height(44.dp)
                            .clickable {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            },
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = Color(0xFFE2E8F0),
                        borderColor = Color(0xFFCBD5E1)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.scoreboard_search_hint),
                                    color = GlassTextMuted,
                                    fontSize = 13.sp
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp
                                ),
                                cursorBrush = SolidColor(Color(0xFF15803D)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = { keyboardController?.hide() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.scoreboard_col_id),
                        color = Color(0xFF15803D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(50.dp)
                    )
                    Text(
                        text = stringResource(R.string.scoreboard_col_name),
                        color = Color(0xFF15803D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.scoreboard_col_score),
                        color = Color(0xFF15803D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(90.dp)
                    )
                    Text(
                        text = stringResource(R.string.scoreboard_col_ping),
                        color = Color(0xFF15803D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(80.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Player Rows List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredPlayers, key = { player -> "${player.id}_${player.name}" }) { player ->
                        PlayerRow(player = player)
                    }
                }
            }
        }
    }
}
}

@Composable
fun PlayerRow(player: PlayerScoreItem) {
    val rowBg = if (player.isLocalPlayer) Color(0xFFDCFCE7) else Color(0xFFE2E8F0)
    val rowBorder = if (player.isLocalPlayer) Color(0xFF4ADE80) else Color(0xFFCBD5E1)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = rowBg,
        borderColor = rowBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${player.id}",
                color = Color(0xFF15803D),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(50.dp)
            )
            Text(
                text = player.name,
                color = Color(0xFF0F172A),
                fontSize = 14.sp,
                fontWeight = if (player.isLocalPlayer) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${player.score}",
                color = Color(0xFF0F172A),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(90.dp)
            )
            Text(
                text = "${player.ping} ms",
                color = if (player.ping < 120) Color(0xFF16A34A) else Color(0xFFEF4444),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(80.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 480)
@Composable
fun PreviewScoreboard() {
    val samplePlayers = listOf(
        PlayerScoreItem(0, "MATI", 1500, 45, true),
        PlayerScoreItem(1, "SAMP_Player", 200, 120, false),
        PlayerScoreItem(2, "Test_User", 50, 250, false)
    )
    GlassmorphismScoreboard(
        isVisible = true,
        players = samplePlayers,
        onClose = {}
    )
}

