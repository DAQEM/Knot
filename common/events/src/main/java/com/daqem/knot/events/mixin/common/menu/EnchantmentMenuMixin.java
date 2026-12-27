package com.daqem.knot.events.mixin.common.menu;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

    @Unique
    @Nullable
    private ServerPlayer knot$player;

    @Inject(method = "clickMenuButton(Lnet/minecraft/world/entity/player/Player;I)Z", at = @At("HEAD"), cancellable = true)
    private void knot$onClickMenuButton(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.knot$player = serverPlayer;
        }
        EventResult result = MenuEvent.ENCHANTMENT_CLICK_BUTTON.invoker().onEnchantmentClickButton((EnchantmentMenu) (Object) this, player, buttonId);
        if (result.cancelsEvent()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "slotsChanged(Lnet/minecraft/world/Container;)V", at = @At("HEAD"))
    private void knot$onSlotsChanged(Container container, CallbackInfo ci) {
        MenuEvent.ENCHANTMENT_SLOTS_CHANGED.invoker().onEnchantmentSlotsChanged((EnchantmentMenu) (Object) this, this.knot$player, container);
    }
}
