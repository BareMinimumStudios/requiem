package dev.pokesmells.requiem

internal data class DecisionArrival(val worldFade: Int, val pause: Int, val skyFade: Int) {
    private val skyStart = worldFade + pause
    val duration = skyStart + skyFade

    fun blackout(clock: Float): Float = if (worldFade == 0) 1f else smoothStep(clock / worldFade)

    fun stars(clock: Float): Float =
        smoothStep((clock - skyStart) / skyFade)
}
