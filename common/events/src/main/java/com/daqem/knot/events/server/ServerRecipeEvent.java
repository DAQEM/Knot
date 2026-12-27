package com.daqem.knot.events.server;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;

public interface ServerRecipeEvent {

    Event<Filter> FILTER = EventFactory.createEventResult(Filter.class);

    interface Filter {
        /**
         * Fired while preparing recipes in {@code RecipeManager}.
         * Return {@link EventResult#INTERRUPT_FALSE} to exclude the recipe.
         */
        EventResult shouldKeepRecipe(Identifier id, Recipe<?> recipe);
    }
}
