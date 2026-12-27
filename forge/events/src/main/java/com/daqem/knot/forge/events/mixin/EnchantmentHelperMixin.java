package com.daqem.knot.forge.events.mixin;

import com.daqem.knot.events.common.item.EnchantmentEvent;
import com.daqem.knot.events.EventResult;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @ModifyExpressionValue(
            method = "getAvailableEnchantmentResults",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/Enchantment;canApplyAtEnchantingTable(Lnet/minecraft/world/item/ItemStack;)Z",
                    remap = false
            )
    )
    private static boolean knot$canApplyAtTable(boolean original, @Local(argsOnly = true) ItemStack itemStack, @Local Enchantment enchantment) {
        EventResult result = EnchantmentEvent.CAN_APPLY_AT_TABLE.invoker().onCanEnchant(enchantment, itemStack, original);
        return result.isTrue() || (!result.isFalse() && original);
    }
}
