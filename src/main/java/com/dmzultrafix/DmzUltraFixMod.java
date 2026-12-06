package com.dmzultrafix;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DmzUltraFixMod.MOD_ID)
public final class DmzUltraFixMod {
    public static final String MOD_ID = "dmzultrafix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public DmzUltraFixMod() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                DmzUltraFixConfig.SPEC,
                "dmz_ultra_worldgen_fix-common.toml"
        );
        LOGGER.info("[DMZ Ultra WorldGen Fix] Loaded compatibility & performance patches for DMZ Ultra (Vanilla + DragonMineZ: Terra + Terralith + Biomes O' Plenty + StructureGuard).");
    }
}
