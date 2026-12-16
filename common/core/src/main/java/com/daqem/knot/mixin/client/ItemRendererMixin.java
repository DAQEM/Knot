package com.daqem.knot.mixin.client;

import com.daqem.knot.client.KnotModClient;
import com.daqem.knot.client.render.item.ItemOverrideManager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Shadow
    @Final
    private ItemModelShaper itemModelShaper;

    /**
     * The model the last lookup was overridden with, or null if the item kept its own model.
     */
    @Unique
    @Nullable
    private BakedModel knot$overrideModel;

    @Unique
    private boolean knot$renderingOverride;

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void knot$overrideItemModel(ItemStack stack, @Nullable Level level, @Nullable LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
        this.knot$overrideModel = null;
        ClientLevel clientLevel = level instanceof ClientLevel cl ? cl : null;
        ResourceLocation override = KnotModClient.ITEM_OVERRIDE_MANAGER.getOverrideModel(stack, clientLevel, entity, seed, ItemOverrideManager.getDisplayContext());
        if (override != null) {
            ModelManager modelManager = this.itemModelShaper.getModelManager();
            BakedModel model = modelManager.getModel(new ModelResourceLocation(override, "inventory"));
            BakedModel resolved = model.getOverrides().resolve(model, stack, clientLevel, entity, seed);
            this.knot$overrideModel = resolved == null ? modelManager.getMissingModel() : resolved;
            cir.setReturnValue(this.knot$overrideModel);
        }
    }

    @WrapOperation(
            method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;")
    )
    private BakedModel knot$provideDisplayContext(ItemRenderer instance, ItemStack stack, Level level, LivingEntity entity, int seed, Operation<BakedModel> original, @Local(argsOnly = true) ItemDisplayContext displayContext) {
        return ItemOverrideManager.withDisplayContext(displayContext, () -> original.call(instance, stack, level, entity, seed));
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void knot$detectOverride(ItemStack stack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel model, CallbackInfo ci) {
        this.knot$renderingOverride = model == this.knot$overrideModel;
    }

    /**
     * Tridents and spyglasses have their model replaced while rendering, which would discard the override.
     */
    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
    )
    private boolean knot$keepOverride(boolean original) {
        return original && !this.knot$renderingOverride;
    }
}
