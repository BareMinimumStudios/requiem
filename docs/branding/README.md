# Requiem artwork

Run `./docs/branding/render.ps1` in PowerShell on Windows with Georgia installed. It draws the banner at `docs/assets/requiem-banner.png`, the five 30-pixel navigation buttons and the 512-pixel icon. It also copies the icon into the resources shared by Fabric and NeoForge.

The source artwork is the original eye and shards in `eye.png` and the seven rows of pixel lettering in the script. The frame and navigation follow Root & Remedy and Temper & Tang. The backdrop and return scene are frames 250 and 1217 from the 0.1.4 NeoForge 26.3 return capture.

The five animated WebPs and the walkthrough come from a separate Requiem 0.2.1 session on Fabric 1.21.1. A staged survival fight on a cherry-lined bridge leads into each decision. The eye chance was set to 100%, with mysterious replies and voluntary final death enabled. The zombie, skeleton and vindicator landed the fatal blows.

To rebuild the lossless WebPs, run `./docs/branding/clips.ps1 -CaptureRoot <folder>` with FFmpeg on the path. The folder contains the local 1280 × 720, 20 fps sequence (`frame-0000.png` onward) and the matching `*-frame.txt` markers. Use `-Only eye,limbo` to rebuild individual previews. The loops condense the scenes. The MP4 keeps the original timing and stereo game audio within each path, with short fades between fights.

Use the README for a local preview. The shared [mod page](../MOD_PAGE.md) uses absolute URLs on the main branch. Push the artwork and previews before copying that Markdown to either storefront.
