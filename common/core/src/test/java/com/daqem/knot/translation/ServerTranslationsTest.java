package com.daqem.knot.translation;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ServerTranslationsTest {

    private static final Identifier SOURCE = Identifier.fromNamespaceAndPath("knot_test", "book");

    private static int entries(List<ClientboundTranslationsPayload> payloads) {
        return payloads.stream().mapToInt(p -> p.languages().values().stream().mapToInt(Map::size).sum()).sum();
    }

    @Test
    void splitsLargeSourcesIntoParts() {
        Map<String, String> english = new HashMap<>();
        String text = "x".repeat(500);
        for (int i = 0; i < 2500; i++) {
            english.put("key." + i, text);
        }
        List<ClientboundTranslationsPayload> payloads = ServerTranslations.payloads(SOURCE, Map.of("en_us", english, "de_de", Map.of("key.1", "Text")));
        assertEquals(3, payloads.size(), "About 1.25 MB of text in parts of 512 KiB");
        assertTrue(payloads.getFirst().first() && !payloads.getFirst().last());
        assertTrue(payloads.getLast().last() && !payloads.getLast().first());
        assertFalse(payloads.get(1).first() || payloads.get(1).last());
        assertTrue(payloads.stream().allMatch(p -> p.source().equals(SOURCE)));
        assertEquals(2501, entries(payloads));
    }

    @Test
    void emptySourcesSendOneClearingPart() {
        List<ClientboundTranslationsPayload> payloads = ServerTranslations.payloads(SOURCE, Map.of());
        assertEquals(1, payloads.size());
        assertTrue(payloads.getFirst().first() && payloads.getFirst().last());
        assertTrue(payloads.getFirst().languages().isEmpty());
    }

    @Test
    void skipsTextsTooLongToSend() {
        Map<String, String> english = Map.of("short", "ok", "long", "x".repeat(ClientboundTranslationsPayload.MAX_TEXT + 1));
        List<ClientboundTranslationsPayload> payloads = ServerTranslations.payloads(SOURCE, Map.of("en_us", english));
        assertEquals(Map.of("en_us", Map.of("short", "ok")), payloads.getFirst().languages());
    }

    @Test
    void copiesAreSortedImmutableAndDropEmptyLanguages() {
        Map<String, Map<String, String>> languages = new HashMap<>();
        languages.put("en_us", new HashMap<>(Map.of("b", "2", "a", "1")));
        languages.put("de_de", Map.of());
        var copy = ServerTranslations.copy(languages);
        assertEquals(Map.of("en_us", Map.of("a", "1", "b", "2")), copy);
        assertThrows(UnsupportedOperationException.class, () -> copy.get("en_us").put("c", "3"));
        languages.get("en_us").put("c", "3");
        assertEquals(2, copy.get("en_us").size(), "Later changes to the source map do not leak into the copy");
    }
}
