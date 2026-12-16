package com.daqem.knot.forge.registry.recipe;

import com.daqem.knot.registry.recipe.NbtIngredient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @see NbtIngredient
 */
public class ForgeKnotNbtIngredient extends AbstractIngredient {

    private final NbtIngredient ingredient;
    private ItemStack @Nullable [] items;

    private ForgeKnotNbtIngredient(NbtIngredient ingredient) {
        this.ingredient = ingredient;
    }

    public ForgeKnotNbtIngredient(Ingredient base, CompoundTag nbt) {
        this(new NbtIngredient(base, nbt));
    }

    public static Ingredient of(Ingredient base, CompoundTag nbt) {
        return new ForgeKnotNbtIngredient(base, nbt);
    }

    public static Ingredient of(ItemLike item, CompoundTag nbt) {
        return of(Ingredient.of(item), nbt);
    }

    public static Ingredient of(TagKey<Item> tag, CompoundTag nbt) {
        return of(Ingredient.of(tag), nbt);
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        return stack != null && this.ingredient.test(stack);
    }

    @Override
    public ItemStack @NotNull [] getItems() {
        if (this.items == null) {
            this.items = this.ingredient.getItems();
        }
        return this.items;
    }

    @Override
    public boolean isEmpty() {
        return this.ingredient.base().isEmpty();
    }

    @Override
    protected void invalidate() {
        super.invalidate();
        this.items = null;
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", NbtIngredient.ID.toString());
        // Makes generated recipes work on Fabric too
        json.addProperty("fabric:type", NbtIngredient.ID.toString());
        this.ingredient.toJson(json);
        return json;
    }

    @Override
    public @NotNull IIngredientSerializer<? extends Ingredient> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer implements IIngredientSerializer<ForgeKnotNbtIngredient> {

        public static final Serializer INSTANCE = new Serializer();

        @Override
        public @NotNull ForgeKnotNbtIngredient parse(@NotNull JsonObject json) {
            return new ForgeKnotNbtIngredient(NbtIngredient.fromJson(json));
        }

        @Override
        public @NotNull ForgeKnotNbtIngredient parse(@NotNull FriendlyByteBuf buffer) {
            return new ForgeKnotNbtIngredient(NbtIngredient.fromNetwork(buffer));
        }

        @Override
        public void write(@NotNull FriendlyByteBuf buffer, @NotNull ForgeKnotNbtIngredient ingredient) {
            ingredient.ingredient.toNetwork(buffer);
        }
    }
}
