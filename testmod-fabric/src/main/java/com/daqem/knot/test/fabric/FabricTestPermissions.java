package com.daqem.knot.test.fabric;

import com.daqem.knot.test.permission.TestPermissionManager;
import me.lucko.fabric.api.permissions.v0.PermissionCheckEvent;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

final class FabricTestPermissions {

    private FabricTestPermissions() {
    }

    static void register() {
        PermissionCheckEvent.EVENT.register((source, node) -> {
            if (source instanceof CommandSourceStack stack && stack.getEntity() instanceof ServerPlayer player) {
                return TestPermissionManager.get(player.getUUID(), node).map(TriState::of).orElse(TriState.DEFAULT);
            }
            return TriState.DEFAULT;
        });
    }
}
