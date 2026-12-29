package com.daqem.knot.api.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ItemTransferService {
    /** Extract up to request.getCount() matching item and components, without modifying request. */
    default ItemStack extractItem(Level level, BlockPos pos, Direction side, ItemStack request) {
        return extractItem(level, pos, side, request, false);
    }

    /** A simulated extraction returns the available stack and rolls back all storage changes. */
    default ItemStack extractItem(Level level, BlockPos pos, Direction side, ItemStack request, boolean simulate) {
        return ItemStack.EMPTY;
    }

    /**
     * Inserts an ItemStack into a container at the specified position.
     *
     * @param level     The level.
     * @param pos       The position of the container.
     * @param direction The side of the container to insert into.
     * @param stack     The stack to insert.
     * @return The remainder of the stack that could not be inserted.
     */
    ItemStack insertItem(Level level, BlockPos pos, Direction direction, ItemStack stack);
}