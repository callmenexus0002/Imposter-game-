package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameResult
import com.example.model.Player
import com.example.model.ResultCase
import com.example.ui.components.AnimatedEmojiOverlay
import com.example.ui.components.EmojiReactionType
import com.example.ui.components.NeonButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun ResultScreen(
    result: GameResult,
    players: List<Player>,
    roundNumber: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    onViewScoreboard: () -> Unit,
    modifier: Modifier = Modifier,
    activeReaction: EmojiReactionType? = null,
    onClearReaction: () -> Unit = {}
) {
    var isRevealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isRevealed = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
        ) {
        TopGameBar(
            isMuted = isMuted,
            onToggleMute = onToggleMute,
            onShowRules = onShowRules,
            roundNumber = roundNumber
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                AnimatedVisibility(
                    visible = isRevealed,
                    enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { 50 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val isSuccess = result.resultCase == ResultCase.SINGLE_IMPOSTER_CAUGHT ||
                                result.resultCase == ResultCase.TWO_IMPOSTERS_BOTH_CAUGHT
                        val isDefeat = result.resultCase == ResultCase.SINGLE_IMPOSTER_ESCAPED ||
                                result.resultCase == ResultCase.TWO_IMPOSTERS_BOTH_ESCAPED

                        val outcomeBorder = when {
                            isSuccess -> BrightCyan
                            isDefeat -> ImposterRed
                            else -> NeonOrange
                        }
                        val outcomeGlow = when {
                            isSuccess -> CyanGlow
                            isDefeat -> ImposterGlow
                            else -> PurpleGlow
                        }

                        // Main Outcome Card
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.8.dp,
                                outcomeBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = outcomeGlow)
                                .testTag("result_outcome_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Official Artwork Emblem with Party Halo
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .shadow(16.dp, RoundedCornerShape(18.dp), spotColor = outcomeGlow)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(DarkContainer)
                                        .border(
                                            1.5.dp,
                                            outcomeBorder.copy(alpha = 0.7f),
                                            RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.imposter_logo),
                                        contentDescription = "Imposter Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(Modifier.height(14.dp))

                                Text(
                                    text = result.headline,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = outcomeBorder,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = result.explanation,
                                    fontSize = 14.sp,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Secret Word Reveal
                        Surface(
                            color = DarkContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "THE SECRET WORD WAS",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.5.sp,
                                    color = BrightCyan
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = result.secretWord,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Category: ${result.categoryName}",
                                    fontSize = 13.sp,
                                    color = LightPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Actual Imposters List
                        Surface(
                            color = CardSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                if (result.imposterIds.size == 1) {
                                    val impId = result.imposterIds.first()
                                    val impPlayer = players.firstOrNull { it.id == impId }?.name ?: "Unknown"
                                    val isCaught = result.caughtImposterIds.contains(impId)

                                    Text(
                                        text = "ACTUAL IMPOSTER",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.5.sp,
                                        color = ImposterRed
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val impPlayerObj = players.firstOrNull { it.id == impId }
                                        if (impPlayerObj != null) {
                                            PlayerAvatar(
                                                name = impPlayerObj.name,
                                                colorIndex = impPlayerObj.colorIndex,
                                                isImposter = true,
                                                size = 36.dp
                                            )
                                            Spacer(Modifier.width(10.dp))
                                        }
                                        Text(
                                            text = "Imposter: $impPlayer",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = if (isCaught) DarkContainer else ImposterCard,
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isCaught) BrightCyan else ImposterRed
                                            )
                                        ) {
                                            Text(
                                                text = if (isCaught) "CAUGHT (+0)" else "ESCAPED (+1)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (isCaught) BrightCyan else ImposterRed,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                } else {
                                    // 2 IMPOSTERS
                                    if (result.caughtImposterIds.size == 2) {
                                        Text(
                                            text = "BOTH IMPOSTERS CAUGHT",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.5.sp,
                                            color = BrightCyan
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        result.imposterIds.forEach { impId ->
                                            val name = players.firstOrNull { it.id == impId }?.name ?: "Unknown"
                                            Text(
                                                text = "Caught: $name (+0)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }
                                    } else if (result.caughtImposterIds.size == 1) {
                                        val caughtName = players.firstOrNull { it.id == result.caughtImposterIds.first() }?.name ?: "Unknown"
                                        val escapedName = players.firstOrNull { it.id == result.escapedImposterIds.first() }?.name ?: "Unknown"

                                        Text(
                                            text = "IMPOSTER STATUS",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.5.sp,
                                            color = NeonOrange
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Caught: $caughtName (+0)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = "Escaped: $escapedName (+1)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = ImposterRed,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "BOTH IMPOSTERS ESCAPED",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.5.sp,
                                            color = ImposterRed
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        val impNames = result.imposterIds.mapNotNull { id -> players.firstOrNull { it.id == id }?.name }.joinToString(" & ")
                                        Text(
                                            text = "Imposters: $impNames (+1 each)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = TextPrimary,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // Round Score Gains Breakdown
                        Surface(
                            color = DarkContainer,
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "POINTS EARNED THIS ROUND",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.5.sp,
                                    color = BrightCyan
                                )
                                Spacer(Modifier.height(10.dp))

                                players.forEach { player ->
                                    val gain = result.scoreGains[player.id] ?: 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = player.name,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = if (gain > 0) CardSurfaceVariant else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp),
                                            border = if (gain > 0) androidx.compose.foundation.BorderStroke(1.dp, VictoryGold) else null
                                        ) {
                                            Text(
                                                text = if (gain > 0) "+$gain PTS" else "+0 PTS",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (gain > 0) VictoryGold else TextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            NeonButton(
                text = "VIEW SCOREBOARD",
                onClick = onViewScoreboard,
                leadingIcon = Icons.Default.EmojiEvents,
                modifier = Modifier.fillMaxWidth(),
                testTag = "view_scoreboard_button"
            )
        }
    }

    // Animated emoji reaction overlay
    AnimatedEmojiOverlay(
        type = activeReaction,
        onDismiss = onClearReaction
    )
}
}
