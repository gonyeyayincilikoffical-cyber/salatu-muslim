package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.data.EzanType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

object EzanAudioPlayer {
    private var currentJob: Job? = null
    private var currentAudioTrack: AudioTrack? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    fun playEzanSound(ezanType: EzanType, onPlaybackFinished: () -> Unit = {}) {
        stop()
        currentJob = scope.launch {
            try {
                when (ezanType) {
                    EzanType.MEKKE -> playMekkeStyleAdhan()
                    EzanType.MEDINE -> playMedineStyleAdhan()
                    EzanType.ISTANBUL -> playIstanbulMakamAdhan()
                    EzanType.HUZUR -> playCalmSoftAdhan()
                    EzanType.KLASIK_TON -> playClassicChime()
                }
            } catch (e: Exception) {
                Log.e("EzanAudioPlayer", "Playback error", e)
            } finally {
                onPlaybackFinished()
            }
        }
    }

    fun stop() {
        currentJob?.cancel()
        currentJob = null
        try {
            currentAudioTrack?.stop()
            currentAudioTrack?.release()
        } catch (e: Exception) {
            // Ignore
        }
        currentAudioTrack = null
    }

    fun isPlaying(): Boolean {
        return currentJob?.isActive == true && currentAudioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING
    }

    private suspend fun playMekkeStyleAdhan() {
        // Mekke Ali Mulla style: High resonant opening note (A4 / 440Hz -> C5 / 523Hz -> D5 / 587Hz)
        // "ALLAHU AKBAR, ALLAHU AKBAR"
        val notes = listOf(
            Note(440.0, 800), Note(523.25, 1200), Note(587.33, 1600), Note(0.0, 300), // Allahu Akbar
            Note(440.0, 800), Note(523.25, 1200), Note(587.33, 1600), Note(0.0, 500), // Allahu Akbar
            Note(587.33, 1200), Note(659.25, 1400), Note(587.33, 1800), Note(0.0, 400), // Ashhadu an la
            Note(523.25, 1000), Note(440.0, 1500) // ilaha illallah
        )
        playNotesSequence(notes, sampleRate = 22050, warmHarmonics = true)
    }

    private suspend fun playMedineStyleAdhan() {
        // Medine Şeyh İsam Buhari style: Gentle melodic Rast/Bayati cadence
        val notes = listOf(
            Note(392.0, 900), Note(440.0, 1100), Note(493.88, 1500), Note(0.0, 300),
            Note(392.0, 900), Note(440.0, 1100), Note(493.88, 1500), Note(0.0, 500),
            Note(523.25, 1200), Note(493.88, 1200), Note(440.0, 1600), Note(0.0, 400),
            Note(392.0, 1800)
        )
        playNotesSequence(notes, sampleRate = 22050, warmHarmonics = true)
    }

    private suspend fun playIstanbulMakamAdhan() {
        // Turkish Hicaz makam: distinctive micro-inflected oriental warmth
        val notes = listOf(
            Note(293.66, 1000), Note(311.13, 1100), Note(369.99, 1400), Note(392.0, 1600), Note(0.0, 300), // Allahu Akbar
            Note(293.66, 1000), Note(311.13, 1100), Note(369.99, 1400), Note(392.0, 1600), Note(0.0, 500), // Allahu Akbar
            Note(440.0, 1400), Note(369.99, 1200), Note(311.13, 1500), Note(293.66, 2000)
        )
        playNotesSequence(notes, sampleRate = 22050, warmHarmonics = true)
    }

    private suspend fun playCalmSoftAdhan() {
        // Soft ambient tone with gentle bell-sine waves
        val notes = listOf(
            Note(261.63, 1200), Note(329.63, 1400), Note(392.0, 1800), Note(0.0, 400),
            Note(261.63, 1200), Note(329.63, 1400), Note(392.0, 1800), Note(0.0, 600),
            Note(523.25, 2000), Note(392.0, 2200)
        )
        playNotesSequence(notes, sampleRate = 22050, warmHarmonics = false)
    }

    private suspend fun playClassicChime() {
        // Modern Islamic prayer clock chime
        val notes = listOf(
            Note(523.25, 350), Note(659.25, 350), Note(783.99, 500), Note(0.0, 200),
            Note(523.25, 350), Note(659.25, 350), Note(783.99, 700)
        )
        playNotesSequence(notes, sampleRate = 22050, warmHarmonics = false)
    }

    private suspend fun playNotesSequence(
        notes: List<Note>,
        sampleRate: Int,
        warmHarmonics: Boolean
    ) {
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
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
            .setBufferSizeInBytes(maxOf(minBufferSize, sampleRate * 2))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        currentAudioTrack = track
        track.play()

        for (note in notes) {
            if (currentJob?.isActive != true) break

            if (note.freq == 0.0) {
                delay(note.durationMs)
                continue
            }

            val numSamples = (sampleRate * note.durationMs / 1000.0).toInt()
            val sampleBuffer = ShortArray(numSamples)

            val attackSamples = (sampleRate * 0.08).toInt()
            val releaseSamples = (sampleRate * 0.15).toInt()

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                // Fundamental sine
                var valSine = sin(2 * Math.PI * note.freq * t)

                if (warmHarmonics) {
                    // Add vocal organ/flute harmonics for rich adhan timbre
                    valSine += 0.3 * sin(2 * Math.PI * (note.freq * 2) * t)
                    valSine += 0.15 * sin(2 * Math.PI * (note.freq * 3) * t)
                    valSine += 0.08 * sin(2 * Math.PI * (note.freq * 4) * t)
                    valSine /= 1.53
                }

                // Smooth envelope (ADSR)
                val envelope = when {
                    i < attackSamples -> i.toDouble() / attackSamples
                    i > numSamples - releaseSamples -> (numSamples - i).toDouble() / releaseSamples
                    else -> 1.0
                }

                val sampleVal = (valSine * envelope * 24000.0).toInt().coerceIn(-32767, 32767)
                sampleBuffer[i] = sampleVal.toShort()
            }

            track.write(sampleBuffer, 0, sampleBuffer.size)
        }
    }

    private data class Note(val freq: Double, val durationMs: Long)
}
