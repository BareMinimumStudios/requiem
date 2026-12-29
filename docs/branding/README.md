# Requiem artwork

Run `./docs/branding/render.ps1` in PowerShell on Windows with Georgia installed. It draws the banner at `docs/assets/requiem-banner.png`, the five 30-pixel navigation buttons and the 512-pixel icon. It also copies the icon into the resources shared by Fabric and NeoForge.

The source artwork is the original eye and shards in `eye.png` and the seven rows of pixel lettering in the script. The frame and navigation follow Root & Remedy and Temper & Tang. The backdrop and return scene are frames 250 and 1217 from the 0.1.4 NeoForge 26.3 return capture.

The four animated WebPs use the original 1280 × 720 PNG sequences. The loops are condensed, scaled to 864 × 486 and encoded as lossless RGB at 12 fps. The full walkthrough preserves the original pacing and audio. To rebuild the loops with FFmpeg, run `./docs/branding/clips.ps1 -CaptureRoot <folder>` with the parent of the three capture directories. The recordings are local working files.

Use the README for a local preview. The shared [mod page](../MOD_PAGE.md) uses absolute URLs on the main branch. Push the artwork and previews before copying that Markdown to either storefront.
