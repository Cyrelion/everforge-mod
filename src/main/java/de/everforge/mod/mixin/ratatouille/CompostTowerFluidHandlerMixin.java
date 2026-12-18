package de.everforge.mod.mixin.ratatouille;

import de.everforge.mod.server.ratatouille.CompostConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Change only the selected fluid; Ratatouille still performs the actual drain. */
@Pseudo
@Mixin(targets = "org.forsteri.ratatouille.content.compost_tower.CompostTowerBlockEntity$CompostTowerFluidHandler", remap = false)
abstract class CompostTowerFluidHandlerMixin {
    @Unique private static final ResourceLocation EVERFORGE_COMPOST_INPUT =
        ResourceLocation.fromNamespaceAndPath("ratatouille", "compost_fluid");

    @ModifyVariable(method = "drain(Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/neoforged/neoforge/fluids/FluidStack;",
        at = @At("STORE"), ordinal = 0, require = 1, allow = 1, remap = false)
    private Fluid everforge$requestedOutput(Fluid original, FluidStack requested, IFluidHandler.FluidAction action) {
        if (!CompostConfig.unrestrictedExtraction()) return original;
        return everforge$isOutput(requested) ? requested.getFluid() : Fluids.EMPTY;
    }

    @ModifyVariable(method = "drain(ILnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)Lnet/neoforged/neoforge/fluids/FluidStack;",
        at = @At("STORE"), ordinal = 0, require = 1, allow = 1, remap = false)
    private Fluid everforge$genericOutput(Fluid original) {
        if (!CompostConfig.unrestrictedExtraction()) return original;
        IFluidHandler handler = (IFluidHandler) (Object) this;
        // Prefer the largest available output, breaking ties by tank index. This is
        // deterministic for both SIMULATE and EXECUTE and never exposes compost input.
        FluidStack selected = FluidStack.EMPTY;
        for (int i = 0, count = handler.getTanks(); i < count; i++) {
            FluidStack candidate = handler.getFluidInTank(i);
            if (everforge$isOutput(candidate) && candidate.getAmount() > selected.getAmount()) {
                selected = candidate;
            }
        }
        return selected.getFluid();
    }

    @Unique
    private static boolean everforge$isOutput(FluidStack stack) {
        return !stack.isEmpty() && !EVERFORGE_COMPOST_INPUT.equals(
            BuiltInRegistries.FLUID.getKey(stack.getFluid()));
    }
}
