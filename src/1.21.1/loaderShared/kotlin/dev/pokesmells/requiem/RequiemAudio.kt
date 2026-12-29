package dev.pokesmells.requiem

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.SoundManager
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import kotlin.math.abs

internal object RequiemAudio {
    private var lastHover = 0L
    private var warp: WarpPlayback? = null
    private var ambience: WarpPlayback? = null
    private var warpTailTicks = 0
    private var playedBundledCue = false
    var worldGain = 1f
        private set

    fun isWorldSound(source: SoundSource) = when (source) {
        SoundSource.AMBIENT, SoundSource.WEATHER, SoundSource.BLOCKS, SoundSource.NEUTRAL,
        SoundSource.HOSTILE, SoundSource.PLAYERS, SoundSource.RECORDS, SoundSource.MUSIC -> true
        else -> false
    }

    fun hover() {
        val config = RequiemSettings.config
        val now = System.nanoTime()
        if (now - lastHover < 110_000_000L) return
        lastHover = now
        play(config.buttonHoverSound, config.buttonHoverVolume)
    }

    fun click() {
        val config = RequiemSettings.config
        play(config.buttonClickSound, config.buttonClickVolume)
    }

    fun play(sound: String, volume: Double = 0.25, pitch: Float = 1f) {
        val config = RequiemSettings.config
        if (config.muteCinematics || volume <= 0.0) return
        // Older config files stored vanilla amethyst events at every scene boundary.
        if (!config.vanillaChimes && (sound == "minecraft:block.amethyst_block.chime" ||
                sound == "minecraft:block.amethyst_block.resonate")) return
        val manager = Minecraft.getInstance().soundManager
        val event = soundEvent(manager, sound) ?: return
        manager.play(SimpleSoundInstance.forUI(event, pitch, volume.coerceIn(0.0, 1.0).toFloat()))
    }

    private fun updateAmbience(manager: SoundManager, decision: Boolean, limbo: Boolean) {
        val config = RequiemSettings.config
        val gain = config.ambienceVolume.coerceIn(0.0, 1.0).toFloat()
        val ticks = config.ambienceFadeTicks.coerceIn(6, 120)
        if (ambience?.isStopped == true) ambience = null
        if (config.muteCinematics || !config.playCinematics || gain == 0f || !decision && !limbo) {
            ambience?.release(if (config.muteCinematics) 6 else ticks, shorten = config.muteCinematics)
            return
        }
        if (ambience == null) {
            val event = soundEvent(manager, config.betweenAmbience) ?: return
            ambience = WarpPlayback(event, 1f, repeat = true, easing = 2.4f / ticks).also(manager::play)
        }
        ambience?.aim(if (limbo) gain * 0.7f else gain, if (limbo) 0.82f else 1f)
    }

    fun updateWarp(frame: WarpAudioFrame?, flightStarted: Boolean, inDecision: Boolean, limbo: Boolean) {
        val minecraft = Minecraft.getInstance()
        if (minecraft.connection == null) {
            warp?.let(minecraft.soundManager::stop)
            ambience?.let(minecraft.soundManager::stop)
            ambience = null
            warp = null
            warpTailTicks = 0
            playedBundledCue = false
            worldGain = 1f
            return
        }
        val config = RequiemSettings.config
        updateAmbience(minecraft.soundManager, inDecision, limbo)
        val crossfade = config.crossfadeWorldAudio && !config.muteCinematics && config.playCinematics
        val worldTarget = when {
            !crossfade -> 1f
            inDecision -> 0f
            else -> {
                val floor = config.warpWorldVolume.coerceIn(0.0, 1.0).toFloat()
                floor + (1f - floor) * (frame?.worldBlend ?: 1f)
            }
        }
        worldGain += (worldTarget - worldGain) * 0.45f
        if (abs(worldTarget - worldGain) < 0.001f) worldGain = worldTarget

        val audioEnabled = !config.muteCinematics && config.playCinematics
        if (frame == null || !audioEnabled) {
            if (!audioEnabled) warp?.release(6, shorten = true)
            else warp?.release(if (warpTailTicks > 0) warpTailTicks else 6)
            warpTailTicks = 0
            if (frame == null) playedBundledCue = false
            if (warp?.isStopped == true) warp = null
            return
        }
        warpTailTicks = frame.tailTicks
        val target = (config.warpVolume.coerceIn(0.0, 1.0) * frame.gain).toFloat()
        val start = config.warpStartPitch.coerceIn(0.5, 2.0).toFloat()
        val peak = config.warpPeakPitch.coerceIn(0.5, 2.0).toFloat()
        val bundled = config.warpSound == "$MOD_ID:warp"
        val pitch = if (bundled) 1f else start + (peak - start) * frame.pitchProgress
        if (warp == null || warp?.isStopped == true || warp?.isReleasing == true) {
            if (target <= 0f || bundled && (!flightStarted || playedBundledCue)) return
            val manager = minecraft.soundManager
            val event = soundEvent(manager, config.warpSound) ?: return
            warp?.release(6, shorten = true)
            warp = WarpPlayback(event, pitch, repeat = !bundled).also(manager::play)
            if (bundled) playedBundledCue = true
        }
        warp?.aim(target, pitch)
    }

    private fun soundEvent(manager: SoundManager, name: String): SoundEvent? {
        if (name.isBlank()) return null
        val location = ResourceLocation.tryParse(name) ?: return null
        if (manager.getSoundEvent(location) == null) return null
        return SoundEvent.createVariableRangeEvent(location)
    }

    private class WarpPlayback(event: SoundEvent, initialPitch: Float, repeat: Boolean, private val easing: Float = 0.58f) :
        AbstractTickableSoundInstance(event, SoundSource.MASTER, RandomSource.create()) {
        private var targetVolume = 0f
        private var targetPitch = initialPitch
        private var releaseTicks = 0
        private var releaseDuration = 0
        private var releaseVolume = 0f
        val isReleasing get() = releaseTicks > 0

        init {
            looping = repeat
            relative = true
            attenuation = SoundInstance.Attenuation.NONE
            volume = 0f
            pitch = initialPitch
        }

        override fun canStartSilent() = true

        fun aim(volume: Float, pitch: Float) {
            releaseTicks = 0
            targetVolume = volume
            targetPitch = pitch
        }

        fun release(ticks: Int, shorten: Boolean = false) {
            if (isStopped || (isReleasing && (!shorten || releaseTicks <= ticks))) return
            releaseTicks = ticks
            releaseDuration = ticks
            releaseVolume = volume
        }

        override fun tick() {
            if (releaseTicks > 0) {
                val remaining = (--releaseTicks).toFloat() / releaseDuration
                volume = releaseVolume * remaining * remaining
                if (releaseTicks == 0) stop()
                return
            }
            volume += (targetVolume - volume) * easing
            pitch += (targetPitch - pitch) * minOf(easing, 0.45f)
        }
    }
}
