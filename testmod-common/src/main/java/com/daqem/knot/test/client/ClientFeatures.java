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
    private static boolean barrier;
    private static volatile String clicked = "none";

    /** Bedrock always; barrier once the viewer probe added it, to check a refresh. Neither has a vanilla recipe. */
    private static List<RecipeViewer.Recipe> recipes() {
        var bedrock = new RecipeViewer.Recipe(Test.API.getId("example_recipe"), Component.translatable("key.knot_test.one"),
                ItemStack.EMPTY, new ItemStack(Items.BEDROCK));
        if (!barrier) return List.of(bedrock);
        return List.of(bedrock, new RecipeViewer.Recipe(Test.API.getId("barrier_recipe"), Component.translatable("key.knot_test.two"),
                new ItemStack(Items.BOOK), new ItemStack(Items.BARRIER)));
    }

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
                ClientFeatures::recipes).withClick(recipe -> clicked = recipe.id().toString()));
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

    /**
     * Adds a barrier entry, refreshes the category and looks the barrier up before and after, then clicks the label
     * of the first entry through the active viewer. The click handler runs a moment later; see {@link #clicked()}.
     */
    public static String viewerProbe() {
        var id = Test.API.getId("example");
        var viewer = RecipeViewer.active().orElse("none");
        barrier = false;
        RecipeViewer.refresh(id);
        boolean before = open(new ItemStack(Items.BARRIER));
        barrier = true;
        RecipeViewer.refresh(id);
        int listed = RecipeViewer.recipes(id).size();
        boolean after = open(new ItemStack(Items.BARRIER));
        clicked = "none";
        boolean click;
        try {
            click = switch (viewer) {
                case "jei" -> com.daqem.knot.test.client.viewer.JeiClickProbe.click(id);
                case "roughlyenoughitems" -> com.daqem.knot.test.client.viewer.ReiClickProbe.click(id);
                default -> false;
            };
        } catch (ReflectiveOperationException | RuntimeException e) {
            Test.API.error("Viewer click probe failed", e);
            click = false;
        }
        boolean present = !expectedViewer().equals("none");
        boolean ok = viewer.equals(expectedViewer()) && !before && listed == 2 && after == present && click == present;
        String line = "ok=" + ok + " viewer=" + viewer + " before=" + before + " listed=" + listed + " after=" + after + " click=" + click;
        com.daqem.knot.api.Logger.info("Viewer probe: " + line);
        return line;
    }

    public static String clicked() {
        String expected = expectedViewer().equals("none") ? "none" : Test.API.getId("example_recipe").toString();
        return "ok=" + clicked.equals(expected) + " clicked=" + clicked;
    }

    private static String expectedViewer() {
        var expected = System.getProperty("knot.test.viewer", "jei");
        return expected.equals("rei") ? "roughlyenoughitems" : expected;
    }

    private static boolean open(ItemStack stack) {
        boolean opened = RecipeViewer.openRecipes(stack);
        if (opened) Minecraft.getInstance().gui.setScreen(null);
        return opened;
    }

    public static String translation() {
        return "text=" + net.minecraft.locale.Language.getInstance().getOrDefault(com.daqem.knot.test.event.TranslationProbe.KEY, "missing");
    }
}
