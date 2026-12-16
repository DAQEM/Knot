package com.daqem.knot.test.forge;

import com.daqem.knot.test.Test;
import com.daqem.knot.test.forge.client.TestModClientForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Test.MOD_ID)
public class TestModForge {

    public TestModForge() {
        Test.init();
        if (FMLEnvironment.dist.isClient()) {
            TestModClientForge.init();
        }
    }
}
