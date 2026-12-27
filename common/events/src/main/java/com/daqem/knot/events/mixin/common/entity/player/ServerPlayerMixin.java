package com.daqem.knot.events.mixin.common.entity.player;

import net.minecraft.world.MenuProvider;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.network.chat.Component;
import java.util.OptionalInt;
import com.daqem.knot.api.world.entity.MovementType;
import com.daqem.knot.api.world.entity.player.KnotServerPlayer;
import com.daqem.knot.events.common.entity.player.MovementTracker;
import com.daqem.knot.events.compat.apothic_enchanting.ApothicEnchantingCompat;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.TickEvent;
import com.daqem.knot.events.common.entity.EntityEvent;
import com.daqem.knot.events.common.entity.player.MovementEvent;
import com.daqem.knot.events.common.entity.player.PlayerEvent;
import com.daqem.knot.events.common.item.ItemEvent;
import com.daqem.knot.events.server.ServerTickEvent;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements KnotServerPlayer, MovementTracker {

    @Unique
    private MovementType knot$previousMovementType = MovementType.IDLE;
    @Unique
    private double knot$totalWalkedCm = 0;
    @Unique
    private double knot$totalSprintedCm = 0;
    @Unique
    private double knot$totalSwamCm = 0;
    @Unique
    private double knot$totalCrouchedCm = 0;
    @Unique
    private double knot$totalElytraFlyCm = 0;
    @Unique
    private double knot$totalHorseRideCm = 0;

    public ServerPlayerMixin(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
    }

    @Override
    public ServerPlayer knot$getServerPlayer() {
        return (ServerPlayer) (Object) this;
    }

    @Override
    public double knot$getTotalWalkedCm() {
        return this.knot$totalWalkedCm;
    }

    @Override
    public double knot$getTotalSprintedCm() {
        return this.knot$totalSprintedCm;
    }

    @Override
    public double knot$getTotalSwamCm() {
        return this.knot$totalSwamCm;
    }

    @Override
    public double knot$getTotalCrouchedCm() {
        return this.knot$totalCrouchedCm;
    }

    @Override
    public double knot$getTotalElytraFlyCm() {
        return this.knot$totalElytraFlyCm;
    }

    @Override
    public double knot$getTotalHorseRideCm() {
        return this.knot$totalHorseRideCm;
    }

    @Override
    public void knot$trackMovement(double movedX, double movedY, double movedZ) {
        MovementType currentMovementType = MovementType.IDLE;
        int distanceInCm = 0;

        if (this.isPassenger() && this.getRootVehicle() instanceof AbstractHorse horse && horse.isSaddled()) {
            currentMovementType = MovementType.HORSE_RIDING;
            distanceInCm = Math.round((float) Math.sqrt(movedX * movedX + movedZ * movedZ) * 100.0F);
        } else if (this.isSwimming()) {
            currentMovementType = MovementType.SWIMMING;
            distanceInCm = Math.round((float) Math.sqrt(movedX * movedX + movedY * movedY + movedZ * movedZ) * 100.0F);
        } else if (this.onGround()) {
            distanceInCm = Math.round((float) Math.sqrt(movedX * movedX + movedZ * movedZ) * 100.0F);
            if (this.isSprinting()) {
                currentMovementType = MovementType.SPRINTING;
            } else if (this.isCrouching()) {
                currentMovementType = MovementType.CROUCHING;
            } else {
                currentMovementType = MovementType.WALKING;
            }
        } else if (this.isFallFlying()) {
            currentMovementType = MovementType.ELYTRA_FLYING;
            distanceInCm = Math.round((float) Math.sqrt(movedX * movedX + movedY * movedY + movedZ * movedZ) * 100.0F);
        }

        if (distanceInCm <= 0) {
            currentMovementType = MovementType.IDLE;
        }

        if (currentMovementType != this.knot$previousMovementType) {
            // Fire the STOP event for the old state
            knot$fireStopEvent(this.knot$previousMovementType, this.knot$getServerPlayer());
            // Fire the START event for the new state
            knot$fireStartEvent(currentMovementType, this.knot$getServerPlayer());
            // Update the state for the next tick
            this.knot$previousMovementType = currentMovementType;
        }

        if (distanceInCm > 0) {
            switch (currentMovementType) {
                case WALKING:
                    this.knot$totalWalkedCm += distanceInCm;
                    MovementEvent.WALK.invoker().onWalk(this.knot$getServerPlayer(), this.knot$totalWalkedCm);
                    break;
                case SPRINTING:
                    this.knot$totalSprintedCm += distanceInCm;
                    MovementEvent.SPRINT.invoker().onSprint(this.knot$getServerPlayer(), this.knot$totalSprintedCm);
                    break;
                case SWIMMING:
                    this.knot$totalSwamCm += distanceInCm;
                    MovementEvent.SWIM.invoker().onSwim(this.knot$getServerPlayer(), this.knot$totalSwamCm);
                    break;
                case CROUCHING:
                    this.knot$totalCrouchedCm += distanceInCm;
                    MovementEvent.CROUCH.invoker().onCrouch(this.knot$getServerPlayer(), this.knot$totalCrouchedCm);
                    break;
                case ELYTRA_FLYING:
                    this.knot$totalElytraFlyCm += distanceInCm;
                    MovementEvent.ELYTRA_FLY.invoker().onElytraFly(this.knot$getServerPlayer(), this.knot$totalElytraFlyCm);
                    break;
                case HORSE_RIDING:
                    this.knot$totalHorseRideCm += distanceInCm;
                    MovementEvent.HORSE_RIDE.invoker().onHorseRide(this.knot$getServerPlayer(), this.knot$totalHorseRideCm);
                    break;
            }
        }
    }

    @Unique
    private void knot$fireStartEvent(MovementType type, ServerPlayer player) {
        switch (type) {
            case WALKING -> MovementEvent.START_WALK.invoker().onStartWalk(player);
            case SPRINTING -> MovementEvent.START_SPRINT.invoker().onStartSprint(player);
            case SWIMMING -> MovementEvent.START_SWIM.invoker().onStartSwim(player);
            case CROUCHING -> MovementEvent.START_CROUCH.invoker().onStartCrouch(player);
            case ELYTRA_FLYING -> MovementEvent.START_ELYTRA_FLY.invoker().onStartElytraFly(player);
            case HORSE_RIDING -> MovementEvent.START_HORSE_RIDE.invoker().onStartHorseRide(player);
        }
    }

    @Unique
    private void knot$fireStopEvent(MovementType type, ServerPlayer player) {
        switch (type) {
            case WALKING -> MovementEvent.STOP_WALK.invoker().onStopWalk(player);
            case SPRINTING -> MovementEvent.STOP_SPRINT.invoker().onStopSprint(player);
            case SWIMMING -> MovementEvent.STOP_SWIM.invoker().onStopSwim(player);
            case CROUCHING -> MovementEvent.STOP_CROUCH.invoker().onStopCrouch(player);
            case ELYTRA_FLYING -> MovementEvent.STOP_ELYTRA_FLY.invoker().onStopElytraFly(player);
            case HORSE_RIDING -> MovementEvent.STOP_HORSE_RIDE.invoker().onStopHorseRide(player);
        }
    }

    @Inject(at = @At("TAIL"), method = "onEnchantmentPerformed(Lnet/minecraft/world/item/ItemStack;I)V")
    public void onEnchantmentPerformed(ItemStack itemStack, int enchantmentCost, CallbackInfo ci) {
        int cost = enchantmentCost;
        if (cost == 0) {
            cost = ApothicEnchantingCompat.getInstance().getCapturedCost(cost);
        }
        PlayerEvent.ENCHANT_ITEM.invoker().onEnchantItem((ServerPlayer) (Object) this, itemStack, cost);
    }

    @Inject(at = @At("TAIL"), method = "restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V")
    public void restoreFrom(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        if (oldPlayer instanceof KnotServerPlayer serverPlayer) {
            this.knot$totalWalkedCm = serverPlayer.knot$getTotalWalkedCm();
            this.knot$totalSprintedCm = serverPlayer.knot$getTotalSprintedCm();
            this.knot$totalSwamCm = serverPlayer.knot$getTotalSwamCm();
            this.knot$totalCrouchedCm = serverPlayer.knot$getTotalCrouchedCm();
            this.knot$totalElytraFlyCm = serverPlayer.knot$getTotalElytraFlyCm();
            this.knot$totalHorseRideCm = serverPlayer.knot$getTotalHorseRideCm();
        }
    }

    @Inject(method = "onItemPickup", at = @At("HEAD"))
    private void knot$onItemPickup(ItemEntity itemEntity, CallbackInfo ci) {
        ItemEvent.PICKUP_ITEM.invoker().onPickupItem(this, itemEntity);
    }

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void knot$preTick(CallbackInfo ci) {
        ServerTickEvent.SERVER_PLAYER_PRE.invoker().tick(this.knot$getServerPlayer());
        TickEvent.PLAYER_PRE.invoker().tick(this.knot$getServerPlayer());
    }

    @Inject(
            method = "tick",
            at = @At("RETURN")
    )
    private void knot$postTick(CallbackInfo ci) {
        ServerTickEvent.SERVER_PLAYER_POST.invoker().tick(this.knot$getServerPlayer());
        TickEvent.PLAYER_POST.invoker().tick(this.knot$getServerPlayer());
    }

    @Inject(method = "triggerDimensionChangeTriggers", at = @At("HEAD"))
    private void knot$onChangeDimension(ServerLevel origin, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        PlayerEvent.CHANGE_DIMENSION.invoker().onChangeDimension(player, origin.dimension(), player.level().dimension());
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void knot$onDie(DamageSource source, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        EventResult result = EntityEvent.PLAYER_DEATH.invoker().onPlayerDeath(player, source);
        if (result.cancelsEvent()) {
            ci.cancel();
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void knot$onSaveData(CompoundTag compound, CallbackInfo ci) {
        PlayerEvent.SAVE_DATA.invoker().onSaveData((ServerPlayer) (Object) this, compound);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void knot$onLoadData(CompoundTag compound, CallbackInfo ci) {
        PlayerEvent.LOAD_DATA.invoker().onLoadData((ServerPlayer) (Object) this, compound);
    }

    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void knot$onIsInvulnerableTo(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        EventResult result = PlayerEvent.IS_INVULNERABLE_TO.invoker().onIsInvulnerableTo((ServerPlayer) (Object) this, source);
        if (result.isTrue()) {
            cir.setReturnValue(true);
        } else if (result.isFalse()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void knot$onCreate(CallbackInfo ci) {
        PlayerEvent.CREATE.invoker().onCreate((ServerPlayer) (Object) this);
    }

    @Inject(method = "openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;", at = @At("HEAD"))
    private void knot$onOpenMenu(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
        PlayerEvent.OPEN_MENU.invoker().onOpenMenu((ServerPlayer) (Object) this, provider);
    }

    @Inject(method = "doCloseContainer", at = @At("HEAD"))
    private void knot$onCloseContainer(CallbackInfo ci) {
        PlayerEvent.CLOSE_CONTAINER.invoker().onCloseContainer((ServerPlayer) (Object) this);
    }

    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"))
    private void knot$onDropPost(ItemStack stack, boolean random, boolean trace, CallbackInfoReturnable<ItemEntity> cir) {
        if (cir.getReturnValue() != null) {
            PlayerEvent.DROP_POST.invoker().onDropPost((ServerPlayer) (Object) this, cir.getReturnValue());
        }
    }

    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void knot$onTabListName(CallbackInfoReturnable<Component> cir) {
        MutableObject<Component> name = new MutableObject<>(cir.getReturnValue());
        PlayerEvent.TAB_LIST_NAME.invoker().onTabListName((ServerPlayer) (Object) this, name);
        cir.setReturnValue(name.getValue());
    }
}
