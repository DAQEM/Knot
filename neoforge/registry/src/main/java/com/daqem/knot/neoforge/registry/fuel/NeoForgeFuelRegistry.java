package com.daqem.knot.neoforge.registry.fuel;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.fuel.FuelRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.IdentityHashMap;
import java.util.Map;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class NeoForgeFuelRegistry implements FuelRegistry {

    private static final Map<ItemLike, Integer> FUELS = new IdentityHashMap<>();

    @Override
    public void register(int burnTimeTicks, ItemLike... items) {
        for (ItemLike item : items) {
            FUELS.put(item, burnTimeTicks);
        }
    }

    @SubscribeEvent
    public static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        for (Map.Entry<ItemLike, Integer> entry : FUELS.entrySet()) {
            CookingFuel fuel = new CookingFuel(
                    new ResolvableInt.Constant(entry.getValue()),
                    new ResolvableFloat.Constant(1.0F)
            );
            event.modify(entry.getKey(), (components, context, item) -> components.set(DataComponents.COOKING_FUEL, fuel));
        }
    }
}
