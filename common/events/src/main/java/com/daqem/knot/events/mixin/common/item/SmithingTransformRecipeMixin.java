package com.daqem.knot.events.mixin.common.item;

import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingTransformRecipeMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void knot$onAssemble(SmithingRecipeInput input, CallbackInfoReturnable<ItemStack> cir) {
        MenuEvent.SMITHING_ASSEMBLE.invoker().onSmithingAssemble((SmithingTransformRecipe) (Object) this, input, cir.getReturnValue());
    }
}
