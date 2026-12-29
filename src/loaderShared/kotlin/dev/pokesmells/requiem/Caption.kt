package dev.pokesmells.requiem

import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component
import net.minecraft.util.FormattedCharSequence

internal class Caption(font: Font, text: Component, width: Int, height: Int, buttonTop: Int? = null) {
    val top: Int
    val lines: List<FormattedCharSequence>

    init {
        val lineHeight = font.lineHeight
        val wrapped = font.split(text, width.coerceAtLeast(1))
        val layout = if (buttonTop == null) {
            // Reserve the continue prompt below the dialogue.
            CaptionLayout.fit(wrapped.size, lineHeight, (height - wrapped.size * lineHeight) / 2,
                4, height - lineHeight - 16)
        } else {
            // Leave room for the Limbo title and the first visible control.
            CaptionLayout.fit(wrapped.size, lineHeight, height / 2 + 4 - (wrapped.size - 1).coerceAtLeast(0) * lineHeight / 2,
                22, buttonTop - 8)
        }
        top = layout.top
        lines = when {
            layout.lineCount == 0 -> emptyList()
            layout.lineCount == wrapped.size -> wrapped
            else -> wrapped.take(layout.lineCount - 1) + Component.literal("…").visualOrderText
        }
    }
}
