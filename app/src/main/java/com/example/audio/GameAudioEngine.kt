package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight procedural cartoon sound effects using PCM AudioTrack.
 * Zero external MP3/OGG files needed and completely safe if muted.
 */
class GameAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var soundEnabled: Boolean = true

    private val sampleRate = 22050

    fun playCoin() = playNotes(listOf(880f to 45, 1320f to 70), volume = 0.22f, wave = Wave.SINE)

    fun playTextbook() = playNotes(listOf(587f to 55, 784f to 55, 1046f to 110), volume = 0.25f, wave = Wave.TRIANGLE)

    fun playJump() = playSweep(startHz = 240f, endHz = 620f, durationMs = 130, volume = 0.24f)

    fun playLaneSwipe() = playSweep(startHz = 360f, endHz = 480f, durationMs = 45, volume = 0.12f)

    fun playHorn(hornId: String) {
        when (hornId) {
            "horn_truck" -> playDualChord(listOf(280f, 355f), durationMs = 240, volume = 0.26f)
            "horn_melody" -> playNotes(
                listOf(523f to 70, 659f to 70, 784f to 70, 1046f to 120),
                volume = 0.24f,
                wave = Wave.TRIANGLE
            )
            else -> playNotes(listOf(540f to 90, 0f to 45, 540f to 110), volume = 0.24f, wave = Wave.SQUARE)
        }
    }

    fun playPowerUp() = playNotes(
        listOf(523f to 55, 659f to 55, 784f to 60, 1046f to 120),
        volume = 0.26f,
        wave = Wave.SINE
    )

    fun playBoost() = playSweep(startHz = 220f, endHz = 980f, durationMs = 240, volume = 0.25f)

    fun playShieldSave() = playSweep(startHz = 900f, endHz = 220f, durationMs = 190, volume = 0.28f)

    fun playCrash() = playNotes(
        listOf(180f to 90, 110f to 140, 75f to 180),
        volume = 0.34f,
        wave = Wave.SQUARE
    )

    fun playVictory() = playNotes(
        listOf(523f to 95, 659f to 95, 784f to 95, 1046f to 220, 784f to 90, 1046f to 300),
        volume = 0.28f,
        wave = Wave.TRIANGLE
    )

    fun playCountdownTick(go: Boolean) {
        if (go) {
            playNotes(listOf(784f to 70, 1046f to 170), volume = 0.24f, wave = Wave.TRIANGLE)
        } else {
            playNotes(listOf(440f to 95), volume = 0.2f, wave = Wave.SINE)
        }
    }

    fun playNitroIgnite() = playSweep(startHz = 180f, endHz = 1320f, durationMs = 310, volume = 0.28f)

    fun playCloseCall() = playNotes(listOf(740f to 45, 988f to 60), volume = 0.20f, wave = Wave.TRIANGLE)

    fun playRevive() = playNotes(
        listOf(392f to 75, 523f to 75, 659f to 75, 784f to 100, 1046f to 180),
        volume = 0.28f,
        wave = Wave.SINE
    )

    fun playKeyPurchased() = playNotes(
        listOf(659f to 60, 880f to 60, 1174f to 90, 1318f to 140),
        volume = 0.26f,
        wave = Wave.TRIANGLE
    )

    private enum class Wave { SINE, SQUARE, TRIANGLE }

    private fun playNotes(notes: List<Pair<Float, Int>>, volume: Float, wave: Wave) {
        if (!soundEnabled) return
        scope.launch {
            val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
            if (totalSamples <= 0) return@launch
            val pcm = ShortArray(totalSamples)
            var cursor = 0
            notes.forEach { (freq, durMs) ->
                val count = (sampleRate * durMs) / 1000
                for (i in 0 until count) {
                    if (cursor >= pcm.size) break
                    val env = envelope(i, count)
                    val sample = if (freq <= 0f) 0f else sampleWave(wave, 2.0 * PI * freq * i / sampleRate)
                    pcm[cursor++] = (sample * env * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
            }
            writePcm(pcm)
        }
    }

    private fun playSweep(startHz: Float, endHz: Float, durationMs: Int, volume: Float) {
        if (!soundEnabled) return
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count.coerceAtLeast(1)
                val freq = startHz + (endHz - startHz) * t
                phase += 2.0 * PI * freq / sampleRate
                val env = envelope(i, count)
                pcm[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playDualChord(freqs: List<Float>, durationMs: Int, volume: Float) {
        if (!soundEnabled) return
        scope.launch {
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                var sum = 0f
                freqs.forEach { f ->
                    sum += sampleWave(Wave.SQUARE, 2.0 * PI * f * i / sampleRate) * 0.6f
                }
                sum /= freqs.size.coerceAtLeast(1)
                val env = envelope(i, count)
                pcm[i] = (sum * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            writePcm(pcm)
        }
    }

    private fun sampleWave(wave: Wave, phase: Double): Float {
        val s = sin(phase)
        return when (wave) {
            Wave.SINE -> s.toFloat()
            Wave.SQUARE -> if (s >= 0.0) 0.55f else -0.55f
            Wave.TRIANGLE -> ((2.0 / PI) * kotlin.math.asin(s)).toFloat()
        }
    }

    private fun envelope(index: Int, total: Int): Float {
        val fade = (total / 10).coerceIn(1, 220)
        return when {
            index < fade -> index.toFloat() / fade
            index > total - fade -> (total - index).toFloat() / fade
            else -> 1f
        }
    }

    private fun writePcm(pcm: ShortArray) {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = runCatching {
            AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        runCatching {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }.onFailure {
            runCatching { track.release() }
        }
    }
}
