package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.WeaponType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var isMusicPlaying = false

    fun toggleMusic(): Boolean {
        isMusicPlaying = !isMusicPlaying
        if (isMusicPlaying) {
            startMusicLoop()
        } else {
            musicJob?.cancel()
            musicJob = null
        }
        return isMusicPlaying
    }

    fun stopMusic() {
        isMusicPlaying = false
        musicJob?.cancel()
        musicJob = null
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val sampleRate = 22050
            val bpm = 92.0
            val beatSamples = (sampleRate * 60.0 / bpm).toInt()
            val barSamples = beatSamples * 4
            val buffer = ShortArray(barSamples)
            // Luxury warm chord progression (Cm9 - Abmaj7 - Fm9 - G7)
            val chords = arrayOf(
                floatArrayOf(130.81f, 155.56f, 196.00f, 233.08f, 293.66f),
                floatArrayOf(103.83f, 155.56f, 196.00f, 246.94f, 311.13f),
                floatArrayOf(87.31f, 130.81f, 174.61f, 207.65f, 261.63f),
                floatArrayOf(98.00f, 146.83f, 174.61f, 233.08f, 293.66f)
            )
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(barSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()

                var chordIndex = 0
                while (isActive && isMusicPlaying) {
                    val chord = chords[chordIndex % chords.size]
                    for (i in 0 until barSamples) {
                        val t = i.toDouble() / sampleRate
                        val beatPos = (i % beatSamples).toDouble() / beatSamples
                        var sample = 0.0
                        for (freq in chord) {
                            sample += sin(2.0 * PI * freq * t) * 0.10
                        }
                        // Soft kick on beat 0 and 2
                        val beatIdx = i / beatSamples
                        if (beatIdx == 0 || beatIdx == 2) {
                            val kEnv = exp(-beatPos * 14.0)
                            val kFreq = 52.0 + 75.0 * exp(-beatPos * 35.0)
                            sample += sin(2.0 * PI * kFreq * beatPos * 0.5) * kEnv * 0.35
                        }
                        // Gentle hi-hat on offbeats
                        if (beatPos in 0.48..0.56) {
                            sample += (Random.nextDouble() * 2.0 - 1.0) * 0.06
                        }
                        val env = when {
                            i < 600 -> i / 600.0
                            i > barSamples - 800 -> (barSamples - i) / 800.0
                            else -> 1.0
                        }
                        val s = (sample * env * 14000.0).toInt().coerceIn(-32767, 32767)
                        buffer[i] = s.toShort()
                    }
                    track.write(buffer, 0, barSamples)
                    chordIndex++
                }
            } catch (_: Throwable) {
                // Ignore audio device errors gracefully
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun playWeaponFire(weapon: WeaponType) {
        when (weapon) {
            WeaponType.FISTS -> playToneBurst(durationMs = 90, baseFreq = 120f, sweepTo = 55f, noiseMix = 0.5f, volume = 0.45f)
            WeaponType.PISTOL -> playToneBurst(durationMs = 120, baseFreq = 420f, sweepTo = 90f, noiseMix = 0.7f, volume = 0.55f)
            WeaponType.RIFLE -> playToneBurst(durationMs = 95, baseFreq = 520f, sweepTo = 110f, noiseMix = 0.75f, volume = 0.5f)
            WeaponType.SNIPER -> playToneBurst(durationMs = 240, baseFreq = 720f, sweepTo = 70f, noiseMix = 0.8f, volume = 0.7f)
            WeaponType.MINIGUN -> playToneBurst(durationMs = 60, baseFreq = 380f, sweepTo = 130f, noiseMix = 0.65f, volume = 0.42f)
            WeaponType.RPG -> playToneBurst(durationMs = 340, baseFreq = 220f, sweepTo = 55f, noiseMix = 0.85f, volume = 0.75f)
            WeaponType.GRENADE, WeaponType.STICKY_BOMB -> playToneBurst(durationMs = 110, baseFreq = 310f, sweepTo = 480f, noiseMix = 0.2f, volume = 0.4f)
        }
    }

    fun playExplosion() {
        playToneBurst(durationMs = 460, baseFreq = 140f, sweepTo = 32f, noiseMix = 0.9f, volume = 0.85f)
    }

    fun playCashRain() {
        playToneBurst(durationMs = 180, baseFreq = 880f, sweepTo = 1320f, noiseMix = 0.08f, volume = 0.45f)
    }

    fun playClick() {
        playToneBurst(durationMs = 45, baseFreq = 680f, sweepTo = 920f, noiseMix = 0.05f, volume = 0.35f)
    }

    fun playMissionFanfare() {
        scope.launch {
            playToneSync(120, 523.25f, 523.25f, 0.0f, 0.45f)
            playToneSync(120, 659.25f, 659.25f, 0.0f, 0.45f)
            playToneSync(240, 783.99f, 1046.5f, 0.0f, 0.55f)
        }
    }

    private fun playToneBurst(
        durationMs: Int,
        baseFreq: Float,
        sweepTo: Float,
        noiseMix: Float,
        volume: Float
    ) {
        scope.launch {
            playToneSync(durationMs, baseFreq, sweepTo, noiseMix, volume)
        }
    }

    private fun playToneSync(
        durationMs: Int,
        baseFreq: Float,
        sweepTo: Float,
        noiseMix: Float,
        volume: Float
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(256)
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val freq = baseFreq + (sweepTo - baseFreq) * p
            val env = exp(-p * 5.5f)
            val tone = sin(2.0 * PI * freq * i / sampleRate).toFloat()
            val noise = Random.nextFloat() * 2f - 1f
            val mixed = (tone * (1f - noiseMix) + noise * noiseMix) * env * volume
            pcm[i] = (mixed * 28000f).toInt().coerceIn(-32767, 32767).toShort()
        }
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(count * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, count)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
        } catch (_: Throwable) {
            // Safe fallback
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
