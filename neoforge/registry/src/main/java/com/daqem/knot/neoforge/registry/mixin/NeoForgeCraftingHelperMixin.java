package com.daqem.knot.neoforge.registry.mixin;

import com.daqem.knot.neoforge.registry.recipe.NeoForgeKnotComponentsIngredientCodecs;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.CraftingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CraftingHelper.class)
public abstract class NeoForgeCraftingHelperMixin {

    @ModifyReturnValue(method = "makeIngredientMapCodec", at = @At("RETURN"))
    private static MapCodec<Ingredient> knot$wrapIngredientMapCodec(MapCodec<Ingredient> original) {
        return NeoForgeKnotComponentsIngredientCodecs.wrapMapCodec(original);
    }
}
