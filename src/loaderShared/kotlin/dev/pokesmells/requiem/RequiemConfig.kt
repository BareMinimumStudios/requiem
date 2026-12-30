package dev.pokesmells.requiem

import me.fzzyhmstrs.fzzy_config.annotations.NonSync
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import java.util.Locale

const val MOD_ID = "requiem_cinematics"

class RequiemConfig : Config(id("settings")) {
    var mortality = MortalityMode.UNLIMITED
    var defaultLives = 3
    var chargePlayerDeaths = true
    var chargeMobDeaths = true
    var chargeEnvironmentalDeaths = true
    var onlyShowForEnabledCauses = false
    var creditRecentAttacker = true
    var allowVoluntaryFinalDeath = false
    var allowSoloLimboWake = true
    var allowDeferredDecision = true
    var permanentDeathPolicy = FinalPolicy.SPECTATOR
    var respawn = RespawnMode.MANUAL
    var automaticDelaySeconds = 5
    var playerOverrides = ValidatedStringMap(emptyMap(), ValidatedString(), ValidatedString())
    var firstJoinCinematic = false
    var rememberVisits = true
    var quickReturnSeconds = 120
    var longLifeDays = 3

    @NonSync var betweenVoice = Voice.MIXED
    @NonSync var replyChance = 100
    @NonSync var deathReflections = true
    @NonSync var betweenColor = 0xD6BDFF
    @NonSync var lifeHints = true
    @NonSync var skyQuality = SkyQuality.HIGH
    @NonSync var lowFlash = false
    @NonSync var eyeConstellation = true
    @NonSync var eyeChance = 60
    @NonSync var eyeSize = 1.0
    @NonSync var eyeBlink = true
    @NonSync var constellationFrequency = 1.0
    @NonSync var dustCount = 32
    @NonSync var auroraStrength = 0.65
    @NonSync var bloomStrength = 0.8
    @NonSync var skyResponse = 0.7
    @NonSync var cursorGravity = 1.0
    @NonSync var skyDrift = 1.0
    @NonSync var finalColor = 0xF4C788
    @NonSync var limboColor = 0x70B9B8
    @NonSync var wakeColor = 0xFFD7AF
    @NonSync var voiceSound = "requiem_cinematics:voice"
    @NonSync var voiceVolume = 0.46
    @NonSync var betweenAmbience = "requiem_cinematics:stillness"
    @NonSync var ambienceVolume = 0.44
    @NonSync var ambienceFadeTicks = 58
    @NonSync var droneSound = "requiem_cinematics:deep"
    @NonSync var droneVolume = 0.30
    @NonSync var wakeSound = "requiem_cinematics:wake"
    @NonSync var wakeVolume = 0.35
    @NonSync var limboVolume = 0.18
    @NonSync var finalDeathVolume = 0.22

    @NonSync var playCinematics = true
    @NonSync var reducedMotion = false
    @NonSync var muteCinematics = false
    @NonSync var plainInterface = false
    @NonSync var showLivesRemaining = false
    @NonSync var showLastMoments = true
    @NonSync var title = "The Between"
    @NonSync var playDecisionDialogue = true
    @NonSync var playDecisionArrival = true
    @NonSync var decisionWorldFadeTicks = 12
    @NonSync var decisionArrivalPauseTicks = 8
    @NonSync var decisionSkyFadeTicks = 18
    @NonSync var varyDecisionDialogue = true
    @NonSync var etherealSky = true
    @NonSync var cursorStarDrift = true
    @NonSync var disorientedText = "Where… am I?"
    @NonSync var thoughtPlaceText = ""
    @NonSync var thoughtAliveText = ""
    @NonSync var thoughtHereText = ""
    @NonSync var subtitle = "What will you do?"
    @NonSync var returnText = "Will you return to existence?"
    @NonSync var finalText = "Will you embrace eternity?"
    @NonSync var deferText = "Would you rather decide later?"
    @NonSync var skyColor = 0x14152D
    @NonSync var starColor = 0xA9BBFF
    @NonSync var accentColor = 0x819BEF
    @NonSync var textColor = 0xEFF3FF
    @NonSync var titleScale = 1.5
    @NonSync var starCount = 320
    @NonSync var colorfulStars = true
    @NonSync var twinkleHoldTicks = 20
    @NonSync var warpTicks = 580
    @NonSync var revealTicks = 52
    @NonSync var spectatorRevealTicks = 42
    @NonSync var finalDeathThought = "The stars remain."
    @NonSync var limboText = "You are here, between breaths."
    @NonSync var limboWakeTicks = 54
    @NonSync var vanillaChimes = false
    @NonSync var limboSound = "minecraft:block.amethyst_block.chime"
    @NonSync var finalDeathSound = "minecraft:block.amethyst_block.resonate"
    @NonSync var cameraSettle = true
    @NonSync var buttonHoverSound = "requiem_cinematics:button_hover"
    @NonSync var buttonHoverVolume = 0.24
    @NonSync var buttonClickSound = "requiem_cinematics:button_click"
    @NonSync var buttonClickVolume = 0.36
    @NonSync var warpSound = "requiem_cinematics:warp"
    @NonSync var warpVolume = 0.82
    @NonSync var warpStartPitch = 0.88
    @NonSync var warpPeakPitch = 1.12
    @NonSync var warpTailTicks = 28
    @NonSync var crossfadeWorldAudio = true
    @NonSync var warpWorldVolume = 0.0

    @NonSync var arrivalSound = "requiem_cinematics:arrival"
    @NonSync var arrivalVolume = 0.82
    @NonSync var decisionPromptSound = "requiem_cinematics:decision_prompt"
    @NonSync var decisionPromptVolume = 0.68
    @NonSync var deathSound = "minecraft:block.amethyst_block.resonate"
    @NonSync var returnSound = "minecraft:block.amethyst_block.chime"

    fun rules(): MortalityRules {
        val overrides = playerOverrides.get().mapNotNull { (key, value) ->
            val parts = value.trim().split(':', limit = 2)
            val mode = MortalityMode.entries.find { it.name.equals(parts[0], ignoreCase = true) }
                ?: return@mapNotNull null
            val lives = parts.getOrNull(1)?.toIntOrNull() ?: defaultLives
            key.trim().lowercase(Locale.ROOT) to PlayerOverride(mode, lives)
        }.toMap()
        return MortalityRules(
            mortality, defaultLives, buildSet {
                if (chargePlayerDeaths) add(DeathCause.PLAYER)
                if (chargeMobDeaths) add(DeathCause.MOB)
                if (chargeEnvironmentalDeaths) add(DeathCause.ENVIRONMENT)
            }, allowVoluntaryFinalDeath, allowDeferredDecision, permanentDeathPolicy,
            respawn, automaticDelaySeconds, overrides,
            onlyShowForEnabledCauses = onlyShowForEnabledCauses,
        )
    }
}

object RequiemSettings {
    val config: RequiemConfig by lazy { ConfigApi.registerAndLoadConfig(::RequiemConfig) }
}
