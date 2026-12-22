package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NeonButton
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun DiscussionScreen(
    categoryName: String,
    roundNumber: Int,
    timerSeconds: Int,
    isTimerRunning: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: (Int) -> Unit,
    onStartVoting: () -> Unit,
    modifier: Modifier = Modifier,
    onShowMidGameControls: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 24.dp)
    ) {
        TopGameBar(
            isMuted = isMuted,
            onToggleMute = onToggleMute,
            onShowRules = onShowRules,
            roundNumber = roundNumber,
            onShowMidGameControls = onShowMidGameControls
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Category Badge & Heading
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = DarkContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, BrightCyan.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "CATEGORY: ${categoryName.uppercase()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = BrightCyan,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "DISCUSSION TIME",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "“Talk. Question. Bluff. Find the Imposter.”",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = LightPurple,
                    textAlign = TextAlign.Center
                )
            }

            // Large Circular Timer
            val timerColor = when {
                timerSeconds <= 5 -> DangerRed
                timerSeconds <= 15 -> NeonOrange
                else -> BrightCyan
            }

            Box(
                modifier = Modifier
                    .size(164.dp)
                    .shadow(16.dp, CircleShape, spotColor = timerColor.copy(alpha = 0.5f))
                    .clip(CircleShape)
                    .background(DarkContainer),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { (timerSeconds / 60f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxSize(),
                    color = timerColor,
                    trackColor = CardBorder,
                    strokeWidth = 7.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val mins = timerSeconds / 60
                    val secs = timerSeconds % 60
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Talk / Bluff / Observe / Debate Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple("💬", "Talk", BrightCyan),
                    Triple("🎭", "Bluff", PrimaryPurple),
                    Triple("👁️", "Observe", NeonPink),
                    Triple("🔥", "Debate", NeonOrange)
                ).forEach { (emoji, label, color) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CardSurface)
                                .border(1.2.dp, color.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Start / Pause and Reset Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isTimerRunning) {
                    Button(
                        onClick = { onStartTimer(if (timerSeconds == 0) 60 else timerSeconds) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("timer_start_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Start", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    Button(
                        onClick = onPauseTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("timer_pause_button")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, tint = BrightCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Pause", fontWeight = FontWeight.Bold, color = BrightCyan)
                    }
                }

                OutlinedButton(
                    onClick = { onResetTimer(60) },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.testTag("timer_reset_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = TextSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset", color = TextSecondary)
                }
            }
        }

        // Large Bottom Button: START VOTING
        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
            NeonButton(
                text = "START VOTING",
                onClick = onStartVoting,
                leadingIcon = Icons.Default.HowToVote,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_voting_button"
            )
        }
    }
}
