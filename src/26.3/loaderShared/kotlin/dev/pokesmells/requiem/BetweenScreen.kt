package dev.pokesmells.requiem

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.util.FormattedCharSequence
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import org.lwjgl.sdl.SDLMouse.SDL_BUTTON_LEFT
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.exp

class BetweenScreen(
    private val view: DeathView,
    private val send: (DeathChoice) -> Unit,
    private var starClockOffset: Float = 0f,
) : Screen(label("screen")) {
    internal val isTransition = view.presentation == DeathPresentation.TRANSITION
    private val particles = DreamParticles()
    private val actionButtons = mutableListOf<Button>()
    private var soundPlayed = false
    private val config get() = RequiemSettings.config
    private var age = 0
    private var returnStarted: Int? = null
    private var choiceSent = false
    private var finalStarted: Int? = null
    private var titleY = 0
    private var titleScale = 1f
    private var subtitleY = 0
    private var subtitleLines = emptyList<FormattedCharSequence>()
    private var livesY = 0
    private var livesLabel: Component? = null
    private val reducedMotion = !config.playCinematics || config.reducedMotion || config.lowFlash || config.plainInterface
    private val timing = CinematicTiming.forSettings(reducedMotion, config.warpTicks, config.revealTicks)
    private val showIntro = !isTransition && config.playCinematics && !config.plainInterface
    private val dialogue = if (showIntro && config.playDecisionDialogue) {
        config.conversation(view)
    } else emptyList()
    private val arrival = if (showIntro && config.playDecisionArrival) {
        DecisionArrival(config.decisionWorldFadeTicks.coerceIn(0, 100),
            config.decisionArrivalPauseTicks.coerceIn(0, 100), config.decisionSkyFadeTicks.coerceIn(1, 100))
    } else null
    private val arrivalEnd = arrival?.duration ?: 0
    private var dialogueCaptions = emptyList<Caption>()
    private val signs = StarSigns(view.transaction.hashCode())
    private var dialogueStep = 0
    private var dialogueChangedAt = arrivalEnd
    private var dialogueKeyHeld = false
    private var pointerX = 0.5f
    private var pointerY = 0.5f
    private var pointerClock = 0f
    private var lastSkyClock = starClockOffset
    private var inheritedSky = false
    private val dialoguePending get() = dialogueStep < dialogue.size
    private val twinkleHoldTicks = config.twinkleHoldTicks.coerceIn(0, 80)

    private fun sceneClock(partialTick: Float): Float = (age - 1).coerceAtLeast(0) + partialTick.coerceIn(0f, 1f)

    internal fun cameraTilt(partialTick: Float): Float =
        if (!isTransition || reducedMotion || !config.cameraSettle) 0f
        else -4f * (1f - timing.cameraSettle(sceneClock(partialTick)))

    internal fun cameraLift(partialTick: Float): Float =
        if (!isTransition || reducedMotion || !config.cameraSettle) 0f
        else 0.20f * (1f - timing.cameraSettle(sceneClock(partialTick)))

    internal fun warpAudioFrame(): WarpAudioFrame? {
        if (finalStarted != null) return WarpAudioFrame(0f, 0f, 0f)
        if (isTransition) {
            val clock = age.toFloat()
            val flight = if (reducedMotion) 0.25f else clock / timing.revealStart.coerceAtLeast(1)
            val stretch = if (reducedMotion) 0f else StarFlight.stretch(clock)
            val tail = if (reducedMotion) 0 else config.warpTailTicks.coerceIn(0, 80)
            return WarpEnvelope.flight(flight, timing.reveal(clock), stretch, tail, timing.worldBlend(clock))
        }
        return returnStarted?.let { primingAudio((age - it).toFloat()) }
    }

    internal fun primingAudio(elapsed: Float): WarpAudioFrame =
        WarpEnvelope.prime(elapsed / twinkleHoldTicks.coerceIn(1, 20))

    fun cancelHandoff() {
        val wasFinal = finalStarted != null
        finalStarted = null
        returnStarted = null
        choiceSent = false
        if (wasFinal && minecraft.gui.screen() === this) minecraft.gui.setScreen(this)
        actionButtons.forEach { it.active = true }
    }

    fun starClockAtHandoff(elapsed: Float): Float =
        maxOf(lastSkyClock, starClockOffset + (finalStarted ?: returnStarted ?: age) + elapsed)

    internal fun starClock() = maxOf(lastSkyClock, starClockOffset + age)

    internal fun inheritSky(source: BetweenScreen): BetweenScreen {
        pointerX = source.pointerX
        pointerY = source.pointerY
        inheritedSky = true
        return this
    }

    fun renderHandoff(graphics: GuiGraphicsExtractor, clock: Float) {
        lastSkyClock = starClockAtHandoff(clock)
        renderStarField(graphics, lastSkyClock)
    }

    internal fun renderStarField(graphics: GuiGraphicsExtractor, clock: Float, reveal: Float = 0f, warmth: Float = 0f) {
        val width = graphics.guiWidth()
        val height = graphics.guiHeight()
        val opacity = 1f - reveal
        graphics.fillGradient(0, 0, width, height, tinted(0x070814, opacity),
            tinted(mixRgb(config.skyColor, config.finalColor, warmth * 0.16f), opacity))
        if (!config.plainInterface) {
            if (config.etherealSky) EtherealSky.render(graphics, if (reducedMotion) 0f else clock,
                opacity, mixRgb(config.accentColor, config.finalColor, warmth), pointerX, pointerY)
            drawParticles(graphics, width, height, clock, 1f - smoothStep(reveal), null, if (config.cursorStarDrift && !reducedMotion) 1f else 0f)
        }
    }

    @Suppress("DEPRECATION")
    private fun drawParticles(
        graphics: GuiGraphicsExtractor, width: Int, height: Int, skyClock: Float,
        opacity: Float, flightTicks: Float?, cursorStrength: Float = 0f,
    ) {
        run {
            particles.draw(graphics, width, height, skyClock, opacity, flightTicks, reducedMotion,
                config.starCount, config.starColor, config.accentColor, config.colorfulStars,
                if (cursorStrength > 0f) pointerX * width else null, pointerY * height, cursorStrength)
        }
    }

    override fun isPauseScreen() = false
    override fun shouldCloseOnEsc() = isTransition

    override fun init() {
        actionButtons.clear()
        dialogueCaptions = dialogue.map { Caption(font, it.text, width - 24, height) }
        if (finalStarted != null) return
        if (!isTransition && !soundPlayed && config.playCinematics) {
            soundPlayed = true
            if (arrival != null) RequiemAudio.play(config.arrivalSound, config.arrivalVolume)
            else RequiemAudio.play(config.deathSound)
        }
        if (isTransition) {
            addAction(dreamButton((width - 82).coerceAtLeast(0), 10, minOf(72, width.coerceAtLeast(1)), label("skip")) { onClose() })
            return
        }
        val textWidth = minOf(310, (width - 24).coerceAtLeast(1))
        val availableScale = textWidth.toFloat() / font.width(config.title).coerceAtLeast(1)
        titleScale = minOf(config.titleScale.coerceIn(0.75, 3.0).toFloat(), availableScale)
        val titleHeight = ceil(font.lineHeight * titleScale).toInt()
        val buttonCount = listOf(view.lives != 0, view.canFinalize, view.canDefer).count { it }
        livesLabel = when {
            !config.showLivesRemaining -> null
            view.lives < 0 -> label("unlimited")
            else -> label("lives", view.lives)
        }
        val livesHeight = if (livesLabel != null) font.lineHeight + 8 else 0
        val fixedHeight = titleHeight + 12 + livesHeight + 18 + (buttonCount * 24 - 4)
        val maxLines = ((height - fixedHeight - 16) / font.lineHeight).coerceAtLeast(1)
        val wrapped = font.split(Component.literal(config.subtitle), textWidth)
        subtitleLines = when {
            wrapped.size <= maxLines -> wrapped
            maxLines == 1 -> {
                val available = (textWidth - font.width("…")).coerceAtLeast(1)
                val shortened = font.plainSubstrByWidth(config.subtitle, available).trimEnd()
                listOf(Component.literal(shortened + "…").visualOrderText)
            }
            else -> wrapped.take(maxLines - 1) + Component.literal("…").visualOrderText
        }
        val subtitleHeight = subtitleLines.size * font.lineHeight
        titleY = ((height - fixedHeight - subtitleHeight) / 2).coerceAtLeast(4)
        subtitleY = titleY + titleHeight + 12
        livesY = subtitleY + subtitleHeight + 8
        var top = subtitleY + subtitleHeight + livesHeight + 18
        fun button(text: String, action: () -> Unit) {
            val buttonWidth = minOf(200, width - 20).coerceAtLeast(1)
            val x = (width - buttonWidth) / 2
            addAction(dreamButton(x, top, buttonWidth, Component.literal(text), action))
            top += 24
        }
        if (view.lives != 0) button(config.returnText) { choose(Decision.RETURN) }
        if (view.canFinalize) button(config.finalText) {
            minecraft.gui.setScreen(FinalDeathScreen(view.transaction, this) { confirmed, clock ->
                starClockOffset = clock - age
                if (confirmed && config.playCinematics && !config.plainInterface) {
                    finalStarted = age
                    RequiemClient.beginFinal(this)
                }
                minecraft.gui.setScreen(this)
                if (confirmed) choose(Decision.FINAL)
            })
        }
        if (view.canDefer) button(config.deferText) { choose(Decision.DEFER) }
    }

    private fun addAction(button: Button) {
        if (dialoguePending || age < arrivalEnd) {
            button.visible = false
            button.active = false
        }
        actionButtons.add(addRenderableWidget(button))
    }

    internal fun isDecisionFor(transaction: UUID): Boolean = !isTransition && view.transaction == transaction

    private fun choose(choice: Decision) {
        if (choiceSent || returnStarted != null) return
        actionButtons.forEach { it.active = false }
        if (choice == Decision.RETURN && !reducedMotion) {
            returnStarted = age
            RequiemClient.beginReturn(this)
            if (twinkleHoldTicks == 0) sendChoice(choice)
        } else {
            sendChoice(choice)
        }
    }

    private fun sendChoice(choice: Decision) {
        choiceSent = true
        send(DeathChoice(view.transaction, choice))
    }

    override fun tick() {
        age++
        if (!isTransition && age > arrivalEnd && returnStarted == null && finalStarted == null) {
            signs.tick(age, pointerX, pointerY)
            if (age == arrivalEnd + 1 && view.lives in 0..1 && config.lifeHints && config.playCinematics) {
                RequiemAudio.play(config.droneSound, config.droneVolume, if (view.lives == 0) 0.84f else 1f)
            }
        }
        if (age == arrivalEnd && dialogue.isEmpty()) {
            RequiemAudio.play(config.decisionPromptSound, config.decisionPromptVolume)
        }
        if (isTransition && !soundPlayed && age >= timing.revealStart.coerceAtLeast(1)) {
            soundPlayed = true
            RequiemAudio.play(config.returnSound, 0.20)
        }
        returnStarted?.let {
            if (!choiceSent && age - it >= twinkleHoldTicks) sendChoice(Decision.RETURN)
        }
        if (isTransition && age > timing.duration) onClose()
        if (minecraft.level == null) onClose()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val renderPartial = minecraft.deltaTracker.getGameTimeDeltaPartialTick(false)
        if (finalStarted != null) {
            lastSkyClock = starClockOffset + sceneClock(renderPartial)
            renderStarField(graphics, lastSkyClock)
            return
        }
        val clock = sceneClock(renderPartial)
        val reveal = if (isTransition) timing.reveal(clock) else 0f
        val emergence = arrival?.stars(clock) ?: 1f
        val windup = returnStarted?.let { smoothStep((clock - it) / (twinkleHoldTicks - 1).coerceAtLeast(1)) } ?: 0f
        val darkness = if (isTransition) 1f - reveal else emergence
        val flightTicks = if (isTransition && !reducedMotion) clock else null
        lastSkyClock = maxOf(lastSkyClock, starClockOffset + clock)
        val flightStart = if (isTransition) StarFlight.stretch(clock) else 0f
        val cursorStrength = if (!reducedMotion && config.cursorStarDrift && (!isTransition || inheritedSky)) {
            1f - flightStart
        } else 0f
        if (!isTransition && returnStarted == null && cursorStrength > 0f) {
            val amount = (1f - exp(-(clock - pointerClock).coerceIn(0f, 4f) * 0.28f))
            pointerX += ((mouseX.toFloat() / width.coerceAtLeast(1)).coerceIn(0f, 1f) - pointerX) * amount
            pointerY += ((mouseY.toFloat() / height.coerceAtLeast(1)).coerceIn(0f, 1f) - pointerY) * amount
        }
        pointerClock = clock
        val controls = when {
            isTransition -> (1f - reveal) * if (reducedMotion) 1f else smoothStep(clock / 18f)
            dialoguePending -> 0f
            dialogue.isEmpty() && arrival == null -> 1f - windup
            else -> smoothStep((clock - dialogueChangedAt - 4f) / 12f) * (1f - windup)
        }

        val response = signs.response(clock) * config.skyResponse.coerceIn(0.0, 1.0).toFloat()
        val skyTop = when {
            !isTransition -> 0x070814
            inheritedSky -> mixRgb(0x070814, 0x03040c, flightStart)
            else -> 0x03040c
        }
        if (arrival != null && clock < arrivalEnd) {
            graphics.fill(0, 0, width, height, tinted(0, arrival.blackout(clock)))
        }
        graphics.fillGradient(0, 0, width, height, tinted(skyTop, darkness),
            tinted(mixRgb(config.skyColor, config.betweenColor, response * 0.085f), darkness))
        if (!config.plainInterface) {
            val starlight = if (isTransition) 1f - smoothStep((reveal - 0.16f) / 0.84f) else darkness
            if (config.etherealSky) {
                EtherealSky.render(graphics, if (reducedMotion) 0f else lastSkyClock,
                    darkness, mixRgb(config.accentColor, config.betweenColor, response), pointerX, pointerY)
            }
            drawParticles(graphics, width, height, lastSkyClock, starlight, flightTicks, cursorStrength)
            if (!isTransition) {
                val captionY = dialogueCaptions.lastOrNull()?.top ?: height / 2
                signs.draw(width, height, clock, starlight * (1f - windup), pointerX, pointerY, captionY, graphics::fill)
            }
        }
        actionButtons.forEach {
            it.visible = controls > 0.05f
            it.active = it.visible && !choiceSent && returnStarted == null
            it.setAlpha(controls)
        }
        if (isTransition) RequiemRecap.render(graphics, view.transaction, clock, timing.revealStart)
        if (dialoguePending && clock >= arrivalEnd) drawDialogue(graphics, clock)
        if (!isTransition && controls > 0.05f) {
            val textColor = tinted(config.textColor, controls)
            val pose = graphics.pose()
            pose.pushMatrix()
            pose.translate((width / 2).toFloat(), titleY.toFloat())
            pose.scale(titleScale, titleScale)
            graphics.centeredText(font, config.title, 0, 0, textColor)
            pose.popMatrix()
            subtitleLines.forEachIndexed { index, line ->
                graphics.centeredText(font, line, width / 2, subtitleY + index * font.lineHeight, textColor)
            }
            livesLabel?.let { graphics.centeredText(font, it, width / 2, livesY, textColor) }
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (!dialoguePending || event.button() != SDL_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick)
        }
        if (age > arrivalEnd) advanceDialogue()
        return true
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        val keyCode = event.key()
        if ((dialoguePending || dialogueKeyHeld) && isDialogueKey(keyCode)) {
            if (!dialogueKeyHeld && age > arrivalEnd) advanceDialogue()
            dialogueKeyHeld = true
            return true
        }
        return super.keyPressed(event)
    }

    override fun keyReleased(event: KeyEvent): Boolean {
        val keyCode = event.key()
        if (isDialogueKey(keyCode)) dialogueKeyHeld = false
        return super.keyReleased(event)
    }

    private fun isDialogueKey(keyCode: Int) =
        keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER || keyCode == InputConstants.KEY_SPACE

    private fun advanceDialogue() {
        RequiemAudio.click()
        dialogueStep++
        dialogueChangedAt = age
        if (dialogue.getOrNull(dialogueStep)?.spoken == true) signs.speak(age) else signs.dismiss(age)
        if (!dialoguePending) RequiemAudio.play(config.decisionPromptSound, config.decisionPromptVolume)
    }

    private fun drawDialogue(graphics: GuiGraphicsExtractor, clock: Float) {
        val alpha = smoothStep((clock - dialogueChangedAt) / 7f)
        if (alpha < 0.025f) return
        val caption = dialogueCaptions[dialogueStep]
        val dialogueColor = if (dialogue[dialogueStep].spoken) config.betweenColor else config.textColor
        val lines = caption.lines
        val top = caption.top
        lines.forEachIndexed { index, line ->
            graphics.centeredText(font, line, width / 2, top + index * font.lineHeight, tinted(dialogueColor, alpha))
        }
        graphics.centeredText(font, label("dialogue_continue"), width / 2,
            (top + lines.size * font.lineHeight + 12).coerceAtMost((height - font.lineHeight).coerceAtLeast(0)),
            tinted(config.textColor, alpha * 0.6f))
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
}

private fun label(key: String, vararg args: Any) = Component.translatable("requiem_cinematics.$key", *args)
