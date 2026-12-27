package com.daqem.knot.events.common.item;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public interface EnchantmentEvent {

    Event<CanEnchant> CAN_ENCHANT = EventFactory.createEventResult(CanEnchant.class);
    Event<IsSupportedItem> IS_SUPPORTED_ITEM = EventFactory.createEventResult(IsSupportedItem.class);

    interface CanEnchant {
        /**
         * Return {@link EventResult#INTERRUPT_TRUE} to force allow, {@link EventResult#INTERRUPT_FALSE} to force deny,
         * or {@link EventResult#PASS} to keep vanilla behavior.
         */
        EventResult canEnchant(Enchantment enchantment, ItemStack stack, boolean original);
    }

    interface IsSupportedItem {
        /**
         * Return {@link EventResult#INTERRUPT_TRUE} to force allow, {@link EventResult#INTERRUPT_FALSE} to force deny,
         * or {@link EventResult#PASS} to keep vanilla behavior.
         */
        EventResult isSupportedItem(Enchantment enchantment, ItemStack stack, boolean original);
    }
}
