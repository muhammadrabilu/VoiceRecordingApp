package com.voicerecordingapp.ui.screen.chat

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import kotlin.math.abs

const val SAMPLE_RATE = 44100
const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT


class AudioRecorder(
    private val context: Context
) {

    private var audioRecord: AudioRecord? = null
    var isRecording by mutableStateOf(false)

    private val amplitudes = mutableStateListOf(1, 3, 56, 78, 90)
    private val recordedSamples = mutableListOf<Short>()

    fun start(onProgress: (peak: Int, sizeBytes: Long, durationSec: Float) -> Unit) {
        amplitudes.clear()
        recordedSamples.clear()
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            throw SecurityException("RECORD_AUDIO permission not granted")
        }

        val bufferSize = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT
        )

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            bufferSize
        )

        audioRecord?.startRecording()
        isRecording = true

        Thread {
            val buffer = ShortArray(bufferSize)
            var samplesSinceLastAmplitude = 0
            val amplitudeWindow = 1024 // samples per amplitude bar

            while (isRecording) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (read > 0) {
                    // store samples
                    for (i in 0 until read) {
                        recordedSamples.add(buffer[i])
                        samplesSinceLastAmplitude++
                    }

                    // compute amplitude every window
                    if (samplesSinceLastAmplitude >= amplitudeWindow) {
                        val windowSamples = recordedSamples.takeLast(amplitudeWindow)
                        val peak = windowSamples.maxOf { abs(it.toInt()) }
                        amplitudes.add(normalize(peak))

                        // size in bytes
                        val sizeBytes = recordedSamples.size * 2L // PCM16 → 2 bytes per sample

                        // duration in seconds (float)
                        val durationSec = recordedSamples.size.toFloat() / SAMPLE_RATE

                        // callback for UI
                        onProgress(peak, sizeBytes, durationSec)

                        samplesSinceLastAmplitude = 0
                    }
                }
            }
        }.start()
    }



    fun stop(): ShortArray {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        return recordedSamples.toShortArray()
    }

    private fun normalize(value: Int): Int {
        return (value / 32767f * 100).toInt()
    }

}
