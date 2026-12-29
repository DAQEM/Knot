package com.daqem.knot.api.data;

import com.daqem.knot.api.mixin.SavedDataStorageAccessor;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Declare one key per id. Values live in the server's world-wide SavedDataStorage.
 * Access only on the server thread. Prefer immutable values, or call markDirty after in-place edits.
 */
public final class WorldData<T> {
    private final SavedDataType<Entry<T>> type;

    public WorldData(Identifier id, Codec<T> codec, Supplier<T> defaults) {
        if (id.getNamespace().isBlank() || id.getNamespace().equals(".") ||
                java.util.Arrays.stream(id.getPath().split("/", -1)).anyMatch(WorldData::invalidSegment))
            throw new IllegalArgumentException("Invalid SavedData path " + id);
        // Vanilla accepts partial results. A partial map could silently lose offline players on save.
        Codec<Entry<T>> wrapped = codec.fieldOf("value").codec().xmap(value -> new Entry<>(this, value), entry -> entry.value)
                .mapResult(new Codec.ResultFunction<>() {
                    @Override
                    public <A> DataResult<Pair<Entry<T>, A>> apply(
                            DynamicOps<A> ops, A input,
                            DataResult<Pair<Entry<T>, A>> result) {
                        return result.error().isPresent() ? DataResult.error(() -> result.error().orElseThrow().message()) : result;
                    }

                    @Override
                    public <A> DataResult<A> coApply(DynamicOps<A> ops, Entry<T> input, DataResult<A> result) {
                        return result;
                    }
                });
        type = new SavedDataType<>(id, () -> new Entry<>(this, defaults.get()), wrapped, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    }

    private static boolean invalidSegment(String segment) {
        return segment.isEmpty() || segment.equals(".") || segment.equals("..");
    }

    private Entry<T> entry(MinecraftServer server) {
        if (!server.isSameThread()) throw new IllegalStateException("Expected the server thread");
        var storage = server.getDataStorage();
        // Minecraft sets isStopped before firing stopping/quit callbacks and performing the final save.
        if (((SavedDataStorageAccessor) storage).knot$isClosed()) throw new IllegalStateException("World storage closed");
        var entry = storage.get(type);
        if (entry == null) {
            // get returns null for both missing and unreadable files. Never overwrite the latter.
            var file = type.id().withSuffix(".dat").resolveAgainst(server.getWorldPath(LevelResource.DATA));
            if (!Files.notExists(file)) throw new IllegalStateException("Unreadable SavedData " + file);
            entry = storage.computeIfAbsent(type);
        }
        if (entry.owner != this) throw new IllegalStateException("Duplicate SavedData key " + type.id());
        return entry;
    }

    public T get(MinecraftServer server) {
        return entry(server).value;
    }

    public void set(MinecraftServer server, T value) {
        var entry = entry(server);
        entry.value = Objects.requireNonNull(value);
        entry.setDirty();
    }

    public T update(MinecraftServer server, UnaryOperator<T> change) {
        T updated = change.apply(get(server));
        set(server, updated);
        return updated;
    }

    public void markDirty(MinecraftServer server) {
        entry(server).setDirty();
    }

    public boolean isDirty(MinecraftServer server) {
        return entry(server).isDirty();
    }

    private static final class Entry<T> extends SavedData {
        private final WorldData<T> owner;
        private T value;

        private Entry(WorldData<T> owner, T value) {
            this.owner = owner;
            this.value = Objects.requireNonNull(value);
        }
    }
}
