# Curios Lantern Reborn

[![CurseForge](https://img.shields.io/badge/CurseForge-1888838-f16436?style=flat-square&logo=curseforge)](https://www.curseforge.com/projects/1888838)
[![Modrinth](https://img.shields.io/badge/Modrinth-YY3F6K6V-00af5c?style=flat-square&logo=modrinth)](https://modrinth.com/project/YY3F6K6V)
[![License: LGPL-3.0](https://img.shields.io/badge/License-LGPL--3.0-blue?style=flat-square)](LICENSE)

Equip vanilla and modded lanterns on your hip with realistic 3D hanging renders, movement-driven pendulum swing, and seamless dynamic light mod support — faithfully modernized for Fabric & NeoForge.

**Curios Lantern Reborn** is a modern continuation and multi-loader port of [Psilocke's Curious Lanterns](https://www.curseforge.com/minecraft/mc-mods/curious-lanterns) for **Fabric** and **NeoForge**. It integrates cleanly with each loader's native accessory API (**Curios API** on NeoForge; **Trinkets** on Fabric `1.21.1` and **Trinkets Updated** on Fabric `26.x`) with **no hard dependency on any dynamic lighting mod** — pair it with your favorite dynamic lights mod such as [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights) to illuminate caves hands-free.

## Features

- **Hands-Free Hip-Mounted Lanterns**: Activates a **Belt Slot** (`belt` on Curios / `legs/belt` on Trinkets) so you can carry lanterns on your waist without occupying your main hand or offhand.
- **3D Hanging Render & Pendulum Swing**:
  - Renders equipped lanterns at your **Hip Mount** using their hanging block model, automatically shifting when crouching.
  - Smooth movement-driven **Pendulum Swing** reacts to walking, sprinting, and jumping (configurable).
  - Supports **Dual-Hip Mounting**: when a modpack grants multiple belt slots and you equip two lanterns, they hang symmetrically on your left and right hips instead of clipping into each other.
  - Respects player invisibility by default so hidden players aren't given away by a floating lantern.
- **Vanilla & Modern Mod Compatibility**:
  - Supports vanilla **Lantern**, **Soul Lantern**, and all **Copper Lantern** variants on `26.x` (`#minecraft:lanterns`).
  - Built-in version-verified compatibility tags for popular lantern mods available on each Minecraft line, including **Additional Lanterns**, **Arcane Lanterns**, **Aurora's Lanterns**, **Macaw's Lights and Lamps**, **Supplementaries**, **Supplementaries Squared**, **Chipped**, **Quark**, **Twigs**, **BetterEnd**, **BetterNether**, **Fetzi's Asian Decoration**, **Redden's Stone Lanterns**, **Hardcore Torches**, and **Cyclic**.
  - **Automatic Fallback Rendering**: Any modded `LanternBlock` item added to the belt slot via datapacks or third-party mods renders automatically at the hip.
- **Configurable & Data-Driven**:
  - Zero-dependency client JSON config at `config/curios_lantern.json`:
    - `lanternSwing` (`true`): Enable or disable movement-driven pendulum swing.
    - `hipSide` (`"RIGHT"`): Primary hip side (`"LEFT"` or `"RIGHT"`).
    - `hideWhenInvisible` (`true`): Hide rendered hip lanterns while the player is invisible.
  - Customize wearable lanterns and **Size Tiers** via standard item tags:
    - `#curios_lantern:lanterns` (`Standard` scale `0.5`)
    - `#curios_lantern:medium_lanterns` (`Medium` scale `0.33`)
    - `#curios_lantern:large_lanterns` (`Large` scale `0.25`)

## Dependencies

| Loader | Minecraft | Required | Recommended (Optional) |
| --- | --- | --- | --- |
| **NeoForge** | `1.21.1`, `26.1.2`, `26.2`, `26.4`–`26.4.1` | [Curios API](https://modrinth.com/mod/curios) | [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights) |
| **Fabric** | `1.21.1` | [Fabric API](https://modrinth.com/mod/fabric-api), [Trinkets](https://modrinth.com/mod/trinkets) | [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights) |
| **Fabric** | `26.1.2`, `26.2`, `26.4`–`26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api), [Trinkets Updated](https://modrinth.com/mod/trinkets-updated) | [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights) |

> **Note on Dynamic Lighting**: Curios Lantern Reborn handles equipping and 3D hip rendering only. To cast real-time moving light from your hip lantern, install a compatible dynamic lighting mod such as **LambDynamicLights** (which natively reads Curios and Trinkets slots on both Fabric and NeoForge).

## Version Roadmap

| Branch | Minecraft | Major Line | Loaders | Java |
| --- | --- | --- | --- | --- |
| `mc-1.21.1` | `1.21.1` | `1.x.x` | Fabric, NeoForge | Java 21 |
| `mc-26.1.2` | `26.1`–`26.1.2` | `2.x.x` | Fabric, NeoForge | Java 25 |
| `mc-26.2` | `26.2` | `3.x.x` | Fabric, NeoForge | Java 25 |
| `master` | `26.4`–`26.4.1` | `4.x.x` | Fabric, NeoForge | Java 25 |

## Building

```bash
./gradlew :fabric:build :neoforge:build
```

Run unit tests:

```bash
./gradlew :common:test
```

## Credits & License

Originally created by **Psilocke** ([Curious Lanterns](https://www.curseforge.com/minecraft/mc-mods/curious-lanterns)). Maintained, modernized, and ported to multi-loader Minecraft versions by **ENC_Euphony** under the **LGPL-3.0** license.
