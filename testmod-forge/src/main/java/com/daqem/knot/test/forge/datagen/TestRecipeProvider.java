package com.daqem.knot.test.forge.datagen;

import com.daqem.knot.forge.registry.recipe.ForgeKnotNbtIngredient;
import com.daqem.knot.test.registry.TestItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

public class TestRecipeProvider extends RecipeProvider {

    public TestRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> output) {
        // 1. Get the NBT of a Lure I book
        ItemStack lureBook = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.FISHING_SPEED, 1));

        // 2. Build the recipe using your custom ingredient
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, TestItems.TEST_ITEM.get())
                .requires(ForgeKnotNbtIngredient.of(Items.ENCHANTED_BOOK, Objects.requireNonNull(lureBook.getTag())))
                .requires(Items.LAPIS_LAZULI)
                .unlockedBy("has_lapis", has(Items.LAPIS_LAZULI))
                .save(output, "knot_test:test_nbt_recipe");
    }
}
