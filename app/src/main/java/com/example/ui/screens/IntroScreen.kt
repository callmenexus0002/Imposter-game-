package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.NeonBackground
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(
    onFinishIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.75f) }
    val logoAlpha = remember { Animatable(0f) }
    val partyGlowAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "partyPulse")
    val partyPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "partyPulse"
    )

    LaunchedEffect(Unit) {
        // Atmospheric soft electric purple & magenta glow appears
        partyGlowAlpha.animateTo(0.65f, animationSpec = tween(400))
        // Logo fades and scales into view
        logoAlpha.animateTo(1f, animationSpec = tween(500))
        logoScale.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
        // Subtle glow pulses, logo settles
        delay(700)
        // Transition smoothly to HOME
        onFinishIntro()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeonBackground)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinishIntro
            )
            .testTag("intro_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Soft electric purple & magenta atmospheric glow
        Box(
            modifier = Modifier
                .size(340.dp)
                .alpha(partyGlowAlpha.value)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PrimaryPurple.copy(alpha = 0.28f),
                            NeonPink.copy(alpha = 0.16f),
                            BrightCyan.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Logo with neon party pulsing halo
        Box(
            modifier = Modifier
                .size(250.dp)
                .scale(logoScale.value)
                .alpha(logoAlpha.value)
                .shadow(
                    elevation = 28.dp,
                    shape = RoundedCornerShape(32.dp),
                    spotColor = PrimaryPurple.copy(alpha = partyPulse)
                )
                .clip(RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.imposter_logo),
                contentDescription = "Imposter Neon Party Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Tap to skip hint
        Text(
            text = "Tap to skip",
            fontSize = 12.sp,
            color = TextSecondary.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}
