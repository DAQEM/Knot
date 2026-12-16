package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface ClientTooltipEvent {
    /**
     * Fired when the game is building the list of text lines for a tooltip.
     * Use this to add, remove, or modify the lines of text on an item.
     */
    Event<GatherComponents> GATHER_COMPONENTS = EventFactory.createLoop(GatherComponents.class);

    /**
     * Fired just before the tooltip box is rendered. Allows for total cancellation.
     */
    Event<BeforeRender> BEFORE_RENDER = EventFactory.createEventResult(BeforeRender.class);

    /**
     * Fired to allow shifting the tooltip's final screen coordinates.
     */
    Event<AdjustPosition> ADJUST_POSITION = EventFactory.createLoop(AdjustPosition.class);

    interface GatherComponents {
        /**
         * @param player The player that looks at the item, or {@code null} when the game indexes items for the search.
         */
        void onGatherTooltipComponents(ItemStack stack, @Nullable Player player, TooltipFlag flag, List<Component> lines);
    }

    interface BeforeRender {
        EventResult onBeforeRenderTooltip(GuiGraphics graphics, List<ClientTooltipComponent> components, int x, int y);
    }

    interface AdjustPosition {
        void onAdjustTooltipPosition(GuiGraphics graphics, int mouseX, int mouseY, MutableInt targetX, MutableInt targetY);
    }
}