package dev.pokesmells.requiem

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

object FabricRequiem : ModInitializer {
    override fun onInitialize() {
        RequiemSettings.config
        RequiemServer.send = { player, view ->
            ServerPlayNetworking.send(player, id("death_view"), PacketByteBufs.create().also(view::write))
        }
        ServerPlayNetworking.registerGlobalReceiver(id("death_choice")) { server, player, _, buffer, _ ->
            val choice = DeathChoice.read(buffer)
            server.execute {
                if (server.playerList.getPlayer(player.uuid) === player) RequiemServer.decide(player, choice)
            }
        }
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ -> RequiemServer.onJoin(handler.player) }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, _ -> RequiemServer.onDisconnect(handler.player) }
        ServerTickEvents.END_SERVER_TICK.register { server ->
            server.playerList.players.toList().forEach(RequiemServer::tick)
        }
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ -> RequiemServer.registerCommands(dispatcher) }
    }
}
