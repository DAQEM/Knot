package com.daqem.knot.forge.events.mixin;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.item.EnchantmentEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Apotheosis overwrites Forge's method at priority 1000 and moves the check to its own helper.
// Mixin requires higher priority even to look for an optional call in an overwritten method.
@Pseudo
@Mixin(
        value = EnchantmentHelper.class,
        targets = "dev.shadowsoffire.apotheosis.ench.table.RealEnchantmentHelper",
        priority = 1001,
        remap = false
)
public class EnchantmentHelperMixin {

    @WrapOperation(
            // Apotheosis keeps the Mojang name in production while Forge uses the SRG name.
            method = {"getAvailableEnchantmentResults", "m_44817_"},
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/Enchantment;canApplyAtEnchantingTable(Lnet/minecraft/world/item/ItemStack;)Z",
                    remap = false
            )
    )
    private static boolean knot$canApplyAtTable(Enchantment enchantment, ItemStack itemStack, Operation<Boolean> operation) {
        boolean original = operation.call(enchantment, itemStack);
        EventResult result = EnchantmentEvent.CAN_APPLY_AT_TABLE.invoker().onCanEnchant(enchantment, itemStack, original);
        return result.isTrue() || (!result.isFalse() && original);
    }
}
