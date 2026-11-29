package dev.pokesmells.requiem

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.stream.Stream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RequiemDataTest {
    private val player = UUID.fromString("e3a98571-4305-44de-9fba-3dce37c464b6")
    private val registries = HolderLookup.Provider.create(Stream.empty())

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

    private fun reload(record: PlayerRecord): PlayerRecord {
        val original = RequiemData().apply { update(player, record) }
        val encoded = ByteArrayOutputStream().also { NbtIo.writeCompressed(original.save(CompoundTag(), registries), it) }
        val tag = encoded.toByteArray().inputStream().use { NbtIo.readCompressed(it, NbtAccounter.unlimitedHeap()) }
        return RequiemData.load(tag, registries).record(player)
    }
}
