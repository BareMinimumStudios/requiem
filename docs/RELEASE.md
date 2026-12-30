# Requiem release handoff

- Use the [shared description](MOD_PAGE.md) for [Modrinth](https://modrinth.com/mod/requiem-cinematics) and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/requiem-cinematics). The in-game ID is `requiem_cinematics`.
- Check the [version and dependency table](../README.md#build-versions) before uploading. Fabric supports all five targets. Pair it with Forge on 1.20.1 and NeoForge on the other four. Incapacitated is optional on 1.21.1 only.
- Use the original studio-owned return track for redistribution. Add the track's attribution when submitting on CurseForge.
- **Modrinth review** · The [content rules](https://modrinth.com/legal/rules/#6-usage-of-generative-ai) require the platform disclosure when description or publishing relies on generative AI, prohibit generated or derived page images, and bar public publication when the project contents are primarily or entirely generated. Review project eligibility before submission. Use studio-created branding for Modrinth and keep the supplied pixel artwork on GitHub and CurseForge.
- **CurseForge review** · Follow the [submission guide](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project). Upload title artwork as branding. Use genuine gameplay for the gallery.

## Build and publish

The scripts read `mod_version` from `gradle.properties` and the first dated entry in [CHANGELOG.md](../CHANGELOG.md). Keep future changes under `[Unreleased]`. Use the same commit for preparation and publication.

1. Follow the [toolchain setup](../DEVELOPMENT.md#building-and-running). In PowerShell 7, run `./scripts/build-release.ps1 -GameVersion all` to stage ten JARs. Replace `all` with a Minecraft version for a single pair. Omitting `-GameVersion` selects 1.21.1. Use `-Offline` only with cached dependencies.
2. Check `build/release/<minecraft>/`. Each folder contains both JARs, `CHANGELOG.md` and `SHA256SUMS.txt`. Run `sha256sum --check SHA256SUMS.txt` in that folder and test the JARs you plan to upload.
3. On GitHub, use **Build and verify** to build one version or all five. It also runs on branch pushes and pull requests.
4. For **Prepare or publish**, select one Minecraft version per run. The default destination, `prepare`, stages both JARs without uploading them to any release site. Choose `github`, `modrinth`, `curseforge` or `all` to publish. The loader filter only affects storefront uploads. GitHub releases include both loaders.
5. Leave the channel on `release` for stable builds. Choosing `alpha` or `beta` also marks the GitHub release as a prerelease. Storefront versions look like `0.2.3+26.4.1-fabric` and files like `Requiem-0.2.3-fabric-26.4.1.jar`.

## Queue and release tags

Manual runs and tag pushes share a queue for each Minecraft version. Runs for the same version wait for one another, even when uploading to different destinations. Different versions can run concurrently. Queue each version once to avoid duplicate uploads.

**Pushing a matching release tag publishes both loaders to GitHub, Modrinth and CurseForge on the stable channel.** Use `v<mod version>+<minecraft>`, for example `v0.2.3+26.4.1`. A bare tag such as `v0.2.3` selects 1.21.1. The workflow rejects unsupported versions and tags that disagree with `gradle.properties`.

CurseForge uses project `1834464` and the `CURSEFORGE_TOKEN` Actions secret. Modrinth uses project `O8SDSjiJ` and `MODRINTH_TOKEN`. GitHub releases use the workflow token.
