package dev.pokesmells.requiem

import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.logging.LogUtils
import com.mojang.renderpearl.api.GpuFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.Screenshot
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import java.util.UUID
import kotlin.math.roundToInt

internal object RequiemRecap {
    private const val MAX_FRAMES = 12
    private const val MAX_EDGE = 128
    private const val SAMPLE_NS = 850_000_000L
    private const val MAX_AGE_NS = 12_000_000_000L

    private class Frame(val image: NativeImage, val time: Long) {
        var texture: Identifier? = null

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
    private var inFlight = false
    private var generation = 0
    private var textureId = 0L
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
            if (!inFlight) {
                captureTarget?.destroyBuffers()
                captureTarget = null
            }
            captureFailed = false
        } else if (returning && client.gui.screen() !is BetweenScreen) {
            clear(client)
        }
        connection = client.connection
    }

    fun capture(client: Minecraft) {
        val world = client.level ?: return
        val player = client.player ?: return
        if (connection == null || transaction != null || !enabled() || client.gui.screen() != null ||
            client.gui.overlay() != null || !player.isAlive || player.isSpectator || !client.options.cameraType.isFirstPerson
        ) return

        if (level !== world) {
            clear(client)
            level = world
        }
        val now = System.nanoTime()
        if (now - lastSample < SAMPLE_NS) return
        lastSample = now
        if (inFlight) return
        val source = client.gameRenderer.mainRenderTarget()
        if (source.colorTexture == null) return
        if (source.width <= 0 || source.height <= 0) return
        val ratio = minOf(1.0, MAX_EDGE.toDouble() / maxOf(source.width, source.height))
        val width = (source.width * ratio).roundToInt().coerceAtLeast(1)
        val height = (source.height * ratio).roundToInt().coerceAtLeast(1)
        val epoch = generation
        inFlight = true
        try {
            val existing = captureTarget
            val target = if (existing != null && existing.width == width && existing.height == height) existing else {
                captureTarget = null
                existing?.destroyBuffers()
                TextureTarget("Requiem memory", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT).also { captureTarget = it }
            }
            source.blitAndBlendToTexture(checkNotNull(target.colorTextureView), checkNotNull(target.depthTextureView))
            Screenshot.takeScreenshot(target) { image ->
                inFlight = false
                if (epoch != generation || connection !== client.connection || !enabled()) {
                    image.close()
                } else {
                    try {
                        soften(image)
                        if (frames.size == MAX_FRAMES) frames.removeFirst().close(client)
                        frames.addLast(Frame(image, now))
                        captureFailed = false
                    } catch (failure: RuntimeException) {
                        image.close()
                        captureFailure(failure)
                    }
                }
            }
        } catch (failure: RuntimeException) {
            inFlight = false
            captureFailure(failure)
        }
    }

    private fun captureFailure(failure: RuntimeException) {
        if (!captureFailed) logger.warn("Could not capture a Requiem memory frame", failure)
        captureFailed = true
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

    fun render(graphics: GuiGraphicsExtractor, id: UUID, clock: Float, revealStart: Int) {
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
        val phase = (cursor - position).coerceIn(0f, 1f)
        val rush = smoothStep((progress - 0.37f) / 0.60f)
        val flicker = 1f - smoothStep(phase / 0.33f)
        val visibility = smoothStep(progress / 0.025f) *
            (1f - smoothStep((progress - 0.78f) / 0.22f)) * (1f - 0.53f * rush * flicker)
        val depth = (1f - 0.10f * progress) * (1f - 0.78f * rush)
        drawMemory(graphics, client, frames[frames.lastIndex - position], depth, visibility)
    }

    private fun drawMemory(graphics: GuiGraphicsExtractor, client: Minecraft, frame: Frame, depth: Float, alpha: Float) {
        if (alpha < 0.01f) return
        val texture = frame.texture ?: id("recap/\${textureId++}").also {
            client.textureManager.register(it, DynamicTexture({ "Requiem memory" }, frame.image))
            frame.texture = it
        }
        val scale = depth * minOf(graphics.guiWidth() * 0.72f / frame.image.width,
            graphics.guiHeight() * 0.60f / frame.image.height)
        val width = (frame.image.width * scale).roundToInt().coerceAtLeast(1)
        val height = (frame.image.height * scale).roundToInt().coerceAtLeast(1)
        val x = (graphics.guiWidth() - width) / 2
        val y = (graphics.guiHeight() - height) / 2

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, width, height,
            frame.image.width, frame.image.height, frame.image.width, frame.image.height, tinted(0xDEEFFF, alpha * 0.90f))
    }

    private fun soften(image: NativeImage) {
        val width = image.width
        val height = image.height
        val xFade = feather(width)
        val yFade = feather(height)
        // Smooth the low-resolution pixels before tinting and feathering the memory.
        for (y in 0 until height) {
            var left = image.getPixel(0, y)
            var center = left
            for (x in 0 until width) {
                val right = if (x + 1 < width) image.getPixel(x + 1, y) else center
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
                val red = pixel ushr 16 and 255
                val green = pixel ushr 8 and 255
                val blue = pixel and 255
                val gray = (red * 54 + green * 183 + blue * 19) ushr 8
                val opacity = (255f * xFade[x] * yFade[y]).roundToInt()
                // NativeImage exposes packed ARGB here.
                image.setPixel(x, y, (opacity shl 24) or
                    (((red * 3 + gray) / 4) shl 16) or
                    (((green * 3 + gray) / 4) shl 8) or ((blue * 3 + gray) / 4))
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
        generation++
        frames.forEach { it.close(client) }
        frames.clear()
        transaction = null
        returning = false
        lastSample = 0L
        level = null
    }
}
