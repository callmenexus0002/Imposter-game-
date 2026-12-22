package com.example

import com.example.model.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

  private fun calculatePoints(
    imposterCount: Int,
    actualImposters: Set<String>,
    votedPlayers: Set<String>,
    allPlayers: List<Player>
  ): Map<String, Int> {
    val caughtImposters = actualImposters.intersect(votedPlayers).toList()
    val escapedImposters = actualImposters.subtract(votedPlayers).toList()
    val caughtCount = caughtImposters.size

    val scoreGains = mutableMapOf<String, Int>()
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
    return scoreGains
  }

  @Test
  fun `Rule 1A - 1 Imposter caught grants +1 to all innocents and +0 to imposter`() {
    val p1 = Player("p1", "Player 1", score = 2)
    val p2 = Player("p2", "Player 2", score = 1)
    val p3 = Player("p3", "Player 3", score = 4)
    val p4 = Player("p4", "Player 4", score = 3)
    val players = listOf(p1, p2, p3, p4)

    val actual = setOf("p3")
    val voted = setOf("p3")

    val gains = calculatePoints(1, actual, voted, players)

    assertEquals(1, gains["p1"])
    assertEquals(1, gains["p2"])
    assertEquals(0, gains["p3"])
    assertEquals(1, gains["p4"])

    // Cumulative scores
    assertEquals(3, p1.score + gains["p1"]!!)
    assertEquals(2, p2.score + gains["p2"]!!)
    assertEquals(4, p3.score + gains["p3"]!!)
    assertEquals(4, p4.score + gains["p4"]!!)
  }

  @Test
  fun `Rule 1B - 1 Imposter escaped grants +1 to imposter and +0 to innocents`() {
    val p1 = Player("p1", "Player 1", score = 2)
    val p2 = Player("p2", "Player 2", score = 1)
    val p3 = Player("p3", "Player 3", score = 4)
    val p4 = Player("p4", "Player 4", score = 3)
    val players = listOf(p1, p2, p3, p4)

    val actual = setOf("p3")
    val voted = setOf("p2")

    val gains = calculatePoints(1, actual, voted, players)

    assertEquals(0, gains["p1"])
    assertEquals(0, gains["p2"])
    assertEquals(1, gains["p3"])
    assertEquals(0, gains["p4"])

    // Cumulative scores
    assertEquals(2, p1.score + gains["p1"]!!)
    assertEquals(1, p2.score + gains["p2"]!!)
    assertEquals(5, p3.score + gains["p3"]!!)
    assertEquals(3, p4.score + gains["p4"]!!)
  }

  @Test
  fun `Case 2A - Both imposters caught grants +1 to innocents and +0 to both imposters`() {
    val p1 = Player("p1", "Player 1", score = 0)
    val p2 = Player("p2", "Player 2", score = 0)
    val p3 = Player("p3", "Player 3", score = 0)
    val p4 = Player("p4", "Player 4", score = 0)
    val p5 = Player("p5", "Player 5", score = 0)
    val players = listOf(p1, p2, p3, p4, p5)

    val actual = setOf("p2", "p5")
    val voted = setOf("p2", "p5")

    val gains = calculatePoints(2, actual, voted, players)

    assertEquals(1, gains["p1"])
    assertEquals(0, gains["p2"])
    assertEquals(1, gains["p3"])
    assertEquals(1, gains["p4"])
    assertEquals(0, gains["p5"])
  }

  @Test
  fun `Case 2B - Exactly one imposter caught grants +1 to escaped imposter and +0 to all others`() {
    val p1 = Player("p1", "Player 1", score = 0)
    val p2 = Player("p2", "Player 2", score = 0)
    val p3 = Player("p3", "Player 3", score = 0)
    val p4 = Player("p4", "Player 4", score = 0)
    val p5 = Player("p5", "Player 5", score = 0)
    val players = listOf(p1, p2, p3, p4, p5)

    val actual = setOf("p2", "p5")
    val voted = setOf("p2", "p4") // p2 is caught, p5 escaped, p4 is innocent

    val gains = calculatePoints(2, actual, voted, players)

    assertEquals(0, gains["p1"])
    assertEquals(0, gains["p2"]) // caught imposter
    assertEquals(0, gains["p3"])
    assertEquals(0, gains["p4"]) // innocent voted
    assertEquals(1, gains["p5"]) // escaped imposter
  }

  @Test
  fun `Case 2C - Neither imposter caught grants +1 to both imposters and +0 to innocents`() {
    val p1 = Player("p1", "Player 1", score = 0)
    val p2 = Player("p2", "Player 2", score = 0)
    val p3 = Player("p3", "Player 3", score = 0)
    val p4 = Player("p4", "Player 4", score = 0)
    val p5 = Player("p5", "Player 5", score = 0)
    val players = listOf(p1, p2, p3, p4, p5)

    val actual = setOf("p2", "p5")
    val voted = setOf("p1", "p4") // neither is imposter

    val gains = calculatePoints(2, actual, voted, players)

    assertEquals(0, gains["p1"])
    assertEquals(1, gains["p2"]) // imposter A
    assertEquals(0, gains["p3"])
    assertEquals(0, gains["p4"])
    assertEquals(1, gains["p5"]) // imposter B
  }
}
