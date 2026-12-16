package com.daqem.knot.test.network;

import com.daqem.knot.test.Test;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ClientProbeResponsePayload(String requestId, String result) implements CustomPacketPayload {

    public static final Type<@NotNull ClientProbeResponsePayload> TYPE = new Type<>(Test.API.getId("client_probe_response"));

    public static final StreamCodec<FriendlyByteBuf, ClientProbeResponsePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ClientProbeResponsePayload::requestId,
            ByteBufCodecs.STRING_UTF8, ClientProbeResponsePayload::result,
            ClientProbeResponsePayload::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
