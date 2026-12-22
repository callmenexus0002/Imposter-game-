package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// PREMIUM NEON PARTY + MYSTERY + SOCIAL DEDUCTION COLOR SYSTEM
// ============================================================================

// Main Dark Base (Near-black / Deep Midnight Navy / Dark Purple)
val NeonBackground = Color(0xFF070814)     // Deep midnight near-black with subtle indigo undertone
val Background = Color(0xFF0A0D1E)         // Deep dark navy
val DarkContainer = Color(0xFF10142A)      // Rich dark purple-tinted container
val CardSurface = Color(0xFF141934)        // Translucent dark glass card surface
val CardSurfaceVariant = Color(0xFF1C2246) // Elevated dark glass panel

// Primary Accent (Vibrant Electric Purple / Violet for major interactive elements)
val PrimaryPurple = Color(0xFF8B5CF6)       // Electric Violet
val PrimaryViolet = Color(0xFF7C3AED)       // Deep Electric Violet
val LightPurple = Color(0xFFA78BFA)         // Soft lavender highlight

// Secondary Party Accents
val NeonCyan = Color(0xFF06B6D4)           // Electric Cyan
val BrightCyan = Color(0xFF22D3EE)         // Vivid Bright Cyan
val NeonPink = Color(0xFFEC4899)           // Hot Pink / Magenta
val BrightMagenta = Color(0xFFF43F5E)      // Vivid Magenta
val ElectricBlue = Color(0xFF3B82F6)       // Vibrant Blue
val NeonOrange = Color(0xFFF97316)         // Suspicion / Attention Orange
val NeonYellow = Color(0xFFFBBF24)         // Warning / Suspicion Yellow
val VictoryGold = Color(0xFFF59E0B)        // Victory / Achievement Gold
val SuccessEmerald = Color(0xFF10B981)     // Positive / Success Mint Green

// Imposter Visual Identity (Matte Black / Near-black + Deep Crimson Red)
val ImposterBlack = Color(0xFF0F080B)      // Matte near-black
val ImposterCard = Color(0xFF170C11)       // Dark obsidian crimson card
val ImposterRed = Color(0xFFE11D48)        // Crimson Red
val ImposterCrimson = Color(0xFFBE123C)    // Deep Crimson
val ImposterGlow = Color(0x66E11D48)       // Subtle Red Glow
val DangerRed = Color(0xFFEF4444)          // Alert / Danger Red

// ============================================================================
// UNIQUE STABLE PLAYER PALETTE (8 Distinct Party Colors)
// ============================================================================
val PlayerCyan = Color(0xFF00E5FF)         // Vivid Cyan
val PlayerElectricBlue = Color(0xFF3984FF) // Electric Blue
val PlayerPurple = Color(0xFF9B5CFF)       // Electric Purple
val PlayerMagenta = Color(0xFFFF42C8)      // Hot Magenta
val PlayerOrange = Color(0xFFFF9F43)       // Radiant Orange
val PlayerGold = Color(0xFFFFD54A)         // Bright Gold
val PlayerGreen = Color(0xFF48E28A)        // Neon Emerald Mint
val PlayerPink = Color(0xFFFF668C)         // Party Pink

val PlayerColors = listOf(
    PlayerCyan,
    PlayerElectricBlue,
    PlayerPurple,
    PlayerMagenta,
    PlayerOrange,
    PlayerGold,
    PlayerGreen,
    PlayerPink
)

fun getPlayerColor(colorIndex: Int): Color {
    return PlayerColors[Math.floorMod(colorIndex, PlayerColors.size)]
}

fun getPlayerCardTint(colorIndex: Int): Color {
    val baseColor = getPlayerColor(colorIndex)
    return baseColor.copy(alpha = 0.12f)
}

fun getPlayerBorderTint(colorIndex: Int): Color {
    val baseColor = getPlayerColor(colorIndex)
    return baseColor.copy(alpha = 0.55f)
}

// Ambient Glows & Card Borders
val PurpleGlow = Color(0x598B5CF6)         // rgba(139, 92, 246, 0.35)
val CyanGlow = Color(0x4006B6D4)           // rgba(6, 182, 212, 0.25)
val PinkGlow = Color(0x40EC4899)           // rgba(236, 72, 153, 0.25)
val CardBorder = Color(0x33A78BFA)         // rgba(167, 139, 250, 0.20)
val CardBorderCyan = Color(0x3322D3EE)     // Subtle cyan border
val CardBorderFocused = Color(0xFF8B5CF6)  // Active violet border

// Typography & Contrast
val TextPrimary = Color(0xFFF8FAFC)        // Crisp white / platinum
val TextSecondary = Color(0xFF94A3B8)      // Muted slate / lavender grey
val TextDark = Color(0xFF090A16)           // Dark contrast for bright buttons

// Backward-Compatibility Aliases
val PrimaryGreen = PrimaryPurple
val NeonGreenBright = BrightCyan
val DarkGreen = DarkContainer
val SoftGreen = LightPurple
val GreenGlow = PurpleGlow
val ImposterGreen = ImposterRed
val AccentGreen = BrightCyan
val LightMutedGreen = LightPurple
