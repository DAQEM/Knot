package com.daqem.knot.forge.events.client;

import com.daqem.knot.api.Constants;
import com.daqem.knot.events.client.ClientCommandEvent;
import com.daqem.knot.events.client.ClientHudEvent;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ForgeClientEventHooks {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        ClientCommandEvent.REGISTER.invoker().onRegister(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onRenderHud(RenderGuiEvent.Post event) {
        ClientHudEvent.RENDER.invoker().onRenderHud(event.getGuiGraphics(), event.getPartialTick());
    }

    @SubscribeEvent
    public static void onGatherDebugText(CustomizeGuiOverlayEvent.DebugText event) {
        // Forge also fires this event while the debug screen is closed.
        if (Minecraft.getInstance().options.renderDebug) {
            ClientHudEvent.DEBUG_TEXT_LEFT.invoker().onGatherDebugText(event.getLeft());
            ClientHudEvent.DEBUG_TEXT_RIGHT.invoker().onGatherDebugText(event.getRight());
        }
    }
}
