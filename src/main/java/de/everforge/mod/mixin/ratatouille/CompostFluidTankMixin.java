package de.everforge.mod.mixin.ratatouille;

import com.google.common.collect.BiMap;
import de.everforge.mod.server.ratatouille.CompostConfig;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.forsteri.ratatouille.content.compost_tower.CompostFluidTank", remap = false)
abstract class CompostFluidTankMixin {
    @Shadow @Final protected BiMap<Fluid, Integer> fluidIds;

    @Inject(method = "getTanks()I", at = @At("RETURN"), cancellable = true, remap = false)
    private void everforge$exposeCurrentTankCount(CallbackInfoReturnable<Integer> cir) {
        if (!CompostConfig.unrestrictedExtraction()) return;
        // The per-block fluid handler shares the ID map but copies the index counter.
        // Include newly registered IDs so filtered Create pipes can discover every fluid.
        int count = cir.getReturnValue();
        for (int id : fluidIds.values()) count = Math.max(count, id + 2);
        cir.setReturnValue(count);
    }
}
