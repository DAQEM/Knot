package com.daqem.knot.registry.client;

import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public interface ItemPropertiesRegistry {

    void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property);

    void register(Supplier<? extends Item> item, ResourceLocation id, ClampedItemPropertyFunction property);
}
