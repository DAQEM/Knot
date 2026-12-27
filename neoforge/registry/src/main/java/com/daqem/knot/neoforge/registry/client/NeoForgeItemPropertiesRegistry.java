package com.daqem.knot.neoforge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ItemPropertiesRegistry;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class NeoForgeItemPropertiesRegistry implements ItemPropertiesRegistry {

    private static final List<Entry> ENTRIES = new ArrayList<>();

    @Override
    public void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ENTRIES.add(new Entry(() -> item, id, property));
    }

    @Override
    public void register(Supplier<? extends Item> item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ENTRIES.add(new Entry(item, id, property));
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ClientSetup {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                for (Entry entry : ENTRIES) {
                    ItemProperties.register(entry.item().get(), entry.id(), entry.property());
                }
            });
        }
    }

    private record Entry(Supplier<? extends Item> item, ResourceLocation id, ClampedItemPropertyFunction property) {
    }
}
