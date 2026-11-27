package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixConfig;
import com.dmzultrafix.DmzUltraFixHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra's QuincyChapel ground/tree/vegetation checks so Terralith
 * custom trees (persistent=true leaves), surface blocks, multi-layer snow, and
 * modded wild flora do not block placement or leave uncleared foliage.
 *
 * Automatically skipped if QuincyChapel is absent in older DMZ Ultra versions.
 */
@Mixin(targets = "com.dmzultra.r3.quincy.chapel.QuincyChapel", remap = false)
public abstract class QuincyChapelMixin {

    @Inject(
            method = "vegetation(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandQuincyVegetation(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixQuincyChapelCompat()
                && DmzUltraFixHelpers.isExtendedWildVegetation(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "soft(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandQuincySoft(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixQuincyChapelCompat()
                && DmzUltraFixHelpers.isExtendedSoft(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "natural(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandQuincyNatural(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixQuincyChapelCompat()
                && DmzUltraFixHelpers.isExtendedNaturalGround(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "tree(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandQuincyTree(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixQuincyChapelCompat()
                && DmzUltraFixHelpers.isExtendedNaturalTreeLog(level, pos)) {
            cir.setReturnValue(true);
        }
    }
}
