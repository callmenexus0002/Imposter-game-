package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ActiveRound
import com.example.model.GamePhase
import com.example.model.Player
import org.json.JSONArray
import org.json.JSONObject

class GamePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("imposter_game_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PLAYERS = "key_players"
        private const val KEY_SELECTED_CATEGORIES = "key_selected_categories"
        private const val KEY_IMPOSTER_COUNT = "key_imposter_count"
        private const val KEY_RECENT_WORDS = "key_recent_words"
        private const val KEY_IS_MUTED = "key_is_muted"
        private const val KEY_IS_MUSIC_ENABLED = "key_is_music_enabled"
        private const val KEY_IS_SFX_ENABLED = "key_is_sfx_enabled"
        private const val KEY_MUSIC_VOLUME = "key_music_volume"
        private const val KEY_SFX_VOLUME = "key_sfx_volume"
        private const val KEY_HAS_ACTIVE_GAME = "key_has_active_game"
        private const val KEY_ROUND_NUMBER = "key_round_number"
        private const val KEY_ACTIVE_ROUND = "key_active_round"
        private const val KEY_GAME_PHASE = "key_game_phase"
        private const val KEY_TIMER_SECONDS = "key_timer_seconds"

        val DEFAULT_CATEGORIES = setOf("animal_nature", "games_leisure", "movies_tv", "technology")
    }

    fun savePlayers(players: List<Player>) {
        try {
            val array = JSONArray()
            players.forEach { p ->
                val obj = JSONObject()
                obj.put("id", p.id)
                obj.put("name", p.name)
                obj.put("score", p.score.coerceAtLeast(0))
                obj.put("colorIndex", p.colorIndex)
                array.put(obj)
            }
            prefs.edit().putString(KEY_PLAYERS, array.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getPlayers(): List<Player>? {
        val raw = prefs.getString(KEY_PLAYERS, null) ?: return null
        return try {
            val array = JSONArray(raw)
            val list = mutableListOf<Player>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "").ifEmpty { "p_$i" }
                val name = obj.optString("name", "Player ${i + 1}")
                val score = obj.optInt("score", 0).coerceAtLeast(0)
                val colorIndex = obj.optInt("colorIndex", i % 8)
                list.add(Player(id = id, name = name, score = score, colorIndex = colorIndex))
            }
            if (list.size >= 3) list else null
        } catch (_: Exception) {
            null
        }
    }

    fun saveSelectedCategories(categoryIds: Set<String>) {
        try {
            val array = JSONArray(categoryIds.toList())
            prefs.edit().putString(KEY_SELECTED_CATEGORIES, array.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getSelectedCategories(): Set<String> {
        val validCategoryIds = WordDatabase.categories.map { it.id }.toSet()
        val raw = prefs.getString(KEY_SELECTED_CATEGORIES, null) ?: return DEFAULT_CATEGORIES
        return try {
            val array = JSONArray(raw)
            val set = mutableSetOf<String>()
            for (i in 0 until array.length()) {
                val catId = array.getString(i)
                if (validCategoryIds.contains(catId)) {
                    set.add(catId)
                }
            }
            if (set.isNotEmpty()) set else DEFAULT_CATEGORIES
        } catch (_: Exception) {
            DEFAULT_CATEGORIES
        }
    }

    fun saveImposterCount(count: Int) {
        prefs.edit().putInt(KEY_IMPOSTER_COUNT, count.coerceIn(1, 2)).apply()
    }

    fun getImposterCount(): Int {
        return prefs.getInt(KEY_IMPOSTER_COUNT, 1).coerceIn(1, 2)
    }

    fun saveRecentWords(words: List<String>) {
        try {
            val array = JSONArray(words.takeLast(60))
            prefs.edit().putString(KEY_RECENT_WORDS, array.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getRecentWords(): List<String> {
        val raw = prefs.getString(KEY_RECENT_WORDS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val list = mutableListOf<String>()
            for (i in 0 until array.length()) {
                list.add(array.getString(i))
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun setMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_IS_MUTED, muted).apply()
    }

    fun isMuted(): Boolean {
        return prefs.getBoolean(KEY_IS_MUTED, false)
    }

    fun setMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_MUSIC_ENABLED, enabled).apply()
    }

    fun isMusicEnabled(): Boolean {
        return prefs.getBoolean(KEY_IS_MUSIC_ENABLED, true)
    }

    fun setSfxEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_SFX_ENABLED, enabled).apply()
    }

    fun isSfxEnabled(): Boolean {
        return prefs.getBoolean(KEY_IS_SFX_ENABLED, true)
    }

    fun setMusicVolume(volume: Float) {
        prefs.edit().putFloat(KEY_MUSIC_VOLUME, volume.coerceIn(0f, 1f)).apply()
    }

    fun getMusicVolume(): Float {
        return prefs.getFloat(KEY_MUSIC_VOLUME, 0.40f).coerceIn(0f, 1f)
    }

    fun setSfxVolume(volume: Float) {
        prefs.edit().putFloat(KEY_SFX_VOLUME, volume.coerceIn(0f, 1f)).apply()
    }

    fun getSfxVolume(): Float {
        return prefs.getFloat(KEY_SFX_VOLUME, 0.85f).coerceIn(0f, 1f)
    }

    fun setHasActiveGame(active: Boolean) {
        prefs.edit().putBoolean(KEY_HAS_ACTIVE_GAME, active).apply()
    }

    fun hasActiveGame(): Boolean {
        return prefs.getBoolean(KEY_HAS_ACTIVE_GAME, false)
    }

    fun saveRoundNumber(round: Int) {
        prefs.edit().putInt(KEY_ROUND_NUMBER, round.coerceAtLeast(1)).apply()
    }

    fun getRoundNumber(): Int {
        return prefs.getInt(KEY_ROUND_NUMBER, 1).coerceAtLeast(1)
    }

    fun saveActiveRound(round: ActiveRound?) {
        if (round == null) {
            prefs.edit().remove(KEY_ACTIVE_ROUND).apply()
            return
        }
        try {
            val obj = JSONObject()
            obj.put("roundNumber", round.roundNumber)
            obj.put("secretWord", round.secretWord)
            obj.put("categoryId", round.categoryId)
            obj.put("categoryName", round.categoryName)
            obj.put("currentRevealPlayerIndex", round.currentRevealPlayerIndex)
            obj.put("isRevealed", round.isRevealed)

            val impArray = JSONArray(round.imposterIds.toList())
            obj.put("imposterIds", impArray)

            val voteArray = JSONArray(round.votedPlayerIds.toList())
            obj.put("votedPlayerIds", voteArray)

            prefs.edit().putString(KEY_ACTIVE_ROUND, obj.toString()).apply()
        } catch (_: Exception) {}
    }

    fun getActiveRound(): ActiveRound? {
        val raw = prefs.getString(KEY_ACTIVE_ROUND, null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val impArray = obj.getJSONArray("imposterIds")
            val impSet = mutableSetOf<String>()
            for (i in 0 until impArray.length()) impSet.add(impArray.getString(i))

            val voteArray = obj.optJSONArray("votedPlayerIds")
            val voteSet = mutableSetOf<String>()
            if (voteArray != null) {
                for (i in 0 until voteArray.length()) voteSet.add(voteArray.getString(i))
            }

            ActiveRound(
                roundNumber = obj.getInt("roundNumber"),
                secretWord = obj.getString("secretWord"),
                categoryId = obj.getString("categoryId"),
                categoryName = obj.getString("categoryName"),
                imposterIds = impSet,
                currentRevealPlayerIndex = obj.optInt("currentRevealPlayerIndex", 0),
                isRevealed = obj.optBoolean("isRevealed", false),
                votedPlayerIds = voteSet
            )
        } catch (_: Exception) {
            null
        }
    }

    fun savePhase(phase: GamePhase) {
        prefs.edit().putString(KEY_GAME_PHASE, phase.name).apply()
    }

    fun getPhase(): GamePhase? {
        val raw = prefs.getString(KEY_GAME_PHASE, null) ?: return null
        return try {
            GamePhase.valueOf(raw)
        } catch (_: Exception) {
            null
        }
    }

    fun saveTimerSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_TIMER_SECONDS, seconds).apply()
    }

    fun getTimerSeconds(): Int {
        return prefs.getInt(KEY_TIMER_SECONDS, 60)
    }

    fun clearGame() {
        prefs.edit()
            .remove(KEY_HAS_ACTIVE_GAME)
            .remove(KEY_ROUND_NUMBER)
            .remove(KEY_ACTIVE_ROUND)
            .remove(KEY_GAME_PHASE)
            .apply()
    }
}
