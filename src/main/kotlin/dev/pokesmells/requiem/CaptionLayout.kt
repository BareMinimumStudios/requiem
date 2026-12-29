package dev.pokesmells.requiem

/** Keep the text near its preferred position, moving it up before dropping lines. */
internal data class CaptionLayout(val top: Int, val lineCount: Int) {
    companion object {
        fun fit(lines: Int, lineHeight: Int, preferredTop: Int, minY: Int, endY: Int): CaptionLayout {
            val count = minOf(lines, (endY - minY).coerceAtLeast(0) / lineHeight)
            val top = minOf(preferredTop, endY - count * lineHeight).coerceAtLeast(minY)
            return CaptionLayout(top, count)
        }
    }
}
