package com.daqem.knot.events.mixin.common.menu;

import com.daqem.knot.events.common.menu.MenuEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuCommonMixin {

    @Shadow @Final private Container repairSlots;
    @Shadow @Final private Container resultSlots;

    @Unique
    @Nullable
    private ServerPlayer knot$player;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void knot$onInit(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        if (inventory.player instanceof ServerPlayer serverPlayer) {
            this.knot$player = serverPlayer;
        }
    }

    @Inject(method = "slotsChanged(Lnet/minecraft/world/Container;)V", at = @At("HEAD"))
    private void knot$onSlotsChanged(Container container, CallbackInfo ci) {
        MenuEvent.GRINDSTONE_SLOTS_CHANGED.invoker().onGrindstoneSlotsChanged((GrindstoneMenu) (Object) this, this.knot$player, this.repairSlots, container);
    }

    @Inject(method = "createResult()V", at = @At("TAIL"))
    private void knot$onCreateResult(CallbackInfo ci) {
        MenuEvent.GRINDSTONE_CREATE_RESULT.invoker().onGrindstoneCreateResult((GrindstoneMenu) (Object) this, this.knot$player, this.repairSlots, this.resultSlots);
    }
}
