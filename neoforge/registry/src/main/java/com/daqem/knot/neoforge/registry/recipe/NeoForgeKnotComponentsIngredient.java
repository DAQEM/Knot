package com.daqem.knot.neoforge.registry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class NeoForgeKnotComponentsIngredient implements ICustomIngredient {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("knot", "components");

    private final Ingredient base;
    private final DataComponentPatch components;

    public static final MapCodec<NeoForgeKnotComponentsIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("base").forGetter(i -> i.base),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(i -> i.components),
            // Forces DataGen to write "fabric:type": "knot:components" into the JSON while remaining optional on read
            Codec.STRING.optionalFieldOf("fabric:type").forGetter(ingredient -> Optional.of(ID.toString()))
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

    public Ingredient base() {
        return base;
    }

    public DataComponentPatch components() {
        return components;
    }

    /**
     * Converts this ingredient to NeoForge's built-in {@link DataComponentIngredient} (or a simple stack-list ingredient
     * if removed components are present) for network syncing so {@code knot:components} does not need to be registered
     * in the synced {@code neoforge:ingredient_serializer} registry.
     */
    public Ingredient toSyncableIngredient() {
        DataComponentPatch.SplitResult split = components.split();
        if (split.removed().isEmpty()) {
            HolderSet<Item> items = extractItemSet();
            if (items != null) {
                DataComponentPredicate.Builder builder = DataComponentPredicate.builder();
                for (TypedDataComponent<?> added : split.added()) {
                    expectComponent(builder, added);
                }
                return new DataComponentIngredient(items, builder.build(), false).toVanilla();
            }
        }
        return Ingredient.of(getItems());
    }

    private HolderSet<Item> extractItemSet() {
        if (!base.isCustom()) {
            Ingredient.Value[] values = base.getValues();
            if (values.length == 1 && values[0] instanceof Ingredient.TagValue tagValue) {
                return BuiltInRegistries.ITEM.getOrCreateTag(tagValue.tag());
            }
        }
        List<Holder<Item>> holders = Arrays.stream(base.getItems())
                .map(ItemStack::getItemHolder)
                .distinct()
                .toList();
        return holders.isEmpty() ? null : HolderSet.direct(holders);
    }

    private static <T> void expectComponent(DataComponentPredicate.Builder builder, TypedDataComponent<T> component) {
        builder.expect(component.type(), component.value());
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