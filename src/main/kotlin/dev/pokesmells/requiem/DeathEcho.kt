package dev.pokesmells.requiem

/** A sensory memory for dialogue. Never used to charge a life or name an attacker. */
enum class DeathEcho {
    FALL, WATER, FIRE, LAVA, VOID, FROST, HUNGER, CRUSH, BLAST, STORM, MAGIC, ARROW, DUEL, HUNT, FAINT;

    companion object {
        fun of(messageId: String, cause: DeathCause): DeathEcho = when (messageId) {
            "fall", "stalagmite", "flyIntoWall" -> FALL
            "drown" -> WATER
            "inFire", "onFire", "hotFloor", "campfire", "fireball", "onFire.item" -> FIRE
            "lava" -> LAVA
            "outOfWorld", "fellOutOfWorld", "outsideBorder" -> VOID
            "freeze" -> FROST
            "starve" -> HUNGER
            "inWall", "cramming", "fallingBlock", "anvil", "fallingStalactite" -> CRUSH
            "explosion", "explosion.player", "badRespawnPoint", "fireworks" -> BLAST
            "lightningBolt" -> STORM
            "magic", "indirectMagic", "wither", "witherSkull", "dragonBreath", "sonic_boom" -> MAGIC
            "arrow", "trident", "mob_projectile" -> ARROW
            else -> when (cause) {
                DeathCause.PLAYER -> DUEL
                DeathCause.MOB -> HUNT
                DeathCause.ENVIRONMENT -> FAINT
            }
        }
    }
}
