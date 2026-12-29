package dev.pokesmells.requiem

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Positions are in scaled GUI pixels, so a glint stays crisp on small windows. */
internal class StarSigns(private val seed: Int) {
    private val config get() = RequiemSettings.config
    private var lastChime = -1
    private var voiceAt = -1
    private var fadeAt = -1
    private var windAt = -50
    private var lastX = 0.5f
    private var lastY = 0.5f

    private val eyeEnabled = config.eyeConstellation &&
        Math.floorMod(seed, 100) < config.eyeChance.coerceIn(0, 100)
    private val effects get() = !config.plainInterface && !config.reducedMotion && !config.lowFlash &&
        config.playCinematics && config.starCount > 0
    private val period = (360 / config.constellationFrequency.coerceIn(0.2, 3.0)).toInt()

    fun speak(age: Int) {
        voiceAt = age
        RequiemAudio.play(config.voiceSound, config.voiceVolume, 0.94f + (seed and 7) * 0.015f)
    }

    fun dismiss(age: Int) {
        if (voiceAt >= 0) fadeAt = age
    }

    fun tick(age: Int, x: Float, y: Float) {
        if (!effects) return
        val drift = abs(x - lastX) + abs(y - lastY)
        if (config.cursorStarDrift && age - windAt > 42 && drift > 0.014f) {
            windAt = age
            RequiemAudio.play(if (x < lastX) config.windLeftSound else config.windRightSound, config.windVolume)
        }
        lastX = x
        lastY = y
        val rising = eyeEnabled && age == voiceAt + 13 && voiceAt >= 0 && fadeAt < 0
        val linking = config.constellationFrequency > 0 && age % period == 62
        if ((rising || linking) && (lastChime < 0 || age - lastChime > 46)) {
            lastChime = age
            RequiemAudio.play(config.constellationSound, config.constellationVolume)
        }
    }

    fun response(clock: Float): Float {
        if (voiceAt < 0 || !effects) return 0f
        val release = if (fadeAt < 0) 1f else 1f - smoothStep((clock - fadeAt) / 12f)
        return smoothStep((clock - voiceAt) / 22f) * release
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
        val radius = min(min(width * 0.18f, height * 0.146f) * config.eyeSize.coerceIn(0.4, 2.0).toFloat(),
            (captionY - 14) * 0.46f)
        val cx = width * 0.5f
        val cy = captionY * 0.53f + sin(time * 0.028f) * 1.3f
        val glow = opacity * presence
        val tint = config.betweenColor
        for (i in eye.indices) {
            val (u, v) = eye[i]
            val star = StarField.stars[800 + i]
            val gather = smoothStep(presence * 1.35f - star.phase * 0.35f)
            val px = (cx + radius * (u + star.x * (1f - gather))).roundToInt()
            val py = (cy + radius * (v + star.y * (1f - gather))).roundToInt()
            val ray = if (i % 12 == 0) 0.55f else 0f
            val light = 0.58f + 0.28f * sin(time * 0.063f + i * 1.8f)
            drawStar(px, py, 1, tint, glow * light, ray, fill = fill)
        }
        val dx = (cx + (x - 0.5f) * radius * 0.27f).roundToInt()
        val dy = (cy + (y - 0.5f) * radius * 0.19f).roundToInt()
        val r = (radius * 0.17f).roundToInt()
        for (row in -r..r) {
            val span = r - abs(row)
            val alpha = if (span > r * 0.45f) 0.48f else 0.28f
            fill(dx - span, dy + row, dx + span + 1, dy + row + 1, tinted(tint, glow * alpha))
        }
        drawStar(dx, dy, 1, 0xFFFFFF, glow, 0.92f, fill = fill)
    }

    companion object {
        private val cluster = listOf(-12 to 4, -7 to -3, -2 to 1, 5 to -7, 9 to -1, 6 to 4)
        private val eye = buildList {
            for (i in 0 until 96) {
                val t = i / 48f
                val u = if (i < 48) t * 2 - 1 else 3 - 2 * t
                val v = 0.44f * sin(PI.toFloat() * t)
                add(u to v)
            }
            for ((x, y) in listOf(0f to -0.79f, -0.75f to 0.58f, 0.75f to 0.58f)) {
                add(x to y)
                add(x to y - 0.09f)
                add(x - 0.09f to y)
                add(x to y + 0.09f)
                add(x + 0.09f to y)
            }
        }
    }
}
