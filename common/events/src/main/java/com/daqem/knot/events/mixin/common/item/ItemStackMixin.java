package com.daqem.knot.events.mixin.common.item;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.daqem.knot.events.common.item.ItemEvent;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Shadow
    public abstract UseAnim getUseAnimation();

    @Inject(at = @At("HEAD"), method = "use", cancellable = true)
    private void use(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        EventResult eventResult = ItemEvent.USE_ITEM.invoker().onUseItem(level, player, hand, (ItemStack) (Object) this);
        if (eventResult.cancelsEvent()) {
            cir.setReturnValue(InteractionResultHolder.fail((ItemStack) (Object) this));
        }
    }

    @ModifyExpressionValue(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;"
            )
    )
    private InteractionResultHolder<ItemStack> knot$onUsePost(InteractionResultHolder<ItemStack> original, Level level, Player player, InteractionHand hand) {
        MutableObject<InteractionResultHolder<ItemStack>> resultRef = new MutableObject<>(original);
        ItemEvent.USE_ITEM_POST.invoker().onUseItemPost(level, player, hand, (ItemStack) (Object) this, resultRef);
        return resultRef.getValue();
    }

    @Inject(at = @At("HEAD"), method = "finishUsingItem", cancellable = true)
    private void knot$onConsume(Level level, LivingEntity livingEntity, CallbackInfoReturnable<ItemStack> cir) {
        if (livingEntity instanceof Player player) {
            ItemStack itemStack = (ItemStack) (Object) this;
            EventResult eventResult = switch (this.getUseAnimation()) {
                case EAT -> PlayerEvent.EAT.invoker().onEat(player, itemStack);
                case DRINK -> PlayerEvent.DRINK.invoker().onDrink(player, itemStack);
                default -> EventResult.PASS;
            };
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(itemStack);
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "hurt", cancellable = true)
    private void knot$onHurtItem(int amount, RandomSource random, @Nullable ServerPlayer player, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalIntRef amountRef) {
        if (player != null) {
            MutableInt damage = new MutableInt(amount);
            EventResult eventResult = ItemEvent.HURT_ITEM.invoker().onHurtItem(player, (ItemStack) (Object) this, damage);
            if (eventResult.cancelsEvent()) {
                cir.setReturnValue(false);
                return;
            }
            amountRef.set(damage.intValue());
        }
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), method = "hurtAndBreak")
    private void knot$onItemBreak(int amount, LivingEntity entity, Consumer<LivingEntity> onBroken, CallbackInfo ci) {
        if (entity instanceof ServerPlayer player) {
            ItemEvent.ITEM_BREAK.invoker().onItemBreak(player, (ItemStack) (Object) this);
        }
    }
}
