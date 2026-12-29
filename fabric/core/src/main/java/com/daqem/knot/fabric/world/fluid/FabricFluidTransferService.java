package com.daqem.knot.fabric.world.fluid;

import com.daqem.knot.api.world.fluid.FluidTransferService;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class FabricFluidTransferService implements FluidTransferService {
    @Override
    public int transfer(Level level, BlockPos pos, Direction side, Fluid fluid, DataComponentPatch components,
                        int amount, Operation operation, boolean simulate) {
        if (amount <= 0 || fluid == Fluids.EMPTY || level.isClientSide() || !level.hasChunkAt(pos)) return 0;
        var storage = FluidStorage.SIDED.find(level, pos, side);
        if (storage == null) return 0;
        var resource = FluidVariant.of(fluid, components);
        long units = FluidConstants.BUCKET / 1000;
        // A tank may hold a fraction of a millibucket. Roll back and retry a whole amount.
        for (int attempt = 0; attempt < 2 && amount > 0; attempt++) {
            try (var tx = Transaction.openOuter()) {
                long moved = switch (operation) {
                    case INSERT -> storage.insert(resource, amount * units, tx);
                    case EXTRACT -> storage.extract(resource, amount * units, tx);
                };
                amount = Math.toIntExact(moved / units);
                if (moved % units != 0) continue;
                if (!simulate && amount > 0) tx.commit();
                return amount;
            }
        }
        return 0;
    }
}
