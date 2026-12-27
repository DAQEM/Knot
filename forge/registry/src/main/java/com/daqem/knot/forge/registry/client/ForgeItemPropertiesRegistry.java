package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ItemPropertiesRegistry;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ForgeItemPropertiesRegistry implements ItemPropertiesRegistry {

    private static final List<Entry> ENTRIES = new ArrayList<>();

    @Override
    public void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ENTRIES.add(new Entry(() -> item, id, property));
    }

    @Override
    public void register(Supplier<? extends Item> item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ENTRIES.add(new Entry(item, id, property));
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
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
