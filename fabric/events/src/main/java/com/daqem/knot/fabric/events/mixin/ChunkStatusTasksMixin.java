package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.server.ServerChunkEvent;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStatusTasks.class)
public abstract class ChunkStatusTasksMixin {

    /**
     * Fabric API's {@code CHUNK_LOAD} does not tell whether the chunk is new on 1.21.1, so this targets the same main
     * thread task (the lambda in {@code ChunkStatusTasks#full}). Chunks read from disk arrive wrapped in an
     * {@link ImposterProtoChunk}; newly generated ones do not.
     */
    @Inject(method = "method_60553", at = @At("TAIL"))
    private static void knot$onChunkLoad(ChunkAccess chunk, WorldGenContext context, GenerationChunkHolder holder, CallbackInfoReturnable<ChunkAccess> cir) {
        ServerChunkEvent.LOAD.invoker().onChunkLoad(context.level(), cir.getReturnValue(), !(chunk instanceof ImposterProtoChunk));
    }
}
