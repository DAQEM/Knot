package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.ServerExplosionEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerExplosion.class)
public abstract class ServerExplosionBlocksMixin {

    @Shadow @Final private ServerLevel level;

    @Inject(method = "interactWithBlocks", at = @At("HEAD"))
    private void knot$onInteractWithBlocks(List<BlockPos> targetBlocks, CallbackInfo ci) {
        ServerExplosionEvent.DETONATE_BLOCKS.invoker().onDetonateBlocks(this.level, (ServerExplosion) (Object) this, targetBlocks);
    }
}
