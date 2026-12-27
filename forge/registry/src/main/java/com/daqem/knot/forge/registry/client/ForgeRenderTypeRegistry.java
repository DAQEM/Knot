package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.RenderTypeRegistry;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeRenderTypeRegistry implements RenderTypeRegistry {

    private static final List<Entry> ENTRIES = new ArrayList<>();

    @Override
    public void register(RenderType type, Block... blocks) {
        ENTRIES.add(new Entry(type, () -> blocks));
    }

    @Override
    @SafeVarargs
    public final void register(RenderType type, Supplier<? extends Block>... blocks) {
        ENTRIES.add(new Entry(type, () -> Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new)));
    }

    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Entry entry : ENTRIES) {
                for (Block block : entry.blocks().get()) {
                    ItemBlockRenderTypes.setRenderLayer(block, entry.type());
                }
            }
        });
    }

    private record Entry(RenderType type, Supplier<Block[]> blocks) {
    }
}
