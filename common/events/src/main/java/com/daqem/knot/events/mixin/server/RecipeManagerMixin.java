package com.daqem.knot.events.mixin.server;

import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.daqem.knot.events.server.ServerRecipeEvent;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @ModifyExpressionValue(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;entrySet()Ljava/util/Set;",
                    remap = false
            )
    )
    private Set<Map.Entry<ResourceLocation, JsonElement>> knot$onFilterRecipes(Set<Map.Entry<ResourceLocation, JsonElement>> original) {
        Set<Map.Entry<ResourceLocation, JsonElement>> filtered = new LinkedHashSet<>(original.size());
        for (Map.Entry<ResourceLocation, JsonElement> entry : original) {
            AtomicBoolean removed = new AtomicBoolean(false);
            ServerRecipeEvent.FILTER.invoker().onFilter(entry.getKey(), entry.getValue(), () -> removed.set(true));
            if (!removed.get()) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void knot$onManagerCreated(HolderLookup.Provider registries, CallbackInfo ci) {
        ServerRecipeEvent.RECIPE_MANAGER_CREATED.invoker().onManagerCreated(registries);
    }
}
