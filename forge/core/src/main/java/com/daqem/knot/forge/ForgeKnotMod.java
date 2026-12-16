package com.daqem.knot.forge;

import com.daqem.knot.KnotMod;
import com.daqem.knot.api.Constants;
import com.daqem.knot.forge.client.ForgeKnotModClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class ForgeKnotMod {

    public ForgeKnotMod() {
        KnotMod.init();

        // A mod has a single entry point in this version
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeKnotModClient.init();
        }
    }
}
