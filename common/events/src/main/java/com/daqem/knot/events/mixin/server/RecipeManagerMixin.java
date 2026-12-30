package com.daqem.knot.events.mixin.server;

import com.daqem.knot.events.server.ServerRecipeEvent;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    // Other mods can replace the recipe loop, and apply also iterates a map keyed by recipe type.
    @ModifyVariable(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Map<ResourceLocation, JsonElement> knot$onFilterRecipes(Map<ResourceLocation, JsonElement> original) {
        Map<ResourceLocation, JsonElement> filtered = original;
        for (Map.Entry<ResourceLocation, JsonElement> entry : original.entrySet()) {
            AtomicBoolean removed = new AtomicBoolean(false);
            ServerRecipeEvent.FILTER.invoker().onFilter(entry.getKey(), entry.getValue(), () -> removed.set(true));
            if (removed.get()) {
                if (filtered == original) {
                    filtered = new LinkedHashMap<>(original);
                }
                filtered.remove(entry.getKey());
            }
        }
        return filtered;
    }
}
