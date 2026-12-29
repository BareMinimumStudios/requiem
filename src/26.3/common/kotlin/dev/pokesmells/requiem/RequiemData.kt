package dev.pokesmells.requiem

import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.NbtIo
import net.minecraft.resources.Identifier
import net.minecraft.util.datafix.DataFixTypes
import net.minecraft.server.MinecraftServer
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedDataType
import net.minecraft.world.level.storage.LevelResource
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import java.util.function.Supplier

class RequiemData : SavedData() {
    private val records = mutableMapOf<UUID, PlayerRecord>()

    fun record(player: UUID): PlayerRecord = records[player] ?: PlayerRecord()

    fun update(player: UUID, record: PlayerRecord) {
        if (record == record(player)) return
        records[player] = record
        setDirty()
    }

    internal fun save(): CompoundTag {
        val tag = CompoundTag()
        val players = CompoundTag()
        for ((uuid, record) in records) {
            val entry = CompoundTag()
            record.remainingLives?.let { entry.putInt("lives", it) }
            record.finalPolicy?.let { entry.putString("final", it.name) }
            entry.putBoolean("introSeen", record.introSeen)
            with(record.memory) {
                if (visits > 0) {
                    entry.putInt("visits", visits)
                    entry.putInt("longest", longest)
                    entry.putInt("lifetime", lifetime)
                    entry.putBoolean("refused", refused)
                    entry.putBoolean("escaped", escaped)
                    entry.putString("encounter", encounter.name)
                    entry.putInt("variation", variation)
                    entry.putInt("previous", previous)
                }
            }
            record.pending?.let { pending ->
                val death = CompoundTag()
                death.store("id", UUIDUtil.CODEC, pending.id)
                death.putString("cause", pending.cause.name)
                death.putString("echo", pending.echo.name)
                pending.lives?.let { death.putInt("lives", it) }
                death.putBoolean("voluntary", pending.voluntaryFinalDeath)
                death.putBoolean("defer", pending.deferredDecision)
                death.putString("policy", pending.policy.name)
                death.putString("respawn", pending.respawnMode.name)
                death.putInt("delay", pending.automaticDelaySeconds)
                pending.previousGameMode?.let { death.putString("gameMode", it) }
                entry.put("pending", death)
            }
            players.put(uuid.toString(), entry)
        }
        tag.put("players", players)
        return tag
    }

    companion object {
        private val type = SavedDataType(
            Identifier.fromNamespaceAndPath("requiem_cinematics", "mortality"),
            ::RequiemData,
            CompoundTag.CODEC.xmap(::load, RequiemData::save),
            DataFixTypes.SAVED_DATA_COMMAND_STORAGE,
        )

        fun get(server: MinecraftServer): RequiemData {
            val storage = server.overworld().dataStorage
            storage.get(type)?.let { return it }
            val legacyPath = server.getWorldPath(LevelResource.DATA).resolve("requiem_cinematics.dat")
            if (Files.notExists(legacyPath)) return storage.computeIfAbsent(type)
            return loadLegacy(legacyPath).also {
                storage.set(type, it)
                it.setDirty()
                storage.saveAndJoin()
            }
        }

        internal fun loadLegacy(path: Path): RequiemData {
            val legacy = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap())
                .getCompound("data").orElseThrow { IllegalStateException("Missing Requiem data in $path") }
            return load(legacy)
        }

        internal fun load(tag: CompoundTag): RequiemData {
            val result = RequiemData()
            val players = tag.getCompoundOrEmpty("players")
            for (key in players.keySet()) {
                val uuid = UUID.fromString(key)
                val entry = players.getCompoundOrEmpty(key)
                val pending = entry.getCompound("pending").orElse(null)?.let { death ->
                    val cause = DeathCause.valueOf(death.getString("cause").orElseThrow())
                    val echo = death.getStringOr("echo", "")
                    PendingDeath(
                        death.read("id", UUIDUtil.CODEC).orElseThrow(), cause,
                        death.lives(), death.getBooleanOr("voluntary", false), death.getBooleanOr("defer", false),
                        FinalPolicy.valueOf(death.getString("policy").orElseThrow()), RespawnMode.valueOf(death.getString("respawn").orElseThrow()),
                        death.getIntOr("delay", 0),
                        death.getString("gameMode").orElse(null),
                        DeathEcho.entries.find { it.name == echo } ?: DeathEcho.of("", cause),
                    )
                }
                result.records[uuid] = PlayerRecord(
                    entry.lives(), pending, entry.getString("final").map(FinalPolicy::valueOf).orElse(null),
                    entry.getBooleanOr("introSeen", false),
                    VisitMemory(
                        entry.getIntOr("visits", 0), entry.getIntOr("longest", 0), entry.getIntOr("lifetime", 0),
                        entry.getBooleanOr("refused", false), entry.getBooleanOr("escaped", false),
                        Encounter.entries.find { it.name == entry.getStringOr("encounter", "") } ?: Encounter.FIRST,
                        entry.getIntOr("variation", 0), entry.getIntOr("previous", -1),
                    ),
                )
            }
            return result
        }

        private fun CompoundTag.lives(): Int? = getInt("lives").orElse(null)
    }
}
