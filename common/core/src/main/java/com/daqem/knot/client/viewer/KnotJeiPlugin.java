package com.daqem.knot.client.viewer;

import com.daqem.knot.client.viewer.RecipeViewer.Category;
import com.daqem.knot.client.viewer.RecipeViewer.Recipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public final class KnotJeiPlugin implements IModPlugin {
    private final List<JeiCategory> categories = new ArrayList<>();

    @Override public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("knot", "viewer");
    }

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        RecipeViewer.jei = stack -> {
            var gui = runtime.getGuiRuntime().getRecipesGui();
            gui.show(runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack));
            return gui.isOpen();
        };
    }

    @Override public void onRuntimeUnavailable() {
        RecipeViewer.jei = null;
    }

    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        RecipeViewer.screens.values().forEach(entry -> register(registration, entry));
    }

    private record Panel(Class<? extends Screen> screenClass, int guiLeft, int guiTop, int guiXSize, int guiYSize,
                         int screenWidth, int screenHeight) implements IGuiProperties {}

    private static <S extends Screen> void register(IGuiHandlerRegistration registration, RecipeViewer.GhostScreen<S> entry) {
        registration.addGuiScreenHandler(entry.type(), screen -> {
            var panel = entry.bounds().apply(screen);
            return new Panel(entry.type(), panel.getX(), panel.getY(), panel.getWidth(), panel.getHeight(), screen.width, screen.height);
        });
        registration.addGhostIngredientHandler(entry.type(), new IGhostIngredientHandler<S>() {
            @Override public <I> List<Target<I>> getTargetsTyped(S screen, ITypedIngredient<I> ingredient, boolean start) {
                List<Target<I>> targets = new ArrayList<>();
                ingredient.getItemStack().ifPresent(stack -> {
                    for (var target : RecipeViewer.targets(screen, stack)) {
                        targets.add(new Target<>() {
                            @Override public Rect2i getArea() { return target.bounds(); }
                            @Override public void accept(I ignored) { target.accept(stack); }
                        });
                    }
                });
                return targets;
            }

            @Override public void onComplete() {}
        });
    }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        categories.clear();
        var gui = registration.getJeiHelpers().getGuiHelper();
        for (var category : RecipeViewer.categories.values()) {
            var adapter = new JeiCategory(category, IRecipeType.create(category.id(), Recipe.class), gui.createDrawableItemStack(category.icon().get()));
            categories.add(adapter);
            registration.addRecipeCategories(adapter);
        }
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        categories.forEach(adapter -> registration.addRecipes(adapter.type, adapter.category.recipes().get()));
    }

    private record JeiCategory(Category category, IRecipeType<Recipe> type, IDrawable icon) implements IRecipeCategory<Recipe> {
        @Override public IRecipeType<Recipe> getRecipeType() { return type; }
        @Override public Component getTitle() { return category.title(); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 154; }
        @Override public int getHeight() { return 20; }
        @Override public Identifier getIdentifier(Recipe recipe) { return recipe.id(); }

        @Override public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
            if (!recipe.input().isEmpty()) builder.addInputSlot(2, 2).addItemStacks(List.of(recipe.input()));
            builder.addOutputSlot(136, 2).addItemStacks(List.of(recipe.output()));
        }

        @Override public void draw(Recipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double x, double y) {
            var font = Minecraft.getInstance().font;
            graphics.text(font, font.plainSubstrByWidth(recipe.label().getString(), 110), 22, 6, 0xff404040, false);
        }
    }
}
