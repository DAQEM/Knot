package com.daqem.knot.events.server;

import net.minecraft.core.HolderLookup;
import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;

public interface ServerRecipeEvent {

    Event<Filter> FILTER = EventFactory.createLoop(Filter.class);

    interface Filter {
        /**
         * Called for each recipe loaded during {@code RecipeManager#apply}.
         * Call {@code remover.run()} to exclude this recipe from loading.
         */
        void onFilter(ResourceLocation id, JsonElement json, Runnable remover);
    }

    Event<ManagerCreated> RECIPE_MANAGER_CREATED = EventFactory.createLoop(ManagerCreated.class);

    interface ManagerCreated {
        void onManagerCreated(HolderLookup.Provider registries);
    }
}
