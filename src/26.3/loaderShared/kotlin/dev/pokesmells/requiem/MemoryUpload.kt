package dev.pokesmells.requiem

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier

internal class MemoryUpload(client: Minecraft, id: Identifier, image: NativeImage) {
    init {
        client.textureManager.register(id, DynamicTexture({ "Requiem memory" }, image))
    }

    // The texture manager closes its DynamicTexture and the backing image.
    fun close() = Unit
}
