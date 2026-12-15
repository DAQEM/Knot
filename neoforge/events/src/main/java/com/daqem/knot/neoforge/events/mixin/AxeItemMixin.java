package com.daqem.knot.neoforge.events.mixin;

import com.daqem.knot.api.util.ToolHooksStorage;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(AxeItem.class)
public abstract class AxeItemMixin {

    @ModifyReturnValue(method = "getAxeStrippingState", at = @At("RETURN"))
    private static @Nullable BlockState knot$applyCustomToolHooks(@Nullable BlockState original, BlockState state) {
        Block block = state.getBlock();
        Block target = ToolHooksStorage.ADDED_STRIPPABLES.get(block);
        if (target != null) {
            return target.withPropertiesOf(state);
        }
        if (original != null && ToolHooksStorage.isStrippableRemoved(block, original.getBlock())) {
            return null;
        }
        return original;
    }

    @Inject(
            method = "evaluateNewBlockState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V",
                    ordinal = 0
            ),
            cancellable = true
    )
    private void knot$onStripLog(Level level, BlockPos pos, @Nullable Player player, BlockState state, UseOnContext context, CallbackInfoReturnable<Optional<BlockState>> cir) {
        if (player != null) {
            EventResult eventResult = PlayerEvent.STRIP_LOG.invoker().onStripLog(
                    player,
                    context.getHand(),
                    context.getItemInHand(),
                    pos,
                    state,
                    level
            );
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(Optional.empty());
            }
        }
    }
}
