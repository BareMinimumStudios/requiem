package dev.pokesmells.requiem

import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.nio.file.Path
import org.junit.jupiter.api.io.TempDir
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RequiemDataTest {
    private val player = UUID.fromString("e3a98571-4305-44de-9fba-3dce37c464b6")

    @Test
    fun fallingAfterAHitKeepsBothTheMemoryAndTheCharge() {
        val rules = MortalityRules(mode = MortalityMode.LIMITED, defaultLives = 4,
            chargedCauses = setOf(DeathCause.PLAYER))
        val record = rules.begin(player, "Alex", DeathCause.PLAYER, PlayerRecord(), echo = DeathEcho.FALL)
        val restored = reload(record.decide(record.pending!!.id, Decision.DEFER))
        val pending = assertNotNull(restored.pending)
        assertEquals(3, restored.remainingLives)
        assertEquals(DeathCause.PLAYER, pending.cause)
        assertEquals(DeathEcho.FALL, pending.echo)
    }

    @Test
    fun restoredVisitRetainsThePairAndPreviousHistory() {
        val rules = MortalityRules(voluntaryFinalDeath = true, finalPolicy = FinalPolicy.LIMBO)
        val first = rules.begin(player, "Alex", DeathCause.MOB, PlayerRecord()).rememberDeath(5000, 2400, 72000)
        val awake = first.decide(first.pending!!.id, Decision.FINAL).leaveSoloLimbo(false)
        assertEquals(awake, reload(awake))
        val second = rules.begin(player, "Alex", DeathCause.MOB, reload(awake)).rememberDeath(600, 2400, 72000)
        val restored = reload(second.decide(second.pending!!.id, Decision.DEFER))
        assertEquals(second, restored)
        assertEquals(Encounter.LIMBO, restored.memory.encounter)
        assertEquals(2, restored.memory.visits)
        assertEquals(5000, restored.memory.longest)
        assertEquals(600, restored.memory.lifetime)
        assertEquals(first.memory.variation, restored.memory.previous)
        assertEquals(second, rules.begin(player, "Alex", DeathCause.MOB, restored))
    }

    @Test
    fun deferredDeathRetainsItsDecisionAndLifeBalanceAfterReload() {
        val rules = MortalityRules(
            mode = MortalityMode.LIMITED,
            defaultLives = 3,
            respawnMode = RespawnMode.AUTOMATIC,
            automaticDelaySeconds = 23,
        )
        val record = rules.begin(player, "Alex", DeathCause.MOB, PlayerRecord(), previousGameMode = "adventure")
        val death = assertNotNull(record.pending)
        val restored = reload(record.decide(death.id, Decision.DEFER))

        assertEquals(record, restored)
        assertEquals(restored, restored.decide(UUID.randomUUID(), Decision.RETURN))
        val returned = restored.decide(death.id, Decision.RETURN)
        assertNull(returned.pending)
        assertEquals(2, returned.remainingLives)
        assertEquals(returned, reload(returned))
    }

    @Test
    fun finalLimboSurvivesReloadWithNoPendingDecision() {
        val rules = MortalityRules(mode = MortalityMode.HARDCORE, finalPolicy = FinalPolicy.LIMBO)
        val record = rules.begin(player, "Alex", DeathCause.ENVIRONMENT, PlayerRecord(introSeen = true))
        val death = assertNotNull(record.pending)
        val final = record.decide(death.id, Decision.FINAL)
        val restored = reload(final)

        assertEquals(final, restored)
        assertEquals(FinalPolicy.LIMBO, restored.finalPolicy)
        assertNull(restored.pending)
        assertEquals(restored, restored.decide(death.id, Decision.RETURN))
    }

    @Test
    fun readsLegacyFileWithoutLosingThePendingDecision(@TempDir folder: Path) {
        val id = UUID.fromString("da7fc6a3-653a-4eec-88bb-5f4038a4d4da")
        val pending = CompoundTag().apply {
            putIntArray("id", UUIDUtil.uuidToIntArray(id))
            putString("cause", "MOB")
            putInt("lives", 2)
            putBoolean("voluntary", true)
            putBoolean("defer", true)
            putString("policy", "LIMBO")
            putString("respawn", "AUTOMATIC")
            putInt("delay", 23)
            putString("gameMode", "adventure")
        }
        val entry = CompoundTag().apply {
            putInt("lives", 2)
            putBoolean("introSeen", true)
            put("pending", pending)
        }
        val legacy = CompoundTag().apply {
            put("data", CompoundTag().apply {
                put("players", CompoundTag().apply { put(player.toString(), entry) })
            })
        }
        val path = folder.resolve("requiem_cinematics.dat")
        NbtIo.writeCompressed(legacy, path)

        val record = RequiemData.loadLegacy(path).record(player)
        val restored = assertNotNull(record.pending)
        assertEquals(id, restored.id)
        assertEquals(true, restored.deferredDecision)
        assertEquals(DeathCause.MOB, restored.cause)
        assertEquals(DeathEcho.HUNT, restored.echo)
        assertEquals("adventure", restored.previousGameMode)
        assertEquals(23, restored.automaticDelaySeconds)
        assertEquals(2, record.remainingLives)
        assertEquals(record, reload(record))
    }

    private fun reload(record: PlayerRecord): PlayerRecord {
        val original = RequiemData().apply { update(player, record) }
        val encoded = ByteArrayOutputStream().also { NbtIo.writeCompressed(original.save(), it) }
        val tag = encoded.toByteArray().inputStream().use { NbtIo.readCompressed(it, NbtAccounter.unlimitedHeap()) }
        return RequiemData.load(tag).record(player)
    }
}
