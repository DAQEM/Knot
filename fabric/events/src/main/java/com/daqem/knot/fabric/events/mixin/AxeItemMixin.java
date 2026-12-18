package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.api.util.ToolHooksStorage;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(AxeItem.class)
public abstract class AxeItemMixin {

    @Shadow
    protected abstract Optional<BlockState> getStripped(BlockState unstrippedState);

    @ModifyReturnValue(method = "getStripped", at = @At("RETURN"))
    private Optional<BlockState> knot$applyCustomToolHooks(Optional<BlockState> original, BlockState state) {
        Block target = ToolHooksStorage.ADDED_STRIPPABLES.get(state.getBlock());
        if (target != null) {
            return Optional.of(target.withPropertiesOf(state));
        }
        return original.filter(stripped -> !ToolHooksStorage.isStrippableRemoved(state.getBlock(), stripped.getBlock()));
    }

    @WrapOperation(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/AxeItem;evaluateNewBlockState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
            )
    )
    private Optional<BlockState> knot$onStripLog(
            AxeItem instance,
            Level level,
            BlockPos pos,
            @Nullable Player player,
            BlockState state,
            Operation<Optional<BlockState>> original,
            @Local(argsOnly = true) UseOnContext context
    ) {
        if (player != null && this.getStripped(state).isPresent()) {
            EventResult eventResult = PlayerEvent.STRIP_LOG.invoker().onStripLog(
                    player,
                    context.getHand(),
                    context.getItemInHand(),
                    pos,
                    state,
                    level
            );
            if (eventResult.cancelsEvent()) {
                return Optional.empty();
            }
        }
        return original.call(instance, level, pos, player, state);
    }
}
