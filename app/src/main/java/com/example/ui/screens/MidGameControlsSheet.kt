package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WordDatabase
import com.example.model.Player
import com.example.ui.components.NeonButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceVariant
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkContainer
import com.example.ui.theme.ImposterBlack
import com.example.ui.theme.ImposterCard
import com.example.ui.theme.ImposterRed
import com.example.ui.theme.LightPurple
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.getPlayerBorderTint
import com.example.ui.theme.getPlayerCardTint
import com.example.ui.theme.getPlayerColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MidGameControlsSheet(
    players: List<Player>,
    selectedCategoryIds: Set<String>,
    isMuted: Boolean,
    isMusicEnabled: Boolean,
    isSfxEnabled: Boolean,
    musicVolume: Float,
    sfxVolume: Float,
    discussionTimerSeconds: Int,
    onToggleMute: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onSetTimerDuration: (Int) -> Unit,
    onResetTimer: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onRenamePlayer: (String, String) -> Unit,
    onRemovePlayer: (String) -> Unit,
    onEndGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableStateOf(0) } // 0: Audio, 1: Timer, 2: Categories, 3: Players
    var playerBeingEdited by remember { mutableStateOf<Player?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var playerToRemoveWithWarning by remember { mutableStateOf<String?>(null) }

    // Rename Dialog
    if (playerBeingEdited != null) {
        AlertDialog(
            onDismissRequest = { playerBeingEdited = null },
            title = {
                Text("Rename Player", fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrightCyan,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = BrightCyan
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("midgame_rename_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = playerBeingEdited
                        if (p != null && renameInput.isNotBlank()) {
                            onRenamePlayer(p.id, renameInput.trim())
                        }
                        playerBeingEdited = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { playerBeingEdited = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardSurface
        )
    }

    // Safe Mid-Round Change Confirmation
    if (playerToRemoveWithWarning != null) {
        AlertDialog(
            onDismissRequest = { playerToRemoveWithWarning = null },
            title = {
                Text("Remove Player Mid-Game?", fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Text(
                    "This may affect the active round if this player was selected as the Imposter. Apply changes?",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        playerToRemoveWithWarning?.let { onRemovePlayer(it) }
                        playerToRemoveWithWarning = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ImposterCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ImposterRed)
                ) {
                    Text("APPLY", color = ImposterRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { playerToRemoveWithWarning = null }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = CardSurface
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ImposterBlack,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(CardBorder)
            )
        },
        modifier = Modifier.testTag("mid_game_controls_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GAME CONTROLS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = BrightCyan
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_midgame_controls_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Navigation Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkContainer)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val tabs = listOf("🔊 Audio", "⏱️ Timer", "🎯 Categories", "👥 Players")
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryPurple else Color.Transparent)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                            color = if (isSelected) Color.White else TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // AUDIO CONTROLS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Sound Effects Card
                        Surface(
                            color = DarkContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isMuted || !isSfxEnabled) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = BrightCyan,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Sound Effects", fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(if (isMuted) "Muted (Master)" else if (!isSfxEnabled) "Disabled" else "Active", fontSize = 11.sp, color = TextSecondary)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Volume", fontSize = 11.sp, color = TextSecondary)
                                        Spacer(Modifier.width(8.dp))
                                        Slider(
                                            value = sfxVolume,
                                            onValueChange = onSfxVolumeChange,
                                            modifier = Modifier.weight(1f),
                                            colors = SliderDefaults.colors(thumbColor = BrightCyan, activeTrackColor = BrightCyan)
                                        )
                                    }
                                }
                            }
                        }

                        // Background Music Card
                        Surface(
                            color = DarkContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isMuted || !isMusicEnabled) Icons.Default.MusicOff else Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = NeonPink,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Background Music", fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(if (isMuted) "Muted (Master)" else if (!isMusicEnabled) "Disabled" else "Cyber Party Loop", fontSize = 11.sp, color = TextSecondary)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Volume", fontSize = 11.sp, color = TextSecondary)
                                        Spacer(Modifier.width(8.dp))
                                        Slider(
                                            value = musicVolume,
                                            onValueChange = onMusicVolumeChange,
                                            modifier = Modifier.weight(1f),
                                            colors = SliderDefaults.colors(thumbColor = NeonPink, activeTrackColor = NeonPink)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TIMER CONTROLS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "DISCUSSION DURATION",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 60, 90, 120).forEach { sec ->
                                val isCur = discussionTimerSeconds == sec
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCur) PrimaryPurple else DarkContainer)
                                        .border(1.dp, if (isCur) BrightCyan else CardBorder, RoundedCornerShape(12.dp))
                                        .clickable { onSetTimerDuration(sec) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${sec}s",
                                        fontWeight = FontWeight.Black,
                                        color = if (isCur) Color.White else TextPrimary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onResetTimer(discussionTimerSeconds) },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkContainer),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = BrightCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Reset Discussion Timer", color = BrightCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                2 -> {
                    // CATEGORIES
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "CHANGE CATEGORIES (${selectedCategoryIds.size}/10)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(10.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WordDatabase.categories.forEach { cat ->
                                val isSelected = selectedCategoryIds.contains(cat.id)
                                Surface(
                                    color = if (isSelected) DarkContainer else CardSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.2.dp,
                                        if (isSelected) BrightCyan else CardBorder
                                    ),
                                    modifier = Modifier.clickable { onToggleCategory(cat.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cat.iconEmoji, fontSize = 14.sp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = cat.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) BrightCyan else TextPrimary
                                        )
                                        if (isSelected) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = BrightCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // PLAYERS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ACTIVE PLAYERS (${players.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )

                        players.forEach { player ->
                            val cardTint = getPlayerCardTint(player.colorIndex)
                            val borderTint = getPlayerBorderTint(player.colorIndex)

                            Surface(
                                color = cardTint,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.2.dp, borderTint),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PlayerAvatar(
                                        name = player.name,
                                        colorIndex = player.colorIndex,
                                        size = 36.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = player.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            playerBeingEdited = player
                                            renameInput = player.name
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename", tint = LightPurple, modifier = Modifier.size(16.dp))
                                    }
                                    if (players.size > 3) {
                                        IconButton(
                                            onClick = { playerToRemoveWithWarning = player.id },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = DangerRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // End game button option
            NeonButton(
                text = "END CURRENT GAME",
                onClick = {
                    onEndGame()
                    onDismiss()
                },
                isSecondary = true,
                leadingIcon = Icons.Default.Close,
                modifier = Modifier.fillMaxWidth(),
                testTag = "midgame_end_game_button"
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
