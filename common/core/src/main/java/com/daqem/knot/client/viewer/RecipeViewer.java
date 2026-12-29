package com.daqem.knot.client.viewer;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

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
    /** The supplier is evaluated when the viewer rebuilds its recipe list. */
    public record Category(Identifier id, Component title, Supplier<ItemStack> icon, Supplier<List<Recipe>> recipes) {}
    record GhostScreen<S extends Screen>(Class<S> type, Function<S, Rect2i> bounds,
                                         BiFunction<S, ItemStack, List<Target>> targets) {}

    static final Map<Class<?>, GhostScreen<?>> screens = new ConcurrentHashMap<>();
    static final Map<Identifier, Category> categories = new ConcurrentHashMap<>();
    static volatile Predicate<ItemStack> jei;
    static volatile Predicate<ItemStack> rei;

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
    }

    public static List<Target> targets(Screen screen, ItemStack stack) {
        var entry = screens.get(screen.getClass());
        return entry == null || stack.isEmpty() ? List.of() : targets(entry, screen, stack);
    }

    private static <S extends Screen> List<Target> targets(GhostScreen<S> entry, Screen screen, ItemStack stack) {
        return List.copyOf(entry.targets.apply(entry.type.cast(screen), stack.copy()));
    }
}
