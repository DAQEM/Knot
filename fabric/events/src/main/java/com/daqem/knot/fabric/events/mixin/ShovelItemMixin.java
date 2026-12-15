package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.api.util.ToolHooksStorage;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShovelItem.class)
public abstract class ShovelItemMixin {

    @ModifyExpressionValue(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object knot$applyCustomToolHooks(Object original, @Local(ordinal = 0) BlockState state) {
        Block block = state.getBlock();
        BlockState target = ToolHooksStorage.ADDED_FLATTENABLES.get(block);
        if (target != null) {
            return target;
        }
        if (original instanceof BlockState flattened && ToolHooksStorage.isFlattenableRemoved(block, flattened)) {
            return null;
        }
        return original;
    }
}
