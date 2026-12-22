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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    hasSavedGame: Boolean,
    isMuted: Boolean,
    onPlay: () -> Unit,
    onContinue: () -> Unit,
    onHowToPlay: () -> Unit,
    onSettings: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Top action icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("sound_toggle_home")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) "Unmute sound" else "Mute sound",
                    tint = if (isMuted) TextSecondary else BrightCyan
                )
            }

            IconButton(
                onClick = onHowToPlay,
                modifier = Modifier.testTag("how_to_play_home")
            ) {
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = "How to play",
                    tint = LightPurple
                )
            }

            IconButton(
                onClick = onSettings,
                modifier = Modifier.testTag("settings_home")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings and About",
                    tint = LightPurple
                )
            }
        }

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { 50 },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(vertical = 48.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Official Game Logo with Neon Party Halo & subtle crimson accent
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .shadow(
                            elevation = 22.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = Color.Black,
                            spotColor = PurpleGlow
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(CardSurface)
                        .border(
                            1.5.dp,
                            Brush.verticalGradient(
                                listOf(
                                    BrightCyan.copy(alpha = 0.7f),
                                    PrimaryPurple.copy(alpha = 0.5f),
                                    ImposterRed.copy(alpha = 0.4f)
                                )
                            ),
                            RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.imposter_logo),
                        contentDescription = "Imposter Neon Party Official Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Brand Headline
                Text(
                    text = "IMPOSTER",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    textAlign = TextAlign.Center,
                    color = TextPrimary
                )

                Text(
                    text = "NEON PARTY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center,
                    color = BrightCyan
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "“Trust no one.”",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = LightPurple,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(30.dp))

                // Action Buttons
                NeonButton(
                    text = "NEW GAME",
                    onClick = onPlay,
                    leadingIcon = Icons.Default.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_play_button"
                )

                if (hasSavedGame) {
                    Spacer(Modifier.height(12.dp))
                    NeonButton(
                        text = "CONTINUE",
                        onClick = onContinue,
                        isSecondary = true,
                        leadingIcon = Icons.Default.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_continue_button"
                    )
                }

                Spacer(Modifier.height(12.dp))

                NeonButton(
                    text = "RULES",
                    onClick = onHowToPlay,
                    isSecondary = true,
                    leadingIcon = Icons.Default.HelpOutline,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_how_to_play_button"
                )

                Spacer(Modifier.height(12.dp))

                NeonButton(
                    text = "SETTINGS & ABOUT",
                    onClick = onSettings,
                    isSecondary = true,
                    leadingIcon = Icons.Default.Settings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_settings_button"
                )

                Spacer(Modifier.height(28.dp))

                // Official Developer Branding Footer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "By Rudra",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Shadow Legion",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LightPurple,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Offline Party Game",
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = TextSecondary.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
