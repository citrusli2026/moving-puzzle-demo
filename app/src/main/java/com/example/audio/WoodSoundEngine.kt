package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure Kotlin offline procedural wood-block & marimba sound synthesizer.
 * Zero external audio assets and zero permissions required.
 */
class WoodSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    private val pickupSamples: ShortArray by lazy {
        synthesizeWoodPop(startFreq = 310.0, endFreq = 470.0, durationMs = 62, volume = 0.40)
    }

    private val rotateSamples: ShortArray by lazy {
        synthesizeWoodClack(freqA = 620.0, freqB = 980.0, durationMs = 52, volume = 0.42)
    }

    private val snapSamples: ShortArray by lazy {
        synthesizeOakThud(baseFreq = 260.0, clickFreq = 1120.0, durationMs = 110, volume = 0.62)
    }

    private val bounceSamples: ShortArray by lazy {
        synthesizeWoodPop(startFreq = 280.0, endFreq = 185.0, durationMs = 75, volume = 0.30)
    }

    private val winSamples: ShortArray by lazy {
        synthesizeMarimbaFanfare()
    }

    fun playPickup() {
        if (enabled) playPcm(pickupSamples)
    }

    fun playRotate() {
        if (enabled) playPcm(rotateSamples)
    }

    fun playSnap() {
        if (enabled) playPcm(snapSamples)
    }

    fun playBounce() {
        if (enabled) playPcm(bounceSamples)
    }

    fun playWin() {
        if (enabled) playPcm(winSamples)
    }

    fun release() {
        scope.cancel()
    }

    private fun playPcm(samples: ShortArray) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteCount = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(byteCount.coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val sleepMs = (samples.size * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(sleepMs)
            } catch (_: Throwable) {
                // Gracefully ignore audio unavailability on headless/muted environments.
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun synthesizeWoodPop(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t.coerceIn(0.0, 1.0)) * exp(-3.5 * t)
            val sample = (sin(phase) + 0.25 * sin(phase * 2.0)) * env * volume
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeWoodClack(
        freqA: Double,
        freqB: Double,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val env = exp(-9.0 * t)
            val wave = sin(2.0 * PI * freqA * timeSec) * 0.65 +
                sin(2.0 * PI * freqB * timeSec) * 0.35
            out[i] = ((wave * env * volume).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeOakThud(
        baseFreq: Double,
        clickFreq: Double,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = sampleRate * durationMs / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val thudEnv = exp(-7.0 * t)
            val clickEnv = exp(-28.0 * t)
            val thud = sin(2.0 * PI * (baseFreq - 80.0 * t) * timeSec) * thudEnv
            val harmonic = sin(2.0 * PI * (baseFreq * 2.15) * timeSec) * exp(-14.0 * t) * 0.35
            val click = sin(2.0 * PI * clickFreq * timeSec) * clickEnv * 0.45
            val sample = (thud + harmonic + click) * volume
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeMarimbaFanfare(): ShortArray {
        // Cheerful C-major pentatonic wood marimba arpeggio (C5 E5 G5 C6)
        val notes = listOf(523.25, 659.25, 783.99, 1046.50)
        val startsMs = listOf(0, 110, 220, 350)
        val totalMs = 900
        val count = sampleRate * totalMs / 1000
        val mix = DoubleArray(count)

        notes.forEachIndexed { idx, freq ->
            val startSample = sampleRate * startsMs[idx] / 1000
            val noteLen = sampleRate * (if (idx == notes.lastIndex) 520 else 320) / 1000
            for (j in 0 until noteLen) {
                val target = startSample + j
                if (target >= count) break
                val t = j.toDouble() / noteLen
                val timeSec = j.toDouble() / sampleRate
                val attack = (j.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                val env = attack * exp(-4.8 * t)
                val tone = sin(2.0 * PI * freq * timeSec) * 0.72 +
                    sin(2.0 * PI * freq * 3.98 * timeSec) * 0.14 * exp(-12.0 * t)
                mix[target] += tone * env * 0.42
            }
        }

        return ShortArray(count) { i ->
            (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
