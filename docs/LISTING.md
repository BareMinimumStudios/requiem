# Requiem

<p align="center">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/requiem-banner.png" alt="Requiem pixel lettering beside a faceted eye and three shards over in-game lightspeed trails" width="1080">
</p>

<p align="center" style="text-align: center;">
<a href="https://modrinth.com/mod/requiem-cinematics"><img src="https://img.shields.io/badge/Modrinth-133329?logo=modrinth&amp;logoColor=8CFFCF&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/requiem-cinematics"><img src="https://img.shields.io/badge/CurseForge-39232B?logo=curseforge&amp;logoColor=FFA880&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/requiem"><img src="https://img.shields.io/badge/Source-242B49?logo=github&amp;logoColor=EAF0FF&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
<a href="https://github.com/BareMinimumStudios/requiem/issues"><img src="https://img.shields.io/github/issues-raw/BareMinimumStudios/requiem?label=Issues&amp;style=for-the-badge&amp;labelColor=242B49&amp;color=364775" alt="Issues" height="28"></a>
<a href="https://github.com/BareMinimumStudios/requiem/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/requiem?style=for-the-badge&amp;labelColor=242B49&amp;color=364775" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/requiem"><img src="https://img.shields.io/github/stars/BareMinimumStudios/requiem?style=for-the-badge&amp;labelColor=242B49&amp;color=364775" alt="Stars" height="28"></a>
</p>

<p align="center" style="text-align: center;"><strong>Minecraft 1.21.1 and 26.3 · Fabric + NeoForge</strong></p>

*Where… am I?*

The forest fades. Stars drift around your cursor. In **The Between**, you can take a moment before deciding whether to return. Click through the questions at your own pace, or leave the decision for another day. It’ll be waiting when you reconnect, even after a server restart.

<p align="center">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/the-between.webp" alt="A forest fades into a shifting starfield as the dialogue gives way to three choices." width="736">
</p>

<p align="center"><a href="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/three-paths.mp4">Watch all three paths with in-game audio · 2 min 53 sec · MP4</a></p>

## Return to the world

Your last moments play in reverse. The memories flicker faster and shrink into the distance as the stars stretch into lightspeed. The world comes back into earshot, then into view.

<p align="center">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/resurrection.webp" alt="Fading memories recede into lightspeed before the camera settles among trees in first person." width="736">
</p>

## When a life ends

Final death takes a second click to confirm. Your world’s rules decide what follows.

**Spectator** lets you rise above the trees and keep watching the world.

<p align="center">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/spectator.webp" alt="The stars fade after confirmation and the camera floats above the forest at sunset." width="736">
</p>

**Limbo** holds you in a quieter sky. In multiplayer, an operator can guide you back. In a private world, choose **Wake up** to return on your own. Vanilla Hardcore offers **Spectate**.

<p align="center">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/limbo.webp" alt="The player enters Limbo and wakes up in the forest after an operator releases them." width="736">
</p>

Dedicated servers can also choose a ban as the final outcome.

## Make it yours

- **Lives** are unlimited and hidden by default. Choose Limited, Hardcore, or Disabled, with exceptions by UUID or username.
- **Death rules** let you count PvP, mob, and environmental deaths separately.
- **Presentation** includes custom dialogue, sounds, colors, and an optional first-join cinematic. Skip the fade or the dialogue independently.
- **Memories** stay in memory at low resolution. Turn them off, reduce motion, mute cinematics, or switch to standard buttons.

## Installation

Install the matching Requiem build on each client and on the server for multiplayer. Minecraft 1.21.1 uses Java 21, and Minecraft 26.3 uses Java 25.

| Loader | Required dependencies |
| --- | --- |
| Fabric | Fabric API, Fabric Language Kotlin, Fzzy Config |
| NeoForge | Kotlin for Forge, Fzzy Config |

**Incapacitated 2.0.1** is optional on Minecraft 1.21.1. A successful revive does not spend a life. Give-up and overkill were tested on dedicated servers with both loaders.

## Links and support

[Configuration and documentation](https://github.com/BareMinimumStudios/requiem/blob/main/README.md) · [Report an issue](https://github.com/BareMinimumStudios/requiem/issues/new) · [Discord](https://discord.gg/pcRw79hwey) · [Ko-fi](https://ko-fi.com/pokesmells)

## Changelog

All notable changes to Requiem are documented here. This project follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

### [Unreleased]

### [0.1.4] - 2026-12-21

#### Added

- Private world owners can leave Limbo without cheats. Wake up with at least one limited life, or spectate in vanilla Hardcore. Set `allowSoloLimboWake` to false to require an operator.
- Dedicated server admins can clear an offline Requiem ban with `/requiem release-banned <uuid> <lives>` before using Minecraft’s `/pardon <name>`.

#### Fixed

- Each of the three questions after “Where… am I?” now has its own text setting, including “How long have I been here?” ([#1](https://github.com/BareMinimumStudios/requiem/issues/1)). Leave an override blank to use the translation from your language pack.
- The arrival fade now works when dialogue is off. Disable both options to go straight to the choices.

#### Changed

- Reuse the starfield layout across screens and the soft edges of captured memories until the frame dimensions change.
- Updated the Gradle wrapper to 9.9.4.

### [0.1.3] - 2026-11-29

#### Added

- Minecraft 26.3 targets for Fabric and NeoForge, including migration for existing Requiem mortality data.
- Configurable fade to black, arrival pause, and fade into The Between. Arrival and click-through dialogue can be disabled independently.
- Configurable arrival and decision cues for The Between.

#### Changed

- Updated Requiem to the Bare Minimum License v1.1.
- Held the first memories longer, then sped up their flicker and retreat into lightspeed.
- Slowed the nebula shimmer and smoothed the transition from the decision screen into lightspeed.
- Faded world sounds and music to silence in The Between and raised the bundled resurrection cue.

#### Fixed

- Fixed a Minecraft 26.3 crash when resurrection first displays a captured memory.
- Removed hard square seams in the Minecraft 26.3 nebula while retaining the pixel stars.
- Deferred initialization of the Minecraft 26.3 nebula shader until it is first drawn.

### [0.1.2] - 2026-11-29

#### Changed

- Scale memory captures before GPU readback while keeping the 128-pixel limit and soft edges.
- Scope resurrection and final-death handoffs to the matching death transaction.

#### Fixed

- Skip failed memory captures so they do not interrupt rendering.
- Reset cinematic audio and restore world volume on disconnect.

### [0.1.1] - 2026-11-27

#### Changed

- Reduced per-frame work in the starfield by reusing trail coordinates and skipping pointer-distance calculations for stars outside the pointer's reach.
- Build scripts now stage stable Minecraft 1.21.1 releases and generate platform release notes from this changelog.

### [0.1.0] - 2026-11-27

#### Added

- The Between, with reverse-played memories, starlit resurrection, and a gradual return to first-person gameplay.
- Unlimited, Limited, Hardcore, and Disabled mortality modes, with per-player overrides and configurable death attribution.
- Death decisions that survive reconnects and server restarts, plus Spectator, Limbo, and dedicated-server ban outcomes.
- Configurable dialogue, effects, sounds, and accessibility options, with optional Incapacitated 2.0.1 compatibility.
- Fabric and NeoForge support for Minecraft 1.21.1 on Java 21.

[Unreleased]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.4...HEAD
[0.1.4]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/BareMinimumStudios/requiem/releases/tag/v0.1.0

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="1080"></a>
</p>

Use code **`bareminimum`** to get **25% off your first month**!
