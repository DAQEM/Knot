package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.server.ServerChunkEvent;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {

    @Shadow
    @Final
    ServerLevel level;

    /**
     * Fabric API's {@code CHUNK_LOAD} does not tell whether the chunk is new on 1.20.1, so this targets the same main
     * thread task (the lambda in {@code ChunkMap#protoChunkToFullChunk}). Chunks read from disk arrive wrapped in an
     * {@link ImposterProtoChunk}; newly generated ones do not.
     */
    @Inject(method = "method_17227", at = @At("TAIL"))
    private void knot$onChunkLoad(ChunkHolder holder, ChunkAccess chunk, CallbackInfoReturnable<ChunkAccess> cir) {
        ServerChunkEvent.LOAD.invoker().onChunkLoad(this.level, cir.getReturnValue(), !(chunk instanceof ImposterProtoChunk));
    }
}
