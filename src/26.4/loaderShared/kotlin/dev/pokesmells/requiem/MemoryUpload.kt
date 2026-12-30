package dev.pokesmells.requiem

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureResources
import net.minecraft.resources.Identifier

internal class MemoryUpload(client: Minecraft, id: Identifier, private val image: NativeImage) {
    private val resources = TextureResources.from2dImage({ "Requiem memory" }, image)

    init {
        client.textureManager.registerProvider(id, ExternalTextureProvider(resources))
    }

    // ExternalTextureProvider leaves ownership of the texture and source pixels with us.
    fun close() {
        resources.close()
        image.close()
    }
}
