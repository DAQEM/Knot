package com.daqem.knot.forge.registry.client;

import com.daqem.knot.registry.client.ConfigScreenRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.client.ConfigScreenHandler;

import java.util.function.Function;

public class ForgeConfigScreenRegistry implements ConfigScreenRegistry {

    @Override
    public void register(String modId, Function<Screen, Screen> screenFactory) {
        ModList.get().getModContainerById(modId).ifPresent(container ->
                container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                        new ConfigScreenHandler.ConfigScreenFactory(screenFactory)));
    }
}