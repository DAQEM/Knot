package com.daqem.knot.client.viewer;

import com.daqem.knot.api.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Client-only recipe lookup and registration. Register screens and categories during client initialization. */
public final class RecipeViewer {
    /** Bounds use absolute GUI coordinates. The receiver gets a detached stack, never a real inventory transfer. */
    public record Target(Rect2i bounds, Consumer<ItemStack> receive) {
        public void accept(ItemStack stack) {
            if (!stack.isEmpty()) receive.accept(stack.copy());
        }
    }

    /** A labeled output with optional input (ItemStack.EMPTY for an output-only entry). */
    public record Recipe(Identifier id, Component label, ItemStack input, ItemStack output) {}

    /**
     * A client-side category. The recipe supplier is read when a viewer loads its plugins and again on every
     * {@link #refresh(Identifier)}; lookups in between use that snapshot.
     * <p>
     * {@code onClick}, when set, runs on the client thread after the player left-clicks the label of an entry. The
     * viewer's screen is still open at that point, so the handler may replace it with its own screen.
     */
    public record Category(Identifier id, Component title, Supplier<ItemStack> icon, Supplier<List<Recipe>> recipes,
                           @Nullable Consumer<Recipe> onClick) {
        public Category(Identifier id, Component title, Supplier<ItemStack> icon, Supplier<List<Recipe>> recipes) {
            this(id, title, icon, recipes, null);
        }

        /** This category with a handler for clicks on an entry's label. */
        public Category withClick(Consumer<Recipe> onClick) {
            return new Category(id, title, icon, recipes, onClick);
        }
    }

    record GhostScreen<S extends Screen>(Class<S> type, Function<S, Rect2i> bounds,
                                         BiFunction<S, ItemStack, List<Target>> targets) {}

    /** The recipes a category lists right now. Viewer adapters answer every lookup from this snapshot. */
    static final class Listing {
        final Category category;
        private volatile List<Recipe> recipes = List.of();

        Listing(Category category) {
            this.category = category;
        }

        List<Recipe> recipes() {
            return recipes;
        }

        /** Reads the supplier again. A failing supplier keeps the previous snapshot. */
        void reload() {
            try {
                recipes = List.copyOf(category.recipes().get());
            } catch (RuntimeException e) {
                Logger.error("Recipe category {} could not list its recipes", category.id(), e);
            }
        }

        /** Entries whose output is the stack's item. */
        List<Recipe> producing(ItemStack stack) {
            if (stack.isEmpty()) return List.of();
            return recipes.stream().filter(recipe -> ItemStack.isSameItem(recipe.output(), stack)).toList();
        }

        /** Entries whose input is the stack's item. */
        List<Recipe> using(ItemStack stack) {
            if (stack.isEmpty()) return List.of();
            return recipes.stream().filter(recipe -> !recipe.input().isEmpty() && ItemStack.isSameItem(recipe.input(), stack)).toList();
        }

        /** Runs the click handler on the client thread once the viewer finished handling the input. */
        boolean click(Recipe recipe) {
            var handler = category.onClick();
            if (handler == null) return false;
            Minecraft.getInstance().schedule(() -> handler.accept(recipe));
            return true;
        }
    }

    static final Map<Class<?>, GhostScreen<?>> screens = new ConcurrentHashMap<>();
    static final Map<Identifier, Category> categories = new ConcurrentHashMap<>();
    static final Map<Identifier, Listing> listings = new ConcurrentHashMap<>();
    static volatile Predicate<ItemStack> jei;
    static volatile Predicate<ItemStack> rei;
    /** Lets the JEI adapter drop its cached category list after a refresh. */
    static volatile Consumer<Identifier> jeiRefreshed;

    private RecipeViewer() {}

    public static Optional<String> active() {
        if (jei != null) return Optional.of("jei");
        return rei != null ? Optional.of("roughlyenoughitems") : Optional.empty();
    }

    /** Opens recipes producing the stack. Returns false when unavailable. */
    public static boolean openRecipes(ItemStack stack) {
        var viewer = jei != null ? jei : rei;
        return viewer != null && !stack.isEmpty() && viewer.test(stack.copy());
    }

    /** Supply the central panel bounds (leaving room for a viewer) and targets for the current dragged item. */
    public static <S extends Screen> void registerGhostTargets(Class<S> screen, Function<S, Rect2i> bounds,
                                                               BiFunction<S, ItemStack, List<Target>> targets) {
        if (screens.putIfAbsent(screen, new GhostScreen<>(screen, bounds, targets)) != null)
            throw new IllegalArgumentException("Duplicate ghost screen " + screen);
    }

    public static void registerCategory(Category category) {
        if (categories.putIfAbsent(category.id(), category) != null)
            throw new IllegalArgumentException("Duplicate recipe category " + category.id());
        listings.put(category.id(), new Listing(category));
    }

    /**
     * Reads a category's recipes again after the data behind it changed. Lookups made after this call see the new
     * list in JEI and REI; a recipe screen that is already open keeps showing what it had. Call on the client
     * thread. Unknown ids are ignored.
     */
    public static void refresh(Identifier category) {
        var listing = listings.get(category);
        if (listing == null) return;
        listing.reload();
        var hook = jeiRefreshed;
        if (hook != null) hook.accept(category);
    }

    /** The entries the viewers currently list for a category, or an empty list for an unknown id. */
    public static List<Recipe> recipes(Identifier category) {
        var listing = listings.get(category);
        return listing == null ? List.of() : listing.recipes();
    }

    public static List<Target> targets(Screen screen, ItemStack stack) {
        var entry = screens.get(screen.getClass());
        return entry == null || stack.isEmpty() ? List.of() : targets(entry, screen, stack);
    }

    private static <S extends Screen> List<Target> targets(GhostScreen<S> entry, Screen screen, ItemStack stack) {
        return List.copyOf(entry.targets.apply(entry.type.cast(screen), stack.copy()));
    }
}
