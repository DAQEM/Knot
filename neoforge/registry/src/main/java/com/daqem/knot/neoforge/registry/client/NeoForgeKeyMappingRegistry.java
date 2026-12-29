package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import com.daqem.knot.registry.mixin.KeyCategoryAccessor;
import net.minecraft.resources.Identifier;
import java.util.LinkedHashMap;
import java.util.Map;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeKeyMappingRegistry implements KeyMappingRegistry {

    private static final Map<String, KeyMapping> MAPPINGS = new LinkedHashMap<>();
    private static final Map<Identifier, KeyMapping.Category> CATEGORIES = new LinkedHashMap<>();

    @Override
    public KeyMapping.Category registerCategory(Identifier id) {
        synchronized (CATEGORIES) {
            return KeyCategoryAccessor.knot$categories().stream().filter(c -> c.id().equals(id)).findFirst()
                    .orElseGet(() -> CATEGORIES.computeIfAbsent(id, KeyMapping.Category::new));
        }
    }

    @Override
    public void register(KeyMapping mapping) {
        synchronized (MAPPINGS) {
            MAPPINGS.putIfAbsent(mapping.getName(), mapping);
        }
    }

    @SubscribeEvent
    public static void onRegister(RegisterKeyMappingsEvent event) {
        CATEGORIES.values().stream().filter(c -> !KeyCategoryAccessor.knot$categories().contains(c))
                .forEach(event::registerCategory);
        MAPPINGS.values().forEach(event::register);
    }
}