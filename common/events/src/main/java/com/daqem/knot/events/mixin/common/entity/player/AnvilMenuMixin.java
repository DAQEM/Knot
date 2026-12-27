package com.daqem.knot.events.mixin.common.entity.player;

import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    @Shadow @Final private DataSlot cost;

    public AnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    public void mixinOnTake(Player player, ItemStack itemStack, CallbackInfo ci) {
        PlayerEvent.USE_ANVIL.invoker().onUseAnvil(player, itemStack, cost.get());
    }

    @Inject(method = "createResult", at = @At("TAIL"), cancellable = true)
    private void knot$onAnvilCreateResult(CallbackInfo ci) {
        EventResult result = MenuEvent.ANVIL_RESULT.invoker().onAnvilResult((AnvilMenu) (Object) this, this.player, this.inputSlots, this.resultSlots);
        if (result.cancelsEvent()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            ci.cancel();
        }
    }
}
