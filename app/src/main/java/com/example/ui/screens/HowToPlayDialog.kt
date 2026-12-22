package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlayDialog(
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardSurface)
            .border(1.2.dp, CardBorder, RoundedCornerShape(24.dp))
            .testTag("how_to_play_dialog")
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "HOW TO PLAY",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = BrightCyan
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_rules_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close rules",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            val rules = listOf(
                "Add 3 or more players and set names.",
                "Choose 1 or 2 Imposters to sneak in.",
                "Select 1 to 10 exciting categories.",
                "Pass the phone around in secret.",
                "Each player taps to see their private role.",
                "Innocents see the secret word and category. Imposters ONLY see the category!",
                "Discuss, question, and bluff to detect who doesn't know the word.",
                "Vote on who you think the Imposter is.",
                "Reveal the truth and calculate scores.",
                "Points are awarded based on deception or deduction.",
                "Start the next round with persistent scores!"
            )

            rules.forEachIndexed { index, rule ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(DarkContainer)
                            .border(1.dp, PrimaryPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrightCyan
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = rule,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Highlight special 2-imposter scoring rule
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⭐ Special 2-Imposter Rule",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = VictoryGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "If only ONE of the two imposters is caught, the caught imposter gets 0, the escaped imposter gets +1, and all other players get 0.",
                        fontSize = 13.sp,
                        color = LightPurple,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            NeonButton(
                text = "GOT IT!",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                testTag = "rules_got_it_button"
            )
        }
    }
}
