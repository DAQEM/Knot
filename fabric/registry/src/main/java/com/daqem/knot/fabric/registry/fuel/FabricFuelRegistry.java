package com.daqem.knot.fabric.registry.fuel;

import com.daqem.knot.registry.fuel.FuelRegistry;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

public class FabricFuelRegistry implements FuelRegistry {

    @Override
    public void register(int burnTimeTicks, ItemLike... items) {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            CookingFuel fuel = new CookingFuel(
                    new ResolvableInt.Constant(burnTimeTicks),
                    new ResolvableFloat.Constant(1.0F)
            );
            for (ItemLike item : items) {
                context.modify(item.asItem(), builder -> builder.set(DataComponents.COOKING_FUEL, fuel));
            }
        });
    }
}
