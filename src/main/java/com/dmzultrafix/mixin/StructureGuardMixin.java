package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixConfig;
import com.dmzultrafix.DmzUltraFixHelpers;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra's StructureGuard to stop it from treating post-structure worldgen
 * (ores, granite, diorite, andesite, gravel, dirt, caves, sculk, Ancient Cities) as
 * damaged structure blocks and dropping tens of thousands of items + XP orbs.
 */
@Mixin(targets = "com.dmzultra.structures.StructureGuard", remap = false)
public abstract class StructureGuardMixin {

    @Unique
    private static final ThreadLocal<Boolean> dmzultrafix$restoreWasPlayerPlaced = new ThreadLocal<>();

    @Shadow(remap = false)
    private static boolean recordable(BlockState state) {
        throw new AssertionError();
    }

    @Inject(
            method = "same(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$acceptNaturalWorldgenReplacements(
            BlockState recorded,
            BlockState current,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isNaturalWorldgenReplacement(recorded, current)) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
            method = "read(Lnet/minecraft/world/level/BlockGetter;Lcom/dmzultra/structures/StructureGuard$Capture;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lcom/dmzultra/structures/StructureGuard$Footprint;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dmzultra/structures/StructureGuard;recordable(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            remap = false
    )
    private static boolean dmzultrafix$skipRawUndergroundFiller(BlockState state) {
        if (DmzUltraFixConfig.isSkipRecordingRawUndergroundFiller()
                && DmzUltraFixHelpers.isRawUndergroundFiller(state)) {
            return false;
        }
        return recordable(state);
    }

    @Redirect(
            method = "accept(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)I",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dmzultra/structures/StructureGuard;recordable(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            remap = false
    )
    private static boolean dmzultrafix$skipRawUndergroundFillerOnAccept(BlockState state) {
        if (DmzUltraFixConfig.isSkipRecordingRawUndergroundFiller()
                && DmzUltraFixHelpers.isRawUndergroundFiller(state)) {
            return false;
        }
        return recordable(state);
    }

    @Redirect(
            method = "restore(Lnet/minecraft/server/level/ServerLevel;Lcom/dmzultra/structures/StructureGuard$LevelState;Lnet/minecraft/core/BlockPos;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lit/unimi/dsi/fastutil/longs/LongOpenHashSet;remove(J)Z"
            ),
            remap = false
    )
    private static boolean dmzultrafix$capturePlayerPlacedFlag(LongOpenHashSet set, long posLong) {
        boolean removed = set.remove(posLong);
        dmzultrafix$restoreWasPlayerPlaced.set(removed);
        return removed;
    }

    @Redirect(
            method = "restore(Lnet/minecraft/server/level/ServerLevel;Lcom/dmzultra/structures/StructureGuard$LevelState;Lnet/minecraft/core/BlockPos;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;m_49892_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"
            ),
            remap = false
    )
    private static void dmzultrafix$suppressNonPlayerWorldgenDrops(
            BlockState state,
            LevelAccessor level,
            BlockPos pos,
            BlockEntity blockEntity
    ) {
        boolean wasPlayerPlaced = Boolean.TRUE.equals(dmzultrafix$restoreWasPlayerPlaced.get());
        dmzultrafix$restoreWasPlayerPlaced.remove();

        if (!DmzUltraFixConfig.isPreventNonPlayerDropsOnRestore()) {
            Block.m_49892_(state, level, pos, blockEntity);
            return;
        }
        if (wasPlayerPlaced && !DmzUltraFixHelpers.isNeverDropNaturalBlock(state)) {
            Block.m_49892_(state, level, pos, blockEntity);
        }
    }
}
