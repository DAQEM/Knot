package com.daqem.knot.test.permission;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The decisions of a fake permission manager, which is hooked into the permission system of each loader.
 */
public final class TestPermissionManager {

    private static final Map<String, Boolean> DECISIONS = new ConcurrentHashMap<>();

    private TestPermissionManager() {
    }

    public static void set(UUID player, String node, boolean allowed) {
        DECISIONS.put(player + ":" + node, allowed);
    }

    public static void unset(UUID player, String node) {
        DECISIONS.remove(player + ":" + node);
    }

    public static Optional<Boolean> get(UUID player, String node) {
        return Optional.ofNullable(DECISIONS.get(player + ":" + node));
    }
}
