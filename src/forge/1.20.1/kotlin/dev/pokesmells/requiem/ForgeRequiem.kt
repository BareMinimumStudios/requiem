package dev.pokesmells.requiem

import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraftforge.fml.loading.FMLEnvironment
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor
import thedarkcolour.kotlinforforge.forge.MOD_BUS

@Mod(MOD_ID)
class ForgeRequiem {
    private val channel = NetworkRegistry.newSimpleChannel(id("main"), { "1" }, { it == "1" }, { it == "1" })

    init {
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeRequiemClient.register()
        MOD_BUS.addListener { event: FMLCommonSetupEvent -> event.enqueueWork { RequiemSettings.config; Unit } }
        channel.messageBuilder(DeathChoice::class.java, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(DeathChoice::write)
            .decoder(DeathChoice::read)
            .consumerMainThread { choice, context ->
                context.get().sender?.let { RequiemServer.decide(it, choice) }
            }.add()
        channel.messageBuilder(DeathView::class.java, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(DeathView::write)
            .decoder(DeathView::read)
            .consumerMainThread { view, _ -> ForgeRequiemClient.receive(view) { channel.sendToServer(it) } }
            .add()
        RequiemServer.send = { player, view -> channel.send(PacketDistributor.PLAYER.with { player }, view) }
        MinecraftForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerLoggedInEvent ->
            (event.entity as? ServerPlayer)?.let(RequiemServer::onJoin)
        }
        MinecraftForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerLoggedOutEvent ->
            (event.entity as? ServerPlayer)?.let(RequiemServer::onDisconnect)
        }
        MinecraftForge.EVENT_BUS.addListener { event: TickEvent.ServerTickEvent ->
            if (event.phase == TickEvent.Phase.END) event.server.playerList.players.toList().forEach(RequiemServer::tick)
        }
        MinecraftForge.EVENT_BUS.addListener { event: RegisterCommandsEvent ->
            RequiemServer.registerCommands(event.dispatcher)
        }
    }
}
