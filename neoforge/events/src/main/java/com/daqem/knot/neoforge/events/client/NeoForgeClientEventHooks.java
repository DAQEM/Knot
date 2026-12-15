package com.daqem.knot.neoforge.events.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.events.client.ClientCommandEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class NeoForgeClientEventHooks {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        ClientCommandEvent.REGISTER.invoker().onRegister(event.getDispatcher());
    }
}