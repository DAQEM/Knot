package com.daqem.knot.events.server;

import net.minecraft.core.RegistryAccess;
import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.server.players.PlayerList;

public interface ServerReloadEvent {

    Event<ReloadResources> RELOAD_RESOURCES = EventFactory.createLoop(ReloadResources.class);

    Event<RegistriesReady> REGISTRIES_READY = EventFactory.createLoop(RegistriesReady.class);

    interface RegistriesReady {
        void onRegistriesReady(RegistryAccess.Frozen registries);
    }

    interface ReloadResources {
        void onReloadResources(PlayerList playerList);
    }
}
