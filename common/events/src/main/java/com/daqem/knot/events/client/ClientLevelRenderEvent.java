package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface ClientLevelRenderEvent {

    Event<RenderHitOutline> RENDER_HIT_OUTLINE = EventFactory.createLoop(RenderHitOutline.class);

    interface RenderHitOutline {
        void onRenderHitOutline(PoseStack poseStack, VertexConsumer consumer, Entity entity, double camX, double camY, double camZ, BlockPos hitPos, BlockState hitState, ShapeOutlineRenderer shapeRenderer);
    }

    @FunctionalInterface
    interface ShapeOutlineRenderer {
        void renderShape(PoseStack poseStack, VertexConsumer consumer, VoxelShape shape, double x, double y, double z, float red, float green, float blue, float alpha);
    }
}
