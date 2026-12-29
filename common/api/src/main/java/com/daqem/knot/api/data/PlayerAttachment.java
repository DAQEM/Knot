package com.daqem.knot.api.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** World-scoped UUID data. Online and offline access share the same record across respawns and reconnects. */
public final class PlayerAttachment<T> {
    private final WorldData<Map<UUID, T>> data;
    private final Supplier<T> defaults;

    public PlayerAttachment(Identifier id, Codec<T> codec, Supplier<T> defaults) {
        this.defaults = defaults;
        data = new WorldData<>(id, Codec.unboundedMap(UUIDUtil.STRING_CODEC, codec)
                .xmap(HashMap::new, map -> map), HashMap::new);
    }

    /** Read without creating a player record. */
    public Optional<T> find(MinecraftServer server, UUID id) {
        return Optional.ofNullable(data.get(server).get(id));
    }

    public T get(ServerPlayer player) {
        return get(player.level().getServer(), player.getUUID());
    }

    /** Create and mark dirty on first access. */
    public T get(MinecraftServer server, UUID id) {
        return data.get(server).computeIfAbsent(Objects.requireNonNull(id), ignored -> {
            T value = Objects.requireNonNull(defaults.get());
            markDirty(server);
            return value;
        });
    }

    public void set(MinecraftServer server, UUID id, T value) {
        data.get(server).put(Objects.requireNonNull(id), Objects.requireNonNull(value));
        markDirty(server);
    }

    public T update(MinecraftServer server, UUID id, UnaryOperator<T> change) {
        T value = change.apply(find(server, id).orElseGet(defaults));
        set(server, id, value);
        return value;
    }

    public boolean remove(MinecraftServer server, UUID id) {
        if (data.get(server).remove(id) == null) return false;
        markDirty(server);
        return true;
    }

    /** Required after in-place changes to mutable values. */
    public void markDirty(MinecraftServer server) {
        data.markDirty(server);
    }
}
