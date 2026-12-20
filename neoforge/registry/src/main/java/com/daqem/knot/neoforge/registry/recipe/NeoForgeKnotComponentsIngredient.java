package com.daqem.knot.neoforge.registry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class NeoForgeKnotComponentsIngredient implements ICustomIngredient {

    public static final Identifier ID = Identifier.fromNamespaceAndPath("knot", "components");

    private final Ingredient base;
    private final DataComponentPatch components;

    public static final MapCodec<NeoForgeKnotComponentsIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("base").forGetter(i -> i.base),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(i -> i.components),
            // Forces DataGen to write "fabric:type": "knot:components" into the JSON while remaining optional on read
            Codec.STRING.optionalFieldOf("fabric:type").forGetter(_ -> Optional.of(ID.toString()))
    ).apply(inst, (base, components, _) -> new NeoForgeKnotComponentsIngredient(base, components)));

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

    public static Ingredient of(HolderSet<Item> tag, DataComponentPatch components) {
        return of(Ingredient.of(tag), components);
    }

    public Ingredient base() {
        return base;
    }

    public DataComponentPatch components() {
        return components;
    }

    /**
     * Converts this ingredient to NeoForge's built-in {@link DataComponentIngredient} for network syncing so
     * {@code knot:components} does not need to be registered in the synced {@code neoforge:ingredient_serializer} registry.
     */
    public Ingredient toSyncableIngredient() {
        HolderSet<Item> items = !base.isCustom()
                ? base.getValues()
                : HolderSet.direct(base.items().toList());
        return new DataComponentIngredient(items, components, false).toVanilla();
    }

    @Override
    public boolean test(@NonNull ItemStack stack) {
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
    public @NonNull Stream<Holder<Item>> items() {
        return base.items();
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NonNull SlotDisplay display() {
        // Explicitly map as <SlotDisplay> to satisfy the List<SlotDisplay> requirement
        return new SlotDisplay.Composite(base.items().<SlotDisplay>map(holder -> {
            ItemStackTemplate template = new ItemStackTemplate(holder, 1, components);
            return new SlotDisplay.ItemStackSlotDisplay(template);
        }).toList());
    }

    @Override
    public @NonNull IngredientType<?> getType() {
        return TYPE;
    }
}