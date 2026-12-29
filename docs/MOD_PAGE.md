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

<p align="center" style="text-align: center;"><strong>Minecraft 1.21.1 &amp; 26.3 · Fabric + NeoForge · Client &amp; Server</strong></p>

*Where… am I?*

The last sound you hear is the forest. Then the trees fade, and a few stars come into focus. Move your mouse and they drift out of the way.

**Requiem** replaces Minecraft’s death screen with **The Between**. Click through the dialogue at your own pace. You can come back now or leave the decision for later. The choice will be waiting when you reconnect, even after a server restart.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/the-between.webp" decoding="async" alt="The stars drift around the cursor as a question gives way to the choices in The Between." width="736" style="width: min(100%, 736px);">
</p>

**Lives are unlimited by default.** The example above also enables voluntary final death. You can keep the same cinematic with just the option to return.

[Watch all three paths with in-game sound](https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/three-paths.mp4) · 2 min 53 sec · MP4

## The Between remembers

*I was just here.*

**“Yes. You left the door open.”**

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/eye.webp" loading="lazy" decoding="async" alt="The eye and shards glow as The Between answers a memory of falling." width="736" style="width: min(100%, 736px);">
</p>

Your thoughts appear in white. Sometimes a lavender voice answers, and a few stars gather into an eye. Come back right away and it may tease you. Stay away for days and it might ask what you found. If you’ve woken from Limbo, it remembers that too.

Choose a gentle, wry or mysterious voice, mix all three, or keep the sky silent. The eye stays with you for a second exchange. Fall into deep water and you might find yourself asking whether it’s safe to breathe. Turn off `deathReflections` for the shorter conversation, or skip the dialogue entirely.

The eye above is from 0.2.1. The animated previews and full walkthrough show the earlier 0.1.4 cinematics.

## Return to the world

Your last few moments play backwards. Each memory flickers a little faster and recedes until the stars stretch into light. You hear the world again just before you see it.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/resurrection.webp" loading="lazy" decoding="async" alt="A memory of the forest shrinks into the starfield before the player returns to first person." width="736" style="width: min(100%, 736px);">
</p>

Memories are deliberately soft. Requiem keeps a small set of low-resolution frames in memory and never saves them to disk. You can turn them off or skip the journey home.

## When a life ends

If you run out of lives or choose to let go, Requiem asks you to confirm. The world’s rules decide what happens next.

**Spectator** lets you stay and watch. Here, the stars give way to sunset over the forest.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/spectator.webp" loading="lazy" decoding="async" alt="Final death is confirmed and the view rises above the treetops at sunset." width="736" style="width: min(100%, 736px);">
</p>

**Limbo** leaves you in a quieter sky. In a private world, choose **Wake up** to return without cheats. In vanilla Hardcore, the choice is **Spectate**. On a server, an operator can release you.

<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/requiem/main/docs/assets/gameplay/limbo.webp" loading="lazy" decoding="async" alt="Limbo fades away as an operator releases the player beside a lake." width="736" style="width: min(100%, 736px);">
</p>

Dedicated servers can also choose a **ban**. The [guide to release commands](https://github.com/BareMinimumStudios/requiem/blob/main/README.md#leaving-limbo) explains how to bring someone back.

## Set the rules

- **Lives** · Keep unlimited returns, set a life budget, make the first qualifying death final, or use vanilla respawning. Give individual players different rules by UUID or username.
- **Deaths** · Choose whether PvP, mobs and the environment cost a life. A recent attacker can receive credit for a fatal fall.
- **Presentation** · Change the words, sounds, colors and star density. Skip the arrival, the dialogue or both. Enable a first-join cinematic, show the life counter, reduce motion, mute cinematics or switch to standard buttons.

## Installation

Install Requiem on each client and on the server for multiplayer. Use Java 21 for Minecraft 1.21.1 and Java 25 for 26.3.

- **Fabric** requires Fabric API, Fabric Language Kotlin and Fzzy Config.
- **NeoForge** requires Kotlin for Forge and Fzzy Config.

**Incapacitated 2.0.1** is optional on Minecraft 1.21.1. Being revived costs no life. Requiem waits for an actual death, including give-up and overkill.

[Configuration](https://github.com/BareMinimumStudios/requiem/blob/main/README.md#configuration) · [Report an issue](https://github.com/BareMinimumStudios/requiem/issues) · [Forks](https://github.com/BareMinimumStudios/requiem/forks) · [Stars](https://github.com/BareMinimumStudios/requiem/stargazers) · [License](https://github.com/BareMinimumStudios/requiem/blob/main/LICENSE) · [Ko-fi](https://ko-fi.com/pokesmells)

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="100%"></a>
</p>

<p align="center" style="text-align: center;">Use code <strong><code>bareminimum</code></strong> to get <strong>25% off your first month</strong>!</p>
