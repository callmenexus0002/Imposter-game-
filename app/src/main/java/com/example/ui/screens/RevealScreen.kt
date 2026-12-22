package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveRound
import com.example.model.GamePhase
import com.example.model.Player
import com.example.ui.components.NeonButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun RevealScreen(
    phase: GamePhase,
    activeRound: ActiveRound,
    players: List<Player>,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    onRevealTapped: () -> Unit,
    onGotItClicked: () -> Unit,
    onAllRolesDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPlayer = players.getOrNull(activeRound.currentRevealPlayerIndex) ?: return
    val isImposter = activeRound.imposterIds.contains(currentPlayer.id)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 24.dp)
    ) {
        TopGameBar(
            isMuted = isMuted,
            onToggleMute = onToggleMute,
            onShowRules = onShowRules,
            roundNumber = activeRound.roundNumber
        )

        when (phase) {
            GamePhase.REVEAL_INTRO -> {
                PassPhoneIntro(
                    player = currentPlayer,
                    totalPlayers = players.size,
                    currentIndex = activeRound.currentRevealPlayerIndex,
                    onTapToReveal = onRevealTapped
                )
            }
            GamePhase.REVEAL_ROLE -> {
                RoleCardView(
                    player = currentPlayer,
                    isImposter = isImposter,
                    secretWord = activeRound.secretWord,
                    categoryName = activeRound.categoryName,
                    onGotIt = onGotItClicked
                )
            }
            GamePhase.REVEAL_DONE -> {
                AllRolesDoneView(
                    playerCount = players.size,
                    onDone = onAllRolesDone
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun PassPhoneIntro(
    player: Player,
    totalPlayers: Int,
    currentIndex: Int,
    onTapToReveal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "PASS THE PHONE TO",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = BrightCyan,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        PlayerAvatar(
            name = player.name,
            colorIndex = player.colorIndex,
            size = 80.dp
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = player.name,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Player ${currentIndex + 1} of $totalPlayers",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(Modifier.height(36.dp))

        Surface(
            color = CardSurface,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = PurpleGlow)
                .clip(RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTapToReveal
                )
                .testTag("tap_to_reveal_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(DarkContainer)
                        .border(1.5.dp, BrightCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Hidden role",
                        tint = BrightCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Tap the screen to reveal your role",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Make sure no other player can see your screen.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RoleCardView(
    player: Player,
    isImposter: Boolean,
    secretWord: String,
    categoryName: String,
    onGotIt: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.9f)
        ) {
            if (isImposter) {
                Surface(
                    color = ImposterBlack,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 2.dp,
                        color = ImposterRed.copy(alpha = pulseAlpha)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = ImposterGlow)
                        .testTag("role_imposter_view")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerAvatar(
                            name = player.name,
                            colorIndex = player.colorIndex,
                            isImposter = true,
                            size = 56.dp
                        )

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "IMPOSTER",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 3.sp,
                            color = ImposterRed,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "CATEGORY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            color = TextSecondary
                        )

                        Text(
                            text = categoryName.uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(20.dp))

                        Surface(
                            color = ImposterCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ImposterCrimson.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "You do NOT know the secret word. Blend in, question subtly, and don't get caught!",
                                fontSize = 13.sp,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            } else {
                // NORMAL PLAYER CARD (SECRET WORD)
                Surface(
                    color = CardSurface,
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.8.dp,
                        Brush.horizontalGradient(listOf(BrightCyan, PrimaryPurple))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = CyanGlow)
                        .testTag("role_innocent_view")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "YOUR SECRET WORD",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = BrightCyan,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = secretWord,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(CardBorder)
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "CATEGORY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = TextSecondary
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = categoryName.uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LightPurple,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "Remember this word. Do not let the Imposter know what it is.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(36.dp))

        NeonButton(
            text = "GOT IT",
            onClick = onGotIt,
            modifier = Modifier.fillMaxWidth(),
            testTag = "reveal_got_it_button"
        )
    }
}

@Composable
private fun AllRolesDoneView(
    playerCount: Int,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(DarkContainer)
                .border(2.dp, BrightCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "All done",
                tint = BrightCyan,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "ROLES ASSIGNED",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            color = BrightCyan
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Everyone has seen their role.",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "All $playerCount players are now ready. Place the device in the center.",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(36.dp))

        NeonButton(
            text = "DONE",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            testTag = "all_roles_done_button"
        )
    }
}
