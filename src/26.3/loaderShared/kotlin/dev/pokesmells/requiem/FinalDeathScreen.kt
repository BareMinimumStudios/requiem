package dev.pokesmells.requiem

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.ConfirmScreen
import net.minecraft.network.chat.Component
import java.util.UUID
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.input.KeyEvent

internal class FinalDeathScreen(
    val transaction: UUID,
    private val between: BetweenScreen,
    private val onChoice: (Boolean, Float) -> Unit,
) : ConfirmScreen(
    {},
    Component.translatable("requiem_cinematics.confirm_title"),
    Component.translatable("requiem_cinematics.confirm_body"),
    Component.translatable("requiem_cinematics.confirm_accept"),
    Component.translatable("requiem_cinematics.confirm_cancel"),
) {
    private val startClock = between.starClock()
    private var age = 0

    override fun tick() {
        super.tick()
        age++
    }

    override fun onClose() {
        onChoice(false, startClock + age)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        val keyCode = event.key()
        if (keyCode != InputConstants.KEY_ESCAPE) return super.keyPressed(event)
        onClose()
        return true
    }

    override fun addButtons(layout: LinearLayout) {
        val buttonWidth = minOf(150, (width - 32) / 2).coerceAtLeast(1)
        layout.addChild(dreamButton(0, 0, buttonWidth, yesButtonComponent) { onChoice(true, startClock + age) })
        val back = dreamButton(0, 0, buttonWidth, noButtonComponent) { onClose() }
        layout.addChild(back)
        setInitialFocus(back)
    }

    override fun isPauseScreen() = false

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val config = RequiemSettings.config
        if (config.plainInterface) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick)
        } else {
            val partial = minecraft?.deltaTracker?.getGameTimeDeltaPartialTick(false) ?: partialTick
            between.renderStarField(graphics, startClock + (age - 1).coerceAtLeast(0) + partial)
        }
    }
}
