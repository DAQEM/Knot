package com.daqem.knot.test.event;

import com.daqem.knot.Knot;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.structures.BuriedTreasurePieces;

import java.util.List;

public final class ChangesProbe {
    public static void register() {
        Knot.Events.Player.INVENTORY_CHANGED.register((player, slots) -> {
            TestEventTracker.inc("inventory");
            if (slots.size() == 2 && slots.getFirst().before().isEmpty() && slots.getFirst().after().getCount() == 5)
                TestEventTracker.inc("slots");
        });
        Knot.Events.Player.XP_CHANGED.register((player, before, after) -> {
            if (after.total() - before.total() == 10) TestEventTracker.inc("experience");
        });
        Knot.Events.Player.STAT_CHANGED.register((player, stat, before, after) -> {
            if (stat == Stats.CUSTOM.get(Stats.JUMP) && after - before == 3) TestEventTracker.inc("stat");
        });
        Knot.Events.Player.BIOME_CHANGED.register((player, before, after) -> TestEventTracker.inc("biome"));
        Knot.Events.Player.STRUCTURE_CHANGED.register((player, before, after) -> {
            if (after.structures().contains(BuiltinStructures.BURIED_TREASURE)) TestEventTracker.inc("entered");
            if (before.structures().contains(BuiltinStructures.BURIED_TREASURE)) TestEventTracker.inc("left");
        });
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("knot_changes").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    var player = EntityArgument.getPlayer(ctx, "player");
                    Knot.NETWORKING.sendToPlayer(player, new com.daqem.knot.test.network.ClientboundPayload(
                            com.daqem.knot.test.network.TestNetworking.LARGE));
                    player.getInventory().setItem(0, new ItemStack(Items.STONE, 2));
                    player.getInventory().getItem(0).grow(3);
                    player.getInventory().setItem(1, new ItemStack(Items.DIRT));
                    player.giveExperiencePoints(10);
                    player.awardStat(Stats.CUSTOM.get(Stats.JUMP), 3);
                    var level = player.level();
                    var pos = new net.minecraft.core.BlockPos(8, 4, 8);
                    var chunk = level.getChunkAt(pos);
                    var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.BURIED_TREASURE).value();
                    var piece = new BuriedTreasurePieces.BuriedTreasurePiece(pos);
                    chunk.setStartForStructure(structure, new StructureStart(structure, chunk.getPos(), 0, new PiecesContainer(List.of(piece))));
                    chunk.addReferenceForStructure(structure, chunk.getPos().pack());
                    return 1;
                }))));
    }
}
