package com.daqem.knot.events.common.entity.player;

import com.daqem.knot.api.world.entity.IAbstractArrow;
import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableObject;

public interface PlayerEvent {

    Event<EntityHurtPlayer> ENTITY_HURT_PLAYER = EventFactory.createEventResult(EntityHurtPlayer.class);
    Event<PlayerHurtPlayer> PLAYER_HURT_PLAYER = EventFactory.createEventResult(PlayerHurtPlayer.class);

    Event<ShootProjectile> SHOOT_PROJECTILE = EventFactory.createLoop(ShootProjectile.class);
    Event<RodReelIn> ROD_REEL_IN = EventFactory.createLoop(RodReelIn.class);

    Event<BrewPotion> BREW_POTION = EventFactory.createLoop(BrewPotion.class);
    Event<AddEffect> ADD_EFFECT = EventFactory.createEventResult(AddEffect.class);
    Event<EnchantItem> ENCHANT_ITEM = EventFactory.createLoop(EnchantItem.class);
    Event<FishUpItem> FISH_UP_ITEM = EventFactory.createLoop(FishUpItem.class);
    Event<GrindItem> GRIND_ITEM = EventFactory.createLoop(GrindItem.class);
    Event<SmeltItem> SMELT_ITEM = EventFactory.createLoop(SmeltItem.class);
    Event<StripLog> STRIP_LOG = EventFactory.createEventResult(StripLog.class);
    Event<UseAnvil> USE_ANVIL = EventFactory.createLoop(UseAnvil.class);

    Event<Drink> DRINK = EventFactory.createEventResult(Drink.class);
    Event<Eat> EAT = EventFactory.createEventResult(Eat.class);

    Event<GetAttackSpeed> GET_ATTACK_SPEED = EventFactory.createEventResult(GetAttackSpeed.class);

    Event<Jump> JUMP = EventFactory.createLoop(Jump.class);
    Event<LandOnGround> LAND_ON_GROUND = EventFactory.createEventResult(LandOnGround.class);
    /**
     * Not cancellable on Minecraft Forge.
     */
    Event<BlockWithShield> BLOCK_WITH_SHIELD = EventFactory.createLoop(BlockWithShield.class);
    Event<ChangeDimension> CHANGE_DIMENSION = EventFactory.createLoop(ChangeDimension.class);

    Event<PlayerJoin> PLAYER_JOIN = EventFactory.createLoop(PlayerJoin.class);
    Event<PlayerQuit> PLAYER_QUIT = EventFactory.createLoop(PlayerQuit.class);
    Event<PlayerRespawn> PLAYER_RESPAWN = EventFactory.createLoop(PlayerRespawn.class);
    Event<PlayerClone> PLAYER_CLONE = EventFactory.createLoop(PlayerClone.class);

    Event<OpenMenu> OPEN_MENU = EventFactory.createLoop(OpenMenu.class);
    Event<CloseContainer> CLOSE_CONTAINER = EventFactory.createLoop(CloseContainer.class);
    Event<SaveData> SAVE_DATA = EventFactory.createLoop(SaveData.class);
    Event<LoadData> LOAD_DATA = EventFactory.createLoop(LoadData.class);
    Event<GetDisplayName> GET_DISPLAY_NAME = EventFactory.createLoop(GetDisplayName.class);
    Event<GetTabListName> GET_TAB_LIST_NAME = EventFactory.createLoop(GetTabListName.class);
    Event<IsInvulnerable> IS_INVULNERABLE = EventFactory.createEventResult(IsInvulnerable.class);

    interface EntityHurtPlayer {
        EventResult onEntityHurtPlayer(ServerPlayer serverPlayer, DamageSource damageSource, MutableFloat damage);
    }

    interface PlayerHurtPlayer {
        EventResult onPlayerHurtPlayer(ServerPlayer attacker, ServerPlayer defender, DamageSource damageSource, MutableFloat damage);
    }

    interface ShootProjectile {
        void onShootProjectile(ServerPlayer serverPlayer, IAbstractArrow arrow);
    }

    interface RodReelIn {
        void onRodReelIn(Player player, FishingHook fishingHook);
    }

    interface BrewPotion {
        void onBrewPotion(Player player, ItemStack potion, BrewingStandBlockEntity brewingStandBlockEntity);
    }

    interface AddEffect {
        EventResult onAddEffect(ServerPlayer serverPlayer, MobEffectInstance effect, Entity source);
    }

    interface EnchantItem {
        void onEnchantItem(ServerPlayer serverPlayer, ItemStack stack, int enchantmentCost);
    }

    interface FishUpItem {
        void onFishUpItem(ServerPlayer serverPlayer, ItemStack stack);
    }

    interface GrindItem {
        void onGrindItem(Player player, ItemStack stack, int experience);
    }

    interface SmeltItem {
        void onSmeltItem(ServerPlayer serverPlayer, Recipe<?> recipe, ItemStack stack, BlockPos furnacePos, Level level);
    }

    interface StripLog {
        EventResult onStripLog(Player player, InteractionHand hand, ItemStack stack, BlockPos pos, BlockState blockState, Level level);
    }

    interface UseAnvil {
        void onUseAnvil(Player player, ItemStack stack, int cost);
    }

    interface Drink {
        EventResult onDrink(Player player, ItemStack itemStack);
    }

    interface Eat {
        EventResult onEat(Player player, ItemStack itemStack);
    }

    interface GetAttackSpeed {
        EventResult onGetAttackSpeed(Player player, ItemStack itemStack, MutableFloat attackSpeed);
    }

    interface Jump {
        void onJump(Player player);
    }

    interface LandOnGround {
        EventResult onLandOnGround(Player player, double fallDistance);
    }

    interface BlockWithShield {
        void onBlockWithShield(Player player, DamageSource source, float amount);
    }

    interface ChangeDimension {
        void onChangeDimension(ServerPlayer player, ResourceKey<Level> from, ResourceKey<Level> to);
    }

    interface PlayerJoin {
        void onPlayerJoin(ServerPlayer player);
    }

    interface PlayerQuit {
        void onPlayerQuit(ServerPlayer player);
    }

    interface PlayerRespawn {
        void onPlayerRespawn(ServerPlayer player, boolean conqueredEnd);
    }

    interface PlayerClone {
        void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wasDeath);
    }

    interface OpenMenu {
        void onOpenMenu(ServerPlayer player, MenuProvider provider);
    }

    interface CloseContainer {
        void onCloseContainer(ServerPlayer player);
    }

    interface SaveData {
        void onSaveData(ServerPlayer player, ValueOutput output);
    }

    interface LoadData {
        void onLoadData(ServerPlayer player, ValueInput input);
    }

    interface GetDisplayName {
        void onGetDisplayName(Player player, MutableObject<Component> displayName);
    }

    interface GetTabListName {
        void onGetTabListName(ServerPlayer player, MutableObject<Component> displayName);
    }

    interface IsInvulnerable {
        /**
         * Return {@link EventResult#INTERRUPT_TRUE} to force invulnerability, otherwise {@link EventResult#PASS}.
         */
        EventResult isInvulnerable(ServerPlayer player, ServerLevel level, DamageSource source);
    }
}