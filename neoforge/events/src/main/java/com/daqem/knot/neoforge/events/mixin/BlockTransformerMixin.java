package com.daqem.knot.neoforge.events.mixin;

import com.daqem.knot.api.util.ToolHooksStorage;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.block.BlockEvent;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {

    @Inject(
            method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void knot$applyCustomToolHooks(
            UseOnContext context,
            @Nullable Holder<BlockTransformer> transformer,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (transformer == null || transformer.value() != (Object) this) {
            return;
        }

        Block oldBlock = context.getLevel().getBlockState(context.getClickedPos()).getBlock();
        if (transformer.is(BlockTransformers.AXE)) {
            Block target = ToolHooksStorage.ADDED_STRIPPABLES.get(oldBlock);
            if (target != null) {
                BlockTransformer custom = new BlockTransformer(List.of(
                        BlockTransformer.BlockTransformData.builder(new CopyPropertiesProvider(target))
                                .sound(SoundEvents.AXE_STRIP)
                                .build()
                ));
                cir.setReturnValue(custom.transformBlock(context, null));
                return;
            }
        }

        if (transformer.is(BlockTransformers.SHOVEL)) {
            BlockState target = ToolHooksStorage.ADDED_FLATTENABLES.get(oldBlock);
            if (target != null && context.getLevel().getBlockState(context.getClickedPos().above()).is(BlockTags.AIR)) {
                BlockTransformer custom = new BlockTransformer(List.of(
                        BlockTransformer.BlockTransformData.builder(BlockStateProvider.of(target))
                                .sound(SoundEvents.SHOVEL_FLATTEN)
                                .disallowedFaces(List.of(Direction.DOWN))
                                .build()
                ));
                cir.setReturnValue(custom.transformBlock(context, null));
            }
        }
    }

    @WrapOperation(
            method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider;getOptionalState(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState knot$filterRemovedToolHooks(
            BlockStateProvider instance,
            LevelAccessor level,
            RandomSource random,
            BlockPos pos,
            Operation<BlockState> original,
            @Local(argsOnly = true) UseOnContext context,
            @Local(argsOnly = true) @Nullable Holder<BlockTransformer> transformer
    ) {
        BlockState result = original.call(instance, level, random, pos);
        if (result == null) {
            return null;
        }

        if (transformer != null && transformer.value() == (Object) this) {
            Block oldBlock = context.getLevel().getBlockState(pos).getBlock();
            if (transformer.is(BlockTransformers.AXE) && ToolHooksStorage.isStrippableRemoved(oldBlock, result.getBlock())) {
                return null;
            }
            if (transformer.is(BlockTransformers.SHOVEL) && ToolHooksStorage.isFlattenableRemoved(oldBlock, result)) {
                return null;
            }
        }

        return result;
    }

    @Inject(
            method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/context/UseOnContext;getItemInHand()Lnet/minecraft/world/item/ItemStack;",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void knot$onStripLog(
            UseOnContext context,
            @Nullable Holder<BlockTransformer> transformer,
            CallbackInfoReturnable<InteractionResult> cir,
            @Local BlockPos pos,
            @Local Level level,
            @Local BlockTransformer.BlockTransformData transformData,
            @Local Player player
    ) {
        if (player != null && transformData.sound().equals(SoundEvents.AXE_STRIP)) {
            EventResult eventResult = PlayerEvent.STRIP_LOG.invoker().onStripLog(
                    player,
                    context.getHand(),
                    context.getItemInHand(),
                    pos,
                    level.getBlockState(pos),
                    level
            );
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(InteractionResult.PASS);
            }
        }
    }

    @Inject(
            method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void knot$onTillSoil(
            UseOnContext context,
            @Nullable Holder<BlockTransformer> transformer,
            CallbackInfoReturnable<InteractionResult> cir,
            @Local BlockPos pos,
            @Local Level level,
            @Local BlockTransformer.BlockTransformData transformData,
            @Local Player player
    ) {
        if (transformData.sound().equals(SoundEvents.HOE_TILL)) {
            BlockEvent.TILL_SOIL.invoker().onTillSoil(
                    level,
                    pos,
                    level.getBlockState(pos),
                    player,
                    context.getItemInHand()
            );
        }
    }
}
