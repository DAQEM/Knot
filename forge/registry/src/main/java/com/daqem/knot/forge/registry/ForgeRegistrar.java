package com.daqem.knot.forge.registry;

import com.daqem.knot.api.Constants;
import com.daqem.knot.forge.registry.recipe.ForgeKnotNbtIngredient;
import com.daqem.knot.registry.Registrar;
import com.daqem.knot.registry.Registry;
import com.daqem.knot.registry.recipe.NbtIngredient;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeRegistrar implements Registrar {

    private static final List<ForgeRegistry<?>> REGISTRIES = new ArrayList<>();

    @Override
    public <T> Registry<T> createRegistry(net.minecraft.core.Registry<T> registry, String modId) {
        ForgeRegistry<T> forgeRegistry = new ForgeRegistry<>(registry, modId);
        REGISTRIES.add(forgeRegistry);
        return forgeRegistry;
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        for (ForgeRegistry<?> registry : REGISTRIES) {
            if (event.getRegistryKey().equals(registry.getRegistryKey())) {
                registry.onRegisterEvent(event);
            }
        }

        // Ingredients have no registry of their own in this version
        if (event.getRegistryKey().equals(Registries.RECIPE_SERIALIZER)) {
            CraftingHelper.register(NbtIngredient.ID, ForgeKnotNbtIngredient.Serializer.INSTANCE);
        }
    }
}