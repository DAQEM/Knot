package com.daqem.knot.events.common.loot;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;

public interface LootEvent {

    Event<ModifyLootTable> MODIFY_LOOT_TABLE = EventFactory.createLoop(ModifyLootTable.class);

    interface ModifyLootTable {
        /**
         * Fired when a Loot Table is loaded into the game.
         * Allows appending custom pools (items) to existing Vanilla tables.
         *
         * @param id       The id of the LootTable being loaded.
         * @param context  The wrapper to modify the table safely.
         * @param builtin  True if this table is a native built-in table (Vanilla/Mod), false if it's from a user datapack.
         */
        void onModifyLootTable(ResourceLocation id, LootTableModificationContext context, boolean builtin);
    }

    interface LootTableModificationContext {
        void addPool(LootPool.Builder pool);
    }
}