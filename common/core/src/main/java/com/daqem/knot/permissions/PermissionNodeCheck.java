package com.daqem.knot.permissions;

import com.daqem.knot.Knot;
import com.daqem.knot.mixin.CommandSourceStackAccessor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/**
 * The requirement behind {@link PermissionsService#require(String, int)}. Use that method instead of creating this
 * check directly, as the node also has to be made known to the loader's permission system.
 * <p>
 * The node is resolved for the player that runs the command, also when they run it as another entity. Any other source
 * (console, command blocks, functions) is checked against the fallback level.
 *
 * @param node          The full permission node (e.g., "knot.command.fly").
 * @param fallbackLevel The level that is required when no permission manager decides on the node (0-4).
 */
public record PermissionNodeCheck(String node, int fallbackLevel) implements Predicate<CommandSourceStack> {

    @Override
    public boolean test(CommandSourceStack source) {
        CommandSourceStackAccessor accessor = (CommandSourceStackAccessor) source;
        if (accessor.knot$getSource() instanceof ServerPlayer player && hasOwnLevel(player, accessor.knot$getPermissionLevel())) {
            return Knot.PERMISSIONS.check(player, node, fallbackLevel);
        }
        return source.hasPermission(fallbackLevel);
    }

    /**
     * Functions keep the player as their source, but run with a permission level of their own.
     */
    private static boolean hasOwnLevel(ServerPlayer player, int permissionLevel) {
        return player.hasPermissions(permissionLevel) && !player.hasPermissions(permissionLevel + 1);
    }
}
