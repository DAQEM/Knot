package com.daqem.knot.networking;

import org.junit.jupiter.api.Test;

import static com.daqem.knot.networking.ChunkAssembly.*;
import static org.junit.jupiter.api.Assertions.*;

class ChunkAssemblyTest {
    private final ChunkAssembly assembly = new ChunkAssembly();
    private final Object a = new Object(), b = new Object();
    private final byte[] first = new byte[PART], last = {42};

    private void start(Object peer, int id) {
        assertNull(assembly.accept(peer, id, "test", PART + 1, 0, first, 0));
    }

    private byte[] finish(Object peer, int id) {
        return assembly.accept(peer, id, "test", PART + 1, 1, last, 1);
    }

    @Test void isolatedOrderedAndBounded() {
        start(a, 1);
        start(a, 2);
        start(a, 3);
        start(b, 1);
        assertNull(finish(a, 3));
        assembly.disconnect(a);
        assertNull(finish(a, 1));
        assertNull(finish(a, 2));
        assertEquals(42, finish(b, 1)[PART]);
        assertNull(finish(b, 1));
    }

    @Test void rejectsBadLengthsIndicesDuplicatesAndMixedChannels() {
        for (int length : new int[]{-1, 0, PART, LIMIT + 1, Integer.MAX_VALUE}) {
            assertNull(assembly.accept(a, 1, "test", length, 0, first, 0));
        }
        for (int index : new int[]{-1, 0, 2, Integer.MAX_VALUE}) {
            start(a, 1);
            assertNull(assembly.accept(a, 1, "test", PART + 1, index, first, 0));
            assertNull(finish(a, 1));
        }
        start(a, 1);
        assertNull(assembly.accept(a, 1, "other", PART + 1, 1, last, 0));
        assertNull(finish(a, 1));
        start(a, 1);
        assertNull(assembly.accept(a, 1, "test", PART + 1, 1, first, 0));
        assertNull(finish(a, 1));
        start(a, 1);
        assertNull(assembly.accept(a, 1, "test", PART + 2, 1, new byte[2], 0));
        assertNull(finish(a, 1));
    }

    @Test void budgetAndExpiry() {
        for (int i = 0; i < 8; i++) assembly.accept(new Object(), 1, "test", LIMIT, 0, first, 0);
        start(a, 1);
        assertNull(finish(a, 1));
        assembly.expire(TIMEOUT);
        start(a, 1);
        assertNotNull(finish(a, 1));
        start(a, 1);
        assertNull(assembly.accept(a, 1, "test", PART + 1, 1, last, TIMEOUT));
        start(a, 2);
        assembly.clear();
        assertNull(finish(a, 2));
    }
}
