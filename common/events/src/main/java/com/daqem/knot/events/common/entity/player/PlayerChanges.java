package com.daqem.knot.events.common.entity.player;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Set;

/** Server-thread notifications. Inventory and XP report net changes at the end of each server tick. */
public interface PlayerChanges {
    Event<Inventory> INVENTORY_CHANGED = EventFactory.createLoop(Inventory.class);
    Event<Statistic> STAT_CHANGED = EventFactory.createLoop(Statistic.class);
    Event<Experience> XP_CHANGED = EventFactory.createLoop(Experience.class);
    Event<BiomeChange> BIOME_CHANGED = EventFactory.createLoop(BiomeChange.class);
    Event<StructureChange> STRUCTURE_CHANGED = EventFactory.createLoop(StructureChange.class);

    /** Inventory indices include equipment. Both stacks are detached copies, treat them as read-only. */
    record Slot(int index, ItemStack before, ItemStack after) {}
    record Xp(int level, float progress, int total) {}
    record Location(ResourceKey<Level> dimension, BlockPos position, ResourceKey<Biome> biome,
                    Set<ResourceKey<Structure>> structures) {}

    interface Inventory {
        void changed(ServerPlayer player, List<Slot> slots);
    }
    interface Statistic {
        void changed(ServerPlayer player, Stat<?> stat, int before, int after);
    }
    interface Experience {
        void changed(ServerPlayer player, Xp before, Xp after);
    }
    interface BiomeChange {
        void changed(ServerPlayer player, Location before, Location after);
    }
    interface StructureChange {
        void changed(ServerPlayer player, Location before, Location after);
    }
}
