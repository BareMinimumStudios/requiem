package dev.pokesmells.requiem

import net.minecraft.network.chat.Component
import java.util.UUID

internal fun RequiemConfig.decisionDialogue(transaction: UUID): List<Component> {
    val pause = Component.literal("…")
    val opening = Component.literal(disorientedText)
    if (!varyDecisionDialogue) return listOf(pause, pause, opening)

    val thought = when (Math.floorMod(transaction.hashCode(), 3)) {
        0 -> thought(thoughtPlaceText, "thought_place")
        1 -> thought(thoughtAliveText, "thought_alive")
        else -> thought(thoughtHereText, "thought_here")
    }
    return listOf(pause, opening, thought)
}

private fun thought(text: String, key: String): Component =
    if (text.isBlank()) Component.translatable("requiem_cinematics.$key") else Component.literal(text)
