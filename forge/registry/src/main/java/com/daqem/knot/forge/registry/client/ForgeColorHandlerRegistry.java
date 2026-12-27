package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.ColorHandlerRegistry;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeColorHandlerRegistry implements ColorHandlerRegistry {

    private static final List<BlockColorRegistration> BLOCKS = new ArrayList<>();
    private static final List<ItemColorRegistration> ITEMS = new ArrayList<>();

    @Override
    public void registerBlockColors(BlockColor color, Block... blocks) {
        BLOCKS.add(new BlockColorRegistration(color, blocks));
    }

    @Override
    public void registerItemColors(ItemColor color, ItemLike... items) {
        ITEMS.add(new ItemColorRegistration(color, () -> items));
    }

    @Override
    @SafeVarargs
    public final void registerItemColors(ItemColor color, Supplier<? extends ItemLike>... items) {
        ITEMS.add(new ItemColorRegistration(color, () -> Arrays.stream(items).map(Supplier::get).toArray(ItemLike[]::new)));
    }

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        for (BlockColorRegistration reg : BLOCKS) {
            event.register(reg.color, reg.blocks);
        }
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        for (ItemColorRegistration reg : ITEMS) {
            event.register(reg.color, reg.items.get());
        }
    }

    private record BlockColorRegistration(BlockColor color, Block[] blocks) {
    }

    private record ItemColorRegistration(ItemColor color, Supplier<ItemLike[]> items) {
    }
}
