package com.dmzultrafix;

import net.minecraftforge.common.ForgeConfigSpec;

public final class DmzUltraFixConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue FIX_PLACE_GROUND_COMPAT;
    public static final ForgeConfigSpec.BooleanValue ACCEPT_PERSISTENT_LEAVES;
    public static final ForgeConfigSpec.BooleanValue ACCEPT_MODDED_WILD_FLORA;
    public static final ForgeConfigSpec.BooleanValue ACCEPT_TERRALITH_AND_MODDED_GROUND;
    public static final ForgeConfigSpec.BooleanValue EXPAND_NATURAL_TREE_DETECTION;

    public static final ForgeConfigSpec.BooleanValue IGNORE_WORLDGEN_NATURAL_REPLACEMENTS;
    public static final ForgeConfigSpec.BooleanValue SKIP_RECORDING_RAW_UNDERGROUND_FILLER;
    public static final ForgeConfigSpec.BooleanValue PREVENT_NON_PLAYER_DROPS_ON_RESTORE;

    public static final ForgeConfigSpec.BooleanValue FIX_JJK_SCHOOL_PLACE_COMPAT;
    public static final ForgeConfigSpec.BooleanValue FIX_QUINCY_CHAPEL_COMPAT;
    public static final ForgeConfigSpec.BooleanValue FIX_FITTED_SITES_COMPAT;

    public static final ForgeConfigSpec.BooleanValue CACHE_CHUNK_GENERATOR_BASE_HEIGHT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment(
                "Fixes for DMZ Ultra [bleach.places] (Karakura Town, Fake Karakura, etc.) infinite chunk-survey lag",
                "caused by Terralith persistent leaves/surface blocks and modded wild flora (Croptopia, The Great Outdoors, Quark, Create, DMZ)."
        ).push("BleachPlacesFix");

        FIX_PLACE_GROUND_COMPAT = builder
                .comment("Master switch for PlaceGround Terralith & modded worldgen compatibility fixes.")
                .define("fixPlaceGroundWorldgenCompatibility", true);

        ACCEPT_PERSISTENT_LEAVES = builder
                .comment("Treat all #minecraft:leaves (including Terralith persistent=true canopies) as natural vegetation.")
                .define("acceptPersistentLeaves", true);

        ACCEPT_MODDED_WILD_FLORA = builder
                .comment("Treat modded wildflowers, wild crops (not on farmland), vines, moss carpet, multi-layer snow, aquatic plants, and Quark hollow logs as natural.")
                .define("acceptModdedWildFlora", true);

        ACCEPT_TERRALITH_AND_MODDED_GROUND = builder
                .comment("Treat Terralith natural surface blocks (blackstone, terracotta, basalt, calcite, dripstone, cobblestone, moss, snow_block) and modded natural stones (DMZ rocky stone, Create raw stones) as natural ground.")
                .define("acceptTerralithAndModdedGround", true);

        EXPAND_NATURAL_TREE_DETECTION = builder
                .comment("Allow Terralith wide/slanted tree branches, fallen horizontal logs, and natural stumps while still refusing player buildings.")
                .define("expandNaturalTreeDetection", true);

        builder.pop();

        builder.comment(
                "Fixes for DMZ Ultra StructureGuard dropping thousands of ores, rocks, and XP orbs near DMZ structures",
                "(e.g. Babidi's Ship, Goku's House, Cell Arena) and stalling the Server thread."
        ).push("StructureGuardFix");

        IGNORE_WORLDGEN_NATURAL_REPLACEMENTS = builder
                .comment("Treat ores, diorite, granite, andesite, gravel, dirt, calcite, tuff, sculk, caves, and Ancient City blocks replacing recorded raw stone/deepslate as unchanged. Works on existing saves too.")
                .define("ignoreWorldgenReplacementsOfNaturalTerrain", true);

        SKIP_RECORDING_RAW_UNDERGROUND_FILLER = builder
                .comment("Do not snapshot raw underground filler blocks (stone, deepslate, bedrock, gravel, granite, diorite, andesite, tuff, calcite, dripstone) in StructureGuard.read(). Keeps real structure blocks kiProof & repairable.")
                .define("skipRecordingRawUndergroundFiller", true);

        PREVENT_NON_PLAYER_DROPS_ON_RESTORE = builder
                .comment("Only call Block.dropResources inside StructureGuard.restore() for blocks actually placed by a player (never drop natural worldgen ores/rocks or XP orbs).")
                .define("preventNonPlayerDropsOnRestore", true);

        builder.pop();

        builder.comment(
                "Extended Terralith & modded worldgen compatibility for DMZ Ultra 0.6.1+ and 0.7.0+ structures",
                "(Tokyo Jujutsu High SchoolPlace, QuincyChapel, and FittedSites). Automatically skipped if absent in older DMZ Ultra versions."
        ).push("ExtendedWorldGenFix");

        FIX_JJK_SCHOOL_PLACE_COMPAT = builder
                .comment("Allow Tokyo Jujutsu High (SchoolPlace, DMZ Ultra 0.7.0+) to clear Terralith persistent leaves, surface blocks, waterlogged aquatic plants, and modded wild flora/stone cleanly.")
                .define("fixJjkSchoolPlaceCompatibility", true);

        FIX_QUINCY_CHAPEL_COMPAT = builder
                .comment("Allow QuincyChapel (DMZ Ultra 0.6.1+) to recognize Terralith persistent leaves, wide trees, surface blocks, and modded wild flora.")
                .define("fixQuincyChapelCompatibility", true);

        FIX_FITTED_SITES_COMPAT = builder
                .comment("Allow FittedSites (DMZ Ultra 0.6.1+) to treat Terralith persistent leaves and modded wild flora as natural wild blocks.")
                .define("fixFittedSitesCompatibility", true);

        builder.pop();

        builder.comment(
                "Worldgen performance optimizations for heavy terrain mods (DragonMineZ: Terra / dbplains, Terralith, BOP)",
                "during DMZ Ultra site surveys (PlaceBuilder, SchoolPlace, etc.)."
        ).push("PerformanceFix");

        CACHE_CHUNK_GENERATOR_BASE_HEIGHT = builder
                .comment("Cache pure NoiseBasedChunkGenerator base-height lookups per thread to avoid redundant density-function evaluations.")
                .define("cacheChunkGeneratorBaseHeight", true);

        builder.pop();

        SPEC = builder.build();
    }

    private DmzUltraFixConfig() {
    }

    public static boolean isPlaceGroundCompatEnabled() {
        return safeGet(FIX_PLACE_GROUND_COMPAT, true);
    }

    public static boolean isAcceptPersistentLeaves() {
        return isPlaceGroundCompatEnabled() && safeGet(ACCEPT_PERSISTENT_LEAVES, true);
    }

    public static boolean isAcceptModdedWildFlora() {
        return isPlaceGroundCompatEnabled() && safeGet(ACCEPT_MODDED_WILD_FLORA, true);
    }

    public static boolean isAcceptTerralithAndModdedGround() {
        return isPlaceGroundCompatEnabled() && safeGet(ACCEPT_TERRALITH_AND_MODDED_GROUND, true);
    }

    public static boolean isExpandNaturalTreeDetection() {
        return isPlaceGroundCompatEnabled() && safeGet(EXPAND_NATURAL_TREE_DETECTION, true);
    }

    public static boolean isIgnoreWorldgenNaturalReplacements() {
        return safeGet(IGNORE_WORLDGEN_NATURAL_REPLACEMENTS, true);
    }

    public static boolean isSkipRecordingRawUndergroundFiller() {
        return safeGet(SKIP_RECORDING_RAW_UNDERGROUND_FILLER, true);
    }

    public static boolean isPreventNonPlayerDropsOnRestore() {
        return safeGet(PREVENT_NON_PLAYER_DROPS_ON_RESTORE, true);
    }

    public static boolean isFixJjkSchoolPlaceCompat() {
        return isPlaceGroundCompatEnabled() && safeGet(FIX_JJK_SCHOOL_PLACE_COMPAT, true);
    }

    public static boolean isFixQuincyChapelCompat() {
        return isPlaceGroundCompatEnabled() && safeGet(FIX_QUINCY_CHAPEL_COMPAT, true);
    }

    public static boolean isFixFittedSitesCompat() {
        return isPlaceGroundCompatEnabled() && safeGet(FIX_FITTED_SITES_COMPAT, true);
    }

    public static boolean isCacheChunkGeneratorBaseHeight() {
        return safeGet(CACHE_CHUNK_GENERATOR_BASE_HEIGHT, true);
    }

    private static boolean safeGet(ForgeConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (IllegalStateException ignored) {
            return fallback;
        }
    }
}
