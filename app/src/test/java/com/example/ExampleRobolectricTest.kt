package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioManager
import com.example.data.GamePreferences
import com.example.data.WordDatabase
import com.example.model.GamePhase
import com.example.model.Player
import com.example.model.ResultCase
import com.example.ui.components.EmojiReactionType
import com.example.ui.theme.PlayerColors
import com.example.ui.theme.getPlayerColor
import com.example.viewmodel.ImposterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context matches app name`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Imposter Neon Party", appName)
  }

  @Test
  fun `verify all 15 categories exist and contain rich words`() {
    assertEquals(15, WordDatabase.categories.size)
    WordDatabase.categories.forEach { category ->
      assertTrue(
        "Category ${category.name} should have at least 35 words",
        category.words.size >= 35
      )
    }
  }

  @Test
  fun `verify player boundary limits minimum 3 and maximum 12`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    // Initial 3 players
    assertEquals(3, vm.uiState.value.players.size)

    // Cannot remove below 3
    vm.removePlayer(vm.uiState.value.players.first().id)
    assertEquals(3, vm.uiState.value.players.size)

    // Add up to 12
    repeat(12) { vm.addPlayer() }
    assertEquals(12, vm.uiState.value.players.size)

    // Cannot add 13th
    vm.addPlayer()
    assertEquals(12, vm.uiState.value.players.size)
  }

  @Test
  fun `verify category limits minimum 1 and maximum 10`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    // Select all selects at most 10
    vm.selectAllCategories()
    assertEquals(10, vm.uiState.value.selectedCategoryIds.size)

    // Cannot add 11th category
    val remainingCat = WordDatabase.categories.first { !vm.uiState.value.selectedCategoryIds.contains(it.id) }
    vm.toggleCategory(remainingCat.id)
    assertEquals(10, vm.uiState.value.selectedCategoryIds.size)
  }

  @Test
  fun `verify corrupted category recovery defaults safely`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = GamePreferences(context)

    // Save completely invalid categories
    prefs.saveSelectedCategories(setOf("invalid_1", "corrupted_xyz"))
    val recovered = prefs.getSelectedCategories()

    // Must fallback to safe default categories without crashing
    assertTrue(recovered.isNotEmpty())
    assertTrue(recovered.contains("animal_nature"))
  }

  @Test
  fun `verify imposter count clamped to 1 or 2`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    vm.setImposterCount(1)
    assertEquals(1, vm.uiState.value.imposterCount)

    vm.setImposterCount(2)
    assertEquals(2, vm.uiState.value.imposterCount)

    vm.setImposterCount(5) // Clamped
    assertEquals(2, vm.uiState.value.imposterCount)
  }

  @Test
  fun `verify main activity launches successfully`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).create()
    val activity = controller.get()
    assertNotNull(activity)
    assertFalse(activity.isFinishing)
  }

  @Test
  fun `verify full game cycle state progression without crash`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    assertEquals(GamePhase.HOME, vm.uiState.value.phase)

    // Navigate to Setup
    vm.onPlayClicked()
    assertEquals(GamePhase.SETUP, vm.uiState.value.phase)

    // Ensure at least 1 category selected and start game
    vm.selectAllCategories()
    vm.startGame()
    assertEquals(GamePhase.REVEAL_INTRO, vm.uiState.value.phase)
    assertNotNull(vm.uiState.value.activeRound)

    // Pass through players reveal
    val totalPlayers = vm.uiState.value.players.size
    for (i in 0 until totalPlayers) {
      vm.onRevealRoleTapped()
      assertEquals(GamePhase.REVEAL_ROLE, vm.uiState.value.phase)
      vm.onGotItClicked()
    }
    assertEquals(GamePhase.REVEAL_DONE, vm.uiState.value.phase)

    // Move to Discussion
    vm.onAllRolesDone()
    assertEquals(GamePhase.DISCUSSION, vm.uiState.value.phase)

    // Move to Voting
    vm.onStartVoting()
    assertEquals(GamePhase.VOTING, vm.uiState.value.phase)

    // Cast vote for required imposter count
    val requiredVotes = vm.uiState.value.imposterCount
    val playersToVote = vm.uiState.value.players.take(requiredVotes)
    playersToVote.forEach { vm.toggleVote(it.id) }
    vm.onVoteDone()

    // Result Phase
    assertEquals(GamePhase.RESULT, vm.uiState.value.phase)
    assertNotNull(vm.uiState.value.activeRound?.result)

    // Scoreboard Phase
    vm.onViewScoreboard()
    assertEquals(GamePhase.SCOREBOARD, vm.uiState.value.phase)

    // Next Round Phase
    vm.onNextRoundClicked()
    assertEquals(GamePhase.REVEAL_INTRO, vm.uiState.value.phase)
    assertEquals(2, vm.uiState.value.activeRound?.roundNumber)
  }

  @Test
  fun `verify 8 unique player colors and color stability`() {
    assertEquals(8, PlayerColors.size)
    // Ensure all 8 colors are distinct
    val uniqueColors = PlayerColors.toSet()
    assertEquals(8, uniqueColors.size)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    // Initial players have stable colorIndex
    val p1 = vm.uiState.value.players[0]
    val p2 = vm.uiState.value.players[1]
    val p3 = vm.uiState.value.players[2]

    assertEquals(0, p1.colorIndex)
    assertEquals(1, p2.colorIndex)
    assertEquals(2, p3.colorIndex)

    val colorP1 = getPlayerColor(p1.colorIndex)
    val colorP2 = getPlayerColor(p2.colorIndex)
    assertNotEquals(colorP1, colorP2)

    // Adding players assigns subsequent stable colors
    vm.addPlayer()
    val p4 = vm.uiState.value.players.last()
    assertEquals(3, p4.colorIndex)
  }

  @Test
  fun `verify audio toggles and volume controls in preferences and audio manager`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    // Master Mute
    val initialMuted = vm.uiState.value.isMuted
    vm.toggleMute()
    assertEquals(!initialMuted, vm.uiState.value.isMuted)
    assertEquals(!initialMuted, AudioManager.isMuted)

    // Music Toggle
    assertTrue(vm.uiState.value.isMusicEnabled)
    vm.toggleMusic()
    assertFalse(vm.uiState.value.isMusicEnabled)
    assertFalse(AudioManager.isMusicEnabled)

    // SFX Toggle
    assertTrue(vm.uiState.value.isSfxEnabled)
    vm.toggleSfx()
    assertFalse(vm.uiState.value.isSfxEnabled)
    assertFalse(AudioManager.isSfxEnabled)

    // Volume clamps
    vm.setMusicVolume(1.5f)
    assertEquals(1.0f, vm.uiState.value.musicVolume, 0.01f)
    vm.setSfxVolume(-0.5f)
    assertEquals(0.0f, vm.uiState.value.sfxVolume, 0.01f)
  }

  @Test
  fun `verify imposter exposed and escaped trigger distinct reactions`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = ImposterViewModel(context as android.app.Application)

    vm.selectAllCategories()
    vm.startGame()
    val activeRound = vm.uiState.value.activeRound!!
    val actualImposterId = activeRound.imposterIds.first()
    val innocentId = vm.uiState.value.players.first { !activeRound.imposterIds.contains(it.id) }.id

    // Test 1: Voting for actual imposter exposes the imposter!
    vm.onStartVoting()
    vm.toggleVote(actualImposterId)
    vm.onVoteDone()

    assertEquals(GamePhase.RESULT, vm.uiState.value.phase)
    assertEquals(EmojiReactionType.IMPOSTER_EXPOSED, vm.uiState.value.activeReaction)

    // Clear reaction
    vm.clearReaction()
    assertNull(vm.uiState.value.activeReaction)

    // Test 2: Starting new round resets reaction
    vm.onNextRoundClicked()
    assertNull(vm.uiState.value.activeReaction)
    val round2 = vm.uiState.value.activeRound!!
    val innocent2 = vm.uiState.value.players.first { !round2.imposterIds.contains(it.id) }.id

    // Voting for an innocent player allows the imposter to escape!
    vm.onStartVoting()
    vm.toggleVote(innocent2)
    vm.onVoteDone()

    assertEquals(GamePhase.RESULT, vm.uiState.value.phase)
    assertEquals(EmojiReactionType.IMPOSTER_ESCAPED, vm.uiState.value.activeReaction)
  }
}
