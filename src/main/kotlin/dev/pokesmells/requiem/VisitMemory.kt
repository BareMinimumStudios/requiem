package dev.pokesmells.requiem

import java.util.UUID

enum class Encounter { FIRST, FAMILIAR, SOON, LONG, RECORD, LIMBO, REFUSED, LAST, FINAL }
enum class Voice { MIXED, GENTLE, WRY, MYSTERIOUS, SILENT }
enum class SkyQuality { LIGHT, STANDARD, HIGH }

/** Only the current encounter and variation cross the wire. No timestamps or player text. */
data class VisitMemory(
    val visits: Int = 0,
    val longest: Int = 0,
    val lifetime: Int = 0,
    val refused: Boolean = false,
    val escaped: Boolean = false,
    val encounter: Encounter = Encounter.FIRST,
    val variation: Int = 0,
    val previous: Int = -1,
) {
    fun arrive(id: UUID, lives: Int?, ticks: Int, soon: Int, long: Int): VisitMemory {
        val lived = ticks.coerceAtLeast(0)
        val scene = when {
            lives == 0 -> Encounter.FINAL
            lives == 1 -> Encounter.LAST
            visits == 0 -> Encounter.FIRST
            escaped -> Encounter.LIMBO
            refused -> Encounter.REFUSED
            lived < soon -> Encounter.SOON
            lived >= long && lived > longest -> Encounter.RECORD
            lived >= long -> Encounter.LONG
            else -> Encounter.FAMILIAR
        }
        // Three voices, four pairs each. Avoid the last two pairs even with a fixed voice.
        val hash = id.hashCode()
        val allowed = (0..3).filter { visits == 0 || it != variation % 4 && it != previous % 4 }
        val index = allowed[Math.floorMod(hash, allowed.size)] + 4 * Math.floorMod(hash / 4, 3)
        return VisitMemory(visits + 1, maxOf(longest, lived), lived, encounter = scene,
            variation = index, previous = if (visits == 0) -1 else variation)
    }
}
