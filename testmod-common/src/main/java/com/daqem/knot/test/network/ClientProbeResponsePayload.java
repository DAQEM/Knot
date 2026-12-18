package com.daqem.knot.test.network;

import com.daqem.knot.test.Test;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ClientProbeResponsePayload(String requestId, String result) implements CustomPacketPayload {

    public static final Type<@NotNull ClientProbeResponsePayload> TYPE = new Type<>(Test.API.getId("client_probe_response"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientProbeResponsePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ClientProbeResponsePayload::requestId,
            ByteBufCodecs.STRING_UTF8, ClientProbeResponsePayload::result,
            ClientProbeResponsePayload::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
