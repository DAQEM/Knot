package com.daqem.knot.forge.registry.resource;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.resource.ReloadRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class ForgeReloadRegistry implements ReloadRegistry {

    private static final Map<ResourceLocation, ReloadListener> DATA_LISTENERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, ReloadListener> ASSET_LISTENERS = new LinkedHashMap<>();

    @Override
    public void registerData(@NotNull ResourceLocation id, @NotNull PreparableReloadListener listener, @NotNull ResourceLocation... dependencies) {
        DATA_LISTENERS.put(id, new ReloadListener(listener, dependencies));
    }

    @Override
    public void registerAssets(@NotNull ResourceLocation id, @NotNull PreparableReloadListener listener, @NotNull ResourceLocation... dependencies) {
        ASSET_LISTENERS.put(id, new ReloadListener(listener, dependencies));
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        sortByDependencies(DATA_LISTENERS).forEach(event::addListener);
    }

    /**
     * Forge has no reload dependencies on 1.20.1 and runs the listeners in the order in which they are added, after
     * the vanilla ones. Sorting them therefore covers dependencies on both vanilla and Knot listeners.
     */
    private static List<PreparableReloadListener> sortByDependencies(Map<ResourceLocation, ReloadListener> listeners) {
        List<PreparableReloadListener> sorted = new ArrayList<>(listeners.size());
        Set<ResourceLocation> visited = new HashSet<>();
        listeners.keySet().forEach(id -> addWithDependencies(id, listeners, visited, sorted));
        return sorted;
    }

    private static void addWithDependencies(ResourceLocation id, Map<ResourceLocation, ReloadListener> listeners, Set<ResourceLocation> visited, List<PreparableReloadListener> sorted) {
        ReloadListener reloadListener = listeners.get(id);
        if (reloadListener == null || !visited.add(id)) {
            return;
        }
        for (ResourceLocation dependency : reloadListener.dependencies()) {
            addWithDependencies(dependency, listeners, visited, sorted);
        }
        sorted.add(reloadListener.listener());
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
            sortByDependencies(ASSET_LISTENERS).forEach(event::registerReloadListener);
        }
    }

    private record ReloadListener(PreparableReloadListener listener, ResourceLocation[] dependencies) {
    }
}
