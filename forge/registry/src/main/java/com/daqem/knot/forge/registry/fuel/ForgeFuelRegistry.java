package com.daqem.knot.forge.registry.fuel;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.fuel.FuelRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;

import java.util.IdentityHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class ForgeFuelRegistry implements FuelRegistry {

    private static final Map<ItemLike, Integer> FUELS = new IdentityHashMap<>();

    @Override
    public void register(int burnTimeTicks, ItemLike... items) {
        for (ItemLike item : items) {
            FUELS.put(item, burnTimeTicks);
        }
    }

    /**
     * The keys are resolved here, as they may be blocks or suppliers whose item is not registered yet in {@link #register}.
     */
    @SubscribeEvent
    public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        for (Map.Entry<ItemLike, Integer> entry : FUELS.entrySet()) {
            if (event.getItemStack().is(entry.getKey().asItem())) {
                event.setBurnTime(entry.getValue());
                return;
            }
        }
    }
}
