package com.daqem.knot.client.viewer;

import com.daqem.knot.client.viewer.RecipeViewer.Recipe;
import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public final class KnotJeiPlugin implements IModPlugin {
    private final List<JeiCategory> categories = new ArrayList<>();
    /** The running JEI, for tests that drive a recipe layout. Null while JEI is not running. */
    static volatile IJeiRuntime runtime;

    @Override public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("knot", "viewer");
    }

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        KnotJeiPlugin.runtime = runtime;
        // Unhiding nothing makes JEI drop its cached list of categories that have recipes.
        RecipeViewer.jeiRefreshed = id -> categories.stream().filter(adapter -> adapter.listing.category.id().equals(id)).findFirst()
                .ifPresent(adapter -> Minecraft.getInstance().execute(() -> runtime.getRecipeManager().unhideRecipes(adapter.type, List.of())));
        RecipeViewer.jei = stack -> {
            var gui = runtime.getGuiRuntime().getRecipesGui();
            gui.show(runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack));
            return gui.isOpen();
        };
    }

    @Override public void onRuntimeUnavailable() {
        RecipeViewer.jei = null;
        RecipeViewer.jeiRefreshed = null;
        runtime = null;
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
        for (var listing : RecipeViewer.listings.values()) {
            var category = listing.category;
            var adapter = new JeiCategory(listing, IRecipeType.create(category.id(), Recipe.class), gui.createDrawableItemStack(category.icon().get()));
            categories.add(adapter);
            registration.addRecipeCategories(adapter);
        }
    }

    // Recipes come from a lookup plugin instead of registerRecipes, so RecipeViewer.refresh can replace them.
    @Override public void registerAdvanced(IAdvancedRegistration registration) {
        for (var adapter : categories) {
            adapter.listing.reload();
            registration.addSimpleRecipeManagerPlugin(adapter.type, new Lookup(adapter.listing));
        }
    }

    private record Lookup(RecipeViewer.Listing listing) implements ISimpleRecipeManagerPlugin<Recipe> {
        @Override public boolean isHandledInput(ITypedIngredient<?> ingredient) { return !getRecipesForInput(ingredient).isEmpty(); }
        @Override public boolean isHandledOutput(ITypedIngredient<?> ingredient) { return !getRecipesForOutput(ingredient).isEmpty(); }
        @Override public List<Recipe> getRecipesForInput(ITypedIngredient<?> ingredient) {
            return ingredient.getItemStack().map(listing::using).orElse(List.of());
        }
        @Override public List<Recipe> getRecipesForOutput(ITypedIngredient<?> ingredient) {
            return ingredient.getItemStack().map(listing::producing).orElse(List.of());
        }
        @Override public List<Recipe> getAllRecipes() { return listing.recipes(); }
    }

    /** The label between the input and output slots, where a click goes to the category's handler. */
    static final ScreenRectangle LABEL = new ScreenRectangle(20, 0, 114, 20);

    private record LabelClick(RecipeViewer.Listing listing, Recipe recipe) implements IJeiInputHandler {
        @Override public ScreenRectangle getArea() { return LABEL; }

        @Override public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input) {
            var key = input.getKey();
            if (key.getType() != InputConstants.Type.MOUSE || key.getValue() != InputConstants.MOUSE_BUTTON_LEFT) return false;
            // JEI asks first with simulate on press and acts on release; claim both so nothing else reacts.
            if (!input.isSimulate() && listing.click(recipe))
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            return true;
        }
    }

    private record JeiCategory(RecipeViewer.Listing listing, IRecipeType<Recipe> type, IDrawable icon) implements IRecipeCategory<Recipe> {
        @Override public IRecipeType<Recipe> getRecipeType() { return type; }
        @Override public Component getTitle() { return listing.category.title(); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 154; }
        @Override public int getHeight() { return 20; }
        @Override public Identifier getIdentifier(Recipe recipe) { return recipe.id(); }

        @Override public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
            if (!recipe.input().isEmpty()) builder.addInputSlot(2, 2).addItemStacks(List.of(recipe.input()));
            builder.addOutputSlot(136, 2).addItemStacks(List.of(recipe.output()));
        }

        @Override public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses) {
            if (listing.category.onClick() != null) builder.addInputHandler(new LabelClick(listing, recipe));
        }

        @Override public void getTooltip(ITooltipBuilder tooltip, Recipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
            // The label is cut to fit; hovering it shows all of it.
            if (LABEL.containsPoint((int) mouseX, (int) mouseY)) tooltip.add(recipe.label());
        }

        @Override public void draw(Recipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double x, double y) {
            var font = Minecraft.getInstance().font;
            graphics.text(font, font.plainSubstrByWidth(recipe.label().getString(), 110), 22, 6, 0xff404040, false);
        }
    }
}
