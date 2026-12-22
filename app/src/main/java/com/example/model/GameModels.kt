package com.example.model

data class Player(
    val id: String,
    val name: String,
    val score: Int = 0,
    val colorIndex: Int = 0
)

enum class GamePhase {
    HOME,
    SETUP,
    REVEAL_INTRO,  // "Pass the phone to Player X"
    REVEAL_ROLE,   // "Tap to reveal" -> shows Secret Word or Red Imposter
    REVEAL_DONE,   // "Everyone has seen their role" -> [ DONE ]
    DISCUSSION,    // "Talk. Question. Bluff."
    VOTING,        // Select 1 or 2 players -> [ VOTE DONE ]
    RESULT,        // Reveal imposters and score changes
    SCOREBOARD     // Current scores, Next Round, End Game
}

enum class ResultCase {
    SINGLE_IMPOSTER_CAUGHT,     // Case A1: +1 for innocents, 0 for imposter
    SINGLE_IMPOSTER_ESCAPED,    // Case A2: +1 for imposter, 0 for innocents
    TWO_IMPOSTERS_BOTH_CAUGHT,  // Case 1: +1 for innocents, 0 for both imposters
    TWO_IMPOSTERS_ONE_CAUGHT,   // Case 2 & 4: 0 for caught, +1 for escaped, 0 for innocents
    TWO_IMPOSTERS_BOTH_ESCAPED  // Case 3: +1 each for imposters, 0 for innocents
}

data class GameResult(
    val resultCase: ResultCase,
    val secretWord: String,
    val categoryName: String,
    val imposterIds: List<String>,
    val votedIds: List<String>,
    val caughtImposterIds: List<String>,
    val escapedImposterIds: List<String>,
    val scoreGains: Map<String, Int>,
    val headline: String,
    val explanation: String
)

data class ActiveRound(
    val roundNumber: Int,
    val secretWord: String,
    val categoryId: String,
    val categoryName: String,
    val imposterIds: Set<String>,
    val currentRevealPlayerIndex: Int = 0,
    val isRevealed: Boolean = false,
    val votedPlayerIds: Set<String> = emptySet(),
    val result: GameResult? = null
)
