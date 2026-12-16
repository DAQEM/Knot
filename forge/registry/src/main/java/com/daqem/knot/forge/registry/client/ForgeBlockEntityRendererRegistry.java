package com.daqem.knot.forge.registry.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.client.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeBlockEntityRendererRegistry implements BlockEntityRendererRegistry {

    private static final Map<Supplier<? extends BlockEntityType<?>>, BlockEntityRendererProvider<?>> PENDING_BINDINGS = new ConcurrentHashMap<>();

    @Override
    public <T extends BlockEntity> void bind(Supplier<? extends BlockEntityType<? extends T>> type, BlockEntityRendererProvider<T> provider) {
        PENDING_BINDINGS.put(type, provider);
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        PENDING_BINDINGS.forEach((typeSupplier, provider) ->
                event.registerBlockEntityRenderer((BlockEntityType) typeSupplier.get(), (BlockEntityRendererProvider) provider));
        PENDING_BINDINGS.clear();
    }
}