package com.daqem.knot.events.client;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import net.minecraft.world.item.crafting.RecipeManager;

public interface ClientRecipeEvent {

    Event<Update> UPDATE = EventFactory.createLoop(Update.class);

    interface Update {
        /**
         * Fired on the client when the server sends an updated recipe book.
         */
        void onRecipeUpdate(RecipeManager recipeManager);
    }
}