package com.daqem.knot.events.common.entity;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableObject;

public interface EntityEvent {

    Event<PlayerDeath> PLAYER_DEATH = EventFactory.createEventResult(PlayerDeath.class);
    Event<PlayerKillEntity> PLAYER_KILL_ENTITY = EventFactory.createEventResult(PlayerKillEntity.class);
    Event<PlayerHurtEntity> PLAYER_HURT_ENTITY = EventFactory.createEventResult(PlayerHurtEntity.class);

    Event<BreedAnimal> BREED_ANIMAL = EventFactory.createEventResult(BreedAnimal.class);
    Event<TameAnimal> TAME_ANIMAL = EventFactory.createEventResult(TameAnimal.class);

    Event<InteractWithEntity> INTERACT_WITH_ENTITY = EventFactory.createEventResult(InteractWithEntity.class);

    Event<TradeWithVillager> TRADE_WITH_VILLAGER = EventFactory.createLoop(TradeWithVillager.class);

    Event<EnterSection> ENTER_SECTION = EventFactory.createLoop(EnterSection.class);
    Event<Add> ADD = EventFactory.createEventResult(Add.class);

    Event<EndermanPlaceBlock> ENDERMAN_PLACE_BLOCK = EventFactory.createLoop(EndermanPlaceBlock.class);
    Event<EndermanPickupBlock> ENDERMAN_PICKUP_BLOCK = EventFactory.createLoop(EndermanPickupBlock.class);
    Event<ArmorStandInteract> ARMOR_STAND_INTERACT = EventFactory.createEventResult(ArmorStandInteract.class);
    Event<ArmorStandInteractPost> ARMOR_STAND_INTERACT_POST = EventFactory.createLoop(ArmorStandInteractPost.class);
    Event<ProjectileShoot> PROJECTILE_SHOOT = EventFactory.createLoop(ProjectileShoot.class);

    interface PlayerDeath {
        EventResult onPlayerDeath(ServerPlayer serverPlayer, DamageSource damageSource);
    }

    interface PlayerKillEntity {
        EventResult onPlayerKillEntity(ServerPlayer serverPlayer, LivingEntity entity, DamageSource damageSource);
    }

    interface PlayerHurtEntity {
        EventResult onPlayerHurtEntity(ServerPlayer serverPlayer, LivingEntity entity, DamageSource damageSource, MutableFloat damage);
    }

    interface BreedAnimal {
        EventResult onBreedAnimal(ServerLevel serverLevel, ServerPlayer serverPlayer, AgeableMob baby);
    }

    interface TameAnimal {
        EventResult onTameAnimal(Animal animal, Player player);
    }

    interface InteractWithEntity {
        EventResult onInteractWithEntity(Player player, Entity entity, InteractionHand hand);
    }

    interface TradeWithVillager {
        void onTradeWithVillager(Player player, Merchant merchant, MerchantOffer offer, ItemStack boughtStack);
    }

    interface EnterSection {
        /**
         * Fired whenever an entity crosses a chunk/section boundary.
         */
        void onEnterSection(Entity entity, long previousSectionPos, long newSectionPos);
    }

    interface Add {
        /**
         * Fired when an entity is added to a level (both client and server).
         */
        EventResult onAddEntity(Entity entity, Level level);
    }

    interface EndermanPlaceBlock {
        void onEndermanPlaceBlock(EnderMan enderman, Level level, BlockPos pos, BlockState placedState);
    }

    interface EndermanPickupBlock {
        void onEndermanPickupBlock(EnderMan enderman, Level level, BlockPos pos, BlockState pickedState);
    }

    interface ArmorStandInteract {
        EventResult onArmorStandInteract(ArmorStand armorStand, Player player, Vec3 location, InteractionHand hand, ItemStack stack, MutableObject<InteractionResult> result);
    }

    interface ArmorStandInteractPost {
        void onArmorStandInteractPost(ArmorStand armorStand, Player player, Vec3 location, InteractionHand hand, InteractionResult result);
    }

    interface ProjectileShoot {
        void onProjectileShoot(Projectile projectile, Entity shooter, float xRot, float yRot, float yOffset, float velocity, float inaccuracy);
    }
}