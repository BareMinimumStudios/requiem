package dev.pokesmells.requiem

import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.logging.LogUtils
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import org.lwjgl.opengl.GL11C.GL_COLOR_BUFFER_BIT
import org.lwjgl.opengl.GL11C.GL_COLOR_CLEAR_VALUE
import org.lwjgl.opengl.GL11C.GL_PACK_ALIGNMENT
import org.lwjgl.opengl.GL11C.GL_VIEWPORT
import org.lwjgl.opengl.GL11C.glGetFloatv
import org.lwjgl.opengl.GL11C.glGetIntegerv
import org.lwjgl.opengl.GL11C.GL_LINEAR
import org.lwjgl.opengl.GL11C.GL_SCISSOR_TEST
import org.lwjgl.opengl.GL11C.GL_TEXTURE_BINDING_2D
import org.lwjgl.opengl.GL11C.glIsEnabled
import org.lwjgl.opengl.GL30C.GL_DRAW_FRAMEBUFFER
import org.lwjgl.opengl.GL30C.GL_DRAW_FRAMEBUFFER_BINDING
import org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER
import org.lwjgl.opengl.GL30C.GL_READ_FRAMEBUFFER_BINDING
import org.lwjgl.system.MemoryStack
import java.util.UUID
import kotlin.math.roundToInt

internal object RequiemRecap {
    private const val MAX_FRAMES = 12
    private const val MAX_EDGE = 128
    private const val SAMPLE_NS = 850_000_000L
    private const val MAX_AGE_NS = 12_000_000_000L

    private class Frame(val image: NativeImage, val time: Long) {
        var texture: ResourceLocation? = null

        fun close(client: Minecraft) {
            val registered = texture
            if (registered == null) image.close() else client.textureManager.release(registered)
        }
    }

    private val logger = LogUtils.getLogger()
    private val frames = ArrayDeque<Frame>(MAX_FRAMES)
    private val blurPixels = IntArray(MAX_EDGE * MAX_EDGE)
    private var captureTarget: TextureTarget? = null
    private var captureFailed = false
    private var connection: ClientPacketListener? = null
    private var level: ClientLevel? = null
    private var transaction: UUID? = null
    private var lastSample = 0L
    private var returning = false

    private fun enabled(): Boolean = RequiemSettings.config.let {
        it.showLastMoments && it.playCinematics && !it.reducedMotion && !it.plainInterface
    }

    fun tick(client: Minecraft) {
        if (connection !== client.connection || !enabled()) {
            clear(client)
            captureTarget?.destroyBuffers()
            captureTarget = null
            captureFailed = false
        } else if (returning && client.screen !is BetweenScreen) {
            clear(client)
        }
        connection = client.connection
    }

    fun capture(client: Minecraft) {
        val world = client.level ?: return
        val player = client.player ?: return
        if (connection == null || transaction != null || !enabled() || client.screen != null ||
            client.overlay != null || !player.isAlive || player.isSpectator || !client.options.cameraType.isFirstPerson
        ) return

        if (level !== world) {
            clear(client)
            level = world
        }
        val now = System.nanoTime()
        if (now - lastSample < SAMPLE_NS) return
        lastSample = now
        val source = client.mainRenderTarget
        if (source.viewWidth <= 0 || source.viewHeight <= 0 || source.frameBufferId < 0) return
        val image = try {
            readMemory(source)
        } catch (failure: RuntimeException) {
            if (!captureFailed) logger.warn("Could not capture a Requiem memory frame", failure)
            captureFailed = true
            return
        }
        captureFailed = false
        if (frames.size == MAX_FRAMES) frames.removeFirst().close(client)
        frames.addLast(Frame(image, now))
    }

    private fun readMemory(source: RenderTarget): NativeImage {
        val ratio = minOf(1.0, MAX_EDGE.toDouble() / maxOf(source.viewWidth, source.viewHeight))
        val width = (source.viewWidth * ratio).roundToInt().coerceAtLeast(1)
        val height = (source.viewHeight * ratio).roundToInt().coerceAtLeast(1)
        val readFramebuffer = GlStateManager._getInteger(GL_READ_FRAMEBUFFER_BINDING)
        val drawFramebuffer = GlStateManager._getInteger(GL_DRAW_FRAMEBUFFER_BINDING)
        val texture = GlStateManager._getInteger(GL_TEXTURE_BINDING_2D)
        val packAlignment = GlStateManager._getInteger(GL_PACK_ALIGNMENT)
        val scissor = glIsEnabled(GL_SCISSOR_TEST)
        val image = NativeImage(width, height, false)
        try {
            val target = targetFor(width, height)

            GlStateManager._disableScissorTest()
            GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, source.frameBufferId)
            GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, target.frameBufferId)
            GlStateManager._glBlitFrameBuffer(
                0, 0, source.viewWidth, source.viewHeight, 0, 0, width, height, GL_COLOR_BUFFER_BIT, GL_LINEAR,
            )
            RenderSystem.bindTexture(target.colorTextureId)
            image.downloadTexture(0, false)
            image.flipY()
            soften(image)
            return image
        } catch (failure: RuntimeException) {
            image.close()
            throw failure
        } finally {
            if (scissor) GlStateManager._enableScissorTest() else GlStateManager._disableScissorTest()
            GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, readFramebuffer)
            GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, drawFramebuffer)
            RenderSystem.bindTexture(texture)
            GlStateManager._pixelStore(GL_PACK_ALIGNMENT, packAlignment)
        }
    }

    private fun targetFor(width: Int, height: Int): TextureTarget {
        val existing = captureTarget
        if (existing != null && existing.width == width && existing.height == height) return existing
        // Allocating a vanilla render target also changes the viewport and clear color.
        MemoryStack.stackPush().use { stack ->
            val viewport = stack.mallocInt(4)
            val clearColor = stack.mallocFloat(4)
            glGetIntegerv(GL_VIEWPORT, viewport)
            glGetFloatv(GL_COLOR_CLEAR_VALUE, clearColor)
            try {
                existing?.destroyBuffers()
                captureTarget = null
                return TextureTarget(width, height, false, Minecraft.ON_OSX).also { captureTarget = it }
            } finally {
                GlStateManager._viewport(viewport[0], viewport[1], viewport[2], viewport[3])
                GlStateManager._clearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3])
            }
        }
    }

    fun present(client: Minecraft, view: DeathView) {
        when (view.presentation) {
            DeathPresentation.DECISION -> {
                if (transaction == view.transaction) return
                if (transaction != null || level !== client.level) clear(client)
                val now = System.nanoTime()
                while (frames.isNotEmpty() && now - frames.first().time > MAX_AGE_NS) {
                    frames.removeFirst().close(client)
                }
                transaction = view.transaction
            }
            DeathPresentation.TRANSITION -> {
                if (transaction == view.transaction) returning = true else clear(client)
            }
            DeathPresentation.CLOSE, DeathPresentation.LIMBO -> if (transaction == view.transaction) clear(client)
            DeathPresentation.LIMBO_EXIT -> Unit
        }
    }

    fun render(graphics: GuiGraphics, id: UUID, clock: Float, revealStart: Int) {
        if (transaction != id || frames.isEmpty() || !enabled()) return
        val client = Minecraft.getInstance()
        val duration = minOf(550f, revealStart * 1.025f)
        if (clock >= duration || duration < 14f) {
            clear(client)
            return
        }
        val progress = (clock / duration).coerceIn(0f, 1f)
        val cursor = frames.size * recapPosition(progress)
        val position = cursor.toInt().coerceIn(frames.indices)
        val phase = cursor - position
        val rush = smoothStep((progress - 0.63f) / 0.31f)
        val mix = smoothStep(phase / (0.25f - 0.15f * rush))
        val flicker = smoothStep(phase / 0.07f) * (1f - smoothStep((phase - 0.10f) / 0.18f))
        val visibility = smoothStep(progress / 0.05f) *
            (1f - smoothStep((progress - 0.92f) / 0.08f)) * (1f - 0.38f * rush * flicker)
        val depth = (1f - 0.62f * smoothStep(progress)) * (1f + 0.15f * rush * (1f - mix))
        if (position > 0 && mix < 1f) {
            drawMemory(graphics, client, frames[frames.lastIndex - position + 1], depth, visibility * (1f - mix))
        }
        drawMemory(graphics, client, frames[frames.lastIndex - position], depth, visibility * if (position == 0) 1f else mix)
    }

    private fun drawMemory(graphics: GuiGraphics, client: Minecraft, frame: Frame, depth: Float, alpha: Float) {
        if (alpha < 0.01f) return
        val texture = frame.texture ?: client.textureManager.register("requiem_recap", DynamicTexture(frame.image))
            .also { frame.texture = it }
        val scale = depth * minOf(graphics.guiWidth() * 0.72f / frame.image.width,
            graphics.guiHeight() * 0.60f / frame.image.height)
        val width = (frame.image.width * scale).roundToInt().coerceAtLeast(1)
        val height = (frame.image.height * scale).roundToInt().coerceAtLeast(1)
        val x = (graphics.guiWidth() - width) / 2
        val y = (graphics.guiHeight() - height) / 2

        graphics.flush()
        RenderSystem.enableBlend()
        graphics.setColor(0.87f, 0.92f, 1f, alpha * 0.79f)
        try {
            graphics.blit(texture, x, y, width, height, 0f, 0f, frame.image.width, frame.image.height,
                frame.image.width, frame.image.height)
        } finally {
            graphics.setColor(1f, 1f, 1f, 1f)
            RenderSystem.disableBlend()
        }
    }

    private fun soften(image: NativeImage) {
        val width = image.width
        val height = image.height
        val xFade = feather(width)
        val yFade = feather(height)
        // Smooth the low-resolution pixels before tinting and feathering the memory.
        for (y in 0 until height) {
            var left = image.getPixelRGBA(0, y)
            var center = left
            for (x in 0 until width) {
                val right = if (x + 1 < width) image.getPixelRGBA(x + 1, y) else center
                blurPixels[y * width + x] = blurSample(left, center, right)
                left = center
                center = right
            }
        }
        for (y in 0 until height) {
            val above = (y - 1).coerceAtLeast(0) * width
            val row = y * width
            val below = (y + 1).coerceAtMost(height - 1) * width
            for (x in 0 until width) {
                val pixel = blurSample(blurPixels[above + x], blurPixels[row + x], blurPixels[below + x])
                val red = pixel and 255
                val green = pixel ushr 8 and 255
                val blue = pixel ushr 16 and 255
                val gray = (red * 54 + green * 183 + blue * 19) ushr 8
                val opacity = (255f * xFade[x] * yFade[y]).roundToInt()
                // NativeImage stores RGBA bytes in an ABGR integer.
                image.setPixelRGBA(x, y, (opacity shl 24) or
                    (((blue * 3 + gray) / 4) shl 16) or
                    (((green * 3 + gray) / 4) shl 8) or ((red * 3 + gray) / 4))
            }
        }
    }

    private fun blurSample(before: Int, center: Int, after: Int): Int {
        // The unused bytes leave room for each weighted channel sum to carry.
        val redBlueMask = 0x00ff00ff
        val redBlue = (before and redBlueMask) + 2 * (center and redBlueMask) + (after and redBlueMask)
        val green = (before and 0x0000ff00) + 2 * (center and 0x0000ff00) + (after and 0x0000ff00)
        return ((redBlue ushr 2) and redBlueMask) or ((green ushr 2) and 0x0000ff00)
    }

    private fun feather(size: Int) = FloatArray(size) { index ->
        smoothStep(minOf(index, size - 1 - index) / (size * 0.18f))
    }

    private fun clear(client: Minecraft) {
        frames.forEach { it.close(client) }
        frames.clear()
        transaction = null
        returning = false
        lastSample = 0L
        level = null
    }
}
