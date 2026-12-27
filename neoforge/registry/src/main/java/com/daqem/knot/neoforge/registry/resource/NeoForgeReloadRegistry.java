package com.daqem.knot.neoforge.registry.resource;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.resource.ReloadRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class NeoForgeReloadRegistry implements ReloadRegistry {

    private static final Map<Identifier, DataReloadListener> DATA_LISTENERS = new HashMap<>();
    private static final Map<Identifier, ReloadListener> ASSET_LISTENERS = new HashMap<>();

    @Override
    public void registerData(@NotNull Identifier id, @NotNull PreparableReloadListener listener, @NotNull Identifier... dependencies) {
        DATA_LISTENERS.put(id, new DataReloadListener(registries -> listener, dependencies));
    }

    @Override
    public void registerData(@NotNull Identifier id, @NotNull Function<HolderLookup.Provider, PreparableReloadListener> listenerFactory, @NotNull Identifier... dependencies) {
        DATA_LISTENERS.put(id, new DataReloadListener(listenerFactory, dependencies));
    }

    @Override
    public void registerAssets(@NotNull Identifier id, @NotNull PreparableReloadListener listener, @NotNull Identifier... dependencies) {
        ASSET_LISTENERS.put(id, new ReloadListener(listener, dependencies));
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddServerReloadListenersEvent event) {
        HolderLookup.Provider registries = event.getServerResources().fullRegistries().lookup();
        for (Map.Entry<Identifier, DataReloadListener> entry : DATA_LISTENERS.entrySet()) {
            Identifier id = entry.getKey();
            DataReloadListener reloadListener = entry.getValue();
            event.addListener(id, reloadListener.factory().apply(registries));
            for (Identifier dependency : reloadListener.dependencies()) {
                event.addDependency(dependency, id);
            }
        }
        DATA_LISTENERS.clear();
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onRegisterClientReloadListeners(AddClientReloadListenersEvent event) {
            for (Map.Entry<Identifier, ReloadListener> entry : ASSET_LISTENERS.entrySet()) {
                Identifier id = entry.getKey();
                ReloadListener reloadListener = entry.getValue();
                event.addListener(id, reloadListener.listener());
                for (Identifier dependency : reloadListener.dependencies()) {
                    event.addDependency(dependency, id);
                }
            }
            ASSET_LISTENERS.clear();
        }
    }

    private record DataReloadListener(Function<HolderLookup.Provider, PreparableReloadListener> factory, Identifier[] dependencies) {
    }

    private record ReloadListener(PreparableReloadListener listener, Identifier[] dependencies) {
    }
}