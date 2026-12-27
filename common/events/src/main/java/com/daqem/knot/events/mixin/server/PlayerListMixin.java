package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.ServerReloadEvent;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {

    @Inject(method = "reloadResources", at = @At("TAIL"))
    private void knot$onReloadResources(CallbackInfo ci) {
        ServerReloadEvent.RELOAD_RESOURCES.invoker().onReloadResources((PlayerList) (Object) this);
    }
}
