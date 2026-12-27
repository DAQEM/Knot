package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.ServerRecipeEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin {

    @ModifyExpressionValue(
            method = "create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"
            )
    )
    private static Stream<Holder.Reference<Recipe<?>>> knot$filterRecipes(Stream<Holder.Reference<Recipe<?>>> original) {
        return original.filter(holder -> !ServerRecipeEvent.FILTER.invoker().shouldKeepRecipe(holder).cancelsEvent());
    }
}
