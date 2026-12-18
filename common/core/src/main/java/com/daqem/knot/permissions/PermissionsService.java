package com.daqem.knot.permissions;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

public interface PermissionsService {

    /**
     * Checks if the given CommandSourceStack has the specified permission. Defaults to level 2.
     *
     * @param source         The command source stack.
     * @param permissionNode The permission node (e.g., "knot.command.fly").
     * @return True if the source has permission, false otherwise.
     */
    boolean check(CommandSourceStack source, String permissionNode);

    /**
     * Checks if the given CommandSourceStack has the specified permission.
     *
     * @param source         The command source stack.
     * @param permissionNode The permission node (e.g., "knot.command.fly").
     * @param fallbackLevel  The OP level to fall back to if no permission manager is found (0-4).
     * @return True if the source has permission, false otherwise.
     */
    boolean check(CommandSourceStack source, String permissionNode, int fallbackLevel);

    /**
     * Checks if the given ServerPlayer has the specified permission. Defaults to level 2.
     *
     * @param player         The server player.
     * @param permissionNode The permission node (e.g., "knot.command.fly").
     * @return True if the player has permission, false otherwise.
     */
    boolean check(ServerPlayer player, String permissionNode);

    /**
     * Checks if the given ServerPlayer has the specified permission.
     *
     * @param player         The server player.
     * @param permissionNode The permission node (e.g., "knot.command.fly").
     * @param fallbackLevel  The OP level to fall back to if no permission manager is found (0-4).
     * @return True if the player has permission, false otherwise.
     */
    boolean check(ServerPlayer player, String permissionNode, int fallbackLevel);

    /**
     * Creates a command requirement for the specified permission. Defaults to level 2.
     *
     * @param permissionNode The full permission node (e.g., "knot.command.fly").
     * @return A requirement to pass to {@code .requires(...)}.
     * @see #require(String, int)
     */
    default Predicate<CommandSourceStack> require(String permissionNode) {
        return require(permissionNode, Commands.LEVEL_GAMEMASTERS);
    }

    /**
     * Creates a command requirement for the specified permission. Prefer this over a predicate that calls
     * {@code check}: it also makes the node known to the loader's permission system.
     * <p>
     * Players are checked like {@link #check(ServerPlayer, String, int)} does. Sources without a player of
     * their own, such as the console, command blocks and functions, are checked against the fallback level.
     * <p>
     * Create the requirement while registering commands. NeoForge only accepts permission nodes until the server has
     * started, so a node that first appears after a later {@code /reload} uses the fallback level until the next start.
     *
     * @param permissionNode The full permission node (e.g., "knot.command.fly").
     * @param fallbackLevel  The OP level to fall back to if no permission manager decides on the node (0-4).
     * @return A requirement to pass to {@code .requires(...)}.
     */
    default Predicate<CommandSourceStack> require(String permissionNode, int fallbackLevel) {
        return new PermissionNodeCheck(permissionNode, fallbackLevel);
    }
}
