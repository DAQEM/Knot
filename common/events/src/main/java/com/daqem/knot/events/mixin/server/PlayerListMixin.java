package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.ServerReloadEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {

    @Shadow @Final private List<ServerPlayer> players;

    @Inject(method = "reloadResources", at = @At("TAIL"))
    private void knot$onReloadResources(CallbackInfo ci) {
        ServerReloadEvent.SYNC_PLAYERS.invoker().onSyncPlayers((PlayerList) (Object) this, this.players);
    }
}
