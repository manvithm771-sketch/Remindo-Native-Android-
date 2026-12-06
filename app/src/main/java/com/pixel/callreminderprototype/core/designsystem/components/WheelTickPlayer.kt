package com.pixel.callreminderprototype.core.designsystem.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Short, low-level native equivalent of the legacy synthesized wheel tick. */
internal object WheelTickPlayer {
    private const val SAMPLE_RATE = 44_100
    private const val DURATION_SECONDS = 0.022

    fun play(direction: String = "down") {
        var track: AudioTrack? = null
        try {
            val frameCount = (SAMPLE_RATE * DURATION_SECONDS).toInt()
            val pcm = ByteArray(frameCount * 2)
            val startFrequency = if (direction == "up") 1_180.0 else 960.0
            val endFrequency = 420.0
            val amplitude = 0.14
            val bodyAmplitude = 0.08

            for (frame in 0 until frameCount) {
                val time = frame.toDouble() / SAMPLE_RATE
                val progress = time / DURATION_SECONDS
                val tickPhase = 2.0 * PI * (
                    startFrequency * time +
                        0.5 * (endFrequency - startFrequency) * time * progress
                    )
                val bodyFrequency = 240.0 + (110.0 - 240.0) * progress
                val bodyPhase = 2.0 * PI * bodyFrequency * time
                val tickEnvelope = if (time < 0.002) {
                    amplitude * (time / 0.002)
                } else {
                    amplitude * exp(-time * 250.0)
                }
                val bodyEnvelope = bodyAmplitude * exp(-time * 260.0)
                val sample = (
                    sin(tickPhase) * tickEnvelope +
                        sin(bodyPhase) * bodyEnvelope
                    ).coerceIn(-1.0, 1.0)
                val pcmValue = (sample * Short.MAX_VALUE).toInt().toShort()
                pcm[frame * 2] = (pcmValue.toInt() and 0xFF).toByte()
                pcm[frame * 2 + 1] = ((pcmValue.toInt() shr 8) and 0xFF).toByte()
            }

            val audioFormat = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val player = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(audioFormat)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size)
                .build()
            track = player
            val written = player.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
            if (written != pcm.size) {
                player.release()
                return
            }
            player.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(audioTrack: AudioTrack) {
                    audioTrack.release()
                }

                override fun onPeriodicNotification(audioTrack: AudioTrack) = Unit
            })
            player.setNotificationMarkerPosition(frameCount)
            player.play()
        } catch (_: Exception) {
            runCatching { track?.release() }
        }
    }
}
