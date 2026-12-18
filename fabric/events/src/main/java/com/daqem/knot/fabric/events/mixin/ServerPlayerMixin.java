package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.common.item.ItemEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(
            method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            ),
            cancellable = true
    )
    private void knot$onDropItem(ItemStack itemStack, boolean dropAround, boolean traceItem, CallbackInfoReturnable<ItemEntity> cir, @Local ItemEntity entity) {
        if (ItemEvent.DROP_ITEM.invoker().onDropItem((ServerPlayer) (Object) this, entity).cancelsEvent()) {
            cir.setReturnValue(null);
        }
    }
}
