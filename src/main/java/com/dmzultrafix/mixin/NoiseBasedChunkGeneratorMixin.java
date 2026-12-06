package com.dmzultrafix.mixin;

import com.dmzultrafix.ChunkGeneratorBaseHeightCache;
import com.dmzultrafix.DmzUltraFixConfig;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caches pure noise-column base-height lookups on NoiseBasedChunkGenerator
 * so heavy custom density functions (e.g. DragonMineZ: Terra) are not
 * re-evaluated redundantly during DMZ Ultra site surveys and worldgen checks.
 */
@Mixin(value = NoiseBasedChunkGenerator.class, remap = false)
public abstract class NoiseBasedChunkGeneratorMixin {

    @Inject(
            method = "m_214096_(IILnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/RandomState;)I",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private void dmzultrafix$cachedBaseHeightHead(
            int x,
            int z,
            Heightmap.Types types,
            LevelHeightAccessor level,
            RandomState randomState,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (!DmzUltraFixConfig.isCacheChunkGeneratorBaseHeight() || types == null || level == null || randomState == null) {
            return;
        }
        int cached = ChunkGeneratorBaseHeightCache.get(
                this,
                randomState,
                level.m_141937_(),
                level.m_141928_(),
                x,
                z,
                types.ordinal()
        );
        if (cached != Integer.MIN_VALUE) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(
            method = "m_214096_(IILnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/RandomState;)I",
            at = @At("RETURN"),
            require = 0,
            remap = false
    )
    private void dmzultrafix$cachedBaseHeightReturn(
            int x,
            int z,
            Heightmap.Types types,
            LevelHeightAccessor level,
            RandomState randomState,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (!DmzUltraFixConfig.isCacheChunkGeneratorBaseHeight() || types == null || level == null || randomState == null) {
            return;
        }
        ChunkGeneratorBaseHeightCache.put(
                this,
                randomState,
                level.m_141937_(),
                level.m_141928_(),
                x,
                z,
                types.ordinal(),
                cir.getReturnValueI()
        );
    }
}
