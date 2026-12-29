package dev.pokesmells.requiem

import net.minecraft.network.chat.Component
import java.util.UUID

internal data class Line(val text: Component, val spoken: Boolean = false)

internal fun RequiemConfig.conversation(view: DeathView): List<Line> {
    if (!varyDecisionDialogue || betweenVoice == Voice.SILENT ||
        Math.floorMod(view.transaction.hashCode() ushr 8, 100) >= replyChance.coerceIn(0, 100)
    ) return decisionDialogue(view.transaction).map { Line(it) }

    val context = when {
        view.lives == 0 -> Encounter.FINAL
        view.lives == 1 && lifeHints -> Encounter.LAST
        view.encounter == Encounter.LAST -> Encounter.FAMILIAR
        else -> view.encounter
    }
    val slot = Math.floorMod(view.variation, 12)
    val tone = when (betweenVoice) {
        Voice.GENTLE -> 0
        Voice.WRY -> 1
        Voice.MYSTERIOUS -> 2
        else -> slot / 4
    }
    val root = "$MOD_ID.dialogue.${context.name.lowercase()}"
    val question = if (disorientedText != "Where… am I?") Component.literal(disorientedText)
        else Component.translatable("$root.thought.${slot % 4}")
    val answer = Component.translatable("$root.reply.${tone * 4 + slot % 4}")
    return buildList {
        add(Line(Component.literal("…")))
        add(Line(question))
        add(Line(answer, spoken = true))
        if (deathReflections) {
            val echo = "$MOD_ID.echo.${view.echo.name.lowercase()}"
            val pair = slot % 4
            add(Line(Component.translatable("$echo.thought.$pair")))
            add(Line(Component.translatable("$echo.reply.$pair"), spoken = true))
        }
    }
}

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
