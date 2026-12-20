package de.everforge.mod.mixin.enderlink;

import java.util.List;

import de.everforge.mod.client.EnderVaultGoggles;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Append the shared storage to Ender Link's native Create goggles tooltip. */
@Pseudo
@Mixin(targets = "io.github.cotrin8672.cel.content.block.vault.EnderVaultBlockEntity", remap = false)
abstract class EnderVaultGogglesMixin {
    @Inject(method = "addToGoggleTooltip(Ljava/util/List;Z)Z", at = @At("RETURN"),
            require = 0, remap = false)
    private void everforge$showSharedInventory(List<Component> tooltip, boolean sneaking,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            EnderVaultGoggles.append((BlockEntity) (Object) this, tooltip, sneaking);
        }
    }
}
