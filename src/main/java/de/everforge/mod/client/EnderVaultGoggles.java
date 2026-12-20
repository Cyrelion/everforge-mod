package de.everforge.mod.client;

import java.lang.ref.WeakReference;
import java.util.List;

import com.simibubi.create.foundation.utility.CreateLang;
import de.everforge.mod.compat.enderlink.EnderVaultNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Client-side, short-lived cache for the currently inspected Ender Vault. */
public final class EnderVaultGoggles {
    private static final long REFRESH_NS = 500_000_000L;
    private static final long EXPIRY_NS = 2_000_000_000L;
    private static final int PREVIEW_ENTRIES = 6;

    private static WeakReference<BlockEntity> target = new WeakReference<>(null);
    private static long nextId;
    private static long pendingId;
    private static long lastRequestNs;
    private static boolean requested;
    private static long receivedNs;
    private static EnderVaultNetwork.Response snapshot;

    private EnderVaultGoggles() {}

    public static void append(BlockEntity blockEntity, List<Component> tooltip, boolean sneaking) {
        Minecraft mc = Minecraft.getInstance();
        var connection = mc.getConnection();
        if (mc.level == null || mc.level != blockEntity.getLevel()
                || blockEntity.isRemoved() || connection == null
                || !NetworkRegistry.hasChannel(connection, EnderVaultNetwork.Request.TYPE.id())
                || !NetworkRegistry.hasChannel(connection, EnderVaultNetwork.Response.TYPE.id())) {
            clearTarget();
            return;
        }

        if (target.get() != blockEntity) {
            clearTarget();
            target = new WeakReference<>(blockEntity);
        }

        long now = System.nanoTime();
        long retryInterval = pendingId == 0 ? REFRESH_NS : EXPIRY_NS;
        if (!requested || now - lastRequestNs >= retryInterval) {
            requested = true;
            lastRequestNs = now;
            pendingId = ++nextId;
            PacketDistributor.sendToServer(new EnderVaultNetwork.Request(
                    blockEntity.getBlockPos(), mc.level.dimension().location(), pendingId));
        }

        if (snapshot == null || now - receivedNs >= EXPIRY_NS) {
            snapshot = null;
            return; // No misleading zero while waiting for an authoritative snapshot.
        }

        int percent = snapshot.totalSlots() > 0
                ? Math.round(100f * snapshot.usedSlots() / snapshot.totalSlots()) : 0;
        CreateLang.builder().add(Component.translatable("everforge.jade.ender_vault.shared_storage",
                        snapshot.usedSlots(), snapshot.totalSlots(), percent))
                .style(ChatFormatting.GRAY).forGoggles(tooltip);

        int visible = Math.min(snapshot.entries().size(),
                sneaking ? EnderVaultNetwork.MAX_ENTRIES : PREVIEW_ENTRIES);
        if (snapshot.totalEntries() == 0) {
            CreateLang.builder().add(Component.translatable("everforge.goggles.ender_vault.empty"))
                    .style(ChatFormatting.DARK_GRAY).forGoggles(tooltip, 1);
        }
        for (int i = 0; i < visible; i++) {
            EnderVaultNetwork.Entry entry = snapshot.entries().get(i);
            CreateLang.builder().add(Component.literal(entry.count() + "x ").withStyle(ChatFormatting.AQUA))
                    .add(entry.name().copy()).forGoggles(tooltip, 1);
        }
        int remaining = snapshot.totalEntries() - visible;
        if (remaining > 0) {
            String key = sneaking ? "everforge.goggles.ender_vault.more"
                    : "everforge.goggles.ender_vault.more_sneak";
            CreateLang.builder().add(Component.translatable(key, remaining))
                    .style(ChatFormatting.DARK_GRAY).forGoggles(tooltip, 1);
        }
    }

    public static void accept(EnderVaultNetwork.Response response) {
        BlockEntity blockEntity = target.get();
        if (response.id() != pendingId || blockEntity == null || blockEntity.isRemoved()
                || blockEntity.getLevel() != Minecraft.getInstance().level) {
            return;
        }
        pendingId = 0;
        snapshot = response;
        receivedNs = System.nanoTime();
    }

    private static void clearTarget() {
        target.clear();
        snapshot = null;
        pendingId = 0;
    }
}
