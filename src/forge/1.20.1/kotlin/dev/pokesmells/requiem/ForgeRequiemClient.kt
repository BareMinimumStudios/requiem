package dev.pokesmells.requiem

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.client.renderer.ShaderInstance
import net.minecraftforge.client.event.RegisterShadersEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.TickEvent
import thedarkcolour.kotlinforforge.forge.MOD_BUS

internal object ForgeRequiemClient {
    fun register() {
        MOD_BUS.addListener { event: RegisterShadersEvent ->
            EtherealSky.shader = null
            event.registerShader(ShaderInstance(event.resourceProvider, id("ethereal"), DefaultVertexFormat.POSITION)) {
                EtherealSky.shader = it
            }
        }
        MinecraftForge.EVENT_BUS.addListener { event: TickEvent.ClientTickEvent ->
            if (event.phase == TickEvent.Phase.END) RequiemClient.tick()
        }
    }

    fun receive(view: DeathView, send: (DeathChoice) -> Unit) = RequiemClient.receive(view, send)
}
