package com.daqem.knot.test.client.viewer;

import com.daqem.knot.client.viewer.RecipeViewer;
import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;

/** Clicks the label of a category's first entry in a real JEI recipe layout, as the recipes screen would. */
public final class JeiClickProbe {
    private JeiClickProbe() {}

    public static boolean click(Identifier categoryId) throws ReflectiveOperationException {
        var field = Class.forName("com.daqem.knot.client.viewer.KnotJeiPlugin").getDeclaredField("runtime");
        field.setAccessible(true);
        var runtime = (IJeiRuntime) field.get(null);
        if (runtime == null) return false;
        var manager = runtime.getRecipeManager();
        var type = manager.getRecipeType(categoryId, RecipeViewer.Recipe.class).orElseThrow();
        var recipe = RecipeViewer.recipes(categoryId).getFirst();
        var layout = manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe,
                runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup()).orElseThrow();
        layout.setPosition(0, 0);
        // JEI builds a layout's extras (and their input handlers) lazily, on the first tick or draw of the recipes screen.
        layout.tick();
        var rect = layout.getRect();
        double x = rect.getX() + 40, y = rect.getY() + 10;
        var handler = layout.getInputHandler();
        boolean press = handler.handleInput(x, y, new Click(x, y, true));
        boolean release = handler.handleInput(x, y, new Click(x, y, false));
        com.daqem.knot.api.Logger.info("JEI click probe: rect=" + rect + " press=" + press + " release=" + release);
        return press && release;
    }

    private record Click(double x, double y, boolean isSimulate) implements IJeiUserInput {
        @Override public InputConstants.Key getKey() { return InputConstants.Type.MOUSE.getOrCreate(InputConstants.MOUSE_BUTTON_LEFT); }
        @Override public int getModifiers() { return 0; }
        @Override public InputWithModifiers getInputWithModifiers() {
            return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        }
        @Override public boolean is(KeyMapping keyMapping) { return false; }
        @Override public boolean is(IJeiKeyMapping keyMapping) { return false; }
    }
}
