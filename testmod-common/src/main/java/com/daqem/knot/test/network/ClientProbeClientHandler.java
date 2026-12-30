package com.daqem.knot.test.network;

import com.daqem.knot.Knot;
import com.daqem.knot.api.platform.Platform;
import com.daqem.knot.client.KnotModClient;
import com.daqem.knot.networking.ClientboundContext;
import com.daqem.knot.test.client.TestAssetReloadListener;
import com.daqem.knot.test.client.TestClientEventTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class ClientProbeClientHandler {

    private ClientProbeClientHandler() {
    }

    public static void handle(@NotNull ClientProbeRequestPayload payload, @NotNull ClientboundContext context) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            String result = evaluate(mc, payload.action());
            Knot.NETWORKING.sendToServer(new ClientProbeResponsePayload(payload.requestId(), result));
        });
    }

    private static String evaluate(Minecraft mc, String action) {
        if (action.equals("features")) return com.daqem.knot.test.client.ClientFeatures.probe();
        if (action.equals("viewer")) return com.daqem.knot.test.client.ClientFeatures.viewerProbe();
        if (action.equals("viewer_clicked")) return com.daqem.knot.test.client.ClientFeatures.clicked();
        if (action.equals("translation")) return com.daqem.knot.test.client.ClientFeatures.translation();
        if (action.startsWith("ping:")) {
            String echo = action.substring("ping:".length());
            boolean canSend = Knot.NETWORKING.canSendToServer(ClientProbeResponsePayload.TYPE);
            return "echo=" + echo + " can_send_to_server=" + canSend;
        }
        if (action.equals("platform")) {
            return "platform=" + Platform.INFO.getPlatform()
                    + " env=" + Platform.INFO.getEnvironment()
                    + " mc=" + Platform.INFO.getMinecraftVersion()
                    + " knot_loaded=" + Platform.INFO.isModLoaded("knot")
                    + " mod_count=" + Platform.INFO.getAllMods().size()
                    + " asset_reloads=" + TestAssetReloadListener.INSTANCE.getReloadCount()
                    + " asset_overrides=" + TestAssetReloadListener.INSTANCE.getLastOverrideCount();
        }
        if (action.equals("events")) {
            return "lifecycle=" + TestClientEventTracker.get("lifecycle_started")
                    + " level_load=" + TestClientEventTracker.get("level_load")
                    + " player_join=" + TestClientEventTracker.get("player_join")
                    + " tick_pre=" + TestClientEventTracker.get("client_tick_pre")
                    + " tick_post=" + TestClientEventTracker.get("client_tick_post")
                    + " level_tick_pre=" + TestClientEventTracker.get("client_level_tick_pre")
                    + " level_tick_post=" + TestClientEventTracker.get("client_level_tick_post")
                    + " player_tick_pre=" + TestClientEventTracker.get("client_player_tick_pre")
                    + " player_tick_post=" + TestClientEventTracker.get("client_player_tick_post")
                    + " hud=" + TestClientEventTracker.get("hud_render")
                    + " recipe_update=" + TestClientEventTracker.get("recipe_update");
        }
        if (action.equals("reset_ui_events")) {
            TestClientEventTracker.resetUiAndChat();
            return "ok=true";
        }
        if (action.equals("ui_events")) {
            return "before_open=" + TestClientEventTracker.get("screen_before_open")
                    + " before_init=" + TestClientEventTracker.get("screen_before_init")
                    + " after_init=" + TestClientEventTracker.get("screen_after_init")
                    + " before_render=" + TestClientEventTracker.get("screen_before_render")
                    + " after_render=" + TestClientEventTracker.get("screen_after_render")
                    + " container_fg=" + TestClientEventTracker.get("screen_container_fg")
                    + " raw_key=" + TestClientEventTracker.get("raw_key")
                    + " raw_mouse_pre=" + TestClientEventTracker.get("raw_mouse_pre")
                    + " raw_mouse_post=" + TestClientEventTracker.get("raw_mouse_post")
                    + " raw_scroll=" + TestClientEventTracker.get("raw_scroll")
                    + " screen_key_pre=" + TestClientEventTracker.get("screen_key_pre")
                    + " screen_key_post=" + TestClientEventTracker.get("screen_key_post")
                    + " screen_mouse_pre=" + TestClientEventTracker.get("screen_mouse_pre")
                    + " screen_mouse_post=" + TestClientEventTracker.get("screen_mouse_post")
                    + " screen_scroll_pre=" + TestClientEventTracker.get("screen_scroll_pre")
                    + " screen_scroll_post=" + TestClientEventTracker.get("screen_scroll_post")
                    + " chat_send=" + TestClientEventTracker.get("chat_send")
                    + " chat_receive=" + TestClientEventTracker.get("chat_receive")
                    + " chat_system=" + TestClientEventTracker.get("chat_system");
        }
        if (action.equals("box_pos")) {
            BlockPos pos = TestClientEventTracker.getLastBoxPos();
            if (pos == null) {
                return "box_pos=none";
            }
            return "box_pos=" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        }
        if (action.startsWith("set_cancel_screen:")) {
            boolean cancel = Boolean.parseBoolean(action.substring("set_cancel_screen:".length()));
            TestClientEventTracker.setCancelScreenOpen(cancel);
            return "cancel_screen=" + cancel;
        }
        if (action.startsWith("click_command:")) {
            // Runs a command like a click event does. Opens a confirmation screen when it is restricted or unknown.
            if (mc.getConnection() == null) {
                return "error=no_connection";
            }
            mc.getConnection().sendUnattendedCommand(action.substring("click_command:".length()), null);
            return "confirm=" + (mc.gui.screen() instanceof ConfirmScreen);
        }
        if (action.equals("item_overrides")) {
            return testItemOverrides(mc);
        }
        return "error=unknown_action:" + action;
    }

    private static String testItemOverrides(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null) {
            return "error=no_level";
        }
        var mgr = KnotModClient.ITEM_OVERRIDE_MANAGER;
        var enchantLookup = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<String> failures = new ArrayList<>();
        int passed = 0;
        int total = 0;

        // 1. CustomName exact: stick named "Wand" -> minecraft:blaze_rod
        total++;
        ItemStack wand = new ItemStack(Items.STICK);
        wand.set(DataComponents.CUSTOM_NAME, Component.literal("Wand"));
        if (checkOverride(mgr.getOverrideModel(wand, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:blaze_rod", "custom_name_exact", failures)) {
            passed++;
        }

        // 2. CustomName regex: gold_nugget named "GoldCoin" -> minecraft:sunflower
        total++;
        ItemStack coin = new ItemStack(Items.GOLD_NUGGET);
        coin.set(DataComponents.CUSTOM_NAME, Component.literal("GoldCoin"));
        if (checkOverride(mgr.getOverrideModel(coin, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:sunflower", "custom_name_regex", failures)) {
            passed++;
        }

        // 3. StackSize: 64 apples -> minecraft:golden_apple
        total++;
        ItemStack apples = new ItemStack(Items.APPLE, 64);
        if (checkOverride(mgr.getOverrideModel(apples, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:golden_apple", "stack_size", failures)) {
            passed++;
        }

        // 4. Damage: wooden_pickaxe at >=50% damage -> minecraft:stick
        total++;
        ItemStack damagedPick = new ItemStack(Items.WOODEN_PICKAXE);
        damagedPick.setDamageValue(damagedPick.getMaxDamage() / 2 + 1);
        if (checkOverride(mgr.getOverrideModel(damagedPick, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:stick", "damage", failures)) {
            passed++;
        }

        // 5. DisplayContext: iron_ingot in GUI -> minecraft:emerald; in GROUND -> null
        total++;
        ItemStack ingot = new ItemStack(Items.IRON_INGOT);
        Identifier guiModel = mgr.getOverrideModel(ingot, level, mc.player, 0, ItemDisplayContext.GUI);
        Identifier groundModel = mgr.getOverrideModel(ingot, level, mc.player, 0, ItemDisplayContext.GROUND);
        if (Identifier.parse("minecraft:emerald").equals(guiModel) && groundModel == null) {
            passed++;
        } else {
            failures.add("display_context(gui=" + guiModel + ",ground=" + groundModel + ")");
        }

        // 6. Component presence: unbreakable diamond_chestplate -> minecraft:netherite_chestplate
        total++;
        ItemStack unbreakableChest = new ItemStack(Items.DIAMOND_CHESTPLATE);
        unbreakableChest.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        if (checkOverride(mgr.getOverrideModel(unbreakableChest, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:netherite_chestplate", "component_presence", failures)) {
            passed++;
        }

        // 7. Component value: potion with minecraft:invisibility -> minecraft:glass_bottle
        total++;
        ItemStack invisPotion = new ItemStack(Items.POTION);
        invisPotion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.INVISIBILITY));
        if (checkOverride(mgr.getOverrideModel(invisPotion, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:glass_bottle", "component_value", failures)) {
            passed++;
        }

        // 8. Enchantment: iron_sword with sharpness 1 -> minecraft:diamond_sword
        total++;
        ItemStack sharpSword = new ItemStack(Items.IRON_SWORD);
        Holder<Enchantment> sharpness = enchantLookup.getOrThrow(Enchantments.SHARPNESS);
        sharpSword.enchant(sharpness, 1);
        if (checkOverride(mgr.getOverrideModel(sharpSword, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:diamond_sword", "enchantment", failures)) {
            passed++;
        }

        // 9. StoredEnchantment: enchanted_book with mending -> minecraft:experience_bottle
        total++;
        ItemStack mendingBook = new ItemStack(Items.ENCHANTED_BOOK);
        Holder<Enchantment> mending = enchantLookup.getOrThrow(Enchantments.MENDING);
        ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(mending, 1);
        mendingBook.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        if (checkOverride(mgr.getOverrideModel(mendingBook, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:experience_bottle", "stored_enchantment", failures)) {
            passed++;
        }

        // 10. Combined: 32 slime_ball named "Bouncy" -> minecraft:magma_cream
        total++;
        ItemStack bouncySlime = new ItemStack(Items.SLIME_BALL, 32);
        bouncySlime.set(DataComponents.CUSTOM_NAME, Component.literal("Bouncy"));
        if (checkOverride(mgr.getOverrideModel(bouncySlime, level, mc.player, 0, ItemDisplayContext.GUI), "minecraft:magma_cream", "combined", failures)) {
            passed++;
        }

        // 11. Negative case: plain stick -> null
        total++;
        Identifier plainStick = mgr.getOverrideModel(new ItemStack(Items.STICK), level, mc.player, 0, ItemDisplayContext.GUI);
        if (plainStick == null) {
            passed++;
        } else {
            failures.add("plain_stick(" + plainStick + ")");
        }

        return "passed=" + passed + "/" + total + (failures.isEmpty() ? "" : " failures=" + String.join(",", failures));
    }

    private static boolean checkOverride(Identifier actual, String expected, String name, List<String> failures) {
        if (Identifier.parse(expected).equals(actual)) {
            return true;
        }
        failures.add(name + "(expected=" + expected + ",actual=" + actual + ")");
        return false;
    }
}
