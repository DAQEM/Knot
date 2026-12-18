package com.daqem.knot.test.neoforge.datagen;

import com.daqem.knot.test.Test;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = Test.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        LoggerFactory.getLogger(DataGenerators.class).info("Generating data for TestModNeoForge");
        event.getGenerator().addProvider(
                event.includeServer(),
                new TestRecipeProvider(event.getGenerator().getPackOutput(), event.getLookupProvider())
        );
    }
}
