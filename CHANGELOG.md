# Changelog

All notable changes to Requiem are documented here. This project follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.2.1] - 2026-12-29

### Added

- A second exchange draws on the last moments of a life. There are 60 pairs of thoughts and replies for 15 situations, including falling, drowning, fire, combat and the void. Disable `deathReflections` for the shorter conversation.
- The eye now has the icon’s stepped lids, diamond pupil and three floating shards. It follows your gaze, blinks and brightens as The Between answers.

### Changed

- A continuous stereo ambience fades across the choices, resurrection and Limbo. Softer controls, replies and waking sounds have longer reverb tails.
- The server saves the last sensation separately from the cause used to count lives. Upgrade clients and server together for the new decision packet. Existing pending decisions fall back to their original cause.

### Removed

- Cursor wind and constellation pings. The previous amethyst cues are opt-in with `vanillaChimes`.

## [0.2.0] - 2026-12-29

### Added

- The Between remembers previous visits, short returns, long lives, personal records and releases from Limbo. A pending decision keeps its dialogue across reconnects and world saves.
- 36 player thoughts and 108 replies in three voices, with separate text colors, resource pack translations, an optional silent mode and configurable life hints.
- The eye and shards form from stars as The Between answers. Adjustable auroras, parallax, glints, stardust, constellations and a lighter sky preset accompany the dialogue.
- Stereo wind, crystalline chimes, a resonant reply, a low final-life sound and a wake-up cue. Spectator fades through warm light, while Limbo shifts from blue-green to dawn.
- Low-flash mode skips the memory flicker and fast flight. Reduced motion still allows click-through dialogue.

### Changed

- Install 0.2.0 on the server and all clients together. The decision packet now includes the dialogue context and variation. Existing saves load without a history.

### Fixed

- Fabric 26.3 development launches load Fzzy Config’s nested libraries without requiring loose JARs in the mods folder.
- The 26.3 nebula continues to drift after ten minutes. Its time scale now matches 1.21.1.

## [0.1.5] - 2026-12-29

### Changed

- Bright stars have a softer cross-shaped glow and a smoother glint. The pixel eye now has an inset frame in both mod lists.
- Dialogue and Limbo captions wrap when the screen opens or changes size, saving work on every frame.

### Fixed

- Long custom captions move up to leave room for the continue prompt and Limbo controls. Text that still exceeds the available space ends in an ellipsis.

## [0.1.4] - 2026-12-21

### Added

- Private world owners can leave Limbo without cheats. Wake up with at least one limited life, or spectate in vanilla Hardcore. Set `allowSoloLimboWake` to false to require an operator.
- Dedicated server admins can clear an offline Requiem ban with `/requiem release-banned <uuid> <lives>` before using Minecraft’s `/pardon <name>`.

### Fixed

- Each of the three questions after “Where… am I?” now has its own text setting, including “How long have I been here?” ([#1](https://github.com/BareMinimumStudios/requiem/issues/1)). Leave an override blank to use the translation from your language pack.
- The arrival fade now works when dialogue is off. Disable both options to go straight to the choices.

### Changed

- Reuse the starfield layout across screens and the soft edges of captured memories until the frame dimensions change.
- Updated the Gradle wrapper to 9.9.4.

## [0.1.3] - 2026-11-29

### Added

- Minecraft 26.3 targets for Fabric and NeoForge, including migration for existing Requiem mortality data.
- Configurable fade to black, arrival pause, and fade into The Between. Arrival and click-through dialogue can be disabled independently.
- Configurable arrival and decision cues for The Between.

### Changed

- Updated Requiem to the Bare Minimum License v1.1.
- Held the first memories longer, then sped up their flicker and retreat into lightspeed.
- Slowed the nebula shimmer and smoothed the transition from the decision screen into lightspeed.
- Faded world sounds and music to silence in The Between and raised the bundled resurrection cue.

### Fixed

- Fixed a Minecraft 26.3 crash when resurrection first displays a captured memory.
- Removed hard square seams in the Minecraft 26.3 nebula while retaining the pixel stars.
- Deferred initialization of the Minecraft 26.3 nebula shader until it is first drawn.

## [0.1.2] - 2026-11-29

### Changed

- Scale memory captures before GPU readback while keeping the 128-pixel limit and soft edges.
- Scope resurrection and final-death handoffs to the matching death transaction.

### Fixed

- Skip failed memory captures so they do not interrupt rendering.
- Reset cinematic audio and restore world volume on disconnect.

## [0.1.1] - 2026-11-27

### Changed

- Reduced per-frame work in the starfield by reusing trail coordinates and skipping pointer-distance calculations for stars outside the pointer's reach.
- Build scripts now stage stable Minecraft 1.21.1 releases and generate platform release notes from this changelog.

## [0.1.0] - 2026-11-27

### Added

- The Between, with reverse-played memories, starlit resurrection, and a gradual return to first-person gameplay.
- Unlimited, Limited, Hardcore, and Disabled mortality modes, with per-player overrides and configurable death attribution.
- Death decisions that survive reconnects and server restarts, plus Spectator, Limbo, and dedicated-server ban outcomes.
- Configurable dialogue, effects, sounds, and accessibility options, with optional Incapacitated 2.0.1 compatibility.
- Fabric and NeoForge support for Minecraft 1.21.1 on Java 21.

[Unreleased]: https://github.com/BareMinimumStudios/requiem/compare/v0.2.1...HEAD
[0.2.1]: https://github.com/BareMinimumStudios/requiem/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.5...v0.2.0
[0.1.5]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.4...v0.1.5
[0.1.4]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/BareMinimumStudios/requiem/releases/tag/v0.1.0
