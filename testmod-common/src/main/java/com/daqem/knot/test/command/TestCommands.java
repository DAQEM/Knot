package com.daqem.knot.test.command;

import com.daqem.knot.Knot;
import com.daqem.knot.api.platform.Platform;
import com.daqem.knot.api.util.EntityHooks;
import com.daqem.knot.api.world.entity.player.KnotServerPlayer;
import com.daqem.knot.api.world.level.ILevel;
import com.daqem.knot.events.Event;
import com.daqem.knot.events.EventFactory;
import com.daqem.knot.events.EventPriority;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.common.item.EnchantmentEvent;
import com.daqem.knot.test.Test;
import com.daqem.knot.test.event.TestEventTracker;
import com.daqem.knot.test.menu.BoxOfSecretsMenu;
import com.daqem.knot.test.menu.SimpleTestMenu;
import com.daqem.knot.test.network.ClientProbeRequestPayload;
import com.daqem.knot.test.network.ClientProbeStore;
import com.daqem.knot.test.registry.TestCreativeTabs;
import com.daqem.knot.test.registry.TestItems;
import com.daqem.knot.test.resource.TestDataReloadListener;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestCommands {

    private static final AtomicBoolean SCHEDULED_TASK_RAN = new AtomicBoolean(false);
    private static final UUID FAKE_PLAYER_UUID = UUID.fromString("11111111-2222-3333-4444-555555555555");

    private TestCommands() {
    }

    /**
     * Exposes the burn duration a furnace uses, which both loaders patch for custom fuels.
     */
    private static final class BurnTimeProbe extends FurnaceBlockEntity {

        private BurnTimeProbe() {
            super(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        }

        @Override
        protected int getBurnDuration(@NotNull ItemStack fuel) {
            return super.getBurnDuration(fuel);
        }
    }

    private static ItemStack craftWithLapis(ServerLevel level, ItemStack stack) {
        NonNullList<ItemStack> items = NonNullList.of(ItemStack.EMPTY, stack, new ItemStack(Items.LAPIS_LAZULI));
        // The menu is only told about changes, and there are none
        CraftingContainer container = new TransientCraftingContainer(null, 2, 1, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, container, level)
                .map(recipe -> recipe.assemble(container, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static boolean offersSharpness(ItemStack stack) {
        return EnchantmentHelper.getAvailableEnchantmentResults(1, stack, false).stream()
                .anyMatch(entry -> entry.enchantment == Enchantments.SHARPNESS);
    }

    private static boolean testTableEnchantment() {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        if (!offersSharpness(sword)) return false;

        AtomicInteger calls = new AtomicInteger();
        EnchantmentEvent.CanEnchant denySharpness = (enchantment, stack, original) -> {
            if (stack != sword || enchantment != Enchantments.SHARPNESS) return EventResult.PASS;
            calls.incrementAndGet();
            return EventResult.INTERRUPT_FALSE;
        };
        Knot.Events.Enchantment.CAN_APPLY_AT_TABLE.register(denySharpness);
        try {
            return !offersSharpness(sword) && calls.get() == 1;
        } finally {
            Knot.Events.Enchantment.CAN_APPLY_AT_TABLE.unregister(denySharpness);
        }
    }

    @FunctionalInterface
    public interface PriorityTestCallback {
        EventResult run(List<String> order);
    }

    public static void register() {
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("knot_test")
                        .then(Commands.literal("reload_count")
                                .executes(ctx -> {
                                    int count = TestDataReloadListener.INSTANCE.getReloadCount();
                                    int resources = TestDataReloadListener.INSTANCE.getLastResourceCount();
                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("reload_count=" + count + " resources=" + resources),
                                            false
                                    );
                                    return count;
                                }))
                        .then(Commands.literal("reset")
                                .executes(ctx -> {
                                    TestEventTracker.resetTransient();
                                    ClientProbeStore.clearAll();
                                    SCHEDULED_TASK_RAN.set(false);
                                    ctx.getSource().sendSuccess(() -> Component.literal("reset=ok"), false);
                                    return 1;
                                }))
                        .then(Commands.literal("flag")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    boolean val = BoolArgumentType.getBool(ctx, "value");
                                                    TestEventTracker.setFlag(name, val);
                                                    ctx.getSource().sendSuccess(
                                                            () -> Component.literal("flag=" + name + " value=" + val),
                                                            false
                                                    );
                                                    return 1;
                                                }))))
                        .then(Commands.literal("event_count")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            int count = TestEventTracker.get(name);
                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal("event=" + name + " count=" + count),
                                                    false
                                            );
                                            return count;
                                        })))
                        .then(Commands.literal("event_meta")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            String val = TestEventTracker.getMeta(name);
                                            ctx.getSource().sendSuccess(
                                                    () -> Component.literal("meta=" + name + " value=" + val),
                                                    false
                                            );
                                            return val.isEmpty() ? 0 : 1;
                                        })))
                        .then(Commands.literal("platform")
                                .executes(ctx -> {
                                    boolean hasKnot = Platform.INFO.isModLoaded("knot");
                                    boolean hasModInfo = Platform.INFO.getMod("knot").isPresent();
                                    boolean foldersOk = Platform.INFO.getConfigFolder() != null
                                            && Platform.INFO.getGameFolder() != null
                                            && Platform.INFO.getModsFolder() != null;
                                    String msg = "platform=" + Platform.INFO.getPlatform()
                                            + " env=" + Platform.INFO.getEnvironment()
                                            + " mc=" + Platform.INFO.getMinecraftVersion()
                                            + " knot_loaded=" + hasKnot
                                            + " mod_info=" + hasModInfo
                                            + " mod_count=" + Platform.INFO.getAllMods().size()
                                            + " folders_ok=" + foldersOk;
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return (hasKnot && hasModInfo && foldersOk) ? 1 : 0;
                                }))
                        .then(Commands.literal("check_creative_tabs")
                                .executes(ctx -> {
                                    ServerLevel level = ctx.getSource().getLevel();
                                    CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, level.registryAccess());
                                    CreativeModeTab customTab = TestCreativeTabs.TEST_TAB.get();
                                    boolean customHasItem = customTab.getDisplayItems().stream()
                                            .anyMatch(s -> s.is(TestItems.TEST_ITEM.get()));
                                    CreativeModeTab naturalTab = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(
                                            ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("natural_blocks"))
                                    );
                                    List<Item> naturalItems = naturalTab.getDisplayItems().stream()
                                            .map(ItemStack::getItem)
                                            .toList();
                                    boolean naturalHasItem = naturalItems.contains(TestItems.TEST_ITEM.get());
                                    boolean naturalHasBlock = naturalItems.contains(TestItems.TEST_BLOCK_ITEM.get());
                                    boolean naturalHasHorn = naturalItems.contains(TestItems.TEST_HORN.get());
                                    int dirtIdx = naturalItems.indexOf(Items.DIRT);
                                    int hornIdx = naturalItems.indexOf(TestItems.TEST_HORN.get());
                                    int blockIdx = naturalItems.indexOf(TestItems.TEST_BLOCK_ITEM.get());
                                    boolean orderOk = dirtIdx >= 0 && hornIdx >= 0 && blockIdx >= 0
                                            && hornIdx < dirtIdx && blockIdx > dirtIdx;
                                    String msg = "custom_has_item=" + customHasItem
                                            + " natural_has_item=" + naturalHasItem
                                            + " natural_has_block=" + naturalHasBlock
                                            + " natural_has_horn=" + naturalHasHorn
                                            + " order_ok=" + orderOk;
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return (customHasItem && naturalHasItem && naturalHasBlock && naturalHasHorn && orderOk) ? 1 : 0;
                                }))
                        .then(Commands.literal("test_fuel")
                                .executes(ctx -> {
                                    ItemStack stack = new ItemStack(TestItems.TEST_ITEM.get());
                                    int burnTime = new BurnTimeProbe().getBurnDuration(stack);
                                    String msg = "has_fuel=" + AbstractFurnaceBlockEntity.isFuel(stack) + " burn_time=" + burnTime;
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return burnTime;
                                }))
                        .then(Commands.literal("test_table_enchantment")
                                .executes(ctx -> {
                                    boolean ok = testTableEnchantment();
                                    ctx.getSource().sendSuccess(() -> Component.literal("table_enchantment=" + (ok ? "ok" : "failed")), false);
                                    return ok ? 1 : 0;
                                }))
                        .then(Commands.literal("test_nbt_recipe")
                                .executes(ctx -> {
                                    ServerLevel level = ctx.getSource().getLevel();

                                    // 1. Matching enchanted book (lure 1) + lapis -> knot_test:test_item
                                    ItemStack lureBook = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.FISHING_SPEED, 1));
                                    boolean matchedExpected = craftWithLapis(level, lureBook).is(TestItems.TEST_ITEM.get());

                                    // 2. Wrong enchantment book (sharpness 1) + lapis -> must NOT match
                                    ItemStack sharpBook = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.SHARPNESS, 1));
                                    boolean wrongMatched = !craftWithLapis(level, sharpBook).isEmpty();

                                    // 3. Plain enchanted book (no stored enchants) + lapis -> must NOT match
                                    boolean plainMatched = !craftWithLapis(level, new ItemStack(Items.ENCHANTED_BOOK)).isEmpty();

                                    String msg = "matched=" + matchedExpected + " wrong_rejected=" + (!wrongMatched) + " plain_rejected=" + (!plainMatched);
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return (matchedExpected && !wrongMatched && !plainMatched) ? 1 : 0;
                                }))
                        .then(Commands.literal("open_box")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                                    MenuProvider provider = new MenuProvider() {
                                                        @Override
                                                        public @NotNull Component getDisplayName() {
                                                            return Component.literal("Box of Secrets");
                                                        }

                                                        @Override
                                                        public AbstractContainerMenu createMenu(int syncId, @NotNull Inventory inv, @NotNull Player p) {
                                                            return new BoxOfSecretsMenu(syncId, inv, pos);
                                                        }
                                                    };
                                                    Knot.MENU_REGISTRY.open(player, provider, buf -> buf.writeBlockPos(pos));
                                                    ctx.getSource().sendSuccess(
                                                            () -> Component.literal("opened_box=" + pos.getX() + "," + pos.getY() + "," + pos.getZ()),
                                                            false
                                                    );
                                                    return 1;
                                                }))))
                        .then(Commands.literal("open_simple_menu")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            MenuProvider provider = new MenuProvider() {
                                                @Override
                                                public @NotNull Component getDisplayName() {
                                                    return Component.literal("Simple Knot Menu");
                                                }

                                                @Override
                                                public AbstractContainerMenu createMenu(int syncId, @NotNull Inventory inv, @NotNull Player p) {
                                                    return new SimpleTestMenu(syncId, inv);
                                                }
                                            };
                                            Knot.MENU_REGISTRY.openSimple(player, provider);
                                            ctx.getSource().sendSuccess(() -> Component.literal("opened_simple=true"), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("test_fake_player")
                                .executes(ctx -> {
                                    ServerLevel level = ctx.getSource().getLevel();
                                    GameProfile profile = new GameProfile(FAKE_PLAYER_UUID, "KnotFake");
                                    ServerPlayer fp1 = Knot.FAKE_PLAYER.getFakePlayer(level, profile);
                                    ServerPlayer fp2 = Knot.FAKE_PLAYER.getFakePlayer(level, profile);
                                    boolean nonNull = fp1 != null && fp2 != null;
                                    boolean nameOk = nonNull && "KnotFake".equals(fp1.getGameProfile().getName());
                                    boolean uuidOk = nonNull && FAKE_PLAYER_UUID.equals(fp1.getUUID());
                                    boolean reused = nonNull && fp1 == fp2;
                                    String msg = "non_null=" + nonNull + " name_ok=" + nameOk + " uuid_ok=" + uuidOk + " reused=" + reused;
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return (nonNull && nameOk && uuidOk) ? 1 : 0;
                                }))
                        .then(Commands.literal("test_item_transfer")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> {
                                            ServerLevel level = ctx.getSource().getLevel();
                                            BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                            ItemStack rem1 = Knot.ITEM_TRANSFER.insertItem(level, pos, Direction.UP, new ItemStack(Items.DIAMOND, 16));
                                            // Fill remaining slots with non-stackable wooden swords to test overflow remainder
                                            for (int i = 0; i < 27; i++) {
                                                Knot.ITEM_TRANSFER.insertItem(level, pos, Direction.UP, new ItemStack(Items.WOODEN_SWORD));
                                            }
                                            ItemStack remOverflow = Knot.ITEM_TRANSFER.insertItem(level, pos, Direction.UP, new ItemStack(Items.EMERALD, 5));
                                            boolean firstInserted = rem1.isEmpty();
                                            boolean overflowReturned = remOverflow.is(Items.EMERALD) && remOverflow.getCount() == 5;
                                            String msg = "inserted=" + firstInserted + " overflow_count=" + remOverflow.getCount();
                                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                            return (firstInserted && overflowReturned) ? 1 : 0;
                                        })))
                        .then(Commands.literal("test_entity_hooks")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerLevel level = ctx.getSource().getLevel();
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            Pig pig = EntityType.PIG.create(level);
                                            if (pig == null) {
                                                ctx.getSource().sendFailure(Component.literal("failed_create_pig"));
                                                return 0;
                                            }
                                            pig.setPos(0.5, 4.0, 4.5);
                                            pig.setCustomName(Component.literal("KnotPig"));
                                            pig.setRemainingFireTicks(40);
                                            pig.hurtTime = 5;

                                            CompoundTag serialized = EntityHooks.serializeEntity(pig);
                                            boolean excludesVolatile = !serialized.contains("Fire") && !serialized.contains("HurtTime");
                                            Entity deserialized = EntityHooks.deserializeEntity(
                                                    serialized,
                                                    new ResourceLocation("pig"),
                                                    level,
                                                    new BlockPos(2, 4, 4)
                                            );
                                            boolean deserOk = deserialized instanceof Pig
                                                    && deserialized.getCustomName() != null
                                                    && "KnotPig".equals(deserialized.getCustomName().getString());

                                            ItemStack origHand = player.getMainHandItem().copy();
                                            List<ItemStack> loot = EntityHooks.generateLoot(level, pig, player, new ItemStack(Items.DIAMOND_SWORD));
                                            boolean handRestored = ItemStack.matches(origHand, player.getMainHandItem());
                                            boolean hasModifiedLoot = loot.stream().anyMatch(s -> s.is(TestItems.TEST_ITEM.get()));

                                            if (deserialized != null) {
                                                deserialized.discard();
                                            }
                                            pig.discard();

                                            String msg = "excludes_volatile=" + excludesVolatile
                                                    + " deser_ok=" + deserOk
                                                    + " hand_restored=" + handRestored
                                                    + " loot_modified=" + hasModifiedLoot
                                                    + " loot_size=" + loot.size();
                                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                            return (excludesVolatile && deserOk && handRestored && hasModifiedLoot) ? 1 : 0;
                                        })))
                        .then(Commands.literal("test_scheduler")
                                .executes(ctx -> {
                                    SCHEDULED_TASK_RAN.set(false);
                                    ((ILevel) ctx.getSource().getLevel()).knot$schedule(5, () -> SCHEDULED_TASK_RAN.set(true));
                                    ctx.getSource().sendSuccess(() -> Component.literal("scheduled=true ran=" + SCHEDULED_TASK_RAN.get()), false);
                                    return 1;
                                }))
                        .then(Commands.literal("scheduler_status")
                                .executes(ctx -> {
                                    boolean ran = SCHEDULED_TASK_RAN.get();
                                    ctx.getSource().sendSuccess(() -> Component.literal("ran=" + ran), false);
                                    return ran ? 1 : 0;
                                }))
                        .then(Commands.literal("check_perm")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("node", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    String node = StringArgumentType.getString(ctx, "node");
                                                    boolean allowed = Test.API.hasPermission(player, node);
                                                    ctx.getSource().sendSuccess(
                                                            () -> Component.literal("node=" + node + " allowed=" + allowed),
                                                            false
                                                    );
                                                    return allowed ? 1 : 0;
                                                }))))
                        .then(Commands.literal("test_event_bus")
                                .executes(ctx -> {
                                    Event<PriorityTestCallback> ev = EventFactory.createEventResult(PriorityTestCallback.class);
                                    List<String> order = new ArrayList<>();
                                    PriorityTestCallback low = list -> {
                                        list.add("LOW");
                                        return EventResult.PASS;
                                    };
                                    ev.register(list -> {
                                        list.add("NORMAL");
                                        return EventResult.PASS;
                                    }, EventPriority.NORMAL);
                                    ev.register(low, EventPriority.LOW);
                                    ev.register(list -> {
                                        list.add("HIGHEST");
                                        return EventResult.PASS;
                                    }, EventPriority.HIGHEST);
                                    ev.register(list -> {
                                        list.add("HIGH");
                                        return EventResult.PASS;
                                    }, EventPriority.HIGH);
                                    ev.register(list -> {
                                        list.add("LOWEST");
                                        return EventResult.PASS;
                                    }, EventPriority.LOWEST);
                                    ev.invoker().run(order);
                                    boolean orderOk = order.equals(List.of("HIGHEST", "HIGH", "NORMAL", "LOW", "LOWEST"));

                                    // Test unregister
                                    order.clear();
                                    ev.unregister(low);
                                    ev.invoker().run(order);
                                    boolean unregisterOk = order.equals(List.of("HIGHEST", "HIGH", "NORMAL", "LOWEST"));

                                    // Test short-circuit on INTERRUPT_FALSE
                                    order.clear();
                                    ev.register(list -> {
                                        list.add("CANCEL");
                                        return EventResult.INTERRUPT_FALSE;
                                    }, EventPriority.HIGH);
                                    EventResult res = ev.invoker().run(order);
                                    boolean cancelOk = res.cancelsEvent() && !order.contains("NORMAL") && !order.contains("LOWEST");

                                    String msg = "order_ok=" + orderOk + " unregister_ok=" + unregisterOk + " cancel_ok=" + cancelOk;
                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                    return (orderOk && unregisterOk && cancelOk) ? 1 : 0;
                                }))
                        .then(Commands.literal("test_destroy_speed")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            ServerLevel level = ctx.getSource().getLevel();
                                            BlockPos pos = new BlockPos(0, 3, 0);
                                            var state = Blocks.STONE.defaultBlockState();

                                            TestEventTracker.setFlag("boost_destroy_speed", false);
                                            TestEventTracker.setFlag("cancel_destroy_speed", false);
                                            float base = state.getDestroyProgress(player, level, pos);

                                            TestEventTracker.setFlag("boost_destroy_speed", true);
                                            float boosted = state.getDestroyProgress(player, level, pos);

                                            TestEventTracker.setFlag("boost_destroy_speed", false);
                                            TestEventTracker.setFlag("cancel_destroy_speed", true);
                                            float cancelled = state.getDestroyProgress(player, level, pos);
                                            TestEventTracker.setFlag("cancel_destroy_speed", false);

                                            boolean ratioOk = base > 0.0F && Math.abs((boosted / base) - 4.0F) < 0.05F;
                                            boolean cancelOk = cancelled == 0.0F;
                                            String msg = "base=" + base + " boosted=" + boosted + " cancelled=" + cancelled
                                                    + " ratio_ok=" + ratioOk + " cancel_ok=" + cancelOk;
                                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                            return (ratioOk && cancelOk) ? 1 : 0;
                                        })))
                        .then(Commands.literal("hurt_item")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                                    ItemStack stack = player.getMainHandItem();
                                                    int beforeDmg = stack.getDamageValue();
                                                    stack.hurtAndBreak(amount, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                                                    int afterDmg = stack.getDamageValue();
                                                    String msg = "before=" + beforeDmg + " after=" + afterDmg + " empty=" + stack.isEmpty();
                                                    ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("trigger_explosion")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> {
                                            BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                            ctx.getSource().getLevel().explode(
                                                    null,
                                                    pos.getX() + 0.5,
                                                    pos.getY() + 0.5,
                                                    pos.getZ() + 0.5,
                                                    3.0F,
                                                    Level.ExplosionInteraction.TNT
                                            );
                                            ctx.getSource().sendSuccess(() -> Component.literal("exploded=true"), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("movement_stats")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            KnotServerPlayer ksp = (KnotServerPlayer) player;
                                            String msg = "walked=" + Math.round(ksp.knot$getTotalWalkedCm())
                                                    + " sprinted=" + Math.round(ksp.knot$getTotalSprintedCm())
                                                    + " crouched=" + Math.round(ksp.knot$getTotalCrouchedCm());
                                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                            return (int) Math.round(ksp.knot$getTotalWalkedCm() + ksp.knot$getTotalSprintedCm() + ksp.knot$getTotalCrouchedCm());
                                        })))
                        .then(Commands.literal("blocked_cmd")
                                .executes(ctx -> {
                                    TestEventTracker.inc("blocked_cmd_executed");
                                    ctx.getSource().sendSuccess(() -> Component.literal("executed=true"), false);
                                    return 1;
                                }))
                        .then(Commands.literal("client_probe")
                                .then(Commands.argument("target", StringArgumentType.word())
                                        .then(Commands.argument("req_id", StringArgumentType.word())
                                                .then(Commands.argument("action", StringArgumentType.greedyString())
                                                        .executes(ctx -> {
                                                            String target = StringArgumentType.getString(ctx, "target");
                                                            String reqId = StringArgumentType.getString(ctx, "req_id");
                                                            String action = StringArgumentType.getString(ctx, "action");
                                                            ClientProbeStore.clearRequest(reqId);
                                                            ClientProbeRequestPayload payload = new ClientProbeRequestPayload(reqId, action);
                                                            CommandSourceStack src = ctx.getSource();
                                                            if ("all".equals(target)) {
                                                                List<ServerPlayer> players = src.getServer().getPlayerList().getPlayers();
                                                                Knot.NETWORKING.sendToPlayers(players, payload);
                                                                src.sendSuccess(() -> Component.literal("sent_broadcast=" + players.size()), false);
                                                                return players.size();
                                                            }
                                                            ServerPlayer player = src.getServer().getPlayerList().getPlayerByName(target);
                                                            if (player == null) {
                                                                src.sendFailure(Component.literal("player_not_found=" + target));
                                                                return 0;
                                                            }
                                                            boolean canSend = Knot.NETWORKING.canSendToPlayer(player, ClientProbeRequestPayload.TYPE);
                                                            Knot.NETWORKING.sendToPlayer(player, payload);
                                                            src.sendSuccess(() -> Component.literal("sent=true can_send=" + canSend), false);
                                                            return canSend ? 1 : 0;
                                                        })))))
                        .then(Commands.literal("client_probe_result")
                                .then(Commands.argument("req_id", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String reqId = StringArgumentType.getString(ctx, "req_id");
                                            String result = ClientProbeStore.getResponse(reqId);
                                            if (result == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("pending=true"), false);
                                                return 0;
                                            }
                                            Map<String, String> byPlayer = ClientProbeStore.getPlayerResponses(reqId);
                                            String msg = "ready=true responders=" + byPlayer.size() + " " + result;
                                            ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                                            return byPlayer.size();
                                        })))
                        .then(Commands.literal("set_hunger")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("food", IntegerArgumentType.integer(0, 20))
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    int food = IntegerArgumentType.getInteger(ctx, "food");
                                                    player.getFoodData().setFoodLevel(food);
                                                    player.getFoodData().setSaturation(0.0F);
                                                    ctx.getSource().sendSuccess(() -> Component.literal("food=" + food), false);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("attack_shield_test")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            ServerLevel level = ctx.getSource().getLevel();
                                            // Spawn a zombie directly in front of the player's facing direction and apply melee damage from it
                                            var look = player.getLookAngle();
                                            var zombie = EntityType.ZOMBIE.create(level);
                                            if (zombie == null) {
                                                return 0;
                                            }
                                            zombie.setPos(player.getX() + look.x * 2.0, player.getY(), player.getZ() + look.z * 2.0);
                                            boolean hurt = player.hurt(level.damageSources().mobAttack(zombie), 6.0F);
                                            zombie.discard();
                                            ctx.getSource().sendSuccess(() -> Component.literal("hurt=" + hurt + " blocking=" + player.isBlocking()), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("pvp_attack")
                                .then(Commands.argument("attacker", EntityArgument.player())
                                        .then(Commands.argument("defender", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer attacker = EntityArgument.getPlayer(ctx, "attacker");
                                                    ServerPlayer defender = EntityArgument.getPlayer(ctx, "defender");
                                                    ServerLevel level = ctx.getSource().getLevel();
                                                    boolean hurt = defender.hurt(level.damageSources().playerAttack(attacker), 4.0F);
                                                    ctx.getSource().sendSuccess(() -> Component.literal("hurt=" + hurt + " defender_hp=" + defender.getHealth()), false);
                                                    return hurt ? 1 : 0;
                                                }))))
                        .then(Commands.literal("kill_mob_as")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                            ServerLevel level = ctx.getSource().getLevel();
                                            Pig pig = EntityType.PIG.create(level);
                                            if (pig == null) {
                                                return 0;
                                            }
                                            pig.setPos(player.getX() + 1.5, player.getY(), player.getZ());
                                            level.addFreshEntity(pig);
                                            pig.hurt(level.damageSources().playerAttack(player), 4.0F);
                                            pig.hurt(level.damageSources().playerAttack(player), 100.0F);
                                            ctx.getSource().sendSuccess(() -> Component.literal("killed=true"), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("damage_player")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                                    ServerLevel level = ctx.getSource().getLevel();
                                                    boolean hurt = player.hurt(level.damageSources().generic(), amount);
                                                    ctx.getSource().sendSuccess(() -> Component.literal("hurt=" + hurt + " alive=" + player.isAlive() + " hp=" + player.getHealth()), false);
                                                    return hurt ? 1 : 0;
                                                }))))
                        .then(Commands.literal("change_dim")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("dim", StringArgumentType.word())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    String dim = StringArgumentType.getString(ctx, "dim");
                                                    ResourceKey<Level> targetKey = "nether".equals(dim) ? Level.NETHER : Level.OVERWORLD;
                                                    ServerLevel targetLevel = ctx.getSource().getServer().getLevel(targetKey);
                                                    if (targetLevel == null) {
                                                        ctx.getSource().sendFailure(Component.literal("missing_dim=" + dim));
                                                        return 0;
                                                    }
                                                    player.teleportTo(targetLevel, 0.5, 64.0, 0.5, java.util.Set.of(), 0.0F, 0.0F);
                                                    ctx.getSource().sendSuccess(() -> Component.literal("dim=" + player.level().dimension().location()), false);
                                                    return 1;
                                                }))))
                ));
    }
}
