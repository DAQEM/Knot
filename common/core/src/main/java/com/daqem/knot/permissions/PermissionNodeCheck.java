package com.daqem.knot.permissions;

import com.daqem.knot.Knot;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;

/**
 * The check behind {@link PermissionsService#require(String, PermissionLevel)}. Use that method instead of creating
 * this check directly, as the node also has to be made known to the loader's permission system.
 * <p>
 * Command requirements only get to see a {@link PermissionSet}, not the command source. Players therefore expose a
 * {@link PlayerPermissionSet}, which carries the player to resolve the node for. Any other source (console, command
 * blocks, functions) is checked against the fallback level.
 *
 * @param node          The full permission node (e.g., "knot.command.fly").
 * @param fallbackLevel The level that is required when no permission manager decides on the node.
 */
public record PermissionNodeCheck(String node, PermissionLevel fallbackLevel) implements PermissionCheck {

    public static final MapCodec<PermissionNodeCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("node").forGetter(PermissionNodeCheck::node),
            PermissionLevel.CODEC.fieldOf("fallback_level").forGetter(PermissionNodeCheck::fallbackLevel)
    ).apply(instance, PermissionNodeCheck::new));

    @Override
    public boolean check(PermissionSet permissions) {
        if (permissions instanceof PlayerPermissionSet playerPermissions) {
            return Knot.PERMISSIONS.check(playerPermissions.player(), node, fallbackLevel);
        }
        // PermissionSet.NO_PERMISSIONS does not even contain level ALL. Commands that fail against it are sent to the
        // client as restricted, which makes it ask for confirmation before running them from a click event.
        return fallbackLevel == PermissionLevel.ALL || permissions.hasPermission(new Permission.HasCommandLevel(fallbackLevel));
    }

    @Override
    public MapCodec<PermissionNodeCheck> codec() {
        return MAP_CODEC;
    }
}
