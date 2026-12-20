package com.daqem.knot.neoforge.registry.mixin;

import com.daqem.knot.neoforge.registry.recipe.NeoForgeKnotComponentsIngredientCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Ingredient.class)
public abstract class NeoForgeIngredientMixin {

    @Shadow
    @Final
    @Mutable
    public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void knot$wrapStreamCodec(CallbackInfo ci) {
        CONTENTS_STREAM_CODEC = NeoForgeKnotComponentsIngredientCodecs.wrapStreamCodec(CONTENTS_STREAM_CODEC);
    }
}
