package com.daqem.knot.events.mixin.common.entity;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.EntityEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin {

    @Inject(
            method = "interactAt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/decoration/ArmorStand;getEquipmentSlotForItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/EquipmentSlot;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void knot$onInteractAt(Player player, Vec3 location, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, @Local ItemStack itemStack) {
        MutableObject<InteractionResult> resultRef = new MutableObject<>(InteractionResult.PASS);
        EventResult eventResult = EntityEvent.ARMOR_STAND_INTERACT.invoker().onArmorStandInteract(
                (ArmorStand) (Object) this, player, location, hand, itemStack, resultRef
        );
        if (eventResult.interrupts()) {
            cir.setReturnValue(resultRef.getValue());
        }
    }

    @Inject(method = "interactAt", at = @At("RETURN"))
    private void knot$onInteractAtPost(Player player, Vec3 location, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        EntityEvent.ARMOR_STAND_INTERACT_POST.invoker().onArmorStandInteractPost(
                (ArmorStand) (Object) this, player, location, hand, cir.getReturnValue()
        );
    }
}
