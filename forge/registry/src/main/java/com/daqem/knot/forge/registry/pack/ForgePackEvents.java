package com.daqem.knot.forge.registry.pack;

import com.daqem.knot.api.Constants;
import com.daqem.knot.registry.pack.GlobalPackPaths;
import com.daqem.knot.registry.pack.GlobalPackRepository;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.AddPackFindersEvent;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgePackEvents {

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addRepositorySource(new GlobalPackRepository(
                    GlobalPackPaths.DATA_PACKS,
                    PackType.SERVER_DATA,
                    GlobalPackPaths.KNOT_PACK_SOURCE
            ));
        } else if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addRepositorySource(new GlobalPackRepository(
                    GlobalPackPaths.RESOURCE_PACKS,
                    PackType.CLIENT_RESOURCES,
                    GlobalPackPaths.KNOT_PACK_SOURCE
            ));
        }
    }
}