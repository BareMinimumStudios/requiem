package dev.pokesmells.requiem

import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexFormat
import org.joml.Matrix4f

internal fun VertexConsumer.trailVertex(pose: Matrix4f, x: Float, y: Float, color: Int) {
    vertex(pose, x, y, 0f).color(color).endVertex()
}

internal fun drawSkyQuad(pose: Matrix4f, width: Float, height: Float) {
    val buffer = Tesselator.getInstance().builder
    buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION)
    buffer.vertex(pose, 0f, height, 0f).endVertex()
    buffer.vertex(pose, width, height, 0f).endVertex()
    buffer.vertex(pose, width, 0f, 0f).endVertex()
    buffer.vertex(pose, 0f, 0f, 0f).endVertex()
    BufferUploader.drawWithShader(buffer.end())
}
