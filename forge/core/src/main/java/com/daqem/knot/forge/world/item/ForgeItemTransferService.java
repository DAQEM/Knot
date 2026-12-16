package com.daqem.knot.forge.world.item;

import com.daqem.knot.api.world.item.ItemTransferService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Nullable;

public class ForgeItemTransferService implements ItemTransferService {

    @Override
    public ItemStack insertItem(Level level, BlockPos pos, Direction direction, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;

        IItemHandler handler = getItemHandler(level, pos, direction);

        if (handler == null) {
            return stack;
        }

        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), false);
    }

    private static @Nullable IItemHandler getItemHandler(Level level, BlockPos pos, Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            return blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, direction).orElse(null);
        }

        // Composters have no block entity, and only those can have capabilities in this version
        BlockState state = level.getBlockState(pos);
        if (direction != null && state.getBlock() instanceof WorldlyContainerHolder holder) {
            WorldlyContainer container = holder.getContainer(state, level, pos);
            return new SidedInvWrapper(container, direction);
        }
        return null;
    }
}
