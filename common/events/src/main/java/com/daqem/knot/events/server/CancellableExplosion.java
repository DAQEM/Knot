package com.daqem.knot.events.server;

import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by every explosion. The game creates and runs an explosion in one place and sends it to the players in
 * another, so the explosion has to carry along that {@link ServerExplosionEvent#PRE} canceled it.
 */
@ApiStatus.Internal
public interface CancellableExplosion {

    void knot$cancel();

    boolean knot$isCanceled();
}
