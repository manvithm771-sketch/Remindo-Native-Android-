package com.pixel.callreminderprototype.core.designsystem.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.exp
import kotlin.math.sin

/** Native PCM equivalent of the React bottom-navigation tab sound. */
internal object NavigationTabSoundPlayer {
    private const val SAMPLE_RATE = 44_100
    private const val DURATION_SECONDS = 0.075
    private var lastPlayUptime = 0L

    @Synchronized
    fun play(tab: String) {
        val nowUptime = android.os.SystemClock.elapsedRealtime()
        if (nowUptime - lastPlayUptime < 40L) return
        lastPlayUptime = nowUptime

        val (startFrequency, endFrequency) = when (tab) {
            "automation" -> 660.0 to 460.0
            "todo" -> 620.0 to 440.0
            else -> 580.0 to 410.0
        }

        var track: AudioTrack? = null
        try {
            val frameCount = (SAMPLE_RATE * DURATION_SECONDS).toInt()
            val pcm = ByteArray(frameCount * 2)
            for (frame in 0 until frameCount) {
                val time = frame.toDouble() / SAMPLE_RATE
                val progress = (time / 0.06).coerceIn(0.0, 1.0)
                val mainPhase = 2.0 * PI * (
                    startFrequency * time +
                        0.5 * (endFrequency - startFrequency) * time * progress
                    )
                val mainGain = when {
                    time < 0.005 -> 0.16 * (time / 0.005)
                    else -> 0.16 * exp(-time * 110.0)
                }
                val clickTime = time
                val clickProgress = (clickTime / 0.018).coerceIn(0.0, 1.0)
                val clickFrequency = 1_180.0 + (640.0 - 1_180.0) * clickProgress
                val clickPhase = 2.0 * PI * clickFrequency * clickTime
                val phaseUnit = (clickPhase / (2.0 * PI)) % 1.0
                val triangle = 4.0 * abs(phaseUnit - 0.5) - 1.0
                val clickGain = if (time <= 0.02) 0.045 * exp(-time * 260.0) else 0.0
                val sample = (sin(mainPhase) * mainGain + triangle * clickGain).coerceIn(-1.0, 1.0)
                val value = (sample * Short.MAX_VALUE).toInt().toShort()
                pcm[frame * 2] = (value.toInt() and 0xFF).toByte()
                pcm[frame * 2 + 1] = ((value.toInt() shr 8) and 0xFF).toByte()
            }

            val format = AudioFormat.Builder()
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
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size)
                .build()
            track = player
            if (player.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING) != pcm.size) {
                player.release()
                return
            }
            val released = AtomicBoolean(false)
            val releaseOnce = {
                if (released.compareAndSet(false, true)) runCatching { player.release() }
            }
            player.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(audioTrack: AudioTrack) = releaseOnce()
                override fun onPeriodicNotification(audioTrack: AudioTrack) = Unit
            })
            player.setNotificationMarkerPosition(frameCount)
            player.play()
            Handler(Looper.getMainLooper()).postDelayed({ releaseOnce() }, 120L)
        } catch (_: Exception) {
            runCatching { track?.release() }
        }
    }
}
