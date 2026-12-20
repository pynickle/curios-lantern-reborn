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
| `26.1.2` | Curios API (`15.0.1+26.1.2`) | Trinkets Updated (`4.0.1+26.1`) | `#minecraft:lanterns` (includes copper lanterns) |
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

## Verified `26.1.2` Dependency Versions

| Dependency | Version | Repository |
| --- | --- | --- |
| Fabric Loader | `0.20.1` | `https://maven.fabricmc.net/` |
| Fabric API | `0.155.5+26.1.2` | `https://maven.fabricmc.net/` |
| NeoForge | `26.1.2.130` | `https://maven.neoforged.net/releases/` |
| Curios API | `15.0.1+26.1.2` | `https://maven.theillusivec4.top/` |
| Trinkets Updated | `4.0.1+26.1` (`eu.pb4:trinkets`) | `https://maven.nucleoid.xyz/` |
| JUnit 5 BOM | `5.14.5` | Maven Central |

## `1.21.1` -> `26.1.2` API Deltas

- **Identifiers**: `ResourceLocation` -> `Identifier` (`Identifier.fromNamespaceAndPath`).
- **Player Rendering (`AvatarRenderer` / `AvatarRenderState` / `SubmitNodeCollector`)**:
  - `PlayerRenderer` was generalized to `AvatarRenderer<AvatarlikeEntity extends Avatar & ClientAvatarEntity>` with `AvatarRenderState`.
  - `RenderLayer.render(...)` became `RenderLayer.submit(PoseStack, SubmitNodeCollector, int, AvatarRenderState, float, float)` without direct entity access.
  - Client-only `AvatarRenderStateMixin` lazily attaches a `HipLanternRenderState` (allocated only when an avatar has a visible `Wearable Lantern` equipped, with lazy per-slot `BlockModelRenderState` / `ItemStackRenderState` instances + `PendulumSwingMath.SwingAngles`), populated during `AvatarRenderer.extractRenderState` via `AvatarRendererMixin` using `EntityRendererProvider.Context#getBlockModelResolver()`, `LivingEntityRenderer#itemModelResolver`, and `ClientAvatarState#getInterpolatedCloakX/Y/Z(partialTicks)`.
  - `BlockModelResolver#update` + `BlockModelRenderState#submit` uniformly handles both standard `LanternBlock`s (with `HANGING = true`) and multipart blockstate lanterns when `blockState.getRenderShape() != RenderShape.INVISIBLE`, falling back to `ItemModelResolver#updateForLiving` + `ItemStackRenderState#submit` for invisible/BER-only blocks and non-block items.
- **Fabric Slot Provider (Trinkets Updated `4.0.1+26.1`)**:
  - Mod ID changed from `trinkets` (`5aaWibi9` / `341284`) to `trinkets_updated` (`XaT8sLP6` / `1509777`, Maven `eu.pb4:trinkets` on `https://maven.nucleoid.xyz/`).
  - Java API moved from `dev.emi.trinkets.api` to `eu.pb4.trinkets.api` (`TrinketsApi.getAttachment(entity)`, `attachment.getInventory(DefaultTrinketSlots.LEGS_BELT)`, per-slot `isVisible(i)`, and cosmetic slots via `getCosmeticItem(i)`).
  - Trinkets Updated ships a built-in `assets/trinkets/trinkets/lantern.json` (`#minecraft:lanterns` tilted 30° on `left_leg` in `legs/belt`). Fabric-only client mixin `TrinketRenderLayerMixin` (`curios_lantern.fabric.mixins.json`) suppresses Trinkets Updated's renderer specifically for `Avatar` `legs/belt` items handled by `SizeTierResolver`, preventing duplicate lanterns while preserving non-lantern belt trinkets.
  - Data paths (`data/trinkets/entities/curios_lantern.json` and `data/trinkets/tags/item/legs/belt.json`) remain unchanged.
- **NeoForge Slot Provider (Curios `15.0.1+26.1.2`)**:
  - `CuriosApi.getCuriosInventory(entity)`, `getStacksHandler("belt")`, `isVisible()`, `getRenders()`, and `getCosmeticStacks()` remain source-compatible; data paths (`data/curios_lantern/curios/entities/curios_lantern.json` and `data/curios/tags/item/belt.json`) remain unchanged.
- **Vanilla & Modded Tags**:
  - Replaced explicit `minecraft:lantern` / `minecraft:soul_lantern` with `#minecraft:lanterns` (automatically covering all 8 vanilla Copper Lantern variants).
  - Updated `additionallanterns` tags (`vanilla_*_lanterns` added, `normal_lanterns` removed), removed dead `betterend:bulb_lantern`, and dropped mods without a `26.1.2` release (`suppsquared`, `chipped`, `quark`, `twigs`, `reddensstonelantern`).
- **`pack.mcmeta`**: Replaced `pack_format` (`34`) with dual-pack `min_format` / `max_format` (`[84, 0]` client resource pack to `[101, 1]` server data pack on `26.1.2`; verify client/data pack format pair via `SharedConstants` on `26.2` and `26.4`).
- **Gradle / Loom / Shadow**: Switched to Java 25, Gradle `9.9.3`, `dev.architectury.loom-no-remap` `1.17-SNAPSHOT`, `architectury-plugin` `3.5-SNAPSHOT`, `com.gradleup.shadow` `9.6.1`, standard `implementation` dependencies, and `archivesName = rootProject.archives_name` producing `${loader}/build/libs/curios_lantern_reborn-${version}.jar`.
