package com.daqem.knot.fabric.registry.client;

import com.daqem.knot.registry.client.RenderTypeRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.function.Supplier;

public class FabricRenderTypeRegistry implements RenderTypeRegistry {

    @Override
    public void register(RenderType type, Block... blocks) {
        BlockRenderLayerMap.INSTANCE.putBlocks(type, blocks);
    }

    @Override
    @SafeVarargs
    public final void register(RenderType type, Supplier<? extends Block>... blocks) {
        Block[] resolved = Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(type, resolved);
    }
}
