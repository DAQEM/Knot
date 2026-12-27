package com.daqem.knot.events.mixin.client;

import com.daqem.knot.events.client.ClientLevelRenderEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Shadow
    private static void renderShape(PoseStack poseStack, VertexConsumer consumer, VoxelShape shape, double x, double y, double z, float red, float green, float blue, float alpha) {
        throw new AssertionError();
    }

    @Inject(method = "renderHitOutline", at = @At("TAIL"))
    private void knot$onRenderHitOutline(PoseStack poseStack, VertexConsumer consumer, Entity entity, double camX, double camY, double camZ, BlockPos hitPos, BlockState hitState, CallbackInfo ci) {
        ClientLevelRenderEvent.RENDER_HIT_OUTLINE.invoker().onRenderHitOutline(
                poseStack, consumer, entity, camX, camY, camZ, hitPos, hitState, LevelRendererMixin::renderShape
        );
    }
}
