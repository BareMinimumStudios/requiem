package dev.pokesmells.requiem

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PresentationTest {
    @Test
    fun captionMovesAboveTheButtonsBeforeTruncation() {
        assertEquals(CaptionLayout(124, 1), CaptionLayout.fit(1, 9, 124, 22, 174))
        assertEquals(CaptionLayout(84, 10), CaptionLayout.fit(10, 9, 124, 22, 174))
        assertEquals(CaptionLayout(30, 16), CaptionLayout.fit(100, 9, 124, 22, 174))
        assertEquals(0, CaptionLayout.fit(3, 9, 12, 22, 20).lineCount)
    }

    @Test
    fun starGlowLeavesCornersClearAndFadesWithTheScene() {
        for (size in 1..2) {
            for (step in 0..10) {
                var draws = 0
                drawStar(0, 0, size, 0xffffff, 0.5f, step / 10f) { x, y, right, bottom, color ->
                    assertTrue(x >= 0 && right <= size || y >= 0 && bottom <= size)
                    assertTrue(color ushr 24 <= 127)
                    draws++
                }
                assertTrue(draws > 0)
            }
        }
    }
}
