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
| `26.2` | Curios API (`16.0.1+26.2`) | Trinkets Updated (`4.1.1+26.2`) | `#minecraft:lanterns` |
| `26.4`–`26.4.1` | Curios API (`18.0.0-beta.2+26.4`) | Trinkets Updated (`4.3.1+26.4`) | `#minecraft:lanterns` |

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

## Verified `26.2` Dependency Versions

| Dependency | Version | Repository |
| --- | --- | --- |
| Fabric Loader | `0.20.1` | `https://maven.fabricmc.net/` |
| Fabric API | `0.161.2+26.2` | `https://maven.fabricmc.net/` |
| NeoForge | `26.2.0.95` | `https://maven.neoforged.net/releases/` |
| Curios API | `16.0.1+26.2` | `https://maven.theillusivec4.top/` |
| Trinkets Updated | `4.1.1+26.2` (`eu.pb4:trinkets`) | `https://maven.nucleoid.xyz/` |
| JUnit 5 BOM | `5.14.5` | Maven Central |

## Verified `26.4.1` Dependency Versions

| Dependency | Version | Repository |
| --- | --- | --- |
| Fabric Loader | `0.20.1` | `https://maven.fabricmc.net/` |
| Fabric API | `0.170.0+26.4.1` | `https://maven.fabricmc.net/` |
| NeoForge | `26.4.1.3-beta` | `https://maven.neoforged.net/releases/` |
| Curios API | `18.0.0-beta.2+26.4` | `https://maven.theillusivec4.top/` |
| Trinkets Updated | `4.3.1+26.4` (`eu.pb4:trinkets`) | `https://maven.nucleoid.xyz/` |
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

## `26.1.2` -> `26.2` API Deltas

- **Vanilla Rendering (`AvatarRenderer` / `BlockModelResolver` / `ItemModelResolver`)**:
  - `AvatarRenderer#<init>`, `AvatarRenderer#extractRenderState`, `AvatarRenderState`, `EntityRendererProvider.Context#getBlockModelResolver`, `LivingEntityRenderer#itemModelResolver`, `BlockModelResolver#update`, `BlockModelRenderState#submit`, `ItemModelResolver#updateForLiving`, `ItemStackRenderState#submit`, and `ClientAvatarState#getInterpolatedCloakX/Y/Z` all remain source- and mixin-compatible.
  - `BlockModelResolver#update` now populates `BlockModelRenderState#blockLightCoords` from the block's light emission, which `BlockModelRenderState#submit` merges with external light via `LightCoordsUtil.max(...)`.
- **`pack.mcmeta`**: Updated dual-pack `min_format` / `max_format` to `[88, 0]` (client resource pack) through `[107, 1]` (server data pack) matching `26.2` `SharedConstants`.
- **Metadata**:
  - `neoforge.mods.toml`: Replaced deprecated `logoFile = "icon.png"` with `iconFile = "icon.png"`, and updated dependency ranges to `neoforge = "[26.2,)"`, `minecraft = "[26.2,26.3)"`, and `curios = "[16.0.0,)"`.
  - `fabric.mod.json`: Updated `minecraft` to `"~26.2"` and `trinkets_updated` to `">=4.1.0"`.
- **Accessory Slot Providers**:
  - **Trinkets Updated (`4.1.1+26.2`)**: Verified `TrinketsApi.getAttachment`, `DefaultTrinketSlots.LEGS_BELT`, `TrinketRenderLayer#extract` -> `LivingEntityTrinketAttachment#forEachVisible`, and bundled `assets/trinkets/trinkets/lantern.json` remain unchanged; `TrinketRenderLayerMixin` + `TrinketsLanternRenderFilter` stay active.
  - **Curios API (`16.0.1+26.2`)**: Verified `CuriosApi.getCuriosInventory`, `getStacksHandler("belt")`, `isVisible()`, `getRenders()`, and `getCosmeticStacks()` remain unchanged, with no built-in lantern renderer.
- **Modded Tags**: Verified `26.2` JARs for `additionallanterns`, `arcanelanterns`, `auroraslanterns`, `mcwlights`, `betterend`, `betternether`, and `fetzisasiandeco`; dropped `supplementaries`, `hardcore_torches`, and `cyclic` (no `26.2` release).
- **CI**: Extended `.github/workflows/release.yml` to run `./gradlew :common:test :fabric:test`.

## `26.2` -> `26.4.1` API Deltas

- **Vanilla Rendering (`PoseStack` / `AvatarRenderer` / `BlockModelResolver` / `ItemModelResolver`)**:
  - `PoseStack#mulPose(Quaternionfc)` was renamed to `PoseStack#rotate(Quaternionfc)` alongside `PoseStack#rotateDegrees(Axis, float)` in `26.4`; migrated `LanternHipRenderer` to `poseStack.rotateDegrees(Axis, float)`.
  - `AvatarRenderer#<init>`, `AvatarRenderer#extractRenderState`, `AvatarRenderState`, `EntityRendererProvider.Context#getBlockModelResolver`, `LivingEntityRenderer#itemModelResolver`, `BlockModelResolver#update`, `BlockModelRenderState#submit`, `ItemModelResolver#updateForLiving`, `ItemStackRenderState#submit`, `ClientAvatarState#getInterpolatedCloakX/Y/Z`, and `LanternBlock.HANGING` all remain source- and mixin-compatible.
- **`pack.mcmeta`**: Updated dual-pack `min_format` / `max_format` to `[104, 0]` (client resource pack) through `[129, 0]` (server data pack) matching `26.4` `SharedConstants`.
- **Metadata**:
  - `neoforge.mods.toml`: Kept `iconFile = "icon.png"`, updated `neoforge = "[26.4,)"`, `minecraft = "[26.4,26.5)"`, and `curios = "[18.0.0-beta,)"` (using a `-beta` lower bound so Maven version range resolution accepts `18.0.0-beta.2+26.4` as well as stable `18.0.0+`).
  - `fabric.mod.json`: Updated `fabricloader` to `">=0.19.0"`, `minecraft` to `"~26.4"`, and `trinkets_updated` to `">=4.3.0"`.
- **Accessory Slot Providers**:
  - **Trinkets Updated (`4.3.1+26.4`)**: Verified `TrinketsApi.getAttachment`, `DefaultTrinketSlots.LEGS_BELT`, `TrinketRenderLayer#extract` -> `LivingEntityTrinketAttachment#forEachVisible`, and bundled `assets/trinkets/trinkets/lantern.json` remain unchanged; `TrinketRenderLayerMixin` + `TrinketsLanternRenderFilter` stay active.
  - **Curios API (`18.0.0-beta.2+26.4`)**: Verified `CuriosApi.getCuriosInventory`, `getStacksHandler("belt")`, `isVisible()`, `getRenders()`, and `getCosmeticStacks()` remain unchanged, with no built-in lantern renderer.
- **Modded Tags**: Verified `26.4`/`26.4.1` JARs for `additionallanterns`, `arcanelanterns`, `auroraslanterns`, `betterend`, `betternether`, `reddensstonelantern` (`Redden's Stone Lantern Reconstructed`), and `skinned_lanterns` (`Skinned Lanterns` Fabric); dropped `mcwlights` and `fetzisasiandeco` (no `26.4`/`26.4.1` release).
