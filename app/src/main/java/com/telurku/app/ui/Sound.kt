package com.telurku.app.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors

/** Short chiptune sound effects. */
enum class Sfx(val notes: List<Pair<Double, Int>>) {
    // (frequency Hz, length ms); 0 Hz is a rest
    TAP(listOf(880.0 to 40)),
    EAT(listOf(392.0 to 60, 0.0 to 30, 392.0 to 60, 0.0 to 30, 523.0 to 90)),
    BATH(listOf(659.0 to 50, 784.0 to 50, 988.0 to 50, 1319.0 to 90)),
    COIN(listOf(988.0 to 60, 1319.0 to 140)),
    BUY(listOf(523.0 to 70, 659.0 to 70, 784.0 to 120)),
    SLEEP(listOf(523.0 to 160, 392.0 to 160, 262.0 to 260)),
    WAKE(listOf(262.0 to 90, 392.0 to 90, 523.0 to 150)),
    HATCH(listOf(523.0 to 80, 659.0 to 80, 784.0 to 80, 1047.0 to 220)),
    JUMP(listOf(440.0 to 40, 660.0 to 60)),
    CATCH(listOf(1175.0 to 50)),
    WRONG(listOf(220.0 to 120, 175.0 to 200)),
    MEDICINE(listOf(330.0 to 80, 294.0 to 80, 392.0 to 140)),
    PLANT(listOf(294.0 to 60, 392.0 to 90)),
    HARVEST(listOf(523.0 to 60, 659.0 to 60, 523.0 to 60, 784.0 to 140)),
    TRIP(listOf(392.0 to 80, 523.0 to 80, 659.0 to 160)),
    ACHIEVE(listOf(523.0 to 90, 659.0 to 90, 784.0 to 90, 1047.0 to 120, 0.0 to 40, 784.0 to 80, 1047.0 to 260)),
}

/**
 * Generates square-wave beeps at runtime, so the APK carries no audio files.
 * Effects play on one worker thread; the music loops on another.
 */
object Sound {
    private const val RATE = 22050
    @Volatile var effectsOn = true
    @Volatile var musicOn = true
    /** Counts play() calls, so a button knows whether its action already made a sound. */
    @Volatile var plays = 0
    @Volatile private var latest = 0

    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private var sfxTrack: AudioTrack? = null
    @Volatile private var musicThread: Thread? = null
    @Volatile private var musicPlaying = false

    // A gentle 8-bar loop (melody over a simple bass), in C major.
    private val melody = listOf(
        659.0, 0.0, 784.0, 659.0, 587.0, 0.0, 523.0, 0.0,
        587.0, 659.0, 587.0, 523.0, 440.0, 0.0, 392.0, 0.0,
        523.0, 0.0, 659.0, 784.0, 880.0, 0.0, 784.0, 659.0,
        587.0, 0.0, 659.0, 587.0, 523.0, 0.0, 0.0, 0.0,
    )
    private val bass = listOf(131.0, 131.0, 196.0, 196.0, 175.0, 175.0, 131.0, 131.0)

    private fun newTrack(): AudioTrack {
        val min = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(min, RATE / 5))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    /** Square wave with a short fade so notes do not click. */
    private fun tone(freq: Double, ms: Int, volume: Double): ShortArray {
        val n = RATE * ms / 1000
        val out = ShortArray(n)
        if (freq <= 0.0) return out
        val fade = minOf(n / 4, RATE / 200)
        for (i in 0 until n) {
            val phase = (i * freq / RATE) % 1.0
            var v = if (phase < 0.5) volume else -volume
            if (i < fade) v *= i.toDouble() / fade
            if (i > n - fade) v *= (n - i).toDouble() / fade
            out[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * Plays an effect right away. A newer effect cuts off the one still playing, so fast taps
     * never pile up into a late, muddled queue.
     */
    fun play(s: Sfx) {
        plays++
        if (!effectsOn) return
        val id = ++latest
        sfxExecutor.execute {
            try {
                if (id != latest) return@execute
                val t = sfxTrack ?: newTrack().also { sfxTrack = it; it.play() }
                t.pause()
                t.flush()
                t.play()
                for ((f, ms) in s.notes) {
                    if (id != latest) break
                    val pcm = tone(f, ms, 0.18)
                    t.write(pcm, 0, pcm.size)
                }
            } catch (_: Exception) {
                // sound is a nice-to-have; never crash the game over it
            }
        }
    }

    fun startMusic() {
        if (!musicOn || musicPlaying) return
        musicPlaying = true
        musicThread = Thread {
            var track: AudioTrack? = null
            try {
                track = newTrack().also { it.play() }
                val beat = 220
                while (musicPlaying) {
                    for (i in melody.indices) {
                        if (!musicPlaying) break
                        val m = tone(melody[i], beat, 0.05)
                        val b = tone(bass[(i / 4) % bass.size], beat, 0.04)
                        val mix = ShortArray(m.size) { k ->
                            (m[k] + b[k]).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        }
                        track.write(mix, 0, mix.size)
                    }
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }.apply { isDaemon = true; start() }
    }

    fun stopMusic() {
        musicPlaying = false
        musicThread = null
    }
}
