package com.daqem.knot.neoforge.registry;

import com.daqem.knot.api.Constants;
import com.daqem.knot.neoforge.registry.recipe.NeoForgeKnotComponentsIngredient;
import com.daqem.knot.registry.Registrar;
import com.daqem.knot.registry.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class NeoForgeRegistrar implements Registrar {

    private static final List<NeoForgeRegistry<?>> REGISTRIES = new ArrayList<>();

    @Override
    public <T> Registry<T> createRegistry(net.minecraft.core.Registry<T> registry, String modId) {
        NeoForgeRegistry<T> neoRegistry = new NeoForgeRegistry<>(registry, modId);
        REGISTRIES.add(neoRegistry);
        return neoRegistry;
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        for (NeoForgeRegistry<?> registry : REGISTRIES) {
            if (event.getRegistryKey().equals(registry.getRegistryKey())) {
                registry.onRegisterEvent(event);
            }
        }

        if (event.getRegistryKey().equals(NeoForgeRegistries.Keys.INGREDIENT_TYPES)) {
            event.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES, helper ->
                    helper.register(ResourceLocation.fromNamespaceAndPath("knot", "components"), NeoForgeKnotComponentsIngredient.TYPE));
        }
    }
}