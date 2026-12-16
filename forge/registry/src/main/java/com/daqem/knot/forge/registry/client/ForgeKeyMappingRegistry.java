package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeKeyMappingRegistry implements KeyMappingRegistry {

    private static final List<KeyMapping> MAPPINGS = new ArrayList<>();

    @Override
    public void register(KeyMapping mapping) {
        MAPPINGS.add(mapping);
    }

    @SubscribeEvent
    public static void onRegister(RegisterKeyMappingsEvent event) {
        MAPPINGS.forEach(event::register);
    }
}