package com.daqem.knot.api.mixin;

import com.daqem.knot.api.world.item.IIngredient;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

@Mixin(Ingredient.class)
public abstract class IngredientMixin implements Predicate<ItemStack>, IIngredient {

    @Shadow
    public abstract ItemStack[] getItems();

    @Override
    public List<Item> knot$getItems() {
        return Arrays.stream(this.getItems()).map(ItemStack::getItem).distinct().toList();
    }

    @Override
    public Ingredient knot$getIngredient() {
        return (Ingredient) (Object) this;
    }
}
