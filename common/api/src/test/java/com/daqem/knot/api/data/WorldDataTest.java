package com.daqem.knot.api.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorldDataTest {
    @Test void cannotSaveOnlyTheValidSubsetOfAnAttachment() {
        var mapCodec = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT);
        var codec = WorldData.storedValue(mapCodec);
        var scores = Map.of(UUID.randomUUID(), 17);
        var tag = (CompoundTag) codec.encodeStart(NbtOps.INSTANCE, scores).getOrThrow();
        assertEquals(scores, codec.parse(NbtOps.INSTANCE, tag).getOrThrow());
        var values = tag.getCompound("value").orElseThrow();
        values.putString(UUID.randomUUID().toString(), "bad");
        // Vanilla's resultOrPartial would keep only the first UUID here.
        assertEquals(scores, mapCodec.parse(NbtOps.INSTANCE, values).resultOrPartial().orElseThrow());
        var corrupted = codec.parse(NbtOps.INSTANCE, tag);
        assertTrue(corrupted.error().isPresent());
        assertTrue(corrupted.resultOrPartial().isEmpty());
    }

    @Test void rejectsAmbiguousOrEscapingFiles() {
        for (String id : new String[]{"test:../file", "test:a/../file", "test:/file", "test:a//file", ".:file"}) {
            assertThrows(IllegalArgumentException.class, () -> new WorldData<>(Identifier.parse(id), Codec.INT, () -> 0));
        }
        assertDoesNotThrow(() -> new WorldData<>(Identifier.parse("test:records/v1"), Codec.INT, () -> 0));
    }
}
