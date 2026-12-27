package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Recipe;

public interface ServerRecipeEvent {

    Event<Filter> FILTER = EventFactory.createEventResult(Filter.class);

    interface Filter {
        /**
         * Fired while constructing the server {@code RecipeMap}.
         * Return {@link EventResult#INTERRUPT_FALSE} to exclude the recipe.
         */
        EventResult shouldKeepRecipe(Holder.Reference<Recipe<?>> recipe);
    }
}
