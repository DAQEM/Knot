package com.daqem.knot.client.viewer;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RecipeViewerTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Item components are bound when a world loads; stacks in these tests only need the item.
        BuiltInRegistries.ITEM.listElements().forEach(item -> item.bindComponents(DataComponentMap.EMPTY));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("knot_test", path);
    }

    private static RecipeViewer.Recipe recipe(String path, ItemStack input, ItemStack output) {
        return new RecipeViewer.Recipe(id(path), Component.literal(path), input, output);
    }

    @Test
    void refreshReadsTheSupplierAgain() {
        List<RecipeViewer.Recipe> data = new ArrayList<>(List.of(recipe("a", ItemStack.EMPTY, new ItemStack(Items.DIAMOND))));
        RecipeViewer.registerCategory(new RecipeViewer.Category(id("refresh"), Component.literal("Refresh"),
                () -> new ItemStack(Items.BOOK), () -> data));
        RecipeViewer.refresh(id("refresh"));
        assertEquals(1, RecipeViewer.recipes(id("refresh")).size());

        data.add(recipe("b", new ItemStack(Items.BOOK), new ItemStack(Items.EMERALD)));
        assertEquals(1, RecipeViewer.recipes(id("refresh")).size(), "Lookups use the snapshot until a refresh");
        RecipeViewer.refresh(id("refresh"));
        assertEquals(2, RecipeViewer.recipes(id("refresh")).size());

        RecipeViewer.refresh(id("unknown"));
        assertTrue(RecipeViewer.recipes(id("unknown")).isEmpty());
    }

    @Test
    void lookupsMatchInputsAndOutputsByItem() {
        var named = new ItemStack(Items.DIAMOND);
        named.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Shiny"));
        var listing = new RecipeViewer.Listing(new RecipeViewer.Category(id("lookup"), Component.literal("Lookup"),
                () -> ItemStack.EMPTY, () -> List.of(
                recipe("diamond", new ItemStack(Items.BOOK), named),
                recipe("emerald", ItemStack.EMPTY, new ItemStack(Items.EMERALD)))));
        listing.reload();
        assertEquals(List.of(id("diamond")), listing.producing(new ItemStack(Items.DIAMOND)).stream().map(RecipeViewer.Recipe::id).toList());
        assertEquals(List.of(id("diamond")), listing.using(new ItemStack(Items.BOOK)).stream().map(RecipeViewer.Recipe::id).toList());
        assertTrue(listing.using(new ItemStack(Items.EMERALD)).isEmpty(), "Output-only entries have no uses");
        assertTrue(listing.producing(ItemStack.EMPTY).isEmpty());
    }

    @Test
    void aFailingSupplierKeepsTheLastList() {
        var fail = new AtomicReference<Boolean>(false);
        var listing = new RecipeViewer.Listing(new RecipeViewer.Category(id("failing"), Component.literal("Failing"),
                () -> ItemStack.EMPTY, () -> {
            if (fail.get()) throw new IllegalStateException("broken");
            return List.of(recipe("kept", ItemStack.EMPTY, new ItemStack(Items.STONE)));
        }));
        listing.reload();
        fail.set(true);
        listing.reload();
        assertEquals(1, listing.recipes().size());
    }

    @Test
    void categoriesWithoutAHandlerIgnoreClicks() {
        var plain = new RecipeViewer.Category(id("plain"), Component.literal("Plain"), () -> ItemStack.EMPTY, List::of);
        assertNull(plain.onClick());
        assertFalse(new RecipeViewer.Listing(plain).click(recipe("x", ItemStack.EMPTY, new ItemStack(Items.STONE))));
        var clickable = plain.withClick(recipe -> {});
        assertNotNull(clickable.onClick());
        assertEquals(plain.id(), clickable.id());
    }

    @Test
    void duplicateCategoriesAreRejected() {
        var category = new RecipeViewer.Category(id("duplicate"), Component.literal("D"), () -> ItemStack.EMPTY, List::of);
        RecipeViewer.registerCategory(category);
        assertThrows(IllegalArgumentException.class, () -> RecipeViewer.registerCategory(category));
    }
}
