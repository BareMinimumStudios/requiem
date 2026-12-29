package dev.pokesmells.requiem.mixin

import dev.pokesmells.requiem.RequiemServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import org.spongepowered.asm.mixin.Unique
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Suppress("CAST_NEVER_SUCCEEDS", "UNUSED_PARAMETER")
@Mixin(ServerPlayer::class)
abstract class ServerPlayerMixin {
    @Unique private var requiemLifetime = 0

    // Vanilla resets the statistic inside die(). Commit only after death is confirmed.
    @Inject(method = ["die"], at = [At("HEAD")])
    private fun requiemReadLifetime(source: DamageSource, callback: CallbackInfo) {
        requiemLifetime = (this as ServerPlayer).stats.getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH))
    }

    @Inject(method = ["die"], at = [At("TAIL")])
    private fun requiemRecordDeath(source: DamageSource, callback: CallbackInfo) {
        val player = this as ServerPlayer
        if (player.isDeadOrDying) RequiemServer.onDeath(player, source, requiemLifetime)
    }

    @Inject(method = ["setCamera"], at = [At("HEAD")], cancellable = true)
    private fun requiemHoldCamera(target: Entity?, callback: CallbackInfo) {
        val player = this as ServerPlayer
        if (target != null && target !== player && RequiemServer.isConfined(player)) {
            callback.cancel()
        }
    }
}
