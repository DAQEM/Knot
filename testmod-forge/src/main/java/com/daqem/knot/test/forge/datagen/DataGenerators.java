package com.daqem.knot.test.forge.datagen;

import com.daqem.knot.test.Test;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.LoggerFactory;

@Mod.EventBusSubscriber(modid = Test.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        LoggerFactory.getLogger(DataGenerators.class).info("Generating data for TestModForge");
        event.getGenerator().addProvider(
                event.includeServer(),
                new TestRecipeProvider(event.getGenerator().getPackOutput())
        );
    }
}
