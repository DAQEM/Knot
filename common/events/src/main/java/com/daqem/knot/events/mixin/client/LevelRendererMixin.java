package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientLevelRenderEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "submitBlockOutline", at = @At("TAIL"))
    private void knot$onSubmitBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState, CallbackInfo ci) {
        ClientLevelRenderEvent.SUBMIT_BLOCK_OUTLINE.invoker().onSubmitBlockOutline(poseStack, submitNodeCollector, levelRenderState);
    }
}
