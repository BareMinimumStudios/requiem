package dev.pokesmells.requiem

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.PauseScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

internal class LimboScreen : Screen(Component.translatable("requiem_cinematics.limbo")) {
    private val particles = DreamParticles()
    private val config get() = RequiemSettings.config
    private val reducedMotion get() = config.reducedMotion || config.lowFlash || !config.playCinematics || config.plainInterface
    private lateinit var caption: Caption
    private var age = 0
    private var wakeStart: Int? = null
    private val wakeTicks get() = if (reducedMotion) 12 else config.limboWakeTicks.coerceIn(12, 100)

    internal fun beginWake() {
        if (wakeStart != null) return
        wakeStart = age
        RequiemAudio.play(config.wakeSound, config.wakeVolume)
        children().filterIsInstance<Button>().forEach {
            it.visible = false
            it.active = false
        }
    }

    internal fun wakeAudioFrame(): WarpAudioFrame? {
        val start = wakeStart ?: return null
        val progress = smoothStep((age - start).toFloat() / wakeTicks)
        return WarpAudioFrame(0f, 0f, 0.13f + 0.87f * progress)
    }

    override fun isPauseScreen() = false
    override fun shouldCloseOnEsc() = true

    override fun init() {
        val client = Minecraft.getInstance()
        val server = client.singleplayerServer
        val playerId = client.player?.uuid
        val buttonWidth = minOf(112, width.coerceAtLeast(1))
        val x = (width - buttonWidth) / 2
        val y = (height - 34).coerceAtLeast(0)
        val canWake = server != null && playerId != null && server.allowsSoloWake()
        val firstButton = if (canWake) (y - 24).coerceAtLeast(0) else y
        caption = Caption(font, Component.literal(config.limboText), (width - 24).coerceAtMost(270), height, firstButton)
        if (wakeStart != null) return
        if (canWake) {
            val key = if (server.isHardcore) "limbo_spectate" else "limbo_wake"
            addRenderableWidget(dreamButton(x, firstButton, buttonWidth,
                Component.translatable("requiem_cinematics.$key")) {
                server.execute { server.leaveSoloLimbo(playerId) }
            })
        }
        addRenderableWidget(dreamButton(x, y,
            buttonWidth, Component.translatable("requiem_cinematics.limbo_menu")) { onClose() })
    }

    override fun onClose() {
        minecraft.gui.setScreen(if (wakeStart == null) PauseScreen(true) else null)
    }

    override fun tick() {
        age++
        val start = wakeStart ?: return
        if (age > start + wakeTicks) onClose()
    }

    @Suppress("DEPRECATION")
    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val partial = minecraft.deltaTracker.getGameTimeDeltaPartialTick(false)
        val clock = (age - 1).coerceAtLeast(0) + partial.coerceIn(0f, 1f)
        val time = if (reducedMotion) 0f else clock * 0.55f
        val waking = wakeStart?.let { (clock - it).coerceAtLeast(0f) }
        val lead = if (reducedMotion) 0 else 7
        val reveal = waking?.let { smoothStep((it - lead) / (wakeTicks - lead)) } ?: 0f
        val mist = 1f - reveal
        val hue = mixRgb(config.limboColor, config.wakeColor, smoothStep(reveal * 1.8f))
        val stars = 1f - smoothStep((reveal - 0.12f) / 0.88f)
        graphics.fillGradient(0, 0, width, height, tinted(0x080b1b, mist), tinted(mixRgb(0x101832, hue, 0.14f), mist))
        if (!config.plainInterface) {
            if (config.etherealSky) EtherealSky.render(graphics, time, 0.88f * mist, hue)
            run {
                particles.draw(graphics, width, height, time + 25f, 0.45f * stars, null, reducedMotion,
                    config.starCount.coerceAtMost(180), hue, 0x809fd6, false)
            }
        }
        val textOpacity = waking?.let { 1f - smoothStep(it / 12f) } ?: 1f
        if (textOpacity > 0.05f) renderCaption(graphics, textOpacity)
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
    }

    private fun renderCaption(graphics: GuiGraphicsExtractor, opacity: Float) {
        graphics.centeredText(font, title, width / 2, caption.top - 18, tinted(config.textColor, opacity))
        caption.lines.forEachIndexed { index, line ->
            graphics.centeredText(font, line, width / 2, caption.top + index * font.lineHeight,
                tinted(config.textColor, 0.73f * opacity))
        }
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) = Unit
}
