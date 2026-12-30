# Changelog

All notable changes to Requiem are documented here. This project follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.2.3] - 2026-12-30

### Added

- Minecraft 1.20.1 builds for Fabric and Forge on Java 17.
- Minecraft 26.4 and 26.4.1 builds for Fabric and NeoForge on Java 25.
- Separate publish queues for each Minecraft version. Build all ten JARs together or prepare one loader pair at a time. Storefront uploads can be limited to one loader.

### Changed

- Build outputs are separated by Minecraft version. Staging checks the shaders, sounds, mixins and loader metadata before generating release notes and SHA-256 checksums.

### Fixed

- Fixed a startup crash on 26.4 and 26.4.1 dedicated servers when Minecraft registered `/requiem release` and `/requiem release-banned`. Both commands accept a life count of 1 or more.

## [0.2.2] - 2026-12-30

### Added

- Enable `onlyShowForEnabledCauses` to show The Between only for the selected PvP, mob or environmental deaths, even with unlimited lives. Other deaths follow vanilla respawn rules. The setting defaults to off.

### Fixed

- A quick death after a vanilla respawn no longer replays memories from the previous life.

## [0.2.1] - 2026-12-29

### Added

- The Between remembers quick returns, long lives, personal records and visits to Limbo. Reconnecting keeps the same conversation for a pending decision.
- Choose from 36 opening thoughts and 108 replies in three tones. Customize both text colors, replace lines through resource packs or keep the sky silent.
- A second exchange recalls how you died, with 60 pairs of lines across 15 situations. Turn off `deathReflections` for a shorter conversation.
- The pixel eye and three shards form among the stars. The eye follows your cursor, blinks and brightens when The Between answers.
- Adjust auroras, parallax, constellations and stardust, or choose a lighter sky. Low-flash mode skips rapid memories and lightspeed. Reduced motion keeps click-through dialogue available.

### Changed

- **Update the server and clients together.** The decision packet now includes visit context and the last sensation before death. Existing pending decisions use the original cause. Life deductions still follow the server’s attribution rules.
- Stereo ambience flows through decisions, resurrection and Limbo. Softer button sounds, replies and the wake-up cue have longer reverb tails.
- Spectator fades through warm light and Limbo shifts from blue-green to dawn. Bright stars have softer glints and the mod icon has an inset frame on both loaders.
- Dialogue and Limbo captions wrap when the screen opens or resizes instead of every frame.

### Fixed

- Long captions leave room for the continue prompt and Limbo controls.
- The Minecraft 26.3 nebula keeps drifting after ten minutes at the same rate as on 1.21.1.
- Fabric 26.3 development launches load Fzzy Config’s nested libraries without loose JARs in the mods folder.

### Removed

- Cursor wind and constellation pings. Enable `vanillaChimes` to hear the older amethyst cues.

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

[Unreleased]: https://github.com/BareMinimumStudios/requiem/compare/v0.2.3+1.21.1...HEAD
[0.2.3]: https://github.com/BareMinimumStudios/requiem/compare/2f0fca54e379d1967c0db1cd09fb3664d1333b16...v0.2.3+1.21.1
[0.2.2]: https://github.com/BareMinimumStudios/requiem/compare/v0.2.1...2f0fca54e379d1967c0db1cd09fb3664d1333b16
[0.2.1]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.4...v0.2.1
[0.1.4]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/BareMinimumStudios/requiem/compare/ac19880e64c75b82107fe8ada2d9945c69138d87...v0.1.3
[0.1.2]: https://github.com/BareMinimumStudios/requiem/compare/v0.1.1...ac19880e64c75b82107fe8ada2d9945c69138d87
[0.1.1]: https://github.com/BareMinimumStudios/requiem/compare/f8c03af04ad6a4ed4300a8d7ebe262d57c6f824f...v0.1.1
[0.1.0]: https://github.com/BareMinimumStudios/requiem/tree/f8c03af04ad6a4ed4300a8d7ebe262d57c6f824f
