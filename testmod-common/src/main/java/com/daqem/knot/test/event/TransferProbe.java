package com.daqem.knot.test.event;

import com.daqem.knot.Knot;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

public final class TransferProbe {
    public static void register() {
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("knot_transfer").executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var pos = new BlockPos(10, 4, 10);
                    var side = Direction.UP;
                    var items = Knot.ITEM_TRANSFER;
                    level.setBlockAndUpdate(pos, Blocks.BARREL.defaultBlockState());
                    items.insertItem(level, pos, side, new ItemStack(Items.STONE, 7));
                    var request = new ItemStack(Items.STONE, 9);
                    if (items.extractItem(level, pos, side, request, true).getCount() != 7
                            || items.extractItem(level, pos, side, request).getCount() != 7
                            || !items.extractItem(level, pos, side, request).isEmpty() || request.getCount() != 9) return 0;
                    level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    var fluids = Knot.FLUID_TRANSFER;
                    if (fluids.insertFluid(level, pos, side, Fluids.LAVA, 1000, true) != 1000
                            || fluids.insertFluid(level, pos, side, Fluids.LAVA, 1000, false) != 1000
                            || fluids.extractFluid(level, pos, side, Fluids.WATER, 1000, false) != 0
                            || fluids.extractFluid(level, pos, side, Fluids.LAVA, 1000, true) != 1000
                            || fluids.extractFluid(level, pos, side, Fluids.LAVA, 1000, false) != 1000
                            || !level.getBlockState(pos).is(Blocks.CAULDRON)) return -1;
                    return 1;
                })));
    }
}
