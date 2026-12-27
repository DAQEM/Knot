package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.LevelRenderState;

public interface ClientLevelRenderEvent {

    Event<RenderBlockOutline> RENDER_BLOCK_OUTLINE = EventFactory.createLoop(RenderBlockOutline.class);

    interface RenderBlockOutline {
        void onRenderBlockOutline(MultiBufferSource.BufferSource bufferSource, PoseStack poseStack, boolean onlyTranslucentBlocks, LevelRenderState levelRenderState);
    }
}
