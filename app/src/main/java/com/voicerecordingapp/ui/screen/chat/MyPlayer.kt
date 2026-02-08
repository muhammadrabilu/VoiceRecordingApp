package com.voicerecordingapp.ui.screen.chat

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

class MyPlayer {

    companion object Companion {
        fun extractAmplitudes(
            samples: ShortArray,
            windowSize: Int = 1024,
            targetMax: Int = 100
        ): List<Int> {
            if (samples.isEmpty()) return emptyList()

            val amplitudes = ArrayList<Int>(samples.size / windowSize)
            val maxPcmValue = 32767f

            var i = 0
            while (i < samples.size) {
                val end = minOf(i + windowSize, samples.size)
                var peak = 0

                for (j in i until end) {
                    val v = abs(samples[j].toInt())
                    if (v > peak) peak = v
                }

                val normalized =
                    ((peak / maxPcmValue) * targetMax).toInt()

                amplitudes.add(normalized)
                i += windowSize
            }

            return amplitudes
        }
    }

    private var audioTrack: AudioTrack? = null
    private var totalFrames = 0

    var isPlaying by mutableStateOf(false)


    fun play(
        pcmData: ShortArray,
        onProgress: (positionMs: Long, progress: Float) -> Unit
    ) {
        val sampleRate = SAMPLE_RATE
        val bytesPerFrame = 2

        totalFrames = pcmData.size / bytesPerFrame

        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioTrack = AudioTrack(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
            AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            minBufferSize,
            AudioTrack.MODE_STREAM,
            AudioManager.AUDIO_SESSION_ID_GENERATE
        )

        audioTrack?.play()

        // write PCM in background
        Thread {
            audioTrack?.write(
                pcmData,
                0,
                pcmData.size,
                AudioTrack.WRITE_BLOCKING
            )
        }.start()

        // progress loop
        Thread {
            while (audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                if (!isPlaying)
                    isPlaying = true
                val framesPlayed = audioTrack?.playbackHeadPosition ?: 0

                val positionMs =
                    framesPlayed * 1000L / sampleRate

                val progress =
                    framesPlayed.toFloat() / totalFrames

                if (framesPlayed >= totalFrames) {
                    isPlaying = false
                    stop()
                }

                onProgress(positionMs, progress.coerceIn(0f, 1f))

                Thread.sleep(50)
            }
        }.start()
    }

    fun stop() {
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }
}
