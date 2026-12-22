package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.components.NeonCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopGameBar
import com.example.ui.theme.*

@Composable
fun SetupScreen(
    players: List<Player>,
    imposterCount: Int,
    selectedCategoryIds: Set<String>,
    isMuted: Boolean,
    errorMessage: String?,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (String) -> Unit,
    onRenamePlayer: (String, String) -> Unit,
    onSetImposterCount: (Int) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectAllCategories: () -> Unit,
    onClearAllCategories: () -> Unit,
    onToggleMute: () -> Unit,
    onShowRules: () -> Unit,
    onStartGame: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerBeingEdited by remember { mutableStateOf<Player?>(null) }
    var renameInput by remember { mutableStateOf("") }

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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_player_input")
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
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    modifier = Modifier.testTag("confirm_rename_button")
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

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("setup_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = "GAME SETUP",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = TextPrimary
            )
            Spacer(Modifier.weight(1f))
            TopGameBar(
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                onShowRules = onShowRules,
                modifier = Modifier.width(110.dp)
            )
        }

        // Error Banner
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (errorMessage != null) {
                Surface(
                    color = DarkContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed)
                ) {
                    Text(
                        text = errorMessage,
                        color = DangerRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. PLAYERS SECTION
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLAYERS",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = BrightCyan
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "(${players.size})",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }

            items(players, key = { it.id }) { player ->
                val playerColor = getPlayerColor(player.colorIndex)
                val cardTint = getPlayerCardTint(player.colorIndex)
                val borderTint = getPlayerBorderTint(player.colorIndex)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardTint)
                        .border(1.2.dp, borderTint, RoundedCornerShape(16.dp))
                        .testTag("player_card_${player.name}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatar(
                            name = player.name,
                            colorIndex = player.colorIndex,
                            size = 40.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = player.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                playerBeingEdited = player
                                renameInput = player.name
                            },
                            modifier = Modifier.size(36.dp).testTag("edit_player_${player.name}")
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Rename player",
                                tint = LightPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (players.size > 3) {
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { onRemovePlayer(player.id) },
                                modifier = Modifier.size(36.dp).testTag("remove_player_${player.name}")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Remove player",
                                    tint = DangerRed.copy(alpha = 0.8f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ADD PLAYER BUTTON
            item {
                OutlinedButton(
                    onClick = onAddPlayer,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PrimaryPurple
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(PrimaryPurple.copy(alpha = 0.6f))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_player_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryPurple)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "+ ADD PLAYER",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            // 2. IMPOSTERS COUNT (Black card + Crimson edge for dangerous theme)
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "IMPOSTERS",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    color = ImposterRed
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val is1Selected = imposterCount == 1
                    val is2Selected = imposterCount == 2

                    // Option 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (is1Selected) ImposterCard else CardSurface)
                            .border(
                                width = if (is1Selected) 1.8.dp else 1.dp,
                                color = if (is1Selected) ImposterRed else CardBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSetImposterCount(1) }
                            .testTag("imposter_count_1"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "1 IMPOSTER",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = if (is1Selected) ImposterRed else TextSecondary
                        )
                    }

                    // Option 2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (is2Selected) ImposterCard else CardSurface)
                            .border(
                                width = if (is2Selected) 1.8.dp else 1.dp,
                                color = if (is2Selected) ImposterRed else CardBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSetImposterCount(2) }
                            .testTag("imposter_count_2"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "2 IMPOSTERS",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = if (is2Selected) ImposterRed else TextSecondary
                        )
                    }
                }
            }

            // 3. CATEGORIES SECTION
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CATEGORIES",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = BrightCyan
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${selectedCategoryIds.size} / 10 selected",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedCategoryIds.size in 1..10) LightPurple else DangerRed
                    )
                    Spacer(Modifier.weight(1f))

                    TextButton(
                        onClick = onSelectAllCategories,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("select_all_categories_button")
                    ) {
                        Text("Select 10", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrightCyan)
                    }

                    TextButton(
                        onClick = onClearAllCategories,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("clear_all_categories_button")
                    ) {
                        Text("Clear", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    }
                }
            }

            // 12 Category Cards
            items(WordDatabase.categories, key = { it.id }) { cat ->
                val isSelected = selectedCategoryIds.contains(cat.id)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) CardSurfaceVariant else CardSurface)
                        .border(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) PrimaryPurple else CardBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onToggleCategory(cat.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("category_card_${cat.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = cat.iconEmoji,
                            fontSize = 24.sp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                            Text(
                                text = cat.description,
                                fontSize = 12.sp,
                                color = TextSecondary.copy(alpha = 0.8f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) BrightCyan else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSelected) BrightCyan else CardBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = TextDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }

        // Bottom Sticky Action
        Surface(
            color = DarkContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            NeonButton(
                text = "START GAME",
                onClick = onStartGame,
                enabled = players.size >= 3 && selectedCategoryIds.isNotEmpty() && selectedCategoryIds.size <= 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                testTag = "start_game_button"
            )
        }
    }
}
