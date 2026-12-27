package com.daqem.knot.fabric.events.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Vanilla 1.21.1 only checks {@code Items.FISHING_ROD} when deciding which hand to draw the fishing line from.
 * NeoForge patches this to support custom fishing rods; this mixin brings parity to Fabric.
 */
@Mixin(FishingHookRenderer.class)
public abstract class FishingHookRendererMixin {

    @ModifyExpressionValue(
            method = "getPlayerHandPos",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
            )
    )
    private boolean knot$isFishingRod(boolean original, @Local ItemStack mainHandItem) {
        return original || mainHandItem.getItem() instanceof FishingRodItem;
    }
}
