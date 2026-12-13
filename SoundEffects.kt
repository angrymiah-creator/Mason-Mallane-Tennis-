package com.courtace.tennis.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffects {
    @Volatile
    var isMuted: Boolean = false

    fun playHit(power: Float = 1f) {
        if (isMuted) return
        val freq = 260.0 + (power.coerceIn(0.5f, 1.5f) * 90.0)
        playTone(frequencyHz = freq, durationMs = 55, decay = 42.0, volume = 0.45)
    }

    fun playBounce() {
        if (isMuted) return
        playTone(frequencyHz = 145.0, durationMs = 45, decay = 55.0, volume = 0.30)
    }

    fun playFault() {
        if (isMuted) return
        playTone(frequencyHz = 190.0, durationMs = 150, decay = 14.0, volume = 0.35)
    }

    fun playPointChime(won: Boolean) {
        if (isMuted) return
        thread(isDaemon = true) {
            if (won) {
                playToneSync(523.25, 90, 12.0, 0.28)
                playToneSync(659.25, 130, 10.0, 0.28)
            } else {
                playToneSync(392.00, 90, 12.0, 0.25)
                playToneSync(311.13, 140, 10.0, 0.25)
            }
        }
    }

    private fun playTone(frequencyHz: Double, durationMs: Int, decay: Double, volume: Double) {
        thread(isDaemon = true) {
            playToneSync(frequencyHz, durationMs, decay, volume)
        }
    }

    private fun playToneSync(frequencyHz: Double, durationMs: Int, decay: Double, volume: Double) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-decay * t)
            val wave = sin(2.0 * PI * frequencyHz * t) * env * volume
            samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = maxOf(minBuf, samples.size * 2)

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
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bufferBytes)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
        } catch (_: Throwable) {
        } finally {
            try {
                track.stop()
            } catch (_: Throwable) {
            }
            track.release()
        }
    }
}
