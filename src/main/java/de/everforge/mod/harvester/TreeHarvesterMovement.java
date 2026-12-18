package de.everforge.mod.harvester;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.contraptions.TranslatingContraption;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterActorVisual;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import com.simibubi.create.content.kinetics.saw.TreeCutter;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public final class TreeHarvesterMovement extends BlockBreakingMovementBehaviour {

    public boolean canEnter(Level level, TranslatingContraption contraption, StructureBlockInfo tool,
                            Direction motion, BlockPos pos, BlockState obstacle) {
        if (tool == null || tool.nbt() == null || tool.state().getValue(HORIZONTAL_FACING) == motion.getOpposite()
                || contraption.isActorTypeDisabled(new ItemStack(tool.state().getBlock())))
            return false;
        var filter = FilterItemStack.of(level.registryAccess(), tool.nbt().getCompound("Filter"));
        return !protectedBy(level, filter, obstacle) && TreeCutAccess.allows(level, contraption, pos);
    }

    private static boolean protectedBy(Level level, FilterItemStack filter, BlockState state) {
        // Evaluate the complete native expression once, including nested list inversions.
        return filter.isEmpty() || filter.test(level, Harvesters.plantFilterStack(state.getBlock()));
    }

    @Override
    public boolean canBreak(Level world, BlockPos pos, BlockState state) {
        return super.canBreak(world, pos, state) && !AllBlockTags.TRACKS.matches(state)
            && !AllBlockTags.NON_HARVESTABLE.matches(state) && world.getWorldBorder().isWithinBounds(pos);
    }

    @Override
    public boolean isActive(MovementContext context) {
        return super.isActive(context) && !VecHelper.isVecPointingTowards(context.relativeMotion,
            context.state.getValue(HORIZONTAL_FACING).getOpposite());
    }

    @Override
    public Vec3 getActiveAreaOffset(MovementContext context) {
        // Keep the contact point inside the blade cell for sideways and vertical travel.
        return Vec3.atLowerCornerOf(context.state.getValue(HORIZONTAL_FACING).getNormal()).scale(.45);
    }

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        if (!(context.world instanceof ServerLevel level) || !level.isLoaded(pos))
            return;
        var state = level.getBlockState(pos);
        if (state.isAir() || state.liquid())
            return;
        if (protectedBy(level, context.getFilterFromBE(), state) || !canBreak(level, pos, state)
                || !TreeCutAccess.allows(level, context.contraption, pos)) {
            if (!state.getCollisionShape(level, pos).isEmpty())
                hold(context, pos);
            return;
        }
        // Plants have no breaking delay. Solid obstacles use Create's normal breaker progress.
        if (state.getCollisionShape(level, pos).isEmpty())
            destroyBlock(context, pos);
        else
            super.visitNewPosition(context, pos);
    }

    private static void hold(MovementContext context, BlockPos pos) {
        context.data.put("BlockedAt", NbtUtils.writeBlockPos(pos));
        context.stall = true;
    }

    @Override
    public void tick(MovementContext context) {
        if (context.world.isClientSide)
            return;
        if (context.data.contains("BlockedAt")) {
            // A claim veto or a solid on a non-translating contraption must never become a pass.
            if (context.world.getGameTime() % 20 == 0) {
                BlockPos pos = NBTHelper.readBlockPos(context.data, "BlockedAt");
                if (!context.world.isLoaded(pos))
                    return;
                context.data.remove("BlockedAt");
                context.stall = false;
                // A veto at 100% should not restart the crack animation every second.
                // A different block must go through the full native breaker lifecycle.
                boolean completed = context.data.contains("CompletedCut")
                    && context.data.getCompound("CompletedCut").equals(NbtUtils.writeBlockState(context.world.getBlockState(pos)));
                context.data.remove("CompletedCut");
                if (completed)
                    destroyBlock(context, pos);
                else
                    visitNewPosition(context, pos);
            }
            return;
        }
        super.tick(context);
    }

    @Override
    public void stopMoving(MovementContext context) {
        super.stopMoving(context);
        TreeCutAccess.release(context);
    }

    @Override
    public void cancelStall(MovementContext context) {
        super.cancelStall(context);
        context.data.remove("BlockedAt");
        context.data.remove("CompletedCut");
        context.stall = false;
    }

    @Override
    protected void destroyBlock(MovementContext context, BlockPos pos) {
        var level = (ServerLevel) context.world;
        var state = level.getBlockState(pos);
        // A direct Nether vine body cut can use vanilla's natural collapse.
        // Secondary tree harvesting and single heads keep their existing path.
        boolean cut = state.is(Blocks.TWISTING_VINES_PLANT) || state.is(Blocks.WEEPING_VINES_PLANT)
            ? cutNetherVineBody(context, level, pos, state, 1)
            : cut(context, level, pos, state, 1);
        if (!cut) {
            if (!state.getCollisionShape(level, pos).isEmpty()) {
                hold(context, pos);
                context.data.put("CompletedCut", NbtUtils.writeBlockState(state));
            }
            return;
        }
        if (TreeCutter.isLog(state) || TreeCutter.isRoot(state))
            TreeHarvest.cutRemaining(this, context, level, pos, state);
    }

    boolean cut(MovementContext context, ServerLevel level, BlockPos pos, BlockState state, float chance) {
        if (!canBreak(level, pos, state) || protectedBy(level, context.getFilterFromBE(), state)
                || !TreeCutAccess.allows(level, context.contraption, pos))
            return false;
        // A body block losing its support would otherwise pop its tips as world drops.
        // Cut the dependent part from the free end, never past a filter or a claim veto.
        for (Direction direction : Direction.Plane.VERTICAL) {
            BlockPos adjacent = pos.relative(direction);
            if (!level.isLoaded(adjacent))
                continue;
            BlockState neighbour = level.getBlockState(adjacent);
            if (direction == Direction.UP && neighbour.getBlock() instanceof BushBlock
                    && protectedBy(level, context.getFilterFromBE(), neighbour))
                return false;
            if (growth(neighbour) == direction && !cutVines(context, level, adjacent, direction))
                return false;
        }
        // Vanilla can promote a body to its head state after the tip is removed.
        BlockState current = level.getBlockState(pos);
        if (current != state && (growth(state) == null || growth(state) != growth(current)))
            return false;
        return cutSingle(context, level, pos, current, chance);
    }

    private boolean cutNetherVineBody(MovementContext context, ServerLevel level, BlockPos pos,
                                      BlockState state, float chance) {
        Direction direction = growth(state);
        List<BlockState> chain = new ArrayList<>();
        BlockPos cursor = pos;
        // Snapshot the affected chain before requesting any break. Keep the existing
        // bound of 128 dependent segments plus the block in the blade.
        while (!level.isOutsideBuildHeight(cursor)) {
            if (!level.isLoaded(cursor))
                return false;
            BlockState segment = level.getBlockState(cursor);
            if (!isNetherVine(segment) || growth(segment) != direction)
                break;
            if (chain.size() >= 129)
                return false;
            chain.add(segment);
            cursor = cursor.relative(direction);
        }
        if (chain.isEmpty() || chain.get(0) != state)
            return false;

        // A veto on any affected block retains the entire chain. Do not remove
        // the tip first or depend on a body-to-head state transition.
        for (int i = 0; i < chain.size(); i++) {
            BlockPos target = pos.relative(direction, i);
            BlockState segment = chain.get(i);
            if (level.getBlockState(target) != segment || !canBreak(level, target, segment)
                    || protectedBy(level, context.getFilterFromBE(), segment)
                    || !TreeCutAccess.requestBreak(context, level, target, segment))
                return false;
        }
        // BreakEvent handlers can change the world. Recheck the approved chain
        // and its end before causing vanilla neighbour updates.
        for (int i = 0; i < chain.size(); i++) {
            BlockPos target = pos.relative(direction, i);
            BlockState segment = chain.get(i);
            if (level.getBlockState(target) != segment || !canBreak(level, target, segment)
                    || protectedBy(level, context.getFilterFromBE(), segment)
                    || !TreeCutAccess.allows(level, context.contraption, target))
                return false;
        }
        if (!level.isOutsideBuildHeight(cursor)) {
            if (!level.isLoaded(cursor))
                return false;
            BlockState next = level.getBlockState(cursor);
            if (isNetherVine(next) && growth(next) == direction)
                return false;
        }

        // Only the working-plane block goes into the contraption's normal loot
        // path. Unsupported segments drop naturally in the world.
        BlockHelper.destroyBlock(level, pos, chance, stack -> collectOrDropItem(context, stack));
        return level.getBlockState(pos) != state;
    }

    private static boolean isNetherVine(BlockState state) {
        return state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT)
            || state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT);
    }

    private static Direction growth(BlockState state) {
        if (state.is(Blocks.TWISTING_VINES) || state.is(Blocks.TWISTING_VINES_PLANT)
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT))
            return Direction.UP;
        if (state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT)
                || state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT))
            return Direction.DOWN;
        return null;
    }

    private boolean cutVines(MovementContext context, ServerLevel level, BlockPos first, Direction direction) {
        BlockPos end = first;
        while (level.isLoaded(end) && growth(level.getBlockState(end)) == direction) {
            if (end.distManhattan(first) >= 128)
                return false;
            end = end.relative(direction);
        }
        if (!level.isLoaded(end))
            return false;
        while (!end.equals(first)) {
            end = end.relative(direction.getOpposite());
            BlockState segment = level.getBlockState(end);
            if (growth(segment) != direction || !cutSingle(context, level, end, segment, .125f))
                return false;
        }
        return true;
    }

    private boolean cutSingle(MovementContext context, ServerLevel level, BlockPos pos, BlockState state, float chance) {
        if (level.getBlockState(pos) != state || !canBreak(level, pos, state)
                || protectedBy(level, context.getFilterFromBE(), state))
            return false;
        // BlockHelper emits break particles before its player event. Ask first, then use
        // the mechanical saw's playerless loot path so a veto cannot look like a cut.
        if (!TreeCutAccess.requestBreak(context, level, pos, state))
            return false;
        BlockHelper.destroyBlock(level, pos, chance, stack -> collectOrDropItem(context, stack));
        return level.getBlockState(pos) != state;
    }

    @Override
    public boolean disableBlockEntityRendering() {
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ActorVisual createVisual(VisualizationContext visualization, VirtualRenderWorld world, MovementContext context) {
        return new HarvesterActorVisual(visualization, world, context);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld world,
                                    ContraptionMatrices matrices, MultiBufferSource buffers) {
        if (!VisualizationManager.supportsVisualization(context.world))
            HarvesterRenderer.renderInContraption(context, world, matrices, buffers);
    }
}
