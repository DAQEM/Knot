package com.daqem.knot.neoforge.registry.mixin;

import com.daqem.knot.neoforge.registry.recipe.NeoForgeKnotComponentsIngredientCodecs;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(Ingredient.class)
public abstract class NeoForgeIngredientMixin {

    @ModifyExpressionValue(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/crafting/IngredientCodecs;codec(Lcom/mojang/serialization/Codec;)Lcom/mojang/serialization/Codec;"
            )
    )
    private static Codec<Ingredient> knot$wrapCodec(Codec<Ingredient> original) {
        return NeoForgeKnotComponentsIngredientCodecs.wrapCodec(original);
    }

    @ModifyExpressionValue(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/crafting/IngredientCodecs;streamCodec(Lnet/minecraft/network/codec/StreamCodec;)Lnet/minecraft/network/codec/StreamCodec;"
            )
    )
    private static StreamCodec<RegistryFriendlyByteBuf, Ingredient> knot$wrapStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Ingredient> original) {
        return NeoForgeKnotComponentsIngredientCodecs.wrapStreamCodec(original);
    }

    @ModifyExpressionValue(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/crafting/IngredientCodecs;optionalStreamCodec(Lnet/minecraft/network/codec/StreamCodec;)Lnet/minecraft/network/codec/StreamCodec;"
            )
    )
    private static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> knot$wrapOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> original) {
        return NeoForgeKnotComponentsIngredientCodecs.wrapOptionalStreamCodec(original);
    }
}
