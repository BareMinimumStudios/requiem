package dev.pokesmells.requiem

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class MemoryFilterTest {
    @Test
    fun featherTracksEachDimensionAndReusesWeights() {
        val wide = MemoryFilter.horizontalFade(128)
        val short = MemoryFilter.verticalFade(72)
        assertSame(wide, MemoryFilter.horizontalFade(128))
        assertSame(short, MemoryFilter.verticalFade(72))
        assertEquals(0f, wide.first())
        assertEquals(0f, wide.last())
        assertEquals(1f, short[36])
        assertEquals(96, MemoryFilter.horizontalFade(96).size)
        assertSame(short, MemoryFilter.verticalFade(72))
    }

    @Test
    fun weightedBlurKeepsChannelsSeparate() {
        assertEquals(0x3f7f3f, MemoryFilter.blurSample(0xff0000, 0x00ff00, 0x0000ff))
        assertEquals(0xffffff, MemoryFilter.blurSample(-1, -1, -1))
    }
}
