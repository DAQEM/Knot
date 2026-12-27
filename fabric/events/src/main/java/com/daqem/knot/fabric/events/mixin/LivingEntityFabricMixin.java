package com.daqem.knot.fabric.events.mixin;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.EntityEvent;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.daqem.knot.events.common.item.ItemEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFabricMixin {

    @Unique
    private MutableFloat knot$damage = null;

    @Inject(
            method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z",
                    shift = At.Shift.BEFORE
            ),
            order = 900,
            cancellable = true
    )
    private void onHurtServer(ServerLevel level, DamageSource source, float f, CallbackInfoReturnable<Boolean> cir) {
        this.knot$damage = new MutableFloat(f);
        final LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer serverPlayer) {
            EventResult eventResult = PlayerEvent.ENTITY_HURT_PLAYER.invoker().onEntityHurtPlayer(serverPlayer, source, this.knot$damage);
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(false);
                return;
            }
        }
        if (source.getEntity() instanceof ServerPlayer serverPlayer) {
            EventResult eventResult = EntityEvent.PLAYER_HURT_ENTITY.invoker().onPlayerHurtEntity(serverPlayer, self, source, this.knot$damage);
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(false);
                return;
            }
        }
        if (self instanceof ServerPlayer defender && source.getEntity() instanceof ServerPlayer attacker) {
            EventResult eventResult = PlayerEvent.PLAYER_HURT_PLAYER.invoker().onPlayerHurtPlayer(attacker, defender, source, this.knot$damage);
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(false);
            }
        }
    }

    @ModifyExpressionValue(
            method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;applyItemBlocking(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Ljava/util/Optional;"
            )
    )
    private Optional<Float> knot$onBlock(Optional<Float> blockedAmount, @Local(argsOnly = true) DamageSource source, @Local(argsOnly = true) float damage) {
        if ((LivingEntity) (Object) this instanceof Player player && blockedAmount.isPresent() && blockedAmount.get() > 0.0F) {
            PlayerEvent.BLOCK_WITH_SHIELD.invoker().onBlockWithShield(player, source, blockedAmount.get());
        }
        return blockedAmount;
    }

    @Inject(
            method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            ),
            cancellable = true
    )
    private void knot$onDropItem(ItemStack itemStack, boolean thrownFromHand, Prediction prediction, CallbackInfoReturnable<ItemEntity> cir, @Local ItemEntity entity) {
        if ((LivingEntity) (Object) this instanceof Player player && ItemEvent.DROP_ITEM.invoker().onDropItem(player, entity).cancelsEvent()) {
            cir.setReturnValue(null);
        }
    }

    @ModifyVariable(
            method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z",
                    shift = At.Shift.BEFORE
            ),
            order = 1100,
            argsOnly = true
    )
    private float modifyDamage(float damage) {
        if (this.knot$damage != null) {
            return this.knot$damage.floatValue();
        }
        return damage;
    }
}
