package com.daqem.knot.neoforge.registry.recipe;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

/**
 * Separated from {@link NeoForgeKnotComponentsIngredient} so calling these wrappers during
 * {@code Ingredient.<clinit>} does not eagerly initialize {@link NeoForgeKnotComponentsIngredient#CODEC}
 * before {@link Ingredient#CODEC} is assigned.
 */
public final class NeoForgeKnotComponentsIngredientCodecs {

    private static final String ID_STRING = "knot:components";
    private static final String TYPE_KEY = "neoforge:ingredient_type";

    private NeoForgeKnotComponentsIngredientCodecs() {
    }

    private static final class JsonCodecHolder {
        private static final Codec<NeoForgeKnotComponentsIngredient> JSON_CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf(TYPE_KEY)
                        .validate(type -> ID_STRING.equals(type)
                                ? DataResult.success(type)
                                : DataResult.error(() -> "Not a " + ID_STRING + " ingredient: " + type))
                        .forGetter(_ -> ID_STRING),
                Ingredient.CODEC.fieldOf("base").forGetter(NeoForgeKnotComponentsIngredient::base),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(NeoForgeKnotComponentsIngredient::components),
                // Forces DataGen to write "fabric:type": "knot:components" into the JSON while remaining optional on read
                Codec.STRING.optionalFieldOf("fabric:type").forGetter(_ -> Optional.of(ID_STRING))
        ).apply(inst, (_, base, components, _) -> new NeoForgeKnotComponentsIngredient(base, components)));
    }

    public static Codec<Ingredient> wrapCodec(Codec<Ingredient> original) {
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<Ingredient, T>> decode(DynamicOps<T> ops, T input) {
                MapLike<T> map = ops.getMap(input).result().orElse(null);
                if (map != null) {
                    T typeValue = map.get(TYPE_KEY);
                    if (typeValue != null && ID_STRING.equals(ops.getStringValue(typeValue).result().orElse(null))) {
                        return JsonCodecHolder.JSON_CODEC.decode(ops, input)
                                .map(pair -> pair.mapFirst(NeoForgeKnotComponentsIngredient::toVanilla));
                    }
                }
                return original.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(Ingredient input, DynamicOps<T> ops, T prefix) {
                if (input.isCustom() && input.getCustomIngredient() instanceof NeoForgeKnotComponentsIngredient knotIngredient) {
                    return JsonCodecHolder.JSON_CODEC.encode(knotIngredient, ops, prefix);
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
            public @NonNull Ingredient decode(@NonNull RegistryFriendlyByteBuf buf) {
                return original.decode(buf);
            }

            @Override
            public void encode(@NonNull RegistryFriendlyByteBuf buf, @NonNull Ingredient ingredient) {
                if (ingredient.isCustom() && ingredient.getCustomIngredient() instanceof NeoForgeKnotComponentsIngredient knotIngredient) {
                    original.encode(buf, knotIngredient.toSyncableIngredient());
                } else {
                    original.encode(buf, ingredient);
                }
            }
        };
    }

    public static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> wrapOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> original) {
        return new StreamCodec<>() {
            @Override
            public @NonNull Optional<Ingredient> decode(@NonNull RegistryFriendlyByteBuf buf) {
                return original.decode(buf);
            }

            @Override
            public void encode(@NonNull RegistryFriendlyByteBuf buf, @NonNull Optional<Ingredient> ingredient) {
                if (ingredient.isPresent() && ingredient.get().isCustom()
                        && ingredient.get().getCustomIngredient() instanceof NeoForgeKnotComponentsIngredient knotIngredient) {
                    original.encode(buf, Optional.of(knotIngredient.toSyncableIngredient()));
                } else {
                    original.encode(buf, ingredient);
                }
            }
        };
    }
}
