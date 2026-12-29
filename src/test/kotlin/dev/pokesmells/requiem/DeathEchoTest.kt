package dev.pokesmells.requiem

import kotlin.test.Test
import kotlin.test.assertEquals

class DeathEchoTest {
    @Test
    fun theLastSensationCanDifferFromTheCreditedAttacker() {
        val scenarios = mapOf(
            "drown" to DeathEcho.WATER, "fall" to DeathEcho.FALL, "lava" to DeathEcho.LAVA,
            "inFire" to DeathEcho.FIRE, "outOfWorld" to DeathEcho.VOID, "starve" to DeathEcho.HUNGER,
            "inWall" to DeathEcho.CRUSH, "explosion.player" to DeathEcho.BLAST,
            "arrow" to DeathEcho.ARROW, "freeze" to DeathEcho.FROST, "wither" to DeathEcho.MAGIC,
            "lightningBolt" to DeathEcho.STORM,
        )
        for (cause in DeathCause.entries) {
            for ((key, echo) in scenarios) assertEquals(echo, DeathEcho.of(key, cause))
        }
    }

    @Test
    fun unknownModdedDamageFallsBackToTheRecordedCause() {
        assertEquals(DeathEcho.FAINT, DeathEcho.of("unknown", DeathCause.ENVIRONMENT))
        assertEquals(DeathEcho.HUNT, DeathEcho.of("unknown", DeathCause.MOB))
        assertEquals(DeathEcho.DUEL, DeathEcho.of("unknown", DeathCause.PLAYER))
    }
}
