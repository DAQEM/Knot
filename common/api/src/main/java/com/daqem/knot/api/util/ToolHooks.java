package com.daqem.knot.api.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;

public interface ToolHooks {

    /**
     * Adds a new stripping interaction to the game.
     * @param input  The block to be stripped
     * @param result The resulting block
     */
    static void addStrippable(Block input, Block result) {
        ToolHooksStorage.addStrippable(input, result);
    }

    /**
     * Adds new stripping interactions to the game.
     * @param strippables A map of blocks to be stripped and their resulting blocks
     */
    static void addStrippables(HashMap<Block, Block> strippables) {
        strippables.forEach(ToolHooksStorage::addStrippable);
    }

    /**
     * Removes a stripping interaction from the game.
     * @param input  The block to be unstripped
     * @param result The resulting block to be removed
     */
    static void removeStrippable(Block input, Block result) {
        ToolHooksStorage.removeStrippable(input, result);
    }

    /**
     * Adds a new flattening interaction to the game.
     * @param input  The block to be flattened
     * @param result The resulting block state
     */
    static void addFlattenable(Block input, BlockState result) {
        ToolHooksStorage.addFlattenable(input, result);
    }

    /**
     * Adds new flattening interactions to the game.
     * @param flattenables A map of blocks to be flattened and their resulting block states
     */
    static void addFlattenables(HashMap<Block, BlockState> flattenables) {
        flattenables.forEach(ToolHooksStorage::addFlattenable);
    }

    /**
     * Removes a flattening interaction from the game.
     * @param input  The block to be unflattened
     * @param result The resulting block state to be removed
     */
    static void removeFlattenable(Block input, BlockState result) {
        ToolHooksStorage.removeFlattenable(input, result);
    }
}
