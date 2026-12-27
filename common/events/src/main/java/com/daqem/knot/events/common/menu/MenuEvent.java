package com.daqem.knot.events.common.menu;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.jetbrains.annotations.Nullable;

public interface MenuEvent {

    Event<CraftingResult> CRAFTING_RESULT = EventFactory.createLoop(CraftingResult.class);
    Event<AnvilCreateResult> ANVIL_CREATE_RESULT = EventFactory.createEventResult(AnvilCreateResult.class);
    Event<SmithingCreateResult> SMITHING_CREATE_RESULT = EventFactory.createEventResult(SmithingCreateResult.class);
    Event<SmithingAssemble> SMITHING_ASSEMBLE = EventFactory.createLoop(SmithingAssemble.class);
    Event<GrindstoneCreateResult> GRINDSTONE_CREATE_RESULT = EventFactory.createLoop(GrindstoneCreateResult.class);
    Event<GrindstoneSlotsChanged> GRINDSTONE_SLOTS_CHANGED = EventFactory.createLoop(GrindstoneSlotsChanged.class);
    Event<ItemCombinerSlotsChanged> ITEM_COMBINER_SLOTS_CHANGED = EventFactory.createLoop(ItemCombinerSlotsChanged.class);
    Event<EnchantmentClickButton> ENCHANTMENT_CLICK_BUTTON = EventFactory.createEventResult(EnchantmentClickButton.class);
    Event<EnchantmentSlotsChanged> ENCHANTMENT_SLOTS_CHANGED = EventFactory.createLoop(EnchantmentSlotsChanged.class);

    interface CraftingResult {
        void onCraftingResult(AbstractContainerMenu menu, ServerLevel level, Player player, CraftingContainer container, ResultContainer resultSlots, @Nullable RecipeHolder<CraftingRecipe> recipeHint);
    }

    interface AnvilCreateResult {
        EventResult onAnvilCreateResult(AnvilMenu menu, Player player, Container inputSlots, ResultContainer resultSlots);
    }

    interface SmithingCreateResult {
        EventResult onSmithingCreateResult(SmithingMenu menu, Player player, Container inputSlots, ResultContainer resultSlots);
    }

    interface SmithingAssemble {
        void onSmithingAssemble(SmithingTransformRecipe recipe, SmithingRecipeInput input, ItemStack result);
    }

    interface GrindstoneCreateResult {
        void onGrindstoneCreateResult(GrindstoneMenu menu, @Nullable ServerPlayer player, Container repairSlots, Container resultSlots);
    }

    interface GrindstoneSlotsChanged {
        void onGrindstoneSlotsChanged(GrindstoneMenu menu, @Nullable ServerPlayer player, Container repairSlots, Container changedContainer);
    }

    interface ItemCombinerSlotsChanged {
        void onItemCombinerSlotsChanged(ItemCombinerMenu menu, Player player, Container changedContainer);
    }

    interface EnchantmentClickButton {
        EventResult onEnchantmentClickButton(EnchantmentMenu menu, Player player, int buttonId);
    }

    interface EnchantmentSlotsChanged {
        void onEnchantmentSlotsChanged(EnchantmentMenu menu, @Nullable ServerPlayer player, Container changedContainer);
    }
}
