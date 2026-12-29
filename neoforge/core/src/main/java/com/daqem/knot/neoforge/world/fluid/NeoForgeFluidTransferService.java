package com.daqem.knot.neoforge.world.fluid;

import com.daqem.knot.api.world.fluid.FluidTransferService;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class NeoForgeFluidTransferService implements FluidTransferService {
    @Override
    public int transfer(Level level, BlockPos pos, Direction side, Fluid fluid, DataComponentPatch components,
                        int amount, Operation operation, boolean simulate) {
        if (amount <= 0 || fluid == Fluids.EMPTY || level.isClientSide() || !level.hasChunkAt(pos)) return 0;
        var storage = level.getCapability(Capabilities.Fluid.BLOCK, pos, side);
        if (storage == null) return 0;
        var resource = FluidResource.of(fluid, components);
        try (var tx = Transaction.open(null)) {
            int moved = switch (operation) {
                case INSERT -> storage.insert(resource, amount, tx);
                case EXTRACT -> storage.extract(resource, amount, tx);
            };
            if (!simulate && moved > 0) tx.commit();
            return moved;
        }
    }
}
