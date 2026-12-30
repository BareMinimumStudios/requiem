package dev.pokesmells.requiem

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class MortalityTest {
    private val player = UUID.randomUUID()

    @Test
    fun soloWakeRestoresAtMostOneSpentLifeAndCannotBeRepeated() {
        val exhausted = PlayerRecord(0, finalPolicy = FinalPolicy.LIMBO, introSeen = true)
        val awake = exhausted.leaveSoloLimbo(false)
        assertEquals(PlayerRecord(1, introSeen = true), awake)
        assertEquals(awake, awake.leaveSoloLimbo(false))
        assertEquals(3, exhausted.copy(remainingLives = 3).leaveSoloLimbo(false).remainingLives)
        assertNull(exhausted.copy(remainingLives = null).leaveSoloLimbo(false).remainingLives)
        assertEquals(FinalPolicy.SPECTATOR, exhausted.leaveSoloLimbo(true).finalPolicy)
        for (policy in listOf(FinalPolicy.SPECTATOR, FinalPolicy.BAN)) {
            val locked = exhausted.copy(finalPolicy = policy)
            assertEquals(locked, locked.leaveSoloLimbo(false))
        }
    }

    @Test
    fun unlimitedAndDisabled() {
        val empty = PlayerRecord()
        val unlimited = assertNotNull(MortalityRules().begin(player, "Alex", DeathCause.MOB, empty).pending)
        assertTrue(unlimited.canReturn)
        assertFalse(unlimited.canFinalize)
        assertNull(unlimited.lives)
        assertEquals(empty, MortalityRules(mode = MortalityMode.DISABLED).begin(player, "Alex", DeathCause.MOB, empty))
    }

    @Test
    fun screenFilterUsesEveryCombinationOfCausesEvenWithUnlimitedLives() {
        val previous = PlayerRecord(remainingLives = 2, memory = VisitMemory(visits = 3))
        for (mask in 0 until (1 shl DeathCause.entries.size)) {
            val enabled = DeathCause.entries.filter { mask and (1 shl it.ordinal) != 0 }.toSet()
            for (mode in MortalityMode.entries) {
                val rules = MortalityRules(mode = mode, chargedCauses = enabled, onlyShowForEnabledCauses = true)
                for (cause in DeathCause.entries) {
                    val result = rules.begin(player, "Alex", cause, previous)
                    if (mode == MortalityMode.DISABLED || cause !in enabled) {
                        assertSame(previous, result)
                        continue
                    }
                    val death = assertNotNull(result.pending)
                    assertEquals(cause, death.cause)
                    assertEquals(if (mode == MortalityMode.LIMITED) 1 else 2, result.remainingLives)
                    when (mode) {
                        MortalityMode.UNLIMITED -> assertNull(death.lives)
                        MortalityMode.LIMITED -> assertEquals(1, death.lives)
                        MortalityMode.HARDCORE -> assertFalse(death.canReturn)
                        MortalityMode.DISABLED -> error("Disabled deaths must be skipped")
                    }
                }
            }
        }
    }

    @Test
    fun skippedDeathPreservesUninitializedLivesAndDoesNotCancelDeferredChoices() {
        val rules = MortalityRules(
            mode = MortalityMode.DISABLED,
            chargedCauses = setOf(DeathCause.PLAYER),
            onlyShowForEnabledCauses = true,
            overrides = mapOf("alex" to PlayerOverride(MortalityMode.LIMITED, 2)),
        )
        val fresh = PlayerRecord()
        assertSame(fresh, rules.begin(player, "Alex", DeathCause.MOB, fresh))
        val hit = rules.begin(player, "Alex", DeathCause.PLAYER, fresh, echo = DeathEcho.FALL)
        val pending = assertNotNull(hit.pending)
        assertEquals(1, pending.lives)
        assertEquals(DeathEcho.FALL, pending.echo)
        val deferred = hit.decide(pending.id, Decision.DEFER)
        val changed = rules.copy(chargedCauses = emptySet())
        assertSame(deferred, changed.begin(player, "Alex", DeathCause.PLAYER, deferred))
        assertEquals(1, deferred.decide(pending.id, Decision.RETURN).remainingLives)
    }

    @Test
    fun uuidOverrideAndCauseFilter() {
        val rules = MortalityRules(
            chargedCauses = setOf(DeathCause.PLAYER),
            overrides = mapOf(
                "alex" to PlayerOverride(MortalityMode.HARDCORE, 1),
                player.toString() to PlayerOverride(MortalityMode.LIMITED, 2),
            ),
        )
        val excluded = rules.begin(player, "Alex", DeathCause.ENVIRONMENT, PlayerRecord())
        val death = assertNotNull(excluded.pending)
        assertEquals(2, death.lives)
        assertEquals(excluded, excluded.decide(death.id, Decision.DEFER))
        val returned = excluded.decide(death.id, Decision.RETURN)
        val charged = rules.begin(player, "Alex", DeathCause.PLAYER, returned)
        assertEquals(1, charged.remainingLives)
        assertEquals(charged, rules.begin(player, "Alex", DeathCause.PLAYER, charged))
        assertEquals(charged, charged.decide(UUID.randomUUID(), Decision.RETURN))
    }

    @Test
    fun deferredDecisionKeepsTheOriginalRulesAndGameMode() {
        val rules = MortalityRules(mode = MortalityMode.LIMITED, defaultLives = 3)
        val record = rules.begin(
            player, "Alex", DeathCause.MOB, PlayerRecord(), previousGameMode = "adventure",
        )
        val death = assertNotNull(record.pending)
        val deferred = record.decide(death.id, Decision.DEFER)
        val changedRules = rules.copy(mode = MortalityMode.HARDCORE, finalPolicy = FinalPolicy.BAN)
        val reopened = changedRules.begin(player, "Alex", DeathCause.PLAYER, deferred)
        assertEquals(death, reopened.pending)
        assertEquals("adventure", reopened.pending?.previousGameMode)
        assertEquals(2, reopened.decide(death.id, Decision.RETURN).remainingLives)
    }

    @Test
    fun hardcoreRequiresFinalDecision() {
        val rules = MortalityRules(mode = MortalityMode.HARDCORE, finalPolicy = FinalPolicy.LIMBO)
        val deceased = rules.begin(player, "Alex", DeathCause.MOB, PlayerRecord())
        val pending = assertNotNull(deceased.pending)
        assertEquals(deceased, deceased.decide(pending.id, Decision.RETURN))
        val final = deceased.decide(pending.id, Decision.FINAL)
        assertEquals(FinalPolicy.LIMBO, final.finalPolicy)
        assertNull(final.pending)
        assertEquals(final, final.decide(pending.id, Decision.FINAL))
    }
}
