package dev.pokesmells.requiem

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/** Pixel spans traced from the mod icon. Lids, gaze and each shard move independently. */
internal object BetweenEye {
    private val outer = intArrayOf(30, 29, 28, 27, 26, 24, 23, 22, 21, 20, 18, 16, 14, 11, 9)
    private val inner = intArrayOf(23, 22, 20, 19, 17, 16, 14, 11, 8, 0, 0, 0, 0, 0, 0)
    private val top = arrayOf(
        "       ++", "      +++++", "     +++++++", "    ++++++++++", "   ++++++++++++",
        "  +++++++++++--", " +++++++++----", "++++++++-----", "  -----------",
        "   ---------", "    -------", "     ------", "      ----", "       --",
    )
    private val left = arrayOf(
        "   ++++", "   ++++++++", "  +++++++++++", "  ++++++++++-", " ++++++++----",
        " +++++-------", "------------", "  ----------", "    -------", "      -----", "        --",
    )
    private val right = arrayOf(
        "       --", "      --+++", "     --+++++-", "    --+++++++--", "   --+++++++++--",
        "  --+++++++++++--", " --+++++++++++--", "-+++++++++------", "  -------------",
        "    ----------", "    ---------", "    --------", "     -------", "       ---",
    )

    fun draw(
        cx: Float, cy: Float, radius: Float, x: Float, y: Float, time: Float, phrase: Float,
        presence: Float, opacity: Float, tint: Int, blink: Boolean,
        fill: (Int, Int, Int, Int, Int) -> Unit,
    ) {
        val unit = radius / 30f
        val mid = cy + 1.2f * sin(time * 0.031f)
        val pulse = smoothStep(phrase / 9f) * (1f - smoothStep((phrase - 10f) / 30f))
        val fold = if (blink) smoothStep(1f - abs(time % 167f - 136f) / 5f) else 0f
        val opening = smoothStep(presence * 1.3f) * (1f - 0.93f * fold)
        val glow = opacity * presence
        val pale = mixRgb(0xC5D9FF, tint, 0.34f)
        val shade = mixRgb(0x7189C8, tint, 0.24f)
        val center = (cx + (x - 0.5f) * 9f * unit).roundToInt()
        val focus = (mid + (y - 0.5f) * 3f * unit * opening).roundToInt()

        // Two shaded rims leave a transparent gap around the moving diamond.
        for (i in outer.indices) {
            val y1 = (mid + i * unit * opening).roundToInt()
            val y2 = (mid + (i + 1) * unit * opening).roundToInt()
            if (y2 <= y1) continue
            val upper = (mid * 2).roundToInt() - y2
            val edge = (outer[i] * unit).roundToInt()
            val gap = (inner[i] * unit).roundToInt()
            for (side in -1..1 step 2) {
                val l = cx.roundToInt() + if (side < 0) -edge else gap
                val r = cx.roundToInt() + if (side < 0) -gap else edge
                fill(l, upper, r, upper + y2 - y1, tinted(pale, glow * (0.76f + 0.15f * pulse)))
                fill(l, y1, r, y2, tinted(shade, glow * 0.88f))
            }
        }
        val iris = (unit * (8.5f + 1.2f * pulse)).roundToInt().coerceAtLeast(1)
        for (row in -iris..iris) {
            val span = iris - abs(row)
            val py = focus + (row * opening).roundToInt()
            if (py == focus + ((row + 1) * opening).roundToInt()) continue
            fill(center - span, py, center + span + 1, py + 1, tinted(0xAFBFFF, glow * 0.9f))
            val core = span - iris / 2
            if (core >= 0) fill(center - core, py, center + core + 1, py + 1, tinted(0xF6FBFF, glow))
        }
        if (opening > 0.5f) drawStar(center, focus, 1, 0xFFFFFF, glow, pulse * 0.8f, fill = fill)

        val orbit = 1f + (1f - presence) * 0.52f
        val drift = sin(time * 0.049f) * unit * 1.5f
        fun shard(rows: Array<String>, dx: Float, dy: Float, highlight: Int, shadow: Int) {
            val sx = cx + dx * unit * orbit
            val sy = mid + dy * unit * orbit + if (dx > 0) drift else -drift
            for ((index, line) in rows.withIndex()) {
                val a = (sy + index * unit).roundToInt()
                val b = (sy + (index + 1) * unit).roundToInt()
                var start = 0
                while (start < line.length) {
                    val pixel = line[start]
                    var end = start + 1
                    while (end < line.length && line[end] == pixel) end++
                    if (pixel != ' ' && b > a) {
                        fill((sx + start * unit).roundToInt(), a, (sx + end * unit).roundToInt(), b,
                            tinted(if (pixel == '+') highlight else shadow, glow * 0.87f))
                    }
                    start = end
                }
            }
        }
        shard(top, -6f, -40f, 0xBFDDFF, 0x6D84BE)
        shard(left, -40f, 24f, 0xA2BDE6, 0x5D709E)
        shard(right, 23f, 22f, tint, 0x77659B)

        // Keep a few stars visible as they settle into the eyelids, then drift apart.
        for (i in 0 until 36) {
            val star = StarField.stars[800 + i]
            val u = (i % 18) / 8.5f - 1f
            val v = (1f - u * u) * if (i < 18) -0.44f else 0.44f
            val scatter = 1f - smoothStep(presence * 1.25f - star.phase * 0.25f)
            val px = (cx + radius * (u + star.x * scatter)).roundToInt()
            val py = (mid + radius * (v * opening + star.y * scatter)).roundToInt()
            val alpha = glow * (0.42f + 0.26f * sin(time * 0.067f + i))
            drawStar(px, py, 1, 0xE8F1FF, alpha, if (i % 9 == 0) 0.46f else 0f, fill = fill)
        }
    }
}
