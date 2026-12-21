package dev.pokesmells.requiem

internal object MemoryFilter {
    private var horizontal = FloatArray(0)
    private var vertical = FloatArray(0)

    fun horizontalFade(width: Int): FloatArray {
        if (horizontal.size != width) horizontal = feather(width)
        return horizontal
    }

    fun verticalFade(height: Int): FloatArray {
        if (vertical.size != height) vertical = feather(height)
        return vertical
    }

    fun blurSample(before: Int, center: Int, after: Int): Int {
        // The unused bytes leave room for each weighted channel sum to carry.
        val redBlueMask = 0x00ff00ff
        val redBlue = (before and redBlueMask) + 2 * (center and redBlueMask) + (after and redBlueMask)
        val green = (before and 0x0000ff00) + 2 * (center and 0x0000ff00) + (after and 0x0000ff00)
        return ((redBlue ushr 2) and redBlueMask) or ((green ushr 2) and 0x0000ff00)
    }

    private fun feather(size: Int) = FloatArray(size) { index ->
        smoothStep(minOf(index, size - 1 - index) / (size * 0.18f))
    }
}
