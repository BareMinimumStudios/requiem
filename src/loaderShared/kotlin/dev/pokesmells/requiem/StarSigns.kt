package dev.pokesmells.requiem

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Positions are in scaled GUI pixels, so a glint stays crisp on small windows. */
internal class StarSigns(private val seed: Int) {
    private val config get() = RequiemSettings.config
    private var voiceAt = -1
    private var phraseAt = -1
    private var fadeAt = -1
    private val eyeEnabled = config.eyeConstellation &&
        Math.floorMod(seed, 100) < config.eyeChance.coerceIn(0, 100)
    private val effects get() = !config.plainInterface && !config.reducedMotion && !config.lowFlash &&
        config.playCinematics && config.starCount > 0
    private val period = (360 / config.constellationFrequency.coerceIn(0.2, 3.0)).toInt()

    fun advance(age: Int, next: Line?) {
        if (next == null) {
            fadeAt = age
        } else if (next.spoken) {
            if (voiceAt < 0) voiceAt = age
            if (phraseAt < 0 || age - phraseAt > 38) {
                RequiemAudio.play(config.voiceSound, config.voiceVolume, if (phraseAt < 0) 0.97f else 0.87f)
            }
            phraseAt = age
        }
    }

    fun response(clock: Float): Float {
        if (voiceAt < 0 || !effects) return 0f
        val release = if (fadeAt < 0) 1f else 1f - smoothStep((clock - fadeAt) / 12f)
        return smoothStep((clock - voiceAt) / 18f) * release
    }

    fun draw(
        width: Int, height: Int, clock: Float, opacity: Float, x: Float, y: Float, captionY: Int,
        fill: (Int, Int, Int, Int, Int) -> Unit,
    ) {
        if (!effects || opacity <= 0f) return
        val time = clock * config.skyDrift.coerceIn(0.0, 2.0).toFloat()
        val dust = config.dustCount.coerceIn(0, 120)
        for (i in 0 until dust) {
            val star = StarField.stars[i + 600]
            val u = (star.x + 2f + time * 0.00018f * star.phase) % 1f
            val v = (star.y + 2f + time * (0.00013f + star.phase * 0.00035f)) % 1f
            val px = (u * width + (x - 0.5f) * 6f).roundToInt()
            val py = (v * height + (y - 0.5f) * 4f).roundToInt()
            val pulse = 0.18f + 0.10f * sin(time * 0.028f + i)
            fill(px, py, px + 1, py + 1, tinted(config.betweenColor, opacity * pulse))
        }
        if (config.constellationFrequency > 0) {
            val phase = clock % period
            val light = smoothStep((phase - 43f) / 34f) * (1f - smoothStep((phase - 83f) / 36f))
            if (light > 0f) {
                val left = ((clock / period).toInt() + seed) and 1 == 0
                val cx = width * if (left) 0.15f else 0.85f
                val cy = height * if (left) 0.34f else 0.65f
                val scale = min(width, height) * 0.009f
                for (i in 0 until cluster.lastIndex) {
                    val a = cluster[i]
                    val b = cluster[i + 1]
                    for (j in 0..12) {
                        val u = j / 12f
                        val px = (cx + scale * (a.first + u * (b.first - a.first))).roundToInt()
                        val py = (cy + scale * (a.second + u * (b.second - a.second))).roundToInt()
                        val alpha = if (j == 0 || j == 12) 0.86f else 0.19f
                        fill(px, py, px + 1, py + 1, tinted(config.starColor, light * opacity * alpha))
                    }
                }
            }
        }
        val presence = response(clock)
        if (!eyeEnabled || presence <= 0f || captionY < 45) return
        val radius = min(min(width * 0.16f, height * 0.132f) * config.eyeSize.coerceIn(0.4, 2.0).toFloat(),
            (captionY - 12) * 0.32f)
        BetweenEye.draw(width * 0.5f, captionY * 0.51f, radius, x, y, time, clock - phraseAt,
            presence, opacity, config.betweenColor, config.eyeBlink, fill)
    }

    companion object {
        private val cluster = listOf(-12 to 4, -7 to -3, -2 to 1, 5 to -7, 9 to -1, 6 to 4)
    }
}
