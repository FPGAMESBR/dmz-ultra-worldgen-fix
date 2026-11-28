package com.dmzultrafix.mixin;

import com.dmzultrafix.DmzUltraFixConfig;
import com.dmzultrafix.DmzUltraFixHelpers;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches DMZ Ultra's FittedSites.wild() check so Terralith persistent=true leaves
 * and modded wild flora (including Biomes O' Plenty) are cleared cleanly inside the
 * current chunk BEFORE the structure template is placed.
 *
 * Deliberately does NOT override FittedSites.naturalLeaves(): FittedSites.clear()
 * calls naturalLeaves() in an 8-block halo extending into neighboring chunks that
 * may already contain the structure's own decorative persistent=true trees and hedges
 * (such as Capsule Corp's courtyard birch/oak/azalea trees). Leaving naturalLeaves()
 * restricted to persistent=false keeps those decorative trees 100% intact.
 *
 * Automatically skipped if FittedSites is absent in older DMZ Ultra versions.
 */
@Mixin(targets = "com.dmzultra.structures.FittedSites", remap = false)
public abstract class FittedSitesMixin {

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
