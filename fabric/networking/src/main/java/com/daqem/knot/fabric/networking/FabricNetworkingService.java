package com.daqem.knot.fabric.networking;

import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.ClientboundContext;
import com.daqem.knot.networking.CustomPacketPayload;
import com.daqem.knot.networking.NetworkingService;
import com.daqem.knot.networking.ServerboundContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Fabric API only moves raw buffers in this version, so this class keeps track of the codec of every payload.
 */
public class FabricNetworkingService implements NetworkingService {

    private static final Map<ResourceLocation, StreamCodec<? super FriendlyByteBuf, ?>> SERVERBOUND_CODECS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, StreamCodec<? super FriendlyByteBuf, ?>> CLIENTBOUND_CODECS = new ConcurrentHashMap<>();

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<@NotNull T> type, StreamCodec<? super FriendlyByteBuf, T> codec, Supplier<BiConsumer<T, ServerboundContext>> handler) {
        registerCodec(SERVERBOUND_CODECS, type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, listener, buffer, responseSender) -> {
            // The buffer is released once this method returns, so it has to be read on the network thread.
            T payload = codec.decode(buffer);
            server.execute(() -> handler.get().accept(payload, () -> player));
        });
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<@NotNull T> type, StreamCodec<? super FriendlyByteBuf, T> codec, Supplier<BiConsumer<T, ClientboundContext>> handler) {
        registerCodec(CLIENTBOUND_CODECS, type, codec);

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientHandlerIsolator.register(type, codec, handler.get());
        }
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientHandlerIsolator.send(payload);
        }
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload.type().id(), encode(CLIENTBOUND_CODECS, payload));
    }

    @Override
    public void sendToPlayers(Iterable<ServerPlayer> players, CustomPacketPayload payload) {
        for (ServerPlayer player : players) {
            this.sendToPlayer(player, payload);
        }
    }

    @Override
    public boolean canSendToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return ServerPlayNetworking.canSend(player, type.id());
    }

    @Override
    public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            return ClientHandlerIsolator.canSendToServer(type);
        }
        return false;
    }

    private static void registerCodec(Map<ResourceLocation, StreamCodec<? super FriendlyByteBuf, ?>> codecs, CustomPacketPayload.Type<?> type, StreamCodec<? super FriendlyByteBuf, ?> codec) {
        if (codecs.putIfAbsent(type.id(), codec) != null) {
            throw new IllegalArgumentException("Payload " + type.id() + " is already registered");
        }
    }

    @SuppressWarnings("unchecked")
    private static FriendlyByteBuf encode(Map<ResourceLocation, StreamCodec<? super FriendlyByteBuf, ?>> codecs, CustomPacketPayload payload) {
        StreamCodec<? super FriendlyByteBuf, CustomPacketPayload> codec = (StreamCodec<? super FriendlyByteBuf, CustomPacketPayload>) codecs.get(payload.type().id());
        if (codec == null) {
            throw new IllegalArgumentException("Payload " + payload.type().id() + " is not registered for this direction");
        }
        FriendlyByteBuf buffer = PacketByteBufs.create();
        codec.encode(buffer, payload);
        return buffer;
    }

    private static class ClientHandlerIsolator {
        static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<@NotNull T> type, StreamCodec<? super FriendlyByteBuf, T> codec, BiConsumer<T, ClientboundContext> handler) {
            ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, listener, buffer, responseSender) -> {
                T payload = codec.decode(buffer);
                client.execute(() -> handler.accept(payload, () -> client.player));
            });
        }

        static void send(CustomPacketPayload payload) {
            ClientPlayNetworking.send(payload.type().id(), encode(SERVERBOUND_CODECS, payload));
        }

        static boolean canSendToServer(CustomPacketPayload.Type<?> type) {
            return ClientPlayNetworking.canSend(type.id());
        }
    }
}
