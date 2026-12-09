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
 * Generates chiptune beeps at runtime, so the APK carries no audio files.
 * Effects play on one worker thread; the music loops on another; a song preview on a third.
 */
object Sound {
    private const val RATE = 22050
    /** Samples written per AudioTrack.write, so a stopped song ends within a few ms. */
    private const val CHUNK = 1024
    @Volatile var effectsOn = true
    @Volatile var musicOn = true
    /** Counts play() calls, so a button knows whether its action already made a sound. */
    @Volatile var plays = 0
    @Volatile private var latest = 0

    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private var sfxTrack: AudioTrack? = null
    @Volatile private var musicThread: Thread? = null
    @Volatile private var musicPlaying = false

    /** Guards start/stop/switch so two music threads never run for long. */
    private val musicLock = Any()
    /** Bumped on every stop/switch; a music thread whose number is old ends itself. */
    @Volatile private var musicGen = 0
    /** Same idea for previews. */
    @Volatile private var previewGen = 0
    /** While a preview plays, the main loop keeps going but stays silent. */
    @Volatile private var previewing = false

    /** "" = the default song, otherwise a Theme enum name (e.g. "KLASIK"). */
    @Volatile var musicName: String = ""
        private set

    private enum class Wave { SQUARE, PULSE, TRIANGLE, SINE, BELL, PLUCK }

    /**
     * One looping song. Each melody step lasts [beatMs]. One bass note covers [bassEvery] steps;
     * with [bassHold] it rings for that whole span, otherwise it is re-struck every step.
     * [echo] adds a soft delay to the melody. 0.0 frequency = rest.
     */
    private class Song(
        val melody: List<Double>,
        val bass: List<Double>,
        val beatMs: Int,
        val wave: Wave,
        val bassWave: Wave,
        val bassEvery: Int,
        val melodyVol: Double,
        val bassVol: Double,
        val bassHold: Boolean = false,
        val echo: Boolean = false,
    )

    /** MIDI note numbers to Hz (60 = middle C); 0 = rest. */
    private fun notes(vararg m: Int): List<Double> =
        m.map { if (it <= 0) 0.0 else 440.0 * Math.pow(2.0, (it - 69) / 12.0) }

    /**
     * The default song: a slow, cozy lullaby in F major. A soft music-box pluck with a light echo
     * over a gently rolling broken-chord bass. F | Am | Bb | C | F | Dm | Bb | C.
     */
    private val defaultSong = Song(
        melody = notes(
            72, 0, 0, 69, 72, 0, 74, 0,
            76, 0, 0, 0, 72, 0, 69, 0,
            74, 0, 0, 70, 74, 0, 77, 0,
            76, 0, 74, 0, 72, 0, 0, 0,
            69, 0, 72, 0, 77, 0, 76, 0,
            74, 0, 0, 72, 69, 0, 0, 0,
            70, 0, 74, 0, 72, 0, 70, 0,
            69, 0, 67, 0, 65, 0, 0, 0,
        ),
        bass = notes(
            53, 57, 60, 57,
            57, 60, 64, 60,
            58, 62, 65, 62,
            55, 60, 64, 60,
            53, 57, 60, 57,
            50, 57, 62, 57,
            58, 62, 65, 62,
            55, 60, 64, 60,
        ),
        beatMs = 300, wave = Wave.PLUCK, bassWave = Wave.TRIANGLE,
        bassEvery = 2, melodyVol = 0.09, bassVol = 0.045, bassHold = true, echo = true,
    )

    private val songs: Map<String, Song> = mapOf(
        "" to defaultSong,

        // Old-time waltz, 3/4 oom-pah-pah: C | C | G7 | G7 | F | C | G7 | C (twice).
        "KLASIK" to Song(
            melody = notes(
                72, 76, 79, 84, 0, 79, 77, 0, 74, 71, 74, 77,
                81, 0, 77, 76, 0, 72, 74, 76, 74, 72, 0, 0,
                79, 81, 79, 76, 0, 72, 74, 77, 74, 71, 0, 67,
                69, 72, 77, 76, 79, 84, 77, 74, 71, 72, 0, 0,
            ),
            bass = notes(
                48, 55, 55, 48, 55, 55, 43, 53, 53, 43, 59, 53,
                41, 57, 57, 48, 55, 55, 43, 53, 59, 48, 55, 55,
            ),
            beatMs = 200, wave = Wave.SQUARE, bassWave = Wave.TRIANGLE,
            bassEvery = 1, melodyVol = 0.045, bassVol = 0.06,
        ),

        // Calypso: steel-drum bells over a skipping bass, C | F | G7 | C.
        "TROPIS" to Song(
            melody = notes(
                76, 0, 0, 79, 0, 0, 84, 0, 81, 0, 79, 0, 76, 0, 0, 0,
                77, 0, 0, 81, 0, 0, 84, 0, 81, 0, 77, 0, 72, 0, 74, 0,
                74, 0, 0, 79, 0, 0, 83, 0, 81, 0, 79, 0, 77, 0, 74, 0,
                76, 0, 79, 0, 76, 0, 72, 0, 74, 0, 76, 0, 72, 0, 0, 0,
            ),
            bass = notes(
                48, 0, 0, 48, 55, 0, 52, 0,
                41, 0, 0, 41, 48, 0, 45, 0,
                43, 0, 0, 43, 50, 0, 47, 0,
                48, 0, 0, 48, 55, 0, 52, 0,
            ),
            beatMs = 150, wave = Wave.BELL, bassWave = Wave.TRIANGLE,
            bassEvery = 2, melodyVol = 0.07, bassVol = 0.06, bassHold = true,
        ),

        // Castle fanfare over a root-fifth march bass, C | F | G | C.
        "KERAJAAN" to Song(
            melody = notes(
                67, 0, 67, 72, 0, 0, 76, 0, 79, 0, 0, 76, 79, 0, 0, 0,
                81, 0, 81, 79, 77, 0, 72, 0, 77, 0, 81, 0, 84, 0, 0, 0,
                83, 0, 83, 81, 79, 0, 74, 0, 79, 0, 83, 0, 86, 0, 0, 0,
                84, 0, 79, 0, 76, 0, 79, 0, 84, 0, 0, 0, 72, 0, 0, 0,
            ),
            bass = notes(
                48, 43, 48, 43,
                41, 48, 41, 48,
                43, 50, 43, 50,
                48, 55, 48, 0,
            ),
            beatMs = 180, wave = Wave.SQUARE, bassWave = Wave.TRIANGLE,
            bassEvery = 4, melodyVol = 0.05, bassVol = 0.06, bassHold = true,
        ),

        // Robots & neon: fast arpeggios over octave-pumping bass, Am | F | C | G.
        "MASA_DEPAN" to Song(
            melody = notes(
                69, 72, 76, 81, 84, 81, 76, 72, 69, 72, 76, 81, 88, 84, 81, 76,
                65, 69, 72, 77, 81, 77, 72, 69, 65, 69, 72, 77, 84, 81, 77, 72,
                67, 72, 76, 79, 84, 79, 76, 72, 67, 72, 76, 79, 88, 84, 79, 76,
                67, 71, 74, 79, 83, 79, 74, 71, 67, 71, 74, 79, 86, 83, 79, 74,
            ),
            bass = notes(
                45, 57, 45, 57, 45, 57, 45, 57,
                41, 53, 41, 53, 41, 53, 41, 53,
                36, 48, 36, 48, 36, 48, 36, 48,
                43, 55, 43, 55, 43, 55, 43, 55,
            ),
            beatMs = 110, wave = Wave.SQUARE, bassWave = Wave.TRIANGLE,
            bassEvery = 2, melodyVol = 0.04, bassVol = 0.06, bassHold = true,
        ),

        // Space: slow, sparse sine notes with echo over long pads, Cmaj7 | Am7 | Fmaj7 | G.
        "ANGKASA" to Song(
            melody = notes(
                76, 0, 79, 0, 83, 0, 0, 0,
                81, 0, 76, 0, 72, 0, 0, 0,
                77, 0, 81, 0, 84, 0, 76, 0,
                74, 0, 79, 0, 71, 0, 0, 0,
            ),
            bass = notes(48, 45, 41, 43),
            beatMs = 400, wave = Wave.SINE, bassWave = Wave.TRIANGLE,
            bassEvery = 8, melodyVol = 0.055, bassVol = 0.05, bassHold = true, echo = true,
        ),

        // Gamelan: pelog-like 5-note scale (E F G B C) on bells, a low gong every bar.
        "NUSANTARA" to Song(
            melody = notes(
                76, 77, 79, 0, 77, 76, 72, 0,
                71, 72, 76, 0, 72, 71, 67, 0,
                67, 71, 72, 76, 77, 76, 72, 71,
                72, 0, 71, 0, 67, 0, 64, 0,
                64, 67, 71, 72, 71, 67, 64, 0,
                65, 67, 71, 0, 67, 65, 64, 0,
                76, 79, 83, 84, 83, 79, 76, 77,
                76, 0, 72, 0, 71, 0, 64, 0,
            ),
            bass = notes(40, 47, 40, 43, 40, 47, 41, 40),
            beatMs = 200, wave = Wave.BELL, bassWave = Wave.BELL,
            bassEvery = 8, melodyVol = 0.07, bassVol = 0.08, bassHold = true,
        ),

        // Underwater: rolling 6/8 wave arpeggios with a soft echo, F | F | Dm | Dm | Bb | Bb | C | C.
        "LAUT" to Song(
            melody = notes(
                65, 69, 72, 77, 72, 69, 65, 69, 72, 81, 0, 77,
                62, 65, 69, 74, 69, 65, 62, 65, 69, 77, 0, 74,
                58, 62, 65, 70, 65, 62, 58, 62, 65, 74, 0, 70,
                60, 64, 67, 72, 67, 64, 60, 64, 67, 76, 0, 72,
            ),
            bass = notes(
                41, 48, 41, 48, 38, 45, 38, 45,
                46, 53, 46, 53, 48, 55, 48, 43,
            ),
            beatMs = 230, wave = Wave.TRIANGLE, bassWave = Wave.TRIANGLE,
            bassEvery = 3, melodyVol = 0.065, bassVol = 0.05, bassHold = true, echo = true,
        ),

        // Candy land: bouncy staccato thin-pulse melody, hopping bass, C | Am | F | G.
        "PERMEN" to Song(
            melody = notes(
                84, 0, 79, 0, 76, 0, 79, 0, 84, 0, 88, 0, 86, 0, 84, 0,
                81, 0, 76, 0, 72, 0, 76, 0, 81, 0, 84, 0, 83, 0, 81, 0,
                77, 0, 81, 0, 84, 0, 81, 0, 77, 0, 79, 0, 81, 0, 77, 0,
                79, 0, 83, 0, 86, 0, 83, 0, 79, 0, 74, 0, 71, 0, 0, 0,
            ),
            bass = notes(
                48, 0, 55, 0, 48, 0, 55, 0,
                45, 0, 52, 0, 45, 0, 52, 0,
                41, 0, 48, 0, 41, 0, 48, 0,
                43, 0, 50, 0, 43, 0, 47, 0,
            ),
            beatMs = 140, wave = Wave.PULSE, bassWave = Wave.TRIANGLE,
            bassEvery = 2, melodyVol = 0.035, bassVol = 0.06, bassHold = true,
        ),
    )

    private fun songFor(name: String): Song = songs[name] ?: defaultSong

    /** Renders a song step by step, keeping the held bass note and the echo between steps. */
    private class Voice(private val song: Song) {
        private val n = Sound.RATE * song.beatMs / 1000
        private val every = maxOf(1, song.bassEvery)
        private var step = 0
        private var bassBuf = ShortArray(0)
        private val delay: DoubleArray? = if (song.echo) DoubleArray(maxOf(1, n * 3 / 2)) else null
        private var dPos = 0

        fun next(): ShortArray {
            val i = step
            step = (step + 1) % song.melody.size
            val m = Sound.tone(song.melody[i], song.beatMs, song.melodyVol, song.wave)
            val bassFreq = song.bass[(i / every) % song.bass.size]
            val b: ShortArray
            val bOff: Int
            if (song.bassHold) {
                if (i % every == 0 || bassBuf.isEmpty()) {
                    bassBuf = Sound.tone(bassFreq, song.beatMs * every, song.bassVol, song.bassWave)
                }
                b = bassBuf
                bOff = (i % every) * n
            } else {
                b = Sound.tone(bassFreq, song.beatMs, song.bassVol, song.bassWave)
                bOff = 0
            }
            val d = delay
            val out = ShortArray(m.size)
            for (k in m.indices) {
                var s = m[k].toDouble()
                if (d != null) {
                    val wet = d[dPos]
                    d[dPos] = s + wet * 0.4
                    dPos = (dPos + 1) % d.size
                    s += wet * 0.45
                }
                val bi = bOff + k
                if (bi < b.size) s += b[bi]
                out[k] = s.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return out
        }
    }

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

    /** One note with a short fade so it does not click. Square by default (used by effects). */
    private fun tone(freq: Double, ms: Int, volume: Double, wave: Wave = Wave.SQUARE): ShortArray {
        val n = RATE * ms / 1000
        val out = ShortArray(n)
        if (freq <= 0.0) return out
        val fade = minOf(n / 4, RATE / 200)
        // bell: decays to about 2% by the end of the note
        val bellK = when (wave) {
            Wave.BELL -> Math.exp(-4.0 / maxOf(1, n))
            Wave.PLUCK -> Math.exp(-2.6 / maxOf(1, n))
            else -> 1.0
        }
        var env = 1.0
        for (i in 0 until n) {
            val phase = (i * freq / RATE) % 1.0
            var v = when (wave) {
                Wave.SQUARE -> if (phase < 0.5) volume else -volume
                Wave.PULSE -> if (phase < 0.25) volume * 1.5 else -volume * 0.5
                Wave.TRIANGLE -> volume * (1.0 - 4.0 * Math.abs(phase - 0.5))
                Wave.SINE -> volume * Math.sin(2.0 * Math.PI * phase)
                // music box: a soft triangle that fades, with a quiet octave shimmer
                Wave.PLUCK -> {
                    env *= bellK
                    val p2 = (i * freq * 2.0 / RATE) % 1.0
                    volume * env * ((1.0 - 4.0 * Math.abs(phase - 0.5)) + 0.25 * env * Math.sin(2.0 * Math.PI * p2))
                }
                Wave.BELL -> {
                    env *= bellK
                    val p2 = (i * freq * 2.76 / RATE) % 1.0
                    volume * env * (Math.sin(2.0 * Math.PI * phase) + 0.3 * env * Math.sin(2.0 * Math.PI * p2))
                }
            }
            if (i < fade) v *= i.toDouble() / fade
            if (i > n - fade) v *= (n - i).toDouble() / fade
            out[i] = (v * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /** Writes in small chunks, stopping early (returns false) once [alive] turns false or on error. */
    private fun writeAll(t: AudioTrack, pcm: ShortArray, alive: () -> Boolean): Boolean {
        var off = 0
        while (off < pcm.size) {
            if (!alive()) return false
            val len = minOf(CHUNK, pcm.size - off)
            val w = t.write(pcm, off, len)
            if (w <= 0) return false
            off += w
        }
        return true
    }

    /** Cuts the track right away (drops what is still buffered) and frees it. */
    private fun closeTrack(t: AudioTrack?) {
        if (t == null) return
        try {
            t.pause()
            t.flush()
        } catch (_: Exception) {
        }
        try {
            t.release()
        } catch (_: Exception) {
        }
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
        try {
            synchronized(musicLock) {
                if (!musicOn || musicPlaying) return
                musicPlaying = true
                val gen = ++musicGen
                val song = songFor(musicName)
                musicThread = Thread { musicLoop(gen, song) }.apply { isDaemon = true; start() }
            }
        } catch (_: Exception) {
        }
    }

    private fun musicLoop(gen: Int, song: Song) {
        var track: AudioTrack? = null
        try {
            val t = newTrack()
            track = t
            t.play()
            val voice = Voice(song)
            val alive = { gen == musicGen }
            while (alive()) {
                val step = voice.next()
                val pcm = if (previewing) ShortArray(step.size) else step
                if (!writeAll(t, pcm, alive)) break
            }
        } catch (_: Exception) {
        } finally {
            closeTrack(track)
            try {
                synchronized(musicLock) {
                    // ended on its own (error) while still current: allow a later startMusic()
                    if (gen == musicGen) {
                        musicPlaying = false
                        musicThread = null
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun stopMusic() {
        try {
            synchronized(musicLock) {
                musicPlaying = false
                musicGen++
                musicThread = null
            }
        } catch (_: Exception) {
        }
    }

    /** Switches the song; if music is playing it restarts with the new song right away. Unknown names = default. */
    fun setMusic(name: String) {
        try {
            val n = if (songs.containsKey(name)) name else ""
            synchronized(musicLock) {
                if (n == musicName) return
                musicName = n
                if (musicPlaying) {
                    musicPlaying = false
                    musicGen++
                    musicThread = null
                    startMusic()
                }
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Plays about 6 seconds of a song once, even if music is off. A new preview replaces the
     * running one. The normal music loop keeps going silently meanwhile, then is heard again.
     */
    fun preview(name: String) {
        try {
            val song = songFor(name)
            val g = synchronized(musicLock) {
                previewing = true
                ++previewGen
            }
            Thread { previewLoop(g, song) }.apply { isDaemon = true; start() }
        } catch (_: Exception) {
            previewing = false
        }
    }

    /** Stops a running preview, if any. */
    fun stopPreview() {
        try {
            synchronized(musicLock) {
                previewGen++
                previewing = false
            }
        } catch (_: Exception) {
        }
    }

    private fun previewLoop(g: Int, song: Song) {
        var track: AudioTrack? = null
        try {
            val t = newTrack()
            track = t
            t.play()
            val voice = Voice(song)
            val alive = { g == previewGen }
            val limit = RATE * 6
            var written = 0
            while (written < limit && alive()) {
                val pcm = voice.next()
                if (!writeAll(t, pcm, alive)) break
                written += pcm.size
            }
        } catch (_: Exception) {
        } finally {
            closeTrack(track)
            try {
                synchronized(musicLock) {
                    if (g == previewGen) previewing = false
                }
            } catch (_: Exception) {
            }
        }
    }
}
