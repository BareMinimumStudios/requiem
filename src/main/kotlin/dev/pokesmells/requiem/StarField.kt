package dev.pokesmells.requiem

import kotlin.random.Random

internal object StarField {
    data class Layer(val brightness: Float, val size: Int)
    data class Star(val x: Float, val y: Float, val phase: Float, val rate: Float)

    val layers = listOf(Layer(0.63f, 1), Layer(0.82f, 1), Layer(0.98f, 2))
    val stars = Random(2871).let { random ->
        List(1800) {
            Star((random.nextFloat() - 0.5f) * 2.15f, (random.nextFloat() - 0.5f) * 2.15f,
                random.nextFloat(), 0.08f + random.nextFloat() * 0.13f)
        }
    }
}
