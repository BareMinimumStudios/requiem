package dev.pokesmells.requiem

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VisitMemoryTest {
    private val id = UUID(0, 77)
    private fun VisitMemory.visit(ticks: Int, lives: Int? = null) = arrive(id, lives, ticks, 2400, 72000)

    @Test
    fun contextUsesPlayTimeAndLifeBoundaries() {
        val first = VisitMemory().visit(1000)
        assertEquals(Encounter.FIRST, first.encounter)
        assertEquals(Encounter.SOON, first.visit(2399).encounter)
        assertEquals(Encounter.FAMILIAR, first.visit(2400).encounter)
        assertEquals(Encounter.LAST, first.visit(1, 1).encounter)
        assertEquals(Encounter.FINAL, first.visit(100000, 0).encounter)
        val best = first.visit(80000)
        assertEquals(Encounter.RECORD, best.encounter)
        assertEquals(Encounter.LONG, best.visit(72000).encounter)
        assertEquals(80000, best.visit(72000).longest)
    }

    @Test
    fun aFixedVoiceCannotRepeatEitherOfThePreviousTwoPairs() {
        var memory = VisitMemory()
        for (i in 0..511) {
            val next = memory.arrive(UUID(0, i.toLong()), null, 2500, 2400, 72000)
            assertTrue(next.variation in 0..11)
            if (memory.visits > 0) assertNotEquals(memory.variation % 4, next.variation % 4)
            assertNotEquals(memory.previous % 4, next.variation % 4)
            memory = next
        }
    }

    @Test
    fun releasesKeepHistoryAndDistinguishVoluntaryFinalDeath() {
        val rules = MortalityRules(voluntaryFinalDeath = true)
        val pending = rules.begin(id, "Alex", DeathCause.MOB, PlayerRecord()).rememberDeath(800, 2400, 72000)
        val final = pending.decide(pending.pending!!.id, Decision.FINAL)
        assertTrue(final.memory.refused)
        assertEquals(Encounter.REFUSED, final.release(3).memory.visit(100).encounter)
        assertEquals(Encounter.LIMBO, final.copy(finalPolicy = FinalPolicy.LIMBO).release(3).memory.visit(100).encounter)
        val vanilla = rules.copy(respawnMode = RespawnMode.VANILLA)
        val skipped = vanilla.begin(id, "Alex", DeathCause.MOB, PlayerRecord())
        assertEquals(skipped, skipped.rememberDeath(200, 2400, 72000))
    }
}
