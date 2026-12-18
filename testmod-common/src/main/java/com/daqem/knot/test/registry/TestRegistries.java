package com.daqem.knot.test.registry;

import com.daqem.knot.api.util.ToolHooks;
import com.daqem.knot.test.resource.TestDataReloadListener;
import net.minecraft.world.level.block.Blocks;

public interface TestRegistries {

    static void init() {
        TestBlocks.register();
        TestMobEffects.register();
        TestSoundEvents.register();
        TestItems.register();
        TestEntityTypes.register();
        TestCreativeTabs.register();
        TestMenus.register();
        TestDataReloadListener.register();

        ToolHooks.addStrippable(Blocks.DIAMOND_BLOCK, Blocks.GOLD_BLOCK);
        ToolHooks.addFlattenable(Blocks.EMERALD_BLOCK, Blocks.IRON_BLOCK.defaultBlockState());
        ToolHooks.removeStrippable(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG);
        ToolHooks.removeFlattenable(Blocks.PODZOL, Blocks.DIRT_PATH.defaultBlockState());
    }
}
