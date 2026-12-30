package com.daqem.knot.client.viewer;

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
import me.shedaniel.rei.api.client.registry.display.DynamicDisplayGenerator;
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
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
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
        RecipeViewer.listings.values().forEach(listing -> registry.add(new ReiCategory(listing)));
    }

    // A generator instead of static displays, so RecipeViewer.refresh can replace the entries.
    @Override public void registerDisplays(DisplayRegistry registry) {
        for (var listing : RecipeViewer.listings.values()) {
            listing.reload();
            var generator = new Generator(listing);
            registry.registerDisplayGenerator(generator.id, generator);
        }
    }

    private static final class Generator implements DynamicDisplayGenerator<Entry> {
        final RecipeViewer.Listing listing;
        final CategoryIdentifier<Entry> id;
        private List<Recipe> source = List.of();
        private Map<Recipe, Entry> entries = Map.of();

        Generator(RecipeViewer.Listing listing) {
            this.listing = listing;
            this.id = CategoryIdentifier.of(listing.category.id());
        }

        /** The same display instances for a snapshot, so REI merges the results of its lookups. */
        private synchronized Map<Recipe, Entry> entries() {
            var recipes = listing.recipes();
            if (recipes != source) {
                Map<Recipe, Entry> built = new LinkedHashMap<>();
                for (var recipe : recipes) built.put(recipe, new Entry(listing, recipe));
                source = recipes;
                entries = built;
            }
            return entries;
        }

        private Optional<List<Entry>> find(EntryStack<?> stack, Function<ItemStack, List<Recipe>> lookup) {
            if (!(stack.getValue() instanceof ItemStack item)) return Optional.empty();
            var entries = entries();
            var found = lookup.apply(item).stream().map(entries::get).filter(Objects::nonNull).toList();
            return found.isEmpty() ? Optional.empty() : Optional.of(found);
        }

        @Override public Optional<List<Entry>> getRecipeFor(EntryStack<?> entry) { return find(entry, listing::producing); }
        @Override public Optional<List<Entry>> getUsageFor(EntryStack<?> entry) { return find(entry, listing::using); }

        @Override public Optional<List<Entry>> generate(ViewSearchBuilder builder) {
            return builder.getCategories().contains(id) ? Optional.of(List.copyOf(entries().values())) : Optional.empty();
        }
    }

    private static final class Entry extends BasicDisplay {
        final RecipeViewer.Listing listing;
        final Recipe recipe;

        Entry(RecipeViewer.Listing listing, Recipe recipe) {
            super(recipe.input().isEmpty() ? List.of() : List.of(EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, recipe.input()))),
                    List.of(EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, recipe.output()))), Optional.of(recipe.id()));
            this.listing = listing;
            this.recipe = recipe;
        }

        @Override public CategoryIdentifier<Entry> getCategoryIdentifier() { return CategoryIdentifier.of(listing.category.id()); }
        @Override public DisplaySerializer<Entry> getSerializer() { return null; } // client-only display
    }

    private record ReiCategory(RecipeViewer.Listing listing) implements DisplayCategory<Entry> {
        @Override public CategoryIdentifier<Entry> getCategoryIdentifier() { return CategoryIdentifier.of(listing.category.id()); }
        @Override public Component getTitle() { return listing.category.title(); }
        @Override public Renderer getIcon() { return EntryStack.of(VanillaEntryTypes.ITEM, listing.category.icon().get()); }
        @Override public int getDisplayWidth(Entry entry) { return 158; }
        @Override public int getDisplayHeight() { return 28; }

        @Override public List<Widget> setupDisplay(Entry entry, Rectangle bounds) {
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            int x = bounds.x + 6, y = bounds.y + 6;
            if (!entry.recipe.input().isEmpty()) widgets.add(Widgets.createSlot(new Point(x, y))
                    .markInput().entries(entry.getInputEntries().getFirst()));
            widgets.add(Widgets.createSlot(new Point(x + 130, y)).markOutput().entries(entry.getOutputEntries().getFirst()));
            var label = Component.literal(Minecraft.getInstance().font.plainSubstrByWidth(entry.recipe.label().getString(), 104));
            // The label is cut to fit; hovering it shows all of it.
            widgets.add(Widgets.createLabel(new Point(x + 21, y + 4), label).leftAligned().tooltip(entry.recipe.label()));
            if (listing.category.onClick() != null)
                widgets.add(Widgets.wrapVanillaWidget(new LabelClick(listing, entry.recipe, new Rectangle(x + 20, y, 106, 16))));
            return widgets;
        }
    }

    /**
     * Left clicks on the label. REI 26.4.827's clickable label only reacts to the right button, so this listener
     * takes the label's place for clicks.
     */
    static final class LabelClick implements GuiEventListener {
        private final RecipeViewer.Listing listing;
        private final Recipe recipe;
        final Rectangle area;
        private boolean focused;

        LabelClick(RecipeViewer.Listing listing, Recipe recipe, Rectangle area) {
            this.listing = listing;
            this.recipe = recipe;
            this.area = area;
        }

        @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (!event.isLeftMouse() || !isMouseOver(event.x(), event.y()) || !listing.click(recipe)) return false;
            Widgets.produceClickSound();
            return true;
        }

        @Override public boolean isMouseOver(double mouseX, double mouseY) { return area.contains(mouseX, mouseY); }
        @Override public void setFocused(boolean focused) { this.focused = focused; }
        @Override public boolean isFocused() { return focused; }
    }
}
