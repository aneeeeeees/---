package com.example

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object SoundSynthesizer {
    private const val SAMPLE_RATE = 22050

    suspend fun playSuspense() = withContext(Dispatchers.Default) {
        val durationMs = 1500
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        
        var currentPhase = 0.0
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            // Low sweeping drone building volume and frequency (e.g. from 60Hz to 180Hz)
            val freq = 60.0 + (progress * 120.0)
            
            // Pulsing volume envelope
            val pulse = 0.7 * sin(2 * Math.PI * 12.0 * progress) + 0.3
            val volumeEnvelope = progress * (0.6 + 0.4 * pulse)
            
            currentPhase += 2 * Math.PI * freq / SAMPLE_RATE
            val sineVal = sin(currentPhase)
            
            buffer[i] = (sineVal * 28000.0 * volumeEnvelope).toInt().toShort()
        }
        playAudioBuffer(buffer)
    }

    suspend fun playFart() = withContext(Dispatchers.Default) {
        val durationMs = 600
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        
        var currentPhase = 0.0
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            // Low frequency drop from 110 Hz down to 35 Hz
            val freq = 110.0 - (progress * 75.0)
            
            // Volume flutter to simulate bubble vibrations
            val flutter = 0.8 + 0.2 * sin(2 * Math.PI * 15.0 * progress)
            
            // Generate distorted custom waveform (sawtooth)
            currentPhase += freq / SAMPLE_RATE
            if (currentPhase > 1.0) currentPhase -= 1.0
            
            val rawValue = (currentPhase * 2.0 - 1.0) // sawtooth
            // Add some gritty noise spikes
            val noise = (Math.random() * 2.0 - 1.0) * 0.15
            
            // Extreme clipping distortion for comedic flatulence effect
            var sample = (rawValue + noise) * flutter * 2.0
            if (sample > 1.0) sample = 1.0
            if (sample < -1.0) sample = -1.0
            
            // Exponential volume decay towards the end
            val volumeEnvelope = if (progress > 0.7) {
                1.0 - ((progress - 0.7) / 0.3)
            } else {
                1.0
            }
            
            buffer[i] = (sample * 25000.0 * volumeEnvelope).toInt().toShort()
        }
        
        playAudioBuffer(buffer)
    }

    suspend fun playKiss() = withContext(Dispatchers.Default) {
        val durationMs = 300
        val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        
        var currentPhase = 0.0
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            
            // Pitch sweeps up rapidly from 900Hz to 1900Hz
            val freq = 900.0 + (progress * 1000.0)
            
            currentPhase += 2 * Math.PI * freq / SAMPLE_RATE
            val sineVal = sin(currentPhase)
            
            // Volume starts high, decays rapidly
            val volumeEnvelope = Math.exp(-progress * 6.0)
            
            buffer[i] = (sineVal * 28000.0 * volumeEnvelope).toInt().toShort()
        }
        
        playAudioBuffer(buffer)
    }

    suspend fun playLaugh() = withContext(Dispatchers.Default) {
        val chuckleCount = 4
        val chuckleDurationMs = 130
        val gapDurationMs = 70
        
        val chuckleSamples = (SAMPLE_RATE * (chuckleDurationMs / 1000.0)).toInt()
        val gapSamples = (SAMPLE_RATE * (gapDurationMs / 1000.0)).toInt()
        
        val totalSamples = (chuckleSamples + gapSamples) * chuckleCount
        val buffer = ShortArray(totalSamples)
        
        var globalIndex = 0
        for (c in 0 until chuckleCount) {
            var currentPhase = 0.0
            // Synthesis of a chuckle
            for (i in 0 until chuckleSamples) {
                val progress = i.toDouble() / chuckleSamples
                // Pitch falls from 420Hz to 260Hz
                val freq = 420.0 - (progress * 160.0)
                
                currentPhase += 2 * Math.PI * freq / SAMPLE_RATE
                val sineVal = sin(currentPhase)
                
                // Volume envelope for the chuckle burst
                val volumeEnvelope = sin(progress * Math.PI) * Math.exp(-progress * 2.5)
                
                if (globalIndex < totalSamples) {
                    buffer[globalIndex++] = (sineVal * 25000.0 * volumeEnvelope).toInt().toShort()
                }
            }
            
            // Silence buffer gap
            for (i in 0 until gapSamples) {
                if (globalIndex < totalSamples) {
                    buffer[globalIndex++] = 0
                }
            }
        }
        
        playAudioBuffer(buffer)
    }

    private fun playAudioBuffer(buffer: ShortArray) {
        var audioTrack: AudioTrack? = null
        try {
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            audioTrack = track

            track.write(buffer, 0, buffer.size)
            track.play()
            
            val durationMs = (buffer.size * 1000L) / SAMPLE_RATE
            Thread.sleep(durationMs + 100L)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                audioTrack?.stop()
            } catch (ex: Exception) {
                // Ignore
            }
            try {
                audioTrack?.release()
            } catch (ex: Exception) {
                // Ignore
            }
        }
    }
}
