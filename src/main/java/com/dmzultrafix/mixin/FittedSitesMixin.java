package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixConfig;
import com.dmzultrafix.DmzUltraFixHelpers;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra's FittedSites natural foliage checks so Terralith
 * persistent=true leaves and modded wild flora are cleared cleanly during
 * worldgen structure fitting.
 *
 * Automatically skipped if FittedSites is absent in older DMZ Ultra versions.
 */
@Mixin(targets = "com.dmzultra.structures.FittedSites", remap = false)
public abstract class FittedSitesMixin {

    @Inject(
            method = "naturalLeaves(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$acceptPersistentLeavesInFittedSites(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixFittedSitesCompat()
                && DmzUltraFixHelpers.isExtendedNaturalLeaves(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "wild(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            at = @At("RETURN"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void dmzultrafix$acceptModdedWildFloraInFittedSites(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && DmzUltraFixConfig.isFixFittedSitesCompat()
                && DmzUltraFixHelpers.isExtendedWildVegetation(state)) {
            cir.setReturnValue(true);
        }
    }
}
