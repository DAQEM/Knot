package com.daqem.knot.registry.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public interface RenderTypeRegistry {

    void register(RenderType type, Block... blocks);

    void register(RenderType type, Supplier<? extends Block>... blocks);
}
