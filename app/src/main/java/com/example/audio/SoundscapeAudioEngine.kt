package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

class SoundscapeAudioEngine(private val context: Context) {
    private var ambientJob: Job? = null
    private var alarmJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var rainVol = 0f

    @Volatile
    private var forestVol = 0f

    @Volatile
    private var fireplaceVol = 0f

    fun updateAmbientMix(rain: Float, forest: Float, fireplace: Float, scope: CoroutineScope) {
        rainVol = rain.coerceIn(0f, 1f)
        forestVol = forest.coerceIn(0f, 1f)
        fireplaceVol = fireplace.coerceIn(0f, 1f)
        val anyPlaying = rainVol > 0.01f || forestVol > 0.01f || fireplaceVol > 0.01f
        if (!anyPlaying) {
            stopAmbient()
        } else if (ambientJob?.isActive != true) {
            startAmbient(scope)
        }
    }

    private fun startAmbient(scope: CoroutineScope) {
        ambientJob?.cancel()
        ambientJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = track
            runCatching { track.play() }

            val buffer = ShortArray(1024)
            var lpRain = 0f
            var lpForest = 0f
            var phase = 0.0
            while (isActive) {
                val rV = rainVol
                val fV = forestVol
                val cV = fireplaceVol
                for (i in buffer.indices) {
                    val white = Random.nextFloat() * 2f - 1f
                    // Gentle rain: low-passed noise
                    lpRain += 0.14f * (white - lpRain)
                    // Forest breeze: deeper slow-modulated noise + soft harmonic whistle
                    lpForest += 0.035f * (white - lpForest)
                    phase += 0.0004
                    val breezeMod = (0.6 + 0.4 * sin(phase)).toFloat()
                    // Fireplace crackle: warm rumble + occasional crackle pop
                    val crackle = if (Random.nextFloat() > 0.996f) (Random.nextFloat() * 0.7f) else 0f

                    val sample = (lpRain * rV * 0.45f) +
                        (lpForest * breezeMod * fV * 0.55f) +
                        ((lpForest * 0.5f + crackle) * cV * 0.5f)
                    buffer[i] = (sample.coerceIn(-0.9f, 0.9f) * Short.MAX_VALUE).toInt().toShort()
                }
                runCatching { track.write(buffer, 0, buffer.size) }
            }
            runCatching {
                track.stop()
                track.release()
            }
            audioTrack = null
        }
    }

    fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
    }

    fun startAlarmRing(scope: CoroutineScope) {
        stopAlarmRing()
        alarmJob = scope.launch(Dispatchers.Default) {
            val toneGen = runCatching { ToneGenerator(AudioManager.STREAM_ALARM, 65) }.getOrNull()
            while (isActive) {
                runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 320) }
                triggerShortPulseVibration()
                delay(1400)
            }
            runCatching { toneGen?.release() }
        }
    }

    fun stopAlarmRing() {
        alarmJob?.cancel()
        alarmJob = null
    }

    @Suppress("DEPRECATION")
    private fun triggerShortPulseVibration() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(180)
                }
            }
        }
    }

    fun releaseAll() {
        stopAmbient()
        stopAlarmRing()
    }
}
