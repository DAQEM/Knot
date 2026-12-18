package com.daqem.knot.test.fabric;

import com.daqem.knot.test.Test;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class TestModFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Test.init();
        if (FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0")) {
            FabricTestPermissions.register();
        }
    }
}
