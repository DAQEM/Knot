package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.block.BlockEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Inject(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            locals = LocalCapture.CAPTURE_FAILHARD,
            cancellable = true
    )
    private void knot$onPlace(BlockPlaceContext blockPlaceContext, CallbackInfoReturnable<InteractionResult> cir, BlockPlaceContext context, BlockState blockState) {
        EventResult result = BlockEvent.PLACE_BLOCK.invoker().onPlaceBlock(context.getLevel(), context.getClickedPos(), blockState, context.getPlayer());
        if (result.cancelsEvent()) {
            cir.setReturnValue(InteractionResult.FAIL);
        } else {
            if (blockState.getBlock() instanceof CropBlock) {
                EventResult result1 = BlockEvent.PLANT_CROP.invoker().onPlantCrop(context.getLevel(), context.getClickedPos(), blockState, context.getPlayer());
                if (result1.cancelsEvent()) {
                    cir.setReturnValue(InteractionResult.FAIL);
                }
            }
        }
    }

    @ModifyExpressionValue(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean knot$onPlacePost(boolean placed, @Local(ordinal = 1) BlockPlaceContext context, @Local BlockState blockState) {
        if (placed) {
            BlockEvent.PLACE_BLOCK_POST.invoker().onPlaceBlockPost(context.getLevel(), context.getClickedPos(), blockState, context.getPlayer());
        }
        return placed;
    }
}