package com.daqem.knot.test.neoforge.permission;

import com.daqem.knot.test.Test;
import com.daqem.knot.test.permission.TestPermissionManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.handler.IPermissionHandler;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Only active when {@code permissionHandler = "knot_test:permissions"} is set in {@code neoforge-synced.toml}.
 */
@EventBusSubscriber(modid = Test.MOD_ID)
public class NeoForgeTestPermissionHandler implements IPermissionHandler {

    private static final ResourceLocation ID = Test.API.getId("permissions");

    private final Set<PermissionNode<?>> nodes;

    private NeoForgeTestPermissionHandler(Collection<PermissionNode<?>> nodes) {
        this.nodes = Set.copyOf(nodes);
    }

    @SubscribeEvent
    public static void onGatherHandlers(PermissionGatherEvent.Handler event) {
        event.addPermissionHandler(ID, NeoForgeTestPermissionHandler::new);
    }

    @Override
    public ResourceLocation getIdentifier() {
        return ID;
    }

    @Override
    public Set<PermissionNode<?>> getRegisteredNodes() {
        return nodes;
    }

    @Override
    public <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        return decide(player.getUUID(), node)
                .orElseGet(() -> node.getDefaultResolver().resolve(player, player.getUUID(), context));
    }

    @Override
    public <T> T getOfflinePermission(UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        return decide(player, node)
                .orElseGet(() -> node.getDefaultResolver().resolve(null, player, context));
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<T> decide(UUID player, PermissionNode<T> node) {
        if (node.getType() != PermissionTypes.BOOLEAN) {
            return Optional.empty();
        }
        return (Optional<T>) TestPermissionManager.get(player, node.getNodeName());
    }
}
