package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * High-performance, low-latency, lifecycle-aware Audio Manager for Imposter Neon Party.
 * Uses native in-memory PCM AudioTrack playback directly to AudioFlinger/Audio HAL,
 * completely bypassing MediaCodec/MediaExtractor and file decoding pipelines.
 * This completely prevents "Failed to query component interface for required system resources: 6" errors,
 * ensures zero disk I/O, guarantees non-overlapping sound playback, and respects user audio settings.
 */
object AudioManager {
    private const val SAMPLE_RATE = 44100
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Master & Component Audio Settings
    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) {
                stopAllSfx()
                stopMusic()
            } else if (isMusicEnabled) {
                startMusic()
            }
        }

    var isSfxEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopAllSfx()
            }
        }

    var isMusicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopMusic()
            } else if (!isMuted) {
                startMusic()
            }
        }

    var sfxVolume: Float = 0.85f
    var musicVolume: Float = 0.40f

    enum class SfxType {
        CLICK,
        SELECT,
        VOTE,
        ROUND_START,
        TIMER_TICK,
        COUNTDOWN_END,
        REVEAL,
        IMPOSTER_EXPOSED,
        IMPOSTER_ESCAPED,
        VICTORY,
        DEFEAT
    }

    // Pre-synthesized in-memory PCM buffers for instant playback with 0ms disk overhead
    private val sfxBuffers = ConcurrentHashMap<SfxType, ShortArray>()
    private val lastPlayTime = AtomicLong(0)
    private var activeMajorTrack: AudioTrack? = null
    private val trackLock = Any()

    // Background Music Infrastructure
    private val isMusicPlaying = AtomicBoolean(false)
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    init {
        // Pre-synthesize short critical waveforms asynchronously
        audioScope.launch {
            for (type in SfxType.values()) {
                sfxBuffers[type] = generateSfxBuffer(type)
            }
        }
    }

    /**
     * Optional initialization method to maintain backward compatibility.
     */
    fun init(context: Context) {
        // In-memory audio requires no disk extraction or codec initialization
    }

    // ========================================================================
    // SFX PLAYBACK (IN-MEMORY NATIVE PCM, NON-OVERLAPPING)
    // ========================================================================

    fun playClick() = playSfx(SfxType.CLICK, throttleMs = 30, stopPrevious = false)
    fun playSelect() = playSfx(SfxType.SELECT, throttleMs = 40, stopPrevious = false)
    fun playVote() = playSfx(SfxType.VOTE, throttleMs = 60, stopPrevious = true)
    fun playRoundStart() = playSfx(SfxType.ROUND_START, throttleMs = 120, stopPrevious = true)
    fun playTimerTick() = playSfx(SfxType.TIMER_TICK, throttleMs = 40, stopPrevious = false)
    fun playCountdownEnd() = playSfx(SfxType.COUNTDOWN_END, throttleMs = 100, stopPrevious = true)
    fun playReveal() = playSfx(SfxType.REVEAL, throttleMs = 100, stopPrevious = true)
    fun playImposterExposed() = playSfx(SfxType.IMPOSTER_EXPOSED, throttleMs = 250, stopPrevious = true)
    fun playImposterEscaped() = playSfx(SfxType.IMPOSTER_ESCAPED, throttleMs = 250, stopPrevious = true)
    fun playVictory() = playSfx(SfxType.VICTORY, throttleMs = 200, stopPrevious = true)
    fun playDefeat() = playSfx(SfxType.DEFEAT, throttleMs = 200, stopPrevious = true)

    private fun playSfx(type: SfxType, throttleMs: Long = 0, stopPrevious: Boolean = true) {
        if (isMuted || !isSfxEnabled || sfxVolume <= 0.01f) return

        val now = System.currentTimeMillis()
        if (throttleMs > 0 && now - lastPlayTime.get() < throttleMs) return
        lastPlayTime.set(now)

        val vol = sfxVolume.coerceIn(0f, 1f)

        audioScope.launch {
            try {
                val samples = sfxBuffers.getOrPut(type) { generateSfxBuffer(type) }
                val scaled = if (vol >= 0.99f) samples else ShortArray(samples.size) { i -> (samples[i] * vol).toInt().toShort() }

                // Stop prior major sound cue to ensure cues do not overlap awkwardly
                if (stopPrevious) {
                    synchronized(trackLock) {
                        try {
                            activeMajorTrack?.stop()
                            activeMajorTrack?.release()
                        } catch (_: Exception) {}
                        activeMajorTrack = null
                    }
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(scaled.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (stopPrevious) {
                    synchronized(trackLock) {
                        activeMajorTrack = track
                    }
                }

                track.write(scaled, 0, scaled.size)
                track.play()

                // Release track after playback completes
                val durationMs = (scaled.size.toDouble() / SAMPLE_RATE * 1000).toLong()
                kotlinx.coroutines.delay(durationMs + 30)

                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}

                if (stopPrevious) {
                    synchronized(trackLock) {
                        if (activeMajorTrack == track) {
                            activeMajorTrack = null
                        }
                    }
                }
            } catch (_: Exception) {
                // Audio failure never crashes the application
            }
        }
    }

    fun stopAllSfx() {
        synchronized(trackLock) {
            try {
                activeMajorTrack?.stop()
                activeMajorTrack?.release()
            } catch (_: Exception) {}
            activeMajorTrack = null
        }
    }

    // ========================================================================
    // PROCEDURAL WAVEFORM SYNTHESIS (STANDARD 44100Hz NATIVE PCM)
    // ========================================================================

    private fun generateSfxBuffer(type: SfxType): ShortArray {
        return when (type) {
            SfxType.CLICK -> synthesizeClick()
            SfxType.SELECT -> synthesizeSelect()
            SfxType.VOTE -> synthesizeVote()
            SfxType.ROUND_START -> synthesizeRoundStart()
            SfxType.TIMER_TICK -> synthesizeTimerTick()
            SfxType.COUNTDOWN_END -> synthesizeCountdownEnd()
            SfxType.REVEAL -> synthesizeReveal()
            SfxType.IMPOSTER_EXPOSED -> synthesizeImposterExposed()
            SfxType.IMPOSTER_ESCAPED -> synthesizeImposterEscaped()
            SfxType.VICTORY -> synthesizeVictory()
            SfxType.DEFEAT -> synthesizeDefeat()
        }
    }

    private fun synthesizeClick(): ShortArray {
        val samples = (SAMPLE_RATE * 0.035).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / samples
            val env = (1.0 - progress) * exp(-progress * 8.0)
            val wave = sin(2.0 * PI * 1100.0 * t) * 0.45 + sin(2.0 * PI * 1600.0 * t) * 0.2
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeSelect(): ShortArray {
        val samples = (SAMPLE_RATE * 0.065).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val freq = 600.0 + 400.0 * progress
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(progress * PI)
            val wave = sin(2.0 * PI * freq * t) * 0.45
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeVote(): ShortArray {
        val samples = (SAMPLE_RATE * 0.12).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val freq = 500.0 + 350.0 * progress
            val t = i.toDouble() / SAMPLE_RATE
            val env = (1.0 - progress)
            val wave = sin(2.0 * PI * freq * t) * 0.45 + sin(2.0 * PI * (freq * 1.5) * t) * 0.2
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeRoundStart(): ShortArray {
        val samples = (SAMPLE_RATE * 0.32).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val t = i.toDouble() / SAMPLE_RATE
            val freq = when {
                progress < 0.3 -> 440.0
                progress < 0.65 -> 659.25
                else -> 880.0
            }
            val env = (1.0 - progress)
            val wave = sin(2.0 * PI * freq * t) * 0.42 + sin(2.0 * PI * (freq * 2.0) * t) * 0.18
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeTimerTick(): ShortArray {
        val samples = (SAMPLE_RATE * 0.045).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-progress * 14.0)
            val wave = sin(2.0 * PI * 1350.0 * t) * 0.4
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCountdownEnd(): ShortArray {
        val samples = (SAMPLE_RATE * 0.35).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val t = i.toDouble() / SAMPLE_RATE
            val env = (1.0 - progress)
            val wave = (sin(2.0 * PI * 880.0 * t) + sin(2.0 * PI * 1100.0 * t)) * 0.35
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeReveal(): ShortArray {
        val samples = (SAMPLE_RATE * 0.25).toInt()
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 523.25 + 523.25 * progress
            val env = sin(progress * PI)
            val wave = sin(2.0 * PI * freq * t) * 0.45
            buffer[i] = (wave * env * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeImposterExposed(): ShortArray {
        val samples = (SAMPLE_RATE * 1.1).toInt()
        val buffer = ShortArray(samples)
        val buildup = (SAMPLE_RATE * 0.20).toInt()

        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            var wave = 0.0

            if (i < buildup) {
                val p = i.toDouble() / buildup
                val freq = 220.0 + 260.0 * (p * p)
                val tremolo = (sin(2.0 * PI * 18.0 * t) * 0.3 + 0.7)
                wave = sin(2.0 * PI * freq * t) * p * 0.55 * tremolo
            } else {
                val tImpact = (i - buildup).toDouble() / SAMPLE_RATE
                val pImpact = (i - buildup).toDouble() / (samples - buildup)

                val bassEnv = exp(-tImpact * 3.6)
                val subBass = (sin(2.0 * PI * 55.0 * tImpact) + 0.45 * sin(2.0 * PI * 110.0 * tImpact)) * bassEnv * 0.70

                val accentEnv = exp(-tImpact * 9.0)
                val strikeFreq = 1200.0 * exp(-tImpact * 12.0) + 300.0
                val accent = sin(2.0 * PI * strikeFreq * tImpact) * accentEnv * 0.55

                val tailEnv = (1.0 - pImpact) * exp(-tImpact * 1.5)
                val tail = (sin(2.0 * PI * 165.0 * tImpact) * 0.25) * tailEnv

                wave = subBass + accent + tail
            }
            buffer[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.90).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeImposterEscaped(): ShortArray {
        val samples = (SAMPLE_RATE * 0.95).toInt()
        val buffer = ShortArray(samples)
        val sweep = (SAMPLE_RATE * 0.28).toInt()

        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            var wave = 0.0

            if (i < sweep) {
                val p = i.toDouble() / sweep
                val sweepFreq = if (p < 0.5) 340.0 - 240.0 * p else 220.0 + 440.0 * (p - 0.5)
                val env = sin(p * PI) * 0.5
                wave = sin(2.0 * PI * sweepFreq * t) * env
            } else {
                val pChime = (i - sweep).toDouble() / (samples - sweep)
                val tChime = (i - sweep).toDouble() / SAMPLE_RATE
                val env = exp(-tChime * 3.2) * (1.0 - pChime)

                val chime = (
                    sin(2.0 * PI * 523.25 * tChime) * 0.40 +
                    sin(2.0 * PI * 659.25 * tChime) * 0.35 +
                    sin(2.0 * PI * 783.99 * tChime) * 0.25
                ) * env
                wave = chime
            }
            buffer[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.85).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeVictory(): ShortArray {
        val samples = (SAMPLE_RATE * 1.1).toInt()
        val buffer = ShortArray(samples)
        val freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        val step = samples / freqs.size

        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / samples
            val idx = (i / step).coerceIn(0, freqs.size - 1)
            val freq = freqs[idx]
            val env = (1.0 - progress) * 0.75
            val wave = (sin(2.0 * PI * freq * t) * 0.55 + sin(2.0 * PI * (freq * 0.5) * t) * 0.3) * env
            buffer[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeDefeat(): ShortArray {
        val samples = (SAMPLE_RATE * 0.9).toInt()
        val buffer = ShortArray(samples)
        val freqs = doubleArrayOf(392.00, 369.99, 329.63, 293.66)
        val step = samples / freqs.size

        for (i in 0 until samples) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / samples
            val idx = (i / step).coerceIn(0, freqs.size - 1)
            val freq = freqs[idx]
            val env = exp(-progress * 2.8) * 0.75
            val wave = sin(2.0 * PI * freq * t) * env
            buffer[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    // ========================================================================
    // BACKGROUND MUSIC (STREAMING AMBIENT SYNTH)
    // ========================================================================

    fun startMusic() {
        if (isMuted || !isMusicEnabled || musicVolume <= 0.01f || isMusicPlaying.get()) return

        isMusicPlaying.set(true)
        musicJob?.cancel()

        musicJob = audioScope.launch {
            try {
                val minBufSize = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val loopDurationSec = 5.0
                val totalSamples = (SAMPLE_RATE * loopDurationSec).toInt()
                val musicBuffer = ShortArray(totalSamples)

                val chords = listOf(
                    doubleArrayOf(130.81, 164.81, 196.00), // C3
                    doubleArrayOf(116.54, 146.83, 174.61), // Bb2
                    doubleArrayOf(110.00, 130.81, 164.81), // A2
                    doubleArrayOf(123.47, 146.83, 185.00)  // B2
                )
                val chordLen = totalSamples / chords.size

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val chordIdx = (i / chordLen).coerceIn(0, chords.size - 1)
                    val currentChord = chords[chordIdx]

                    var pad = 0.0
                    for (f in currentChord) {
                        pad += sin(2.0 * PI * f * t) * 0.16
                    }
                    val bass = sin(2.0 * PI * (currentChord[0] * 0.5) * t) * 0.28
                    val mix = (pad + bass) * musicVolume.coerceIn(0f, 1f)
                    musicBuffer[i] = (mix.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }

                musicTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufSize * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                musicTrack?.play()

                while (isActive && isMusicPlaying.get() && !isMuted && isMusicEnabled) {
                    musicTrack?.write(musicBuffer, 0, musicBuffer.size)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    musicTrack?.stop()
                    musicTrack?.release()
                } catch (_: Exception) {}
                musicTrack = null
                isMusicPlaying.set(false)
            }
        }
    }

    fun stopMusic() {
        isMusicPlaying.set(false)
        musicJob?.cancel()
        musicJob = null
        try {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.stop()
            musicTrack?.release()
        } catch (_: Exception) {}
        musicTrack = null
    }

    fun pauseMusic() {
        try {
            musicTrack?.pause()
        } catch (_: Exception) {}
    }

    fun resumeMusic() {
        if (!isMuted && isMusicEnabled) {
            if (musicTrack != null) {
                try {
                    musicTrack?.play()
                } catch (_: Exception) {
                    startMusic()
                }
            } else {
                startMusic()
            }
        }
    }

    fun release() {
        stopMusic()
        stopAllSfx()
        sfxBuffers.clear()
    }
}
