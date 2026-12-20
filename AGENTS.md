# Curios Lantern Reborn

Multi-loader Minecraft mod (Fabric + NeoForge) built with Architectury Loom and **zero Architectury API runtime dependency** (platform seams use `java.util.ServiceLoader`).

## Toolchain & Branches

| Branch | Minecraft | Semver Line | Java | Gradle | Loom |
| --- | --- | --- | --- | --- | --- |
| `mc-1.21.1` *(initial on `master`)* | `1.21.1` | `1.x.x` | Java 21 | `8.14.8` | `dev.architectury.loom` `1.13-SNAPSHOT` (remapped) |
| `mc-26.1.2` | `26.1.2` | `2.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |
| `mc-26.2` | `26.2` | `3.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |
| `master` *(final target)* | `26.4`–`26.4.1` | `4.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |

- Pin every Gradle 9 branch to Gradle `9.9.3` and Gradle 8 (`1.21.1`) to `8.14.8`.
- See `docs/versioning.md` when porting across Minecraft versions, updating `pack.mcmeta`, updating accessory APIs, or cutting release branches.

## Build & Test

Set `JAVA_HOME` to match the checked-out branch before invoking Gradle:

```powershell
# 1.21.1 (Java 21)
$env:JAVA_HOME = "C:\Users\23304\.jdks\jdk-21.0.12.101-hotspot"
.\gradlew :common:test :fabric:build :neoforge:build

# 26.x (Java 25)
$env:JAVA_HOME = "D:\Program Files\Eclipse Adoptium\graalvm-jdk-25.0.3+9.1"
.\gradlew :common:test :fabric:build :neoforge:build
```

Verify `:fabric:remapJar` and `:neoforge:remapJar` emit zero `Cannot remap ...` warnings on `1.21.1`.

## Modules & Common Layout

- `common/`: Shared config, domain model, hip-mount layout, pendulum physics, shared client `RenderLayer` and client-only mixins (`curios_lantern.mixins.json`), data tags, localization, and JUnit 5 unit tests under `com.euphony.curioslantern`.
- `fabric/`: `CuriosLanternFabric`, `CuriosLanternFabricClient`, `FabricPlatformHelper` (`META-INF/services`), Fabric client-only `TrinketRenderLayerMixin` (`curios_lantern.fabric.mixins.json`) + `TrinketsLanternRenderFilter` (suppressing Trinkets Updated's built-in lantern renderer for handled belt lanterns), Trinkets (`1.21.1`) / Trinkets Updated (`26.x`) slot activation (`data/trinkets/entities/curios_lantern.json`), and belt tag (`data/trinkets/tags/item/legs/belt.json`).
- `neoforge/`: `CuriosLanternNeoForge`, dist-isolated `CuriosLanternNeoForgeClient` (`Dist.CLIENT`), `NeoForgePlatformHelper` (`META-INF/services`), Curios slot activation (`data/curios_lantern/curios/entities/curios_lantern.json`), and Curios belt tag (`data/curios/tags/item/belt.json`).

| Package (`common`) | Responsibility |
| --- | --- |
| `config/` | `CuriosLanternConfig` (zero-dependency Gson JSON with normalization & atomic write). |
| `model/` | `HipSide`, `SizeTier`, `WearableLanternTags`, and `SizeTierResolver`. |
| `client/` | `HipMountLayout`, `PendulumSwingMath`, `HipLanternRenderState`, `HipLanternRenderStateAccessor`, `LanternHipRenderer`, and `LanternHipRenderLayer` (strictly client-only for renderer classes; never load from server paths). |
| `mixin/client/` | Client-only render mixins (`AvatarRenderStateMixin`, `AvatarRendererMixin`) registered under `"client"` in `curios_lantern.mixins.json`. |
| `platform/` | `CuriosLanternPlatform` `ServiceLoader` SPI and `Platform` static facade. |

## Vanilla Source Lookup

Inspect vanilla Minecraft classes with the `mcdev` MCP tools (`mc_version` action `set` to the active `minecraft_version`, then `mc_search`, `mc_get_class`, `mc_get_method`, `mc_find_refs`). When `mc_get_method` truncates a body, call `mc_get_class` with `view: "full"`. Pass these instructions to any subagent that needs vanilla source. Never decompile JARs or grep local caches.

## Domain Docs & Decisions

- `GLOSSARY.md`: Canonical domain vocabulary (`Wearable Lantern`, `Belt Slot`, `Size Tier`, `Hip Mount`, `Pendulum Swing`). Use these exact names in code, tests, and docs.
- `docs/adr/`: Architectural decisions that constrain cross-version structure (`0001` branch-to-major mapping, `0002` dual accessory slot provider strategy). Check relevant ADRs before changing branching or slot integrations.

## Commits & Releases

- Use Conventional Commits (`type(scope): description`, imperative mood).
- Major Minecraft ports MUST include a `BREAKING CHANGE: port to <mc>` footer after a blank line so `semantic-release` bumps the major version (`1.x` -> `2.x` -> `3.x` -> `4.x`).
- Keep `en_us.json` and `zh_cn.json` in sync for any new translation keys.
