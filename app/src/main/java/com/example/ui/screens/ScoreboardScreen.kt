package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameResult
import com.example.model.Player
import com.example.ui.components.NeonButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun ScoreboardScreen(
    players: List<Player>,
    lastResult: GameResult?,
    roundNumber: Int,
    isMuted: Boolean,
    showEndGameConfirmation: Boolean,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    onNextRound: () -> Unit,
    onEndGameClicked: () -> Unit,
    onConfirmEndGame: () -> Unit,
    onCancelEndGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (showEndGameConfirmation) {
        AlertDialog(
            onDismissRequest = onCancelEndGame,
            title = {
                Text("End Current Game?", fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Text(
                    "This will finish the game and reset all current scores. Are you sure?",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmEndGame,
                    colors = ButtonDefaults.buttonColors(containerColor = ImposterCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImposterRed),
                    modifier = Modifier.testTag("confirm_end_game_button")
                ) {
                    Text("End Game", color = ImposterRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelEndGame) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardSurface
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 20.dp)
    ) {
        TopGameBar(
            isMuted = isMuted,
            onToggleMute = onToggleMute,
            onShowRules = onShowRules,
            roundNumber = roundNumber
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CURRENT SCORES",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = BrightCyan,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Completed Round $roundNumber",
                fontSize = 13.sp,
                color = LightPurple
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(players, key = { it.id }) { player ->
                val roundGain = lastResult?.scoreGains?.get(player.id) ?: 0
                val wasImposter = lastResult?.imposterIds?.contains(player.id) == true
                val playerCardTint = getPlayerCardTint(player.colorIndex)
                val playerBorderTint = getPlayerBorderTint(player.colorIndex)

                Surface(
                    color = if (wasImposter) ImposterCard else playerCardTint,
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.2.dp,
                        color = if (wasImposter) ImposterRed else if (roundGain > 0) VictoryGold else playerBorderTint
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("score_card_${player.name}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(
                            name = player.name,
                            colorIndex = player.colorIndex,
                            isImposter = wasImposter,
                            size = 42.dp
                        )

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = player.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                                if (wasImposter) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = ImposterCard,
                                        shape = RoundedCornerShape(6.dp),
                                        border = androidx.compose.foundation.BorderStroke(0.8.dp, ImposterRed)
                                    ) {
                                        Text(
                                            text = "IMPOSTER",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            color = ImposterRed,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Point gain badge
                        if (roundGain > 0) {
                            Surface(
                                color = CardSurfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, VictoryGold)
                            ) {
                                Text(
                                    text = "+$roundGain",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = VictoryGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                        }

                        // Total Score
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(DarkContainer)
                                .border(1.2.dp, PrimaryPurple.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${player.score}",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = BrightCyan
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons: NEXT ROUND & END GAME
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NeonButton(
                text = "NEXT ROUND",
                onClick = onNextRound,
                leadingIcon = Icons.Default.PlayArrow,
                modifier = Modifier.fillMaxWidth(),
                testTag = "next_round_button"
            )

            NeonButton(
                text = "END GAME",
                onClick = onEndGameClicked,
                isSecondary = true,
                leadingIcon = Icons.Default.Close,
                modifier = Modifier.fillMaxWidth(),
                testTag = "end_game_button"
            )
        }
    }
}
