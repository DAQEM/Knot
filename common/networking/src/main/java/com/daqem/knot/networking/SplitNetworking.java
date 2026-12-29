package com.daqem.knot.networking;

import com.daqem.knot.api.platform.KnotEnvironment;
import com.daqem.knot.api.platform.Platform;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Uses the loader's original channels for small packets and negotiated Knot channels for large ones. */
public final class SplitNetworking implements NetworkingService {
    private final NetworkingService wire;
    private final Direction<ServerboundContext> toServer = new Direction<>("serverbound", 32767);
    private final Direction<ClientboundContext> toClient = new Direction<>("clientbound", 1048576);

    public SplitNetworking(NetworkingService wire) {
        this.wire = wire;
    }

    public void init() {
        wire.registerServerbound(toServer.type, toServer.codec(), () -> (part, ctx) -> {
            var player = ctx.player();
            if (!player.hasDisconnected()) toServer.receive(player.connection, player.registryAccess(), part, ctx);
        });
        wire.registerClientbound(toClient.type, toClient.codec(), () -> (part, ctx) -> Client.receive(toClient, part, ctx));
    }

    public void serverTick() { toServer.assembly.expire(System.nanoTime()); }
    public void clientTick() { toClient.assembly.expire(System.nanoTime()); }
    public void disconnected(ServerPlayer player) { toServer.assembly.disconnect(player.connection); }
    public void clientDisconnected() { toClient.assembly.clear(); }
    public void serverStopped() { toServer.assembly.clear(); }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                   Supplier<BiConsumer<T, ServerboundContext>> handler) {
        wire.registerServerbound(type, codec, handler);
        toServer.register(type, codec, handler);
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                   Supplier<BiConsumer<T, ClientboundContext>> handler) {
        wire.registerClientbound(type, codec, handler);
        toClient.register(type, codec, handler);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        send(player, payload, false);
    }

    @Override
    public void sendToPlayerIfSupported(ServerPlayer player, CustomPacketPayload payload) {
        if (canSendToPlayer(player, payload.type())) send(player, payload, true);
    }

    private void send(ServerPlayer player, CustomPacketPayload payload, boolean optional) {
        toClient.send(payload, player.registryAccess(), packet -> wire.sendToPlayer(player, packet),
                type -> wire.canSendToPlayer(player, type), optional);
    }

    @Override
    public void sendToPlayers(Iterable<ServerPlayer> players, CustomPacketPayload payload) {
        for (var player : players) sendToPlayer(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        if (Platform.INFO.getEnvironment() == KnotEnvironment.PHYSICAL_CLIENT) Client.send(this, payload, false);
    }

    @Override
    public void sendToServerIfSupported(CustomPacketPayload payload) {
        if (canSendToServer(payload.type())) Client.send(this, payload, true);
    }

    @Override
    public boolean canSendToPlayer(ServerPlayer player, Type<?> type) { return wire.canSendToPlayer(player, type); }
    @Override
    public boolean canSendToServer(Type<?> type) { return wire.canSendToServer(type); }

    private static final class Client {
        static void send(SplitNetworking service, CustomPacketPayload payload, boolean optional) {
            var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
            if (connection != null) service.toServer.send(payload, connection.registryAccess(),
                    service.wire::sendToServer, service.wire::canSendToServer, optional);
        }

        static void receive(Direction<ClientboundContext> direction, Part part, ClientboundContext ctx) {
            var connection = ctx.player().connection;
            if (connection == net.minecraft.client.Minecraft.getInstance().getConnection())
                direction.receive(connection, connection.registryAccess(), part, ctx);
        }
    }

    record Part(Type<Part> type, Identifier channel, long sequence, int length, int index, byte[] bytes)
            implements CustomPacketPayload {}

    private record Registration<T extends CustomPacketPayload, C>(StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                  Supplier<BiConsumer<T, C>> handler) {
        @SuppressWarnings("unchecked") // looked up by the payload's registered type
        void encode(RegistryFriendlyByteBuf buf, CustomPacketPayload payload) {
            codec.encode(buf, (T) payload);
        }

        void dispatch(RegistryAccess registries, byte[] bytes, C ctx) {
            var buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), registries);
            T payload;
            try {
                payload = codec.decode(buf);
                if (buf.isReadable()) return;
            } catch (RuntimeException malformed) {
                return;
            } finally {
                buf.release();
            }
            handler.get().accept(payload, ctx);
        }
    }

    static final class Direction<C> {
        final Type<Part> type;
        final int threshold;
        final AtomicLong sequence = new AtomicLong();
        final ChunkAssembly assembly = new ChunkAssembly();
        final Map<Identifier, Registration<?, C>> registrations = new ConcurrentHashMap<>();

        Direction(String name, int threshold) {
            type = new Type<>(Identifier.fromNamespaceAndPath("knot", "split_v1/" + name));
            this.threshold = threshold;
        }

        <T extends CustomPacketPayload> void register(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                      Supplier<BiConsumer<T, C>> handler) {
            registrations.put(type.id(), new Registration<>(codec, handler));
        }

        StreamCodec<RegistryFriendlyByteBuf, Part> codec() {
            return StreamCodec.of((buf, part) -> {
                buf.writeUtf(part.channel.toString(), 256);
                buf.writeLong(part.sequence);
                buf.writeInt(part.length);
                buf.writeInt(part.index);
                buf.writeByteArray(part.bytes);
            }, buf -> new Part(type, Identifier.parse(buf.readUtf(256)), buf.readLong(), buf.readInt(), buf.readInt(),
                    buf.readByteArray(ChunkAssembly.PART)));
        }

        void send(CustomPacketPayload payload, RegistryAccess registries, Consumer<CustomPacketPayload> send,
                  Predicate<Type<?>> supports, boolean optional) {
            Identifier id = payload.type().id();
            var registration = registrations.get(id);
            if (registration == null) {
                send.accept(payload);
                return;
            }
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(256, ChunkAssembly.LIMIT), registries);
            try {
                registration.encode(buf, payload);
                int length = buf.readableBytes();
                if (length <= threshold) {
                    send.accept(payload);
                    return;
                }
                if (!supports.test(type) || !supports.test(payload.type())) {
                    if (optional) return;
                    throw new IllegalStateException("Unsupported large payload " + id);
                }
                if (id.toString().length() > 256) throw new IllegalArgumentException("Split channel name too long");
                long number = sequence.incrementAndGet();
                for (int index = 0; buf.isReadable(); index++) {
                    byte[] bytes = new byte[Math.min(buf.readableBytes(), ChunkAssembly.PART)];
                    buf.readBytes(bytes);
                    send.accept(new Part(type, id, number, length, index, bytes));
                }
            } finally {
                buf.release();
            }
        }

        void receive(Object peer, RegistryAccess registries, Part part, C ctx) {
            var registration = registrations.get(part.channel);
            if (registration == null || part.length <= threshold) {
                assembly.discard(peer, part.sequence);
                return;
            }
            var bytes = assembly.accept(peer, part.sequence, part.channel.toString(), part.length, part.index, part.bytes, System.nanoTime());
            if (bytes != null) registration.dispatch(registries, bytes, ctx);
        }
    }
}
