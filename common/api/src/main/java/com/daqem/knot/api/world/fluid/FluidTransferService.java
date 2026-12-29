package com.daqem.knot.api.world.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

/** Sided transfers of exact fluid variants. Amounts and results are whole millibuckets (1000 per bucket). */
public interface FluidTransferService {
    enum Operation { INSERT, EXTRACT }

    /** Returns the amount moved, or the amount possible without committing when simulate is true. */
    int transfer(Level level, BlockPos pos, Direction side, Fluid fluid, DataComponentPatch components,
                 int amount, Operation operation, boolean simulate);

    default int insertFluid(Level level, BlockPos pos, Direction side, Fluid fluid, int amount, boolean simulate) {
        return transfer(level, pos, side, fluid, DataComponentPatch.EMPTY, amount, Operation.INSERT, simulate);
    }

    default int extractFluid(Level level, BlockPos pos, Direction side, Fluid fluid, int amount, boolean simulate) {
        return transfer(level, pos, side, fluid, DataComponentPatch.EMPTY, amount, Operation.EXTRACT, simulate);
    }
}
