package com.daqem.knot.forge.events.mixin;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.item.ItemEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class BucketItemMixin {

    @Shadow(remap = false)
    public abstract Fluid getFluid();

    @Inject(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BucketItem;emptyContents(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/item/ItemStack;)Z",
                    // Added by Forge, so it has no obfuscated name
                    remap = false
            ),
            cancellable = true
    )
    private void knot$onEmptyBucket(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir, @Local(ordinal = 0) ItemStack itemStack, @Local(ordinal = 2) BlockPos placePos) {
        Fluid fluid = this.getFluid();
        if (fluid == null) {
            return;
        }
        EventResult result = ItemEvent.EMPTY_BUCKET.invoker().onEmptyBucket(player, itemStack, level, placePos, fluid.defaultFluidState().createLegacyBlock());
        if (result.cancelsEvent()) {
            cir.setReturnValue(InteractionResultHolder.fail(itemStack));
        }
    }
}
