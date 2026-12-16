package de.everforge.mod.harvester;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.contraptions.actors.AttachedActorBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

final class AdvancedHarvesterBlock extends AttachedActorBlock implements IBE<AdvancedHarvesterEntity> {
    private static final MapCodec<AdvancedHarvesterBlock> CODEC = simpleCodec(AdvancedHarvesterBlock::new);

    AdvancedHarvesterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<AdvancedHarvesterBlock> codec() {
        return CODEC;
    }

    @Override
    public Class<AdvancedHarvesterEntity> getBlockEntityClass() {
        return AdvancedHarvesterEntity.class;
    }

    @Override
    public BlockEntityType<AdvancedHarvesterEntity> getBlockEntityType() {
        return Harvesters.TYPE.get();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        IBE.onRemove(state, level, pos, next);
    }
}
