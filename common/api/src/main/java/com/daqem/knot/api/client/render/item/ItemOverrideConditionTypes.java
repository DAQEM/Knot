package com.daqem.knot.api.client.render.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ItemOverrideConditionTypes {

    private static final Map<ResourceLocation, MapCodec<? extends ItemOverrideCondition>> CODECS = new HashMap<>();

    public static <T extends ItemOverrideCondition> MapCodec<T> register(ResourceLocation id, MapCodec<T> codec) {
        CODECS.put(id, codec);
        return codec;
    }

    public static final Codec<ItemOverrideCondition> CODEC = ResourceLocation.CODEC.partialDispatch(
            "type",
            condition -> DataResult.success(condition.getTypeId()),
            id -> {
                MapCodec<? extends ItemOverrideCondition> codec = CODECS.get(id);
                return codec == null ? DataResult.error(() -> "Unknown item override condition: " + id) : DataResult.success(codec.codec());
            }
    );

}
