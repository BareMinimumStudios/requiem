package dev.pokesmells.requiem

internal fun tinted(rgb: Int, opacity: Float): Int =
    ((opacity.coerceIn(0f, 1f) * 255f).toInt() shl 24) or (rgb and 0xffffff)

internal inline fun drawStar(
    x: Int, y: Int, size: Int, tint: Int, opacity: Float, flare: Float,
    bloom: Float = 1f, fill: (Int, Int, Int, Int, Int) -> Unit,
) {
    // Cross the two axes at the pixel core. Small stars ease into the glow with the flare.
    val glow = tinted(tint, opacity * bloom * 0.12f * if (size > 1) 1f else flare)
    if (glow ushr 24 != 0) {
        fill(x - 2, y, x + size + 2, y + size, glow)
        fill(x, y - 2, x + size, y + size + 2, glow)
    }
    if (flare > 0f) {
        val reach = 2 + (flare * 4f).toInt()
        val ray = tinted(tint, opacity * flare * 0.74f)
        fill(x - reach, y, x + size + reach, y + 1, ray)
        fill(x, y - reach, x + 1, y + size + reach, ray)
    }
    fill(x, y, x + size, y + size, tinted(tint, opacity))
    val glint = smoothStep((flare - 0.4f) / 0.6f)
    if (glint > 0f) fill(x, y, x + 1, y + 1, tinted(0xF6F9FF, opacity * glint))
}
