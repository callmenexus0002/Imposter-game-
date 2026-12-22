package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ImposterBlack
import com.example.ui.theme.ImposterRed
import com.example.ui.theme.LightPurple
import com.example.ui.theme.VictoryGold
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

enum class EmojiReactionType {
    IMPOSTER_EXPOSED,
    IMPOSTER_ESCAPED,
    TIE_VOTE,
    WRONG_GUESS,
    ROUND_START,
    NEXT_ROUND,
    VICTORY,
    DEFEAT
}

/**
 * Reusable animated reaction overlay component.
 * Displays smooth, non-intrusive floating emoji reaction sequences corresponding to game events.
 * Non-blocking, automatic cleanup, and visually tuned with party/mystery glow.
 */
@Composable
fun AnimatedEmojiOverlay(
    type: EmojiReactionType?,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {}
) {
    if (type == null) return

    val scaleAnim = remember(type) { Animatable(0.75f) }
    val alphaAnim = remember(type) { Animatable(0f) }
    val offsetYAnim = remember(type) { Animatable(0f) }

    LaunchedEffect(type) {
        // Phase 1: Entrance (Fade-in + Scale up 0.75 -> 1.05 -> 1.0)
        scaleAnim.animateTo(
            targetValue = 1.06f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 140, easing = LinearEasing)
        )

        // Phase 2: Gentle upward floating drift
        offsetYAnim.animateTo(
            targetValue = -35f,
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
        )

        // Phase 3: Smooth fade-out
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
        )
        onDismiss()
    }

    LaunchedEffect(type) {
        // Quick entrance fade in
        alphaAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 220, easing = LinearEasing)
        )
        // Hold visible during float
        delay(1400)
    }

    val emojis = when (type) {
        EmojiReactionType.IMPOSTER_EXPOSED -> listOf("😱", "🚨", "🔥")
        EmojiReactionType.IMPOSTER_ESCAPED -> listOf("😎", "🥷", "💨")
        EmojiReactionType.TIE_VOTE -> listOf("😵‍💫", "⚖️", "🤝")
        EmojiReactionType.WRONG_GUESS -> listOf("🤯", "❌", "❓")
        EmojiReactionType.ROUND_START -> listOf("🎮", "⚡", "✨")
        EmojiReactionType.NEXT_ROUND -> listOf("🔥", "⚡", "🚀")
        EmojiReactionType.VICTORY -> listOf("🏆", "🎉", "✨")
        EmojiReactionType.DEFEAT -> listOf("😵", "💥")
    }

    val headlineText = when (type) {
        EmojiReactionType.IMPOSTER_EXPOSED -> "IMPOSTER EXPOSED!"
        EmojiReactionType.IMPOSTER_ESCAPED -> "IMPOSTER ESCAPED!"
        EmojiReactionType.TIE_VOTE -> "IT'S A TIE!"
        EmojiReactionType.WRONG_GUESS -> "WRONG GUESS!"
        EmojiReactionType.ROUND_START -> "ROUND BEGINS!"
        EmojiReactionType.NEXT_ROUND -> "NEXT ROUND!"
        EmojiReactionType.VICTORY -> "VICTORY!"
        EmojiReactionType.DEFEAT -> "DEFEATED"
    }

    val themeColor = when (type) {
        EmojiReactionType.IMPOSTER_EXPOSED -> ImposterRed
        EmojiReactionType.IMPOSTER_ESCAPED -> com.example.ui.theme.ElectricBlue
        EmojiReactionType.TIE_VOTE -> LightPurple
        EmojiReactionType.WRONG_GUESS -> DangerRed
        EmojiReactionType.ROUND_START -> BrightCyan
        EmojiReactionType.NEXT_ROUND -> VictoryGold
        EmojiReactionType.VICTORY -> VictoryGold
        EmojiReactionType.DEFEAT -> ImposterRed
    }

    val glowColor = when (type) {
        EmojiReactionType.IMPOSTER_EXPOSED -> ImposterRed.copy(alpha = 0.6f)
        EmojiReactionType.IMPOSTER_ESCAPED -> com.example.ui.theme.ElectricBlue.copy(alpha = 0.55f)
        EmojiReactionType.TIE_VOTE -> LightPurple.copy(alpha = 0.45f)
        EmojiReactionType.WRONG_GUESS -> DangerRed.copy(alpha = 0.45f)
        EmojiReactionType.ROUND_START -> BrightCyan.copy(alpha = 0.45f)
        EmojiReactionType.NEXT_ROUND -> VictoryGold.copy(alpha = 0.45f)
        EmojiReactionType.VICTORY -> VictoryGold.copy(alpha = 0.5f)
        EmojiReactionType.DEFEAT -> ImposterRed.copy(alpha = 0.45f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("emoji_reaction_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(0, offsetYAnim.value.roundToInt()) }
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
                .shadow(elevation = 20.dp, shape = RoundedCornerShape(26.dp), spotColor = glowColor)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeColor.copy(alpha = 0.22f),
                            CardSurface.copy(alpha = 0.94f),
                            ImposterBlack
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = themeColor.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 28.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 38.sp
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = headlineText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = themeColor
                )
            }
        }
    }
}
