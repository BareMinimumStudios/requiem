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

<p align="center" style="text-align: center;"><strong>Minecraft 1.21.1 &amp; 26.3 · Fabric + NeoForge · Client &amp; Server</strong></p>

# Requiem

*Where… am I?*

Requiem replaces Minecraft’s death screen with **The Between**. Stars drift around your cursor as you click through a short dialogue. Choose to return and your last moments play backwards, fading into the distance as you fall back into first person. Choose to decide later and the question waits for you across reconnects and server restarts.

<p align="center" style="text-align: center;">
<img src="docs/assets/gameplay/the-between.webp" decoding="async" alt="The stars drift around the cursor as a question gives way to the choices in The Between." width="736" style="width: min(100%, 736px);">
</p>

By default, you can return as often as you like. The preview also shows the optional final death choice. Memories stay in RAM at low resolution for a soft, fleeting look. Requiem never writes them to disk.

[Watch all three paths with sound](https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/three-paths.mp4) · [Mod page and previews](docs/MOD_PAGE.md) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/BareMinimumStudios/requiem/issues) · [Ko-fi](https://ko-fi.com/pokesmells)

## Decide what death costs

- **Unlimited** is the default. Return as often as you like, with the life counter hidden.
- **Limited** gives players a configurable number of lives.
- **Hardcore** makes the first qualifying death final.
- **Disabled** leaves the player on Minecraft's usual death flow.

Servers can decide which PvP, mob, and environmental deaths count, credit a recent attacker, and set exceptions by UUID or player name. Pending decisions survive disconnects and server restarts. Servers can also allow players to choose final death voluntarily. Final death asks for confirmation and can lead to Spectator, a dreamlike Limbo, or a dedicated-server ban.

## Make it fit your world

Change the dialogue, colors, particle density, timing, and sounds. Enable a first-join cinematic, turn off memories, or choose reduced motion, standard buttons, or muted cinematics. The death scene leaves the death reason out.

## Installation

Use the matching Requiem build on the client and server. Minecraft 1.21.1 uses Java 21, and Minecraft 26.3 uses Java 25.

| Loader | Required dependencies |
| --- | --- |
| Fabric | Fabric API, Fabric Language Kotlin, Fzzy Config |
| NeoForge | Kotlin for Forge, Fzzy Config |

Incapacitated 2.0.1 is optional on Minecraft 1.21.1. Requiem waits for an actual death before opening The Between. A successful revive leaves the player's lives alone. Give-up and overkill were checked on dedicated Fabric and NeoForge servers.

### Minecraft 1.21.1 dependencies

| Component | Fabric | NeoForge |
| --- | --- | --- |
| Loader | 0.20.1 | 21.1.267 |
| Fzzy Config | 0.7.7+1.21 | 0.7.7+1.21+neoforge |
| Kotlin runtime | Fabric Language Kotlin 1.13.7+kotlin.2.2.21 | Kotlin for Forge 5.11.0 |
| Fabric API | 0.116.15 | — |

## Configuration

Settings live in `config/requiem_cinematics/settings.toml`. Edit the file with the game or server stopped. Server rules control lives and final outcomes, and players can adjust the presentation on their own clients.

- Set `mortality` and `defaultLives` for the server default. Changing the starting allocation preserves existing life records.
- In `playerOverrides`, use a UUID or case-insensitive username with a value such as `LIMITED:3`, `HARDCORE`, `UNLIMITED`, or `DISABLED`. UUIDs take priority.
- Set `playDecisionArrival` and `playDecisionDialogue` independently to control the arrival fade and dialogue before the choices. Adjust `decisionWorldFadeTicks`, `decisionArrivalPauseTicks`, and `decisionSkyFadeTicks` to tune the arrival.
- Set `disorientedText` for the opening question. With `varyDecisionDialogue` enabled, Requiem follows it with one of the questions below. Leave an override blank to use your language pack. Turn variation off for two pauses followed by the opening question.
- Use `showLivesRemaining` to display the balance, `showLastMoments` to control memories, and `firstJoinCinematic` to enable the arrival sequence.
- Use `/requiem release <online player> <lives>` to release a player from Limbo and set their limited-mode allocation. On an integrated server, the ban policy falls back to Spectator.

| Dialogue setting | Default question |
| --- | --- |
| `thoughtPlaceText` | What is this place? |
| `thoughtAliveText` | Am I still here? |
| `thoughtHereText` | How long have I been here? |

## Leaving Limbo

In a private single-player world, click **Wake up** to return without cheats. You keep any lives you had left. If you ran out in Limited mode, you get one life. In a vanilla Hardcore world the button says **Spectate** and keeps you in Spectator mode. Set `allowSoloLimboWake = false` to require operator intervention.

While a world is open to LAN, an operator can use `/requiem release <online player> <lives>`. The host can also save and reopen the world privately to use the solo button. Dedicated servers always require an operator.

To reverse a Requiem ban on a dedicated server, an admin must first run `/requiem release-banned <uuid> <lives>` while the player is offline, then `/pardon <name>`. The first command clears only Requiem’s saved outcome. Check the UUID in `banned-players.json`.

## Build from source

Run `gradlew.bat build` on Windows or `./gradlew build` with Java 21. Pass `-PminecraftTarget=26.3` with Java 25 for the newer target. The loader JARs are written to `build/libs`. See the [development and verification notes](DEVELOPMENT.md) for test coverage and Incapacitated test setup.

Requiem uses the internal mod ID `requiem_cinematics`.

[The Bare Minimum License v1.1](LICENSE) applies to the project.
