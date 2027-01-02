package com.qafashtak.settings

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * كل الأصوات متولّدة جوه التطبيق كـPCM — مفيش ملفات صوت، مفيش نت، مفيش موسيقى، مفيش اهتزاز.
 * نفس الأصوات اللي في نسخة الـHTML: نغمة بميل ترددي، ضوضاء بمفلتر، وغلاف وقت.
 * كل صوت بيتبني مرة واحدة وبيتخزن، والتشغيل على AudioTrack قصير العمر.
 */
object Sound {
    private const val SR = 44100
    private val cache = HashMap<String, ShortArray>()

    private class Mix(val ms: Int) {
        val n = max(1, SR * ms / 1000)
        val buf = FloatArray(n)
    }

    private fun envelope(t: Double, d: Double, gain: Double): Double {
        if (t > d) return 0.0
        val attack = 0.01
        return if (t < attack) gain * (t / attack)
        else gain * exp(-((t - attack) / max(0.001, d - attack)) * 3.4)
    }

    private fun tone(
        m: Mix, f: Double, to: Double?, durMs: Int, gain: Double,
        delayMs: Int = 0, type: String = "sine"
    ) {
        val start = SR * delayMs / 1000
        val dur = max(1, SR * durMs / 1000)
        val d = dur.toDouble() / SR
        var phase = 0.0
        for (k in 0 until dur) {
            val i = start + k
            if (i >= m.n) break
            val p = k.toDouble() / dur
            val freq = if (to == null) f else f * Math.pow(to / f, p)
            phase += 2.0 * PI * freq / SR
            val s = when (type) {
                "triangle" -> 2.0 / PI * asin(sin(phase))
                "saw" -> 2.0 * ((phase / (2.0 * PI)) % 1.0) - 1.0
                else -> sin(phase)
            }
            m.buf[i] = (m.buf[i] + s * envelope(k.toDouble() / SR, d, gain)).toFloat()
        }
    }

    /** ضوضاء بيضاء عبر فلتر bandpass متغير التردد — بيغطي "سووشة الورق" و"قرقعة الزهر" */
    private fun noise(
        m: Mix, f: Double, to: Double?, durMs: Int, gain: Double,
        q: Double = 1.2, delayMs: Int = 0
    ) {
        val start = SR * delayMs / 1000
        val dur = max(1, SR * durMs / 1000)
        val d = dur.toDouble() / SR
        val rnd = Random(System.nanoTime())
        val damp = 1.0 / max(0.6, q)
        var low = 0.0
        var band = 0.0
        for (k in 0 until dur) {
            val i = start + k
            if (i >= m.n) break
            val p = k.toDouble() / dur
            val fc = if (to == null) f else f * Math.pow(to / f, p)
            val coef = 2.0 * sin(PI * min(fc, SR / 2.6) / SR)
            val x = rnd.nextDouble() * 2.0 - 1.0
            low += coef * band
            val high = x - low - damp * band
            band += coef * high
            m.buf[i] = (m.buf[i] + band * envelope(k.toDouble() / SR, d, gain)).toFloat()
        }
    }

    private fun build(name: String, ms: Int, block: (Mix) -> Unit): ShortArray =
        cache.getOrPut(name) {
            val m = Mix(ms)
            block(m)
            val out = ShortArray(m.n)
            for (i in 0 until m.n) out[i] = (m.buf[i].coerceIn(-1f, 1f) * 26000f).toInt().toShort()
            out
        }

    private fun emit(name: String, ms: Int, block: (Mix) -> Unit) {
        try {
            play(build(name, ms, block))
        } catch (e: Exception) {
        }
    }

    private fun play(pcm: ShortArray) {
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
                    .setSampleRate(SR)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        Thread {
            try {
                Thread.sleep(pcm.size * 1000L / SR + 150L)
            } catch (e: InterruptedException) {
            }
            try {
                track.stop()
            } catch (e: Exception) {
            }
            try {
                track.release()
            } catch (e: Exception) {
            }
        }.apply { isDaemon = true }.start()
    }

    /** دوسة زرار */
    fun tap() = emit("tap", 130) { m ->
        tone(m, 640.0, 500.0, 60, 0.09, type = "triangle")
    }

    /** قلب الكارت */
    fun flip() = emit("flip", 330) { m ->
        noise(m, 800.0, 2800.0, 150, 0.10, 0.7)
        tone(m, 420.0, 720.0, 120, 0.06)
    }

    /** رمي الزهر */
    fun dice() = emit("dice", 820) { m ->
        for (i in 0 until 7) noise(m, 1600.0, 700.0, 60, 0.07, 2.2, i * 85)
    }

    /** الزهر وقف */
    fun land() = emit("land", 420) { m ->
        tone(m, 150.0, 78.0, 220, 0.22)
        noise(m, 700.0, 220.0, 100, 0.08, 1.6)
    }

    /** صح */
    fun ok() = emit("ok", 330) { m ->
        tone(m, 660.0, null, 90, 0.15, type = "triangle")
        tone(m, 990.0, null, 130, 0.13, 75, "triangle")
    }

    /** غلط */
    fun no() = emit("no", 300) { m ->
        tone(m, 230.0, 145.0, 200, 0.15, type = "saw")
    }

    /** فوز / نهاية جولة */
    fun win() = emit("win", 720) { m ->
        val notes = doubleArrayOf(523.0, 659.0, 784.0, 1046.0)
        for (i in notes.indices) tone(m, notes[i], null, 170, 0.13, i * 85, "triangle")
    }

    /** تمرير الموبايل */
    fun pass() = emit("pass", 420) { m ->
        tone(m, 500.0, 780.0, 140, 0.10)
        noise(m, 1500.0, 600.0, 180, 0.045, 1.4, 40)
    }
}
