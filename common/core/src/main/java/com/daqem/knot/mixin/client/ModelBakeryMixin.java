package com.daqem.knot.mixin.client;

import com.daqem.knot.client.render.item.ItemOverrideManager;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {

    @Shadow
    protected abstract void loadTopLevel(ModelResourceLocation location);

    /**
     * The game only bakes the models of registered items, while an override can point to any model in models/item.
     * <p>
     * This wraps the first special model after the items. The Mixin version of Forge can't inject into constructors.
     */
    @WrapOperation(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelBakery;loadTopLevel(Lnet/minecraft/client/resources/model/ModelResourceLocation;)V", ordinal = 2)
    )
    private void knot$loadOverrideModels(ModelBakery instance, ModelResourceLocation location, Operation<Void> original) {
        for (ResourceLocation model : ItemOverrideManager.findModels(Minecraft.getInstance().getResourceManager())) {
            this.loadTopLevel(new ModelResourceLocation(model, "inventory"));
        }
        original.call(instance, location);
    }
}
