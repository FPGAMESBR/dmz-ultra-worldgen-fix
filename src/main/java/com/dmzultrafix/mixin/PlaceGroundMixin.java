package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra's PlaceGround so Karakura Town and other [bleach.places]
 * recognize Terralith terrain/persistent leaves and modded wild flora (Croptopia,
 * The Great Outdoors, Quark, Create, DMZ) instead of looping chunk surveys forever.
 */
@Mixin(targets = "com.dmzultra.r3.bleachworld.places.PlaceGround", remap = false)
public abstract class PlaceGroundMixin {

    @Inject(
            method = "vegetation(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$expandVegetation(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isExtendedWildVegetation(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "soft(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$expandSoft(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isExtendedSoft(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "liquid(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$expandAquaticLiquid(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isExtendedAquaticLiquid(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "natural(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$expandNatural(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isExtendedNaturalGround(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "tree(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false
    )
    private static void dmzultrafix$expandTree(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DmzUltraFixHelpers.isExtendedNaturalTreeLog(level, pos)) {
            cir.setReturnValue(true);
        }
    }
}
