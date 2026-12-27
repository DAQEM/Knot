package com.daqem.knot.fabric.registry.client;

import com.daqem.knot.registry.client.ColorHandlerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.function.Supplier;

public class FabricColorHandlerRegistry implements ColorHandlerRegistry {

    @Override
    public void registerBlockColors(BlockColor color, Block... blocks) {
        ColorProviderRegistry.BLOCK.register(color, blocks);
    }

    @Override
    public void registerItemColors(ItemColor color, ItemLike... items) {
        ColorProviderRegistry.ITEM.register(color, items);
    }

    @Override
    @SafeVarargs
    public final void registerItemColors(ItemColor color, Supplier<? extends ItemLike>... items) {
        ItemLike[] resolved = Arrays.stream(items).map(Supplier::get).toArray(ItemLike[]::new);
        ColorProviderRegistry.ITEM.register(color, resolved);
    }
}
