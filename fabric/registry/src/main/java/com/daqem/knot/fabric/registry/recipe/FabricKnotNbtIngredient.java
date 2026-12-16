package com.daqem.knot.fabric.registry.recipe;

import com.daqem.knot.registry.recipe.NbtIngredient;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @see NbtIngredient
 */
public class FabricKnotNbtIngredient implements CustomIngredient {

    private final NbtIngredient ingredient;

    private FabricKnotNbtIngredient(NbtIngredient ingredient) {
        this.ingredient = ingredient;
    }

    public FabricKnotNbtIngredient(Ingredient base, CompoundTag nbt) {
        this(new NbtIngredient(base, nbt));
    }

    @Override
    public boolean test(@NotNull ItemStack stack) {
        return this.ingredient.test(stack);
    }

    @Override
    public @NotNull List<ItemStack> getMatchingStacks() {
        return List.of(this.ingredient.getItems());
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public @NotNull CustomIngredientSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer implements CustomIngredientSerializer<FabricKnotNbtIngredient> {

        public static final Serializer INSTANCE = new Serializer();

        @Override
        public @NotNull ResourceLocation getIdentifier() {
            return NbtIngredient.ID;
        }

        @Override
        public @NotNull FabricKnotNbtIngredient read(@NotNull JsonObject json) {
            return new FabricKnotNbtIngredient(NbtIngredient.fromJson(json));
        }

        @Override
        public void write(@NotNull JsonObject json, @NotNull FabricKnotNbtIngredient ingredient) {
            // Fabric adds its own type, this one is for Forge
            json.addProperty("type", NbtIngredient.ID.toString());
            ingredient.ingredient.toJson(json);
        }

        @Override
        public @NotNull FabricKnotNbtIngredient read(@NotNull FriendlyByteBuf buffer) {
            return new FabricKnotNbtIngredient(NbtIngredient.fromNetwork(buffer));
        }

        @Override
        public void write(@NotNull FriendlyByteBuf buffer, @NotNull FabricKnotNbtIngredient ingredient) {
            ingredient.ingredient.toNetwork(buffer);
        }
    }
}
