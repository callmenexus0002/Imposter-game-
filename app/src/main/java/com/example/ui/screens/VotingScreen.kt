package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material3.Icon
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
import com.example.model.Player
import com.example.ui.components.NeonButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun VotingScreen(
    players: List<Player>,
    imposterCount: Int,
    votedPlayerIds: Set<String>,
    roundNumber: Int,
    isMuted: Boolean,
    errorMessage: String?,
    onToggleVote: (String) -> Unit,
    onVoteDone: () -> Unit,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    modifier: Modifier = Modifier,
    onShowMidGameControls: (() -> Unit)? = null
) {
    val isComplete = votedPlayerIds.size == imposterCount

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 20.dp)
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
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WHO IS THE IMPOSTER?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                color = if (isComplete) DarkContainer else CardSurface,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.2.dp,
                    if (isComplete) BrightCyan else ImposterRed
                )
            ) {
                Text(
                    text = "Selected: ${votedPlayerIds.size} / $imposterCount",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isComplete) BrightCyan else ImposterRed,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            AnimatedVisibility(visible = errorMessage != null) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = DangerRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(players, key = { it.id }) { player ->
                val isSelected = votedPlayerIds.contains(player.id)
                val playerColor = getPlayerColor(player.colorIndex)
                val cardTint = getPlayerCardTint(player.colorIndex)
                val borderTint = getPlayerBorderTint(player.colorIndex)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isSelected) 12.dp else 0.dp,
                            shape = RoundedCornerShape(18.dp),
                            spotColor = if (isSelected) playerColor.copy(alpha = 0.6f) else Color.Transparent
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) CardSurfaceVariant else cardTint)
                        .border(
                            width = if (isSelected) 2.dp else 1.2.dp,
                            color = if (isSelected) playerColor else borderTint,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onToggleVote(player.id) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("voting_player_${player.name}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PlayerAvatar(
                            name = player.name,
                            colorIndex = player.colorIndex,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = player.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = TextPrimary
                            )
                            if (isSelected) {
                                Text(
                                    text = "SUSPECT SELECTED",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = playerColor
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) playerColor else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) playerColor else CardBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = TextDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            NeonButton(
                text = "VOTE DONE",
                onClick = onVoteDone,
                enabled = isComplete,
                leadingIcon = Icons.Default.HowToVote,
                modifier = Modifier.fillMaxWidth(),
                testTag = "vote_done_button"
            )
        }
    }
}
