package de.everforge.mod.compat.enderlink;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import de.everforge.mod.client.EnderVaultGoggles;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** On-demand, read-only goggles data; does not depend on Jade being installed. */
public final class EnderVaultNetwork {
    public static final int MAX_ENTRIES = 27;
    private static final long MIN_REQUEST_INTERVAL_NS = 200_000_000L;
    // Accessed only by the main server thread; disconnected players are not retained.
    private static final Map<ServerPlayer, Long> LAST_REQUEST = new WeakHashMap<>();

    private EnderVaultNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").optional();
        registrar.playToServer(Request.TYPE, Request.CODEC, EnderVaultNetwork::handleRequest);
        registrar.playToClient(Response.TYPE, Response.CODEC,
                (response, context) -> EnderVaultGoggles.accept(response));
    }

    private static void handleRequest(Request request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !NetworkRegistry.hasChannel(context.listener(), Response.TYPE.id())) {
            return;
        }

        long now = System.nanoTime();
        Long last = LAST_REQUEST.get(player);
        if (last != null && now - last < MIN_REQUEST_INTERVAL_NS) {
            return;
        }
        LAST_REQUEST.put(player, now);

        ServerLevel level = player.serverLevel();
        BlockPos pos = request.pos();
        double reach = player.blockInteractionRange() + 1.0;
        if (!level.dimension().location().equals(request.dimension())
                || player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > reach * reach
                || !level.hasChunkAt(pos)) {
            return;
        }

        EnderVaultInventory.Snapshot snapshot = EnderVaultInventory.read(level, pos);
        if (snapshot == null) {
            return;
        }

        List<Entry> entries = new ArrayList<>();
        for (ItemStack stack : snapshot.contents()) {
            if (entries.size() >= MAX_ENTRIES) {
                break;
            }
            // Only the visible name and count are needed, not the item's data components.
            entries.add(new Entry(stack.getHoverName().copy(), stack.getCount()));
        }
        PacketDistributor.sendToPlayer(player, new Response(request.id(),
                snapshot.usedSlots(), snapshot.totalSlots(), snapshot.contents().size(), entries));
    }

    public record Request(BlockPos pos, ResourceLocation dimension, long id) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("everforge_mod", "ender_vault_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.of(
                (buf, value) -> {
                    buf.writeBlockPos(value.pos());
                    buf.writeResourceLocation(value.dimension());
                    buf.writeVarLong(value.id());
                },
                buf -> new Request(buf.readBlockPos(), buf.readResourceLocation(), buf.readVarLong()));

        @Override
        public Type<Request> type() {
            return TYPE;
        }
    }

    public record Entry(Component name, int count) {}

    public record Response(long id, int usedSlots, int totalSlots, int totalEntries,
                           List<Entry> entries) implements CustomPacketPayload {
        public static final Type<Response> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("everforge_mod", "ender_vault_response"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Response> CODEC = StreamCodec.of(
                (buf, value) -> {
                    buf.writeVarLong(value.id());
                    buf.writeVarInt(value.usedSlots());
                    buf.writeVarInt(value.totalSlots());
                    buf.writeVarInt(value.totalEntries());
                    buf.writeVarInt(value.entries().size());
                    for (Entry entry : value.entries()) {
                        ComponentSerialization.STREAM_CODEC.encode(buf, entry.name());
                        buf.writeVarInt(entry.count());
                    }
                },
                buf -> {
                    long id = buf.readVarLong();
                    int used = buf.readVarInt();
                    int total = buf.readVarInt();
                    int totalEntries = buf.readVarInt();
                    int size = buf.readVarInt();
                    if (size < 0 || size > MAX_ENTRIES || used < 0 || total < used
                            || totalEntries < size || totalEntries > used) {
                        throw new IllegalArgumentException("Invalid Ender Vault snapshot");
                    }
                    List<Entry> entries = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        Component name = ComponentSerialization.STREAM_CODEC.decode(buf);
                        int count = buf.readVarInt();
                        if (count < 1) {
                            throw new IllegalArgumentException("Invalid Ender Vault item count");
                        }
                        entries.add(new Entry(name, count));
                    }
                    return new Response(id, used, total, totalEntries, List.copyOf(entries));
                });

        @Override
        public Type<Response> type() {
            return TYPE;
        }
    }
}
