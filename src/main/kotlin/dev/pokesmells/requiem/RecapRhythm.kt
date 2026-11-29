package dev.pokesmells.requiem

internal fun recapPosition(progress: Float): Float {
    val time = progress.coerceIn(0f, 1f)
    if (time <= 0.08f) return 0f
    val elapsed = (time - 0.08f) / 0.92f
    // Hold the last memory, then advance more quickly as the scene recedes.
    return elapsed * (0.30f + 0.70f * elapsed * elapsed)
}
