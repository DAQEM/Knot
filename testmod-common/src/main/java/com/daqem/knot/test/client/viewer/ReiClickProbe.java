package com.daqem.knot.test.client.viewer;

import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.display.DynamicDisplayGenerator;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;

/** Clicks the label of a category's first entry in the widgets REI builds for it. */
public final class ReiClickProbe {
    private ReiClickProbe() {}

    @SuppressWarnings("unchecked")
    public static boolean click(Identifier categoryId) {
        CategoryIdentifier<Display> id = CategoryIdentifier.of(categoryId);
        var category = CategoryRegistry.getInstance().get(id).getCategory();
        var generator = (DynamicDisplayGenerator<Display>) DisplayRegistry.getInstance().getCategoryDisplayGenerators(id).getFirst();
        var display = generator.generate(ViewSearchBuilder.builder().addCategory(id)).orElseThrow().getFirst();
        var widgets = category.setupDisplay(display, new Rectangle(0, 0, 158, 28));
        var event = new MouseButtonEvent(40, 10, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        return widgets.stream().anyMatch(widget -> widget.mouseClicked(event, false));
    }
}
