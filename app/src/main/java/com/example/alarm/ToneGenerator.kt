package com.example.alarm

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class ToneGenerator {
  data class TonePreset(
    val id: String,
    val name: String,
    val category: String, // "Pleasant" or "Energizing"
    val description: String,
    val frequencies: List<Double>,
    val tempoDelayMs: Long = 80,
    val cyclePauseMs: Long = 1200
  )

  companion object {
    val PRESETS = listOf(
      TonePreset(
        id = "SUNRISE",
        name = "Sunrise Harmony",
        category = "Pleasant",
        description = "Warm pentatonic chime rising like early dawn",
        frequencies = listOf(392.0, 440.0, 523.25, 587.33, 659.25), // G4, A4, C5, D5, E5
        tempoDelayMs = 90,
        cyclePauseMs = 1300
      ),
      TonePreset(
        id = "EUPHORIA",
        name = "Morning Euphoria",
        category = "Energizing",
        description = "Bright, uplifting arpeggio to boost dopamine and alertness",
        frequencies = listOf(523.25, 659.25, 783.99, 1046.50), // C5, E5, G5, C6
        tempoDelayMs = 60,
        cyclePauseMs = 900
      ),
      TonePreset(
        id = "ZEN_BELLS",
        name = "Zen Bamboo Bells",
        category = "Pleasant",
        description = "Deep meditative resonant chimes for calm awakening",
        frequencies = listOf(349.23, 440.0, 523.25, 659.25), // F4, A4, C5, E5
        tempoDelayMs = 140,
        cyclePauseMs = 1500
      ),
      TonePreset(
        id = "ACOUSTIC_JOY",
        name = "Acoustic Radiance",
        category = "Energizing",
        description = "Sunny major harmonic progression inspiring motivation",
        frequencies = listOf(293.66, 369.99, 440.0, 587.33, 739.99), // D4, F#4, A4, D5, F#5
        tempoDelayMs = 70,
        cyclePauseMs = 1100
      ),
      TonePreset(
        id = "CELESTIAL",
        name = "Celestial Dawn",
        category = "Pleasant",
        description = "Ethereal morning chimes easing sleep inertia gently",
        frequencies = listOf(329.63, 493.88, 659.25, 830.61), // E4, B4, E5, G#5
        tempoDelayMs = 110,
        cyclePauseMs = 1400
      ),
      TonePreset(
        id = "MARIMBA",
        name = "Tropical Marimba",
        category = "Energizing",
        description = "Bouncy organic acoustic bar notes",
        frequencies = listOf(440.0, 554.37, 659.25, 880.0), // A4, C#5, E5, A5
        tempoDelayMs = 80,
        cyclePauseMs = 1000
      ),
      TonePreset(
        id = "RADAR",
        name = "Crisp Alert",
        category = "Energizing",
        description = "Crisp dual-tone wake-up alert chime",
        frequencies = listOf(880.0, 1174.66), // A5, D6
        tempoDelayMs = 70,
        cyclePauseMs = 800
      ),
      TonePreset(
        id = "VOICE_ONLY",
        name = "Voice & Message Only",
        category = "Pleasant",
        description = "Pure speech briefing or recorded voice memo without chime",
        frequencies = emptyList()
      )
    )

    fun getPreset(id: String): TonePreset {
      return PRESETS.firstOrNull { it.id.equals(id, ignoreCase = true) }
        ?: PRESETS.first()
    }
  }

  private var playbackJob: Job? = null
  private var audioTrack: AudioTrack? = null
  var isPlaying = false
    private set

  fun startPlaying(toneStyle: String, loop: Boolean = true) {
    if (isPlaying) stop()
    isPlaying = true

    val preset = getPreset(toneStyle)
    if (preset.frequencies.isEmpty()) {
      isPlaying = false
      return
    }

    playbackJob = CoroutineScope(Dispatchers.Default).launch {
      val sampleRate = 44100
      val minBufferSize = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT
      )

      try {
        audioTrack = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(minBufferSize * 2)
          .setTransferMode(AudioTrack.MODE_STREAM)
          .build()

        audioTrack?.play()

        do {
          for (freq in preset.frequencies) {
            if (!isActive || !isPlaying) break
            playToneBurst(audioTrack, sampleRate, freq, durationMs = 260)
            delay(preset.tempoDelayMs)
          }
          if (loop) {
            delay(preset.cyclePauseMs)
          }
        } while (isActive && isPlaying && loop)
      } catch (e: Exception) {
        Log.e("ToneGenerator", "Error in synthesized tone playback", e)
      } finally {
        cleanup()
      }
    }
  }

  private fun playToneBurst(track: AudioTrack?, sampleRate: Int, frequency: Double, durationMs: Int) {
    if (track == null || !isPlaying) return
    val numSamples = (durationMs * sampleRate) / 1000
    val buffer = ShortArray(numSamples)

    val attackSamples = (numSamples * 0.15).toInt()
    val decaySamples = (numSamples * 0.4).toInt()

    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      // Bell/chime envelope
      val envelope = when {
        i < attackSamples -> (i.toDouble() / attackSamples)
        i > (numSamples - decaySamples) -> ((numSamples - i).toDouble() / decaySamples)
        else -> 1.0
      }
      val sampleValue = (sin(2.0 * Math.PI * frequency * t) * envelope * Short.MAX_VALUE * 0.75).toInt()
      buffer[i] = sampleValue.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }

    try {
      track.write(buffer, 0, buffer.size)
    } catch (_: Exception) {}
  }

  fun stop() {
    isPlaying = false
    playbackJob?.cancel()
    cleanup()
  }

  private fun cleanup() {
    try {
      audioTrack?.stop()
      audioTrack?.release()
    } catch (_: Exception) {}
    audioTrack = null
  }
}
