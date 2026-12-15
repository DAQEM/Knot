package com.daqem.knot.neoforge.world.item;

import com.daqem.knot.api.world.item.ItemTransferService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class NeoForgeItemTransferService implements ItemTransferService {

    @Override
    public ItemStack insertItem(Level level, BlockPos pos, Direction direction, ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;

        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, direction);

        if (handler == null) {
            return stack;
        }

        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), false);
    }
}
