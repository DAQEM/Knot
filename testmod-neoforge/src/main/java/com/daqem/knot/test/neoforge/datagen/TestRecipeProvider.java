package com.daqem.knot.test.neoforge.datagen;

import com.daqem.knot.neoforge.registry.recipe.NeoForgeKnotComponentsIngredient;
import com.daqem.knot.test.registry.TestItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class TestRecipeProvider extends RecipeProvider {

    public TestRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {
        // 1. Build the ItemEnchantments component for Lure I
        var enchantmentsLookup = output.lookup(Registries.ENCHANTMENT);
        var lureHolder = enchantmentsLookup.getOrThrow(Enchantments.LURE);

        ItemEnchantments.Mutable lure = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        lure.set(lureHolder, 1);

        DataComponentPatch lure1Patch = DataComponentPatch.builder()
                .set(DataComponents.STORED_ENCHANTMENTS, lure.toImmutable())
                .build();

        // 2. Build the recipe using your custom ingredient
        shapeless(RecipeCategory.MISC, TestItems.TEST_ITEM.get())
                .requires(NeoForgeKnotComponentsIngredient.of(Items.ENCHANTED_BOOK, lure1Patch))
                .requires(Items.LAPIS_LAZULI)
                .unlockedBy("has_lapis", has(Items.LAPIS_LAZULI))
                .save(output, "knot_test:test_components_recipe");
    }
}
