package com.daqem.knot.events.common.item;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;

public interface ItemEvent {

    Event<DropItem> DROP_ITEM = EventFactory.createEventResult(DropItem.class);
    Event<CraftItem> CRAFT_ITEM = EventFactory.createLoop(CraftItem.class);
    Event<HurtItem> HURT_ITEM = EventFactory.createEventResult(HurtItem.class);
    Event<ThrowItem> THROW_ITEM = EventFactory.createLoop(ThrowItem.class);
    Event<UseItem> USE_ITEM = EventFactory.createEventResult(UseItem.class);
    Event<PickupItem> PICKUP_ITEM = EventFactory.createLoop(PickupItem.class);
    Event<FillBucket> FILL_BUCKET = EventFactory.createLoop(FillBucket.class);
    Event<EmptyBucket> EMPTY_BUCKET = EventFactory.createEventResult(EmptyBucket.class);
    Event<ItemBreak> ITEM_BREAK = EventFactory.createLoop(ItemBreak.class);
    Event<UseItemPost> USE_ITEM_POST = EventFactory.createLoop(UseItemPost.class);
    Event<SmithingAssemble> SMITHING_ASSEMBLE = EventFactory.createLoop(SmithingAssemble.class);

    interface DropItem {
        EventResult onDropItem(Player player, ItemEntity itemEntity);
    }

    interface CraftItem {
        void onCraftItem(ServerPlayer serverPlayer, Recipe<?> recipe, ItemStack stack);
    }

    interface HurtItem {
        EventResult onHurtItem(ServerPlayer serverPlayer, ItemStack itemStack, MutableInt damage);
    }

    interface ThrowItem {
        void onThrowItem(ServerPlayer serverPlayer, ThrowableItemProjectile projectile);
    }

    interface UseItem {
        EventResult onUseItem(Level level, Player player, InteractionHand hand, ItemStack itemStack);
    }

    interface PickupItem {
        void onPickupItem(Player player, ItemEntity itemEntity);
    }

    interface FillBucket {
        void onFillBucket(Player player, ItemStack filledBucket, Level level, BlockPos pos, BlockState fluidState);
    }

    interface EmptyBucket {
        EventResult onEmptyBucket(Player player, ItemStack emptyBucket, Level level, BlockPos pos, BlockState fluidState);
    }

    interface ItemBreak {
        void onItemBreak(ServerPlayer serverPlayer, ItemStack brokenItem);
    }

    interface UseItemPost {
        void onUseItemPost(Level level, Player player, InteractionHand hand, ItemStack stack, MutableObject<InteractionResultHolder<ItemStack>> result);
    }

    interface SmithingAssemble {
        void onSmithingAssemble(SmithingTransformRecipe recipe, SmithingRecipeInput input, HolderLookup.Provider registries, ItemStack result);
    }
}