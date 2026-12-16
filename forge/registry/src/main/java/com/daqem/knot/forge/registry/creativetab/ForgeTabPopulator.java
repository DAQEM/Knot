package com.daqem.knot.forge.registry.creativetab;

import com.daqem.knot.registry.creativetab.TabPopulator;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.Arrays;

public class ForgeTabPopulator implements TabPopulator {

    private final BuildCreativeModeTabContentsEvent event;

    public ForgeTabPopulator(BuildCreativeModeTabContentsEvent event) {
        this.event = event;
    }

    @Override
    public HolderLookup.Provider getLookup() {
        return event.getParameters().holders();
    }

    @Override
    public void add(ItemLike... items) {
        for (ItemLike item : items) {
            event.accept(item);
        }
    }

    @Override
    public void add(ItemStack... stacks) {
        for (ItemStack stack : stacks) {
            event.accept(stack);
        }
    }

    @Override
    public void addAfter(ItemLike target, ItemLike... items) {
        addAfter(new ItemStack(target), toStacks(items));
    }

    @Override
    public void addAfter(ItemStack target, ItemStack... stacks) {
        ItemStack previous = target;
        for (ItemStack stack : stacks) {
            event.getEntries().putAfter(previous, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            previous = stack;
        }
    }

    @Override
    public void addBefore(ItemLike target, ItemLike... items) {
        addBefore(new ItemStack(target), toStacks(items));
    }

    @Override
    public void addBefore(ItemStack target, ItemStack... stacks) {
        for (ItemStack stack : stacks) {
            event.getEntries().putBefore(target, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    private static ItemStack[] toStacks(ItemLike[] items) {
        return Arrays.stream(items).map(ItemStack::new).toArray(ItemStack[]::new);
    }
}
