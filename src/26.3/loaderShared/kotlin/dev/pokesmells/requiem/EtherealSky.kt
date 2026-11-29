package dev.pokesmells.requiem

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import dev.pokesmells.requiem.mixin.GuiGraphicsExtractorAccessor
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import org.joml.Matrix3x2f
import kotlin.math.roundToInt

internal object EtherealSky {
    // The GUI pipeline cache compiles this on first use, after startup shaders finish.
    private val pipeline =
        RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(id("pipeline/ethereal"))
            .withVertexShader(id("core/ethereal"))
            .withFragmentShader(id("core/ethereal"))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .build()

    fun render(
        graphics: GuiGraphicsExtractor, clock: Float, opacity: Float, accent: Int,
        pointerX: Float = 0.5f, pointerY: Float = 0.5f,
    ) {
        if (opacity <= 0f) return
        val width = graphics.guiWidth()
        val height = graphics.guiHeight()
        val bounds = ScreenRectangle(0, 0, width, height)
        val pose = Matrix3x2f(graphics.pose())
        val pointer = pointerX.coerceIn(0f, 1f)
        val pointerVertical = pointerY.coerceIn(0f, 1f)
        val color = tinted(accent, opacity)
        val aspect = (1024f * width / height.coerceAtLeast(1)).roundToInt().coerceIn(0, 32767)
        val time = (clock.coerceIn(0f, 12_000f) * 2f).roundToInt()
        (graphics as GuiGraphicsExtractorAccessor).requiemGuiRenderState().addGuiElement(object : GuiElementRenderState {
            override fun pipeline(): RenderPipeline = pipeline
            override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
            override fun scissorArea(): ScreenRectangle = bounds
            override fun bounds(): ScreenRectangle = bounds
            override fun buildVertices(vertices: VertexConsumer) {
                fun vertex(x: Int, y: Int, u: Float, v: Float) {
                    vertices.addVertexWith2DPose(pose, x.toFloat(), y.toFloat())
                        .setColor(color).setUv(2 * u + pointer, 2 * v + pointerVertical).setUv2(time, aspect)
                }
                vertex(0, 0, 0f, 0f)
                vertex(0, height, 0f, 1f)
                vertex(width, height, 1f, 1f)
                vertex(width, 0, 1f, 0f)
            }
        })
    }
}
