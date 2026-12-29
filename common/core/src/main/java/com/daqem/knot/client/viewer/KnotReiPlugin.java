package com.daqem.knot.client.viewer;

import com.daqem.knot.client.viewer.RecipeViewer.Category;
import com.daqem.knot.client.viewer.RecipeViewer.Recipe;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.drag.DraggableStack;
import me.shedaniel.rei.api.client.gui.drag.DraggableStackVisitor;
import me.shedaniel.rei.api.client.gui.drag.DraggedAcceptorResult;
import me.shedaniel.rei.api.client.gui.drag.DraggingContext;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.api.client.registry.screen.OverlayDecider;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.entry.EntryStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class KnotReiPlugin implements REIClientPlugin {
    @Override public void registerScreens(ScreenRegistry registry) {
        RecipeViewer.rei = stack -> ViewSearchBuilder.builder().addRecipesFor(EntryStack.of(VanillaEntryTypes.ITEM, stack)).open();
        registry.registerDecider(new OverlayDecider() {
            @Override public <R extends Screen> boolean isHandingScreen(Class<R> type) {
                return RecipeViewer.screens.containsKey(type);
            }

            @Override public InteractionResult shouldScreenBeOverlaid(Class<?> type) {
                return RecipeViewer.screens.containsKey(type) ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
        });
        registry.registerDraggableStackVisitor(new DraggableStackVisitor<Screen>() {
            @Override public <R extends Screen> boolean isHandingScreen(R screen) {
                return RecipeViewer.screens.containsKey(screen.getClass());
            }

            @Override public DraggedAcceptorResult acceptDraggedStack(DraggingContext<Screen> ctx, DraggableStack dragged) {
                if (dragged.getStack().getValue() instanceof ItemStack stack) {
                    var point = ctx.getCurrentPosition();
                    for (var target : RecipeViewer.targets(ctx.getScreen(), stack)) {
                        if (target.bounds().contains(point.x, point.y)) {
                            target.accept(stack);
                            return DraggedAcceptorResult.ACCEPTED;
                        }
                    }
                }
                return DraggedAcceptorResult.PASS;
            }

            @Override public Stream<BoundsProvider> getDraggableAcceptingBounds(DraggingContext<Screen> ctx, DraggableStack dragged) {
                if (!(dragged.getStack().getValue() instanceof ItemStack stack)) return Stream.empty();
                return RecipeViewer.targets(ctx.getScreen(), stack).stream().map(t -> BoundsProvider.ofRectangle(bounds(t.bounds())));
            }
        });
    }

    private static Rectangle bounds(Rect2i rect) {
        return new Rectangle(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight());
    }

    @Override public void registerExclusionZones(ExclusionZones zones) {
        RecipeViewer.screens.values().forEach(entry -> exclude(zones, entry));
    }

    private static <S extends Screen> void exclude(ExclusionZones zones, RecipeViewer.GhostScreen<S> entry) {
        zones.<S>register(entry.type(), screen -> List.of(bounds(entry.bounds().apply(screen))));
    }

    @Override public void registerCategories(CategoryRegistry registry) {
        RecipeViewer.categories.values().forEach(category -> registry.add(new ReiCategory(category)));
    }

    @Override public void registerDisplays(DisplayRegistry registry) {
        for (var category : RecipeViewer.categories.values()) {
            for (var recipe : category.recipes().get()) registry.add(new Entry(category, recipe));
        }
    }

    private static final class Entry extends BasicDisplay {
        final Category category;
        final Recipe recipe;

        Entry(Category category, Recipe recipe) {
            super(recipe.input().isEmpty() ? List.of() : List.of(EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, recipe.input()))),
                    List.of(EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, recipe.output()))), Optional.of(recipe.id()));
            this.category = category;
            this.recipe = recipe;
        }

        @Override public CategoryIdentifier<Entry> getCategoryIdentifier() { return CategoryIdentifier.of(category.id()); }
        @Override public DisplaySerializer<Entry> getSerializer() { return null; } // client-only display
    }

    private record ReiCategory(Category category) implements DisplayCategory<Entry> {
        @Override public CategoryIdentifier<Entry> getCategoryIdentifier() { return CategoryIdentifier.of(category.id()); }
        @Override public Component getTitle() { return category.title(); }
        @Override public Renderer getIcon() { return EntryStack.of(VanillaEntryTypes.ITEM, category.icon().get()); }
        @Override public int getDisplayWidth(Entry entry) { return 158; }
        @Override public int getDisplayHeight() { return 28; }

        @Override public List<Widget> setupDisplay(Entry entry, Rectangle bounds) {
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            int x = bounds.x + 6, y = bounds.y + 6;
            if (!entry.recipe.input().isEmpty()) widgets.add(Widgets.createSlot(new Point(x, y))
                    .markInput().entries(entry.getInputEntries().getFirst()));
            widgets.add(Widgets.createSlot(new Point(x + 130, y)).markOutput().entries(entry.getOutputEntries().getFirst()));
            var label = Minecraft.getInstance().font.plainSubstrByWidth(entry.recipe.label().getString(), 104);
            widgets.add(Widgets.createLabel(new Point(x + 21, y + 4), Component.literal(label)).leftAligned());
            return widgets;
        }
    }
}
