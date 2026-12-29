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
        val config = RequiemSettings.config
        if (opacity <= 0f || config.skyQuality == SkyQuality.LIGHT) return
        val aurora = config.auroraStrength.coerceIn(0.0, 1.0).toFloat()
        val detailed = config.skyQuality == SkyQuality.HIGH
        val ticks = clock.coerceAtLeast(0f) * config.skyDrift.coerceIn(0.0, 2.0).toFloat()
        val width = graphics.guiWidth()
        val height = graphics.guiHeight()
        val bounds = ScreenRectangle(0, 0, width, height)
        val pose = Matrix3x2f(graphics.pose())
        val pointer = pointerX.coerceIn(0f, 1f)
        val pointerVertical = pointerY.coerceIn(0f, 1f)
        val color = tinted(accent, opacity)
        val aspect = (1024f * width / height.coerceAtLeast(1)).roundToInt().coerceIn(0, 32767)
        // Keep UV2 in signed-short range without freezing the sky after ten minutes.
        val time = ((ticks % 12000f) * 2f).roundToInt()
        val page = (ticks / 12000f).toInt()
        val effects = (aurora * 63).roundToInt() + if (detailed) 64 else 0
        (graphics as GuiGraphicsExtractorAccessor).requiemGuiRenderState().addGuiElement(object : GuiElementRenderState {
            override fun pipeline(): RenderPipeline = pipeline
            override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
            override fun scissorArea(): ScreenRectangle = bounds
            override fun bounds(): ScreenRectangle = bounds
            override fun buildVertices(vertices: VertexConsumer) {
                fun vertex(x: Int, y: Int, u: Float, v: Float) {
                    vertices.addVertexWith2DPose(pose, x.toFloat(), y.toFloat())
                        .setColor(color).setUv(4 * effects + 2 * u + pointer, 4 * page + 2 * v + pointerVertical).setUv2(time, aspect)
                }
                vertex(0, 0, 0f, 0f)
                vertex(0, height, 0f, 1f)
                vertex(width, height, 1f, 1f)
                vertex(width, 0, 1f, 0f)
            }
        })
    }
}
