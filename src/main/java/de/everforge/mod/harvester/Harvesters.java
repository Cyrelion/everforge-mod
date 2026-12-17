package de.everforge.mod.harvester;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class Harvesters {
    private static final String ID = "advanced_mechanical_harvester";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "everforge");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "everforge");
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "everforge");
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "everforge");

    private static final Supplier<Block> BLOCK = BLOCKS.register(ID, () -> new AdvancedHarvesterBlock(
        BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.METAL).forceSolidOn()));
    private static final Supplier<Item> ITEM = ITEMS.register(ID, () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    private static final String TREE_ID = "advanced_mechanical_tree_harvester";
    private static final Supplier<Block> TREE = BLOCKS.register(TREE_ID, () -> new AdvancedHarvesterBlock(
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.METAL).forceSolidOn()));
    private static final Supplier<Item> TREE_ITEM = ITEMS.register(TREE_ID,
        () -> new BlockItem(TREE.get(), new Item.Properties()));

    public static final Supplier<BlockEntityType<AdvancedHarvesterEntity>> TYPE = TYPES.register(ID,
        () -> BlockEntityType.Builder.of(AdvancedHarvesterEntity::new, BLOCK.get(), TREE.get()).build(null));

    public static void register(IEventBus bus) {
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.everforge.main"))
            .icon(() -> new ItemStack(ITEM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ITEM.get());
                output.accept(TREE_ITEM.get());
            }).build());
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        TABS.register(bus);
        bus.addListener(Harvesters::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            MovementBehaviour.REGISTRY.register(BLOCK.get(), new FilteredMovement());
            MovementBehaviour.REGISTRY.register(TREE.get(), new TreeHarvesterMovement());
        });
    }

    // Body blocks of growing plants have no standalone item.
    static ItemStack plantFilterStack(Block block) {
        if (block == Blocks.TWISTING_VINES_PLANT)
            return new ItemStack(Items.TWISTING_VINES);
        if (block == Blocks.WEEPING_VINES_PLANT)
            return new ItemStack(Items.WEEPING_VINES);
        if (block == Blocks.KELP_PLANT)
            return new ItemStack(Items.KELP);
        if (block == Blocks.CAVE_VINES || block == Blocks.CAVE_VINES_PLANT)
            return new ItemStack(Items.GLOW_BERRIES);
        return new ItemStack(block);
    }

    private static final class FilteredMovement extends HarvesterMovementBehaviour {
        @Override
        public void visitNewPosition(MovementContext context, BlockPos pos) {
            if (context.world.isClientSide)
                return;

            // Match the standing plant before Create computes loot or replants it.
            var filter = context.getFilterFromBE();
            if (!filter.isEmpty()) {
                var target = context.world.getBlockState(pos);
                if (target.isAir() || !filter.test(context.world, plantFilterStack(target.getBlock())))
                    return;
            }
            super.visitNewPosition(context, pos);
        }
    }
}
