package com.daqem.knot.neoforge.registry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Separated from {@link NeoForgeKnotComponentsIngredient} so calling these wrappers during
 * {@code Ingredient.<clinit>} does not eagerly initialize {@link NeoForgeKnotComponentsIngredient#CODEC}
 * before {@link Ingredient#CODEC} is assigned.
 */
public final class NeoForgeKnotComponentsIngredientCodecs {

    private static final String ID_STRING = "knot:components";
    private static final String TYPE_KEY = "type";

    private NeoForgeKnotComponentsIngredientCodecs() {
    }

    private static final class JsonCodecHolder {
        private static final MapCodec<NeoForgeKnotComponentsIngredient> JSON_MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Codec.STRING.fieldOf(TYPE_KEY)
                        .validate(type -> ID_STRING.equals(type)
                                ? DataResult.success(type)
                                : DataResult.error(() -> "Not a " + ID_STRING + " ingredient: " + type))
                        .forGetter(ingredient -> ID_STRING),
                Ingredient.CODEC.fieldOf("base").forGetter(NeoForgeKnotComponentsIngredient::base),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(NeoForgeKnotComponentsIngredient::components),
                // Forces DataGen to write "fabric:type": "knot:components" into the JSON while remaining optional on read
                Codec.STRING.optionalFieldOf("fabric:type").forGetter(ingredient -> Optional.of(ID_STRING))
        ).apply(inst, (type, base, components, fabricType) -> new NeoForgeKnotComponentsIngredient(base, components)));
    }

    public static MapCodec<Ingredient> wrapMapCodec(MapCodec<Ingredient> original) {
        return new MapCodec<>() {
            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return Stream.concat(original.keys(ops), JsonCodecHolder.JSON_MAP_CODEC.keys(ops)).distinct();
            }

            @Override
            public <T> DataResult<Ingredient> decode(DynamicOps<T> ops, MapLike<T> input) {
                T typeValue = input.get(TYPE_KEY);
                if (typeValue != null && ID_STRING.equals(ops.getStringValue(typeValue).result().orElse(null))) {
                    return JsonCodecHolder.JSON_MAP_CODEC.decode(ops, input)
                            .map(NeoForgeKnotComponentsIngredient::toVanilla);
                }
                return original.decode(ops, input);
            }

            @Override
            public <T> RecordBuilder<T> encode(Ingredient input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                if (input.isCustom() && input.getCustomIngredient() instanceof NeoForgeKnotComponentsIngredient knotIngredient) {
                    return JsonCodecHolder.JSON_MAP_CODEC.encode(knotIngredient, ops, prefix);
                }
                return original.encode(input, ops, prefix);
            }

            @Override
            public String toString() {
                return "KnotComponentsIngredientWrapper[" + original + "]";
            }
        };
    }

    public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> wrapStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Ingredient> original) {
        return new StreamCodec<>() {
            @Override
            public @NotNull Ingredient decode(@NotNull RegistryFriendlyByteBuf buf) {
                return original.decode(buf);
            }

            @Override
            public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull Ingredient ingredient) {
                if (ingredient.isCustom() && ingredient.getCustomIngredient() instanceof NeoForgeKnotComponentsIngredient knotIngredient) {
                    original.encode(buf, knotIngredient.toSyncableIngredient());
                } else {
                    original.encode(buf, ingredient);
                }
            }
        };
    }
}
