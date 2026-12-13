package com.daqem.knot.neoforge.permissions;

import com.daqem.knot.KnotMod;
import com.daqem.knot.api.Constants;
import com.daqem.knot.permissions.PermissionsService;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.exceptions.UnregisteredPermissionException;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class NeoForgePermissionsService implements PermissionsService {

    private static final Map<String, PermissionNode<Boolean>> NODES = new ConcurrentHashMap<>();

    /**
     * The nodes used in command requirements, with the highest fallback level they are used with. NeoForge needs to
     * know these upfront. Commands are registered while the data packs load, which is before the nodes are gathered.
     */
    private static final Map<String, PermissionLevel> REQUIRED_NODES = new ConcurrentHashMap<>();
    private static final Set<String> REPORTED_LATE_NODES = ConcurrentHashMap.newKeySet();

    /**
     * The fallback level of the check that is being resolved. A node has a single default resolver, while every check
     * can come with its own fallback level.
     */
    private static final ScopedValue<PermissionLevel> FALLBACK_LEVEL = ScopedValue.newInstance();

    /**
     * Runs last and skips nodes that are already present, as registering a node twice crashes the server.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGatherPermissionNodes(PermissionGatherEvent.Nodes event) {
        for (String permissionNode : REQUIRED_NODES.keySet()) {
            PermissionNode<Boolean> node = getNode(permissionNode);
            if (event.getNodes().stream().noneMatch(other -> other.getNodeName().equals(node.getNodeName()))) {
                event.addNodes(node);
            }
        }
    }

    private static PermissionNode<Boolean> getNode(String permissionNode) {
        return NODES.computeIfAbsent(permissionNode, id -> {
            int dotIndex = id.indexOf('.');
            String namespace = dotIndex > 0 ? id.substring(0, dotIndex) : "knot";
            String path = dotIndex > 0 ? id.substring(dotIndex + 1) : id;

            return new PermissionNode<>(
                    namespace,
                    path,
                    PermissionTypes.BOOLEAN,
                    (player, uuid, context) -> hasFallbackLevel(player, FALLBACK_LEVEL.orElse(
                            REQUIRED_NODES.getOrDefault(id, PermissionLevel.GAMEMASTERS)))
            );
        });
    }

    /**
     * @param player The player, or null when a permission manager resolves the node for an offline player.
     */
    private static boolean hasFallbackLevel(@Nullable ServerPlayer player, PermissionLevel fallbackLevel) {
        if (player == null) {
            return fallbackLevel == PermissionLevel.ALL;
        }
        return player.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
    }

    @Override
    public <T extends PermissionSetSupplier> PermissionProviderCheck<T> require(String permissionNode, PermissionLevel fallbackLevel) {
        REQUIRED_NODES.merge(permissionNode, fallbackLevel, (a, b) -> a.isEqualOrHigherThan(b) ? a : b);
        return PermissionsService.super.require(permissionNode, fallbackLevel);
    }

    @Override
    public boolean check(CommandSourceStack source, String permissionNode) {
        return check(source, permissionNode, PermissionLevel.GAMEMASTERS);
    }

    @Override
    public boolean check(CommandSourceStack source, String permissionNode, PermissionLevel fallbackLevel) {
        if (source.getEntity() instanceof ServerPlayer player) {
            return check(player, permissionNode, fallbackLevel);
        }
        return source.permissions().hasPermission(new Permission.HasCommandLevel(fallbackLevel));
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode) {
        return check(player, permissionNode, PermissionLevel.GAMEMASTERS);
    }

    @Override
    public boolean check(ServerPlayer player, String permissionNode, PermissionLevel fallbackLevel) {
        try {
            return ScopedValue.where(FALLBACK_LEVEL, fallbackLevel)
                    .call(() -> PermissionAPI.getPermission(player, getNode(permissionNode)));
        } catch (UnregisteredPermissionException e) {
            if (REQUIRED_NODES.containsKey(permissionNode) && REPORTED_LATE_NODES.add(permissionNode)) {
                KnotMod.API.warn("Permission node {} was added after the server started. It uses the operator level until the next start.", permissionNode);
            }
            return hasFallbackLevel(player, fallbackLevel);
        } catch (Exception e) {
            return hasFallbackLevel(player, fallbackLevel);
        }
    }
}
