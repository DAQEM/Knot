package com.daqem.knot.registry.recipe;

import com.daqem.knot.api.util.NbtMatcher;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;

/**
 * The logic of the {@code knot:nbt} ingredient, which matches items that have at least the given NBT.
 * <p>
 * Both loaders read the same JSON. Forge looks at {@code type} and Fabric at {@code fabric:type}:
 * <pre>{@code
 * {
 *   "type": "knot:nbt",
 *   "fabric:type": "knot:nbt",
 *   "base": { "item": "minecraft:potion" },
 *   "nbt": { "Potion": "minecraft:invisibility" }
 * }
 * }</pre>
 *
 * @param base The ingredient that has to match as well.
 * @param nbt  The NBT that the item needs, see {@link NbtMatcher}.
 */
public record NbtIngredient(Ingredient base, CompoundTag nbt) {

    public static final ResourceLocation ID = new ResourceLocation("knot", "nbt");

    public boolean test(ItemStack stack) {
        return !stack.isEmpty() && base.test(stack) && (nbt.isEmpty() || NbtMatcher.matches(nbt, stack.getTag()));
    }

    public ItemStack[] getItems() {
        return Arrays.stream(base.getItems()).map(stack -> {
            ItemStack matching = stack.copy();
            matching.getOrCreateTag().merge(nbt);
            return matching;
        }).toArray(ItemStack[]::new);
    }

    public static NbtIngredient fromJson(JsonObject json) {
        if (!json.has("base")) {
            throw new JsonSyntaxException("Missing base of the " + ID + " ingredient");
        }
        Ingredient base = Ingredient.fromJson(json.get("base"), false);
        if (!json.has("nbt")) {
            return new NbtIngredient(base, new CompoundTag());
        }
        Tag tag = NbtMatcher.TAG_CODEC.parse(JsonOps.INSTANCE, json.get("nbt")).getOrThrow(false, error -> {
        });
        if (!(tag instanceof CompoundTag nbt)) {
            throw new JsonSyntaxException("Expected the nbt of the " + ID + " ingredient to be an object");
        }
        return new NbtIngredient(base, nbt);
    }

    /**
     * Adds the fields to the object, except for the types, which the caller has to add if its loader doesn't.
     */
    public void toJson(JsonObject json) {
        json.add("base", base.toJson());
        json.add("nbt", NbtOps.INSTANCE.convertTo(JsonOps.INSTANCE, nbt));
    }

    public static NbtIngredient fromNetwork(FriendlyByteBuf buffer) {
        Ingredient base = Ingredient.fromNetwork(buffer);
        CompoundTag nbt = buffer.readNbt();
        return new NbtIngredient(base, nbt == null ? new CompoundTag() : nbt);
    }

    public void toNetwork(FriendlyByteBuf buffer) {
        base.toNetwork(buffer);
        buffer.writeNbt(nbt);
    }
}
