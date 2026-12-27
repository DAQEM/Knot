package com.daqem.knot.registry.client;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public interface ColorHandlerRegistry {

    void registerBlockColors(BlockColor color, Block... blocks);

    void registerItemColors(ItemColor color, ItemLike... items);

    void registerItemColors(ItemColor color, Supplier<? extends ItemLike>... items);
}
