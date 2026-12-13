package com.daqem.knot.permissions;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import org.jetbrains.annotations.ApiStatus;

/**
 * The permissions of a player, carrying the player along so {@link PermissionNodeCheck} can resolve permission nodes.
 * Stays level based, as the game and other mods read the permission level from it.
 */
@ApiStatus.Internal
public record PlayerPermissionSet(ServerPlayer player, LevelBasedPermissionSet delegate) implements LevelBasedPermissionSet {

    @Override
    public PermissionLevel level() {
        return delegate.level();
    }

    @Override
    public boolean hasPermission(Permission permission) {
        return delegate.hasPermission(permission);
    }
}
