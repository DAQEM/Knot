package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

import java.util.List;

public interface ServerReloadEvent {

    Event<SyncPlayers> SYNC_PLAYERS = EventFactory.createLoop(SyncPlayers.class);

    interface SyncPlayers {
        /**
         * Fired after server resources are reloaded in {@link PlayerList#reloadResources()}.
         */
        void onSyncPlayers(PlayerList playerList, List<ServerPlayer> players);
    }
}
