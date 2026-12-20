package de.everforge.mod.compat.enderlink;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** Read-only snapshot of the actual frequency inventory, shared by Jade and goggles. */
public final class EnderVaultInventory {
    public static final ResourceLocation VAULT_ID =
            ResourceLocation.fromNamespaceAndPath("createenderlink", "ender_vault");

    private EnderVaultInventory() {}

    public record Snapshot(int usedSlots, int totalSlots, List<ItemStack> contents) {}

    public static Snapshot read(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            return null;
        }
        BlockState state = level.getBlockState(pos);
        if (!VAULT_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null || blockEntity.isRemoved()) {
            return null;
        }

        // Resolve the current frequency through the public capability. Never
        // cache the handler, and never mutate any stack returned by the handler.
        IItemHandler handler = level.getCapability(
                Capabilities.ItemHandler.BLOCK, pos, state, blockEntity, null);
        if (handler == null) {
            return null;
        }

        int totalSlots = handler.getSlots();
        int usedSlots = 0;
        List<ItemStack> contents = new ArrayList<>();
        for (int slot = 0; slot < totalSlots; slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            usedSlots++;
            ItemStack merged = null;
            for (ItemStack entry : contents) {
                if (ItemStack.isSameItemSameComponents(entry, stack)) {
                    merged = entry;
                    break;
                }
            }
            if (merged == null) {
                contents.add(stack.copy());
            } else {
                merged.grow(stack.getCount());
            }
        }
        return new Snapshot(usedSlots, totalSlots, contents);
    }
}
