package com.daqem.knot.api.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ToolHooksStorage {

    public static final Map<Block, Block> ADDED_STRIPPABLES = new ConcurrentHashMap<>();
    public static final Map<Block, Set<Block>> REMOVED_STRIPPABLES = new ConcurrentHashMap<>();
    public static final Map<Block, BlockState> ADDED_FLATTENABLES = new ConcurrentHashMap<>();
    public static final Map<Block, Set<BlockState>> REMOVED_FLATTENABLES = new ConcurrentHashMap<>();

    private ToolHooksStorage() {
    }

    public static void addStrippable(Block input, Block result) {
        ADDED_STRIPPABLES.put(input, result);
        Set<Block> removed = REMOVED_STRIPPABLES.get(input);
        if (removed != null) {
            removed.remove(result);
        }
    }

    public static void removeStrippable(Block input, Block result) {
        ADDED_STRIPPABLES.remove(input, result);
        REMOVED_STRIPPABLES.computeIfAbsent(input, k -> ConcurrentHashMap.newKeySet()).add(result);
    }

    public static boolean isStrippableRemoved(Block input, Block result) {
        Set<Block> removed = REMOVED_STRIPPABLES.get(input);
        return removed != null && removed.contains(result);
    }

    public static void addFlattenable(Block input, BlockState result) {
        ADDED_FLATTENABLES.put(input, result);
        Set<BlockState> removed = REMOVED_FLATTENABLES.get(input);
        if (removed != null) {
            removed.remove(result);
        }
    }

    public static void removeFlattenable(Block input, BlockState result) {
        ADDED_FLATTENABLES.remove(input, result);
        REMOVED_FLATTENABLES.computeIfAbsent(input, k -> ConcurrentHashMap.newKeySet()).add(result);
    }

    public static boolean isFlattenableRemoved(Block input, BlockState result) {
        Set<BlockState> removed = REMOVED_FLATTENABLES.get(input);
        return removed != null && removed.contains(result);
    }
}
