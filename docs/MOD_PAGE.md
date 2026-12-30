<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/requiem-banner.png" alt="Requiem — A second chance among the stars" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/requiem-cinematics"><img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/branding/modrinth.png" width="126" height="30" alt="Modrinth"></a>
<a style="display: inline-block; float: none;" href="https://www.curseforge.com/minecraft/mc-mods/requiem-cinematics"><img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/branding/curseforge.png" width="145" height="30" alt="CurseForge"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/requiem/blob/main/README.md#configuration"><img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/branding/guide.png" width="97" height="30" alt="Guide"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/requiem"><img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/branding/source.png" width="108" height="30" alt="Source"></a>
<a style="display: inline-block; float: none;" href="https://discord.com/invite/pcRw79hwey"><img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/branding/community.png" width="144" height="30" alt="Community"></a>
</div>

<p align="center" style="text-align: center;"><strong>Requiem 0.2.3 · Client and server<br>Minecraft 1.20.1 · 1.21.1 · 26.3 · 26.4 · 26.4.1<br>Fabric · Forge · NeoForge</strong></p>

**Requiem** replaces Minecraft’s death screen with **The Between**.

You land two hits on the bridge. With half a heart left, you see the zombie raise its sword again.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/the-between.webp" alt="The player dodges a zombie and swings twice on a cherry-lined bridge before the world fades into stars." width="736" style="width: min(100%, 736px);">
</p>

The bridge fades. A low hum lingers among the stars. Click through a short conversation, then decide whether to return. If you need more time, leave the choice for later. It survives a server restart, and reconnecting won’t cost you another life.

**Lives are unlimited by default.** You can return as often as you like.

[Watch the three paths with in-game sound](https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/three-paths.mp4) · Requiem 0.2.1 · Fabric 1.21.1 · 2 min 19 sec · 40 FPS · MP4

## The Between remembers

*I should have turned around sooner.*

**“You saw what you could in the time you had.”**

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/eye.webp" loading="lazy" decoding="async" alt="The eye and shards appear as The Between answers the player, then fade into the choices." width="736" style="width: min(100%, 736px);">
</p>

Your thoughts appear in white. The Between answers in lavender. When the eye appears, it follows your cursor. Come back too soon and it might tease you. Live for days and it may ask what you found. It even remembers a stay in Limbo.

A second exchange recalls how you died. An arrow might leave you flinching. After drowning, you might wonder whether it’s safe to breathe. There are **60 exchanges across 15 situations**. Pick a gentle, wry or mysterious tone, mix all three, or keep the sky silent.

## Return to the world

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/resurrection.webp" loading="lazy" decoding="async" alt="Starlight streaks past as the bridge comes back into view and the player steps forward." width="736" style="width: min(100%, 736px);">
</p>

Your memories of the fight play in reverse. Soft glimpses of your last moments flicker faster and shrink into the distance. The stars stretch into light. You hear the world again just before you see it. If you disconnect during the flight, you’ll return to gameplay when you reconnect.

Requiem holds up to twelve small frames in memory. It never writes them to disk. Disable memories in settings, or press **Skip** during the flight.

## When a life ends

Requiem asks for confirmation when you run out of lives or choose to let go. The world’s rules decide what happens next. The last two fights show what happens with voluntary final death enabled.

### Limbo

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/limbo.webp" loading="lazy" decoding="async" alt="A blue-green sky dissolves back into the lanterns on the bridge as an operator releases the player from Limbo." width="736" style="width: min(100%, 736px);">
</p>

You trade shots with a skeleton, draw your sword and rush in. One last arrow sends you back to The Between. This time you choose to let go. The stars turn teal and drift more slowly. Leave and come back, and you’ll still be here.

In a private single-player world, choose **Wake up** to return without cheats. Vanilla Hardcore offers **Spectate** instead. On a dedicated server, an operator can release you while you’re online. The stars fade into daylight and the sounds of the world drift back in.

### Spectator

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/spectator.webp" loading="lazy" decoding="async" alt="After final death, the player rises above the bridge in Spectator mode." width="736" style="width: min(100%, 736px);">
</p>

In the last fight, a vindicator lands the final blow. The stars fade, and you rise above the cherry trees. You can still explore the world as a spectator.

Dedicated servers can also choose a **ban**. The [release guide](https://github.com/BareMinimumStudios/requiem/blob/main/README.md#leaving-limbo) explains how to bring someone back.

## Make it yours

- **Lives** · Choose unlimited returns, limited lives, Hardcore or vanilla respawning. Set exceptions by UUID or username.
- **Deaths** · Pick any mix of PvP, mob and environmental deaths. Enable `onlyShowForEnabledCauses` to show The Between only for that mix, even with unlimited lives. Other deaths use Minecraft’s respawn screen and cost no life.
- **Atmosphere** · Adjust the eye, stars, colors, sounds and fades. Keep the full conversation, shorten it or go straight to the choices.
- **Accessibility** · Reduce motion and flashes, mute the cinematic or use standard buttons.

## Installation

Install the same Requiem build and dependencies on the client and server. Pick the file for your exact Minecraft version and loader.

- **1.20.1** · Fabric or Forge · Java 17
- **1.21.1** · Fabric or NeoForge · Java 21
- **26.3, 26.4 and 26.4.1** · Fabric or NeoForge · Java 25

All builds require **Fzzy Config**. Fabric also needs **Fabric API** and **Fabric Language Kotlin**. Forge and NeoForge need **Kotlin for Forge**. For Minecraft 26.4.1, use the 26.4 build of Fzzy Config for your loader.

**Incapacitated 2.0.1** is optional on Minecraft 1.21.1. Being revived costs no life. Requiem waits for an actual death, including give-up and overkill.

[Configuration](https://github.com/BareMinimumStudios/requiem/blob/main/README.md#configuration) · [Changelog](https://github.com/BareMinimumStudios/requiem/blob/main/CHANGELOG.md) · [Report an issue](https://github.com/BareMinimumStudios/requiem/issues) · [Forks](https://github.com/BareMinimumStudios/requiem/forks) · [Stars](https://github.com/BareMinimumStudios/requiem/stargazers) · [License](https://github.com/BareMinimumStudios/requiem/blob/main/LICENSE) · [Ko-fi](https://ko-fi.com/pokesmells)

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="100%"></a>
</p>

<p align="center" style="text-align: center;">Use code <strong><code>bareminimum</code></strong> to get <strong>25% off your first month</strong>!</p>
