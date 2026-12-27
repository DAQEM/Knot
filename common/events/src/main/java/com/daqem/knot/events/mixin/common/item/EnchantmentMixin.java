package com.daqem.knot.events.mixin.common.item;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.item.EnchantmentEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {

    @ModifyReturnValue(method = "canEnchant", at = @At("RETURN"))
    private boolean knot$canEnchant(boolean original, ItemStack itemStack) {
        EventResult result = EnchantmentEvent.CAN_ENCHANT.invoker().canEnchant((Enchantment) (Object) this, itemStack, original);
        if (result.isTrue()) return true;
        if (result.isFalse()) return false;
        return original;
    }

    @ModifyReturnValue(method = "isSupportedItem", at = @At("RETURN"))
    private boolean knot$isSupportedItem(boolean original, ItemStack itemStack) {
        EventResult result = EnchantmentEvent.IS_SUPPORTED_ITEM.invoker().isSupportedItem((Enchantment) (Object) this, itemStack, original);
        if (result.isTrue()) return true;
        if (result.isFalse()) return false;
        return original;
    }
}
