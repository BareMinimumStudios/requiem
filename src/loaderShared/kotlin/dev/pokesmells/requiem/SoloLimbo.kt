package dev.pokesmells.requiem

import net.minecraft.server.MinecraftServer
import java.util.UUID

internal fun MinecraftServer.allowsSoloWake(): Boolean =
    isSingleplayer && !isDedicatedServer && !isPublished && RequiemSettings.config.allowSoloLimboWake

// Called on the integrated server thread. No multiplayer packet grants this action.
internal fun MinecraftServer.leaveSoloLimbo(id: UUID) {
    if (!allowsSoloWake() || singleplayerProfile?.id != id) return
    val player = playerList.getPlayer(id) ?: return
    val data = RequiemData.get(this)
    val record = data.record(id)
    val updated = record.leaveSoloLimbo(isHardcore)
    if (updated == record) return
    data.update(id, updated)
    RequiemServer.finishRelease(player, record, isHardcore)
}
