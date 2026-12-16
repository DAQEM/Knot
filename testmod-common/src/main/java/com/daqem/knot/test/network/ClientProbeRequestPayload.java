package com.daqem.knot.test.network;

import com.daqem.knot.test.Test;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ClientProbeRequestPayload(String requestId, String action) implements CustomPacketPayload {

    public static final Type<@NotNull ClientProbeRequestPayload> TYPE = new Type<>(Test.API.getId("client_probe_request"));

    public static final StreamCodec<FriendlyByteBuf, ClientProbeRequestPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ClientProbeRequestPayload::requestId,
            ByteBufCodecs.STRING_UTF8, ClientProbeRequestPayload::action,
            ClientProbeRequestPayload::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
