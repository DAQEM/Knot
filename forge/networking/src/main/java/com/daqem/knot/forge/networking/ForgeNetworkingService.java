package com.daqem.knot.forge.networking;

import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.ClientboundContext;
import com.daqem.knot.networking.CustomPacketPayload;
import com.daqem.knot.networking.NetworkingService;
import com.daqem.knot.networking.ServerboundContext;
import com.mojang.logging.LogUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Every payload gets its own channel, so both sides know exactly which payloads the other side can receive.
 * <p>
 * A channel selects the codec by the class of the message, while a payload is registered by its id. That is why the payloads are wrapped.
 */
public class ForgeNetworkingService implements NetworkingService {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PROTOCOL_VERSION = "1";
    private static final int SERVERBOUND_INDEX = 0;
    private static final int CLIENTBOUND_INDEX = 1;

    private static final Map<ResourceLocation, SimpleChannel> CHANNELS = new ConcurrentHashMap<>();

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(CustomPacketPayload.Type<@NotNull T> type, StreamCodec<? super FriendlyByteBuf, T> codec, Supplier<BiConsumer<T, ServerboundContext>> handler) {
        registerMessage(type, ServerboundMessage.class, SERVERBOUND_INDEX, NetworkDirection.PLAY_TO_SERVER, codec, ServerboundMessage::new, (payload, context) -> {
            ServerPlayer player = context.getSender();
            handler.get().accept(payload, () -> player);
        });
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(CustomPacketPayload.Type<@NotNull T> type, StreamCodec<? super FriendlyByteBuf, T> codec, Supplier<BiConsumer<T, ClientboundContext>> handler) {
        registerMessage(type, ClientboundMessage.class, CLIENTBOUND_INDEX, NetworkDirection.PLAY_TO_CLIENT, codec, ClientboundMessage::new,
                (payload, context) -> ClientHandlerIsolator.handle(handler.get(), payload));
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientHandlerIsolator.sendToServer(payload);
        }
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        // The packet goes through the listener, because the connection of a fake player would keep it in memory forever.
        player.connection.send(getChannel(payload.type()).toVanillaPacket(new ClientboundMessage(payload), NetworkDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToPlayers(Iterable<ServerPlayer> players, CustomPacketPayload payload) {
        for (ServerPlayer player : players) {
            this.sendToPlayer(player, payload);
        }
    }

    @Override
    public boolean canSendToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return player.connection != null && isRemotePresent(player.connection.connection, type);
    }

    @Override
    public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return ClientHandlerIsolator.canSendToServer(type);
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload, M extends Message> void registerMessage(CustomPacketPayload.Type<T> type, Class<M> messageClass, int index, NetworkDirection direction, StreamCodec<? super FriendlyByteBuf, T> codec, Function<CustomPacketPayload, M> wrapper, BiConsumer<T, NetworkEvent.Context> handler) {
        // A side without the channel can still connect, which is what canSendToPlayer and canSendToServer are for.
        CHANNELS.computeIfAbsent(type.id(), id -> NetworkRegistry.newSimpleChannel(
                id,
                () -> PROTOCOL_VERSION,
                NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION::equals),
                NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION::equals)
        )).messageBuilder(messageClass, index, direction)
                .encoder((message, buffer) -> codec.encode(buffer, (T) message.payload()))
                .decoder(buffer -> wrapper.apply(codec.decode(buffer)))
                .consumerNetworkThread((message, contextSupplier) -> {
                    NetworkEvent.Context context = contextSupplier.get();
                    context.enqueueWork(() -> handler.accept((T) message.payload(), context)).exceptionally(throwable -> {
                        LOGGER.error("Failed to handle payload {}", type.id(), throwable);
                        return null;
                    });
                    context.setPacketHandled(true);
                })
                .add();
    }

    private static SimpleChannel getChannel(CustomPacketPayload.Type<?> type) {
        SimpleChannel channel = CHANNELS.get(type.id());
        if (channel == null) {
            throw new IllegalArgumentException("Payload " + type.id() + " is not registered");
        }
        return channel;
    }

    private static boolean isRemotePresent(Connection connection, CustomPacketPayload.Type<?> type) {
        SimpleChannel channel = CHANNELS.get(type.id());
        // Fake players have a connection without a network channel.
        return channel != null && connection.channel() != null && channel.isRemotePresent(connection);
    }

    private interface Message {
        CustomPacketPayload payload();
    }

    private record ServerboundMessage(CustomPacketPayload payload) implements Message {
    }

    private record ClientboundMessage(CustomPacketPayload payload) implements Message {
    }

    private static class ClientHandlerIsolator {
        static <T extends CustomPacketPayload> void handle(BiConsumer<T, ClientboundContext> handler, T payload) {
            handler.accept(payload, () -> net.minecraft.client.Minecraft.getInstance().player);
        }

        static void sendToServer(CustomPacketPayload payload) {
            net.minecraft.client.multiplayer.ClientPacketListener listener = net.minecraft.client.Minecraft.getInstance().getConnection();
            if (listener == null) {
                throw new IllegalStateException("Cannot send payload " + payload.type().id() + " while not in a game");
            }
            listener.send(getChannel(payload.type()).toVanillaPacket(new ServerboundMessage(payload), NetworkDirection.PLAY_TO_SERVER));
        }

        static boolean canSendToServer(CustomPacketPayload.Type<?> type) {
            net.minecraft.client.multiplayer.ClientPacketListener listener = net.minecraft.client.Minecraft.getInstance().getConnection();
            return listener != null && isRemotePresent(listener.getConnection(), type);
        }
    }
}
