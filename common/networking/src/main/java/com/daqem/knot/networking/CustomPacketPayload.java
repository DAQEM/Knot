package com.daqem.knot.networking;

import net.minecraft.resources.ResourceLocation;

/**
 * A packet that can be sent with {@link NetworkingService}.
 * <p>
 * Minecraft only got its own version of this in 1.20.2. This has the same shape as the one in 1.20.5 and newer, so
 * packets can be shared with newer versions by only changing imports.
 */
public interface CustomPacketPayload {

    Type<? extends CustomPacketPayload> type();

    /**
     * @param id The channel of the packet. It has to be unique for each packet.
     */
    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}
