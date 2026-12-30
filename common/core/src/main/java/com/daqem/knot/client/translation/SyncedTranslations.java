package com.daqem.knot.client.translation;

import com.daqem.knot.Knot;
import com.daqem.knot.networking.ClientboundContext;
import com.daqem.knot.translation.ClientboundTranslationsPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The translations the server sent (see {@link com.daqem.knot.translation.ServerTranslations}) on the client.
 * They are added to the client language while it loads. For the default language ({@code en_us}, the first in the
 * language stack) resource packs win, so a client-side resource pack can still override the server's English text;
 * for the selected language the server's text wins over the English fallback of resource packs. Everything is
 * dropped when the player leaves the server.
 */
public final class SyncedTranslations {

    /** Source to language code to key to text, sorted by source so overlapping keys resolve the same every time. */
    private static Map<Identifier, Map<String, Map<String, String>>> active = new TreeMap<>();
    private static final Map<Identifier, Map<String, Map<String, String>>> incoming = new HashMap<>();

    private SyncedTranslations() {
    }

    /** Hooks into language loading and disconnects. Called by Knot. */
    public static void init() {
        Knot.Events.Client.LANGUAGE_LOAD.register((resourceManager, languageStack, translations) -> apply(languageStack, translations, active));
        Knot.Events.Client.PLAYER_QUIT.register(player -> {
            incoming.clear();
            if (!active.isEmpty()) {
                active = new TreeMap<>();
                reloadLanguage();
            }
        });
    }

    public static void handle(ClientboundTranslationsPayload payload, ClientboundContext context) {
        Minecraft.getInstance().execute(() -> {
            if (receive(payload)) {
                reloadLanguage();
            }
        });
    }

    /** Collects a part. Returns true when the last part completed a source that differs from what the client had. */
    static boolean receive(ClientboundTranslationsPayload payload) {
        Identifier source = payload.source();
        if (payload.first()) {
            incoming.put(source, new HashMap<>());
        }
        Map<String, Map<String, String>> parts = incoming.get(source);
        if (parts == null) {
            // A part without the first one: the start was lost, wait for the next complete send.
            return false;
        }
        payload.languages().forEach((code, entries) -> parts.computeIfAbsent(code, ignored -> new HashMap<>()).putAll(entries));
        if (!payload.last()) {
            return false;
        }
        incoming.remove(source);
        Map<String, Map<String, String>> previous = active.getOrDefault(source, Map.of());
        if (parts.equals(previous)) {
            return false;
        }
        Map<Identifier, Map<String, Map<String, String>>> updated = new TreeMap<>(active);
        if (parts.isEmpty()) {
            updated.remove(source);
        } else {
            updated.put(source, parts);
        }
        active = updated;
        return true;
    }

    static void apply(List<String> languageStack, Map<String, String> translations,
                      Map<Identifier, Map<String, Map<String, String>>> sources) {
        for (int i = 0; i < languageStack.size(); i++) {
            String code = languageStack.get(i);
            for (Map<String, Map<String, String>> source : sources.values()) {
                Map<String, String> entries = source.get(code);
                if (entries == null) {
                    continue;
                }
                if (i == 0) {
                    entries.forEach(translations::putIfAbsent);
                } else {
                    translations.putAll(entries);
                }
            }
        }
    }

    /** Whether the server sent a translation for {@code key} in any language. */
    public static boolean has(String key) {
        for (Map<String, Map<String, String>> source : active.values()) {
            for (Map<String, String> entries : source.values()) {
                if (entries.containsKey(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What the server sent for a source: language code to key to text. Empty when it sent nothing. */
    public static Map<String, Map<String, String>> get(Identifier source) {
        return active.getOrDefault(source, Map.of());
    }

    static void reset() {
        incoming.clear();
        active = new TreeMap<>();
    }

    private static void reloadLanguage() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> minecraft.getLanguageManager().onResourceManagerReload(minecraft.getResourceManager()));
    }
}
