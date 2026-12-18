package com.daqem.knot.neoforge.registry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class NeoForgeKnotComponentsIngredient implements ICustomIngredient {

    private final Ingredient base;
    private final DataComponentPatch components;

    public static final MapCodec<NeoForgeKnotComponentsIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("base").forGetter(i -> i.base),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(i -> i.components),
            // Forces DataGen to write "fabric:type": "knot:components" into the JSON while remaining optional on read
            Codec.STRING.optionalFieldOf("fabric:type").forGetter(ingredient -> Optional.of("knot:components"))
    ).apply(inst, (base, components, fabricType) -> new NeoForgeKnotComponentsIngredient(base, components)));

    public static final StreamCodec<RegistryFriendlyByteBuf, NeoForgeKnotComponentsIngredient> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, i -> i.base,
            DataComponentPatch.STREAM_CODEC, i -> i.components,
            NeoForgeKnotComponentsIngredient::new
    );

    public static final IngredientType<NeoForgeKnotComponentsIngredient> TYPE = new IngredientType<>(CODEC, STREAM_CODEC);

    public NeoForgeKnotComponentsIngredient(Ingredient base, DataComponentPatch components) {
        this.base = base;
        this.components = components;
    }

    public static Ingredient of(Ingredient base, DataComponentPatch components) {
        return new NeoForgeKnotComponentsIngredient(base, components).toVanilla();
    }

    public static Ingredient of(ItemLike item, DataComponentPatch components) {
        return of(Ingredient.of(item), components);
    }

    public static Ingredient of(TagKey<Item> tag, DataComponentPatch components) {
        return of(Ingredient.of(tag), components);
    }

    @Override
    public boolean test(@NotNull ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (!base.test(stack)) return false;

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
    public @NotNull Stream<ItemStack> getItems() {
        return Arrays.stream(base.getItems()).map(stack -> {
            ItemStack matching = stack.copy();
            matching.applyComponents(components);
            return matching;
        });
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return TYPE;
    }
}