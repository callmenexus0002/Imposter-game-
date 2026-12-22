package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioManager
import com.example.audio.SoundEffects
import com.example.data.GamePreferences
import com.example.data.WordDatabase
import com.example.model.ActiveRound
import com.example.model.GamePhase
import com.example.model.GameResult
import com.example.model.Player
import com.example.model.ResultCase
import com.example.ui.components.EmojiReactionType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ImposterUiState(
    val phase: GamePhase = GamePhase.HOME,
    val players: List<Player> = emptyList(),
    val imposterCount: Int = 1,
    val selectedCategoryIds: Set<String> = emptySet(),
    val activeRound: ActiveRound? = null,
    val hasSavedGame: Boolean = false,
    val isMuted: Boolean = false,
    val isMusicEnabled: Boolean = true,
    val isSfxEnabled: Boolean = true,
    val musicVolume: Float = 0.40f,
    val sfxVolume: Float = 0.85f,
    val activeReaction: EmojiReactionType? = null,
    val showRulesModal: Boolean = false,
    val showSettingsModal: Boolean = false,
    val showMidGameControls: Boolean = false,
    val showEndGameConfirmation: Boolean = false,
    val discussionTimerSeconds: Int = 60,
    val isTimerRunning: Boolean = false,
    val errorMessage: String? = null
)

class ImposterViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(ImposterUiState())
    val uiState: StateFlow<ImposterUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        // Safe Player Recovery
        val savedPlayers = prefs.getPlayers() ?: defaultPlayers()

        // Safe Category Recovery
        val savedCategories = prefs.getSelectedCategories()

        val savedImposters = prefs.getImposterCount()
        val isMuted = prefs.isMuted()
        val isMusicEnabled = prefs.isMusicEnabled()
        val isSfxEnabled = prefs.isSfxEnabled()
        val musicVolume = prefs.getMusicVolume()
        val sfxVolume = prefs.getSfxVolume()

        AudioManager.isMuted = isMuted
        AudioManager.isMusicEnabled = isMusicEnabled
        AudioManager.isSfxEnabled = isSfxEnabled
        AudioManager.musicVolume = musicVolume
        AudioManager.sfxVolume = sfxVolume

        if (!isMuted && isMusicEnabled) {
            AudioManager.startMusic()
        }

        val hasSaved = prefs.hasActiveGame()
        val savedRound = if (hasSaved) prefs.getActiveRound() else null
        val savedPhase = if (hasSaved) prefs.getPhase() ?: GamePhase.HOME else GamePhase.HOME
        val savedTimer = prefs.getTimerSeconds()

        _uiState.value = _uiState.value.copy(
            players = savedPlayers,
            selectedCategoryIds = savedCategories,
            imposterCount = savedImposters,
            activeRound = savedRound,
            hasSavedGame = hasSaved,
            phase = if (hasSaved && savedRound != null && savedPhase != GamePhase.HOME) savedPhase else GamePhase.HOME,
            discussionTimerSeconds = savedTimer,
            isMuted = isMuted,
            isMusicEnabled = isMusicEnabled,
            isSfxEnabled = isSfxEnabled,
            musicVolume = musicVolume,
            sfxVolume = sfxVolume
        )
    }

    private fun defaultPlayers(): List<Player> {
        return listOf(
            Player(id = UUID.randomUUID().toString(), name = "Player 1", score = 0, colorIndex = 0),
            Player(id = UUID.randomUUID().toString(), name = "Player 2", score = 0, colorIndex = 1),
            Player(id = UUID.randomUUID().toString(), name = "Player 3", score = 0, colorIndex = 2)
        )
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        AudioManager.isMuted = newMuted
        prefs.setMuted(newMuted)
        _uiState.value = _uiState.value.copy(isMuted = newMuted)
        if (!newMuted) {
            AudioManager.playClick()
        }
    }

    fun toggleMusic() {
        val newMusic = !_uiState.value.isMusicEnabled
        AudioManager.isMusicEnabled = newMusic
        prefs.setMusicEnabled(newMusic)
        _uiState.value = _uiState.value.copy(isMusicEnabled = newMusic)
        AudioManager.playClick()
    }

    fun toggleSfx() {
        val newSfx = !_uiState.value.isSfxEnabled
        AudioManager.isSfxEnabled = newSfx
        prefs.setSfxEnabled(newSfx)
        _uiState.value = _uiState.value.copy(isSfxEnabled = newSfx)
        if (newSfx) {
            AudioManager.playClick()
        }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        AudioManager.musicVolume = clamped
        prefs.setMusicVolume(clamped)
        _uiState.value = _uiState.value.copy(musicVolume = clamped)
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        AudioManager.sfxVolume = clamped
        prefs.setSfxVolume(clamped)
        _uiState.value = _uiState.value.copy(sfxVolume = clamped)
    }

    fun clearReaction() {
        _uiState.value = _uiState.value.copy(activeReaction = null)
    }

    fun setShowRules(show: Boolean) {
        if (show) SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(showRulesModal = show)
    }

    fun setShowSettings(show: Boolean) {
        if (show) SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(showSettingsModal = show)
    }

    fun setShowMidGameControls(show: Boolean) {
        if (show) SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(showMidGameControls = show)
    }

    fun setDiscussionTimerDuration(seconds: Int) {
        val clamped = seconds.coerceIn(10, 300)
        prefs.saveTimerSeconds(clamped)
        _uiState.value = _uiState.value.copy(discussionTimerSeconds = clamped)
        SoundEffects.playClick()
    }

    fun setShowEndGameConfirmation(show: Boolean) {
        if (show) SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(showEndGameConfirmation = show)
    }

    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // --- HOME ACTIONS ---

    fun onPlayClicked() {
        SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(phase = GamePhase.SETUP)
        prefs.savePhase(GamePhase.SETUP)
    }

    fun onContinueClicked() {
        if (!_uiState.value.hasSavedGame) return
        SoundEffects.playClick()

        val activeRound = _uiState.value.activeRound
        if (activeRound != null) {
            val targetPhase = when {
                activeRound.result != null -> GamePhase.RESULT
                activeRound.votedPlayerIds.isNotEmpty() -> GamePhase.VOTING
                activeRound.currentRevealPlayerIndex < _uiState.value.players.size -> GamePhase.REVEAL_INTRO
                else -> GamePhase.DISCUSSION
            }
            _uiState.value = _uiState.value.copy(phase = targetPhase)
            prefs.savePhase(targetPhase)
        } else {
            startNewRound(isNextRound = true)
        }
    }

    // --- SETUP ACTIONS ---

    fun addPlayer() {
        val current = _uiState.value.players
        if (current.size >= 12) {
            _uiState.value = _uiState.value.copy(errorMessage = "Maximum 12 players supported")
            return
        }
        val nextNumber = current.size + 1
        val newPlayer = Player(
            id = UUID.randomUUID().toString(),
            name = "Player $nextNumber",
            score = 0,
            colorIndex = current.size % 8
        )
        val updated = current + newPlayer
        _uiState.value = _uiState.value.copy(players = updated, errorMessage = null)
        prefs.savePlayers(updated)
        SoundEffects.playSelect()
    }

    fun removePlayer(playerId: String) {
        val current = _uiState.value.players
        if (current.size <= 3) {
            _uiState.value = _uiState.value.copy(errorMessage = "Minimum 3 players required")
            return
        }
        val updated = current.filterNot { it.id == playerId }
        _uiState.value = _uiState.value.copy(players = updated, errorMessage = null)
        prefs.savePlayers(updated)
        SoundEffects.playClick()
    }

    fun renamePlayer(playerId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val updated = _uiState.value.players.map {
            if (it.id == playerId) it.copy(name = trimmed) else it
        }
        _uiState.value = _uiState.value.copy(players = updated)
        prefs.savePlayers(updated)
    }

    fun setImposterCount(count: Int) {
        val clamped = count.coerceIn(1, 2)
        if (clamped >= _uiState.value.players.size) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Imposters must be less than total players"
            )
            return
        }
        _uiState.value = _uiState.value.copy(imposterCount = clamped, errorMessage = null)
        prefs.saveImposterCount(clamped)
        SoundEffects.playSelect()
    }

    fun toggleCategory(categoryId: String) {
        val current = _uiState.value.selectedCategoryIds
        if (current.contains(categoryId)) {
            if (current.size <= 1) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "At least 1 category must remain selected"
                )
                return
            }
            val updated = current - categoryId
            _uiState.value = _uiState.value.copy(selectedCategoryIds = updated, errorMessage = null)
            prefs.saveSelectedCategories(updated)
            SoundEffects.playSelect()
        } else {
            if (current.size >= 10) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Maximum 10 categories can be selected"
                )
                return
            }
            val updated = current + categoryId
            _uiState.value = _uiState.value.copy(selectedCategoryIds = updated, errorMessage = null)
            prefs.saveSelectedCategories(updated)
            SoundEffects.playSelect()
        }
    }

    fun selectAllCategories() {
        val top10 = WordDatabase.categories.take(10).map { it.id }.toSet()
        _uiState.value = _uiState.value.copy(selectedCategoryIds = top10, errorMessage = null)
        prefs.saveSelectedCategories(top10)
        SoundEffects.playSelect()
    }

    fun clearAllCategories() {
        _uiState.value = _uiState.value.copy(
            selectedCategoryIds = emptySet(),
            errorMessage = "Please select at least 1 category"
        )
        prefs.saveSelectedCategories(emptySet())
        SoundEffects.playClick()
    }

    // --- GAME LAUNCH & ROUND LIFECYCLE ---

    fun startGame() {
        val state = _uiState.value
        if (state.players.size < 3) {
            _uiState.value = _uiState.value.copy(errorMessage = "Minimum 3 players required")
            return
        }
        if (state.selectedCategoryIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Select at least 1 category")
            return
        }
        if (state.selectedCategoryIds.size > 10) {
            _uiState.value = _uiState.value.copy(errorMessage = "Maximum 10 categories allowed")
            return
        }
        if (state.imposterCount >= state.players.size) {
            _uiState.value = _uiState.value.copy(errorMessage = "Imposters must be less than players")
            return
        }

        // Reset scores if starting a brand new game from setup
        val resetPlayers = state.players.map { it.copy(score = 0) }
        _uiState.value = _uiState.value.copy(players = resetPlayers)
        prefs.savePlayers(resetPlayers)

        startNewRound(isNextRound = false)
    }

    fun startNewRound(isNextRound: Boolean) {
        val state = _uiState.value
        val roundNum = if (isNextRound) prefs.getRoundNumber() + 1 else 1
        prefs.saveRoundNumber(roundNum)

        // Safe Category Selection
        val selectedCats = state.selectedCategoryIds.mapNotNull { WordDatabase.getCategoryById(it) }
        val category = if (selectedCats.isNotEmpty()) {
            selectedCats.random()
        } else {
            WordDatabase.categories.first()
        }

        // Smart Word Selection (Never crashes)
        val recentWords = prefs.getRecentWords().toMutableList()
        val availableWords = category.words.filterNot { recentWords.contains(it) }

        val secretWord = if (availableWords.isNotEmpty()) {
            availableWords.random()
        } else {
            recentWords.removeAll(category.words)
            if (category.words.isNotEmpty()) category.words.random() else "PLAYER"
        }

        recentWords.add(secretWord)
        prefs.saveRecentWords(recentWords)

        // Randomly pick Imposters
        val shuffledPlayers = state.players.shuffled()
        val impCount = state.imposterCount.coerceIn(1, (state.players.size - 1).coerceAtLeast(1))
        val imposterIds = shuffledPlayers.take(impCount).map { it.id }.toSet()

        val activeRound = ActiveRound(
            roundNumber = roundNum,
            secretWord = secretWord,
            categoryId = category.id,
            categoryName = category.name,
            imposterIds = imposterIds,
            currentRevealPlayerIndex = 0,
            isRevealed = false
        )

        prefs.setHasActiveGame(true)
        prefs.saveActiveRound(activeRound)
        prefs.savePhase(GamePhase.REVEAL_INTRO)

        _uiState.value = _uiState.value.copy(
            activeRound = activeRound,
            hasSavedGame = true,
            phase = GamePhase.REVEAL_INTRO,
            discussionTimerSeconds = 60,
            isTimerRunning = false,
            errorMessage = null,
            activeReaction = null
        )

        SoundEffects.playRoundStart()
    }

    // --- REVEAL PHASE ---

    fun onRevealRoleTapped() {
        val round = _uiState.value.activeRound ?: return
        val currentPlayer = _uiState.value.players.getOrNull(round.currentRevealPlayerIndex) ?: return
        val isImposter = round.imposterIds.contains(currentPlayer.id)

        val updatedRound = round.copy(isRevealed = true)
        _uiState.value = _uiState.value.copy(
            activeRound = updatedRound,
            phase = GamePhase.REVEAL_ROLE
        )
        prefs.saveActiveRound(updatedRound)
        prefs.savePhase(GamePhase.REVEAL_ROLE)

        if (isImposter) {
            SoundEffects.playImposterReveal()
        } else {
            SoundEffects.playReveal()
        }
    }

    fun onGotItClicked() {
        val round = _uiState.value.activeRound ?: return
        val nextIndex = round.currentRevealPlayerIndex + 1

        SoundEffects.playClick()

        if (nextIndex < _uiState.value.players.size) {
            val updatedRound = round.copy(
                currentRevealPlayerIndex = nextIndex,
                isRevealed = false
            )
            _uiState.value = _uiState.value.copy(
                activeRound = updatedRound,
                phase = GamePhase.REVEAL_INTRO
            )
            prefs.saveActiveRound(updatedRound)
            prefs.savePhase(GamePhase.REVEAL_INTRO)
        } else {
            val updatedRound = round.copy(isRevealed = false)
            _uiState.value = _uiState.value.copy(
                activeRound = updatedRound,
                phase = GamePhase.REVEAL_DONE
            )
            prefs.saveActiveRound(updatedRound)
            prefs.savePhase(GamePhase.REVEAL_DONE)
        }
    }

    fun onAllRolesDone() {
        SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(
            phase = GamePhase.DISCUSSION,
            discussionTimerSeconds = 60,
            isTimerRunning = false
        )
        prefs.savePhase(GamePhase.DISCUSSION)
    }

    // --- DISCUSSION PHASE & TIMER ---

    fun startTimer(seconds: Int = 60) {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(discussionTimerSeconds = seconds, isTimerRunning = true)
        prefs.saveTimerSeconds(seconds)
        SoundEffects.playClick()

        timerJob = viewModelScope.launch {
            while (_uiState.value.discussionTimerSeconds > 0 && _uiState.value.isTimerRunning) {
                delay(1000)
                val remaining = _uiState.value.discussionTimerSeconds - 1
                _uiState.value = _uiState.value.copy(discussionTimerSeconds = remaining)
                prefs.saveTimerSeconds(remaining)
                if (remaining in 1..5) {
                    SoundEffects.playTimerTick()
                }
            }
            _uiState.value = _uiState.value.copy(isTimerRunning = false)
            SoundEffects.playVoteDone()
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(isTimerRunning = false)
        SoundEffects.playClick()
    }

    fun resetTimer(seconds: Int = 60) {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(discussionTimerSeconds = seconds, isTimerRunning = false)
        prefs.saveTimerSeconds(seconds)
        SoundEffects.playClick()
    }

    fun onStartVoting() {
        timerJob?.cancel()
        SoundEffects.playClick()
        val round = _uiState.value.activeRound ?: return
        val updatedRound = round.copy(votedPlayerIds = emptySet())
        _uiState.value = _uiState.value.copy(
            activeRound = updatedRound,
            phase = GamePhase.VOTING
        )
        prefs.saveActiveRound(updatedRound)
        prefs.savePhase(GamePhase.VOTING)
    }

    // --- VOTING PHASE ---

    fun toggleVote(playerId: String) {
        val round = _uiState.value.activeRound ?: return
        val currentVotes = round.votedPlayerIds
        val requiredCount = _uiState.value.imposterCount

        if (requiredCount == 1) {
            val newVotes = if (currentVotes.contains(playerId)) emptySet() else setOf(playerId)
            val updatedRound = round.copy(votedPlayerIds = newVotes)
            _uiState.value = _uiState.value.copy(activeRound = updatedRound)
            prefs.saveActiveRound(updatedRound)
            SoundEffects.playSelect()
        } else {
            if (currentVotes.contains(playerId)) {
                val newVotes = currentVotes - playerId
                val updatedRound = round.copy(votedPlayerIds = newVotes)
                _uiState.value = _uiState.value.copy(activeRound = updatedRound)
                prefs.saveActiveRound(updatedRound)
                SoundEffects.playSelect()
            } else {
                if (currentVotes.size >= 2) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "You can only select exactly 2 players"
                    )
                    return
                }
                val newVotes = currentVotes + playerId
                val updatedRound = round.copy(votedPlayerIds = newVotes)
                _uiState.value = _uiState.value.copy(
                    activeRound = updatedRound,
                    errorMessage = null
                )
                prefs.saveActiveRound(updatedRound)
                SoundEffects.playSelect()
            }
        }
    }

    fun onVoteDone() {
        val round = _uiState.value.activeRound ?: return
        val voted = round.votedPlayerIds
        val required = _uiState.value.imposterCount

        if (voted.size != required) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please select exactly $required ${if (required == 1) "player" else "players"}"
            )
            return
        }

        val result = calculateResult(
            actualImposters = round.imposterIds,
            votedPlayers = voted,
            allPlayers = _uiState.value.players,
            secretWord = round.secretWord,
            categoryName = round.categoryName
        )

        val updatedPlayers = _uiState.value.players.map { player ->
            val gain = result.scoreGains[player.id] ?: 0
            player.copy(score = player.score + gain)
        }

        prefs.savePlayers(updatedPlayers)

        val updatedRound = round.copy(result = result)
        prefs.saveActiveRound(updatedRound)
        prefs.savePhase(GamePhase.RESULT)

        val isImposterExposed = result.resultCase == ResultCase.SINGLE_IMPOSTER_CAUGHT ||
                result.resultCase == ResultCase.TWO_IMPOSTERS_BOTH_CAUGHT ||
                result.resultCase == ResultCase.TWO_IMPOSTERS_ONE_CAUGHT

        val reaction = if (isImposterExposed) {
            SoundEffects.playImposterExposed()
            EmojiReactionType.IMPOSTER_EXPOSED
        } else {
            SoundEffects.playImposterEscaped()
            EmojiReactionType.IMPOSTER_ESCAPED
        }

        _uiState.value = _uiState.value.copy(
            players = updatedPlayers,
            activeRound = updatedRound,
            phase = GamePhase.RESULT,
            activeReaction = reaction
        )
    }

    private fun calculateResult(
        actualImposters: Set<String>,
        votedPlayers: Set<String>,
        allPlayers: List<Player>,
        secretWord: String,
        categoryName: String
    ): GameResult {
        val imposterCount = actualImposters.size
        val scoreGains = mutableMapOf<String, Int>()

        val caughtImposters = actualImposters.intersect(votedPlayers).toList()
        val escapedImposters = actualImposters.subtract(votedPlayers).toList()
        val caughtCount = caughtImposters.size

        // Calculate each player's score increment independently
        for (player in allPlayers) {
            val isActualImposter = actualImposters.contains(player.id)
            val isInnocent = !isActualImposter

            val points = if (imposterCount == 1) {
                val actualImposter = actualImposters.first()
                if (votedPlayers.contains(actualImposter)) {
                    if (isInnocent) 1 else 0
                } else {
                    if (isActualImposter) 1 else 0
                }
            } else {
                when (caughtCount) {
                    2 -> {
                        if (isInnocent) 1 else 0
                    }
                    1 -> {
                        if (escapedImposters.contains(player.id)) 1 else 0
                    }
                    else -> { // caughtCount == 0
                        if (isActualImposter) 1 else 0
                    }
                }
            }
            scoreGains[player.id] = points
        }

        val resultCase: ResultCase
        val headline: String
        val explanation: String

        if (imposterCount == 1) {
            val imposterId = actualImposters.first()
            val imposterPlayer = allPlayers.firstOrNull { it.id == imposterId }?.name ?: "Player"
            if (caughtCount == 1) {
                resultCase = ResultCase.SINGLE_IMPOSTER_CAUGHT
                headline = "IMPOSTER EXPOSED"
                explanation = "Imposter: $imposterPlayer\nThe group caught the Imposter! Innocents earn +1."
            } else {
                resultCase = ResultCase.SINGLE_IMPOSTER_ESCAPED
                headline = "IMPOSTER WINS"
                explanation = "Imposter: $imposterPlayer\nThe group voted incorrectly. Imposter earns +1."
            }
        } else {
            when (caughtCount) {
                2 -> {
                    resultCase = ResultCase.TWO_IMPOSTERS_BOTH_CAUGHT
                    headline = "BOTH IMPOSTERS EXPOSED"
                    val impNames = actualImposters.mapNotNull { id -> allPlayers.firstOrNull { it.id == id }?.name }.joinToString(" & ")
                    explanation = "Caught: $impNames\nBoth Imposters exposed! Innocents earn +1."
                }
                1 -> {
                    resultCase = ResultCase.TWO_IMPOSTERS_ONE_CAUGHT
                    headline = "ONE IMPOSTER EXPOSED"
                    val caughtName = allPlayers.firstOrNull { it.id == caughtImposters.first() }?.name ?: "Player"
                    val escapedName = allPlayers.firstOrNull { it.id == escapedImposters.first() }?.name ?: "Player"
                    explanation = "Caught: $caughtName (+0)\nEscaped: $escapedName (+1)\nInnocents earn +0."
                }
                else -> {
                    resultCase = ResultCase.TWO_IMPOSTERS_BOTH_ESCAPED
                    headline = "IMPOSTERS ESCAPED"
                    val impNames = actualImposters.mapNotNull { id -> allPlayers.firstOrNull { it.id == id }?.name }.joinToString(" & ")
                    explanation = "Imposters: $impNames\nNeither imposter caught. Both Imposters earn +1."
                }
            }
        }

        return GameResult(
            resultCase = resultCase,
            secretWord = secretWord,
            categoryName = categoryName,
            imposterIds = actualImposters.toList(),
            votedIds = votedPlayers.toList(),
            caughtImposterIds = caughtImposters,
            escapedImposterIds = escapedImposters,
            scoreGains = scoreGains,
            headline = headline,
            explanation = explanation
        )
    }

    // --- SCOREBOARD & NEXT ROUND ---

    fun onViewScoreboard() {
        SoundEffects.playClick()
        _uiState.value = _uiState.value.copy(phase = GamePhase.SCOREBOARD)
        prefs.savePhase(GamePhase.SCOREBOARD)
    }

    fun onNextRoundClicked() {
        startNewRound(isNextRound = true)
    }

    fun confirmEndGame() {
        prefs.clearGame()
        _uiState.value = _uiState.value.copy(
            activeRound = null,
            hasSavedGame = false,
            phase = GamePhase.HOME,
            showEndGameConfirmation = false
        )
        prefs.savePhase(GamePhase.HOME)
        SoundEffects.playClick()
    }

    fun cancelEndGame() {
        _uiState.value = _uiState.value.copy(showEndGameConfirmation = false)
        SoundEffects.playClick()
    }

    fun returnToHome() {
        _uiState.value = _uiState.value.copy(phase = GamePhase.HOME)
        prefs.savePhase(GamePhase.HOME)
        SoundEffects.playClick()
    }

    fun resetAllGameData() {
        prefs.clearGame()
        val defaultList = defaultPlayers()
        prefs.savePlayers(defaultList)
        prefs.saveSelectedCategories(GamePreferences.DEFAULT_CATEGORIES)
        prefs.saveImposterCount(1)
        _uiState.value = ImposterUiState(
            phase = GamePhase.HOME,
            players = defaultList,
            selectedCategoryIds = GamePreferences.DEFAULT_CATEGORIES,
            imposterCount = 1,
            hasSavedGame = false,
            isMuted = prefs.isMuted()
        )
        SoundEffects.playClick()
    }
}
