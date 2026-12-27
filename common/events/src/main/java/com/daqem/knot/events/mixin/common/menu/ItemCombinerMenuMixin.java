package com.daqem.knot.events.mixin.common.menu;

import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {

    @Shadow
    @Final
    protected Player player;

    @Inject(method = "slotsChanged(Lnet/minecraft/world/Container;)V", at = @At("HEAD"))
    private void knot$onSlotsChanged(Container container, CallbackInfo ci) {
        MenuEvent.ITEM_COMBINER_SLOTS_CHANGED.invoker().onItemCombinerSlotsChanged((ItemCombinerMenu) (Object) this, this.player, container);
    }
}
