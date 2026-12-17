package de.everforge.mod.harvester;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.saw.TreeCutter;
import de.everforge.mod.mixin.TreeSelection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.LinkedHashMap;
import java.util.Map;

final class TreeHarvest implements BlockGetter {
    private final ServerLevel level;
    private final BlockPos origin;
    private int remainingReads = 65536;

    private TreeHarvest(ServerLevel level, BlockPos origin) {
        this.level = level;
        this.origin = origin;
    }

    static void cutRemaining(TreeHarvesterMovement tool, MovementContext context, ServerLevel level,
                             BlockPos origin, BlockState broken) {
        // Create expects the original cut to be air. Never invoke its unfiltered bulk destroy.
        var view = new TreeHarvest(level, origin);
        TreeSelection tree = (TreeSelection) TreeCutter.findTree(view, origin, broken);
        if (view.remainingReads <= 0)
            return;

        Map<BlockPos, Float> targets = new LinkedHashMap<>();
        tree.everforge$attachments().forEach(p -> targets.put(p, 1 / 32f));
        tree.everforge$logs().forEach(p -> targets.put(p, .5f));
        tree.everforge$leaves().forEach(p -> targets.put(p, .125f));
        targets.forEach((pos, chance) -> {
            if (level.isLoaded(pos)) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir())
                    tool.cut(context, level, pos, state, chance);
            }
        });
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        if (--remainingReads <= 0 || !origin.closerThan(pos, 64) || !level.isLoaded(pos))
            return Blocks.AIR.defaultBlockState();
        return level.getBlockState(pos);
    }

    @Override public int getHeight() { return level.getHeight(); }
    @Override public int getMinBuildHeight() { return level.getMinBuildHeight(); }
    @Override public BlockEntity getBlockEntity(BlockPos pos) { return null; }
    @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
}
