package com.daqem.knot.fabric.permissions;

import com.daqem.knot.permissions.PermissionsService;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public class FabricPermissionsService implements PermissionsService {

    private static final boolean PERMISSIONS_API_LOADED = FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0");

    @Override
    public boolean check(CommandSourceStack source, String permissionNode) {
        return check(source, permissionNode, Commands.LEVEL_GAMEMASTERS);
    }

    @Override
    public boolean check(CommandSourceStack source, String permissionNode, int fallbackLevel) {
        if (PERMISSIONS_API_LOADED) {
            try {
                return me.lucko.fabric.api.permissions.v0.Permissions.check(source, permissionNode, fallbackLevel);
            } catch (Exception t) {
                return source.hasPermission(fallbackLevel);
            }
        }
        return source.hasPermission(fallbackLevel);
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode) {
        return check(player, permissionNode, Commands.LEVEL_GAMEMASTERS);
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode, int fallbackLevel) {
        if (PERMISSIONS_API_LOADED) {
            try {
                return me.lucko.fabric.api.permissions.v0.Permissions.check(player, permissionNode, fallbackLevel);
            } catch (Exception t) {
                return player.hasPermissions(fallbackLevel);
            }
        }
        return player.hasPermissions(fallbackLevel);
    }
}