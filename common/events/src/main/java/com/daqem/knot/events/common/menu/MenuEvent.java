package com.daqem.knot.events.common.menu;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface MenuEvent {

    Event<CraftingResult> CRAFTING_RESULT = EventFactory.createLoop(CraftingResult.class);
    Event<EnchantmentSlotsChanged> ENCHANTMENT_SLOTS_CHANGED = EventFactory.createLoop(EnchantmentSlotsChanged.class);
    Event<EnchantmentClick> ENCHANTMENT_CLICK = EventFactory.createEventResult(EnchantmentClick.class);
    Event<GrindstoneSlotsChanged> GRINDSTONE_SLOTS_CHANGED = EventFactory.createLoop(GrindstoneSlotsChanged.class);
    Event<GrindstoneResult> GRINDSTONE_RESULT = EventFactory.createLoop(GrindstoneResult.class);
    Event<AnvilResult> ANVIL_RESULT = EventFactory.createEventResult(AnvilResult.class);
    Event<SmithingResult> SMITHING_RESULT = EventFactory.createEventResult(SmithingResult.class);
    Event<ItemCombinerSlotsChanged> ITEM_COMBINER_SLOTS_CHANGED = EventFactory.createLoop(ItemCombinerSlotsChanged.class);

    interface CraftingResult {
        void onCraftingResult(AbstractContainerMenu menu, Level level, Player player, CraftingContainer container, ResultContainer resultSlots, @Nullable RecipeHolder<CraftingRecipe> recipeHint);
    }

    interface EnchantmentSlotsChanged {
        void onEnchantmentSlotsChanged(EnchantmentMenu menu, Container container, @Nullable Player player);
    }

    interface EnchantmentClick {
        EventResult onEnchantmentClick(EnchantmentMenu menu, Player player, int buttonId);
    }

    interface GrindstoneSlotsChanged {
        void onGrindstoneSlotsChanged(GrindstoneMenu menu, Container container, @Nullable Player player);
    }

    interface GrindstoneResult {
        void onGrindstoneResult(GrindstoneMenu menu, Container repairSlots, Container resultSlots, @Nullable Player player);
    }

    interface AnvilResult {
        EventResult onAnvilResult(AnvilMenu menu, Player player, Container inputSlots, ResultContainer resultSlots);
    }

    interface SmithingResult {
        EventResult onSmithingResult(SmithingMenu menu, Player player, Container inputSlots, ResultContainer resultSlots);
    }

    interface ItemCombinerSlotsChanged {
        void onItemCombinerSlotsChanged(ItemCombinerMenu menu, Player player, Container container);
    }
}
