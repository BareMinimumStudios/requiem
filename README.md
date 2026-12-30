<p align="center" style="text-align: center;">
<img src="docs/assets/requiem-banner.png" alt="Requiem — A second chance among the stars" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/requiem-cinematics"><img src="docs/branding/modrinth.png" width="126" height="30" alt="Modrinth"></a>
<a style="display: inline-block; float: none;" href="https://www.curseforge.com/minecraft/mc-mods/requiem-cinematics"><img src="docs/branding/curseforge.png" width="145" height="30" alt="CurseForge"></a>
<a style="display: inline-block; float: none;" href="#configuration"><img src="docs/branding/guide.png" width="97" height="30" alt="Guide"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/requiem"><img src="docs/branding/source.png" width="108" height="30" alt="Source"></a>
<a style="display: inline-block; float: none;" href="https://discord.com/invite/pcRw79hwey"><img src="docs/branding/community.png" width="144" height="30" alt="Community"></a>
</div>

<p align="center" style="text-align: center;"><strong>Requiem 0.2.3 · Client and server<br>Minecraft 1.20.1 · 1.21.1 · 26.3 · 26.4 · 26.4.1<br>Fabric · Forge · NeoForge</strong></p>

# Requiem

Requiem replaces Minecraft’s death screen with **The Between**. After the last hit, the world falls quiet. An eye forms among the stars. Click through a conversation that remembers how you died and how long you stayed away.

<p align="center" style="text-align: center;">
<img src="docs/assets/gameplay/the-between.webp" decoding="async" alt="The player dodges a zombie and swings twice on a cherry-lined bridge before the world fades into stars." width="736" style="width: min(100%, 736px);">
</p>

**Lives are unlimited by default.** Choose to return and your last moments flicker past in reverse as the stars stretch into light. Choose to decide later and your choice survives reconnects and server restarts. Memories stay in RAM at low resolution. Requiem never writes them to disk.

[Watch all three fights with game audio (0.2.1, 40 FPS)](https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/three-paths.mp4) · [Mod page and previews](docs/MOD_PAGE.md) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/BareMinimumStudios/requiem/issues) · [Ko-fi](https://ko-fi.com/pokesmells)

## Decide what death costs

- **Unlimited** is the default. Return as often as you like, with the life counter hidden.
- **Limited** gives players a configurable number of lives.
- **Hardcore** makes the first qualifying death final.
- **Disabled** leaves the player on Minecraft's usual death flow.

Servers can decide which PvP, mob, and environmental deaths count, credit a recent attacker, and set exceptions by UUID or player name. Servers can also allow players to choose final death voluntarily. Final death asks for confirmation and can lead to Spectator, a dreamlike Limbo, or a dedicated-server ban.

## Make it fit your world

Change the dialogue, colors, particle density, timing, and sounds. Enable a first-join cinematic, turn off memories, or choose reduced motion, standard buttons, or muted cinematics. The dialogue can hint at your last moments without displaying a death message or naming your attacker.

## Installation

Install the same Requiem version and its dependencies on the client and server. Choose the JAR for your exact Minecraft version and loader. For example, a NeoForge server on 26.4.1 needs `Requiem-0.2.3+26.4.1-neoforge.jar`.

**New in 0.2.3** · Requiem now runs on Minecraft 1.20.1 with Fabric or Forge, and on 26.4 and 26.4.1 with Fabric or NeoForge. Both 26.4 versions include a fix for dedicated server startup. All six new builds passed [two-player tests](DEVELOPMENT.md#verified-locally) for resurrection, death filters, reconnects and Limbo.

| Loader | Required dependencies |
| --- | --- |
| Fabric | Fabric API, Fabric Language Kotlin, Fzzy Config |
| Forge or NeoForge | Kotlin for Forge, Fzzy Config |

Incapacitated 2.0.1 is optional on Minecraft 1.21.1. Requiem waits for an actual death before opening The Between. A successful revive leaves the player's lives alone. Give-up and overkill were checked on dedicated Fabric and NeoForge servers.

### Build versions

Use the Fzzy Config 0.7.7 build for your loader and Minecraft version. The 26.4 and 26.4.1 builds share the 26.4 version of Fzzy Config.

| Minecraft | Java | Fabric Loader / API | Fabric Language Kotlin | Forge or NeoForge | Kotlin for Forge |
| --- | --- | --- | --- | --- | --- |
| 1.20.1 | 17 | 0.20.1 / 0.92.12 | 1.13.7 | Forge 47.4.20 | 4.13.0 |
| 1.21.1 | 21 | 0.20.1 / 0.116.15 | 1.13.7 | NeoForge 21.1.267 | 5.11.0 |
| 26.3 | 25 | 0.19.5 / 0.167.0 | 1.14.2 | NeoForge 26.3.0.115 | 6.5.0 |
| 26.4 | 25 | 0.20.1 / 0.169.4 | 1.14.4 | NeoForge 26.4.0.34-beta | 6.7.0 |
| 26.4.1 | 25 | 0.20.1 / 0.170.1 | 1.14.4 | NeoForge 26.4.1.5-beta | 6.7.0 |

## Configuration

Settings live in `config/requiem_cinematics/settings.toml`. Edit the file with the game or server stopped. Server rules control lives and final outcomes, and players can adjust the presentation on their own clients.

- Set `mortality` and `defaultLives` for the server default. Changing the starting allocation preserves existing life records.
- In `playerOverrides`, use a UUID or case-insensitive username with a value such as `LIMITED:3`, `HARDCORE`, `UNLIMITED`, or `DISABLED`. UUIDs take priority.
- Set `playDecisionArrival` and `playDecisionDialogue` independently to control the arrival fade and dialogue before the choices. Adjust `decisionWorldFadeTicks`, `decisionArrivalPauseTicks`, and `decisionSkyFadeTicks` to tune the arrival.
- The Between can answer a randomized thought in a second color. Set `betweenVoice = "SILENT"` for the original inner monologue. Turn off `varyDecisionDialogue` for two pauses and the opening question.
- Use `showLivesRemaining` to display the balance, `showLastMoments` to control memories, and `firstJoinCinematic` to enable the arrival sequence.
- Set `permanentDeathPolicy` to `SPECTATOR`, `LIMBO` or `BAN`. A ban falls back to Spectator in a single-player or LAN world.

### Show The Between only for selected deaths

Set `onlyShowForEnabledCauses` on the server or in your single-player config. By default it is off, so the three death settings only control life deductions. Turn it on to use the same settings for the screen, even with unlimited lives.

For **player kills only**, edit these values in `config/requiem_cinematics/settings.toml`.

```toml
mortality = "UNLIMITED"
onlyShowForEnabledCauses = true
chargePlayerDeaths = true
chargeMobDeaths = false
chargeEnvironmentalDeaths = false
creditRecentAttacker = false
```

Enable any combination of the three causes. For mob kills only, leave just `chargeMobDeaths` on. For falls, drowning and other environmental deaths only, leave just `chargeEnvironmentalDeaths` on. With `creditRecentAttacker = true`, a fall after a hit can count as a player or mob kill.

Excluded deaths follow vanilla respawn rules without spending a life or recording a visit. With the filter enabled, turning all three causes off skips The Between for every new death. Existing decisions, first-join cinematics and final outcomes are unaffected.

### The Between remembers

<p align="center" style="text-align: center;">
<img src="docs/assets/gameplay/eye.webp" loading="lazy" decoding="async" alt="The eye answers a memory of the fight, then fades as the choices appear." width="736" style="width: min(100%, 736px);">
</p>

Keep the server and clients on the same version. The server owns visit history. Each pending choice keeps a single context and variation. Reconnecting or choosing later does not reroll the line. The encounter can reflect a quick return, a long life, a new record, returning from Limbo or an earlier voluntary final death. The last life and final death take priority.

| Setting | What it does |
| --- | --- |
| `rememberVisits` | Server setting. Defaults to true. Turning it off clears a player’s history on their next qualifying death. |
| `quickReturnSeconds`, `longLifeDays` | By default, under 120 seconds counts as a quick return. Three Minecraft days of survival counts as a long absence. Uses the vanilla time-since-death statistic. |
| `betweenVoice`, `replyChance` | Choose `MIXED`, `GENTLE`, `WRY`, `MYSTERIOUS` or `SILENT`. Chance is a percentage, default 100. |
| `deathReflections` | After the first reply, add one more thought and response about the last sensation before death. Disable this for the shorter exchange. |
| `textColor`, `betweenColor`, `lifeHints` | Set the two speaker colors. Disable hints to avoid last-life warnings. The numeric counter is separate. |
| `skyQuality` | `HIGH` adds a second cloud layer. `STANDARD` simplifies it. `LIGHT` uses the gradient and particles without the nebula shader. |
| `eyeConstellation`, `eyeChance`, `eyeSize`, `eyeBlink` | Enable the eye, choose a percentage of replies (default 60), scale it from 0.4 to 2 and toggle blinking. |
| `auroraStrength`, `skyResponse`, `bloomStrength` | Control the ribbons, the lavender response and the pixel glow. Zero disables each effect. |
| `skyDrift`, `dustCount`, `cursorGravity`, `constellationFrequency` | Tune the movement, particle density, cursor pull and passing constellations. |
| `finalColor`, `limboColor`, `wakeColor` | Choose colors for Spectator, Limbo and waking up. |
| `lowFlash`, `reducedMotion`, `plainInterface` | Reduce animation and disable fast recall, or use a simple screen. |
| `betweenAmbience`, `ambienceVolume`, `ambienceFadeTicks` | Choose a looping sound, adjust the gain from 0 to 1 and set the fade from 6 to 120 ticks. Zero volume silences the loop. |
| Sound settings | Set `voiceVolume`, `droneVolume`, `limboVolume`, `finalDeathVolume` and `wakeVolume` between 0 and 1. Sound IDs use the corresponding `Sound` suffix. Enable `vanillaChimes` to hear the older amethyst cues. |

Resource packs can replace [the dialogue](src/main/resources/assets/requiem_cinematics/lang/en_us.json) at `assets/requiem_cinematics/lang/en_us.json`. Each context has four paired thoughts and twelve responses. For example, `requiem_cinematics.dialogue.soon.thought.1` pairs with `soon.reply.1`, `soon.reply.5` and `soon.reply.9` under the same prefix, for gentle, wry and mysterious replies respectively. Keep the number paired when translating. Each of the 15 death situations has four follow-ups. Match `requiem_cinematics.echo.water.thought.0` with `requiem_cinematics.echo.water.reply.0`, for example. A player pushed off a cliff can remember falling even when the server charges a PvP death. No death message or attacker name appears. A custom `disorientedText` replaces the randomized opening. The original silent monologue uses the settings below.

| Dialogue setting | Default question |
| --- | --- |
| `thoughtPlaceText` | What is this place? |
| `thoughtAliveText` | Am I still here? |
| `thoughtHereText` | How long have I been here? |

## Reconnecting

| When you disconnect | What happens when you rejoin |
| --- | --- |
| While a decision is pending | The same decision is waiting. You keep the same life balance, even after a server restart. |
| During the flight back | Once the server has accepted your return, you return directly to gameplay without replaying the flight. |
| In Limbo | You return to Limbo until you wake up in a private world or an operator releases you. |

## Leaving Limbo

In a private single-player world, click **Wake up** to return without cheats. You keep any lives you had left. If you ran out in Limited mode, you get one life. In a vanilla Hardcore world the button says **Spectate** and keeps you in Spectator mode. Set `allowSoloLimboWake = false` to require operator intervention.

On a dedicated server or in a world open to LAN, an operator can run `/requiem release <online player> <lives>`. The player must be online and the life count must be at least 1. For example, `/requiem release Alex 4` wakes Alex and sets their balance to four lives in Limited mode. As the stars fade, the sounds of the world return.

A LAN host can also save and reopen the world privately to use **Wake up**.

To reverse a Requiem ban on a dedicated server, an admin must first run `/requiem release-banned <uuid> <lives>` while the player is offline, then `/pardon <name>`. Use a life count of at least 1. The first command clears only Requiem’s saved outcome. Check the UUID in `banned-players.json`.

## Build from source

Run `gradlew.bat build` on Windows or `sh gradlew build` for the default 1.21.1 build. Choose another version with `"-PminecraftTarget=26.4.1"`, for example. Install Python 3.11+ and the matching JDKs listed in the [development and verification notes](DEVELOPMENT.md). Both loader JARs appear in `build/<minecraft>/libs/`.

To test and stage all ten builds in PowerShell 7, run `./scripts/build-release.ps1 -GameVersion all`. The [release guide](docs/RELEASE.md) covers checksums, release notes and publishing.

Requiem uses the internal mod ID `requiem_cinematics`.

[The Bare Minimum License v1.1](LICENSE) applies to the project.
