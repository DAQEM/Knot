package com.daqem.knot.test.menu;

import com.daqem.knot.test.registry.TestMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class SimpleTestMenu extends AbstractContainerMenu {

    public SimpleTestMenu(int syncId, Inventory inventory) {
        super(TestMenus.SIMPLE_TEST.get(), syncId);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}
