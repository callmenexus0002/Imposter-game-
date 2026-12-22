package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GamePhase
import com.example.ui.components.NeonBackground as NeonBackgroundLayer
import com.example.ui.screens.DiscussionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayDialog
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.RevealScreen
import com.example.ui.screens.ScoreboardScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonBackground
import com.example.viewmodel.ImposterViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ImposterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.audio.AudioManager.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ImposterApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.example.audio.AudioManager.resumeMusic()
    }

    override fun onPause() {
        super.onPause()
        com.example.audio.AudioManager.pauseMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        com.example.audio.AudioManager.stopMusic()
    }
}

@Composable
fun ImposterApp(viewModel: ImposterViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showIntro by rememberSaveable { mutableStateOf(true) }

    if (showIntro) {
        IntroScreen(onFinishIntro = { showIntro = false })
        return
    }

    // Android back navigation handling
    BackHandler(enabled = state.phase != GamePhase.HOME) {
        when (state.phase) {
            GamePhase.SETUP -> viewModel.returnToHome()
            GamePhase.DISCUSSION,
            GamePhase.VOTING,
            GamePhase.SCOREBOARD -> viewModel.setShowEndGameConfirmation(true)
            GamePhase.RESULT -> viewModel.onViewScoreboard()
            else -> {
                // In privacy reveal, ignore back to prevent spoiling secret roles
            }
        }
    }

    Scaffold(
        containerColor = NeonBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            NeonBackgroundLayer {
                when (state.phase) {
                    GamePhase.HOME -> {
                        HomeScreen(
                            hasSavedGame = state.hasSavedGame,
                            isMuted = state.isMuted,
                            onPlay = viewModel::onPlayClicked,
                            onContinue = viewModel::onContinueClicked,
                            onHowToPlay = { viewModel.setShowRules(true) },
                            onSettings = { viewModel.setShowSettings(true) },
                            onToggleMute = viewModel::toggleMute
                        )
                    }

                    GamePhase.SETUP -> {
                        SetupScreen(
                            players = state.players,
                            imposterCount = state.imposterCount,
                            selectedCategoryIds = state.selectedCategoryIds,
                            isMuted = state.isMuted,
                            errorMessage = state.errorMessage,
                            onAddPlayer = viewModel::addPlayer,
                            onRemovePlayer = viewModel::removePlayer,
                            onRenamePlayer = viewModel::renamePlayer,
                            onSetImposterCount = viewModel::setImposterCount,
                            onToggleCategory = viewModel::toggleCategory,
                            onSelectAllCategories = viewModel::selectAllCategories,
                            onClearAllCategories = viewModel::clearAllCategories,
                            onToggleMute = viewModel::toggleMute,
                            onShowRules = { viewModel.setShowRules(true) },
                            onStartGame = viewModel::startGame,
                            onBack = viewModel::returnToHome
                        )
                    }

                    GamePhase.REVEAL_INTRO,
                    GamePhase.REVEAL_ROLE,
                    GamePhase.REVEAL_DONE -> {
                        val activeRound = state.activeRound
                        if (activeRound != null) {
                            RevealScreen(
                                phase = state.phase,
                                activeRound = activeRound,
                                players = state.players,
                                isMuted = state.isMuted,
                                onToggleMute = viewModel::toggleMute,
                                onShowRules = { viewModel.setShowRules(true) },
                                onRevealTapped = viewModel::onRevealRoleTapped,
                                onGotItClicked = viewModel::onGotItClicked,
                                onAllRolesDone = viewModel::onAllRolesDone
                            )
                        }
                    }

                    GamePhase.DISCUSSION -> {
                        val activeRound = state.activeRound
                        if (activeRound != null) {
                            DiscussionScreen(
                                categoryName = activeRound.categoryName,
                                roundNumber = activeRound.roundNumber,
                                timerSeconds = state.discussionTimerSeconds,
                                isTimerRunning = state.isTimerRunning,
                                isMuted = state.isMuted,
                                onToggleMute = viewModel::toggleMute,
                                onShowRules = { viewModel.setShowRules(true) },
                                onStartTimer = viewModel::startTimer,
                                onPauseTimer = viewModel::pauseTimer,
                                onResetTimer = viewModel::resetTimer,
                                onStartVoting = viewModel::onStartVoting
                            )
                        }
                    }

                    GamePhase.VOTING -> {
                        val activeRound = state.activeRound
                        if (activeRound != null) {
                            VotingScreen(
                                players = state.players,
                                imposterCount = state.imposterCount,
                                votedPlayerIds = activeRound.votedPlayerIds,
                                roundNumber = activeRound.roundNumber,
                                isMuted = state.isMuted,
                                errorMessage = state.errorMessage,
                                onToggleVote = viewModel::toggleVote,
                                onVoteDone = viewModel::onVoteDone,
                                onToggleMute = viewModel::toggleMute,
                                onShowRules = { viewModel.setShowRules(true) }
                            )
                        }
                    }

                    GamePhase.RESULT -> {
                        val activeRound = state.activeRound
                        val result = activeRound?.result
                        if (result != null) {
                            ResultScreen(
                                result = result,
                                players = state.players,
                                roundNumber = activeRound.roundNumber,
                                isMuted = state.isMuted,
                                onToggleMute = viewModel::toggleMute,
                                onShowRules = { viewModel.setShowRules(true) },
                                onViewScoreboard = viewModel::onViewScoreboard,
                                activeReaction = state.activeReaction,
                                onClearReaction = viewModel::clearReaction
                            )
                        }
                    }

                    GamePhase.SCOREBOARD -> {
                        ScoreboardScreen(
                            players = state.players,
                            lastResult = state.activeRound?.result,
                            roundNumber = state.activeRound?.roundNumber ?: 1,
                            isMuted = state.isMuted,
                            showEndGameConfirmation = state.showEndGameConfirmation,
                            onToggleMute = viewModel::toggleMute,
                            onShowRules = { viewModel.setShowRules(true) },
                            onNextRound = viewModel::onNextRoundClicked,
                            onEndGameClicked = { viewModel.setShowEndGameConfirmation(true) },
                            onConfirmEndGame = viewModel::confirmEndGame,
                            onCancelEndGame = viewModel::cancelEndGame
                        )
                    }
                }
            }

            // How To Play Dialog Modal
            if (state.showRulesModal) {
                HowToPlayDialog(
                    onDismiss = { viewModel.setShowRules(false) }
                )
            }

            // Settings & About Dialog Modal
            if (state.showSettingsModal) {
                SettingsDialog(
                    isMuted = state.isMuted,
                    onToggleMute = viewModel::toggleMute,
                    onResetAllData = viewModel::resetAllGameData,
                    onDismiss = { viewModel.setShowSettings(false) },
                    isMusicEnabled = state.isMusicEnabled,
                    isSfxEnabled = state.isSfxEnabled,
                    musicVolume = state.musicVolume,
                    sfxVolume = state.sfxVolume,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleSfx = viewModel::toggleSfx,
                    onMusicVolumeChange = viewModel::setMusicVolume,
                    onSfxVolumeChange = viewModel::setSfxVolume
                )
            }
        }
    }
}
