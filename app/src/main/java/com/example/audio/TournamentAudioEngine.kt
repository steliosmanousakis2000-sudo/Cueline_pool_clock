package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

class TournamentAudioEngine(
    context: Context,
    private val onAudioOutputTriggered: (durationMs: Long) -> Unit = {}
) {
    private val appContext = context.applicationContext

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loadedIds = mutableSetOf<Int>()

    private var chimeSoundId: Int = 0
    private var warningBeepId: Int = 0
    private var finalSecondBeepId: Int = 0
    private var foulBuzzerId: Int = 0
    private var extensionChimeId: Int = 0
    private var deniedToneId: Int = 0

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        prepareSounds()
    }

    private fun prepareSounds() {
        val dir = appContext.cacheDir
        chimeSoundId = loadPcmAsWav(dir, "cueline_chime_10s.wav", synthesizeTenSecondChime())
        warningBeepId = loadPcmAsWav(dir, "cueline_warn_beep.wav", synthesizeWarningBeep(1568.0))
        finalSecondBeepId = loadPcmAsWav(dir, "cueline_final_beep.wav", synthesizeWarningBeep(1865.0))
        foulBuzzerId = loadPcmAsWav(dir, "cueline_foul_buzzer.wav", synthesizeFoulBuzzer())
        extensionChimeId = loadPcmAsWav(dir, "cueline_ext_chime.wav", synthesizeExtensionChime())
        deniedToneId = loadPcmAsWav(dir, "cueline_denied_tone.wav", synthesizeDeniedTone())
    }

    fun playTenSecondChime(volume: Float) {
        playLoaded(chimeSoundId, (volume * 0.65f).coerceIn(0f, 1f), 320L)
    }

    fun playWarningBeep(secondsLeft: Int, volume: Float) {
        val id = if (secondsLeft == 1) finalSecondBeepId else warningBeepId
        playLoaded(id, volume.coerceIn(0f, 1f), 200L)
    }

    fun playFoulBuzzer(volume: Float) {
        playLoaded(foulBuzzerId, volume.coerceIn(0f, 1f), 980L)
    }

    fun playExtensionChime(volume: Float) {
        playLoaded(extensionChimeId, volume.coerceIn(0f, 1f), 340L)
    }

    fun playExtensionDenied(volume: Float) {
        playLoaded(deniedToneId, volume.coerceIn(0f, 1f), 280L)
    }

    private fun playLoaded(soundId: Int, volume: Float, durationMs: Long) {
        if (soundId == 0 || volume <= 0.001f) return
        if (soundId in loadedIds) {
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
            onAudioOutputTriggered(durationMs)
        }
    }

    fun release() {
        soundPool.release()
    }

    private fun loadPcmAsWav(dir: File, filename: String, samples: ShortArray): Int {
        val file = File(dir, filename)
        val wavBytes = encodeWav(samples, SAMPLE_RATE)
        FileOutputStream(file).use { it.write(wavBytes) }
        return soundPool.load(file.absolutePath, 1)
    }

    companion object {
        private const val SAMPLE_RATE = 44100

        /**
         * Prepends 15ms silence and appends 120ms silence pad so Android AudioFlinger/HAL
         * never truncates attack transients or cuts off the tail of short tones.
         */
        private fun padAndConvert(
            coreDurationSec: Double,
            generator: (t: Double) -> Double
        ): ShortArray {
            val leadPad = (0.015 * SAMPLE_RATE).toInt()
            val coreSamples = (coreDurationSec * SAMPLE_RATE).toInt()
            val tailPad = (0.120 * SAMPLE_RATE).toInt()
            val out = ShortArray(leadPad + coreSamples + tailPad)
            for (i in 0 until coreSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val v = generator(t).coerceIn(-0.98, 0.98)
                out[leadPad + i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }

        private fun synthesizeTenSecondChime(): ShortArray {
            val dur = 0.28
            return padAndConvert(dur) { t ->
                val attack = min(1.0, t / 0.012)
                val decay = exp(-t * 9.5)
                val tone = 0.72 * sin(2 * PI * 880.0 * t) + 0.28 * sin(2 * PI * 1318.5 * t)
                0.70 * attack * decay * tone
            }
        }

        private fun synthesizeWarningBeep(freqHz: Double): ShortArray {
            val dur = 0.13
            return padAndConvert(dur) { t ->
                val attack = min(1.0, t / 0.004)
                val release = min(1.0, (dur - t) / 0.018).coerceAtLeast(0.0)
                val tone = 0.82 * sin(2 * PI * freqHz * t) + 0.18 * sin(2 * PI * (freqHz * 2.0) * t)
                0.90 * attack * release * tone
            }
        }

        private fun synthesizeFoulBuzzer(): ShortArray {
            val dur = 0.90
            return padAndConvert(dur) { t ->
                val attack = min(1.0, t / 0.015)
                val release = min(1.0, (dur - t) / 0.050).coerceAtLeast(0.0)
                val wobble = 1.0 + 0.015 * sin(2 * PI * 14.0 * t)
                val f1 = 196.0 * wobble
                val f2 = 246.94 * wobble
                val rich = (
                    0.48 * sin(2 * PI * f1 * t) +
                        0.32 * sin(2 * PI * (f1 * 2.0) * t) +
                        0.26 * sin(2 * PI * f2 * t) +
                        0.18 * sin(2 * PI * (f1 * 3.0) * t)
                    )
                0.85 * attack * release * rich
            }
        }

        private fun synthesizeExtensionChime(): ShortArray {
            val dur = 0.28
            return padAndConvert(dur) { t ->
                val attack = min(1.0, t / 0.008)
                val release = min(1.0, (dur - t) / 0.030).coerceAtLeast(0.0)
                val freq = if (t < 0.12) 783.99 else 1174.66
                val localT = if (t < 0.12) t else t - 0.12
                val localEnv = exp(-localT * 6.0)
                val tone = 0.78 * sin(2 * PI * freq * t) + 0.22 * sin(2 * PI * freq * 2.0 * t)
                0.80 * attack * release * localEnv * tone
            }
        }

        private fun synthesizeDeniedTone(): ShortArray {
            val dur = 0.24
            return padAndConvert(dur) { t ->
                val inFirst = t < 0.10
                val inGap = t in 0.10..0.13
                if (inGap) return@padAndConvert 0.0
                val localT = if (inFirst) t else t - 0.13
                val localDur = if (inFirst) 0.10 else 0.11
                val attack = min(1.0, localT / 0.005)
                val release = min(1.0, (localDur - localT) / 0.015).coerceAtLeast(0.0)
                val freq = if (inFirst) 310.0 else 220.0
                val buzz = 0.70 * sin(2 * PI * freq * t) + 0.30 * sin(2 * PI * freq * 2.0 * t)
                0.82 * attack * release * buzz
            }
        }

        private fun encodeWav(samples: ShortArray, sampleRate: Int): ByteArray {
            val byteDataSize = samples.size * 2
            val totalSize = 36 + byteDataSize
            val out = ByteArrayOutputStream(44 + byteDataSize)

            fun writeAscii(s: String) = s.forEach { out.write(it.code) }
            fun writeIntLE(v: Int) {
                out.write(v and 0xFF)
                out.write((v shr 8) and 0xFF)
                out.write((v shr 16) and 0xFF)
                out.write((v shr 24) and 0xFF)
            }
            fun writeShortLE(v: Int) {
                out.write(v and 0xFF)
                out.write((v shr 8) and 0xFF)
            }

            writeAscii("RIFF")
            writeIntLE(totalSize)
            writeAscii("WAVE")
            writeAscii("fmt ")
            writeIntLE(16) // PCM chunk size
            writeShortLE(1) // PCM format
            writeShortLE(1) // Mono
            writeIntLE(sampleRate)
            writeIntLE(sampleRate * 2) // Byte rate
            writeShortLE(2) // Block align
            writeShortLE(16) // Bits per sample
            writeAscii("data")
            writeIntLE(byteDataSize)
            for (s in samples) {
                writeShortLE(s.toInt())
            }
            return out.toByteArray()
        }
    }
}
