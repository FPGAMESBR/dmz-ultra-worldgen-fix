package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixConfig;
import com.dmzultrafix.DmzUltraFixHelpers;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra 0.7.0+'s Tokyo Jujutsu High builder (SchoolPlace) so
 * terrain leveling and site clearing remove Terralith persistent leaves,
 * Terralith surface blocks, waterlogged aquatic plants, and modded wild
 * flora/stone cleanly instead of leaving worldgen blocks poking through the campus.
 *
 * Automatically skipped on DMZ Ultra 0.5.x–0.6.1 via DmzUltraFixMixinPlugin.
 */
@Mixin(targets = "com.dmzultra.jjk.school.place.SchoolPlace", remap = false)
public abstract class SchoolPlaceMixin {

    @Inject(
            method = "vegetation(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandSchoolVegetation(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixJjkSchoolPlaceCompat()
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
    private static void dmzultrafix$expandSchoolSoft(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixJjkSchoolPlaceCompat()
                && DmzUltraFixHelpers.isExtendedSoft(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "liquid(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$expandSchoolAquaticLiquid(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixJjkSchoolPlaceCompat()
                && DmzUltraFixHelpers.isExtendedAquaticLiquid(state)) {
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
    private static void dmzultrafix$expandSchoolNatural(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixJjkSchoolPlaceCompat()
                && DmzUltraFixHelpers.isExtendedNaturalGround(state)) {
            cir.setReturnValue(true);
        }
    }
}
