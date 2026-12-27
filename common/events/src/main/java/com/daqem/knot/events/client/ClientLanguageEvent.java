package com.daqem.knot.events.client;

import com.daqem.knot.api.Logger;
import com.daqem.knot.api.platform.Platform;
import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface ClientLanguageEvent {

    Gson GSON = new Gson();

    Event<Load> LOAD = EventFactory.createLoop(Load.class);

    interface Load {
        void onLoad(ResourceManager resourceManager, List<String> languageStack, Map<String, String> translations);
    }

    /**
     * Registers a listener that loads custom JSON translation overrides from {@code config/<modId>/lang/<lang>.json}.
     */
    static void registerConfigTranslations(String modId) {
        LOAD.register((resourceManager, languageStack, translations) -> {
            Path configDir = Platform.INFO.getConfigFolder().resolve(modId).resolve("lang");
            if (!Files.exists(configDir)) {
                try {
                    Files.createDirectories(configDir);
                } catch (IOException e) {
                    Logger.error("Failed to create {} lang config directory", modId, e);
                    return;
                }
            }

            for (String lang : languageStack) {
                Path langFile = configDir.resolve(lang + ".json");
                if (Files.exists(langFile)) {
                    try (Reader reader = Files.newBufferedReader(langFile)) {
                        JsonObject json = GSON.fromJson(reader, JsonObject.class);
                        if (json != null) {
                            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                                if (entry.getValue().isJsonPrimitive()) {
                                    translations.put(entry.getKey(), entry.getValue().getAsString());
                                }
                            }
                        }
                    } catch (Exception e) {
                        Logger.error("Failed to load translation file: {}", langFile, e);
                    }
                }
            }
        });
    }
}
