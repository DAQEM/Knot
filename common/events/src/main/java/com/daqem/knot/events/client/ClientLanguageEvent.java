package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;

import java.util.List;
import java.util.Map;

public interface ClientLanguageEvent {

    Event<LoadTranslations> LOAD_TRANSLATIONS = EventFactory.createLoop(LoadTranslations.class);

    interface LoadTranslations {
        void onLoadTranslations(List<String> languageCodes, Map<String, String> translations);
    }
}
