package com.daqem.knot.networking;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** One instance per direction, confined to its receiving game thread. Play connections are ordered. */
final class ChunkAssembly {
    static final int PART = 24 * 1024;
    static final int LIMIT = 8 * 1024 * 1024;
    static final long TIMEOUT = TimeUnit.SECONDS.toNanos(30);
    private static final int MAX_RESERVED = 64 * 1024 * 1024;
    private final Map<Key, Pending> pending = new HashMap<>();
    private int reserved;

    private record Key(Object peer, long sequence) {}

    private static final class Pending {
        final String channel;
        final int length;
        final long started;
        final byte[][] parts;
        int next;

        Pending(String channel, int length, long started) {
            this.channel = channel;
            this.length = length;
            this.started = started;
            parts = new byte[Math.ceilDiv(length, PART)][];
        }
    }

    byte[] accept(Object peer, long sequence, String channel, int length, int index, byte[] bytes, long now) {
        expire(now);
        var key = new Key(peer, sequence);
        var transfer = pending.get(key);
        if (length <= PART || length > LIMIT || index < 0 || index >= Math.ceilDiv(length, PART)
                || bytes.length != Math.min(PART, length - index * PART)
                || index != (transfer == null ? 0 : transfer.next)
                || transfer != null && (length != transfer.length || !channel.equals(transfer.channel))) {
            if (transfer != null) reserved -= pending.remove(key).length;
            return null;
        }
        if (transfer == null) {
            if (length > MAX_RESERVED - reserved || pending.size() >= 128 ||
                    pending.keySet().stream().filter(k -> k.peer == peer).count() >= 2) return null;
            transfer = new Pending(channel, length, now);
            pending.put(key, transfer);
            reserved += length;
        }
        transfer.parts[transfer.next++] = bytes;
        if (transfer.next != transfer.parts.length) return null;
        reserved -= pending.remove(key).length;
        byte[] result = new byte[length];
        for (int i = 0; i < transfer.parts.length; i++) {
            System.arraycopy(transfer.parts[i], 0, result, i * PART, transfer.parts[i].length);
        }
        return result;
    }

    void discard(Object peer, long sequence) {
        var transfer = pending.remove(new Key(peer, sequence));
        if (transfer != null) reserved -= transfer.length;
    }

    void expire(long now) {
        if (pending.isEmpty()) return;
        removeIf((key, transfer) -> now - transfer.started >= TIMEOUT);
    }

    void disconnect(Object peer) {
        removeIf((key, transfer) -> key.peer == peer);
    }

    void clear() {
        pending.clear();
        reserved = 0;
    }

    private void removeIf(java.util.function.BiPredicate<Key, Pending> remove) {
        pending.entrySet().removeIf(entry -> {
            if (!remove.test(entry.getKey(), entry.getValue())) return false;
            reserved -= entry.getValue().length;
            return true;
        });
    }
}
