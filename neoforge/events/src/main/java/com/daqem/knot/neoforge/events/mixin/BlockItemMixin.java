package com.daqem.knot.neoforge.events.mixin;

import com.daqem.knot.neoforge.events.BlockItemPlacements;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Records every block a {@link BlockItem} places during one item use, so the place hook can fire once per block
 * (see {@link BlockItemPlacements}).
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Inject(method = "place", at = @At("HEAD"))
    private void knot$beginPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockItemPlacements.begin(context.getLevel());
    }

    @ModifyExpressionValue(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean knot$recordPlace(boolean placed, @Local(ordinal = 1) BlockPlaceContext context, @Local BlockState blockState) {
        if (placed) {
            BlockItemPlacements.record(context.getLevel(), context.getClickedPos(), blockState);
        }
        return placed;
    }
}
