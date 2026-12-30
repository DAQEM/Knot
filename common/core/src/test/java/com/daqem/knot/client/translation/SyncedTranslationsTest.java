package com.daqem.knot.client.translation;

import com.daqem.knot.translation.ClientboundTranslationsPayload;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class SyncedTranslationsTest {

    private static final Identifier BOOK = Identifier.fromNamespaceAndPath("knot_test", "book");
    private static final Identifier OTHER = Identifier.fromNamespaceAndPath("knot_test", "other");

    @AfterEach
    void reset() {
        SyncedTranslations.reset();
    }

    @Test
    void assemblesPartsAndReportsChanges() {
        assertFalse(SyncedTranslations.receive(new ClientboundTranslationsPayload(BOOK, true, false, Map.of("en_us", Map.of("a", "A")))));
        assertFalse(SyncedTranslations.has("a"), "Nothing applies before the last part");
        assertTrue(SyncedTranslations.receive(new ClientboundTranslationsPayload(BOOK, false, true, Map.of("en_us", Map.of("b", "B")))));
        assertEquals(Map.of("en_us", Map.of("a", "A", "b", "B")), SyncedTranslations.get(BOOK));
        assertTrue(SyncedTranslations.has("b"));

        assertFalse(SyncedTranslations.receive(new ClientboundTranslationsPayload(BOOK, true, true, Map.of("en_us", Map.of("a", "A", "b", "B")))),
                "The same translations again need no language reload");
        assertTrue(SyncedTranslations.receive(new ClientboundTranslationsPayload(BOOK, true, true, Map.of())));
        assertFalse(SyncedTranslations.has("a"), "An empty send clears the source");
    }

    @Test
    void ignoresPartsWithoutAStart() {
        assertFalse(SyncedTranslations.receive(new ClientboundTranslationsPayload(BOOK, false, true, Map.of("en_us", Map.of("a", "A")))));
        assertFalse(SyncedTranslations.has("a"));
    }

    @Test
    void serverTextsSitBelowResourcePacksForTheDefaultLanguageOnly() {
        Map<String, String> translations = new HashMap<>(Map.of("a", "pack A", "b", "pack B"));
        Map<Identifier, Map<String, Map<String, String>>> sources = new TreeMap<>(Map.of(
                BOOK, Map.of("en_us", Map.of("a", "book A", "c", "book C"), "de_de", Map.of("b", "Buch B")),
                OTHER, Map.of("en_us", Map.of("d", "other D"))));
        SyncedTranslations.apply(List.of("en_us", "de_de"), translations, sources);
        assertEquals(Map.of("a", "pack A", "b", "Buch B", "c", "book C", "d", "other D"), translations);
    }
}
