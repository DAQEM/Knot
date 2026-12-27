package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.server.players.PlayerList;

public interface ServerReloadEvent {

    Event<ReloadResources> RELOAD_RESOURCES = EventFactory.createLoop(ReloadResources.class);

    interface ReloadResources {
        void onReloadResources(PlayerList playerList);
    }
}
