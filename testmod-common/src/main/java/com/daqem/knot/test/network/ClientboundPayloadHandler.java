package com.daqem.knot.test.network;

import com.daqem.knot.networking.ClientboundContext;
import org.jetbrains.annotations.NotNull;

public class ClientboundPayloadHandler {

    public static void handle(@NotNull ClientboundPayload clientboundPayload, ClientboundContext clientboundContext) {
        if (clientboundPayload.data().startsWith("split:")) {
            com.daqem.knot.Knot.NETWORKING.sendToServer(new ServerboundPayload(clientboundPayload.data()));
        }
    }
}
