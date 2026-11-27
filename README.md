# DMZ Ultra WorldGen Fix

A universal Minecraft **Forge 1.20.1** worldgen compatibility fix (`modId: dmzultrafix`) for **DMZ Ultra (`0.5+`, `0.6.1`, and `0.7.0+`)**.

## Features

1. **Modded Terrain & Flora Compatibility (`PlaceGroundMixin`, `QuincyChapelMixin`, `FittedSitesMixin`, `SchoolPlaceMixin`):**
   - Expands DMZ Ultra's `PlaceGround` (`[bleach.places]`: Karakura Town, Karakura High, Soul Society, Hueco Mundo), `QuincyChapel`, `FittedSites`, and `SchoolPlace` (`0.7.0+` Tokyo Jujutsu High) to properly recognize **Terralith persistent leaves**, **Terralith surface blocks**, waterlogged aquatic plants, and modded wild flora/terrain while still protecting player-built structures and farms.
2. **StructureGuard Worldgen Protection (`StructureGuardMixin`):**
   - Complements DMZ Ultra's `StructureGuard` so caves, amethyst geodes, Ancient Cities, Create/Quark stone variants, untagged modded ores, and Dragon Mine Z planet terrain are never needlessly overwritten back to stone or dropped as loose item/XP piles.
3. **Cross-Version Mixin Plugin (`DmzUltraFixMixinPlugin`):**
   - Automatically detects target classes at class-load time so the same JAR works seamlessly across **DMZ Ultra `0.5.x`, `0.6.1`, and `0.7.0+`** (skipping `SchoolPlaceMixin` automatically on `0.6.1` and enabling it on `0.7.0+`).
- Configurable via `config/dmz_ultra_worldgen_fix-common.toml`.

## Requirements

- **Minecraft:** `1.20.1`
- **Forge:** `47+`
- **DMZ Ultra:** `0.5+` (verified on `0.6.1` and `0.7.0 PREALPHA`)

## Building from Source

Requires **JDK 17** and **Python 3.10+**, plus a local Forge 1.20.1 libraries folder and a `dmzultra` JAR:

```bash
# Optional overrides (defaults to ~/curseforge/minecraft/Install/libraries and JDK 17 on PATH/JAVA_HOME)
set CF_LIBRARIES=path/to/forge/libraries
set DMZULTRA_JAR=path/to/dmzultra-0.6.1.jar
# Optional: also verify against 0.7.0+ in the same run
set DMZULTRA_070_JAR=path/to/dmzultra-0.7.0.jar
python build.py
```

The compiled JAR is output to `build/libs/dmz_ultra_worldgen_fix-1.1.0.jar`, followed by Mixin bytecode verification and self-tests (`DmzUltraFixSelfTest`).

## License

Licensed under the [MIT License](LICENSE).
