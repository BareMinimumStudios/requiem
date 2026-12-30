package dev.pokesmells.requiem

import net.minecraft.network.FriendlyByteBuf
import java.util.UUID

enum class DeathPresentation { DECISION, TRANSITION, CLOSE, LIMBO, LIMBO_EXIT }

data class DeathView(
    val transaction: UUID,
    val lives: Int,
    val cause: DeathCause,
    val canFinalize: Boolean,
    val canDefer: Boolean,
    val presentation: DeathPresentation = DeathPresentation.DECISION,
    val encounter: Encounter = Encounter.FIRST,
    val variation: Int = 0,
    val echo: DeathEcho = DeathEcho.of("", cause),
) {
    fun write(buf: FriendlyByteBuf) {
        buf.writeUUID(transaction)
        buf.writeVarInt(lives)
        buf.writeEnum(cause)
        buf.writeBoolean(canFinalize)
        buf.writeBoolean(canDefer)
        buf.writeEnum(presentation)
        buf.writeEnum(encounter)
        buf.writeVarInt(variation)
        buf.writeEnum(echo)
    }

    companion object {
        fun read(buf: FriendlyByteBuf) = DeathView(
            buf.readUUID(), buf.readVarInt(), buf.readEnum(DeathCause::class.java),
            buf.readBoolean(), buf.readBoolean(), buf.readEnum(DeathPresentation::class.java),
            buf.readEnum(Encounter::class.java), buf.readVarInt(), buf.readEnum(DeathEcho::class.java),
        )
    }
}

data class DeathChoice(val transaction: UUID, val decision: Decision) {
    fun write(buf: FriendlyByteBuf) {
        buf.writeUUID(transaction)
        buf.writeEnum(decision)
    }

    companion object {
        fun read(buf: FriendlyByteBuf) = DeathChoice(buf.readUUID(), buf.readEnum(Decision::class.java))
    }
}
