package de.everforge.mod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.TranslatingContraption;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import de.everforge.mod.harvester.TreeHarvesterMovement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.ContraptionCollider", remap = false)
abstract class TreeCollisionMixin {
    // The breaker API lacks the actor's NBT. The enclosing method has the exact local collider.
    @WrapOperation(method = "isCollidingWithWorld", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/base/BlockBreakingMovementBehaviour;canBreak(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private static boolean everforge$checkTool(BlockBreakingMovementBehaviour breaker, Level level,
            BlockPos pos, BlockState state, Operation<Boolean> original, Level world,
            TranslatingContraption contraption, BlockPos anchor, Direction motion) {
        if (breaker instanceof TreeHarvesterMovement tree && !state.getCollisionShape(level, pos).isEmpty()) {
            var tool = contraption.getBlocks().get(pos.subtract(anchor));
            if (!tree.canEnter(level, contraption, tool, motion, pos, state))
                return false;
        }
        return original.call(breaker, level, pos, state);
    }
}
