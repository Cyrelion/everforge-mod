package de.everforge.mod.harvester;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class AdvancedHarvesterEntity extends SmartBlockEntity {
    AdvancedHarvesterEntity(BlockPos pos, BlockState state) {
        super(Harvesters.TYPE.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new FilteringBehaviour(this, new FrontSlot()));
    }

    private static final class FrontSlot extends ValueBoxTransform {
        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return rotateHorizontally(state, VecHelper.voxelSpace(8, 8, 3.25));
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack pose) {
            float angle = AngleHelper.horizontalAngle(state.getValue(AdvancedHarvesterBlock.FACING));
            pose.mulPose(Axis.YP.rotationDegrees(angle + 180));
        }
    }
}
