package com.daqem.knot.test.network;

import com.daqem.knot.networking.ServerboundContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientProbeStore {

    private static final Map<String, String> RESPONSES = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, String>> RESPONSES_BY_PLAYER = new ConcurrentHashMap<>();

    private ClientProbeStore() {
    }

    public static void handleResponse(@NotNull ClientProbeResponsePayload payload, @NotNull ServerboundContext context) {
        String playerName = context.player().getName().getString();
        RESPONSES.put(payload.requestId(), payload.result());
        RESPONSES_BY_PLAYER
                .computeIfAbsent(payload.requestId(), k -> new ConcurrentHashMap<>())
                .put(playerName, payload.result());
    }

    public static void clearRequest(String requestId) {
        RESPONSES.remove(requestId);
        RESPONSES_BY_PLAYER.remove(requestId);
    }

    public static void clearAll() {
        RESPONSES.clear();
        RESPONSES_BY_PLAYER.clear();
    }

    public static String getResponse(String requestId) {
        return RESPONSES.get(requestId);
    }

    public static Map<String, String> getPlayerResponses(String requestId) {
        return RESPONSES_BY_PLAYER.getOrDefault(requestId, Map.of());
    }
}
