package com.daqem.knot.neoforge.events;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.BlockSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Remembers each {@code BlockItem.place} call made while NeoForge captures block snapshots for one item use.
 *
 * <p>NeoForge fires one {@code EntityMultiPlaceEvent} for everything an item placed in a single {@code useOn}, so an
 * item that places several blocks through {@code BlockItem.place} (a builder's wand, for one) gives one event, while
 * Fabric fires {@code PLACE_BLOCK} once per block. The positions recorded here let the NeoForge hook fire once per
 * placed block item, and still once for a bed or a door, whose second half is not a separate placement.</p>
 */
public final class BlockItemPlacements {

    public record Placement(BlockPos pos, BlockState state) {
    }

    private static final ThreadLocal<List<Placement>> PLACEMENTS = ThreadLocal.withInitial(ArrayList::new);

    private BlockItemPlacements() {
    }

    /** Called at the start of {@code BlockItem.place}: a new capture starts with no snapshots, so drop older records. */
    public static void begin(Level level) {
        if (level.captureBlockSnapshots && level.capturedBlockSnapshots.isEmpty()) {
            PLACEMENTS.get().clear();
        }
    }

    /** Called after {@code BlockItem.placeBlock} placed a block. Only placements inside a capture are recorded. */
    public static void record(Level level, BlockPos pos, BlockState state) {
        if (level.captureBlockSnapshots) {
            PLACEMENTS.get().add(new Placement(pos.immutable(), state));
        }
    }

    /** Returns the recorded placements that belong to the given snapshots, and forgets all records. */
    public static List<Placement> drain(List<BlockSnapshot> snapshots) {
        List<Placement> recorded = PLACEMENTS.get();
        if (recorded.isEmpty()) {
            return List.of();
        }
        Set<BlockPos> captured = new HashSet<>();
        for (BlockSnapshot snapshot : snapshots) {
            captured.add(snapshot.getPos());
        }
        List<Placement> result = new ArrayList<>();
        for (Placement placement : recorded) {
            if (captured.contains(placement.pos())) {
                result.add(placement);
            }
        }
        recorded.clear();
        return result;
    }

    public static void clear() {
        PLACEMENTS.get().clear();
    }
}
