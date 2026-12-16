package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFabricMixin {

    @Inject(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"
            )
    )
    private void knot$onBlock(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) float blockedAmount) {
        if ((LivingEntity) (Object) this instanceof Player player) {
            PlayerEvent.BLOCK_WITH_SHIELD.invoker().onBlockWithShield(player, source, blockedAmount);
        }
    }
}
