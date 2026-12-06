package com.dmzultrafix;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.BigDripleafStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.HangingRootsBlock;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SporeBlossomBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.Set;

/**
 * Pure classification helpers for DMZ Ultra compatibility patches.
 * Uses Minecraft 1.20.1 SRG identifiers directly so no refmap is required.
 */
public final class DmzUltraFixHelpers {

    /**
     * Vanilla / Terralith natural surface ground blocks that PlaceGround.natural() misses.
     * Deliberately excludes concrete, bricks, planks, slabs, stairs, farmland, dirt_path, wool, and glass
     * so player builds, farms, vanilla villages, DMZ structures, and DMZ Sparking cities remain protected.
     */
    private static final Set<String> TERRALITH_NATURAL_MINECRAFT_PATHS = Set.of(
            "cobblestone",
            "mossy_cobblestone",
            "cobbled_deepslate",
            "blackstone",
            "gilded_blackstone",
            "basalt",
            "smooth_basalt",
            "calcite",
            "tuff",
            "dripstone_block",
            "pointed_dripstone",
            "amethyst_block",
            "budding_amethyst",
            "smooth_sandstone",
            "smooth_red_sandstone",
            "sandstone",
            "red_sandstone",
            "mud",
            "packed_mud",
            "moss_block",
            "muddy_mangrove_roots",
            "clay",
            "rooted_dirt",
            "coarse_dirt",
            "podzol",
            "mycelium",
            "snow_block",
            "powder_snow",
            "ice",
            "packed_ice",
            "blue_ice",
            "magma_block",
            "netherrack",
            "soul_sand",
            "soul_soil",
            "obsidian",
            "sculk",
            "gravel",
            "sand",
            "red_sand",
            "stone",
            "deepslate",
            "granite",
            "diorite",
            "andesite",
            "dirt",
            "grass_block",
            "bedrock"
    );

    /**
     * Natural stone types generated in worldgen by Create and Quark.
     */
    private static final Set<String> MODDED_NATURAL_STONES = Set.of(
            "create:ochrum",
            "create:asurine",
            "create:crimsite",
            "create:limestone",
            "create:scoria",
            "create:scorchia",
            "create:veridium",
            "quark:jasper",
            "quark:limestone",
            "quark:shale",
            "quark:myalite",
            "quark:permafrost",
            "quark:brimstone",
            "quark:dusky_myalite",
            "powah:dry_ice",
            "the_great_outdoors:sinter_geyserite",
            "the_great_outdoors:sulfic_geyserite"
    );

    /**
     * Raw underground terrain filler blocks snapshotted during StructureStart.placeInChunk
     * BEFORE ore/rock-blob/cave/Ancient City feature generation runs.
     * Deliberately excludes terracotta, concrete, quartz, wool, bricks, planks, grass_block, sand
     * so actual DMZ structure builds (Babidi's Ship, Kami's Lookout, Kame House) stay fully guarded.
     */
    private static final Set<String> RAW_UNDERGROUND_FILLER_MINECRAFT_PATHS = Set.of(
            "stone",
            "deepslate",
            "bedrock",
            "granite",
            "diorite",
            "andesite",
            "tuff",
            "calcite",
            "dripstone_block",
            "gravel",
            "netherrack",
            "end_stone"
    );

    /**
     * Recorded natural terrain blocks that may legally be replaced by post-structure worldgen
     * (ores, rock blobs, gravel, dirt, caves, sculk, Ancient City, modded worldgen) in EXISTING saves.
     */
    private static final Set<String> RECORDED_NATURAL_TERRAIN_MINECRAFT_PATHS = Set.of(
            "stone",
            "deepslate",
            "bedrock",
            "granite",
            "diorite",
            "andesite",
            "tuff",
            "calcite",
            "dripstone_block",
            "gravel",
            "dirt",
            "grass_block",
            "coarse_dirt",
            "podzol",
            "rooted_dirt",
            "mycelium",
            "clay",
            "mud",
            "sand",
            "red_sand",
            "sandstone",
            "red_sandstone",
            "netherrack",
            "end_stone",
            "snow_block",
            "ice",
            "packed_ice",
            "blue_ice"
    );

    /**
     * Vanilla blocks placed by post-structure worldgen features (caves, geodes, dripstone,
     * Ancient City, mineshaft/dungeon natural decor) over raw stone/deepslate.
     */
    private static final Set<String> POST_GEN_FEATURE_MINECRAFT_PATHS = Set.of(
            "stone",
            "deepslate",
            "granite",
            "diorite",
            "andesite",
            "tuff",
            "calcite",
            "dripstone_block",
            "pointed_dripstone",
            "gravel",
            "dirt",
            "grass_block",
            "coarse_dirt",
            "podzol",
            "rooted_dirt",
            "clay",
            "mud",
            "sand",
            "red_sand",
            "cobblestone",
            "mossy_cobblestone",
            "cobbled_deepslate",
            "obsidian",
            "amethyst_block",
            "budding_amethyst",
            "amethyst_cluster",
            "small_amethyst_bud",
            "medium_amethyst_bud",
            "large_amethyst_bud",
            "smooth_basalt",
            "basalt",
            "blackstone",
            "glow_lichen",
            "moss_block",
            "moss_carpet",
            "sculk",
            "sculk_vein",
            "sculk_catalyst",
            "sculk_sensor",
            "sculk_shrieker",
            "deepslate_bricks",
            "cracked_deepslate_bricks",
            "deepslate_tiles",
            "cracked_deepslate_tiles",
            "polished_deepslate",
            "chiseled_deepslate",
            "reinforced_deepslate",
            "deepslate_brick_stairs",
            "deepslate_brick_slab",
            "deepslate_brick_wall",
            "deepslate_tile_stairs",
            "deepslate_tile_slab",
            "deepslate_tile_wall",
            "polished_deepslate_stairs",
            "polished_deepslate_slab",
            "polished_deepslate_wall",
            "gray_wool",
            "blue_wool",
            "soul_lantern",
            "soul_fire",
            "soul_sand",
            "soul_soil",
            "candle",
            "snow",
            "snow_block",
            "powder_snow",
            "ice",
            "packed_ice",
            "blue_ice",
            "magma_block",
            "infested_stone",
            "infested_deepslate",
            "infested_cobblestone",
            "raw_iron_block",
            "raw_copper_block",
            "raw_gold_block"
    );

    private DmzUltraFixHelpers() {
    }

    public static ResourceLocation blockId(BlockState state) {
        if (state == null) {
            return null;
        }
        return BuiltInRegistries.f_256975_.m_7981_(state.m_60734_());
    }

    // -------------------------------------------------------------------------
    // 1. PlaceGround & WorldGen compatibility helpers (Bleach / JJK / FittedSites)
    // -------------------------------------------------------------------------

    /**
     * Treats any non-fluid leaf block (including Terralith persistent=true leaves)
     * as natural foliage for FittedSites.naturalLeaves().
     */
    public static boolean isExtendedNaturalLeaves(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        if (!DmzUltraFixConfig.isAcceptPersistentLeaves()) {
            return false;
        }
        if (!state.m_60819_().m_76178_()) {
            return false;
        }
        return state.m_60734_() instanceof LeavesBlock || state.m_204336_(BlockTags.f_13035_);
    }

    public static boolean isExtendedWildVegetation(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        Block block = state.m_60734_();
        if (block instanceof FarmBlock || block instanceof FlowerPotBlock) {
            return false;
        }
        // Persistent and non-persistent leaves (fixes Terralith custom trees!)
        if (DmzUltraFixConfig.isAcceptPersistentLeaves()) {
            if (block instanceof LeavesBlock || state.m_204336_(BlockTags.f_13035_)) {
                return state.m_60819_().m_76178_();
            }
        }
        if (!DmzUltraFixConfig.isAcceptModdedWildFlora()) {
            return false;
        }
        if (!state.m_60819_().m_76178_()) {
            return false;
        }
        // Vanilla + modded bushes, flowers, ferns, saplings, wild crops (player farms stay protected by FarmBlock underneath!)
        if (block instanceof BushBlock
                || block instanceof VineBlock
                || block instanceof GrowingPlantBlock
                || block instanceof SporeBlossomBlock
                || block instanceof MultifaceBlock
                || block instanceof BigDripleafBlock
                || block instanceof BigDripleafStemBlock
                || block instanceof SmallDripleafBlock
                || block instanceof PinkPetalsBlock
                || block instanceof SugarCaneBlock
                || block instanceof CactusBlock
                || block instanceof BambooStalkBlock
                || block instanceof BambooSaplingBlock
                || block instanceof WaterlilyBlock
                || block instanceof HangingRootsBlock
                || block instanceof AzaleaBlock
                || block instanceof MangroveRootsBlock) {
            return true;
        }
        if (state.m_204336_(BlockTags.f_13041_)      // flowers
                || state.m_204336_(BlockTags.f_13104_)  // saplings
                || state.m_204336_(BlockTags.f_13073_)  // crops (wild croptopia on grass; farmland below protects player farms!)
                || state.m_204336_(BlockTags.f_144275_) // cave_vines
                || state.m_204336_(BlockTags.f_278411_)) { // replaceable_by_trees
            return true;
        }
        ResourceLocation id = blockId(state);
        if (id != null) {
            String ns = id.m_135827_();
            String path = id.m_135815_();
            if (isHollowLogPath(path)) {
                return true;
            }
            if ("minecraft".equals(ns) && (
                    "moss_carpet".equals(path)
                            || "mushroom_stem".equals(path)
                            || "red_mushroom_block".equals(path)
                            || "brown_mushroom_block".equals(path))) {
                return true;
            }
            // Modded wildflowers/bushes/crops that do not extend BushBlock (exclude geyserite ground blocks)
            if (("the_great_outdoors".equals(ns) || "croptopia".equals(ns))
                    && !looksLikeBuiltBlockPath(path)
                    && !path.contains("geyserite")) {
                return true;
            }
            if ("biomesoplenty".equals(ns) && isBopWildFloraPath(path)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isExtendedSoft(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        if (!DmzUltraFixConfig.isAcceptModdedWildFlora()) {
            return false;
        }
        if (!state.m_60819_().m_76178_()) {
            return false;
        }
        Block block = state.m_60734_();
        // Multi-layer snow (SnowLayerBlock layers >= 2 fails canBeReplaced() in vanilla PlaceGround!)
        if (block instanceof SnowLayerBlock) {
            return true;
        }
        ResourceLocation id = blockId(state);
        if (id != null) {
            String ns = id.m_135827_();
            String path = id.m_135815_();
            if ("minecraft".equals(ns)) {
                if ("moss_carpet".equals(path) || "powder_snow".equals(path) || "vine".equals(path) || "glow_lichen".equals(path) || "sculk_vein".equals(path)) {
                    return true;
                }
            } else if ("biomesoplenty".equals(ns) && isBopSoftPath(path)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isExtendedAquaticLiquid(BlockState state) {
        if (state == null || !DmzUltraFixConfig.isAcceptModdedWildFlora()) {
            return false;
        }
        if (state.m_60819_().m_76178_()) {
            return false;
        }
        Block block = state.m_60734_();
        // Underwater/waterlogged natural plants, roots, dripleaves (Terralith/BOP swamps & rivers), and leaves.
        // Excludes waterlogged chests, stairs, slabs, fences, trapdoors, and doors so underwater player builds stay BUILT.
        if (block instanceof SeagrassBlock
                || block instanceof TallSeagrassBlock
                || block instanceof KelpBlock
                || block instanceof KelpPlantBlock
                || block instanceof SeaPickleBlock
                || block instanceof BaseCoralPlantTypeBlock
                || block instanceof BigDripleafBlock
                || block instanceof BigDripleafStemBlock
                || block instanceof SmallDripleafBlock
                || block instanceof MangroveRootsBlock
                || block instanceof LeavesBlock
                || block instanceof BushBlock
                || block instanceof MultifaceBlock
                || block instanceof HangingRootsBlock
                || block instanceof PointedDripstoneBlock
                || state.m_204336_(BlockTags.f_13035_)
                || state.m_204336_(BlockTags.f_13041_)) {
            return true;
        }
        ResourceLocation id = blockId(state);
        return id != null && "biomesoplenty".equals(id.m_135827_()) && isBopAquaticPath(id.m_135815_());
    }

    public static boolean isExtendedNaturalGround(BlockState state) {
        if (state == null || state.m_60795_()) {
            return false;
        }
        if (!DmzUltraFixConfig.isAcceptTerralithAndModdedGround()) {
            return false;
        }
        if (!state.m_60819_().m_76178_()) {
            return false;
        }
        // Allow specific natural worldgen blocks that own a BlockEntity (e.g. Alex's Mobs leafcutter anthill)
        ResourceLocation earlyId = blockId(state);
        if (earlyId != null && "alexsmobs".equals(earlyId.m_135827_()) && isAlexsMobsNaturalBlockPath(earlyId.m_135815_())) {
            return true;
        }
        if (state.m_155947_()) {
            return false;
        }
        Block block = state.m_60734_();
        if (block instanceof FarmBlock || block instanceof FlowerPotBlock) {
            return false;
        }
        // Protect player-built structural shapes explicitly
        if (state.m_204336_(BlockTags.f_13090_)      // planks
                || state.m_204336_(BlockTags.f_13031_) // slabs
                || state.m_204336_(BlockTags.f_13030_) // stairs
                || state.m_204336_(BlockTags.f_13039_) // fences
                || state.m_204336_(BlockTags.f_13032_) // walls
                || state.m_204336_(BlockTags.f_13103_) // doors
                || state.m_204336_(BlockTags.f_13089_) // wool
                || state.m_204336_(BlockTags.f_13091_)) { // stone_bricks
            return false;
        }

        // Standard natural ground tags
        if (state.m_204336_(BlockTags.f_198156_)       // terracotta (Terralith badlands/mesa/painted peaks)
                || state.m_204336_(BlockTags.f_13061_) // base_stone_overworld
                || state.m_204336_(BlockTags.f_144274_)// dirt
                || state.m_204336_(BlockTags.f_13029_) // sand
                || state.m_204336_(BlockTags.f_144279_)// snow
                || state.m_204336_(BlockTags.f_13057_) // mushroom_grow_block
                || state.m_204336_(BlockTags.f_144276_)// moss_replaceable
                || state.m_204336_(BlockTags.f_215823_)// sculk_replaceable
                || state.m_204336_(BlockTags.f_144277_)// lush_ground_replaceable
                || state.m_204336_(BlockTags.f_198159_)// azalea_root_replaceable
                || state.m_204336_(Tags.Blocks.ORES)
                || state.m_204336_(Tags.Blocks.STONE)
                || state.m_204336_(Tags.Blocks.GRAVEL)
                || state.m_204336_(Tags.Blocks.SAND)
                || state.m_204336_(Tags.Blocks.SANDSTONE)
                || state.m_204336_(Tags.Blocks.NETHERRACK)
                || state.m_204336_(Tags.Blocks.END_STONES)
                || state.m_204336_(Tags.Blocks.COBBLESTONE_NORMAL)
                || state.m_204336_(Tags.Blocks.COBBLESTONE_MOSSY)
                || state.m_204336_(Tags.Blocks.COBBLESTONE_DEEPSLATE)) {
            return true;
        }

        ResourceLocation id = blockId(state);
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_();
        String path = id.m_135815_();
        if ("minecraft".equals(ns)) {
            return TERRALITH_NATURAL_MINECRAFT_PATHS.contains(path);
        }
        if (MODDED_NATURAL_STONES.contains(ns + ":" + path)) {
            return true;
        }
        // Untagged modded worldgen ores & raw ore blocks (e.g. create_new_age:thorium_ore, powah:uraninite_ore_poor)
        if (!looksLikeBuiltBlockPath(path) && isOreLikePath(path)) {
            return true;
        }
        if ("dragonminez".equals(ns)) {
            return isDmzNaturalTerrainPath(path);
        }
        if ("biomesoplenty".equals(ns)) {
            return isBopNaturalGroundPath(path);
        }
        return false;
    }

    /**
     * Expanded natural-tree check when PlaceGround.tree() fails on Terralith wide/slanted branches,
     * Quark hollow logs, or fallen forest logs. Still rejects player cabins/builds.
     */
    public static boolean isExtendedNaturalTreeLog(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null || !DmzUltraFixConfig.isExpandNaturalTreeDetection()) {
            return false;
        }
        if (!level.m_46749_(pos)) {
            return false;
        }
        BlockState here = level.m_8055_(pos);
        ResourceLocation id = blockId(here);
        if (id != null && isHollowLogPath(id.m_135815_())) {
            return true;
        }
        boolean isBambooTrunk = isDbTerraBambooTrunk(here);
        // Fast O(1) path: horizontal fallen logs / Terralith branches with no player build blocks nearby
        if (!isBambooTrunk && here.m_61138_(RotatedPillarBlock.f_55923_)) {
            Direction.Axis axis = here.m_61143_(RotatedPillarBlock.f_55923_);
            if (axis != Direction.Axis.Y && !hasNearbyPlayerBuildBlock(level, pos, 2)) {
                return true;
            }
        }
        // Climb up vertical log/bamboo-trunk column up to 40 blocks like PlaceGround.tree()
        BlockPos.MutableBlockPos top = pos.m_122032_();
        for (int i = 0; i < 40; i++) {
            BlockPos above = top.m_7494_();
            if (!level.m_46749_(above)) {
                break;
            }
            BlockState aboveState = level.m_8055_(above);
            if (!aboveState.m_204336_(BlockTags.f_13106_) && !isDbTerraBambooTrunk(aboveState)) {
                break;
            }
            top.m_122173_(Direction.UP);
        }
        // 1. Check wider canopy box (±5 XZ, -1..+5 Y) for ANY leaves (including persistent=true!) without loading unloaded chunks
        BlockPos canopyMin = top.m_7918_(-5, -1, -5);
        BlockPos canopyMax = top.m_7918_(5, 5, 5);
        for (BlockPos p : BlockPos.m_121940_(canopyMin, canopyMax)) {
            if (!level.m_46749_(p)) {
                continue;
            }
            BlockState s = level.m_8055_(p);
            if (s.m_204336_(BlockTags.f_13035_) || s.m_60734_() instanceof LeavesBlock) {
                return true;
            }
            ResourceLocation sid = blockId(s);
            if (sid != null && "biomesoplenty".equals(sid.m_135827_()) && "dead_branch".equals(sid.m_135815_())) {
                return true;
            }
        }
        // 2. Natural unstripped stump on natural ground with no player building blocks around it
        BlockPos belowPos = pos.m_7495_();
        if (level.m_46749_(belowPos)) {
            BlockState below = level.m_8055_(belowPos);
            if ((isExtendedNaturalGround(below) || below.m_204336_(BlockTags.f_13106_))
                    && !hasNearbyPlayerBuildBlock(level, pos, 2)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasNearbyPlayerBuildBlock(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.m_121940_(
                center.m_7918_(-radius, -1, -radius),
                center.m_7918_(radius, 2, radius))) {
            if (!level.m_46749_(p)) {
                continue;
            }
            BlockState s = level.m_8055_(p);
            if (s.m_60795_()) {
                continue;
            }
            if (s.m_155947_()
                    || s.m_204336_(BlockTags.f_13090_)
                    || s.m_204336_(BlockTags.f_13031_)
                    || s.m_204336_(BlockTags.f_13030_)
                    || s.m_204336_(BlockTags.f_13039_)
                    || s.m_204336_(BlockTags.f_13032_)
                    || s.m_204336_(BlockTags.f_13103_)
                    || s.m_204336_(BlockTags.f_13089_)
                    || s.m_204336_(BlockTags.f_13091_)) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // 2. StructureGuard compatibility helpers (Stop 20k+ ore/block drops & lag)
    // -------------------------------------------------------------------------

    /**
     * Raw underground filler blocks that should NOT be snapshotted by StructureGuard.read().
     * Real structure blocks (concrete, terracotta, quartz, wool, planks, bricks, grass_block, sand)
     * return false so they remain fully protected and repairable.
     */
    public static boolean isRawUndergroundFiller(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        ResourceLocation id = blockId(state);
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_();
        String path = id.m_135815_();
        if ("minecraft".equals(ns)) {
            return RAW_UNDERGROUND_FILLER_MINECRAFT_PATHS.contains(path);
        }
        if ("dragonminez".equals(ns) && isDmzRawUndergroundFillerPath(path)) {
            return true;
        }
        if ("biomesoplenty".equals(ns) && isBopRawUndergroundFillerPath(path)) {
            return true;
        }
        return MODDED_NATURAL_STONES.contains(ns + ":" + path)
                || state.m_204336_(Tags.Blocks.ORES)
                || isOreLikePath(path);
    }

    /**
     * Returns true when StructureGuard recorded raw natural terrain (e.g. stone/deepslate/dirt
     * snapshotted before feature decoration) and the live world now contains natural worldgen
     * features (ores, diorite, granite, andesite, gravel, caves, sculk, Ancient City, modded ores).
     * Fixes both NEW worlds and EXISTING saves immediately!
     */
    public static boolean isNaturalWorldgenReplacement(BlockState recorded, BlockState current) {
        if (recorded == null || current == null || !DmzUltraFixConfig.isIgnoreWorldgenNaturalReplacements()) {
            return false;
        }
        if (!isRecordedNaturalTerrain(recorded)) {
            return false;
        }
        return isPostGenWorldgenBlock(current);
    }

    /**
     * Safety net for StructureGuard.restore(): blocks that should NEVER drop items/XP when
     * StructureGuard restores a block (even if something bypassed same()).
     */
    public static boolean isNeverDropNaturalBlock(BlockState current) {
        if (current == null || current.m_60795_()) {
            return true;
        }
        if (current.m_204336_(Tags.Blocks.ORES)
                || current.m_204336_(BlockTags.f_13061_)
                || current.m_204336_(BlockTags.f_144274_)
                || current.m_204336_(Tags.Blocks.GRAVEL)
                || current.m_204336_(Tags.Blocks.STONE)) {
            return true;
        }
        ResourceLocation id = blockId(current);
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_();
        String path = id.m_135815_();
        if ("minecraft".equals(ns)) {
            return RAW_UNDERGROUND_FILLER_MINECRAFT_PATHS.contains(path)
                    || POST_GEN_FEATURE_MINECRAFT_PATHS.contains(path);
        }
        if ("dragonminez".equals(ns) && isDmzNaturalTerrainPath(path)) {
            return true;
        }
        if ("biomesoplenty".equals(ns) && (isBopNaturalGroundPath(path) || isBopWildFloraPath(path))) {
            return true;
        }
        if ("alexsmobs".equals(ns) && isAlexsMobsNaturalBlockPath(path)) {
            return true;
        }
        return isOreLikePath(path) || MODDED_NATURAL_STONES.contains(ns + ":" + path);
    }

    private static boolean isRecordedNaturalTerrain(BlockState recorded) {
        if (recorded.m_155947_()) {
            return false;
        }
        ResourceLocation id = blockId(recorded);
        if (id == null) {
            return false;
        }
        if ("minecraft".equals(id.m_135827_())) {
            return RECORDED_NATURAL_TERRAIN_MINECRAFT_PATHS.contains(id.m_135815_());
        }
        if ("dragonminez".equals(id.m_135827_()) && isDmzNaturalTerrainPath(id.m_135815_())) {
            return true;
        }
        if ("biomesoplenty".equals(id.m_135827_()) && isBopNaturalGroundPath(id.m_135815_())) {
            return true;
        }
        return MODDED_NATURAL_STONES.contains(id.m_135827_() + ":" + id.m_135815_());
    }

    private static boolean isPostGenWorldgenBlock(BlockState current) {
        // Caves, ravines, Ancient City air cavities, water/lava springs
        if (current.m_60795_() || !current.m_60819_().m_76178_()) {
            return true;
        }
        if (current.m_204336_(Tags.Blocks.ORES)
                || current.m_204336_(Tags.Blocks.STONE)
                || current.m_204336_(Tags.Blocks.GRAVEL)
                || current.m_204336_(Tags.Blocks.SAND)
                || current.m_204336_(BlockTags.f_13061_)
                || current.m_204336_(BlockTags.f_144274_)
                || current.m_204336_(BlockTags.f_13035_)
                || current.m_204336_(BlockTags.f_13106_)
                || current.m_204336_(BlockTags.f_13041_)
                || current.m_204336_(BlockTags.f_13104_)
                || current.m_204336_(BlockTags.f_144275_)) {
            return true;
        }
        Block block = current.m_60734_();
        if (block instanceof BushBlock
                || block instanceof VineBlock
                || block instanceof GrowingPlantBlock
                || block instanceof MultifaceBlock
                || block instanceof SnowLayerBlock) {
            return true;
        }
        ResourceLocation id = blockId(current);
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_();
        String path = id.m_135815_();
        if ("minecraft".equals(ns)) {
            return POST_GEN_FEATURE_MINECRAFT_PATHS.contains(path);
        }
        if ("dragonminez".equals(ns) && isDmzNaturalTerrainPath(path)) {
            return true;
        }
        if ("biomesoplenty".equals(ns) && (isBopNaturalGroundPath(path) || isBopWildFloraPath(path) || isBopSoftPath(path))) {
            return true;
        }
        if ("alexsmobs".equals(ns) && isAlexsMobsNaturalBlockPath(path)) {
            return true;
        }
        if (MODDED_NATURAL_STONES.contains(ns + ":" + path) || isOreLikePath(path)) {
            return true;
        }
        // Underground worldgen decor from common mods (Supplementaries urns, Botania glowing mushrooms, etc.)
        if ("supplementaries".equals(ns) && "urn".equals(path)) {
            return true;
        }
        if ("botania".equals(ns) && path.contains("mushroom")) {
            return true;
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Pure string classification utilities (also directly unit-testable!)
    // -------------------------------------------------------------------------

    public static boolean isHollowLogPath(String path) {
        return path != null && path.contains("hollow_") && (path.contains("_log") || path.contains("_stem"));
    }

    public static boolean isOreLikePath(String path) {
        if (path == null) {
            return false;
        }
        return path.endsWith("_ore")
                || path.startsWith("ore_")
                || path.contains("_ore_")
                || path.startsWith("raw_")
                || path.endsWith("_geode")
                || path.endsWith("_crystal_cluster")
                || path.endsWith("_budding");
    }

    public static boolean isDmzNaturalTerrainPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return path.startsWith("rocky_")
                || path.endsWith("_stone")
                || path.endsWith("_deepstone")
                || path.endsWith("_ground")
                || path.endsWith("_rock")
                || path.endsWith("_crust")
                || path.endsWith("_cobblestone")
                || path.endsWith("_deepslate")
                || path.endsWith("_dirt")
                || path.endsWith("_grass")
                || path.endsWith("_grass_block")
                || path.endsWith("_sand")
                || path.endsWith("_gravel")
                || path.endsWith("_soil")
                || path.endsWith("_mud")
                || path.endsWith("_clay")
                || "red_ash".equals(path);
    }

    public static boolean isDmzRawUndergroundFillerPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return path.endsWith("_stone")
                || path.endsWith("_deepstone")
                || path.endsWith("_deepslate")
                || path.endsWith("_rock")
                || path.endsWith("_crust");
    }

    private static final Set<String> BOP_NATURAL_GROUND_PATHS = Set.of(
            "white_sand",
            "orange_sand",
            "black_sand",
            "mossy_black_sand",
            "white_sandstone",
            "orange_sandstone",
            "black_sandstone",
            "origin_grass_block",
            "glowing_moss_block",
            "dried_salt",
            "thermal_calcite",
            "thermal_calcite_vent",
            "brimstone",
            "orpiment",
            "sphalerite",
            "potent_sphalerite",
            "rose_quartz_block",
            "flesh",
            "porous_flesh",
            "algal_end_stone",
            "unmapped_end_stone",
            "null_end_stone",
            "null_block",
            "anomaly"
    );

    private static final Set<String> BOP_RAW_UNDERGROUND_FILLER_PATHS = Set.of(
            "brimstone",
            "orpiment",
            "sphalerite",
            "potent_sphalerite",
            "dried_salt",
            "thermal_calcite",
            "flesh",
            "porous_flesh",
            "rose_quartz_block",
            "algal_end_stone",
            "unmapped_end_stone",
            "null_end_stone"
    );

    private static final Set<String> BOP_WILD_FLORA_EXACT_PATHS = Set.of(
            "barley",
            "barnacles",
            "blue_hydrangea",
            "bramble",
            "burning_blossom",
            "bush",
            "cattail",
            "clover",
            "dead_branch",
            "endbloom",
            "enderphyte",
            "eyebulb",
            "flower_bud",
            "flower_stem",
            "glowflower",
            "glowshroom",
            "glowshroom_block",
            "goldenrod",
            "hair",
            "huge_clover_petal",
            "huge_lily_pad",
            "icy_iris",
            "lavender",
            "lumaloop",
            "lumaloop_plant",
            "maple_leaf_litter",
            "marigold",
            "null_plant",
            "orange_cosmos",
            "origin_dandelion",
            "origin_rose",
            "pink_daffodil",
            "pink_hibiscus",
            "pus_bubble",
            "reed",
            "rose",
            "sea_oats",
            "spider_egg",
            "sprout",
            "tiny_cactus",
            "toadstool",
            "toadstool_block",
            "tundra_shrub",
            "violet",
            "watergrass",
            "waterlily",
            "webbing",
            "wildflower",
            "wilted_lily",
            "wispjelly"
    );

    private static final Set<String> BOP_SOFT_PATHS = Set.of(
            "glowing_moss_carpet",
            "maple_leaf_litter",
            "clover",
            "white_petals",
            "webbing",
            "stringy_cobweb",
            "hanging_cobweb",
            "hanging_cobweb_strand",
            "spanish_moss",
            "spanish_moss_plant",
            "willow_vine",
            "glowworm_silk",
            "glowworm_silk_strand",
            "flesh_tendons",
            "flesh_tendons_strand",
            "dead_branch",
            "bramble",
            "hair"
    );

    private static final Set<String> BOP_AQUATIC_PATHS = Set.of(
            "reed",
            "cattail",
            "watergrass",
            "waterlily",
            "huge_lily_pad",
            "barnacles",
            "sea_oats",
            "wispjelly"
    );

    /**
     * Natural surface/terrain ground blocks from Biomes O' Plenty (both 1.20.1 18.x release
     * and newer 19.x / 26.x backport additions), excluding all player-built blocks.
     */
    public static boolean isBopNaturalGroundPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return BOP_NATURAL_GROUND_PATHS.contains(path);
    }

    public static boolean isBopRawUndergroundFillerPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return BOP_RAW_UNDERGROUND_FILLER_PATHS.contains(path);
    }

    /**
     * Natural wild flora, foliage, vines, moss, giant flower petals, mushrooms, cobwebs,
     * and crystal buds/clusters from Biomes O' Plenty (both 18.x release and newer backports).
     */
    public static boolean isBopWildFloraPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        if (BOP_WILD_FLORA_EXACT_PATHS.contains(path)) {
            return true;
        }
        return path.endsWith("_leaves")
                || path.endsWith("_leaf_pile")
                || path.endsWith("_leaf_litter")
                || path.endsWith("_sapling")
                || path.endsWith("_grass")
                || path.endsWith("_grass_plant")
                || path.endsWith("_flower")
                || path.endsWith("_wildflowers")
                || path.endsWith("_lavender")
                || path.endsWith("_petal_block")
                || path.endsWith("_petals")
                || path.endsWith("_bud")
                || path.endsWith("_cluster")
                || path.endsWith("_fumarole")
                || path.endsWith("_vine")
                || path.endsWith("_vines")
                || path.endsWith("_moss")
                || path.endsWith("_moss_plant")
                || path.endsWith("_moss_carpet")
                || path.endsWith("_tendons")
                || path.endsWith("_tendons_strand")
                || path.endsWith("_silk")
                || path.endsWith("_silk_strand")
                || path.endsWith("_cobweb")
                || path.endsWith("_cobweb_strand")
                || path.endsWith("_spines")
                || path.endsWith("_bulb");
    }

    public static boolean isBopSoftPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return BOP_SOFT_PATHS.contains(path)
                || path.endsWith("_leaf_pile")
                || path.endsWith("_leaf_litter");
    }

    private static final Set<String> ALEXSMOBS_NATURAL_PATHS = Set.of(
            "leafcutter_anthill",
            "leafcutter_ant_chamber",
            "sand_circle",
            "red_sand_circle",
            "skunk_spray"
    );

    /**
     * Natural wild terrain blocks spawned by Alex's Mobs (zero hard dependency; matched by ID only).
     * Excludes all player-crafted blocks (transmutation_table, capsid, purpur_planks, etc.).
     */
    public static boolean isAlexsMobsNaturalBlockPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return ALEXSMOBS_NATURAL_PATHS.contains(path);
    }

    /**
     * Checks whether a BlockEntity belongs to a natural wild worldgen block (such as
     * alexsmobs:leafcutter_anthill) that DMZ Ultra 0.7.0+'s SchoolPlace.worldsOwn()
     * should treat as wild worldgen rather than a player-owned container/machine.
     */
    public static boolean isExtendedWorldsOwnBlockEntity(BlockEntity be) {
        if (be == null || !DmzUltraFixConfig.isAcceptTerralithAndModdedGround()) {
            return false;
        }
        ResourceLocation beId = BlockEntityType.m_58954_(be.m_58903_());
        if (isExtendedWorldsOwnBlockEntityId(beId)) {
            return true;
        }
        BlockState state = be.m_58900_();
        return isExtendedWorldsOwnBlockEntityId(blockId(state));
    }

    public static boolean isExtendedWorldsOwnBlockEntityId(ResourceLocation id) {
        if (id == null) {
            return false;
        }
        return "alexsmobs".equals(id.m_135827_()) && isAlexsMobsNaturalBlockPath(id.m_135815_());
    }

    /**
     * Recognizes DragonMineZ: Terra (dbplains) giant bamboo tree trunks
     * (minecraft:bamboo_block and minecraft:stripped_bamboo_block), which are not in #minecraft:logs.
     */
    public static boolean isDbTerraBambooTrunk(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        ResourceLocation id = blockId(state);
        return id != null && "minecraft".equals(id.m_135827_()) && isDbTerraBambooTrunkPath(id.m_135815_());
    }

    public static boolean isDbTerraBambooTrunkPath(String path) {
        return "bamboo_block".equals(path) || "stripped_bamboo_block".equals(path);
    }

    /**
     * Guard for SchoolPlace.growth() ensuring extended tree trunk checks only run on
     * unstripped natural logs or unstripped bamboo tree trunks (never planks or built wood blocks).
     */
    public static boolean isUnstrippedNaturalLog(BlockState state) {
        if (state == null || state.m_60795_() || state.m_155947_()) {
            return false;
        }
        ResourceLocation id = blockId(state);
        if (id == null) {
            return false;
        }
        String ns = id.m_135827_();
        String path = id.m_135815_();
        if ("minecraft".equals(ns) && "bamboo_block".equals(path)) {
            return true;
        }
        if (!state.m_204336_(BlockTags.f_13106_)) {
            return false;
        }
        return !path.startsWith("stripped_") && !looksLikeBuiltBlockPath(path);
    }

    public static boolean isBopAquaticPath(String path) {
        if (path == null || looksLikeBuiltBlockPath(path)) {
            return false;
        }
        return BOP_AQUATIC_PATHS.contains(path);
    }

    public static boolean looksLikeBuiltBlockPath(String path) {
        if (path == null) {
            return true;
        }
        return path.contains("brick")
                || path.contains("plank")
                || path.contains("slab")
                || path.contains("stair")
                || path.contains("wall")
                || path.contains("fence")
                || path.contains("door")
                || path.contains("trapdoor")
                || path.contains("pillar")
                || path.contains("tile")
                || path.contains("polished")
                || path.contains("chiseled")
                || path.contains("concrete")
                || path.contains("glass")
                || path.contains("wool")
                || (path.contains("carpet") && !"glowing_moss_carpet".equals(path) && !"moss_carpet".equals(path))
                || path.contains("lamp")
                || path.contains("lantern")
                || path.contains("chest")
                || path.contains("crate")
                || path.contains("table")
                || path.contains("furnace")
                || path.contains("bed")
                || path.contains("farmland")
                || path.startsWith("potted_")
                || path.startsWith("stripped_")
                || path.startsWith("cut_")
                || path.startsWith("smooth_")
                || path.endsWith("_wood")
                || path.endsWith("_shelf")
                || path.endsWith("_sign")
                || path.endsWith("_button")
                || path.endsWith("_pressure_plate");
    }
}
