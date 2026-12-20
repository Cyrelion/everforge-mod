package de.everforge.mod.compat.jade;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ItemView;
import snownee.jade.api.view.ViewGroup;

/**
 * Read-only Jade integration for the frequency-based inventory exposed by
 * Create: Ender Link. Jade discovers this class only when Ender Link is present.
 */
@WailaPlugin("createenderlink")
public final class EnderVaultJadePlugin implements IWailaPlugin {
    private static final ResourceLocation VAULT_ID =
            ResourceLocation.fromNamespaceAndPath("createenderlink", "ender_vault");
    private static final ResourceLocation PROVIDER_ID =
            ResourceLocation.fromNamespaceAndPath("everforge_mod", "ender_vault_storage");
    private static final String USED_SLOTS = "UsedSlots";
    private static final String TOTAL_SLOTS = "TotalSlots";

    private boolean registered;

    @Override
    public void register(IWailaCommonRegistration registration) {
        // Jade 15.10.6 discovers plugins at load-complete, after block registration.
        // Register against the actual block class without linking to Ender Link internals.
        BuiltInRegistries.BLOCK.getOptional(VAULT_ID).ifPresent(block -> {
            registration.registerItemStorage(Provider.INSTANCE, block.getClass());
            registered = true;
        });
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        if (registered) {
            registration.registerItemStorageClient(Provider.INSTANCE);
        }
    }

    private static boolean isEnderVault(Accessor<?> accessor) {
        return accessor instanceof BlockAccessor block
                && VAULT_ID.equals(BuiltInRegistries.BLOCK.getKey(block.getBlock()));
    }

    enum Provider implements IServerExtensionProvider<ItemStack>,
            IClientExtensionProvider<ItemStack, ItemView> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return PROVIDER_ID;
        }

        @Override
        public int getDefaultPriority() {
            // Prefer this specific provider to Jade's generic capability provider (9999).
            return 0;
        }

        @Override
        public boolean shouldRequestData(Accessor<?> accessor) {
            // Ender Link deliberately returns null for its item capability on the client.
            // Request server data based on the block ID, not on the client capability.
            return isEnderVault(accessor);
        }

        @Override
        public List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
            if (!isEnderVault(accessor)
                    || !(accessor instanceof BlockAccessor block)
                    || !(accessor.getLevel() instanceof ServerLevel level)
                    || !level.hasChunkAt(block.getPosition())) {
                return null;
            }

            BlockEntity blockEntity = block.getBlockEntity();
            if (blockEntity == null || blockEntity.isRemoved()) {
                return null;
            }

            // Resolve the current frequency through Ender Link's public NeoForge
            // capability for the looked-at block. Never cache or mutate the handler.
            IItemHandler handler = level.getCapability(
                    Capabilities.ItemHandler.BLOCK,
                    block.getPosition(),
                    block.getBlockState(),
                    blockEntity,
                    null);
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
                // Merge only equal item types AND data components. Copy before
                // accumulating so the real inventory is never altered.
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

            // A group is emitted even for an empty inventory so that 0/N is visible.
            ViewGroup<ItemStack> group = new ViewGroup<>(contents);
            CompoundTag metadata = group.getExtraData();
            metadata.putInt(USED_SLOTS, usedSlots);
            metadata.putInt(TOTAL_SLOTS, totalSlots);
            return List.of(group);
        }

        @Override
        public List<ClientViewGroup<ItemView>> getClientGroups(
                Accessor<?> accessor, List<ViewGroup<ItemStack>> groups) {
            return ClientViewGroup.map(groups, ItemView::new, (serverGroup, clientGroup) -> {
                CompoundTag metadata = serverGroup.getExtraData();
                int used = metadata.getInt(USED_SLOTS);
                int total = metadata.getInt(TOTAL_SLOTS);
                int percent = total > 0 ? Math.round(100f * used / total) : 0;
                clientGroup.title = Component.translatable(
                        "everforge.jade.ender_vault.shared_storage", used, total, percent);
            });
        }
    }
}
