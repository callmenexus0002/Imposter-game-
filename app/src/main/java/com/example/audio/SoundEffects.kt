package com.example.audio

/**
 * SoundEffects facade delegating to the centralized AudioManager.
 * Preserves 100% backward compatibility for all existing call sites while providing
 * dramatic imposter reveal, stealth escape, and party audio cues.
 */
object SoundEffects {
    var isMuted: Boolean
        get() = AudioManager.isMuted
        set(value) {
            AudioManager.isMuted = value
        }

    fun playClick() = AudioManager.playClick()
    fun playSelect() = AudioManager.playSelect()
    fun playReveal() = AudioManager.playSelect()
    fun playImposterReveal() = AudioManager.playImposterExposed()
    fun playSuccess() = AudioManager.playVictory()
    fun playVoteDone() = AudioManager.playVote()
    fun playTimerTick() = AudioManager.playTimerTick()
    fun playCountdownEnd() = AudioManager.playCountdownEnd()
    fun playRoundStart() = AudioManager.playRoundStart()

    // Specific event SFX
    fun playImposterExposed() = AudioManager.playImposterExposed()
    fun playImposterEscaped() = AudioManager.playImposterEscaped()
    fun playVictory() = AudioManager.playVictory()
    fun playDefeat() = AudioManager.playDefeat()
}
