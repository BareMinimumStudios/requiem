package dev.pokesmells.requiem

import java.util.Locale
import java.util.UUID

enum class MortalityMode { UNLIMITED, LIMITED, HARDCORE, DISABLED }
enum class DeathCause { PLAYER, MOB, ENVIRONMENT }
enum class FinalPolicy { BAN, SPECTATOR, LIMBO }
enum class RespawnMode { MANUAL, AUTOMATIC, INSTANT, VANILLA }
enum class Decision { RETURN, FINAL, DEFER }

data class PlayerOverride(val mode: MortalityMode, val lives: Int)

data class MortalityRules(
    val mode: MortalityMode = MortalityMode.UNLIMITED,
    val defaultLives: Int = 3,
    val chargedCauses: Set<DeathCause> = DeathCause.entries.toSet(),
    val voluntaryFinalDeath: Boolean = false,
    val deferredDecision: Boolean = true,
    val finalPolicy: FinalPolicy = FinalPolicy.SPECTATOR,
    val respawnMode: RespawnMode = RespawnMode.MANUAL,
    val automaticDelaySeconds: Int = 5,
    val overrides: Map<String, PlayerOverride> = emptyMap(),
    val onlyShowForEnabledCauses: Boolean = false,
) {
    fun begin(
        player: UUID,
        name: String,
        cause: DeathCause,
        previous: PlayerRecord,
        transaction: UUID = UUID.randomUUID(),
        previousGameMode: String? = null,
        echo: DeathEcho = DeathEcho.of("", cause),
    ): PlayerRecord {
        if (previous.pending != null || previous.finalPolicy != null) return previous
        val enabledCause = cause in chargedCauses
        if (onlyShowForEnabledCauses && !enabledCause) return previous
        val override = overrides[player.toString()] ?: overrides[name.lowercase(Locale.ROOT)]
        val effectiveMode = override?.mode ?: mode
        if (effectiveMode == MortalityMode.DISABLED) return previous

        val remaining = when (effectiveMode) {
            MortalityMode.LIMITED -> previous.remainingLives ?: (override?.lives ?: defaultLives).coerceAtLeast(1)
            MortalityMode.HARDCORE -> 1
            else -> null
        }?.let { if (enabledCause) (it - 1).coerceAtLeast(0) else it }
        return previous.copy(
            remainingLives = if (effectiveMode == MortalityMode.LIMITED) remaining else previous.remainingLives,
            pending = PendingDeath(
                transaction, cause, remaining, voluntaryFinalDeath, deferredDecision, finalPolicy,
                respawnMode, automaticDelaySeconds.coerceIn(0, 600), previousGameMode, echo,
            ),
        )
    }
}

data class PendingDeath(
    val id: UUID,
    val cause: DeathCause,
    val lives: Int?,
    val voluntaryFinalDeath: Boolean,
    val deferredDecision: Boolean,
    val policy: FinalPolicy,
    val respawnMode: RespawnMode,
    val automaticDelaySeconds: Int,
    val previousGameMode: String? = null,
    val echo: DeathEcho = DeathEcho.of("", cause),
) {
    val canReturn get() = lives != 0
    val canFinalize get() = !canReturn || voluntaryFinalDeath
}

data class PlayerRecord(
    val remainingLives: Int? = null,
    val pending: PendingDeath? = null,
    val finalPolicy: FinalPolicy? = null,
    val introSeen: Boolean = false,
    val memory: VisitMemory = VisitMemory(),
) {
    fun leaveSoloLimbo(hardcoreWorld: Boolean): PlayerRecord {
        if (finalPolicy != FinalPolicy.LIMBO || pending != null) return this
        if (hardcoreWorld) return copy(finalPolicy = FinalPolicy.SPECTATOR)
        return copy(finalPolicy = null, remainingLives = remainingLives?.coerceAtLeast(1),
            memory = memory.afterLimbo())
    }

    fun release(lives: Int) = PlayerRecord(lives, introSeen = true,
        memory = if (finalPolicy == FinalPolicy.LIMBO) memory.afterLimbo() else memory)

    private fun VisitMemory.afterLimbo() = if (visits == 0) this else copy(escaped = true)

    fun rememberDeath(ticks: Int, soon: Int, long: Int): PlayerRecord {
        val death = pending ?: return this
        if (death.canReturn && death.respawnMode == RespawnMode.VANILLA) return this
        return copy(memory = memory.arrive(death.id, death.lives, ticks, soon, long))
    }

    fun decide(id: UUID, choice: Decision): PlayerRecord {
        val death = pending ?: return this
        if (id != death.id) return this
        return when (choice) {
            Decision.RETURN -> if (death.canReturn) copy(pending = null) else this
            Decision.FINAL -> if (death.canFinalize) copy(
                pending = null, finalPolicy = death.policy,
                memory = if (death.canReturn && memory.visits > 0) memory.copy(refused = true) else memory,
            ) else this
            Decision.DEFER -> this
        }
    }
}
