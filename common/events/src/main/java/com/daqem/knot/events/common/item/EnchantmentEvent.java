package com.daqem.knot.events.common.item;

import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public interface EnchantmentEvent {

    Event<CanEnchant> CAN_ENCHANT = EventFactory.createEventResult(CanEnchant.class);

    Event<CanEnchant> CAN_APPLY_AT_TABLE = EventFactory.createEventResult(CanEnchant.class);

    interface CanEnchant {
        EventResult onCanEnchant(Enchantment enchantment, ItemStack stack, boolean original);
    }
}
