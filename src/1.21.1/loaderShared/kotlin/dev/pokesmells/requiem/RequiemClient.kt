package dev.pokesmells.requiem

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.ReceivingLevelScreen
import net.minecraft.client.multiplayer.ClientPacketListener

object RequiemClient {
    private data class Presentation(
        val connection: ClientPacketListener,
        val payload: DeathView,
        val send: (DeathChoice) -> Unit,
    )

    private data class Handoff(
        val connection: ClientPacketListener,
        val screen: BetweenScreen,
        val finalDeath: Boolean,
        var ticks: Int = 0,
    )

    private var pending: Presentation? = null
    private var handoff: Handoff? = null
    private var limboConnection: ClientPacketListener? = null

    fun beginReturn(screen: BetweenScreen) = beginHandoff(screen, finalDeath = false)

    fun beginFinal(screen: BetweenScreen) = beginHandoff(screen, finalDeath = true)

    private fun beginHandoff(screen: BetweenScreen, finalDeath: Boolean) {
        val connection = Minecraft.getInstance().connection ?: return
        handoff = Handoff(connection, screen, finalDeath)
    }

    fun renderReturnHandoff(graphics: GuiGraphics): Boolean {
        val current = handoff ?: return false
        if (Minecraft.getInstance().connection !== current.connection) return false
        current.screen.renderHandoff(graphics, current.ticks.toFloat())
        return true
    }

    fun receive(payload: DeathView, send: (DeathChoice) -> Unit) {
        val connection = Minecraft.getInstance().connection ?: return
        pending = Presentation(connection, payload, send)
    }

    fun tick() {
        val minecraft = Minecraft.getInstance()
        RequiemRecap.tick(minecraft)
        if (limboConnection !== minecraft.connection) limboConnection = null
        advancePresentation(minecraft)
        if (limboConnection != null && minecraft.level != null && minecraft.player?.isSpectator == true &&
            minecraft.screen == null
        ) {
            minecraft.setScreen(LimboScreen())
        }
        val screen = minecraft.screen
        val between = screen as? BetweenScreen
        val frame = between?.warpAudioFrame()
            ?: (screen as? SpectatorFadeScreen)?.audioFrame()
            ?: (screen as? LimboScreen)?.wakeAudioFrame()
            ?: limboConnection?.let { WarpAudioFrame(0f, 0f, 0.13f) }
            ?: handoff?.let {
                if (it.finalDeath) it.screen.warpAudioFrame() else it.screen.primingAudio(it.ticks.toFloat())
            }
        val inDecision = between?.isTransition == false || screen is FinalDeathScreen || handoff != null
        RequiemAudio.updateWarp(frame, between?.isTransition == true, inDecision, limboConnection != null)
    }

    private fun advanceHandoff(minecraft: Minecraft) {
        val active = handoff ?: return
        if (minecraft.connection !== active.connection) {
            handoff = null
        } else if (++active.ticks > 240) {
            handoff = null
            active.screen.cancelHandoff()
        } else if (pending == null && (minecraft.screen == null || minecraft.screen is DeathScreen)) {
            minecraft.setScreen(active.screen)
        }
    }

    private fun advancePresentation(minecraft: Minecraft) {
        if (pending?.connection !== minecraft.connection) pending = null
        advanceHandoff(minecraft)
        val next = pending ?: return
        if (minecraft.level == null || minecraft.player == null || minecraft.screen is ReceivingLevelScreen) return

        pending = null
        val current = handoff?.takeIf { it.screen.isDecisionFor(next.payload.transaction) }
        handoff = null
        val starClock = current?.let { it.screen.starClockAtHandoff(it.ticks.toFloat()) } ?: 0f
        RequiemRecap.present(minecraft, next.payload)
        val config = RequiemSettings.config
        if (next.payload.presentation == DeathPresentation.LIMBO) {
            if (limboConnection !== next.connection && config.playCinematics) {
                RequiemAudio.play(config.limboSound, config.limboVolume, 0.62f)
            }
            limboConnection = next.connection
            minecraft.setScreen(LimboScreen())
            return
        }
        if (next.payload.presentation == DeathPresentation.LIMBO_EXIT) {
            limboConnection = null
            (minecraft.screen as? LimboScreen)?.let { screen ->
                if (config.playCinematics && !config.plainInterface) screen.beginWake()
                else minecraft.setScreen(null)
            }
            return
        }
        if (next.payload.presentation == DeathPresentation.CLOSE) {
            val screen = minecraft.screen
            val transaction = next.payload.transaction
            if (current?.finalDeath == true &&
                minecraft.player?.isSpectator == true && config.playCinematics && !config.plainInterface
            ) {
                minecraft.setScreen(SpectatorFadeScreen(current.screen, starClock))
                return
            }
            if (screen is BetweenScreen && screen.isDecisionFor(transaction) ||
                screen is FinalDeathScreen && screen.transaction == transaction
            ) {
                minecraft.setScreen(null)
            }
            return
        }
        if (next.payload.presentation == DeathPresentation.TRANSITION && !config.playCinematics) {
            if (minecraft.screen is BetweenScreen) minecraft.setScreen(null)
            return
        }
        minecraft.setScreen(BetweenScreen(next.payload, next.send, starClock).also { screen ->
            if (current != null && next.payload.presentation == DeathPresentation.TRANSITION) screen.inheritSky(current.screen)
        })
    }
}
