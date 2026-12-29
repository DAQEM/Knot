package com.daqem.knot.test.network;

import com.daqem.knot.Knot;

public interface TestNetworking {
    String LARGE = "split:" + "0123456789".repeat(120000);

    static void init() {
        Knot.NETWORKING.registerClientbound(ClientboundPayload.TYPE, ClientboundPayload.CODEC, () -> ClientboundPayloadHandler::handle);
        Knot.NETWORKING.registerServerbound(ServerboundPayload.TYPE, ServerboundPayload.CODEC, () -> ServerboundPayloadHandler::handle);
        Knot.NETWORKING.registerClientbound(ClientProbeRequestPayload.TYPE, ClientProbeRequestPayload.CODEC, () -> ClientProbeClientHandler::handle);
        Knot.NETWORKING.registerServerbound(ClientProbeResponsePayload.TYPE, ClientProbeResponsePayload.CODEC, () -> ClientProbeStore::handleResponse);
    }
}
