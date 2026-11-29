# DMZ Ultra WorldGen Fix

[![CurseForge](https://img.shields.io/badge/CurseForge-Download-F16436?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix)
[![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix)
[![Forge 47+](https://img.shields.io/badge/Loader-Forge%2047%2B-1E3A5F?style=for-the-badge)](https://files.minecraftforge.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

> **Official Download (CurseForge):** https://www.curseforge.com/minecraft/mc-mods/dmz-ultra-worldgen-fix

A universal Minecraft **Forge 1.20.1** worldgen compatibility fix (`modId: dmzultrafix`) for **DMZ Ultra (`0.5+`, `0.6.1`, and `0.7.0+`)**, **Vanilla**, **Terralith**, **Biomes O' Plenty (`18.x` release & `19.x+` backports)**, and modded terrain/flora modpacks.

---

## Why This Mod Exists

When running **DMZ Ultra** alongside worldgen overhauls like **Terralith**, **Biomes O' Plenty**, **Create**, **Quark**, **Croptopia**, or **The Great Outdoors**, three worldgen issues can occur:
1. DMZ Ultra's structure site validators (`PlaceGround`, `QuincyChapel`, `FittedSites`, and `0.7.0+` `SchoolPlace`) treat Terralith persistent canopies (`persistent=true` leaves), Terralith surface blocks (basalt, calcite, blackstone, terracotta, dripstone), Biomes O' Plenty natural ground/flora (`white_sand`, `black_sand`, `orange_sand`, `dried_salt`, `brimstone`, `origin_grass_block`, `glowing_moss_block`, `bramble`, `dead_branch`, `barley`, `cattail`, `reed`, `huge_clover_petal`, `maple_leaf_litter`, `thermal_calcite`, `orpiment`, `sphalerite`, etc.), waterlogged aquatic plants, and wide/slanted trees as "player-built blocks" — rejecting valid sites or stalling chunk surveys.
2. DMZ Ultra's `Capsule Corp` biome tag (`#dmzultra:has_structure/capsule_corp`) only includes 7 vanilla biomes by default, making Capsule Corp much rarer when Terralith or Biomes O' Plenty occupy most of the Overworld.
3. DMZ Ultra's `StructureGuard` can treat natural underground worldgen replacements (caves, geodes, Ancient Cities, untagged modded ores, Create/Quark stones, Biomes O' Plenty terrain, DMZ planet stone) as damage to protected structures, overwriting terrain back to raw stone or spawning thousands of dropped items and XP orbs.

---

## Features & Cross-Version Architecture

### 1. Universal `DmzUltraFixMixinPlugin` (`0.5+` / `0.6.1` / `0.7.0+`)
- Inspects available DMZ Ultra target classes at class-load time using `IMixinConfigPlugin`, so a **single universal JAR** works seamlessly across DMZ Ultra `0.5.x`, `0.6.1`, and `0.7.0+` (automatically skipping `SchoolPlaceMixin` on `0.6.1` and activating it on `0.7.0+`).

### 2. Modded Terrain & Flora Recognition (Vanilla + Terralith + Biomes O' Plenty)
- **`PlaceGroundMixin`** (`[bleach.places]`: Karakura Town, Fake Karakura, Karakura High, Soul Society, Hueco Mundo)
- **`QuincyChapelMixin`** (DMZ Ultra `0.6.1+`)
- **`FittedSitesMixin`** (DMZ Ultra `0.6.1+` — clears wild Terralith/BOP foliage inside the current chunk while preserving the structure's own decorative `persistent=true` courtyard trees and hedges in neighboring chunks, such as Capsule Corp's birch/oak/azalea trees)
- **`SchoolPlaceMixin`** (Tokyo Jujutsu High, DMZ Ultra `0.7.0 ALPHA+` — expands `vegetation`, `soft`, `liquid`, `natural`, `worldsOwn` for wild Alex's Mobs anthill BlockEntities, and `growth` for slanted Terralith & dead BOP trees)
- Recognizes `#minecraft:leaves` (including `persistent=true` canopies), Terralith natural surface stones, **Biomes O' Plenty** natural surface blocks, sands, mosses, wild flora, brambles, dead branches, leaf piles, aquatic plants, and newer backport blocks (`pine`/`maple`/`empyreal`/`thermal_calcite`/`orpiment`/`sphalerite`), **Alex's Mobs** natural wild blocks (`leafcutter_anthill`, `leafcutter_ant_chamber`, `sand_circle`, zero dependency), wide/slanted tree branches and fallen logs, while explicitly protecting player-built planks, slabs, stairs, shelves, signs, fences, doors, bricks, polished blocks, villages, and farms.

### 3. Additive Optional Biome Tag for Capsule Corp (`v1.1.1`)
- Bundles `data/dmzultra/tags/worldgen/biome/has_structure/capsule_corp.json` (`replace: false`, all entries `required: false`) adding 26 Overworld Biomes O' Plenty biomes and 20 Overworld Terralith biomes alongside vanilla biomes — completely ignored with zero errors when Terralith or Biomes O' Plenty is not installed.

### 4. `StructureGuardMixin` Protection
- Complements `StructureGuard.read()`, `same()`, `recordable()`, `accept()`, and `restore()` so underground filler, caves, geodes, Ancient Cities, Create/Quark stone variants, Biomes O' Plenty terrain, and untagged modded ores are never needlessly overwritten or dropped as loose items/XP — works on both new and existing worlds.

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
- **Required Mod:** DMZ Ultra (`0.5+` — tested and verified on `0.6.1`, `0.6.2`, and `0.7.0 ALPHA`)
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

Outputs `build/libs/dmz_ultra_worldgen_fix-1.1.2.jar`, verifies all Mixin hook signatures via `javap`, validates the optional `capsule_corp` biome tag, and runs `DmzUltraFixSelfTest` (150+ assertions) against both DMZ Ultra `0.6.x` and `0.7.0 ALPHA`.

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
