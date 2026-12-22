package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onResetAllData: () -> Unit,
    onDismiss: () -> Unit,
    isMusicEnabled: Boolean = true,
    isSfxEnabled: Boolean = true,
    musicVolume: Float = 0.40f,
    sfxVolume: Float = 0.85f,
    onToggleMusic: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onMusicVolumeChange: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {}
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardSurface)
            .border(1.2.dp, CardBorder, RoundedCornerShape(24.dp))
            .testTag("settings_dialog")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SETTINGS & ABOUT",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = BrightCyan
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close settings",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Sound Effects & Volume Card
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isMuted || !isSfxEnabled) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (isMuted || !isSfxEnabled) TextSecondary else BrightCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sound Effects",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isMuted) "Muted (Master)" else if (!isSfxEnabled) "Disabled" else "Active",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = !isMuted && isSfxEnabled,
                            onCheckedChange = { onToggleSfx() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryPurple,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = DarkContainer
                            )
                        )
                    }

                    if (!isMuted && isSfxEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volume", fontSize = 11.sp, color = TextSecondary)
                            Spacer(Modifier.width(10.dp))
                            Slider(
                                value = sfxVolume,
                                onValueChange = onSfxVolumeChange,
                                valueRange = 0f..1f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = BrightCyan,
                                    activeTrackColor = BrightCyan,
                                    inactiveTrackColor = CardBorder
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Background Music Card
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isMuted || !isMusicEnabled) Icons.Default.MusicOff else Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = if (isMuted || !isMusicEnabled) TextSecondary else NeonPink,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Party Ambience Music",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isMuted) "Muted (Master)" else if (!isMusicEnabled) "Disabled" else "Mystic Synth Loop",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = !isMuted && isMusicEnabled,
                            onCheckedChange = { onToggleMusic() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NeonPink,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = DarkContainer
                            )
                        )
                    }

                    if (!isMuted && isMusicEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volume", fontSize = 11.sp, color = TextSecondary)
                            Spacer(Modifier.width(10.dp))
                            Slider(
                                value = musicVolume,
                                onValueChange = onMusicVolumeChange,
                                valueRange = 0f..1f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = NeonPink,
                                    activeTrackColor = NeonPink,
                                    inactiveTrackColor = CardBorder
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Developer Info Card
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(16.dp),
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
                        text = "IMPOSTER NEON PARTY",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = BrightCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "By Rudra",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Shadow Legion",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LightPurple
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Offline Party Game • Android Edition",
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Reset Game Data option
            Surface(
                color = DarkContainer,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reset All Data",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Clears active game and scores",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    NeonButton(
                        text = "RESET",
                        onClick = {
                            onResetAllData()
                            onDismiss()
                        },
                        isSecondary = true,
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("reset_all_data_button")
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            NeonButton(
                text = "DONE",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                testTag = "settings_done_button"
            )
        }
    }
}
