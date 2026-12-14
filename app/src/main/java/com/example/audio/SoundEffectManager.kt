package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundEffectType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Lightweight, zero-dependency metallic tactile sound synthesizer.
 * Generates short, smooth PCM tones on a background coroutine ([Dispatchers.Default])
 * with full try/catch safety so it never blocks the UI thread or crashes on muted/unsupported audio hardware.
 */
object SoundEffectManager {

    private const val SAMPLE_RATE = 22050
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.65f

    fun play(effect: SoundEffectType, forcePlay: Boolean = false) {
        if (!forcePlay && !isEnabled) return
        val currentVol = volume.coerceIn(0.05f, 1.0f)

        audioScope.launch {
            try {
                val pcmSamples = synthesizeEffect(effect, currentVol)
                if (pcmSamples.isNotEmpty()) {
                    playPcmBuffer(pcmSamples)
                }
            } catch (_: Exception) {
                // Gracefully ignore audio hardware/focus unavailability
            }
        }
    }

    private fun synthesizeEffect(effect: SoundEffectType, vol: Float): ShortArray {
        return when (effect) {
            SoundEffectType.UI_CLICK -> generateToneSegment(
                startFreqHz = 880.0,
                endFreqHz = 760.0,
                durationMs = 36,
                amplitude = 0.28f * vol,
                addHarmonic = true
            )

            SoundEffectType.SERVER_SELECT -> concatSamples(
                generateToneSegment(620.0, 660.0, 40, 0.30f * vol, true),
                ShortArray(SAMPLE_RATE * 18 / 1000),
                generateToneSegment(780.0, 820.0, 48, 0.32f * vol, true)
            )

            SoundEffectType.CONNECT_START -> generateToneSegment(
                startFreqHz = 440.0,
                endFreqHz = 620.0,
                durationMs = 110,
                amplitude = 0.34f * vol,
                addHarmonic = true
            )

            SoundEffectType.CONNECTED -> concatSamples(
                generateToneSegment(587.33, 587.33, 70, 0.36f * vol, true),
                ShortArray(SAMPLE_RATE * 20 / 1000),
                generateToneSegment(880.0, 920.0, 140, 0.42f * vol, true)
            )

            SoundEffectType.DISCONNECTED -> concatSamples(
                generateToneSegment(540.0, 480.0, 65, 0.34f * vol, false),
                ShortArray(SAMPLE_RATE * 16 / 1000),
                generateToneSegment(420.0, 330.0, 110, 0.30f * vol, false)
            )

            SoundEffectType.SPEED_TEST_COMPLETE -> concatSamples(
                generateToneSegment(659.25, 659.25, 65, 0.32f * vol, true),
                ShortArray(SAMPLE_RATE * 15 / 1000),
                generateToneSegment(783.99, 783.99, 65, 0.35f * vol, true),
                ShortArray(SAMPLE_RATE * 15 / 1000),
                generateToneSegment(1046.50, 1046.50, 145, 0.40f * vol, true)
            )

            SoundEffectType.THEME_SWITCH -> concatSamples(
                generateToneSegment(700.0, 940.0, 65, 0.30f * vol, true)
            )
        }
    }

    private fun generateToneSegment(
        startFreqHz: Double,
        endFreqHz: Double,
        durationMs: Int,
        amplitude: Float,
        addHarmonic: Boolean
    ): ShortArray {
        val sampleCount = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(sampleCount)
        val attackSamples = min(sampleCount / 5, SAMPLE_RATE * 8 / 1000).coerceAtLeast(1)
        val releaseSamples = min(sampleCount / 2, SAMPLE_RATE * 35 / 1000).coerceAtLeast(1)

        var phase = 0.0
        var harmonicPhase = 0.0

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleCount.toDouble()
            val freq = startFreqHz + (endFreqHz - startFreqHz) * t
            phase += (2.0 * PI * freq) / SAMPLE_RATE
            harmonicPhase += (2.0 * PI * (freq * 2.0)) / SAMPLE_RATE

            val envelope = when {
                i < attackSamples -> i.toFloat() / attackSamples.toFloat()
                i > sampleCount - releaseSamples -> {
                    ((sampleCount - i).toFloat() / releaseSamples.toFloat()).coerceIn(0f, 1f)
                }
                else -> 1f
            }

            val baseWave = sin(phase)
            val blended = if (addHarmonic) {
                (baseWave * 0.78) + (sin(harmonicPhase) * 0.22)
            } else {
                baseWave
            }

            val value = (blended * amplitude * envelope * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = value.toShort()
        }
        return buffer
    }

    private fun concatSamples(vararg segments: ShortArray): ShortArray {
        val totalLen = segments.sumOf { it.size }
        val result = ShortArray(totalLen)
        var offset = 0
        for (segment in segments) {
            segment.copyInto(result, destinationOffset = offset)
            offset += segment.size
        }
        return result
    }

    private fun playPcmBuffer(samples: ShortArray) {
        val byteCount = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteCount)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            val written = track.write(samples, 0, samples.size)
            if (written > 0) {
                track.play()
                val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 45L
                Thread.sleep(durationMs)
            }
        } catch (_: Exception) {
            // Safe ignore
        } finally {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            } catch (_: Exception) {
            }
            try {
                track.release()
            } catch (_: Exception) {
            }
        }
    }
}
