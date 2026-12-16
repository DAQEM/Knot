package com.daqem.knot.events.common.entity.player;

import org.jetbrains.annotations.ApiStatus;

/**
 * Connects the movement hook in the player class with the server player, which doesn't have that method in this version.
 */
@ApiStatus.Internal
public interface MovementTracker {

    void knot$trackMovement(double movedX, double movedY, double movedZ);
}
