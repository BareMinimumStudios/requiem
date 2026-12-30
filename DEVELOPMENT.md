# Requiem development plan

Repository is the user-selected BareMinimumStudios/requiem checkout. Display name is Requiem. Internal mod and asset namespace is requiem_cinematics to avoid Ladysnake's existing requiem ID.

1. Establish Cloche Kotlin targets from DifficultyEx conventions. Use the checked-in Gradle wrapper and the toolchains below.
2. Implement shared mortality rules, UUID-over-name overrides, cause filters and transaction snapshots. Test all modes, cause filters, duplicate decisions and last-life behavior.
3. Record true deaths in overworld SavedData. Build loader-native packets authenticated by the connection. Verify reconnect, server restart, stale and replayed decisions, vanilla respawn bypass, and failed delivery recovery.
4. Apply spectator, limbo and ban on final confirmation. Test permissions, operator release, login enforcement, integrated server behavior and preservation of vanilla drops.
5. Build The Between, a confirmation view, deferred exit, optional first-join scene and hyperspace-to-first-person handoff. Keep text, scale, colors, themes and sounds configurable. Check reduced motion, muted audio, keyboard, narration, shaders and resize.
6. Smoke-test dedicated server and client on Fabric and Forge or NeoForge. Check Incapacitated revive and bleed-out, plus grave, shader and respawn mods independently. Claim only tested compatibility.

## Building and running

Use Python 3.11+ and launch Gradle with JDK 21 or 25. Install JDK 17 for the 1.20.1 toolchain, 21 for 1.21.1 and 25 for 26.x. The default is 1.21.1. For example, `./gradlew.bat "-PminecraftTarget=1.20.1" runForge1201Client` runs the Forge backport. Replace `Client` with `Server` for a dedicated server. The other task suffixes are `1211`, `263`, `264` and `2641`, with `Fabric` or `Neoforge` as the loader. Each run uses `build/<minecraft>/run/<task>`.

Gradle adapts shared Kotlin sources for 1.20.1 and 26.4.x with `scripts/port.py`. Edit the original files or adapters. Files under `build/<minecraft>/adapted` are regenerated.

## Staging a release

Run `./scripts/build-release.ps1 -GameVersion all` in PowerShell 7, or replace `all` with a single version. On Linux, use `bash scripts/build.sh -PminecraftTarget=26.4.1` for one version. Both scripts read `mod_version` from `gradle.properties` and extract its dated entry from `CHANGELOG.md`.

The scripts test both loaders and stage verified JARs, notes and SHA-256 checksums under `build/release/<version>/<minecraft>/`. The manual **Prepare or publish** workflow defaults to **prepare**. Select a storefront and loader for individual uploads. GitHub releases include both loaders for each selected game, tagged `v<version>+<minecraft>`. Choosing **all** as the destination also publishes to Modrinth and CurseForge. All uploads use the stable release channel.

### Windows client startup on Minecraft 26.3

If the client exits during native shader loading, add
`-XX:ActiveProcessorCount=2` to the launcher profile's Java arguments. For a
Gradle client run, pass `-PrequiemSafeStartup`. This is optional because it
limits JVM and game parallelism for the whole client session.

## Development status

Requiem ships as a mod on both the client and the server. Install the matching
Fzzy Config and Kotlin runtime on each side, plus Fabric API on Fabric.
Use UUIDs or case-insensitive names as override keys and values such as
LIMITED:3, HARDCORE, UNLIMITED or DISABLED. A UUID override takes priority.
Changing the configured starting allocation leaves existing records intact.
On integrated servers a ban policy places the player in spectator instead.
Use /requiem release <online player> <lives> to release a player and set their
limited-mode allocation. The dedicated-server ban policy writes to Minecraft's
vanilla ban list.

The client settings control the title, subtitle, choice labels, palette,
particle count, warp duration, reveal duration, camera settling and sounds.
The life count is hidden by default and can be enabled with
`showLivesRemaining`.
The stars twinkle in place, stream toward the camera in perspective,
and keep moving through the world reveal. World ambience starts returning
under the stars, and the camera descends gently into first person.
`etherealSky` toggles the shimmering nebula. `cursorStarDrift` controls gentle
star displacement around the pointer. Reduced motion turns off the drift.

`twinkleHoldTicks` controls the pause after selecting Return to Existence.
`warpTicks` controls the flight and reveal once the destination is ready.
`revealTicks` defaults to 52 ticks (2.6 seconds) within the 580-tick flight.
For a shorter and less dense sequence, set `warpTicks = 48`,
`revealTicks = 18`, and `starCount = 240`. Toggle `colorfulStars` for
occasional colored flares.

The floating choices brighten on hover and mark keyboard focus at the sides.
Final-death confirmation uses the same controls and starts with Go Back
focused. Its fade into Spectator uses a short reflection.
Adjust these with `finalDeathThought` and `finalDeathSound`, and adjust the
fade with `spectatorRevealTicks`. Limbo has a slow teal sky, softened world
sounds, and a quiet arrival cue. Customize `limboText` and `limboSound`.
The menu stays available. After operator release the stars dissolve into
first person and world audio returns gradually. Adjust the wake-up with
`limboWakeTicks`.
Plain interface uses Minecraft's standard buttons. Reduced motion uses
immediate highlights, a static sky, and a short fade with no camera movement.
A world can enable the first-join sequence independently of its death rules.

`showLastMoments` displays up to twelve recent first-person world frames,
newest first. The last frame holds briefly before the earlier frames flicker faster and recede.
Each frame is at most 128 pixels along its longest edge and stays in client
memory. The HUD is excluded.

The decision dialogue waits for a click, Enter, or Space between each line.
Customize the opening question with `disorientedText` and the choices with
the existing text settings. With `varyDecisionDialogue` enabled, `betweenVoice`
and `replyChance` control replies. Turn off `deathReflections` to omit the
second exchange. Disable variation for two pauses and the opening question. With both `playDecisionArrival` and `playDecisionDialogue` enabled,
the world fades to black, pauses, and fades into The Between before the
dialogue starts. Set `playDecisionArrival` to false to start with dialogue.
Turn off both settings to go straight to the choices.
The three opening durations are `decisionWorldFadeTicks`,
`decisionArrivalPauseTicks`, and `decisionSkyFadeTicks`.
Plain interface skips the intro. Reduced motion and low-flash mode still allow dialogue.

## Client audio

Use `buttonHoverSound`, `buttonClickSound`, and `warpSound` for sound-event IDs.
Each cue has a separate volume from 0 to 1. An empty ID silences that cue.
The bundled return track streams once at its recorded pitch, starting with the flight. Configured
replacement sounds can loop and sweep from `warpStartPitch` toward
`warpPeakPitch`. The warp audio fades into world sounds during the reveal.
`warpTailTicks` controls the trail after the reveal. It defaults to 28 ticks.
Set it to 0 to end the warp with the reveal. `returnSound` is the short
accent at the start of the reveal. Set `muteCinematics` to silence all
Requiem cues. The default amethyst sounds for death, return, Spectator and
Limbo are silent unless `vanillaChimes` is enabled.

With `crossfadeWorldAudio` enabled, world sounds and Minecraft music fade to
silence while you decide in The Between. They gradually return as first
person comes into view. The optional `warpWorldVolume` floor applies during
flight and defaults to 0. Minecraft's volume sliders still set the base
levels. Interface sounds retain their normal volume. Muting or disabling
cinematics also disables the crossfade.

## Incapacitated development runs

Incapacitated 2.0.1 requires NeoForge 21.1.200 or later on Minecraft 1.21.1.
The Requiem development build uses NeoForge 21.1.267. Pass
`-PtestIncapacitated` to add the matching 2.0.1 artifact to either loader's
development run. On Fabric, extract Incapacitated's two bundled
`cardinal-components-*.jar` files from `META-INF/jars` and pass
`-PincapacitatedNestedMods=<directory>` so Cloche can remap them with the mod.
Published Requiem JARs require neither Incapacitated nor Cardinal Components.

## Verified locally

- Built and staged all ten 0.2.3 JARs and verified each SHA-256 manifest. The five test suites passed, including 1.20.1 packet and saved data round trips.
- Tested 0.2.3 on dedicated loopback servers with two clients per loader. Fabric and Forge on 1.20.1 and Fabric and NeoForge on 26.4 and 26.4.1 passed 25 rounds each. Each process loaded the staged JAR, checked against its SHA-256 manifest, plus a separate test helper.
- Each run included an unskipped PvP resurrection with dialogue, memory textures and a return to first person. Tested PvP, mob and environmental filters with limited and unlimited lives, all causes excluded, and filtering disabled. The second player stayed alive with an unchanged record.
- Reconnected after deferring a decision, during warp and in Limbo. Verified the pending transaction and life balance, gameplay after an interrupted warp, and confinement until an operator ran `/requiem release`. Release restored four lives and completed the wake-up transition. These muted checks did not assess sound quality.
- In integrated Minecraft 1.21.1 on Fabric and NeoForge with Incapacitated
  2.0.1, downed and revived a player without spending a life. The subsequent
  bleed-out spent one life from an allocation of three.
- Chose Later on both loaders, reopened the world, confirmed the same
  transaction and balance, then resurrected in first person in the original
  Adventure mode. Captured The Between and the warp from the game framebuffer.
- On both dedicated 1.21.1 loaders, two clients connected over loopback with
  Incapacitated 2.0.1. A downed player sent Incapacitated's give-up packet and
  spent one life (four to three). Choose Later disconnected that client.
  Reconnecting to the same server restored the pending transaction, and
  resurrection returned the player to Adventure mode with three lives.
- A 120-damage hit attributed to the other player bypassed incapacitation,
  counted as one PvP death (three to two), and allowed a second resurrection.
  The other client remained connected through both deaths and received no
  Requiem screen or life deduction.
- On both dedicated loaders, a fresh server process opened the same world
  after a deferred death. The player rejoined with the original death UUID
  and two remaining lives, then resurrected in Adventure mode.
- The final-death confirmation was exercised for all three policies on both
  loaders. Spectators could move. Limbo rejected movement and camera changes,
  corrected the client position, and ended when an operator ran
  `/requiem release`. Ban wrote a vanilla ban entry and denied reconnect.
- Each dedicated loader ran the same mortality matrix with two clients.
  Unlimited allowed a return without a finite balance. Limited spent one
  life per qualifying death and reached final death at zero. Hardcore reached
  final death on the first qualifying death. Disabled used vanilla respawn
  without creating a pending decision.
- A mixed-case username override enabled limited lives while the global mode
  was disabled. An uppercase UUID override took precedence over the matching
  username. PvP, zombie, and fall damage each produced the corresponding
  attribution, with one life spent when enabled and zero when excluded.
- Other optional mod combinations remain separate test cases.
- Hidden Fabric and NeoForge clients completed death, defer, reconnect, and
  return with the layered animation. The camera settled during the reveal and
  gameplay resumed in first person.

- The integrated release JARs passed hidden production-client gameplay on
  Fabric and NeoForge 1.21.1. Verified click-through dialogue and button audio,
  newest-first memory playback, synchronized warp audio, return to first person,
  world ambience recovery, and release of the captured frames.
