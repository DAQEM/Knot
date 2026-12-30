package com.daqem.knot.translation;

import com.daqem.knot.Knot;
import com.daqem.knot.api.Logger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Translations the server owns and sends to its players' clients, for example texts that come with a data pack.
 * Clients add them to their language (see {@code com.daqem.knot.client.translation.SyncedTranslations}), so a
 * server-only pack can still translate what it shows.
 * <p>
 * Register a source once during common initialization. Knot sends every source to each player when the player
 * joins and after every resource reload ({@code Knot.Events.Server.DATA_SYNC}), but only when the player's client
 * does not have that version yet. Call {@link #refresh(MinecraftServer)} when a source changes outside a reload.
 * Clients without Knot are skipped. Use these methods on the server thread.
 */
public final class ServerTranslations {

    /** Rough encoded size per payload, well below the single packet limit, so no split channel is needed. */
    static final int PART_BYTES = 512 * 1024;
    private static final int LANGUAGE_CODE = 64;

    private record Source(Supplier<Map<String, Map<String, String>>> supplier, Snapshot[] last) {}

    /** The supplier's map as last read, and the immutable copy Knot sends and compares. */
    private record Snapshot(Map<String, Map<String, String>> read, Map<String, Map<String, String>> copy) {}

    private static final Map<Identifier, Source> SOURCES = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<Identifier, Map<String, Map<String, String>>>> SENT = new HashMap<>();

    private ServerTranslations() {
    }

    /** Hooks into join, reload, logout and server stop. Called by Knot. */
    public static void init() {
        Knot.NETWORKING.registerClientbound(ClientboundTranslationsPayload.TYPE, ClientboundTranslationsPayload.STREAM_CODEC,
                () -> com.daqem.knot.client.translation.SyncedTranslations::handle);
        Knot.Events.Server.DATA_SYNC.register((player, joined) -> sync(player));
        Knot.Events.Player.PLAYER_QUIT.register(player -> SENT.remove(player.getUUID()));
        Knot.Events.Server.LIFECYCLE_STOPPED.register(server -> SENT.clear());
    }

    /**
     * Adds a source of translations: language code (such as {@code en_us}) to translation key to text. The supplier
     * is read on the server thread whenever Knot syncs. Return an immutable map, or a new map once the
     * translations change; Knot compares what it reads with what each player already has. Keys and texts longer
     * than 32767 characters are skipped.
     */
    public static void register(Identifier source, Supplier<Map<String, Map<String, String>>> translations) {
        Objects.requireNonNull(translations, "translations");
        if (SOURCES.putIfAbsent(source, new Source(translations, new Snapshot[1])) != null) {
            throw new IllegalArgumentException("Duplicate translation source " + source);
        }
    }

    /** Sends every source the player's client does not have in its current version. */
    public static void sync(ServerPlayer player) {
        if (!Knot.NETWORKING.canSendToPlayer(player, ClientboundTranslationsPayload.TYPE)) {
            return;
        }
        Map<Identifier, Map<String, Map<String, String>>> sent = SENT.computeIfAbsent(player.getUUID(), ignored -> new HashMap<>());
        SOURCES.forEach((id, source) -> {
            Map<String, Map<String, String>> current = current(id, source);
            Map<String, Map<String, String>> previous = sent.get(id);
            if (previous == current || previous == null && current.isEmpty()) {
                return;
            }
            sent.put(id, current);
            for (ClientboundTranslationsPayload payload : payloads(id, current)) {
                Knot.NETWORKING.sendToPlayer(player, payload);
            }
        });
    }

    /** Re-reads every source and sends what changed to all online players, for changes outside a reload. */
    public static void refresh(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sync(player);
        }
    }

    /** The current translations of a source, as Knot last read them; empty for an unknown source. */
    public static Map<String, Map<String, String>> get(Identifier source) {
        Source entry = SOURCES.get(source);
        return entry == null ? Map.of() : current(source, entry);
    }

    private static Map<String, Map<String, String>> current(Identifier id, Source source) {
        Map<String, Map<String, String>> read;
        try {
            read = source.supplier().get();
        } catch (RuntimeException e) {
            Logger.error("Translation source {} failed", id, e);
            read = null;
        }
        Snapshot last = source.last()[0];
        if (read == null) {
            return last == null ? Map.of() : last.copy();
        }
        // The same map, or an equal one, keeps the old copy, so players that have it are not sent it again.
        if (last == null || last.read() != read && !last.copy().equals(read)) {
            last = new Snapshot(read, copy(read));
        } else if (last.read() != read) {
            last = new Snapshot(read, last.copy());
        }
        source.last()[0] = last;
        return last.copy();
    }

    static Map<String, Map<String, String>> copy(Map<String, Map<String, String>> languages) {
        Map<String, Map<String, String>> copy = new TreeMap<>();
        languages.forEach((code, entries) -> {
            if (code != null && entries != null && !entries.isEmpty()) {
                copy.put(code, Collections.unmodifiableMap(new TreeMap<>(entries)));
            }
        });
        return Collections.unmodifiableMap(copy);
    }

    /** The parts a source is sent in. Always at least one, so an empty source clears what the client had. */
    static List<ClientboundTranslationsPayload> payloads(Identifier source, Map<String, Map<String, String>> languages) {
        List<ClientboundTranslationsPayload> payloads = new ArrayList<>();
        Map<String, Map<String, String>> part = new HashMap<>();
        int bytes = 0;
        for (var language : languages.entrySet()) {
            String code = language.getKey();
            if (code.length() > LANGUAGE_CODE) {
                Logger.warn("Translation source {} has an invalid language code {}", source, code);
                continue;
            }
            for (var entry : language.getValue().entrySet()) {
                String key = entry.getKey();
                String text = entry.getValue();
                if (key == null || text == null) {
                    continue;
                }
                if (key.length() > ClientboundTranslationsPayload.MAX_TEXT || text.length() > ClientboundTranslationsPayload.MAX_TEXT) {
                    Logger.warn("Translation {} ({}) of {} is too long to send", key, code, source);
                    continue;
                }
                int size = utf8(key) + utf8(text) + 8;
                if (bytes > 0 && bytes + size > PART_BYTES) {
                    payloads.add(new ClientboundTranslationsPayload(source, payloads.isEmpty(), false, part));
                    part = new HashMap<>();
                    bytes = 0;
                }
                part.computeIfAbsent(code, ignored -> new HashMap<>()).put(key, text);
                bytes += size;
            }
        }
        payloads.add(new ClientboundTranslationsPayload(source, payloads.isEmpty(), true, part));
        return payloads;
    }

    private static int utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8).length;
    }
}
