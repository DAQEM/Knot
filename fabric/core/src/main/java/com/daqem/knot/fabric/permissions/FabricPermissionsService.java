package com.daqem.knot.fabric.permissions;

import com.daqem.knot.permissions.PermissionsService;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

public class FabricPermissionsService implements PermissionsService {

    private static final boolean PERMISSIONS_API_LOADED = FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0");

    @Override
    public boolean check(CommandSourceStack source, String permissionNode) {
        return check(source, permissionNode, PermissionLevel.GAMEMASTERS);
    }

    @Override
    public boolean check(CommandSourceStack source, String permissionNode, PermissionLevel fallbackLevel) {
        if (PERMISSIONS_API_LOADED) {
            try {
                // Use Permissions.require(...).test(source) instead of Permissions.check(CommandSourceStack, ...)
                // because fabric-permissions-api 0.7.0 only defines check(SharedSuggestionProvider, ...) while
                // 0.7.1+/0.7.2 added check(CommandSourceStack, ...); require(String, PermissionLevel) is binary-compatible
                // across both 0.7.0 and 0.7.1+.
                return me.lucko.fabric.api.permissions.v0.Permissions.require(permissionNode, fallbackLevel).test(source);
            } catch (Throwable t) {
                return source.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
            }
        }
        return source.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode) {
        return check(player, permissionNode, PermissionLevel.GAMEMASTERS);
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode, PermissionLevel fallbackLevel) {
        if (PERMISSIONS_API_LOADED) {
            try {
                return me.lucko.fabric.api.permissions.v0.Permissions.check(player, permissionNode, fallbackLevel);
            } catch (Throwable t) {
                return player.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
            }
        }
        return player.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
    }
}