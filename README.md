# DMZ Ultra WorldGen Fix

[![CurseForge](https://img.shields.io/badge/CurseForge-Download-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix)
[![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix)
[![Forge 47+](https://img.shields.io/badge/Loader-Forge%2047%2B-1E3A5F?style=for-the-badge)](https://files.minecraftforge.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

> **Official Download (CurseForge):** https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix

A universal Minecraft **Forge 1.20.1** worldgen compatibility fix (`modId: dmzultrafix`) for **DMZ Ultra (`0.5+`, `0.6.1`, and `0.7.0+`)**, **Terralith**, and modded terrain/flora modpacks.

---

## Why This Mod Exists

When running **DMZ Ultra** alongside worldgen overhauls like **Terralith**, **Create**, **Quark**, **Croptopia**, or **The Great Outdoors**, two severe worldgen issues can occur:
1. DMZ Ultra's structure site validators (`PlaceGround`, `QuincyChapel`, `FittedSites`, and `0.7.0+` `SchoolPlace`) treat Terralith persistent canopies (`persistent=true` leaves), Terralith surface blocks (basalt, calcite, blackstone, terracotta, dripstone), waterlogged aquatic plants, wide/slanted trees, and modded wild flora as "player-built blocks" — rejecting valid sites or stalling chunk surveys.
2. DMZ Ultra's `StructureGuard` can treat natural underground worldgen replacements (caves, geodes, Ancient Cities, untagged modded ores, Create/Quark stones, DMZ planet stone) as damage to protected structures, overwriting terrain back to raw stone or spawning thousands of dropped items and XP orbs.

---

## Features & Cross-Version Architecture

### 1. Universal `DmzUltraFixMixinPlugin` (`0.5+` / `0.6.1` / `0.7.0+`)
- Inspects available DMZ Ultra target classes at class-load time using `IMixinConfigPlugin`, so a **single universal JAR** works seamlessly across DMZ Ultra `0.5.x`, `0.6.1`, and `0.7.0+` (automatically skipping `SchoolPlaceMixin` on `0.6.1` and activating it on `0.7.0+`).

### 2. Modded Terrain & Flora Recognition
- **`PlaceGroundMixin`** (`[bleach.places]`: Karakura Town, Fake Karakura, Karakura High, Soul Society, Hueco Mundo)
- **`QuincyChapelMixin`** (DMZ Ultra `0.6.1+`)
- **`FittedSitesMixin`** (DMZ Ultra `0.6.1+`)
- **`SchoolPlaceMixin`** (Tokyo Jujutsu High, DMZ Ultra `0.7.0+`)
- Recognizes `#minecraft:leaves` (including `persistent=true` Terralith canopies), Terralith natural surface stones, wide/slanted tree branches and fallen logs, waterlogged aquatic plants, and modded wild flora/crops (never touching player farms or buildings).

### 3. `StructureGuardMixin` Protection
- Complements `StructureGuard.read()`, `same()`, `recordable()`, `accept()`, and `restore()` so underground filler, caves, geodes, Ancient Cities, Create/Quark stone variants, and untagged modded ores are never needlessly overwritten or dropped as loose items/XP — works on both new and existing worlds.

---

## Configuration (`config/dmz_ultra_worldgen_fix-common.toml`)

### `[BleachPlacesFix]`
| Option | Default | Description |
|---|---:|---|
| `fixPlaceGroundWorldgenCompatibility` | `true` | Master switch for `PlaceGround` Terralith & modded worldgen fixes |
| `acceptPersistentLeaves` | `true` | Treats all `#minecraft:leaves` (including `persistent=true`) as natural vegetation |
| `acceptModdedWildFlora` | `true` | Accepts modded wildflowers, wild crops (non-farmland), vines, moss, multi-layer snow, aquatic plants, and hollow logs |
| `acceptTerralithAndModdedGround` | `true` | Accepts Terralith natural surface blocks and modded natural stones (DMZ rocky stone, Create stones) |
| `expandNaturalTreeDetection` | `true` | Recognizes Terralith wide/slanted trees, fallen logs, and stumps while still refusing player structures |

### `[StructureGuardFix]`
| Option | Default | Description |
|---|---:|---|
| `ignoreWorldgenReplacementsOfNaturalTerrain` | `true` | Treats ores, geodes, caves, sculk, and Ancient City blocks replacing raw stone/deepslate as unchanged |
| `skipRecordingRawUndergroundFiller` | `true` | Avoids snapshotting raw underground filler blocks while keeping real structure blocks `kiProof` & repairable |
| `preventNonPlayerDropsOnRestore` | `true` | Drops resources on `StructureGuard.restore()` only for player-placed blocks (prevents ore/XP piles) |

### `[ExtendedWorldGenFix]`
| Option | Default | Description |
|---|---:|---|
| `fixJjkSchoolPlaceCompatibility` | `true` | Enables Terralith/modded worldgen compatibility for `SchoolPlace` (`0.7.0+`) |
| `fixQuincyChapelCompatibility` | `true` | Enables Terralith/modded worldgen compatibility for `QuincyChapel` (`0.6.1+`) |
| `fixFittedSitesCompatibility` | `true` | Enables Terralith/modded worldgen compatibility for `FittedSites` (`0.6.1+`) |

---

## Requirements & Compatibility

- **Minecraft:** `1.20.1`
- **Mod Loader:** Forge `47+`
- **Required Mod:** DMZ Ultra (`0.5+` — tested and verified on `0.6.1` and `0.7.0 PREALPHA`)
- **Side:** Server & Client (safe to add or remove anytime; does not add blocks, items, or entities)

---

## Building from Source

Requires **JDK 17** and **Python 3.10+**, plus a local Forge 1.20.1 libraries folder and a `dmzultra` JAR:

```bash
# Optional overrides (defaults to ~/curseforge/minecraft/Install/libraries and JDK 17 on PATH/JAVA_HOME)
set CF_LIBRARIES=path/to/forge/libraries
set DMZULTRA_JAR=path/to/dmzultra-0.6.1.jar
# Optional: also verify against 0.7.0+ in the same build run
set DMZULTRA_070_JAR=path/to/dmzultra-0.7.0.jar
python build.py
```

Outputs `build/libs/dmz_ultra_worldgen_fix-1.1.0.jar`, verifies all Mixin hook signatures via `javap` on both `0.6.1` and `0.7.0+`, and runs `DmzUltraFixSelfTest` (76 assertions across both classpaths).

---

## Related Dragon Mine Z Companion Mods

| Mod | CurseForge | GitHub |
|---|---|---|
| **DMZCA Perf Fix** | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dmzca-perf-fix) | [GitHub](https://github.com/FPGAMESBR/dmzca-perf-fix) |
| **DMZ Ultra WorldGen Fix** | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix) | [GitHub](https://github.com/FPGAMESBR/dmz-ultra-worldgen-fix) |
| **DMZ Spellbooks Regen Fix** | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dmz-spellbooks-regen-fix) | [GitHub](https://github.com/FPGAMESBR/dmz-spellbooks-regen-fix) |
| **DMZ Apothic & Vanilla Scaling** | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dmz-apothic-vanilla-scaling) | [GitHub](https://github.com/FPGAMESBR/dmz-apothic-vanilla-scaling) |

## License

Licensed under the [MIT License](LICENSE).
