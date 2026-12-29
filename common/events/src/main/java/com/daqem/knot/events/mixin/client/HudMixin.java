package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientHudEvent;
import com.daqem.knot.events.client.HudLayers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("HEAD"))
    private void knot$beforeHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        HudLayers.render(HudLayers.Anchor.BEFORE_VANILLA, graphics);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("RETURN"))
    private void knot$onRenderHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientHudEvent.RENDER.invoker().onRenderHud(graphics, graphics.deltaTracker());
        HudLayers.render(HudLayers.Anchor.AFTER_VANILLA, graphics);
    }
}