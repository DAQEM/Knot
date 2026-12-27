package com.daqem.knot.events.mixin.common.menu;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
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
    private @Nullable Player knot$player;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void knot$onInit(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.knot$player = inventory.player;
    }

    @Inject(method = "slotsChanged(Lnet/minecraft/world/Container;)V", at = @At("HEAD"))
    private void knot$onSlotsChanged(Container container, CallbackInfo ci) {
        MenuEvent.ENCHANTMENT_SLOTS_CHANGED.invoker().onEnchantmentSlotsChanged((EnchantmentMenu) (Object) this, container, this.knot$player);
    }

    @Inject(method = "clickMenuButton(Lnet/minecraft/world/entity/player/Player;I)Z", at = @At("HEAD"), cancellable = true)
    private void knot$onClickMenuButton(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        EventResult result = MenuEvent.ENCHANTMENT_CLICK.invoker().onEnchantmentClick((EnchantmentMenu) (Object) this, player, buttonId);
        if (result.cancelsEvent()) {
            cir.setReturnValue(false);
        }
    }
}
