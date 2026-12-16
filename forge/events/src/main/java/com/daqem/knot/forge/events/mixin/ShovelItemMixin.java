package com.daqem.knot.forge.events.mixin;

import com.daqem.knot.api.util.ToolHooksStorage;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShovelItem.class)
public abstract class ShovelItemMixin {

    // Added by Forge, so it has no obfuscated name
    @ModifyReturnValue(method = "getShovelPathingState", at = @At("RETURN"), remap = false)
    private static @Nullable BlockState knot$applyCustomToolHooks(@Nullable BlockState original, BlockState state) {
        Block block = state.getBlock();
        BlockState target = ToolHooksStorage.ADDED_FLATTENABLES.get(block);
        if (target != null) {
            return target;
        }
        if (original != null && ToolHooksStorage.isFlattenableRemoved(block, original)) {
            return null;
        }
        return original;
    }
}
