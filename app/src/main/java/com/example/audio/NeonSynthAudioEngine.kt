package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.sin

/**
 * High-tempo synthesized arcade synth loop + instant hit chime for High-Speed Neon Strike.
 * Supports instant mute/unmute and safely handles environments without audio hardware.
 */
class NeonSynthAudioEngine {
    private var audioJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var isMuted: Boolean = false

    @Volatile
    private var hitChimeSamplesLeft: Int = 0

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun triggerHitChime() {
        if (!isMuted) {
            hitChimeSamplesLeft = 1800
        }
    }

    fun startAmbientLoop(scope: CoroutineScope) {
        if (audioJob?.isActive == true) return
        audioJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                null
            } ?: return@launch

            audioTrack = track
            try {
                track.play()
                val chunk = ShortArray(512)
                val notes = doubleArrayOf(130.81, 164.81, 196.0, 246.94, 261.63, 246.94, 196.0, 164.81)
                var sampleIndex = 0L

                while (isActive) {
                    val beatIndex = ((sampleIndex / (sampleRate / 4)) % notes.size).toInt()
                    val baseFreq = notes[beatIndex]
                    for (i in chunk.indices) {
                        if (isMuted) {
                            chunk[i] = 0
                        } else {
                            val t = (sampleIndex + i).toDouble() / sampleRate
                            var mix = sin(2.0 * PI * baseFreq * t) * 0.40 +
                                sin(2.0 * PI * (baseFreq * 2.0) * t) * 0.18
                            if (hitChimeSamplesLeft > 0) {
                                hitChimeSamplesLeft--
                                mix += sin(2.0 * PI * 880.0 * t) * 0.45
                            }
                            chunk[i] = (mix * 2800.0).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                                .toShort()
                        }
                    }
                    sampleIndex += chunk.size
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
                // Ignore audio hardware interruptions gracefully
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
                audioTrack = null
            }
        }
    }

    fun stop() {
        audioJob?.cancel()
        audioJob = null
    }
}
