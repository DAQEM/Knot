package com.daqem.knot.fabric.registry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class FabricKnotComponentsIngredient implements CustomIngredient {

    private final Ingredient base;
    private final DataComponentPatch components;

    public FabricKnotComponentsIngredient(Ingredient base, DataComponentPatch components) {
        this.base = base;
        this.components = components;
    }

    @Override
    public boolean test(@NotNull ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!base.test(stack)) return false;

        // Non-strict matching: check if the components in the patch match the stack
        DataComponentPatch.SplitResult split = components.split();
        for (TypedDataComponent<?> component : split.added()) {
            if (!stack.has(component.type()) || !Objects.equals(stack.get(component.type()), component.value())) {
                return false;
            }
        }
        for (DataComponentType<?> removedType : split.removed()) {
            if (stack.has(removedType)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull List<ItemStack> getMatchingStacks() {
        return Arrays.stream(base.getItems()).map(stack -> {
            ItemStack matching = stack.copy();
            matching.applyComponents(components);
            return matching;
        }).toList();
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public @NotNull CustomIngredientSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer implements CustomIngredientSerializer<FabricKnotComponentsIngredient> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("knot", "components");

        private static final MapCodec<FabricKnotComponentsIngredient> ALLOW_EMPTY_CODEC = createCodec(Ingredient.CODEC);
        private static final MapCodec<FabricKnotComponentsIngredient> DISALLOW_EMPTY_CODEC = createCodec(Ingredient.CODEC_NONEMPTY);

        private static MapCodec<FabricKnotComponentsIngredient> createCodec(Codec<Ingredient> ingredientCodec) {
            return RecordCodecBuilder.mapCodec(inst -> inst.group(
                    ingredientCodec.fieldOf("base").forGetter(i -> i.base),
                    DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(i -> i.components)
            ).apply(inst, FabricKnotComponentsIngredient::new));
        }

        private static final StreamCodec<RegistryFriendlyByteBuf, FabricKnotComponentsIngredient> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, i -> i.base,
                DataComponentPatch.STREAM_CODEC, i -> i.components,
                FabricKnotComponentsIngredient::new
        );

        @Override
        public @NotNull ResourceLocation getIdentifier() {
            return ID;
        }

        @Override
        public @NotNull MapCodec<FabricKnotComponentsIngredient> getCodec(boolean allowEmpty) {
            return allowEmpty ? ALLOW_EMPTY_CODEC : DISALLOW_EMPTY_CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, FabricKnotComponentsIngredient> getPacketCodec() {
            return STREAM_CODEC;
        }
    }
}