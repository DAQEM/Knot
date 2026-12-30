package com.daqem.knot.translation;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * One part of a translation source (see {@link ServerTranslations}). {@code first} replaces what the client had for
 * the source; the client applies the source when {@code last} arrives.
 */
public record ClientboundTranslationsPayload(Identifier source, boolean first, boolean last,
                                             Map<String, Map<String, String>> languages) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundTranslationsPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("knot", "translations"));
    /** Longest key or text a single translation may have. */
    public static final int MAX_TEXT = 32767;
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTranslationsPayload> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ClientboundTranslationsPayload::source,
            ByteBufCodecs.BOOL, ClientboundTranslationsPayload::first,
            ByteBufCodecs.BOOL, ClientboundTranslationsPayload::last,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.stringUtf8(64),
                    ByteBufCodecs.<ByteBuf, String, String, Map<String, String>>map(HashMap::new,
                            ByteBufCodecs.stringUtf8(MAX_TEXT), ByteBufCodecs.stringUtf8(MAX_TEXT))),
            ClientboundTranslationsPayload::languages,
            ClientboundTranslationsPayload::new);

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
