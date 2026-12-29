package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.server.level.ServerPlayer;

public interface ServerDataSyncEvent {

    /**
     * Fired once per player when server data should be sent to that player's client:
     * while the player joins, and for every online player after a successful resource reload.
     */
    Event<SyncPlayer> SYNC_PLAYER = EventFactory.createLoop(SyncPlayer.class);

    interface SyncPlayer {
        /**
         * Runs on the server thread right before tags and recipes are sent. The player is in the play
         * phase and can receive payloads, and the server resource manager is up to date.
         * On join this fires during the same login as {@code PlayerEvent.PLAYER_JOIN}. The order of
         * the two differs between loaders, so do not depend on it.
         *
         * @param player the player that needs the data
         * @param joined true while the player joins, false after a resource reload
         */
        void onSyncPlayer(ServerPlayer player, boolean joined);
    }
}
