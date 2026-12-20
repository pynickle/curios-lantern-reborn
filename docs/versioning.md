# Multi-Version Maintenance Guide

Curios Lantern Reborn maintains one dedicated Git branch per supported Minecraft version, advancing sequentially so `semantic-release` assigns clean, non-overlapping major version lines (see `docs/adr/0001-version-branches-map-to-major-releases.md` and `docs/adr/0002-dual-slot-provider-strategy.md`).

## Release Progression

| Step | Minecraft | Branch (final) | Semver Line | Java | Gradle | Loom | Shadow |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `1.21.1` | `mc-1.21.1` | `1.x.x` | 21 | `8.14.8` | `dev.architectury.loom` `1.13-SNAPSHOT` | `com.gradleup.shadow` `9.2.2` |
| 2 | `26.1.2` | `mc-26.1.2` | `2.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |
| 3 | `26.2` | `mc-26.2` | `3.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |
| 4 | `26.4`–`26.4.1` | `master` | `4.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |

### Cutting a New Major Version Line

1. Wait for GitHub Actions `semantic-release` on the current version to publish and push its `vN.0.0` tag and `CHANGELOG.md` commit, then `git pull`.
2. Create the maintenance branch for the finished version (`git branch mc-<old>`) and update its `.releaserc.json` (`branches`) and `.github/workflows/release.yml` (`on.push.branches`) to `mc-<old>`.
3. Port `master` to the next Minecraft version and commit with a breaking-change footer:

   ```text
   feat: port to 26.1.2

   BREAKING CHANGE: port to 26.1.2
   ```

## Accessory Slot Provider Matrix

| Minecraft | NeoForge Slot Provider | Fabric Slot Provider | Vanilla Lanterns Tag |
| --- | --- | --- | --- |
| `1.21.1` | Curios API (`9.6.1+1.21.1`) | Trinkets (`3.10.0`) | `minecraft:lantern`, `minecraft:soul_lantern` |
| `26.1.2` | Curios API (`26.1.2`) | Trinkets Updated (`26.1.2`) | `#minecraft:lanterns` (includes copper lanterns) |
| `26.2` | Curios API (`26.2`) | Trinkets Updated (`26.2`) | `#minecraft:lanterns` |
| `26.4`–`26.4.1` | Curios API (`26.4`) | Trinkets Updated (`26.4`) | `#minecraft:lanterns` |

## Verified `1.21.1` Dependency Versions

| Dependency | Version | Repository |
| --- | --- | --- |
| Parchment (`1.21.1`) | `2024.11.17` | `https://maven.parchmentmc.org` |
| Fabric Loader | `0.20.1` | `https://maven.fabricmc.net/` |
| Fabric API | `0.116.19+1.21.1` | `https://maven.fabricmc.net/` |
| NeoForge | `21.1.268` | `https://maven.neoforged.net/releases` |
| Curios API | `9.6.1+1.21.1` | `https://maven.theillusivec4.top/` |
| Trinkets | `3.10.0` | `https://maven.terraformersmc.com/` (+ `https://maven.ladysnake.org/releases`) |
| JUnit 5 BOM | `5.14.5` | Maven Central |

## Forward Porting Notes (`1.21.1` -> `26.x`)

- **Identifiers**: `ResourceLocation` -> `Identifier` (`Identifier.fromNamespaceAndPath`).
- **Rendering**: Migrate `LanternHipRenderLayer` from `LivingEntity` direct rendering (`PoseStack`, `MultiBufferSource`) to `AvatarRenderState` / `HumanoidRenderState` + `SubmitNodeCollector` (`extractRenderState` attaches equipped `Wearable Lantern` snapshots onto render state).
- **Fabric Slot Provider**: Switch from `dev.emi:trinkets` (`5aaWibi9` / `341284`) to **Trinkets Updated** (`1509777` on CurseForge) and update `.releaserc.json` Fabric dependencies accordingly.
- **Vanilla Lanterns**: Include `#minecraft:lanterns` in `data/curios_lantern/tags/item/lanterns.json` on `26.x` to cover all copper lantern variants automatically.
- **`pack.mcmeta`**: Replace `pack_format` (`34`) with `min_format` / `max_format` (`[84, 0]` on `26.1.2`, `[88, 0]` on `26.2`, `[104, 0]` on `26.4`).
- **Gradle / Shadow**: Switch to Gradle `9.9.3`, `dev.architectury.loom-no-remap` `1.17-SNAPSHOT`, `architectury-plugin` `3.5-SNAPSHOT`, `com.gradleup.shadow` `9.6.1`, and standard `implementation` dependencies.
