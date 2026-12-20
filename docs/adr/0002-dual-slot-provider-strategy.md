# Dual accessory slot provider strategy across NeoForge and Fabric generations

We bridge the **Belt Slot** through loader-native accessory APIs behind a `ServiceLoader` platform seam: **Curios API** (`belt`) across all four NeoForge versions (`1.21.1`, `26.1.2`, `26.2`, `26.4`–`26.4.1`), **Trinkets** (`legs/belt`) on Fabric `1.21.1`, and **Trinkets Updated** (`legs/belt`) on Fabric `26.1.2`–`26.4.1`. Both providers use data-driven slot activation and item tags referencing our shared `#curios_lantern:*` **Size Tier** tags, keeping common rendering and physics code completely free of slot-API dependencies while aligning with what players already install on each loader and what modern dynamic light mods (such as LambDynamicLights) natively recognize.

## Considered Options

- **Accessories (Wisp Forest) as a single cross-loader dependency**: Rejected because Accessories stopped updating at `1.21.1` and has no releases for `26.1.2`, `26.2`, or `26.4`.
- **Trinkets Updated on NeoForge `26.x` as well**: Rejected because the NeoForge ecosystem overwhelmingly standardizes on Curios API, and the mod's identity is rooted in Curios compatibility.
- **NeoForge-only (drop Fabric)**: Rejected because our multi-loader release cadence targets both Fabric and NeoForge across all four Minecraft lines, and Trinkets / Trinkets Updated cover every Fabric version cleanly.
