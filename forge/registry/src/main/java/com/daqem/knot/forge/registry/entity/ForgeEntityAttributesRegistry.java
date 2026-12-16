package com.daqem.knot.forge.registry.entity;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.entity.EntityAttributesRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeEntityAttributesRegistry implements EntityAttributesRegistry {

    private static final Map<Supplier<? extends EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new ConcurrentHashMap<>();

    @Override
    public <T extends LivingEntity> void register(Supplier<? extends EntityType<T>> type, Supplier<AttributeSupplier.Builder> attributes) {
        ATTRIBUTES.put(type, attributes);
    }

    @SubscribeEvent
    public static void onAttributeCreation(EntityAttributeCreationEvent event) {
        ATTRIBUTES.forEach((typeSupplier, attributeSupplier) -> {
            event.put(typeSupplier.get(), attributeSupplier.get().build());
        });
        ATTRIBUTES.clear();
    }
}