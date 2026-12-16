package com.daqem.knot.forge.registry.creativetab;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.creativetab.TabPopulator;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.List;
import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeCreativeTabEvents {

    @SubscribeEvent
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        List<Consumer<TabPopulator>> modifiers = ForgeCreativeTabsRegistry.MODIFIERS.get(event.getTabKey());

        if (modifiers != null && !modifiers.isEmpty()) {
            ForgeTabPopulator wrapper = new ForgeTabPopulator(event);
            for (Consumer<TabPopulator> populator : modifiers) {
                populator.accept(wrapper);
            }
        }
    }
}