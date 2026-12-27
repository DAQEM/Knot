package com.daqem.knot.fabric.registry.client;

import com.daqem.knot.registry.client.ItemPropertiesRegistry;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class FabricItemPropertiesRegistry implements ItemPropertiesRegistry {

    @Override
    public void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ItemProperties.register(item, id, property);
    }

    @Override
    public void register(Supplier<? extends Item> item, ResourceLocation id, ClampedItemPropertyFunction property) {
        ItemProperties.register(item.get(), id, property);
    }
}
