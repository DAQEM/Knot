package com.daqem.knot.test.network;

import com.daqem.knot.networking.ServerboundContext;
import org.jetbrains.annotations.NotNull;

public final class ServerboundPayloadHandler {

    public static void handle(@NotNull ServerboundPayload serverboundPayload, ServerboundContext serverboundContext) {
        if (serverboundPayload.data().equals(TestNetworking.LARGE)) com.daqem.knot.test.event.TestEventTracker.inc("roundtrip");
    }

    private ServerboundPayloadHandler() {}
}
