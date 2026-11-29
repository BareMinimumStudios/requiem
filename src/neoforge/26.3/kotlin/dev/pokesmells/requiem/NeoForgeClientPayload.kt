package dev.pokesmells.requiem

import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.client.network.ClientPacketDistributor
import net.neoforged.neoforge.network.handling.IPayloadContext

object NeoForgeClientPayload {
    fun register(bus: IEventBus) {
        bus.addListener { event: RegisterRenderPipelinesEvent -> event.registerPipeline(EtherealSky.pipeline) }
        NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post -> RequiemClient.tick() }
    }
    fun receive(payload: DeathView, context: IPayloadContext) {
        RequiemClient.receive(payload) { ClientPacketDistributor.sendToServer(it) }
    }
}
