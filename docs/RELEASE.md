# Requiem release handoff

- Use the [shared description](MOD_PAGE.md) for [Modrinth](https://modrinth.com/mod/requiem-cinematics) and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/requiem-cinematics). The in-game ID is `requiem_cinematics`.
- Check the [version and dependency table](../README.md#build-versions) before uploading. Fabric supports all five targets. Pair it with Forge on 1.20.1 and NeoForge on the other four. Incapacitated is optional on 1.21.1 only.
- Use the original studio-owned return track for redistribution. Add the track's attribution when submitting on CurseForge.
- **Modrinth review** · The [content rules](https://modrinth.com/legal/rules/#6-usage-of-generative-ai) require the platform disclosure when description or publishing relies on generative AI, prohibit generated or derived page images, and bar public publication when the project contents are primarily or entirely generated. Review project eligibility before submission. Use studio-created branding for Modrinth and keep the supplied pixel artwork on GitHub and CurseForge.
- **CurseForge review** · Follow the [submission guide](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project). Upload title artwork as branding. Use genuine gameplay for the gallery.

## Build and publish

The scripts read `mod_version` from `gradle.properties` and the first dated entry in [CHANGELOG.md](../CHANGELOG.md). Keep future changes under `[Unreleased]`. Use the same commit for preparation and publication.

1. Follow the [toolchain setup](../DEVELOPMENT.md#building-and-running). In PowerShell 7, run `./scripts/build-release.ps1 -GameVersion all` to stage ten JARs. Replace `all` with a Minecraft version for a single pair. Omitting `-GameVersion` selects 1.21.1. Use `-Offline` only with cached dependencies.
2. Check `build/release/<mod version>/<minecraft>/`. Each folder contains two JARs, `RELEASE-NOTES.md` and `SHA256SUMS`. Verify the checksums and test the exact JARs you plan to upload.
3. On GitHub, **Build and verify** runs on branch pushes and pull requests. The manual **Prepare or publish** workflow defaults to `prepare`, which stages builds without publishing. Select a Minecraft version or `all`.
4. When ready to publish, choose `modrinth`, `curseforge`, `github` or `all` as the destination. The loader filter selects storefront files. Each GitHub release includes both loaders for that game and uses the tag `v<mod version>+<minecraft>`.

Storefront versions follow `0.2.3+26.4.1-fabric` and staged files follow `Requiem-0.2.3+26.4.1-fabric.jar`. The workflow uses stable releases and attaches the same changelog entry to each upload.

CurseForge uses project `1834464` and the `CURSEFORGE_TOKEN` Actions secret. Modrinth uses project `O8SDSjiJ` and `MODRINTH_TOKEN`. GitHub releases use the workflow token.
