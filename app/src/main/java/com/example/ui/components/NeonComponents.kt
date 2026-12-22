package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderFocused
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DarkContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ImposterBlack
import com.example.ui.theme.ImposterRed
import com.example.ui.theme.LightPurple
import com.example.ui.theme.NeonBackground
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

import com.example.ui.theme.PlayerColors
import com.example.ui.theme.getPlayerColor

// Vibrant, energetic player avatar palette (8 Unique Party Colors)
val PlayerAvatarColors = PlayerColors

@Composable
fun NeonBackground(
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "partyAtmosphere")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "animOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBackground)
    ) {
        // Atmospheric Neon Party Lighting (Deep Purple + Electric Blue + Subtle Magenta)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-right soft electric purple / violet atmospheric orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PrimaryPurple.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(width * 0.85f, height * 0.08f),
                    radius = width * 0.80f
                )
            )

            // Bottom-left deep electric blue / cyan haze orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(width * 0.12f, height * 0.90f),
                    radius = width * 0.75f
                )
            )

            // Center-top subtle magenta mystery glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(width * 0.50f, height * 0.40f),
                    radius = width * 0.60f
                )
            )

            // Subtle floating night-party particles
            val particleColors = listOf(
                LightPurple.copy(alpha = 0.24f),
                BrightCyan.copy(alpha = 0.22f),
                NeonPink.copy(alpha = 0.18f),
                ElectricBlue.copy(alpha = 0.20f)
            )
            val particleCount = 14
            for (i in 0 until particleCount) {
                val seedX = (i * 73) % 100 / 100f
                val seedY = (i * 47) % 100 / 100f
                val currentY = (seedY + animOffset) % 1.0f
                val px = seedX * width
                val py = currentY * height
                val radius = (1.5f + (i % 3) * 0.8f).dp.toPx()
                val color = particleColors[i % particleColors.size]
                drawCircle(color = color, radius = radius, center = Offset(px, py))
            }
        }

        content()
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CardBorder,
    glowColor: Color? = null,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val cardModifier = modifier
        .shadow(
            elevation = if (glowColor != null) 10.dp else 4.dp,
            shape = shape,
            ambientColor = Color.Black,
            spotColor = glowColor ?: PurpleGlow
        )
        .clip(shape)
        .background(CardSurface)
        .border(width = 1.2.dp, color = borderColor, shape = shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
            } else Modifier
        )

    Box(modifier = cardModifier) {
        // Subtle top glass highlight reflection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )
        content()
    }
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isSecondary: Boolean = false,
    leadingIcon: ImageVector? = null,
    testTag: String = "neon_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(120),
        label = "neonButtonScale"
    )

    if (isSecondary) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CardSurface.copy(alpha = 0.85f),
                contentColor = TextPrimary,
                disabledContentColor = TextSecondary,
                disabledContainerColor = CardSurface.copy(alpha = 0.4f)
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        PrimaryPurple.copy(alpha = 0.65f),
                        BrightCyan.copy(alpha = 0.65f)
                    )
                )
            ),
            contentPadding = PaddingValues(vertical = 16.dp, horizontal = 24.dp),
            modifier = modifier
                .height(56.dp)
                .scale(buttonScale)
                .shadow(
                    elevation = if (enabled) 4.dp else 0.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black,
                    spotColor = CyanGlow
                )
                .testTag(testTag)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingIcon != null) {
                    Icon(
                        leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) BrightCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = if (enabled) TextPrimary else TextSecondary
                )
            }
        }
    } else {
        // Smooth gradient: Purple -> Magenta -> Electric Blue
        val partyGradient = Brush.horizontalGradient(
            listOf(
                Color(0xFF7C3AED), // Deep Violet
                Color(0xFF8B5CF6), // Electric Purple
                Color(0xFFEC4899), // Neon Magenta
                Color(0xFF3B82F6)  // Electric Blue
            )
        )

        Button(
            onClick = onClick,
            enabled = enabled,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = CardSurface
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = modifier
                .height(56.dp)
                .scale(buttonScale)
                .shadow(
                    elevation = if (enabled) 12.dp else 0.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = PrimaryPurple,
                    spotColor = PurpleGlow
                )
                .testTag(testTag)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (enabled) partyGradient else Brush.linearGradient(listOf(CardBorder, CardBorder))
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Subtle glossy highlight sheen along the top edge
                if (enabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            leadingIcon,
                            contentDescription = null,
                            tint = if (enabled) Color.White else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        color = if (enabled) Color.White else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerAvatar(
    name: String,
    colorIndex: Int,
    size: Dp = 44.dp,
    isImposter: Boolean = false,
    modifier: Modifier = Modifier
) {
    val color = getPlayerColor(colorIndex)
    val initial = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isImposter) 8.dp else 5.dp,
                shape = CircleShape,
                spotColor = if (isImposter) ImposterRed else color
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isImposter) {
                        listOf(ImposterRed.copy(alpha = 0.7f), color.copy(alpha = 0.45f), ImposterBlack)
                    } else {
                        listOf(color, color.copy(alpha = 0.5f), DarkContainer)
                    }
                )
            )
            .border(
                width = if (isImposter) 2.dp else 1.4.dp,
                color = if (isImposter) ImposterRed else color.copy(alpha = 0.85f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = name,
            tint = Color.White,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun TopGameBar(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    modifier: Modifier = Modifier,
    roundNumber: Int? = null,
    onShowSettings: (() -> Unit)? = null,
    onShowMidGameControls: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (roundNumber != null) {
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, BrightCyan.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "ROUND $roundNumber",
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = BrightCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        } else {
            Text(
                text = "IMPOSTER EXPOSED",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                letterSpacing = 1.5.sp,
                color = BrightCyan
            )
        }

        Spacer(Modifier.weight(1f))

        IconButton(
            onClick = onToggleMute,
            modifier = Modifier.testTag("sound_toggle_button")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (isMuted) "Unmute sound" else "Mute sound",
                tint = if (isMuted) TextSecondary else BrightCyan
            )
        }

        IconButton(
            onClick = onShowRules,
            modifier = Modifier.testTag("rules_button")
        ) {
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = "How to play",
                tint = LightPurple
            )
        }

        if (onShowSettings != null) {
            IconButton(
                onClick = onShowSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings and About",
                    tint = LightPurple
                )
            }
        }

        if (onShowMidGameControls != null) {
            IconButton(
                onClick = onShowMidGameControls,
                modifier = Modifier.testTag("midgame_controls_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Game Controls",
                    tint = BrightCyan
                )
            }
        }
    }
}
