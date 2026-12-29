package com.daqem.knot;

import com.daqem.knot.events.EventPriority;
import com.daqem.knot.events.common.entity.player.PlayerChanges.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.*;

import static com.daqem.knot.events.common.entity.player.PlayerChanges.*;

final class PlayerChangeTracker {
    private ItemStack[] inventory;
    private Xp xp;
    private Location location;

    static void init() {
        Map<ServerPlayer, PlayerChangeTracker> states = new IdentityHashMap<>();
        Knot.Events.Player.PLAYER_JOIN.register(player -> {
            if (!observed()) return;
            var state = new PlayerChangeTracker();
            states.put(player, state);
            state.sample(player);
        }, EventPriority.HIGHEST);
        Knot.Events.Player.PLAYER_CLONE.register((old, replacement, died) -> {
            var state = states.remove(old);
            if (state != null) states.put(replacement, state);
        });
        Knot.Events.Player.PLAYER_QUIT.register(states::remove);
        Knot.Events.Server.LIFECYCLE_STOPPED.register(server -> states.clear());
        Knot.Events.Tick.SERVER_POST.register(server -> {
            if (!observed()) {
                states.clear();
                return;
            }
            // Listeners can kick or respawn another player during this pass.
            var players = server.getPlayerList();
            for (var player : List.copyOf(players.getPlayers())) {
                if (players.getPlayer(player.getUUID()) != player) continue;
                states.computeIfAbsent(player, ignored -> new PlayerChangeTracker()).sample(player);
            }
        });
    }

    private static boolean observed() {
        return INVENTORY_CHANGED.hasListeners() || XP_CHANGED.hasListeners()
                || BIOME_CHANGED.hasListeners() || STRUCTURE_CHANGED.hasListeners();
    }

    private void sample(ServerPlayer player) {
        if (INVENTORY_CHANGED.hasListeners()) inventory(player);
        else inventory = null;

        if (XP_CHANGED.hasListeners()) {
            var previous = xp;
            if (previous == null || previous.level() != player.experienceLevel
                    || previous.progress() != player.experienceProgress || previous.total() != player.totalExperience) {
                xp = new Xp(player.experienceLevel, player.experienceProgress, player.totalExperience);
                if (previous != null) XP_CHANGED.invoker().changed(player, previous, xp);
            }
        } else xp = null;

        if (BIOME_CHANGED.hasListeners() || STRUCTURE_CHANGED.hasListeners()) location(player);
        else location = null;
    }

    private void inventory(ServerPlayer player) {
        var current = player.getInventory();
        if (inventory == null || inventory.length != current.getContainerSize()) {
            inventory = new ItemStack[current.getContainerSize()];
            for (int i = 0; i < inventory.length; i++) inventory[i] = current.getItem(i).copy();
            return;
        }
        List<Slot> changes = null;
        for (int i = 0; i < inventory.length; i++) {
            var stack = current.getItem(i);
            if (ItemStack.matches(stack, inventory[i])) continue;
            if (changes == null) changes = new ArrayList<>();
            changes.add(new Slot(i, inventory[i], stack.copy()));
            inventory[i] = stack.copy();
        }
        if (changes != null) INVENTORY_CHANGED.invoker().changed(player, List.copyOf(changes));
    }

    private void location(ServerPlayer player) {
        var level = player.level();
        var pos = player.blockPosition();
        var previous = location;
        boolean sameDimension = previous != null && previous.dimension().equals(level.dimension());
        if (sameDimension && previous.position().equals(pos)) return;
        if (!level.hasChunkAt(pos)) return;

        var manager = level.structureManager();
        var registry = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        Set<ResourceKey<Structure>> structures = new HashSet<>();
        for (var structure : manager.getAllStructuresAt(pos).keySet()) {
            if (manager.getStructureWithPieceAt(pos.getX(), pos.getY(), pos.getZ(), structure) != null) {
                registry.getResourceKey(structure).ifPresent(structures::add);
            }
        }
        location = new Location(level.dimension(), pos.immutable(), level.getBiome(pos).unwrapKey().orElseThrow(), Set.copyOf(structures));
        if (previous == null) return;
        if (!sameDimension || !previous.biome().equals(location.biome())) {
            BIOME_CHANGED.invoker().changed(player, previous, location);
        }
        if (!previous.structures().equals(structures) || (!sameDimension && !structures.isEmpty())) {
            STRUCTURE_CHANGED.invoker().changed(player, previous, location);
        }
    }
}
