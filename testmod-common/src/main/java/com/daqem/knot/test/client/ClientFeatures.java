package com.daqem.knot.test.client;

import com.daqem.knot.Knot;
import com.daqem.knot.client.Toasts;
import com.daqem.knot.client.viewer.RecipeViewer;
import com.daqem.knot.events.client.HudLayers;
import com.daqem.knot.registry.mixin.KeyCategoryAccessor;
import com.daqem.knot.test.Test;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class ClientFeatures {
    private static KeyMapping.Category category;
    private static int stage;
    private static boolean ordered;

    private static final class Editor extends Screen {
        ItemStack ghost = ItemStack.EMPTY;

        Editor() {
            super(Component.translatable("key.category.knot_test.example"));
        }
    }

    public static void init() {
        RecipeViewer.registerGhostTargets(Editor.class, screen -> new Rect2i(80, 20, screen.width - 160, 140),
                (screen, stack) -> List.of(new RecipeViewer.Target(new Rect2i(90, 30, 16, 16), item -> screen.ghost = item)));
        RecipeViewer.registerCategory(new RecipeViewer.Category(Test.API.getId("example"),
                Component.translatable("key.category.knot_test.example"), () -> new ItemStack(Items.BOOK),
                () -> List.of(new RecipeViewer.Recipe(Test.API.getId("example_recipe"),
                        Component.translatable("key.knot_test.one"), ItemStack.EMPTY, new ItemStack(Items.BEDROCK)))));
        var id = Test.API.getId("example");
        category = Knot.KEY_MAPPING_REGISTRY.registerCategory(id);
        Knot.KEY_MAPPING_REGISTRY.register(new KeyMapping("key.knot_test.one", InputConstants.UNKNOWN.getValue(), category));
        Knot.KEY_MAPPING_REGISTRY.register(new KeyMapping("key.knot_test.two", InputConstants.UNKNOWN.getValue(), Knot.KEY_MAPPING_REGISTRY.registerCategory(id)));
        HudLayers.register(Test.API.getId("last"), HudLayers.Anchor.AFTER_VANILLA, 20, (g, d) -> ordered = stage == 2);
        HudLayers.register(Test.API.getId("first"), HudLayers.Anchor.BEFORE_VANILLA, 0, (g, d) -> stage = 1);
        HudLayers.register(Test.API.getId("middle"), HudLayers.Anchor.AFTER_VANILLA, 10, (g, d) -> stage = stage == 1 ? 2 : 0);
    }

    public static String probe() {
        var toast = Toasts.show(Component.translatable("key.category.knot_test.example"), Component.translatable("key.knot_test.one"));
        toast.showOrUpdate(category.label(), Component.translatable("key.knot_test.two"));
        long categories = KeyCategoryAccessor.knot$categories().stream().filter(category::equals).count();
        var screen = new Editor();
        var stack = new ItemStack(Items.BEDROCK);
        RecipeViewer.targets(screen, stack).getFirst().accept(stack);
        boolean copied = screen.ghost != stack && ItemStack.matches(screen.ghost, stack);
        // Bedrock has no vanilla recipe. A successful lookup requires our custom category.
        var expected = System.getProperty("knot.test.viewer", "jei");
        if (expected.equals("rei")) expected = "roughlyenoughitems";
        boolean available = RecipeViewer.active().orElse("none").equals(expected);
        boolean opened = RecipeViewer.openRecipes(stack);
        if (opened) Minecraft.getInstance().gui.setScreen(null);
        return "viewer=" + expected + " integration=" + (available && copied && opened == !expected.equals("none"))
                + " ordered=" + ordered + " categories=" + categories + " toast=" + toast.isQueuedOrVisible();
    }
}
