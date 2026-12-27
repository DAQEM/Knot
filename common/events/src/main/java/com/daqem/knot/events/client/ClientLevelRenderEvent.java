package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

public interface ClientLevelRenderEvent {

    Event<SubmitBlockOutline> SUBMIT_BLOCK_OUTLINE = EventFactory.createLoop(SubmitBlockOutline.class);

    interface SubmitBlockOutline {
        void onSubmitBlockOutline(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LevelRenderState levelRenderState);
    }
}
