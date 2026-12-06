package com.dmzultrafix;

import com.dmzultrafix.mixin.DmzUltraFixMixinPlugin;
import net.minecraft.resources.ResourceLocation;

/**
 * Automated unit tests for DmzUltraFixHelpers pure classification logic,
 * config defaults, and DmzUltraFixMixinPlugin cross-version gating (0.6.1 vs 0.7.0).
 */
public final class DmzUltraFixSelfTest {
    private static int passed = 0;

    private static void assertTrue(String label, boolean cond) {
        if (!cond) {
            throw new AssertionError("FAILED (expected true): " + label);
        }
        passed++;
    }

    private static void assertFalse(String label, boolean cond) {
        if (cond) {
            throw new AssertionError("FAILED (expected false): " + label);
        }
        passed++;
    }

    public static void main(String[] args) {
        // 1. Hollow log path classification (Quark hollow logs)
        assertTrue("quark hollow_oak_log", DmzUltraFixHelpers.isHollowLogPath("hollow_oak_log"));
        assertTrue("quark hollow_birch_log", DmzUltraFixHelpers.isHollowLogPath("hollow_birch_log"));
        assertTrue("quark hollow_cherry_log", DmzUltraFixHelpers.isHollowLogPath("hollow_cherry_log"));
        assertTrue("quark hollow_acacia_log", DmzUltraFixHelpers.isHollowLogPath("hollow_acacia_log"));
        assertFalse("normal oak_planks", DmzUltraFixHelpers.isHollowLogPath("oak_planks"));
        assertFalse("stripped_oak_log", DmzUltraFixHelpers.isHollowLogPath("stripped_oak_log"));

        // 2. Ore-like path classification (vanilla + AllTheOres + Mekanism + MysticalAgriculture + Powah)
        assertTrue("copper_ore", DmzUltraFixHelpers.isOreLikePath("copper_ore"));
        assertTrue("deepslate_tin_ore", DmzUltraFixHelpers.isOreLikePath("deepslate_tin_ore"));
        assertTrue("inferium_ore", DmzUltraFixHelpers.isOreLikePath("inferium_ore"));
        assertTrue("ore_tin", DmzUltraFixHelpers.isOreLikePath("ore_tin"));
        assertTrue("uraninite_ore_dense", DmzUltraFixHelpers.isOreLikePath("uraninite_ore_dense"));
        assertTrue("uraninite_ore_poor", DmzUltraFixHelpers.isOreLikePath("uraninite_ore_poor"));
        assertTrue("thorium_ore", DmzUltraFixHelpers.isOreLikePath("thorium_ore"));
        assertTrue("deepslate_ore_nickel", DmzUltraFixHelpers.isOreLikePath("deepslate_ore_nickel"));
        assertTrue("noctis_rozuli_ore_natural", DmzUltraFixHelpers.isOreLikePath("noctis_rozuli_ore_natural"));
        assertTrue("raw_osmium_block", DmzUltraFixHelpers.isOreLikePath("raw_osmium_block"));
        assertFalse("cyan_terracotta", DmzUltraFixHelpers.isOreLikePath("cyan_terracotta"));
        assertFalse("yellow_concrete", DmzUltraFixHelpers.isOreLikePath("yellow_concrete"));
        assertFalse("quartz_block", DmzUltraFixHelpers.isOreLikePath("quartz_block"));

        // 3. DMZ natural terrain vs built blocks (including 0.6 Beta Namek Exile Camp & Hell Prison terrain)
        assertTrue("dmz rocky_stone", DmzUltraFixHelpers.isDmzNaturalTerrainPath("rocky_stone"));
        assertTrue("dmz rocky_cobblestone", DmzUltraFixHelpers.isDmzNaturalTerrainPath("rocky_cobblestone"));
        assertTrue("dmz namek_grass_block", DmzUltraFixHelpers.isDmzNaturalTerrainPath("namek_grass_block"));
        assertTrue("dmz namek_dirt", DmzUltraFixHelpers.isDmzNaturalTerrainPath("namek_dirt"));
        assertTrue("dmz namek_stone", DmzUltraFixHelpers.isDmzNaturalTerrainPath("namek_stone"));
        assertTrue("dmz namek_deepslate", DmzUltraFixHelpers.isDmzNaturalTerrainPath("namek_deepslate"));
        assertTrue("dmz hell_deepstone", DmzUltraFixHelpers.isDmzNaturalTerrainPath("hell_deepstone"));
        assertTrue("dmz hell_ground", DmzUltraFixHelpers.isDmzNaturalTerrainPath("hell_ground"));
        assertTrue("dmz hell_stone", DmzUltraFixHelpers.isDmzNaturalTerrainPath("hell_stone"));
        assertTrue("dmz demon_rock", DmzUltraFixHelpers.isDmzNaturalTerrainPath("demon_rock"));
        assertTrue("dmz demon_realm_crust", DmzUltraFixHelpers.isDmzNaturalTerrainPath("demon_realm_crust"));
        assertTrue("dmz turquoise_rock", DmzUltraFixHelpers.isDmzNaturalTerrainPath("turquoise_rock"));
        assertTrue("dmz raw filler namek_stone", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("namek_stone"));
        assertTrue("dmz raw filler namek_deepslate", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("namek_deepslate"));
        assertTrue("dmz raw filler hell_deepstone", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("hell_deepstone"));
        assertTrue("dmz raw filler hell_stone", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("hell_stone"));
        assertFalse("dmz raw filler namek_grass_block", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("namek_grass_block"));
        assertFalse("dmz raw filler adobe_bricks", DmzUltraFixHelpers.isDmzRawUndergroundFillerPath("adobe_bricks"));
        assertFalse("dmz stone_brick", DmzUltraFixHelpers.isDmzNaturalTerrainPath("rocky_stone_bricks"));
        assertFalse("dmz stone_slab", DmzUltraFixHelpers.isDmzNaturalTerrainPath("rocky_stone_slab"));
        assertFalse("dmz white_concrete", DmzUltraFixHelpers.isDmzNaturalTerrainPath("white_concrete"));
        assertFalse("dmz lookout_tile", DmzUltraFixHelpers.isDmzNaturalTerrainPath("lookout_tile"));

        // 4. Built-block safety guard (player builds / DMZ Sparking cities / farms / BOP built blocks must NEVER look natural)
        assertTrue("white_concrete is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("white_concrete"));
        assertTrue("oak_slab is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("oak_slab"));
        assertTrue("stone_bricks is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("stone_bricks"));
        assertTrue("farmland is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("farmland"));
        assertTrue("oak_planks is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("oak_planks"));
        assertTrue("bop fir_planks is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("fir_planks"));
        assertTrue("bop pine_shelf is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("pine_shelf"));
        assertTrue("bop empyreal_sign is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("empyreal_sign"));
        assertTrue("bop redwood_wood is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("redwood_wood"));
        assertTrue("bop stripped_maple_log is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("stripped_maple_log"));
        assertTrue("bop potted_rose is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("potted_rose"));
        assertTrue("bop brimstone_bricks is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("brimstone_bricks"));
        assertTrue("bop polished_orpiment is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("polished_orpiment"));
        assertTrue("bop cut_white_sandstone is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("cut_white_sandstone"));
        assertTrue("bop smooth_black_sandstone is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("smooth_black_sandstone"));
        assertTrue("red_carpet is built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("red_carpet"));
        assertFalse("glowing_moss_carpet not built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("glowing_moss_carpet"));
        assertFalse("cabbage_crop not built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("cabbage_crop"));
        assertFalse("white_aster_3 not built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("white_aster_3"));
        assertFalse("rocky_mountain_dwarf_sunflower_3 not built", DmzUltraFixHelpers.looksLikeBuiltBlockPath("rocky_mountain_dwarf_sunflower_3"));

        // 4b. Biomes O' Plenty support (both 18.x release AND 19.x / 26.x backport blocks)
        assertTrue("bop ground white_sand", DmzUltraFixHelpers.isBopNaturalGroundPath("white_sand"));
        assertTrue("bop ground black_sand", DmzUltraFixHelpers.isBopNaturalGroundPath("black_sand"));
        assertTrue("bop ground orange_sand", DmzUltraFixHelpers.isBopNaturalGroundPath("orange_sand"));
        assertTrue("bop ground mossy_black_sand", DmzUltraFixHelpers.isBopNaturalGroundPath("mossy_black_sand"));
        assertTrue("bop ground origin_grass_block", DmzUltraFixHelpers.isBopNaturalGroundPath("origin_grass_block"));
        assertTrue("bop ground glowing_moss_block", DmzUltraFixHelpers.isBopNaturalGroundPath("glowing_moss_block"));
        assertTrue("bop ground dried_salt", DmzUltraFixHelpers.isBopNaturalGroundPath("dried_salt"));
        assertTrue("bop ground brimstone", DmzUltraFixHelpers.isBopNaturalGroundPath("brimstone"));
        assertTrue("bop ground thermal_calcite (backport)", DmzUltraFixHelpers.isBopNaturalGroundPath("thermal_calcite"));
        assertTrue("bop ground orpiment (backport)", DmzUltraFixHelpers.isBopNaturalGroundPath("orpiment"));
        assertTrue("bop ground sphalerite (backport)", DmzUltraFixHelpers.isBopNaturalGroundPath("sphalerite"));
        assertTrue("bop ground algal_end_stone (backport)", DmzUltraFixHelpers.isBopNaturalGroundPath("algal_end_stone"));
        assertFalse("bop ground rejects brimstone_bricks", DmzUltraFixHelpers.isBopNaturalGroundPath("brimstone_bricks"));
        assertFalse("bop ground rejects polished_sphalerite", DmzUltraFixHelpers.isBopNaturalGroundPath("polished_sphalerite"));
        assertTrue("bop filler brimstone", DmzUltraFixHelpers.isBopRawUndergroundFillerPath("brimstone"));
        assertTrue("bop filler sphalerite", DmzUltraFixHelpers.isBopRawUndergroundFillerPath("sphalerite"));
        assertFalse("bop filler rejects origin_grass_block", DmzUltraFixHelpers.isBopRawUndergroundFillerPath("origin_grass_block"));

        assertTrue("bop flora bramble", DmzUltraFixHelpers.isBopWildFloraPath("bramble"));
        assertTrue("bop flora bramble_leaves", DmzUltraFixHelpers.isBopWildFloraPath("bramble_leaves"));
        assertTrue("bop flora dead_branch", DmzUltraFixHelpers.isBopWildFloraPath("dead_branch"));
        assertTrue("bop flora barley", DmzUltraFixHelpers.isBopWildFloraPath("barley"));
        assertTrue("bop flora cattail", DmzUltraFixHelpers.isBopWildFloraPath("cattail"));
        assertTrue("bop flora reed", DmzUltraFixHelpers.isBopWildFloraPath("reed"));
        assertTrue("bop flora huge_clover_petal", DmzUltraFixHelpers.isBopWildFloraPath("huge_clover_petal"));
        assertTrue("bop flora glowing_moss_carpet", DmzUltraFixHelpers.isBopWildFloraPath("glowing_moss_carpet"));
        assertTrue("bop flora toadstool_block", DmzUltraFixHelpers.isBopWildFloraPath("toadstool_block"));
        assertTrue("bop flora pine_leaves (backport)", DmzUltraFixHelpers.isBopWildFloraPath("pine_leaves"));
        assertTrue("bop flora empyreal_leaves (backport)", DmzUltraFixHelpers.isBopWildFloraPath("empyreal_leaves"));
        assertTrue("bop flora maple_leaf_litter (backport)", DmzUltraFixHelpers.isBopWildFloraPath("maple_leaf_litter"));
        assertTrue("bop flora white_flower_petal_block (backport)", DmzUltraFixHelpers.isBopWildFloraPath("white_flower_petal_block"));
        assertTrue("bop flora endbloom (backport)", DmzUltraFixHelpers.isBopWildFloraPath("endbloom"));
        assertTrue("bop flora lavender", DmzUltraFixHelpers.isBopWildFloraPath("lavender"));
        assertTrue("bop flora marigold (backport)", DmzUltraFixHelpers.isBopWildFloraPath("marigold"));
        assertTrue("bop flora purple_wildflowers (backport)", DmzUltraFixHelpers.isBopWildFloraPath("purple_wildflowers"));
        assertFalse("bop flora rejects fir_planks", DmzUltraFixHelpers.isBopWildFloraPath("fir_planks"));
        assertFalse("bop flora rejects potted_marigold", DmzUltraFixHelpers.isBopWildFloraPath("potted_marigold"));
        assertFalse("bop flora rejects pine_shelf", DmzUltraFixHelpers.isBopWildFloraPath("pine_shelf"));

        assertTrue("bop flora orange_maple_leaf_pile (19.0.0.96)", DmzUltraFixHelpers.isBopWildFloraPath("orange_maple_leaf_pile"));
        assertTrue("bop flora red_maple_leaf_pile (19.0.0.96)", DmzUltraFixHelpers.isBopWildFloraPath("red_maple_leaf_pile"));
        assertTrue("bop flora yellow_maple_leaf_pile (19.0.0.96)", DmzUltraFixHelpers.isBopWildFloraPath("yellow_maple_leaf_pile"));
        assertTrue("bop soft red_maple_leaf_pile (19.0.0.96)", DmzUltraFixHelpers.isBopSoftPath("red_maple_leaf_pile"));
        assertTrue("bop soft glowing_moss_carpet", DmzUltraFixHelpers.isBopSoftPath("glowing_moss_carpet"));
        assertTrue("bop soft maple_leaf_litter", DmzUltraFixHelpers.isBopSoftPath("maple_leaf_litter"));
        assertTrue("bop soft willow_vine", DmzUltraFixHelpers.isBopSoftPath("willow_vine"));
        assertTrue("bop soft spanish_moss", DmzUltraFixHelpers.isBopSoftPath("spanish_moss"));
        assertTrue("bop aquatic reed", DmzUltraFixHelpers.isBopAquaticPath("reed"));
        assertTrue("bop aquatic cattail", DmzUltraFixHelpers.isBopAquaticPath("cattail"));
        assertTrue("bop aquatic huge_lily_pad", DmzUltraFixHelpers.isBopAquaticPath("huge_lily_pad"));
        assertTrue("bop aquatic sea_oats", DmzUltraFixHelpers.isBopAquaticPath("sea_oats"));

        // 4c. Alex's Mobs natural worldgen blocks (zero-dep ID matching) vs crafted blocks
        assertTrue("alexsmobs leafcutter_anthill", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("leafcutter_anthill"));
        assertTrue("alexsmobs leafcutter_ant_chamber", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("leafcutter_ant_chamber"));
        assertTrue("alexsmobs sand_circle", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("sand_circle"));
        assertTrue("alexsmobs red_sand_circle", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("red_sand_circle"));
        assertTrue("alexsmobs skunk_spray", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("skunk_spray"));
        assertFalse("alexsmobs rejects transmutation_table", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("transmutation_table"));
        assertFalse("alexsmobs rejects capsid", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("capsid"));
        assertFalse("alexsmobs rejects purpur_planks", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("purpur_planks"));
        assertFalse("alexsmobs rejects hummingbird_feeder", DmzUltraFixHelpers.isAlexsMobsNaturalBlockPath("hummingbird_feeder"));

        // 4d. SchoolPlace.worldsOwn BlockEntity ID checks (DMZ Ultra 0.7.0 ALPHA+)
        assertTrue("worldsOwn accepts alexsmobs:leafcutter_anthill",
                DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntityId(new ResourceLocation("alexsmobs", "leafcutter_anthill")));
        assertTrue("worldsOwn accepts alexsmobs:leafcutter_ant_chamber",
                DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntityId(new ResourceLocation("alexsmobs", "leafcutter_ant_chamber")));
        assertFalse("worldsOwn rejects minecraft:chest",
                DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntityId(new ResourceLocation("minecraft", "chest")));
        assertFalse("worldsOwn rejects alexsmobs:capsid",
                DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntityId(new ResourceLocation("alexsmobs", "capsid")));
        assertFalse("worldsOwn rejects dragonminez:dragon_ball",
                DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntityId(new ResourceLocation("dragonminez", "dragon_ball")));
        assertFalse("worldsOwn null safe", DmzUltraFixHelpers.isExtendedWorldsOwnBlockEntity(null));
        assertFalse("unstrippedLog null safe", DmzUltraFixHelpers.isUnstrippedNaturalLog(null));

        // 5. Config defaults when ForgeConfigSpec is unbound (safe fallback)
        assertTrue("config placeGround default true", DmzUltraFixConfig.isPlaceGroundCompatEnabled());
        assertTrue("config persistentLeaves default true", DmzUltraFixConfig.isAcceptPersistentLeaves());
        assertTrue("config moddedWildFlora default true", DmzUltraFixConfig.isAcceptModdedWildFlora());
        assertTrue("config terralithGround default true", DmzUltraFixConfig.isAcceptTerralithAndModdedGround());
        assertTrue("config expandTree default true", DmzUltraFixConfig.isExpandNaturalTreeDetection());
        assertTrue("config ignoreWorldgen default true", DmzUltraFixConfig.isIgnoreWorldgenNaturalReplacements());
        assertTrue("config skipUnderground default true", DmzUltraFixConfig.isSkipRecordingRawUndergroundFiller());
        assertTrue("config preventDrops default true", DmzUltraFixConfig.isPreventNonPlayerDropsOnRestore());
        assertTrue("config fixJjkSchool default true", DmzUltraFixConfig.isFixJjkSchoolPlaceCompat());
        assertTrue("config fixQuincyChapel default true", DmzUltraFixConfig.isFixQuincyChapelCompat());
        assertTrue("config fixFittedSites default true", DmzUltraFixConfig.isFixFittedSitesCompat());
        assertTrue("config cacheBaseHeight default true", DmzUltraFixConfig.isCacheChunkGeneratorBaseHeight());

        // 5b. DragonMineZ: Terra (dbplains) giant bamboo trunk & ChunkGeneratorBaseHeightCache checks
        assertTrue("dbplains bamboo_block trunk", DmzUltraFixHelpers.isDbTerraBambooTrunkPath("bamboo_block"));
        assertTrue("dbplains stripped_bamboo_block trunk", DmzUltraFixHelpers.isDbTerraBambooTrunkPath("stripped_bamboo_block"));
        assertFalse("dbplains rejects bamboo_planks", DmzUltraFixHelpers.isDbTerraBambooTrunkPath("bamboo_planks"));
        assertFalse("dbTerraBamboo null safe", DmzUltraFixHelpers.isDbTerraBambooTrunk(null));

        ChunkGeneratorBaseHeightCache.clearThreadLocal();
        Object genA = new Object();
        Object genB = new Object();
        Object rsA = new Object();
        Object rsB = new Object();
        assertTrue("baseHeightCache initial miss",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, -64, 384, 120, -340, 2) == Integer.MIN_VALUE);
        ChunkGeneratorBaseHeightCache.put(genA, rsA, -64, 384, 120, -340, 2, 74);
        assertTrue("baseHeightCache exact hit",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, -64, 384, 120, -340, 2) == 74);
        assertTrue("baseHeightCache isolates heightmapKind",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, -64, 384, 120, -340, 0) == Integer.MIN_VALUE);
        assertTrue("baseHeightCache isolates negative coords",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, -64, 384, -120, 340, 2) == Integer.MIN_VALUE);
        assertTrue("baseHeightCache isolates randomState",
                ChunkGeneratorBaseHeightCache.get(genA, rsB, -64, 384, 120, -340, 2) == Integer.MIN_VALUE);
        assertTrue("baseHeightCache isolates generator",
                ChunkGeneratorBaseHeightCache.get(genB, rsA, -64, 384, 120, -340, 2) == Integer.MIN_VALUE);
        assertTrue("baseHeightCache isolates minY",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, 0, 256, 120, -340, 2) == Integer.MIN_VALUE);
        ChunkGeneratorBaseHeightCache.put(genA, rsA, -64, 384, -5000, 9000, 3, 63);
        assertTrue("baseHeightCache negative coord hit",
                ChunkGeneratorBaseHeightCache.get(genA, rsA, -64, 384, -5000, 9000, 3) == 63);
        ChunkGeneratorBaseHeightCache.clearThreadLocal();

        // 6. Null safety on BlockState helpers
        assertFalse("null naturalLeaves", DmzUltraFixHelpers.isExtendedNaturalLeaves(null));
        assertFalse("null vegetation", DmzUltraFixHelpers.isExtendedWildVegetation(null));
        assertFalse("null soft", DmzUltraFixHelpers.isExtendedSoft(null));
        assertFalse("null aquatic", DmzUltraFixHelpers.isExtendedAquaticLiquid(null));
        assertFalse("null natural", DmzUltraFixHelpers.isExtendedNaturalGround(null));
        assertFalse("null rawUnderground", DmzUltraFixHelpers.isRawUndergroundFiller(null));
        assertFalse("null worldgenReplacement", DmzUltraFixHelpers.isNaturalWorldgenReplacement(null, null));
        assertTrue("null neverDrop", DmzUltraFixHelpers.isNeverDropNaturalBlock(null));

        // 7. Cross-version IMixinConfigPlugin safety checks
        DmzUltraFixMixinPlugin plugin = new DmzUltraFixMixinPlugin();
        assertFalse("plugin rejects null target", plugin.shouldApplyMixin(null, "com.dmzultrafix.mixin.SchoolPlaceMixin"));
        assertFalse("plugin rejects empty target", plugin.shouldApplyMixin("", "com.dmzultrafix.mixin.SchoolPlaceMixin"));
        assertFalse("plugin rejects nonexistent class", plugin.shouldApplyMixin("com.dmzultra.nonexistent.FakeTarget", "com.dmzultrafix.mixin.FakeMixin"));

        String mode = args.length >= 2 && "--mode".equals(args[0]) ? args[1] : "";
        if ("0.6.1".equals(mode) || "0.7.0".equals(mode)) {
            assertTrue("[" + mode + "] PlaceGround present", plugin.shouldApplyMixin("com.dmzultra.r3.bleachworld.places.PlaceGround", "com.dmzultrafix.mixin.PlaceGroundMixin"));
            assertTrue("[" + mode + "] StructureGuard present", plugin.shouldApplyMixin("com.dmzultra.structures.StructureGuard", "com.dmzultrafix.mixin.StructureGuardMixin"));
            assertTrue("[" + mode + "] FittedSites present", plugin.shouldApplyMixin("com.dmzultra.structures.FittedSites", "com.dmzultrafix.mixin.FittedSitesMixin"));
            assertTrue("[" + mode + "] QuincyChapel present", plugin.shouldApplyMixin("com.dmzultra.r3.quincy.chapel.QuincyChapel", "com.dmzultrafix.mixin.QuincyChapelMixin"));
            if ("0.6.1".equals(mode)) {
                assertFalse("[0.6.1] SchoolPlace cleanly skipped", plugin.shouldApplyMixin("com.dmzultra.jjk.school.place.SchoolPlace", "com.dmzultrafix.mixin.SchoolPlaceMixin"));
            } else {
                assertTrue("[0.7.0] SchoolPlace active", plugin.shouldApplyMixin("com.dmzultra.jjk.school.place.SchoolPlace", "com.dmzultrafix.mixin.SchoolPlaceMixin"));
            }
        }

        System.out.println("ALL " + passed + " UNIT ASSERTIONS PASSED!" + (mode.isEmpty() ? "" : " (mode=" + mode + ")"));
    }
}
