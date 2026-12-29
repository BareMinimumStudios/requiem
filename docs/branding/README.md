# Requiem artwork

Run `./docs/branding/render.ps1` in PowerShell on Windows with Georgia installed. It draws the banner at `docs/assets/requiem-banner.png`, the five 30-pixel navigation buttons and the 512-pixel icon. It also copies the icon into the resources shared by Fabric and NeoForge.

The source artwork is the original eye and shards in `eye.png` and the seven rows of pixel lettering in the script. The frame and navigation follow Root & Remedy and Temper & Tang. The backdrop and return scene are frames 250 and 1217 from the 0.1.4 NeoForge 26.3 return capture.

## Gameplay footage

The five lossless WebPs and the walkthrough use two Requiem 0.2.1 captures on Fabric 1.21.1. Both use staged survival fights with scripted movement and combat. The zombie, skeleton and vindicator dealt the fatal hits in game. The eye chance was set to 100%, with mysterious replies and voluntary final death enabled.

The source folders contain 1280 × 720 frames at 40 FPS (`frame-0000.png` onward) and matching `*-frame.txt` markers. Run these commands from the repository root with FFmpeg on the path. Supply the original capture directory for `$mainTake` and the second skeleton take for `$bowTake`.

```powershell
./docs/branding/clips.ps1 -CaptureRoot $mainTake -Only the-between,eye,resurrection,spectator
./docs/branding/clips.ps1 -CaptureRoot $bowTake -Only limbo
```

Each preview plays a continuous excerpt at its original speed, scaled to 736 × 414. The MP4 keeps the full encounters at 720p with stereo game audio and short fades between fights.

Use the README for a local preview. The shared [mod page](../MOD_PAGE.md) uses absolute URLs on the main branch. Push the artwork and previews before copying that Markdown to either storefront.
