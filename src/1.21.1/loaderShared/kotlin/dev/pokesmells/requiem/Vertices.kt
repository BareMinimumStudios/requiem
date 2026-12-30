package dev.pokesmells.requiem

import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexFormat
import org.joml.Matrix4f

internal fun VertexConsumer.trailVertex(pose: Matrix4f, x: Float, y: Float, color: Int) {
    addVertex(pose, x, y, 0f).setColor(color)
}

internal fun drawSkyQuad(pose: Matrix4f, width: Float, height: Float) {
    val buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION)
    buffer.addVertex(pose, 0f, height, 0f)
    buffer.addVertex(pose, width, height, 0f)
    buffer.addVertex(pose, width, 0f, 0f)
    buffer.addVertex(pose, 0f, 0f, 0f)
    BufferUploader.drawWithShader(buffer.buildOrThrow())
}
