package com.daqem.knot.test.neoforge.datagen;

import com.daqem.knot.test.Test;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = Test.MOD_ID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        LoggerFactory.getLogger(DataGenerators.class).info("Generating data for TestModNeoForge");
        event.recipe(TestRecipeProvider::new);
    }
}
