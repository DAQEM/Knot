package com.daqem.knot.client.render.item;

import com.daqem.knot.KnotMod;
import com.daqem.knot.api.client.render.item.ItemOverride;
import com.daqem.knot.api.client.render.item.ItemOverrideCondition;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ItemOverrideManager extends SimplePreparableReloadListener<List<ItemOverride>> {

    private final Map<Item, List<ItemOverride>> overrides = new ConcurrentHashMap<>();

    /**
     * The context of the model lookup that is in progress. The game only passes it along when the model is rendered.
     */
    private static ItemDisplayContext displayContext = ItemDisplayContext.NONE;

    public static ItemDisplayContext getDisplayContext() {
        return displayContext;
    }

    public static <T> T withDisplayContext(ItemDisplayContext context, Supplier<T> lookup) {
        ItemDisplayContext previous = displayContext;
        displayContext = context;
        try {
            return lookup.get();
        } finally {
            displayContext = previous;
        }
    }

    /**
     * Finds the models used by the overrides in the given resources. Models are baked before the overrides are applied.
     */
    public static Set<ResourceLocation> findModels(ResourceManager resourceManager) {
        Set<ResourceLocation> models = new LinkedHashSet<>();
        // Invalid overrides are reported when the overrides themselves are loaded.
        load(resourceManager, (location, exception) -> {
        }).forEach(override -> models.add(override.model()));
        return models;
    }

    private static List<ItemOverride> load(ResourceManager resourceManager, BiConsumer<ResourceLocation, Exception> errorHandler) {
        List<ItemOverride> parsedOverrides = new ArrayList<>();
        Map<ResourceLocation, Resource> resourceMap = resourceManager.listResources("knot/item_overrides",
                (resourceLocation) -> resourceLocation.getPath().endsWith(".json"));

        for (Map.Entry<ResourceLocation, Resource> entry : resourceMap.entrySet()) {
            ResourceLocation location = entry.getKey();
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                JsonElement jsonElement = GsonHelper.parse(reader);
                ItemOverride override = ItemOverride.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(false, error -> {
                });
                parsedOverrides.add(override);
            } catch (Exception e) {
                errorHandler.accept(location, e);
            }
        }
        return parsedOverrides;
    }

    @Override
    protected @NotNull List<ItemOverride> prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        return load(resourceManager, (location, exception) ->
                KnotMod.API.error("Parsing error loading item override {}", location, exception));
    }

    @Override
    protected void apply(@NotNull List<ItemOverride> parsedOverrides, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profilerFiller) {
        this.overrides.clear();

        for (ItemOverride override : parsedOverrides) {
            for (Holder<Item> itemHolder : override.items()) {
                this.overrides.computeIfAbsent(itemHolder.value(), k -> new ArrayList<>()).add(override);
            }
        }

        this.overrides.values().forEach(list -> list.sort(Comparator.comparingInt(ItemOverride::priority).reversed()));

        KnotMod.API.info("Loaded {} item overrides", parsedOverrides.size());
    }

    @Nullable
    public ResourceLocation getOverrideModel(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
        List<ItemOverride> itemOverrides = this.overrides.get(stack.getItem());

        if (itemOverrides != null) {
            for (ItemOverride override : itemOverrides) {
                boolean match = true;
                for (ItemOverrideCondition condition : override.conditions()) {
                    if (!condition.test(stack, level, entity, seed, displayContext)) {
                        match = false;
                        break;
                    }
                }

                if (match) {
                    return override.model();
                }
            }
        }

        return null;
    }
}
